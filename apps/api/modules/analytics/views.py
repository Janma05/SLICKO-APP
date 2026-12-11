from drf_spectacular.utils import extend_schema
from rest_framework import status
from rest_framework.request import Request
from rest_framework.response import Response
from rest_framework.views import APIView

from modules.analytics import selectors as analytics_selectors
from modules.analytics import services as analytics_services
from modules.analytics.serializers import (
    AdminCreatedProductResponseSerializer,
    AdminCreateProductSerializer,
    AdminDashboardSerializer,
    AdminOrderStatusUpdateSerializer,
)
from modules.orders.serializers import OrderSerializer
from modules.users.permissions import IsStaffAdmin


class AdminDashboardAnalyticsView(APIView):
    permission_classes = [IsStaffAdmin]

    @extend_schema(
        tags=["Admin Analytics"],
        summary="Fetch Slicko admin KPIs (Total Revenue, Active Orders, Conversion Rate, Low Stock Alerts, Hourly Sales)",
        responses={200: AdminDashboardSerializer},
    )
    def get(self, request: Request) -> Response:
        metrics = analytics_selectors.get_admin_dashboard_metrics()
        return Response(AdminDashboardSerializer(metrics).data)


class AdminProductCreateView(APIView):
    permission_classes = [IsStaffAdmin]

    @extend_schema(
        tags=["Admin Analytics"],
        summary="Create a new catalog product with initial variant and stock item (Staff Admin only)",
        request=AdminCreateProductSerializer,
        responses={201: AdminCreatedProductResponseSerializer},
    )
    def post(self, request: Request) -> Response:
        serializer = AdminCreateProductSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        try:
            created = analytics_services.admin_create_product(
                **serializer.validated_data
            )
        except ValueError as exc:
            return Response({"detail": str(exc)}, status=status.HTTP_400_BAD_REQUEST)
        return Response(
            AdminCreatedProductResponseSerializer(created).data,
            status=status.HTTP_201_CREATED,
        )


class AdminOrderStatusUpdateView(APIView):
    permission_classes = [IsStaffAdmin]

    @extend_schema(
        tags=["Admin Analytics"],
        summary="Advance an order status and append an immutable timeline event (Staff Admin only)",
        request=AdminOrderStatusUpdateSerializer,
        responses={200: OrderSerializer},
    )
    def patch(self, request: Request, order_number: str) -> Response:
        serializer = AdminOrderStatusUpdateSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        data = serializer.validated_data
        try:
            order = analytics_services.admin_update_order_status(
                order_number=order_number,
                new_status=data["status"],
                note=data.get("note", ""),
                location=data.get("location", "Bengaluru Fulfillment Hub"),
                actor=f"admin:{request.user.email}",
                courier_partner=data.get("courier_partner") or None,
                tracking_number=data.get("tracking_number") or None,
            )
        except ValueError as exc:
            return Response({"detail": str(exc)}, status=status.HTTP_400_BAD_REQUEST)
        return Response(OrderSerializer(order).data)
