from django.urls import path

from modules.analytics.views import (
    AdminDashboardAnalyticsView,
    AdminOrderStatusUpdateView,
    AdminProductCreateView,
)

urlpatterns = [
    path(
        "admin/analytics/dashboard/",
        AdminDashboardAnalyticsView.as_view(),
        name="admin-analytics-dashboard",
    ),
    path(
        "admin/products/",
        AdminProductCreateView.as_view(),
        name="admin-products-create",
    ),
    path(
        "admin/orders/<str:order_number>/status/",
        AdminOrderStatusUpdateView.as_view(),
        name="admin-order-status-update",
    ),
]
