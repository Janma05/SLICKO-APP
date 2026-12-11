"""Slicko Django SKU Generator, Indian GS1 (890) EAN-13 Barcode & Feature-Pricing Engine."""

from __future__ import annotations

import hashlib
import re
from dataclasses import dataclass
from decimal import Decimal, ROUND_HALF_UP

CATEGORY_CODE_MAP: dict[str, str] = {
    "mens-clothing": "MNC",
    "womens-clothing": "WMC",
    "kids-baby": "KDB",
    "watches": "WTC",
    "footwear-shoes": "FTW",
    "bags-luggage": "BAG",
    "beauty": "BTY",
    "home-living": "HML",
    "babyshop": "BBY",
    "genz": "GNZ",
    "luxe": "LUX",
    "winterwear": "WNT",
    "night-maxi": "NMX",
    "sleepwear": "SLP",
    "loungewear": "LNG",
    "new-arrivals": "NEW",
    "bottomswear": "BTM",
    "maternity": "MAT",
    "kids-winter-wear": "KWN",
}

COLOR_CODE_MAP: dict[str, str] = {
    "white": "WHT",
    "triple white": "WHT",
    "black": "BLK",
    "obsidian black": "BLK",
    "navy": "NVY",
    "beige": "BEG",
    "cream": "CRM",
    "olive": "OLV",
    "tan": "TAN",
    "silver": "SLV",
    "rose": "ROS",
    "mint": "MNT",
    "gold": "GLD",
    "indigo": "IND",
    "grey": "GRY",
    "burgundy": "BRG",
    "charcoal": "CHR",
    "espresso": "ESP",
    "pastel": "PAS",
    "clear": "CLR",
}

SKU_PATTERN = re.compile(r"^SLK-[A-Z0-9]{3}-[A-Z0-9]{3}-\d{3}-[A-Z0-9]{3}-[A-Z0-9]{1,6}$")


@dataclass(frozen=True)
class ParsedSku:
    raw_sku: str
    category_code: str
    brand_code: str
    sequence: int
    color_code: str
    size_code: str


def normalize_token(raw: str, max_len: int = 3) -> str:
    cleaned = re.sub(r"[^A-Za-z0-9]", "", raw).upper()
    return (cleaned[:max_len] or "GEN").ljust(max_len, "X") if max_len == 3 else cleaned[:max_len]


def resolve_color_code(color_name: str) -> str:
    key = color_name.strip().lower()
    if key in COLOR_CODE_MAP:
        return COLOR_CODE_MAP[key]
    return normalize_token(key, max_len=3)


def resolve_size_code(size_label: str) -> str:
    cleaned = re.sub(r"[^A-Za-z0-9]", "", size_label).upper()
    return cleaned[:6] or "OS"


def build_product_prefix(*, category_slug: str, brand_name: str, sequence_number: int) -> str:
    cat_code = CATEGORY_CODE_MAP.get(category_slug, normalize_token(category_slug, 3))
    brand_code = normalize_token(brand_name, 3)
    return f"SLK-{cat_code}-{brand_code}-{sequence_number:03d}"


def build_variant_sku(
    *,
    category_slug: str,
    brand_name: str,
    sequence_number: int,
    color_name: str,
    size_label: str,
) -> str:
    prefix = build_product_prefix(
        category_slug=category_slug,
        brand_name=brand_name,
        sequence_number=sequence_number,
    )
    color_code = resolve_color_code(color_name)
    size_code = resolve_size_code(size_label)
    return f"{prefix}-{color_code}-{size_code}"


def parse_sku(sku: str) -> ParsedSku:
    normalized = sku.strip().upper()
    if not SKU_PATTERN.match(normalized):
        raise ValueError(f"Invalid Slicko SKU format: {sku}")
    _, cat_code, brand_code, seq_str, color_code, size_code = normalized.split("-")
    return ParsedSku(
        raw_sku=normalized,
        category_code=cat_code,
        brand_code=brand_code,
        sequence=int(seq_str),
        color_code=color_code,
        size_code=size_code,
    )


def generate_ean13_barcode(sku: str) -> str:
    """Generates a deterministic 13-digit Indian GS1 (890) EAN barcode from a SKU."""
    digest = hashlib.sha256(sku.encode("utf-8")).hexdigest()
    numeric_body = "890" + "".join(str(int(ch, 16) % 10) for ch in digest[:9])
    # Compute standard EAN-13 check digit
    total = sum(
        int(digit) * (3 if idx % 2 else 1) for idx, digit in enumerate(numeric_body)
    )
    check_digit = (10 - (total % 10)) % 10
    return f"{numeric_body}{check_digit}"


def compute_feature_based_pricing(
    *,
    base_mrp: Decimal,
    base_selling: Decimal,
    feature_addons: list[dict],
    variant_delta: Decimal = Decimal("0.00"),
) -> dict[str, Decimal | int | None]:
    """Calculates final variant MRP, selling price, Team-Buy price, EMI, and Slicko Coins."""
    addon_total = sum(
        (Decimal(str(item.get("value_add_inr", 0))) for item in feature_addons),
        Decimal("0.00"),
    )
    final_mrp = (base_mrp + addon_total + variant_delta).quantize(
        Decimal("1"), rounding=ROUND_HALF_UP
    )
    final_selling = (base_selling + addon_total + variant_delta).quantize(
        Decimal("1"), rounding=ROUND_HALF_UP
    )
    discount_pct = (
        int(((final_mrp - final_selling) / final_mrp * 100).quantize(Decimal("1")))
        if final_mrp > final_selling
        else 0
    )
    team_buy_price = (final_selling * Decimal("0.80")).quantize(
        Decimal("1"), rounding=ROUND_HALF_UP
    )
    emi_monthly = (
        (final_selling / Decimal("12")).quantize(Decimal("1"), rounding=ROUND_HALF_UP)
        if final_selling >= Decimal("3000")
        else None
    )
    coins_reward = int((final_selling * Decimal("0.05")).quantize(Decimal("1")))

    return {
        "mrp_inr": final_mrp,
        "selling_price_inr": final_selling,
        "discount_percent": discount_pct,
        "team_buy_price_inr": team_buy_price,
        "emi_starting_monthly_inr": emi_monthly,
        "slicko_coins_reward": coins_reward,
    }
