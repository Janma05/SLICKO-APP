from django.db import models


class StockItem(models.Model):
    variant_id = models.BigIntegerField(unique=True, db_index=True)
    sku = models.CharField(max_length=64, unique=True, db_index=True)
    product_title = models.CharField(max_length=200, blank=True, default="")
    available_qty = models.PositiveIntegerField(default=0)
    reserved_qty = models.PositiveIntegerField(default=0)
    low_stock_threshold = models.PositiveIntegerField(default=5)
    is_low_stock_alert = models.BooleanField(default=False, db_index=True)
    updated_at = models.DateTimeField(auto_now=True)

    class Meta:
        db_table = "inventory_stock_items"
        ordering = ["available_qty", "sku"]

    def __str__(self) -> str:
        return f"{self.sku} (avail={self.available_qty}, res={self.reserved_qty})"
