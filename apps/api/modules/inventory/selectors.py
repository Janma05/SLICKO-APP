from collections.abc import Iterable
from dataclasses import dataclass

from django.db.models import F, Q

from modules.inventory.models import StockItem


@dataclass(frozen=True)
class StockSnapshot:
    variant_id: int
    sku: str
    product_title: str
    available_qty: int
    reserved_qty: int
    low_stock_threshold: int
    is_low_stock_alert: bool


def _to_snapshot(item: StockItem) -> StockSnapshot:
    return StockSnapshot(
        variant_id=item.variant_id,
        sku=item.sku,
        product_title=item.product_title,
        available_qty=item.available_qty,
        reserved_qty=item.reserved_qty,
        low_stock_threshold=item.low_stock_threshold,
        is_low_stock_alert=item.is_low_stock_alert
        or item.available_qty <= item.low_stock_threshold,
    )


def get_stock_snapshot(variant_id: int) -> StockSnapshot | None:
    item = StockItem.objects.filter(variant_id=variant_id).first()
    return _to_snapshot(item) if item else None


def get_stock_map(variant_ids: Iterable[int]) -> dict[int, StockSnapshot]:
    ids = list({int(v) for v in variant_ids})
    if not ids:
        return {}
    items = StockItem.objects.filter(variant_id__in=ids)
    return {item.variant_id: _to_snapshot(item) for item in items}


def list_low_stock_alerts() -> list[StockSnapshot]:
    qs = StockItem.objects.filter(
        Q(is_low_stock_alert=True) | Q(available_qty__lte=F("low_stock_threshold"))
    ).order_by("available_qty", "sku")
    return [_to_snapshot(item) for item in qs]


def count_low_stock_alerts() -> int:
    return StockItem.objects.filter(
        Q(is_low_stock_alert=True) | Q(available_qty__lte=F("low_stock_threshold"))
    ).count()
