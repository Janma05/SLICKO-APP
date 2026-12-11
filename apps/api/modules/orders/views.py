from drf_spectacular.utils import extend_schema
from rest_framework import permissions, status
from rest_framework.request import Request
from rest_framework.response import Response
from rest_framework.views import APIView

from modules.inventory.services import InsufficientStockError
from modules.orders import selectors as orders_selectors
from modules.orders import services as orders_services
from modules.orders.models import Order
from modules.orders.serializers import (
    OrderCancelSerializer,
    OrderCreateSerializer,
    OrderSerializer,
)


class OrderListCreateView(APIView):
    permission_classes = [permissions.IsAuthenticated]

    @extend_schema(
        tags=["Orders"],
        summary="List authenticated customer's orders with timeline events",
        responses={200: OrderSerializer(many=True)},
    )
    def get(self, request: Request) -> Response:
        orders = orders_selectors.list_user_orders(request.user.id)
        return Response(OrderSerializer(orders, many=True).data)

    @extend_schema(
        tags=["Orders"],
        summary="Create an order from the active cart, locking totals and reserving stock atomically",
        request=OrderCreateSerializer,
        responses={201: OrderSerializer},
    )
    def post(self, request: Request) -> Response:
        serializer = OrderCreateSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        try:
            order = orders_services.create_order_from_cart(
                user_id=request.user.id,
                customer_name=getattr(request.user, "full_name", "") or request.user.email,
                customer_email=request.user.email,
                customer_phone=getattr(request.user, "phone", ""),
                address_id=serializer.validated_data.get("address_id"),
                address_override=serializer.validated_data.get("address_override"),
            )
        except InsufficientStockError as exc:
            return Response({"detail": str(exc)}, status=status.HTTP_409_CONFLICT)
        except ValueError as exc:
            return Response({"detail": str(exc)}, status=status.HTTP_400_BAD_REQUEST)
        return Response(OrderSerializer(order).data, status=status.HTTP_201_CREATED)


class OrderDetailView(APIView):
    permission_classes = [permissions.IsAuthenticated]

    @extend_schema(
        tags=["Orders"],
        summary="Retrieve order details and immutable status timeline by order number",
        responses={200: OrderSerializer},
    )
    def get(self, request: Request, order_number: str) -> Response:
        if request.user.is_staff:
            order = orders_selectors.get_order_by_number(order_number)
        else:
            order = orders_selectors.get_order_for_user(
                order_number=order_number, user_id=request.user.id
            )
        if order is None:
            return Response(
                {"detail": "Order not found."}, status=status.HTTP_404_NOT_FOUND
            )
        return Response(OrderSerializer(order).data)


class OrderCancelView(APIView):
    permission_classes = [permissions.IsAuthenticated]

    @extend_schema(
        tags=["Orders"],
        summary="Cancel a customer order if still in PENDING_PAYMENT or PROCESSING",
        request=OrderCancelSerializer,
        responses={200: OrderSerializer},
    )
    def post(self, request: Request, order_number: str) -> Response:
        serializer = OrderCancelSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        order = orders_selectors.get_order_for_user(
            order_number=order_number, user_id=request.user.id
        )
        if order is None:
            return Response(
                {"detail": "Order not found."}, status=status.HTTP_404_NOT_FOUND
            )
        try:
            updated = orders_services.transition_order_status(
                order_number=order.order_number,
                new_status=Order.Status.CANCELLED,
                note=serializer.validated_data.get("reason", "Cancelled by customer"),
                actor=f"user:{request.user.id}",
            )
        except ValueError as exc:
            return Response({"detail": str(exc)}, status=status.HTTP_400_BAD_REQUEST)
        return Response(OrderSerializer(updated).data)
