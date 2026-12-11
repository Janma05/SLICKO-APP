from django.urls import path

from modules.inventory.views import (
    LowStockAlertsView,
    VariantRestockView,
    VariantStockDetailView,
)

urlpatterns = [
    path(
        "inventory/stock/<int:variant_id>/",
        VariantStockDetailView.as_view(),
        name="inventory-stock-detail",
    ),
    path(
        "inventory/stock/<int:variant_id>/restock/",
        VariantRestockView.as_view(),
        name="inventory-stock-restock",
    ),
    path(
        "inventory/low-stock/",
        LowStockAlertsView.as_view(),
        name="inventory-low-stock",
    ),
]
