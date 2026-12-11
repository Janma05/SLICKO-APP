from rest_framework import serializers

from modules.payments.models import PaymentIntent


class PaymentIntentSerializer(serializers.ModelSerializer):
    class Meta:
        model = PaymentIntent
        fields = [
            "id",
            "idempotency_key",
            "order_number",
            "user_id",
            "method",
            "status",
            "amount_inr",
            "cod_fee_inr",
            "upi_vpa",
            "upi_qr_payload",
            "emi_tenure_months",
            "emi_monthly_inr",
            "instrument_metadata",
            "gateway_reference",
            "is_reconciled",
            "reconciled_at",
            "failure_reason",
            "created_at",
        ]


class CreatePaymentIntentSerializer(serializers.Serializer):
    order_number = serializers.CharField(max_length=24)
    method = serializers.ChoiceField(choices=PaymentIntent.Method.choices)
    idempotency_key = serializers.CharField(max_length=128, required=False, allow_blank=True)
    upi_vpa = serializers.CharField(max_length=120, required=False, allow_blank=True, default="")
    emi_tenure_months = serializers.ChoiceField(
        choices=[(3, "3 Months"), (6, "6 Months"), (9, "9 Months"), (12, "12 Months")],
        required=False,
        allow_null=True,
    )
    instrument_metadata = serializers.DictField(required=False, default=dict)


class VerifyUpiVpaSerializer(serializers.Serializer):
    vpa = serializers.CharField(max_length=120)


class VerifyUpiVpaResponseSerializer(serializers.Serializer):
    valid = serializers.BooleanField()
    vpa = serializers.CharField()
    message = serializers.CharField()


class EmiPlanSerializer(serializers.Serializer):
    tenure_months = serializers.IntegerField()
    annual_interest_rate_percent = serializers.DecimalField(max_digits=5, decimal_places=2)
    is_no_cost_emi = serializers.BooleanField()
    monthly_installment_inr = serializers.DecimalField(max_digits=10, decimal_places=2)
    interest_inr = serializers.DecimalField(max_digits=10, decimal_places=2)
    total_payable_inr = serializers.DecimalField(max_digits=12, decimal_places=2)


class GatewayWebhookSerializer(serializers.Serializer):
    event_id = serializers.CharField(max_length=128)
    gateway_reference = serializers.CharField(max_length=80)
    event_type = serializers.ChoiceField(
        choices=[
            "payment.succeeded",
            "payment.captured",
            "payment.failed",
        ]
    )
    failure_reason = serializers.CharField(max_length=240, required=False, allow_blank=True)


class GatewayWebhookResponseSerializer(serializers.Serializer):
    received = serializers.BooleanField()
    already_processed = serializers.BooleanField()
    payment_intent_id = serializers.UUIDField()
    order_number = serializers.CharField()
    status = serializers.CharField()
