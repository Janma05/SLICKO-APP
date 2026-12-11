from decimal import Decimal
from typing import Any

from django.db import transaction

from modules.analytics.models import AnalyticsSnapshot
from modules.analytics.selectors import get_admin_dashboard_metrics
from modules.catalog import services as catalog_services
from modules.inventory import services as inventory_services
from modules.orders import services as orders_services


@transaction.atomic
def admin_create_product(
    *,
    title: str,
    category_slug: str,
    brand_slug: str,
    mrp: Decimal,
    selling_price: Decimal,
    initial_stock: int,
    sku: str = "",
    subtitle: str = "",
    description: str = "",
    image_url: str = "",
    size: str = "Standard",
    color_name: str = "Emerald",
    color_hex: str = "#0F6B4E",
    badge: str = "NEW DROP",
    tags: list[str] | None = None,
    specs: dict[str, Any] | None = None,
    feature_addons: list[dict[str, Any]] | None = None,
    is_featured: bool = False,
    low_stock_threshold: int = 5,
) -> dict:
    product, variant = catalog_services.create_product_with_variant(
        title=title,
        category_slug=category_slug,
        brand_slug=brand_slug,
        sku=sku,
        mrp=mrp,
        selling_price=selling_price,
        subtitle=subtitle,
        description=description,
        image_url=image_url,
        size=size,
        color_name=color_name,
        color_hex=color_hex,
        badge=badge,
        tags=tags,
        specs=specs,
        feature_addons=feature_addons,
        is_featured=is_featured,
    )
    stock_item = inventory_services.upsert_stock_item(
        variant_id=variant.id,
        sku=variant.sku,
        product_title=product.title,
        available_qty=initial_stock,
        low_stock_threshold=low_stock_threshold,
    )
    return {
        "product_id": product.id,
        "sku_prefix": product.sku_prefix,
        "slug": product.slug,
        "title": product.title,
        "variant_id": variant.id,
        "sku": variant.sku,
        "ean13": variant.ean13,
        "mrp": variant.mrp,
        "selling_price": variant.selling_price,
        "team_buy_price_inr": variant.team_buy_price_inr,
        "emi_starting_monthly_inr": variant.emi_starting_monthly_inr,
        "slicko_coins_reward": variant.slicko_coins_reward,
        "available_qty": stock_item.available_qty,
        "is_low_stock_alert": stock_item.is_low_stock_alert,
    }


def admin_update_order_status(
    *,
    order_number: str,
    new_status: str,
    note: str = "",
    location: str = "Bengaluru Fulfillment Hub",
    actor: str = "admin",
    courier_partner: str | None = None,
    tracking_number: str | None = None,
):
    return orders_services.transition_order_status(
        order_number=order_number,
        new_status=new_status,
        note=note,
        location=location,
        actor=actor,
        courier_partner=courier_partner,
        tracking_number=tracking_number,
    )


def record_kpi_snapshot() -> AnalyticsSnapshot:
    metrics = get_admin_dashboard_metrics()
    return AnalyticsSnapshot.objects.create(
        total_revenue_inr=metrics["total_revenue_inr"],
        active_orders=metrics["active_orders"],
        conversion_rate_percent=metrics["conversion_rate_percent"],
        low_stock_alerts_count=metrics["low_stock_alert_count"],
    )
