"""
Idempotent 19-category catalog seed management command for Slicko.

Usage:
    python manage.py seed_slicko_catalog
"""

from __future__ import annotations

from datetime import timedelta
from decimal import Decimal

from django.core.management.base import BaseCommand
from django.db import transaction
from django.utils import timezone

from modules.catalog.facet_schemas import CATEGORY_DEFINITIONS
from modules.catalog.models import (
    Brand,
    Category,
    CategoryAttributeSchema,
    FlashDeal,
    Product,
    ProductPriceHistory,
    ProductVariant,
    Review,
)
from modules.catalog.seed_data_19 import BRAND_SEEDS, PRODUCT_SEEDS
from modules.catalog.sku_engine import (
    build_product_prefix,
    build_variant_sku,
    compute_feature_based_pricing,
    generate_ean13_barcode,
)
from modules.inventory import services as inventory_services


class Command(BaseCommand):
    help = "Idempotently seed all 19 Slicko categories, 32 brands, 76 products, JSONB schemas, price history, and live inventory."

    @transaction.atomic
    def handle(self, *args, **options) -> None:
        now = timezone.now()
        today = now.date()

        # 1. Seed all 19 Categories (11 Core Departments + 8 Curated Collections) + Attribute Schemas
        category_map: dict[str, Category] = {}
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
            category_map[category.slug] = category

        # 2. Seed all 32 Reference Brands (MASS / PREMIUM / LUXE)
        brand_map: dict[str, Brand] = {}
        for brand_def in BRAND_SEEDS:
            brand, _ = Brand.objects.update_or_create(
                slug=brand_def["slug"],
                defaults={
                    "name": brand_def["name"],
                    "tier": brand_def["tier"],
                    "tagline": brand_def["tagline"],
                    "is_featured": True,
                },
            )
            brand_map[brand.slug] = brand

        # 3. Seed 76 Multi-Category Products, Variants, Stock Items, Price History & Reviews
        product_count = 0
        variant_count = 0

        for idx, item in enumerate(PRODUCT_SEEDS, start=1):
            primary_cat = category_map[item["category_slug"]]
            brand = brand_map[item["brand_slug"]]
            base_mrp = Decimal(str(item["mrp_inr"]))
            base_price = Decimal(str(item["selling_price_inr"]))
            feature_addons: list[dict] = item.get("feature_addons", [])
            pricing = compute_feature_based_pricing(
                base_mrp=base_mrp,
                base_selling=base_price,
                feature_addons=feature_addons,
            )
            mrp = Decimal(str(pricing["mrp_inr"]))
            price = Decimal(str(pricing["selling_price_inr"]))
            sku_prefix = build_product_prefix(
                category_slug=primary_cat.slug,
                brand_name=brand.name,
                sequence_number=idx,
            )

            product, _ = Product.objects.update_or_create(
                slug=item["slug"],
                defaults={
                    "sku_prefix": sku_prefix,
                    "title": item["title"],
                    "subtitle": item["subtitle"],
                    "description": item["description"],
                    "category": primary_cat,
                    "brand": brand,
                    "image_url": item["image_url"],
                    "gallery_urls": [item["image_url"], item["hover_image_url"]],
                    "badge": item["badge"],
                    "tags": [
                        primary_cat.name,
                        brand.name,
                        *([c for c in item["collections"]]),
                        *(["60-Min Express"] if item["is_express_60min"] else []),
                        *(["Authenticated Luxury"] if item["is_luxe"] else []),
                    ],
                    "specs": {
                        k.replace("_", " ").title(): str(v)
                        for k, v in item["attributes"].items()
                    },
                    "attributes": item["attributes"],
                    "feature_addons": feature_addons,
                    "mrp_inr": mrp,
                    "selling_price_inr": price,
                    "is_express_60min": item["is_express_60min"],
                    "is_luxe": item["is_luxe"],
                    "is_new_arrival": item["is_new_arrival"],
                    "is_featured": item["is_featured"],
                    "is_active": True,
                    "rating_avg": Decimal(str(item["rating_avg"])),
                    "review_count": item["review_count"],
                },
            )

            # Attach multi-category Curated Collections (plus auto-tag New Arrivals)
            col_slugs = set(item["collections"])
            if item["is_new_arrival"] and primary_cat.slug != "new-arrivals":
                col_slugs.add("new-arrivals")
            if item["is_luxe"] and primary_cat.slug != "luxe":
                col_slugs.add("luxe")
            col_objs = [category_map[s] for s in col_slugs if s in category_map]
            product.collections.set(col_objs)

            # Create multi-size Variants + upsert Inventory strictly through inventory.services
            sizes: list[str] = item["sizes"]
            stock_override: list[int] | None = item.get("stock_override")
            default_variant: ProductVariant | None = None

            for v_idx, size_label in enumerate(sizes):
                sku = build_variant_sku(
                    category_slug=primary_cat.slug,
                    brand_name=brand.name,
                    sequence_number=idx,
                    color_name=item["color_name"],
                    size_label=size_label,
                )
                ean13 = generate_ean13_barcode(sku)
                variant, _ = ProductVariant.objects.update_or_create(
                    sku=sku,
                    defaults={
                        "product": product,
                        "ean13": ean13,
                        "size": size_label,
                        "color_name": item["color_name"],
                        "color_hex": item["color_hex"],
                        "mrp": mrp,
                        "selling_price": price,
                        "team_buy_price_inr": Decimal(str(pricing["team_buy_price_inr"])),
                        "emi_starting_monthly_inr": (
                            Decimal(str(pricing["emi_starting_monthly_inr"]))
                            if pricing["emi_starting_monthly_inr"] is not None
                            else None
                        ),
                        "slicko_coins_reward": int(pricing["slicko_coins_reward"] or 0),
                        "images": [item["image_url"], item["hover_image_url"]],
                        "is_default": v_idx == 0,
                        "is_active": True,
                    },
                )
                if v_idx == 0:
                    default_variant = variant

                if stock_override and v_idx < len(stock_override):
                    qty = stock_override[v_idx]
                else:
                    # Realistic distribution including low-stock ("Only 1 left") test cases
                    qty = 1 if (idx % 9 == 0 and v_idx == len(sizes) - 1) else 12 + ((idx + v_idx * 3) % 18)

                inventory_services.upsert_stock_item(
                    variant_id=variant.id,
                    sku=variant.sku,
                    product_title=f"{product.title} ({size_label})",
                    available_qty=qty,
                )
                variant_count += 1

            # Seed 30-day INR price history (5 checkpoints) for Deal Authenticity sparkline
            price_checkpoints = [
                (28, int(mrp * Decimal("0.92"))),
                (21, int(mrp * Decimal("0.86"))),
                (14, int(mrp * Decimal("0.82"))),
                (7, int(price * Decimal("1.08"))),
                (0, int(price)),
            ]
            for days_ago, hist_price in price_checkpoints:
                ProductPriceHistory.objects.update_or_create(
                    product=product,
                    recorded_date=today - timedelta(days=days_ago),
                    defaults={
                        "mrp_inr": mrp,
                        "price_inr": Decimal(str(min(int(mrp), hist_price))),
                    },
                )

            # Seed at least 1 verified review per product idempotently
            if not Review.objects.filter(product=product).exists():
                Review.objects.create(
                    product=product,
                    user_id=101,
                    author_name="Yuva Kishore",
                    rating=5 if item["rating_avg"] >= 4.8 else 4,
                    title="Authentic quality & super-fast Bengaluru delivery",
                    comment=(
                        f"Ordered the {product.title} to Jayanagar 560041. "
                        f"Exact fit, crisp packaging, and genuine {brand.name} finish."
                    ),
                    is_verified_purchase=True,
                )

            # Seed flagship Flash Deals for top featured items
            if item["is_featured"] and default_variant is not None:
                FlashDeal.objects.update_or_create(
                    product=product,
                    defaults={
                        "variant": default_variant,
                        "headline": f"{product.title} — Bengaluru Express Drop",
                        "badge_text": "FLASH DEAL",
                        "deal_price": price,
                        "discount_percent": product.discount_percent or 25,
                        "starts_at": now - timedelta(hours=1),
                        "ends_at": now + timedelta(hours=6),
                        "is_active": True,
                        "display_order": idx,
                    },
                )

            product_count += 1

        self.stdout.write(
            self.style.SUCCESS(
                f"Seeded Slicko 19-category catalog: {len(category_map)} categories, "
                f"{len(brand_map)} brands, {product_count} products, {variant_count} variants."
            )
        )
