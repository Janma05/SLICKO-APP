from dataclasses import asdict
from decimal import Decimal, ROUND_HALF_UP

from modules.catalog import selectors as catalog_selectors
from modules.inventory import selectors as inventory_selectors
from modules.orders import selectors as orders_selectors
from modules.users import selectors as users_selectors


def get_admin_dashboard_metrics() -> dict:
    order_stats = orders_selectors.get_order_analytics_summary()
    hourly_sales = orders_selectors.get_hourly_sales_series()
    low_stock_alerts = inventory_selectors.list_low_stock_alerts()
    total_users = max(1, users_selectors.count_registered_users())
    active_products = catalog_selectors.count_active_products()

    paid_orders = order_stats["paid_orders"]
    # Conversion rate calculated as paid orders relative to estimated storefront sessions
    estimated_sessions = max(total_users * 12, paid_orders + 1)
    conversion_rate = (
        (Decimal(paid_orders) / Decimal(estimated_sessions)) * Decimal("100")
    ).quantize(Decimal("0.01"), rounding=ROUND_HALF_UP)

    recent_orders = [
        {
            "order_number": order.order_number,
            "customer_name": order.customer_name,
            "status": order.status,
            "payment_method": order.payment_method or "UPI",
            "grand_total": order.grand_total,
            "created_at": order.created_at,
        }
        for order in orders_selectors.list_recent_orders(limit=10)
    ]

    return {
        "total_revenue_inr": order_stats["total_revenue_inr"],
        "active_orders": order_stats["active_orders"],
        "total_orders": order_stats["total_orders"],
        "delivered_orders": order_stats["delivered_orders"],
        "conversion_rate_percent": conversion_rate,
        "active_products": active_products,
        "low_stock_alert_count": len(low_stock_alerts),
        "low_stock_alerts": [asdict(alert) for alert in low_stock_alerts],
        "hourly_sales_series": hourly_sales,
        "recent_orders": recent_orders,
    }
