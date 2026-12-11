"""
Idempotent 570-SKU blueprint seed management command for Slicko.

Loads `apps/api/modules/catalog/data/slicko_products_seed.json` when present,
otherwise generates 19 categories * 6 products * 5 sizes = 570 SKUs with
valid SLK-... SKUs, Indian GS1 (890) EAN-13 barcodes, feature-based pricing,
and live inventory synced via modules.inventory.services.

Usage:
    python manage.py seed_slicko_skus
"""

from __future__ import annotations

import json
from decimal import Decimal
from pathlib import Path

from django.core.management.base import BaseCommand
from django.db import transaction
from django.utils.text import slugify

from modules.catalog.facet_schemas import CATEGORY_DEFINITIONS
from modules.catalog.models import (
    Brand,
    Category,
    CategoryAttributeSchema,
    Product,
    ProductVariant,
)
from modules.catalog.sku_engine import (
    CATEGORY_CODE_MAP,
    build_product_prefix,
    build_variant_sku,
    compute_feature_based_pricing,
    generate_ean13_barcode,
)
from modules.inventory import services as inventory_services

SEED_JSON_PATH = Path(__file__).resolve().parents[2] / "data" / "slicko_products_seed.json"

CATEGORY_DEFAULTS: dict[str, tuple[str, int, int, list[str]]] = {
    "mens-clothing": ("Louis Philippe", 3499, 2199, ["S", "M", "L", "XL", "XXL"]),
    "womens-clothing": ("ONLY", 2999, 1799, ["XS", "S", "M", "L", "XL"]),
    "kids-baby": ("Kidbea", 1699, 999, ["1-2Y", "2-4Y", "4-6Y", "6-8Y", "8-10Y"]),
    "watches": ("D1 Milano", 24500, 18999, ["36mm", "38mm", "40mm", "42mm", "44mm"]),
    "footwear-shoes": ("Nike", 5999, 2499, ["UK 6", "UK 7", "UK 8", "UK 9", "UK 10"]),
    "bags-luggage": ("Skybags", 3299, 1499, ["24L", "28L", "32L", "15.6-Inch", "Cabin"]),
    "beauty": ("Minimalist", 899, 749, ["30ml", "50ml", "100ml", "Duo", "Refill"]),
    "home-living": ("Lifestyle Home", 2999, 1599, ["Single", "Double", "Queen", "King", "Set-4"]),
    "babyshop": ("Chicco", 1499, 949, ["0-3M", "3-6M", "6-12M", "Pack-3", "Gift-Box"]),
    "genz": ("Myntra FWD", 1799, 899, ["XS", "S", "M", "L", "XL"]),
    "luxe": ("The Collective", 42000, 33600, ["S", "M", "L", "40mm", "One Size"]),
    "winterwear": ("Feathers Closet", 3499, 1999, ["S", "M", "L", "XL", "XXL"]),
    "night-maxi": ("Feathers Closet", 1499, 799, ["S", "M", "L", "XL", "XXL"]),
    "sleepwear": ("Feathers Closet", 2199, 1199, ["XS", "S", "M", "L", "XL"]),
    "loungewear": ("Feathers Closet", 2599, 1499, ["XS", "S", "M", "L", "XL"]),
    "new-arrivals": ("Superkicks", 6999, 4999, ["S", "M", "L", "UK 9", "40mm"]),
    "bottomswear": ("Feathers Closet", 1899, 999, ["28", "30", "32", "34", "36"]),
    "maternity": ("Feathers Closet", 2199, 1249, ["S", "M", "L", "XL", "XXL"]),
    "kids-winter-wear": ("Feathers Closet", 1999, 1149, ["1-2Y", "2-4Y", "4-6Y", "6-8Y", "8-10Y"]),
}


def load_blueprints() -> list[dict]:
    if SEED_JSON_PATH.exists():
        return json.loads(SEED_JSON_PATH.read_text(encoding="utf-8"))

    # Compact fallback generator: 19 categories * 6 products * 5 sizes = 570 SKUs
    items: list[dict] = []
    for cat_slug, (brand, mrp, sell, sizes) in CATEGORY_DEFAULTS.items():
        for seq in range(1, 7):
            items.append(
                {
                    "cat_slug": cat_slug,
                    "brand": brand,
                    "seq": seq,
                    "title": f"{brand} {cat_slug.replace('-', ' ').title()} Edition {seq}",
                    "mrp": mrp + (seq * 200),
                    "sell": sell + (seq * 120),
                    "features": [{"feature": "Premium Grade Craft", "value_add_inr": 250}],
                    "sizes": sizes,
                    "colors": [("Emerald", "#0F6B4E", 0), ("Espresso", "#3B261D", 150)],
                    "images": [
                        "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=800&q=80"
                    ],
                }
            )
    return items


