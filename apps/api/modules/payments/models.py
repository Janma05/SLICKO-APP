from decimal import Decimal
import uuid

from django.db import models
from django.utils import timezone


class PaymentIntent(models.Model):
    class Method(models.TextChoices):
        UPI = "UPI", "UPI"
        CARD = "CARD", "Credit / Debit Card"
        NETBANKING = "NETBANKING", "Net Banking"
        WALLET = "WALLET", "Digital Wallet"
        COD = "COD", "Cash on Delivery (+₹40)"
        EMI = "EMI", "EMI (3/6/9/12 Months)"

    class Status(models.TextChoices):
        REQUIRES_ACTION = "REQUIRES_ACTION", "Requires Action"
        PROCESSING = "PROCESSING", "Processing"
        SUCCEEDED = "SUCCEEDED", "Succeeded"
        FAILED = "FAILED", "Failed"
        REFUNDED = "REFUNDED", "Refunded"

    id = models.UUIDField(primary_key=True, default=uuid.uuid4, editable=False)
    idempotency_key = models.CharField(max_length=128, unique=True, db_index=True)
    order_number = models.CharField(max_length=24, db_index=True)
    user_id = models.BigIntegerField(db_index=True)
    method = models.CharField(max_length=20, choices=Method.choices)
    status = models.CharField(
        max_length=24,
        choices=Status.choices,
        default=Status.REQUIRES_ACTION,
        db_index=True,
    )
    amount_inr = models.DecimalField(max_digits=12, decimal_places=2)
    cod_fee_inr = models.DecimalField(
        max_digits=10, decimal_places=2, default=Decimal("0.00")
    )
    upi_vpa = models.CharField(max_length=120, blank=True, default="")
    upi_qr_payload = models.TextField(blank=True, default="")
    emi_tenure_months = models.PositiveSmallIntegerField(null=True, blank=True)
    emi_monthly_inr = models.DecimalField(
        max_digits=10, decimal_places=2, null=True, blank=True
    )
    instrument_metadata = models.JSONField(default=dict, blank=True)
    gateway_reference = models.CharField(max_length=80, unique=True, db_index=True)
    is_reconciled = models.BooleanField(default=False, db_index=True)
    reconciled_at = models.DateTimeField(null=True, blank=True)
    failure_reason = models.CharField(max_length=240, blank=True, default="")
    created_at = models.DateTimeField(default=timezone.now)
    updated_at = models.DateTimeField(auto_now=True)

    class Meta:
        db_table = "payments_intents"
        ordering = ["-created_at"]

    def __str__(self) -> str:
        return f"PaymentIntent({self.order_number}, {self.method}, {self.status})"


class PaymentWebhookEvent(models.Model):
    """Idempotency ledger for gateway webhook deliveries."""

    event_id = models.CharField(max_length=128, unique=True, db_index=True)
    payment_intent = models.ForeignKey(
        PaymentIntent,
        on_delete=models.CASCADE,
        related_name="webhook_events",
    )
    event_type = models.CharField(max_length=64)
    payload = models.JSONField(default=dict)
    processed_at = models.DateTimeField(default=timezone.now)

    class Meta:
        db_table = "payments_webhook_events"
        ordering = ["-processed_at"]

    def __str__(self) -> str:
        return f"WebhookEvent({self.event_id} -> {self.event_type})"
