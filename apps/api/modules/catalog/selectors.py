from collections import Counter
from collections.abc import Iterable
from dataclasses import dataclass
from datetime import timedelta
from decimal import Decimal
from typing import Any

from django.db.models import Min, Prefetch, Q, QuerySet
from django.utils import timezone

from modules.catalog.models import (
    Brand,
    Category,
    FlashDeal,
    Product,
    ProductPriceHistory,
    ProductVariant,
    Review,
)


@dataclass(frozen=True)
class VariantSnapshot:
    variant_id: int
    product_id: int
    product_slug: str
    product_title: str
    brand_name: str
    category_slug: str
    sku: str
    size: str
    color_name: str
    color_hex: str
    mrp: Decimal
    selling_price: Decimal
    image_url: str
    is_active: bool


def _to_variant_snapshot(variant: ProductVariant) -> VariantSnapshot:
    product = variant.product
    return VariantSnapshot(
        variant_id=variant.id,
        product_id=product.id,
        product_slug=product.slug,
        product_title=product.title,
        brand_name=product.brand.name,
        category_slug=product.category.slug,
        sku=variant.sku,
        size=variant.size,
        color_name=variant.color_name,
        color_hex=variant.color_hex,
        mrp=variant.mrp,
        selling_price=variant.selling_price,
        image_url=product.image_url,
        is_active=variant.is_active and product.is_active,
    )


def get_variant_snapshot(variant_id: int) -> VariantSnapshot | None:
    variant = (
        ProductVariant.objects.select_related("product", "product__brand", "product__category")
        .filter(id=variant_id)
        .first()
    )
    return _to_variant_snapshot(variant) if variant else None


def get_variant_snapshot_by_sku(sku: str) -> VariantSnapshot | None:
    variant = (
        ProductVariant.objects.select_related("product", "product__brand", "product__category")
        .filter(sku=sku)
        .first()
    )
    return _to_variant_snapshot(variant) if variant else None


def get_variant_snapshots_map(variant_ids: Iterable[int]) -> dict[int, VariantSnapshot]:
    ids = list({int(vid) for vid in variant_ids})
    if not ids:
        return {}
    variants = ProductVariant.objects.select_related(
        "product", "product__brand", "product__category"
    ).filter(id__in=ids)
    return {variant.id: _to_variant_snapshot(variant) for variant in variants}


def get_product_queryset() -> QuerySet[Product]:
    active_variants = ProductVariant.objects.filter(is_active=True).order_by(
        "-is_default", "selling_price", "id"
    )
    now = timezone.now()
    active_deals = FlashDeal.objects.filter(
        is_active=True, starts_at__lte=now, ends_at__gt=now
    ).order_by("display_order", "ends_at")
    price_history = ProductPriceHistory.objects.order_by("recorded_date")
    return (
        Product.objects.filter(is_active=True)
        .select_related("category", "brand")
        .prefetch_related(
            "collections",
            Prefetch("variants", queryset=active_variants),
            Prefetch("flash_deals", queryset=active_deals),
            Prefetch("price_history", queryset=price_history),
        )
        .annotate(
            min_selling_price=Min("variants__selling_price"),
            min_mrp=Min("variants__mrp"),
        )
    )


def get_product_by_slug(slug: str) -> Product | None:
    return get_product_queryset().filter(slug=slug).first()


def get_category_by_slug(slug: str) -> Category | None:
    if not slug:
        return None
    return (
        Category.objects.filter(slug__iexact=slug.strip(), is_active=True)
        .select_related("attribute_schema")
        .first()
    )


def list_categories() -> QuerySet[Category]:
    return (
        Category.objects.filter(is_active=True)
        .select_related("attribute_schema")
        .order_by("display_order", "name")
    )


def get_category_product_counts() -> dict[str, int]:
    """Compute live product counts per category across primary FK + M2M collections."""
    counts: dict[str, int] = {}
    cutoff = timezone.now() - timedelta(days=30)
    for cat in Category.objects.filter(is_active=True).only("id", "slug"):
        q = Q(category_id=cat.id) | Q(collections__id=cat.id)
        if cat.slug == "new-arrivals":
            q |= Q(is_new_arrival=True) | Q(created_at__gte=cutoff)
        elif cat.slug == "luxe":
            q |= Q(is_luxe=True)
        counts[cat.slug] = Product.objects.filter(is_active=True).filter(q).distinct().count()
    return counts


