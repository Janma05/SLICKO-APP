from django.urls import path

from modules.cart.views import (
    AvailableCouponsView,
    CartCouponView,
    CartDeliverySpeedView,
    CartDetailView,
    CartItemDeleteView,
    CartItemsView,
)

urlpatterns = [
    path("cart/", CartDetailView.as_view(), name="cart-detail"),
    path("cart/items/", CartItemsView.as_view(), name="cart-items"),
    path(
        "cart/items/<int:variant_id>/",
        CartItemDeleteView.as_view(),
        name="cart-item-delete",
    ),
    path("cart/coupon/", CartCouponView.as_view(), name="cart-coupon"),
    path("cart/delivery/", CartDeliverySpeedView.as_view(), name="cart-delivery"),
    path("cart/coupons/", AvailableCouponsView.as_view(), name="cart-coupons-list"),
]
