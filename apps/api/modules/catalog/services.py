from decimal import Decimal
from typing import Any

from django.db import transaction
from django.db.models import Avg, Count
from django.utils import timezone
from django.utils.text import slugify

from modules.catalog.models import (
    Brand,
    Category,
    FlashDeal,
    Product,
    ProductVariant,
    Review,
)
from modules.catalog.sku_engine import (
    build_product_prefix,
    build_variant_sku,
    compute_feature_based_pricing,
    generate_ean13_barcode,
)


def upsert_category(
    *,
    slug: str,
    name: str,
    icon_name: str = "shopping-bag",
    description: str = "",
    hero_image_url: str = "",
    display_order: int = 0,
) -> Category:
    category, _ = Category.objects.update_or_create(
        slug=slug,
        defaults={
            "name": name,
            "icon_name": icon_name,
            "description": description,
            "hero_image_url": hero_image_url,
            "display_order": display_order,
            "is_active": True,
        },
    )
    return category


def upsert_brand(
    *,
    slug: str,
    name: str,
    tagline: str = "",
    logo_url: str = "",
    is_featured: bool = True,
) -> Brand:
    brand, _ = Brand.objects.update_or_create(
        slug=slug,
        defaults={
            "name": name,
            "tagline": tagline,
            "logo_url": logo_url,
            "is_featured": is_featured,
        },
    )
    return brand


@transaction.atomic
def upsert_product_and_variants(
    *,
    slug: str,
    title: str,
    category_slug: str,
    brand_slug: str,
    subtitle: str = "",
    description: str = "",
    image_url: str = "",
    gallery_urls: list[str] | None = None,
    badge: str = "",
    tags: list[str] | None = None,
    specs: dict[str, Any] | None = None,
    is_featured: bool = False,
    rating_avg: Decimal = Decimal("4.50"),
    variants_data: list[dict[str, Any]] | None = None,
) -> tuple[Product, list[ProductVariant]]:
    category = Category.objects.get(slug=category_slug)
    brand = Brand.objects.get(slug=brand_slug)

    product, _ = Product.objects.update_or_create(
        slug=slug,
        defaults={
            "title": title,
            "subtitle": subtitle,
            "description": description,
            "category": category,
            "brand": brand,
            "image_url": image_url,
            "gallery_urls": gallery_urls or ([image_url] if image_url else []),
            "badge": badge,
            "tags": tags or [],
            "specs": specs or {},
            "is_featured": is_featured,
            "is_active": True,
            "rating_avg": rating_avg,
        },
    )

    saved_variants: list[ProductVariant] = []
    for idx, v in enumerate(variants_data or []):
        variant, _ = ProductVariant.objects.update_or_create(
            sku=v["sku"],
            defaults={
                "product": product,
                "size": v.get("size", "Standard"),
                "color_name": v.get("color_name", "Classic"),
                "color_hex": v.get("color_hex", "#0F6B4E"),
                "mrp": Decimal(str(v["mrp"])),
                "selling_price": Decimal(str(v["selling_price"])),
                "is_default": v.get("is_default", idx == 0),
                "is_active": True,
            },
        )
        saved_variants.append(variant)

    return product, saved_variants


