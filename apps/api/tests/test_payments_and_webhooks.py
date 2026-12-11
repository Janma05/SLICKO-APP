from decimal import Decimal
import hashlib
import hmac
import json

import pytest

from modules.cart import services as cart_services
from modules.inventory import selectors as inventory_selectors
from modules.orders import selectors as orders_selectors
from modules.orders import services as orders_services
from modules.payments import selectors as payments_selectors
from modules.payments import services as payments_services
from modules.payments.models import PaymentIntent


def _sign_webhook(payload: dict, secret: str) -> tuple[bytes, str]:
    raw = json.dumps(payload).encode("utf-8")
    digest = hmac.new(secret.encode("utf-8"), raw, hashlib.sha256).hexdigest()
    return raw, f"sha256={digest}"


@pytest.mark.django_db
def test_upi_vpa_validation_and_qr_payload(demo_user, make_product_variant):
    valid_ok, normalized = payments_selectors.validate_upi_vpa("Yuva.K@okhdfcbank")
    assert valid_ok is True
    assert normalized == "yuva.k@okhdfcbank"

    invalid_ok, msg = payments_selectors.validate_upi_vpa("not-a-vpa")
    assert invalid_ok is False
    assert "valid UPI ID" in msg

    _, variant = make_product_variant(sku="NIKE-UPI-QR-01", stock=5)
    cart = cart_services.get_or_create_cart(user_id=demo_user.id)
    cart_services.add_or_update_item(cart=cart, variant_id=variant.id, quantity=1)
    order = orders_services.create_order_from_cart(
        user_id=demo_user.id,
        customer_name=demo_user.full_name,
        customer_email=demo_user.email,
    )

    intent = payments_services.create_payment_intent(
        user_id=demo_user.id,
        order_number=order.order_number,
        method="UPI",
        upi_vpa="yuva@okhdfcbank",
    )
    assert intent.status == PaymentIntent.Status.REQUIRES_ACTION
    assert intent.upi_vpa == "yuva@okhdfcbank"
    assert intent.upi_qr_payload.startswith("upi://pay?pa=")
    assert f"am={order.grand_total:.2f}" in intent.upi_qr_payload


@pytest.mark.django_db
def test_cod_applies_40_inr_fee_and_confirms_order(demo_user, make_product_variant):
    _, variant = make_product_variant(sku="NIKE-COD-40", stock=8)
    cart = cart_services.get_or_create_cart(user_id=demo_user.id)
    cart_services.add_or_update_item(cart=cart, variant_id=variant.id, quantity=1)
    order = orders_services.create_order_from_cart(
        user_id=demo_user.id,
        customer_name=demo_user.full_name,
        customer_email=demo_user.email,
    )
    original_total = order.grand_total

    intent = payments_services.create_payment_intent(
        user_id=demo_user.id,
        order_number=order.order_number,
        method="COD",
    )
    refreshed_order = orders_selectors.get_order_by_number(order.order_number)
    stock = inventory_selectors.get_stock_snapshot(variant.id)

    assert intent.cod_fee_inr == Decimal("40.00")
    assert intent.amount_inr == original_total + Decimal("40.00")
    assert intent.status == PaymentIntent.Status.SUCCEEDED
    assert intent.is_reconciled is True
    assert refreshed_order.cod_fee == Decimal("40.00")
    assert refreshed_order.grand_total == original_total + Decimal("40.00")
    assert refreshed_order.status == "PROCESSING"
    assert stock.available_qty == 7
    assert stock.reserved_qty == 0


@pytest.mark.django_db
def test_webhook_signature_idempotency_and_reconciliation(
    api_client,
    demo_user,
    make_product_variant,
    settings,
):
    settings.DEBUG = False
    settings.SLICKO_PAYMENT_WEBHOOK_SECRET = "test-webhook-hmac-secret-99"

    _, variant = make_product_variant(sku="SONY-XM5-WH-01", stock=4)
    cart = cart_services.get_or_create_cart(user_id=demo_user.id)
    cart_services.add_or_update_item(cart=cart, variant_id=variant.id, quantity=1)
    order = orders_services.create_order_from_cart(
        user_id=demo_user.id,
        customer_name=demo_user.full_name,
        customer_email=demo_user.email,
    )
    assert order.status == "PENDING_PAYMENT"

    intent = payments_services.create_payment_intent(
        user_id=demo_user.id,
        order_number=order.order_number,
        method="UPI",
        upi_vpa="yuva@okhdfcbank",
    )

    webhook_payload = {
        "event_id": "evt_slk_unique_0001",
        "gateway_reference": intent.gateway_reference,
        "event_type": "payment.succeeded",
    }

    # 1. Tampered signature must be rejected with 403 Forbidden
    bad_resp = api_client.post(
        "/api/v1/payments/webhooks/gateway/",
        data=json.dumps(webhook_payload),
        content_type="application/json",
        HTTP_X_SLICKO_SIGNATURE="sha256=deadbeefinvalid",
    )
    assert bad_resp.status_code == 403

    # 2. Valid signed callback processes cleanly
    raw_body, valid_sig = _sign_webhook(
        webhook_payload, settings.SLICKO_PAYMENT_WEBHOOK_SECRET
    )
    first_resp = api_client.post(
        "/api/v1/payments/webhooks/gateway/",
        data=raw_body,
        content_type="application/json",
        HTTP_X_SLICKO_SIGNATURE=valid_sig,
    )
    assert first_resp.status_code == 200
    assert first_resp.json()["already_processed"] is False

    # Reconcile synchronously (mirrors Celery worker executing reconcile_payment_intent)
    reconciled = payments_services.reconcile_payment(intent_id=str(intent.id))
    assert reconciled.status == PaymentIntent.Status.SUCCEEDED
    assert reconciled.is_reconciled is True

    updated_order = orders_selectors.get_order_by_number(order.order_number)
    assert updated_order.status == "PROCESSING"
    assert updated_order.timeline.count() == 2

    stock = inventory_selectors.get_stock_snapshot(variant.id)
    assert stock.available_qty == 3
    assert stock.reserved_qty == 0

    # 3. Duplicate callback with the same event_id must be strictly idempotent
    dup_resp = api_client.post(
        "/api/v1/payments/webhooks/gateway/",
        data=raw_body,
        content_type="application/json",
        HTTP_X_SLICKO_SIGNATURE=valid_sig,
    )
    assert dup_resp.status_code == 200
    assert dup_resp.json()["already_processed"] is True
    assert orders_selectors.get_order_by_number(order.order_number).timeline.count() == 2
