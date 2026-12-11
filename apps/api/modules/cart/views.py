from dataclasses import asdict

from drf_spectacular.utils import OpenApiParameter, extend_schema
from rest_framework import permissions, status
from rest_framework.request import Request
from rest_framework.response import Response
from rest_framework.views import APIView

from modules.cart import selectors as cart_selectors
from modules.cart import services as cart_services
from modules.cart.serializers import (
    CartItemMutationSerializer,
    CartSummarySerializer,
    CouponApplySerializer,
    CouponSerializer,
    DeliverySpeedSerializer,
)

CART_SESSION_HEADER = OpenApiParameter(
    name="X-Cart-Session",
    type=str,
    location=OpenApiParameter.HEADER,
    required=False,
    description="Guest cart session token for unauthenticated shoppers",
)


def _resolve_cart(request: Request):
    user_id = request.user.id if request.user and request.user.is_authenticated else None
    session_key = request.headers.get("X-Cart-Session")
    return cart_services.get_or_create_cart(user_id=user_id, session_key=session_key)


def _summary_response(summary, http_status: int = status.HTTP_200_OK) -> Response:
    response = Response(CartSummarySerializer(asdict(summary)).data, status=http_status)
    if summary.session_key:
        response["X-Cart-Session"] = summary.session_key
    return response


class CartDetailView(APIView):
    permission_classes = [permissions.AllowAny]

    @extend_schema(
        tags=["Cart"],
        summary="Fetch active cart summary with 18% GST, coupon discount, and delivery totals",
        parameters=[CART_SESSION_HEADER],
        responses={200: CartSummarySerializer},
    )
    def get(self, request: Request) -> Response:
        cart = _resolve_cart(request)
        summary = cart_selectors.build_cart_summary(cart)
        return _summary_response(summary)

    @extend_schema(
        tags=["Cart"],
        summary="Clear all items from the active cart",
        parameters=[CART_SESSION_HEADER],
        responses={200: CartSummarySerializer},
    )
    def delete(self, request: Request) -> Response:
        cart = _resolve_cart(request)
        cart_services.clear_cart(user_id=cart.user_id, session_key=cart.session_key)
        cart.refresh_from_db()
        summary = cart_selectors.build_cart_summary(cart)
        return _summary_response(summary)


class CartItemsView(APIView):
    permission_classes = [permissions.AllowAny]

    @extend_schema(
        tags=["Cart"],
        summary="Add or update a variant quantity in the active cart",
        parameters=[CART_SESSION_HEADER],
        request=CartItemMutationSerializer,
        responses={200: CartSummarySerializer},
    )
    def post(self, request: Request) -> Response:
        serializer = CartItemMutationSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        cart = _resolve_cart(request)
        try:
            summary = cart_services.add_or_update_item(
                cart=cart,
                variant_id=serializer.validated_data["variant_id"],
                quantity=serializer.validated_data["quantity"],
                increment=serializer.validated_data["increment"],
            )
        except ValueError as exc:
            return Response({"detail": str(exc)}, status=status.HTTP_400_BAD_REQUEST)
        return _summary_response(summary)


class CartItemDeleteView(APIView):
    permission_classes = [permissions.AllowAny]

    @extend_schema(
        tags=["Cart"],
        summary="Remove a variant line item from the active cart",
        parameters=[CART_SESSION_HEADER],
        responses={200: CartSummarySerializer},
    )
    def delete(self, request: Request, variant_id: int) -> Response:
        cart = _resolve_cart(request)
        summary = cart_services.remove_item(cart=cart, variant_id=variant_id)
        return _summary_response(summary)


class CartCouponView(APIView):
    permission_classes = [permissions.AllowAny]

    @extend_schema(
        tags=["Cart"],
        summary="Apply or remove a promotional coupon (e.g. SLICKO10 -> -₹250)",
        parameters=[CART_SESSION_HEADER],
        request=CouponApplySerializer,
        responses={200: CartSummarySerializer},
    )
    def post(self, request: Request) -> Response:
        serializer = CouponApplySerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        cart = _resolve_cart(request)
        try:
            summary = cart_services.apply_coupon(
                cart=cart, code=serializer.validated_data["code"]
            )
        except ValueError as exc:
            return Response({"detail": str(exc)}, status=status.HTTP_400_BAD_REQUEST)
        return _summary_response(summary)


class CartDeliverySpeedView(APIView):
    permission_classes = [permissions.AllowAny]

    @extend_schema(
        tags=["Cart"],
        summary="Switch between STANDARD (Free) and EXPRESS (₹99) delivery",
        parameters=[CART_SESSION_HEADER],
        request=DeliverySpeedSerializer,
        responses={200: CartSummarySerializer},
    )
    def patch(self, request: Request) -> Response:
        serializer = DeliverySpeedSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        cart = _resolve_cart(request)
        try:
            summary = cart_services.set_delivery_speed(
                cart=cart, delivery_speed=serializer.validated_data["delivery_speed"]
            )
        except ValueError as exc:
            return Response({"detail": str(exc)}, status=status.HTTP_400_BAD_REQUEST)
        return _summary_response(summary)


class AvailableCouponsView(APIView):
    permission_classes = [permissions.AllowAny]

    @extend_schema(
        tags=["Cart"],
        summary="List currently active Slicko promotional coupons",
        responses={200: CouponSerializer(many=True)},
    )
    def get(self, request: Request) -> Response:
        coupons = cart_selectors.list_active_coupons()
        return Response(CouponSerializer(coupons, many=True).data)
