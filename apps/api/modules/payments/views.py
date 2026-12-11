from decimal import Decimal, InvalidOperation

from drf_spectacular.utils import OpenApiParameter, extend_schema
from rest_framework import permissions, status
from rest_framework.request import Request
from rest_framework.response import Response
from rest_framework.views import APIView

from modules.payments import selectors as payments_selectors
from modules.payments import services as payments_services
from modules.payments.serializers import (
    CreatePaymentIntentSerializer,
    EmiPlanSerializer,
    GatewayWebhookResponseSerializer,
    GatewayWebhookSerializer,
    PaymentIntentSerializer,
    VerifyUpiVpaResponseSerializer,
    VerifyUpiVpaSerializer,
)


class PaymentIntentListCreateView(APIView):
    permission_classes = [permissions.IsAuthenticated]

    @extend_schema(
        tags=["Payments"],
        summary="List payment intents created by the authenticated customer",
        responses={200: PaymentIntentSerializer(many=True)},
    )
    def get(self, request: Request) -> Response:
        intents = payments_selectors.list_user_payment_intents(request.user.id)
        return Response(PaymentIntentSerializer(intents, many=True).data)

    @extend_schema(
        tags=["Payments"],
        summary="Create a payment intent (UPI, CARD, NETBANKING, WALLET, COD +₹40, or EMI 3/6/9/12m)",
        request=CreatePaymentIntentSerializer,
        responses={201: PaymentIntentSerializer},
    )
    def post(self, request: Request) -> Response:
        serializer = CreatePaymentIntentSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        data = serializer.validated_data
        header_idem = request.headers.get("Idempotency-Key")
        try:
            intent = payments_services.create_payment_intent(
                user_id=request.user.id,
                order_number=data["order_number"],
                method=data["method"],
                idempotency_key=data.get("idempotency_key") or header_idem,
                upi_vpa=data.get("upi_vpa", ""),
                emi_tenure_months=data.get("emi_tenure_months"),
                instrument_metadata=data.get("instrument_metadata"),
            )
        except ValueError as exc:
            return Response({"detail": str(exc)}, status=status.HTTP_400_BAD_REQUEST)
        return Response(PaymentIntentSerializer(intent).data, status=status.HTTP_201_CREATED)


class VerifyUpiVpaView(APIView):
    permission_classes = [permissions.AllowAny]

    @extend_schema(
        tags=["Payments"],
        summary="Validate a customer's UPI VPA address format before payment",
        request=VerifyUpiVpaSerializer,
        responses={200: VerifyUpiVpaResponseSerializer},
    )
    def post(self, request: Request) -> Response:
        serializer = VerifyUpiVpaSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        is_valid, result = payments_selectors.validate_upi_vpa(
            serializer.validated_data["vpa"]
        )
        return Response(
            {
                "valid": is_valid,
                "vpa": result if is_valid else serializer.validated_data["vpa"],
                "message": "Verified UPI handle" if is_valid else result,
            }
        )


class EmiPlansView(APIView):
    permission_classes = [permissions.AllowAny]

    @extend_schema(
        tags=["Payments"],
        summary="Calculate 3, 6, 9, and 12-month EMI installments for an INR order total",
        parameters=[
            OpenApiParameter(
                "amount",
                float,
                required=True,
                description="Total payable amount in INR",
            )
        ],
        responses={200: EmiPlanSerializer(many=True)},
    )
    def get(self, request: Request) -> Response:
        raw_amount = request.query_params.get("amount", "")
        try:
            amount = Decimal(str(raw_amount))
            if amount <= Decimal("0"):
                raise InvalidOperation
        except (InvalidOperation, ValueError):
            return Response(
                {"detail": "Query parameter 'amount' must be a positive number."},
                status=status.HTTP_400_BAD_REQUEST,
            )
        plans = payments_selectors.list_emi_plans(amount)
        return Response(EmiPlanSerializer(plans, many=True).data)


class PaymentGatewayWebhookView(APIView):
    """Idempotent gateway webhook endpoint with HMAC signature validation."""

    permission_classes = [permissions.AllowAny]
    authentication_classes = []

    @extend_schema(
        tags=["Payments"],
        summary="Idempotent payment gateway webhook (enqueues Celery reconciliation task)",
        request=GatewayWebhookSerializer,
        responses={200: GatewayWebhookResponseSerializer},
    )
    def post(self, request: Request) -> Response:
        signature = request.headers.get("X-Slicko-Signature")
        if not payments_services.verify_webhook_signature(
            raw_body=request.body, signature_header=signature
        ):
            return Response(
                {"detail": "Invalid webhook signature."},
                status=status.HTTP_403_FORBIDDEN,
            )

        serializer = GatewayWebhookSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        data = serializer.validated_data

        try:
            intent, already_processed = payments_services.process_gateway_webhook(
                event_id=data["event_id"],
                gateway_reference=data["gateway_reference"],
                event_type=data["event_type"],
                payload=dict(request.data),
                dispatch_async=True,
            )
        except ValueError as exc:
            return Response({"detail": str(exc)}, status=status.HTTP_404_NOT_FOUND)

        return Response(
            {
                "received": True,
                "already_processed": already_processed,
                "payment_intent_id": str(intent.id),
                "order_number": intent.order_number,
                "status": intent.status,
            }
        )
