from dataclasses import asdict

from drf_spectacular.utils import extend_schema
from rest_framework import permissions, status
from rest_framework.request import Request
from rest_framework.response import Response
from rest_framework.views import APIView

from modules.inventory import selectors as inventory_selectors
from modules.inventory import services as inventory_services
from modules.inventory.serializers import (
    RestockRequestSerializer,
    StockSnapshotSerializer,
)
from modules.users.permissions import IsStaffAdmin


class VariantStockDetailView(APIView):
    permission_classes = [permissions.AllowAny]

    @extend_schema(
        tags=["Inventory"],
        summary="Get live available and reserved stock for a product variant",
        responses={200: StockSnapshotSerializer},
    )
    def get(self, request: Request, variant_id: int) -> Response:
        snapshot = inventory_selectors.get_stock_snapshot(variant_id)
        if snapshot is None:
            return Response(
                {"detail": "Stock item not found."}, status=status.HTTP_404_NOT_FOUND
            )
        return Response(StockSnapshotSerializer(asdict(snapshot)).data)


class LowStockAlertsView(APIView):
    permission_classes = [IsStaffAdmin]

    @extend_schema(
        tags=["Inventory"],
        summary="List stock items at or below the low-stock threshold (<= 5)",
        responses={200: StockSnapshotSerializer(many=True)},
    )
    def get(self, request: Request) -> Response:
        alerts = inventory_selectors.list_low_stock_alerts()
        return Response(
            StockSnapshotSerializer([asdict(a) for a in alerts], many=True).data
        )


class VariantRestockView(APIView):
    permission_classes = [IsStaffAdmin]

    @extend_schema(
        tags=["Inventory"],
        summary="Increment available stock for a variant (Admin only)",
        request=RestockRequestSerializer,
        responses={200: StockSnapshotSerializer},
    )
    def post(self, request: Request, variant_id: int) -> Response:
        serializer = RestockRequestSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        try:
            snapshot = inventory_services.restock_variant(
                variant_id=variant_id,
                delta_qty=serializer.validated_data["delta_qty"],
            )
        except Exception:
            return Response(
                {"detail": "Stock item not found."}, status=status.HTTP_404_NOT_FOUND
            )
        return Response(StockSnapshotSerializer(asdict(snapshot)).data)