@transaction.atomic
def create_product_with_variant(
    *,
    title: str,
    category_slug: str,
    brand_slug: str,
    mrp: Decimal,
    selling_price: Decimal,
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
) -> tuple[Product, ProductVariant]:
    if selling_price > mrp:
        raise ValueError("Selling price cannot exceed MRP.")

    category = Category.objects.filter(slug=category_slug).first()
    if category is None:
        raise ValueError(f"Unknown category slug: {category_slug}")

    brand = Brand.objects.filter(slug=brand_slug).first()
    if brand is None:
        raise ValueError(f"Unknown brand slug: {brand_slug}")

    addons = feature_addons or []
    pricing = compute_feature_based_pricing(
        base_mrp=mrp,
        base_selling=selling_price,
        feature_addons=addons,
    )
    final_mrp = Decimal(str(pricing["mrp_inr"]))
    final_selling = Decimal(str(pricing["selling_price_inr"]))

    sequence_number = Product.objects.filter(category=category).count() + 1
    sku_prefix = build_product_prefix(
        category_slug=category.slug,
        brand_name=brand.name,
        sequence_number=sequence_number,
    )
    resolved_sku = sku.strip().upper() if sku and sku.strip() else build_variant_sku(
        category_slug=category.slug,
        brand_name=brand.name,
        sequence_number=sequence_number,
        color_name=color_name,
        size_label=size,
    )
    while ProductVariant.objects.filter(sku=resolved_sku).exists():
        if sku and sku.strip():
            raise ValueError(f"SKU '{resolved_sku}' already exists.")
        sequence_number += 1
        sku_prefix = build_product_prefix(
            category_slug=category.slug,
            brand_name=brand.name,
            sequence_number=sequence_number,
        )
        resolved_sku = build_variant_sku(
            category_slug=category.slug,
            brand_name=brand.name,
            sequence_number=sequence_number,
            color_name=color_name,
            size_label=size,
        )

    ean13 = generate_ean13_barcode(resolved_sku)

    base_slug = slugify(title)[:140] or "slicko-product"
    candidate_slug = base_slug
    suffix = 2
    while Product.objects.filter(slug=candidate_slug).exists():
        candidate_slug = f"{base_slug}-{suffix}"
        suffix += 1

    product = Product.objects.create(
        sku_prefix=sku_prefix,
        slug=candidate_slug,
        title=title,
        subtitle=subtitle,
        description=description,
        category=category,
        brand=brand,
        image_url=image_url,
        gallery_urls=[image_url] if image_url else [],
        badge=badge,
        tags=tags or [],
        specs=specs or {},
        feature_addons=addons,
        mrp_inr=final_mrp,
        selling_price_inr=final_selling,
        is_featured=is_featured,
        is_active=True,
    )
    variant = ProductVariant.objects.create(
        product=product,
        sku=resolved_sku,
        ean13=ean13,
        size=size,
        color_name=color_name,
        color_hex=color_hex,
        mrp=final_mrp,
        selling_price=final_selling,
        team_buy_price_inr=Decimal(str(pricing["team_buy_price_inr"])),
        emi_starting_monthly_inr=(
            Decimal(str(pricing["emi_starting_monthly_inr"]))
            if pricing["emi_starting_monthly_inr"] is not None
            else None
        ),
        slicko_coins_reward=int(pricing["slicko_coins_reward"] or 0),
        is_default=True,
        is_active=True,
    )
    return product, variant


@transaction.atomic
def create_review(
    *,
    product_slug: str,
    user_id: int,
    author_name: str,
    rating: int,
    title: str,
    comment: str,
    is_verified_purchase: bool = True,
) -> Review:
    product = Product.objects.select_for_update().filter(slug=product_slug, is_active=True).first()
    if product is None:
        raise ValueError("Product not found.")

    review = Review.objects.create(
        product=product,
        user_id=user_id,
        author_name=author_name,
        rating=rating,
        title=title,
        comment=comment,
        is_verified_purchase=is_verified_purchase,
    )
    recompute_product_rating(product_id=product.id)
    return review


def recompute_product_rating(*, product_id: int) -> None:
    agg = Review.objects.filter(product_id=product_id).aggregate(
        avg=Avg("rating"), count=Count("id")
    )
    count = agg["count"] or 0
    avg = Decimal(str(round(agg["avg"], 2))) if agg["avg"] is not None else Decimal("4.50")
    Product.objects.filter(id=product_id).update(rating_avg=avg, review_count=count)


def upsert_flash_deal(
    *,
    product_slug: str,
    headline: str,
    deal_price: Decimal,
    discount_percent: int,
    ends_at,
    variant_sku: str | None = None,
    badge_text: str = "FLASH DEAL",
    display_order: int = 0,
) -> FlashDeal:
    product = Product.objects.get(slug=product_slug)
    variant = (
        ProductVariant.objects.filter(sku=variant_sku, product=product).first()
        if variant_sku
        else product.variants.first()
    )
    deal, _ = FlashDeal.objects.update_or_create(
        product=product,
        headline=headline,
        defaults={
            "variant": variant,
            "badge_text": badge_text,
            "deal_price": deal_price,
            "discount_percent": discount_percent,
            "starts_at": timezone.now(),
            "ends_at": ends_at,
            "is_active": True,
            "display_order": display_order,
        },
    )
    return deal