class Command(BaseCommand):
    help = "Seeds all 19 categories, 114 products, and 570 SKUs idempotently."

    @transaction.atomic
    def handle(self, *args, **options) -> None:
        # Ensure all 19 canonical categories and their facet schemas exist first
        cat_meta_by_slug = {c["slug"]: c for c in CATEGORY_DEFINITIONS}
        for cat_def in CATEGORY_DEFINITIONS:
            category, _ = Category.objects.update_or_create(
                slug=cat_def["slug"],
                defaults={
                    "name": cat_def["name"],
                    "department_type": cat_def["department_type"],
                    "icon_name": cat_def["icon_name"],
                    "tag": cat_def.get("tag", ""),
                    "description": cat_def["description"],
                    "banner_image": cat_def["banner_image"],
                    "hero_image_url": cat_def["banner_image"],
                    "subcategories_meta": cat_def.get("subcategories", []),
                    "facet_schema": cat_def["facet_schema"],
                    "display_order": cat_def["display_order"],
                    "is_active": True,
                },
            )
            CategoryAttributeSchema.objects.update_or_create(
                category=category,
                defaults={
                    "size_label": cat_def["facet_schema"].get("size_label", "Size"),
                    "size_system": cat_def["facet_schema"].get("size_system", []),
                    "attribute_facets": cat_def["facet_schema"].get("attributes", []),
                },
            )

        total_skus = 0
        total_products = 0

        for idx, bp in enumerate(load_blueprints()):
            cat_slug = bp["cat_slug"]
            cat_meta = cat_meta_by_slug.get(cat_slug)
            cat, _ = Category.objects.get_or_create(
                slug=cat_slug,
                defaults={
                    "name": cat_meta["name"] if cat_meta else cat_slug.replace("-", " ").title()
                },
            )
            brand, _ = Brand.objects.get_or_create(
                slug=slugify(bp["brand"]),
                defaults={
                    "name": bp["brand"],
                    "tier": Brand.BrandTier.LUXE if cat_slug == "luxe" else Brand.BrandTier.PREMIUM,
                },
            )
            prefix = build_product_prefix(
                category_slug=cat_slug,
                brand_name=bp["brand"],
                sequence_number=bp["seq"],
            )
            features = bp.get("features", [])
            pricing = compute_feature_based_pricing(
                base_mrp=Decimal(str(bp["mrp"])),
                base_selling=Decimal(str(bp["sell"])),
                feature_addons=features,
            )
            images = bp.get("images") or []
            primary_image = images[0] if images else ""

            product, _ = Product.objects.update_or_create(
                slug=slugify(f"{bp['title']}-{prefix}"),
                defaults={
                    "sku_prefix": prefix,
                    "title": bp["title"],
                    "brand": brand,
                    "category": cat,
                    "image_url": primary_image,
                    "gallery_urls": images,
                    "mrp_inr": Decimal(str(pricing["mrp_inr"])),
                    "selling_price_inr": Decimal(str(pricing["selling_price_inr"])),
                    "discount_percent": int(pricing["discount_percent"] or 0),
                    "feature_addons": features,
                    "attributes": {"feature_pricing_breakdown": features},
                    "is_luxe": cat_slug == "luxe",
                    "is_new_arrival": cat_slug == "new-arrivals",
                    "is_active": True,
                },
            )
            total_products += 1

            for v_idx, size in enumerate(bp["sizes"]):
                c_name, c_hex, delta = bp["colors"][v_idx % len(bp["colors"])]
                sku = build_variant_sku(
                    category_slug=cat_slug,
                    brand_name=bp["brand"],
                    sequence_number=bp["seq"],
                    color_name=c_name,
                    size_label=size,
                )
                ean13 = generate_ean13_barcode(sku)
                v_price = compute_feature_based_pricing(
                    base_mrp=Decimal(str(bp["mrp"])),
                    base_selling=Decimal(str(bp["sell"])),
                    feature_addons=features,
                    variant_delta=Decimal(str(delta)),
                )
                stock = 0 if (idx % 19 == 4 and v_idx == 4) else (1 if v_idx == 1 else 10)
                variant, _ = ProductVariant.objects.update_or_create(
                    sku=sku,
                    defaults={
                        "product": product,
                        "ean13": ean13,
                        "size": size,
                        "color_name": c_name,
                        "color_hex": c_hex,
                        "mrp": Decimal(str(v_price["mrp_inr"])),
                        "selling_price": Decimal(str(v_price["selling_price_inr"])),
                        "team_buy_price_inr": Decimal(str(v_price["team_buy_price_inr"])),
                        "emi_starting_monthly_inr": (
                            Decimal(str(v_price["emi_starting_monthly_inr"]))
                            if v_price["emi_starting_monthly_inr"] is not None
                            else None
                        ),
                        "slicko_coins_reward": int(v_price["slicko_coins_reward"] or 0),
                        "images": images,
                        "is_default": v_idx == 0,
                        "is_active": True,
                    },
                )
                # Strict module isolation: sync inventory exclusively via inventory.services
                inventory_services.upsert_stock_item(
                    variant_id=variant.id,
                    sku=variant.sku,
                    product_title=f"{product.title} ({size})",
                    available_qty=stock,
                )
                total_skus += 1

        self.stdout.write(
            self.style.SUCCESS(
                f"Seeded {total_products} products and {total_skus} SKUs across {len(CATEGORY_CODE_MAP)} categories."
            )
        )
