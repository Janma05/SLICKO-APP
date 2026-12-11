from decimal import Decimal

from django.db import models
from django.utils import timezone


class AnalyticsSnapshot(models.Model):
    """Periodic read-model snapshot of executive KPIs for trend auditing."""

    captured_at = models.DateTimeField(default=timezone.now, db_index=True)
    total_revenue_inr = models.DecimalField(
        max_digits=14, decimal_places=2, default=Decimal("0.00")
    )
    active_orders = models.PositiveIntegerField(default=0)
    conversion_rate_percent = models.DecimalField(
        max_digits=5, decimal_places=2, default=Decimal("0.00")
    )
    low_stock_alerts_count = models.PositiveIntegerField(default=0)

    class Meta:
        db_table = "analytics_snapshots"
        ordering = ["-captured_at"]

    def __str__(self) -> str:
        return f"AnalyticsSnapshot({self.captured_at.isoformat()}, ₹{self.total_revenue_inr})"
