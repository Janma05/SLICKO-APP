from django.urls import path

from modules.orders.views import (
    OrderCancelView,
    OrderDetailView,
    OrderListCreateView,
)

urlpatterns = [
    path("orders/", OrderListCreateView.as_view(), name="orders-list-create"),
    path("orders/<str:order_number>/", OrderDetailView.as_view(), name="orders-detail"),
    path(
        "orders/<str:order_number>/cancel/",
        OrderCancelView.as_view(),
        name="orders-cancel",
    ),
]
