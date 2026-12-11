from decimal import Decimal
import hashlib
import hmac
import secrets
from urllib.parse import quote

from django.conf import settings
from django.db import transaction
from django.utils import timezone

from modules.inventory import services as inventory_services
from modules.orders import selectors as orders_selectors
from modules.orders import services as orders_services
from modules.payments.models import PaymentIntent, PaymentWebhookEvent
from modules.payments.selectors import (
    SUPPORTED_EMI_TENURES,
    compute_emi_plan,
    validate_upi_vpa,
)

COD_FEE_INR = Decimal("40.00")
MERCHANT_UPI_VPA = "slicko.retail@icici"
MERCHANT_NAME = "Slicko Commerce"


def build_upi_qr_payload(
    *,
    amount_inr: Decimal,
    order_number: str,
    gateway_reference: str,
) -> str:
    note = f"Slicko Order {order_number}"
    return (
        f"upi://pay?pa={quote(MERCHANT_UPI_VPA)}"
        f"&pn={quote(MERCHANT_NAME)}"
        f"&tr={quote(gateway_reference)}"
        f"&am={amount_inr:.2f}"
        f"&cu=INR"
        f"&tn={quote(note)}"
    )


def verify_webhook_signature(*, raw_body: bytes, signature_header: str | None) -> bool:
    secret = getattr(settings, "SLICKO_PAYMENT_WEBHOOK_SECRET", "")
    if not secret:
        return bool(getattr(settings, "DEBUG", False))
    if not signature_header:
        return bool(getattr(settings, "DEBUG", False))
    expected = hmac.new(secret.encode("utf-8"), raw_body, hashlib.sha256).hexdigest()
    provided = signature_header.removeprefix("sha256=").strip()
    return hmac.compare_digest(expected, provided)


@transaction.atomic
def create_payment_intent(
    *,
    user_id: int,
    order_number: str,
    method: str,
    idempotency_key: str | None = None,
    upi_vpa: str = "",
    emi_tenure_months: int | None = None,
    instrument_metadata: dict | None = None,
) -> PaymentIntent:
    resolved_key = (
        (idempotency_key or "").strip()
        or f"pi-{order_number.replace('#', '')}-{method}-{user_id}"
    )
    existing = PaymentIntent.objects.filter(idempotency_key=resolved_key).first()
    if existing is not None:
        return existing

    order_snap = orders_selectors.get_order_payment_snapshot(order_number)
    if order_snap is None or order_snap.user_id != user_id:
        raise ValueError("Order not found for this account.")
    if order_snap.status not in ("PENDING_PAYMENT",):
        raise ValueError(
            f"Order {order_snap.order_number} is already in status '{order_snap.status}'."
        )

    normalized_method = (method or "").strip().upper()
    valid_methods = {choice for choice, _ in PaymentIntent.Method.choices}
    if normalized_method not in valid_methods:
        raise ValueError(f"Unsupported payment method: {method}")

    cod_fee = COD_FEE_INR if normalized_method == PaymentIntent.Method.COD else Decimal("0.00")
    orders_services.attach_payment_method_and_cod_fee(
        order_number=order_snap.order_number,
        payment_method=normalized_method,
        cod_fee_inr=cod_fee,
    )
    refreshed_snap = orders_selectors.get_order_payment_snapshot(order_snap.order_number)
    payable_amount = refreshed_snap.grand_total if refreshed_snap else (order_snap.grand_total + cod_fee)

    gateway_ref = f"SLKPAY-{secrets.token_hex(6).upper()}"
    validated_vpa = ""
    upi_qr_payload = ""
    emi_monthly = None
    metadata = dict(instrument_metadata or {})

    if normalized_method == PaymentIntent.Method.UPI:
        if upi_vpa:
            is_valid, msg_or_vpa = validate_upi_vpa(upi_vpa)
            if not is_valid:
                raise ValueError(msg_or_vpa)
            validated_vpa = msg_or_vpa
        upi_qr_payload = build_upi_qr_payload(
            amount_inr=payable_amount,
            order_number=order_snap.order_number,
            gateway_reference=gateway_ref,
        )
    elif normalized_method == PaymentIntent.Method.EMI:
        if emi_tenure_months not in SUPPORTED_EMI_TENURES:
            raise ValueError("Please select an EMI tenure of 3, 6, 9, or 12 months.")
        plan = compute_emi_plan(
            amount_inr=payable_amount, tenure_months=emi_tenure_months
        )
        emi_monthly = plan["monthly_installment_inr"]
        metadata["emi_plan"] = {
            "tenure_months": plan["tenure_months"],
            "is_no_cost_emi": plan["is_no_cost_emi"],
            "monthly_installment_inr": str(plan["monthly_installment_inr"]),
            "total_payable_inr": str(plan["total_payable_inr"]),
        }
    elif normalized_method == PaymentIntent.Method.CARD:
        # Never persist full card numbers or CVV; store masked metadata only
        metadata = {
            "network": str(metadata.get("network", "VISA")).upper()[:24],
            "last4": str(metadata.get("last4", "4242"))[-4:],
            "holder_name": str(metadata.get("holder_name", ""))[:80],
        }
    elif normalized_method == PaymentIntent.Method.NETBANKING:
        metadata = {"bank_code": str(metadata.get("bank_code", "HDFC")).upper()[:24]}
    elif normalized_method == PaymentIntent.Method.WALLET:
        metadata = {"wallet_provider": str(metadata.get("wallet_provider", "Amazon Pay"))[:40]}

    initial_status = (
        PaymentIntent.Status.PROCESSING
        if normalized_method == PaymentIntent.Method.COD
        else PaymentIntent.Status.REQUIRES_ACTION
    )

    intent = PaymentIntent.objects.create(
        idempotency_key=resolved_key,
        order_number=order_snap.order_number,
        user_id=user_id,
        method=normalized_method,
        status=initial_status,
        amount_inr=payable_amount,
        cod_fee_inr=cod_fee,
        upi_vpa=validated_vpa,
        upi_qr_payload=upi_qr_payload,
        emi_tenure_months=emi_tenure_months if normalized_method == PaymentIntent.Method.EMI else None,
        emi_monthly_inr=emi_monthly,
        instrument_metadata=metadata,
        gateway_reference=gateway_ref,
    )

    if normalized_method == PaymentIntent.Method.COD:
        reconcile_payment(intent_id=str(intent.id), actor="cod_auto_confirm")
        intent.refresh_from_db()

    return intent