def compute_live_facets(
    queryset: QuerySet[Product], active_category: Category | None = None
) -> dict[str, Any]:
    """
    Build live facet counts (brands, sizes, colors, price range, express/luxe counts,
    and dynamic JSONB attribute counts) for the active filtered product queryset.
    """
    items = list(
        queryset.select_related("brand", "category").prefetch_related("variants")[:250]
    )

    brand_counts: Counter[tuple[str, str]] = Counter()
    size_counts: Counter[str] = Counter()
    color_counts: Counter[str] = Counter()
    attr_counters: dict[str, Counter[str]] = {}
    prices: list[float] = []
    express_count = 0
    luxe_count = 0

    for product in items:
        brand_counts[(product.brand.slug, product.brand.name)] += 1
        if product.is_express_60min:
            express_count += 1
        if product.is_luxe:
            luxe_count += 1

        seen_sizes: set[str] = set()
        seen_colors: set[str] = set()
        for variant in product.variants.all():
            if not variant.is_active:
                continue
            prices.append(float(variant.selling_price))
            if variant.size not in seen_sizes:
                size_counts[variant.size] += 1
                seen_sizes.add(variant.size)
            if variant.color_name not in seen_colors:
                color_counts[variant.color_name] += 1
                seen_colors.add(variant.color_name)

        if isinstance(product.attributes, dict):
            for k, v in product.attributes.items():
                if v is None or v == "" or v == "N/A":
                    continue
                val_str = str(v).lower() if isinstance(v, bool) else str(v)
                attr_counters.setdefault(k, Counter())[val_str] += 1

    schema = active_category.facet_schema if active_category else {}
    dynamic_attributes = []
    if schema and isinstance(schema.get("attributes"), list):
        for facet_def in schema["attributes"]:
            key = facet_def["key"]
            counts_for_key = attr_counters.get(key, Counter())
            options_with_counts = [
                {"value": opt, "count": counts_for_key.get(opt, 0)}
                for opt in facet_def.get("options", [])
            ]
            dynamic_attributes.append(
                {
                    "key": key,
                    "label": facet_def["label"],
                    "type": facet_def.get("type", "multi_select"),
                    "options": options_with_counts,
                }
            )
    else:
        for key, counter in sorted(attr_counters.items()):
            dynamic_attributes.append(
                {
                    "key": key,
                    "label": key.replace("_", " ").title(),
                    "type": "multi_select",
                    "options": [
                        {"value": val, "count": cnt}
                        for val, cnt in counter.most_common(8)
                    ],
                }
            )

    return {
        "total_matching": len(items),
        "price_range": {
            "min_inr": int(min(prices)) if prices else 0,
            "max_inr": int(max(prices)) if prices else 0,
        },
        "express_60min_count": express_count,
        "luxe_count": luxe_count,
        "brands": [
            {"slug": slug, "name": name, "count": cnt}
            for (slug, name), cnt in brand_counts.most_common(25)
        ],
        "sizes": [
            {"value": sz, "count": cnt} for sz, cnt in size_counts.most_common(20)
        ],
        "colors": [
            {"value": col, "count": cnt} for col, cnt in color_counts.most_common(12)
        ],
        "attributes": dynamic_attributes,
    }


def get_complete_the_vibe_recommendations(product: Product, limit: int = 3) -> list[Product]:
    """Return complementary cross-category products for the PDP bundle engine."""
    complementary_map: dict[str, list[str]] = {
        "mens-clothing": ["footwear-shoes", "watches", "bags-luggage"],
        "womens-clothing": ["bags-luggage", "beauty", "footwear-shoes"],
        "footwear-shoes": ["genz", "bags-luggage", "bottomswear"],
        "watches": ["luxe", "mens-clothing", "bags-luggage"],
        "genz": ["footwear-shoes", "bags-luggage", "watches"],
        "luxe": ["watches", "bags-luggage", "beauty"],
        "maternity": ["babyshop", "night-maxi", "sleepwear"],
        "babyshop": ["kids-baby", "kids-winter-wear", "maternity"],
        "winterwear": ["footwear-shoes", "bottomswear", "loungewear"],
    }
    target_cats = complementary_map.get(
        product.category.slug, ["footwear-shoes", "bags-luggage", "watches"]
    )
    recs = list(
        get_product_queryset()
        .filter(category__slug__in=target_cats)
        .exclude(id=product.id)[:limit]
    )
    if len(recs) < limit:
        existing_ids = {product.id, *(r.id for r in recs)}
        extras = list(
            get_product_queryset().exclude(id__in=existing_ids)[: limit - len(recs)]
        )
        recs.extend(extras)
    return recs


def list_brands() -> QuerySet[Brand]:
    return Brand.objects.all().order_by("-is_featured", "name")


def list_active_flash_deals() -> QuerySet[FlashDeal]:
    now = timezone.now()
    return (
        FlashDeal.objects.filter(is_active=True, starts_at__lte=now, ends_at__gt=now)
        .select_related("product", "product__brand", "product__category", "variant")
        .order_by("display_order", "ends_at")
    )


def list_product_reviews(product_slug: str) -> QuerySet[Review]:
    return Review.objects.filter(product__slug=product_slug).order_by("-created_at")


def count_active_products() -> int:
    return Product.objects.filter(is_active=True).count()
