from django.urls import path

from modules.payments.views import (
    EmiPlansView,
    PaymentGatewayWebhookView,
    PaymentIntentListCreateView,
    VerifyUpiVpaView,
)

urlpatterns = [
    path("payments/intents/", PaymentIntentListCreateView.as_view(), name="payments-intents"),
    path("payments/verify-upi/", VerifyUpiVpaView.as_view(), name="payments-verify-upi"),
    path("payments/emi-plans/", EmiPlansView.as_view(), name="payments-emi-plans"),
    path(
        "payments/webhooks/gateway/",
        PaymentGatewayWebhookView.as_view(),
        name="payments-gateway-webhook",
    ),
]