@transaction.atomic
def process_gateway_webhook(
    *,
    event_id: str,
    gateway_reference: str,
    event_type: str,
    payload: dict,
    dispatch_async: bool = True,
) -> tuple[PaymentIntent, bool]:
    """
    Idempotent payment gateway webhook processor.
    Returns (intent, already_processed).
    """
    existing_event = (
        PaymentWebhookEvent.objects.select_related("payment_intent")
        .filter(event_id=event_id)
        .first()
    )
    if existing_event is not None:
        return existing_event.payment_intent, True

    intent = (
        PaymentIntent.objects.select_for_update()
        .filter(gateway_reference=gateway_reference)
        .first()
    )
    if intent is None:
        raise ValueError(f"Unknown gateway_reference: {gateway_reference}")

    PaymentWebhookEvent.objects.create(
        event_id=event_id,
        payment_intent=intent,
        event_type=event_type,
        payload=payload,
    )

    normalized_event = (event_type or "").strip().lower()
    if normalized_event in ("payment.succeeded", "payment.captured", "succeeded"):
        if intent.status != PaymentIntent.Status.SUCCEEDED:
            intent.status = PaymentIntent.Status.PROCESSING
            intent.save(update_fields=["status", "updated_at"])

        if dispatch_async:
            from modules.payments.tasks import reconcile_payment_intent

            def _enqueue():
                try:
                    reconcile_payment_intent.delay(str(intent.id))
                except Exception:
                    reconcile_payment(intent_id=str(intent.id), actor="webhook_sync_fallback")

            transaction.on_commit(_enqueue)
        else:
            reconcile_payment(intent_id=str(intent.id), actor="webhook_sync")
    elif normalized_event in ("payment.failed", "failed"):
        intent.status = PaymentIntent.Status.FAILED
        intent.failure_reason = str(payload.get("failure_reason", "Payment declined by issuer"))[:240]
        intent.save(update_fields=["status", "failure_reason", "updated_at"])

    return intent, False


@transaction.atomic
def reconcile_payment(*, intent_id: str, actor: str = "celery:reconcile_payment") -> PaymentIntent:
    """
    Confirm payment intent, transition Order -> PROCESSING, and commit reserved stock atomically.
    Idempotent when already reconciled.
    """
    intent = PaymentIntent.objects.select_for_update().get(id=intent_id)
    if intent.is_reconciled:
        return intent

    order_snap = orders_selectors.get_order_payment_snapshot(intent.order_number)
    if order_snap is None:
        raise ValueError(f"Order {intent.order_number} not found during payment reconciliation.")

    intent.status = PaymentIntent.Status.SUCCEEDED
    intent.is_reconciled = True
    intent.reconciled_at = timezone.now()
    intent.save(update_fields=["status", "is_reconciled", "reconciled_at", "updated_at"])

    orders_services.transition_order_status(
        order_number=intent.order_number,
        new_status="PROCESSING",
        note=f"Payment confirmed via {intent.method} (Ref: {intent.gateway_reference}).",
        location="Bengaluru Fulfillment Hub",
        actor=actor,
    )
    inventory_services.commit_reserved_stock(order_snap.items)
    return intent
