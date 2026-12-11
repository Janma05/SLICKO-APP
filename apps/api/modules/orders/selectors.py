from dataclasses import dataclass
from decimal import Decimal

from django.db.models import QuerySet, Sum

from modules.orders.models import Order


@dataclass(frozen=True)
class OrderPaymentSnapshot:
    order_number: str
    user_id: int
    status: str
    subtotal: Decimal
    cod_fee: Decimal
    grand_total: Decimal
    payment_method: str
    items: list[tuple[int, int]]


def _normalize_order_number(order_number: str) -> str:
    cleaned = (order_number or "").strip().upper()
    if cleaned and not cleaned.startswith("#"):
        cleaned = f"#{cleaned}"
    return cleaned


def get_order_by_number(order_number: str) -> Order | None:
    normalized = _normalize_order_number(order_number)
    return (
        Order.objects.prefetch_related("items", "timeline")
        .filter(order_number=normalized)
        .first()
    )


def get_order_for_user(*, order_number: str, user_id: int) -> Order | None:
    normalized = _normalize_order_number(order_number)
    return (
        Order.objects.prefetch_related("items", "timeline")
        .filter(order_number=normalized, user_id=user_id)
        .first()
    )


def get_order_payment_snapshot(order_number: str) -> OrderPaymentSnapshot | None:
    order = get_order_by_number(order_number)
    if order is None:
        return None
    items = [(item.variant_id, item.quantity) for item in order.items.all()]
    return OrderPaymentSnapshot(
        order_number=order.order_number,
        user_id=order.user_id,
        status=order.status,
        subtotal=order.subtotal,
        cod_fee=order.cod_fee,
        grand_total=order.grand_total,
        payment_method=order.payment_method,
        items=items,
    )


def list_user_orders(user_id: int) -> QuerySet[Order]:
    return (
        Order.objects.prefetch_related("items", "timeline")
        .filter(user_id=user_id)
        .order_by("-created_at")
    )


def list_recent_orders(limit: int = 20) -> QuerySet[Order]:
    return (
        Order.objects.prefetch_related("items", "timeline")
        .all()
        .order_by("-created_at")[:limit]
    )


def get_order_analytics_summary() -> dict:
    non_cancelled = Order.objects.exclude(status=Order.Status.CANCELLED)
    revenue_agg = non_cancelled.aggregate(total=Sum("grand_total"))
    total_revenue = revenue_agg["total"] or Decimal("0.00")

    total_orders = Order.objects.count()
    active_statuses = [
        Order.Status.PENDING_PAYMENT,
        Order.Status.PROCESSING,
        Order.Status.SHIPPED,
        Order.Status.OUT_FOR_DELIVERY,
    ]
    active_orders = Order.objects.filter(status__in=active_statuses).count()
    delivered_orders = Order.objects.filter(status=Order.Status.DELIVERED).count()
    cancelled_orders = Order.objects.filter(status=Order.Status.CANCELLED).count()
    paid_orders = Order.objects.filter(
        status__in=[
            Order.Status.PROCESSING,
            Order.Status.SHIPPED,
            Order.Status.OUT_FOR_DELIVERY,
            Order.Status.DELIVERED,
        ]
    ).count()

    return {
        "total_revenue_inr": total_revenue,
        "total_orders": total_orders,
        "active_orders": active_orders,
        "delivered_orders": delivered_orders,
        "cancelled_orders": cancelled_orders,
        "paid_orders": paid_orders,
    }


def get_hourly_sales_series() -> list[dict]:
    """
    Bucket non-cancelled orders into key intraday slots including 6 AM, 12 PM, and 6 PM
    for the Slicko Admin Analytics sales chart.
    """
    buckets = [
        {"label": "6 AM", "hour_start": 0, "hour_end": 8, "revenue_inr": Decimal("0.00"), "orders": 0},
        {"label": "9 AM", "hour_start": 9, "hour_end": 11, "revenue_inr": Decimal("0.00"), "orders": 0},
        {"label": "12 PM", "hour_start": 12, "hour_end": 14, "revenue_inr": Decimal("0.00"), "orders": 0},
        {"label": "3 PM", "hour_start": 15, "hour_end": 17, "revenue_inr": Decimal("0.00"), "orders": 0},
        {"label": "6 PM", "hour_start": 18, "hour_end": 20, "revenue_inr": Decimal("0.00"), "orders": 0},
        {"label": "9 PM", "hour_start": 21, "hour_end": 23, "revenue_inr": Decimal("0.00"), "orders": 0},
    ]

    orders = Order.objects.exclude(status=Order.Status.CANCELLED).only(
        "created_at", "grand_total"
    )
    for order in orders:
        hour = order.created_at.hour
        for bucket in buckets:
            if bucket["hour_start"] <= hour <= bucket["hour_end"]:
                bucket["revenue_inr"] += order.grand_total
                bucket["orders"] += 1
                break

    return [
        {
            "time_slot": b["label"],
            "revenue_inr": b["revenue_inr"],
            "orders_count": b["orders"],
        }
        for b in buckets
    ]
