from collections.abc import Iterable
from typing import Any

from django.db import transaction
from django.db.models import F

from modules.inventory.models import StockItem
from modules.inventory.selectors import StockSnapshot, _to_snapshot


class InsufficientStockError(Exception):
    """Raised when requested reservation exceeds available inventory."""


def _normalize_items(items: Iterable[Any]) -> dict[int, int]:
    """Consolidate duplicate variant entries into a deterministic {variant_id: qty} map."""
    consolidated: dict[int, int] = {}
    for entry in items:
        if isinstance(entry, dict):
            variant_id = int(entry["variant_id"])
            qty = int(entry["quantity"])
        else:
            variant_id = int(entry[0])
            qty = int(entry[1])
        if qty <= 0:
            raise ValueError(f"Quantity must be positive for variant {variant_id}.")
        consolidated[variant_id] = consolidated.get(variant_id, 0) + qty
    return consolidated


def upsert_stock_item(
    *,
    variant_id: int,
    sku: str,
    product_title: str,
    available_qty: int,
    reserved_qty: int = 0,
    low_stock_threshold: int = 5,
) -> StockItem:
    is_low = available_qty <= low_stock_threshold
    item, _ = StockItem.objects.update_or_create(
        variant_id=variant_id,
        defaults={
            "sku": sku,
            "product_title": product_title,
            "available_qty": available_qty,
            "reserved_qty": reserved_qty,
            "low_stock_threshold": low_stock_threshold,
            "is_low_stock_alert": is_low,
        },
    )
    return item


@transaction.atomic
def reserve_stock(items: Iterable[Any]) -> list[StockSnapshot]:
    """
    Atomically lock StockItem rows in deterministic variant_id order using
    SELECT ... FOR UPDATE to prevent overselling under concurrent checkouts.
    """
    qty_by_variant = _normalize_items(items)
    if not qty_by_variant:
        return []

    sorted_ids = sorted(qty_by_variant.keys())
    locked_items = list(
        StockItem.objects.select_for_update()
        .filter(variant_id__in=sorted_ids)
        .order_by("variant_id")
    )
    stock_by_id = {item.variant_id: item for item in locked_items}

    for variant_id in sorted_ids:
        requested = qty_by_variant[variant_id]
        stock = stock_by_id.get(variant_id)
        if stock is None:
            raise InsufficientStockError(
                f"No stock record found for variant_id={variant_id}."
            )
        if stock.available_qty < requested:
            raise InsufficientStockError(
                f"Only {stock.available_qty} unit(s) available for SKU {stock.sku}; requested {requested}."
            )

    snapshots: list[StockSnapshot] = []
    for variant_id in sorted_ids:
        requested = qty_by_variant[variant_id]
        stock = stock_by_id[variant_id]
        stock.available_qty -= requested
        stock.reserved_qty += requested
        stock.is_low_stock_alert = stock.available_qty <= stock.low_stock_threshold
        stock.save(update_fields=["available_qty", "reserved_qty", "is_low_stock_alert", "updated_at"])
        snapshots.append(_to_snapshot(stock))

    return snapshots


@transaction.atomic
def commit_reserved_stock(items: Iterable[Any]) -> list[StockSnapshot]:
    """Finalize reserved inventory after successful payment confirmation."""
    qty_by_variant = _normalize_items(items)
    if not qty_by_variant:
        return []

    sorted_ids = sorted(qty_by_variant.keys())
    locked_items = list(
        StockItem.objects.select_for_update()
        .filter(variant_id__in=sorted_ids)
        .order_by("variant_id")
    )
    snapshots: list[StockSnapshot] = []
    for stock in locked_items:
        qty = qty_by_variant[stock.variant_id]
        stock.reserved_qty = max(0, stock.reserved_qty - qty)
        stock.is_low_stock_alert = stock.available_qty <= stock.low_stock_threshold
        stock.save(update_fields=["reserved_qty", "is_low_stock_alert", "updated_at"])
        snapshots.append(_to_snapshot(stock))
    return snapshots


@transaction.atomic
def release_reserved_stock(items: Iterable[Any]) -> list[StockSnapshot]:
    """Return reserved units back to available stock upon order cancellation or payment expiry."""
    qty_by_variant = _normalize_items(items)
    if not qty_by_variant:
        return []

    sorted_ids = sorted(qty_by_variant.keys())
    locked_items = list(
        StockItem.objects.select_for_update()
        .filter(variant_id__in=sorted_ids)
        .order_by("variant_id")
    )
    snapshots: list[StockSnapshot] = []
    for stock in locked_items:
        qty = qty_by_variant[stock.variant_id]
        releasable = min(qty, stock.reserved_qty)
        stock.reserved_qty -= releasable
        stock.available_qty += releasable
        stock.is_low_stock_alert = stock.available_qty <= stock.low_stock_threshold
        stock.save(update_fields=["available_qty", "reserved_qty", "is_low_stock_alert", "updated_at"])
        snapshots.append(_to_snapshot(stock))
    return snapshots


@transaction.atomic
def restock_variant(*, variant_id: int, delta_qty: int) -> StockSnapshot:
    if delta_qty <= 0:
        raise ValueError("Restock quantity must be positive.")
    stock = StockItem.objects.select_for_update().get(variant_id=variant_id)
    stock.available_qty += delta_qty
    stock.is_low_stock_alert = stock.available_qty <= stock.low_stock_threshold
    stock.save(update_fields=["available_qty", "is_low_stock_alert", "updated_at"])
    return _to_snapshot(stock)


@transaction.atomic
def scan_and_flag_low_stock_alerts() -> int:
    """Flag items at or below threshold (default <= 5) and clear healthy items."""
    StockItem.objects.filter(
        available_qty__lte=F("low_stock_threshold"), is_low_stock_alert=False
    ).update(is_low_stock_alert=True)
    StockItem.objects.filter(
        available_qty__gt=F("low_stock_threshold"), is_low_stock_alert=True
    ).update(is_low_stock_alert=False)
    return StockItem.objects.filter(is_low_stock_alert=True).count()
