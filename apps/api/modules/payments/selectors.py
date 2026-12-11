from decimal import Decimal, ROUND_HALF_UP
import re

from django.db.models import QuerySet

from modules.payments.models import PaymentIntent

UPI_VPA_REGEX = re.compile(r"^[a-zA-Z0-9.\-_]{2,256}@[a-zA-Z]{2,64}$")
SUPPORTED_EMI_TENURES: tuple[int, ...] = (3, 6, 9, 12)


def validate_upi_vpa(vpa: str) -> tuple[bool, str]:
    cleaned = (vpa or "").strip().lower()
    if not UPI_VPA_REGEX.match(cleaned):
        return False, "Enter a valid UPI ID (e.g. yuva@okhdfcbank or name@upi)."
    return True, cleaned


def compute_emi_plan(*, amount_inr: Decimal, tenure_months: int) -> dict:
    if tenure_months not in SUPPORTED_EMI_TENURES:
        raise ValueError("EMI tenure must be 3, 6, 9, or 12 months.")

    annual_rate_pct = (
        Decimal("0.00")
        if tenure_months in (3, 6)
        else (Decimal("13.00") if tenure_months == 9 else Decimal("14.50"))
    )
    if annual_rate_pct == Decimal("0.00"):
        monthly = (amount_inr / Decimal(tenure_months)).quantize(
            Decimal("0.01"), rounding=ROUND_HALF_UP
        )
        total_payable = amount_inr.quantize(Decimal("0.01"), rounding=ROUND_HALF_UP)
        interest = Decimal("0.00")
    else:
        monthly_rate = (annual_rate_pct / Decimal("1200"))
        factor = (Decimal("1") + monthly_rate) ** tenure_months
        monthly_raw = amount_inr * monthly_rate * factor / (factor - Decimal("1"))
        monthly = monthly_raw.quantize(Decimal("0.01"), rounding=ROUND_HALF_UP)
        total_payable = (monthly * tenure_months).quantize(
            Decimal("0.01"), rounding=ROUND_HALF_UP
        )
        interest = max(Decimal("0.00"), total_payable - amount_inr)

    return {
        "tenure_months": tenure_months,
        "annual_interest_rate_percent": annual_rate_pct,
        "is_no_cost_emi": annual_rate_pct == Decimal("0.00"),
        "monthly_installment_inr": monthly,
        "interest_inr": interest,
        "total_payable_inr": total_payable,
    }


def list_emi_plans(amount_inr: Decimal) -> list[dict]:
    return [
        compute_emi_plan(amount_inr=amount_inr, tenure_months=t)
        for t in SUPPORTED_EMI_TENURES
    ]


def get_payment_intent_by_id(intent_id: str) -> PaymentIntent | None:
    return PaymentIntent.objects.filter(id=intent_id).first()


def get_payment_intent_by_reference(gateway_reference: str) -> PaymentIntent | None:
    return PaymentIntent.objects.filter(gateway_reference=gateway_reference).first()


def list_user_payment_intents(user_id: int) -> QuerySet[PaymentIntent]:
    return PaymentIntent.objects.filter(user_id=user_id).order_by("-created_at")
