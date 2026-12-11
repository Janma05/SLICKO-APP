from dataclasses import dataclass
from decimal import Decimal, ROUND_HALF_UP

from django.utils import timezone

from modules.cart.models import Cart, Coupon
from modules.catalog import selectors as catalog_selectors
from modules.inventory import selectors as inventory_selectors

GST_RATE = Decimal("0.18")
EXPRESS_DELIVERY_FEE_INR = Decimal("99.00")
STANDARD_DELIVERY_FEE_INR = Decimal("0.00")


def _money(value: Decimal) -> Decimal:
    return value.quantize(Decimal("0.01"), rounding=ROUND_HALF_UP)


@dataclass(frozen=True)
class CartLineDTO:
    variant_id: int
    product_slug: str
    product_title: str
    brand_name: str
    sku: str
    size: str
    color_name: str
    color_hex: str
    image_url: str
    quantity: int
    mrp: Decimal
    unit_price: Decimal
    line_mrp_total: Decimal
    line_total: Decimal
    available_qty: int
    in_stock: bool


@dataclass(frozen=True)
class CartSummaryDTO:
    cart_id: int
    user_id: int | None
    session_key: str | None
    items: list[CartLineDTO]
    item_count: int
    mrp_total: Decimal
    subtotal: Decimal
    catalog_savings: Decimal
    coupon_code: str
    coupon_description: str
    coupon_discount: Decimal
    taxable_amount: Decimal
    gst_rate_percent: int
    gst_amount: Decimal
    delivery_speed: str
    delivery_fee: Decimal
    grand_total: Decimal
    total_savings: Decimal


def get_active_coupon(code: str) -> Coupon | None:
    normalized = (code or "").strip().upper()
    if not normalized:
        return None
    coupon = Coupon.objects.filter(code=normalized, is_active=True).first()
    if coupon is None:
        return None
    if coupon.expires_at and coupon.expires_at <= timezone.now():
        return None
    return coupon


def list_active_coupons() -> list[Coupon]:
    now = timezone.now()
    coupons = Coupon.objects.filter(is_active=True).order_by("code")
    return [c for c in coupons if c.expires_at is None or c.expires_at > now]


def compute_coupon_discount(coupon: Coupon | None, subtotal: Decimal) -> Decimal:
    if coupon is None or subtotal <= Decimal("0.00"):
        return Decimal("0.00")
    if subtotal < coupon.min_order_inr:
        return Decimal("0.00")
    if coupon.discount_type == Coupon.DiscountType.FLAT:
        discount = coupon.discount_value
    else:
        discount = _money(subtotal * (coupon.discount_value / Decimal("100")))
        if coupon.max_discount_inr is not None:
            discount = min(discount, coupon.max_discount_inr)
    return _money(min(discount, subtotal))


def get_cart_for_actor(*, user_id: int | None = None, session_key: str | None = None) -> Cart | None:
    if user_id:
        return Cart.objects.prefetch_related("items").filter(user_id=user_id).first()
    if session_key:
        return Cart.objects.prefetch_related("items").filter(session_key=session_key).first()
    return None


def build_cart_summary(cart: Cart) -> CartSummaryDTO:
    raw_items = list(cart.items.all())
    variant_ids = [item.variant_id for item in raw_items]
    variant_map = catalog_selectors.get_variant_snapshots_map(variant_ids)
    stock_map = inventory_selectors.get_stock_map(variant_ids)

    lines: list[CartLineDTO] = []
    mrp_total = Decimal("0.00")
    subtotal = Decimal("0.00")
    item_count = 0

    for item in raw_items:
        snap = variant_map.get(item.variant_id)
        if snap is None or not snap.is_active:
            continue
        stock = stock_map.get(item.variant_id)
        available_qty = stock.available_qty if stock else 0
        line_mrp = _money(snap.mrp * item.quantity)
        line_total = _money(snap.selling_price * item.quantity)
        mrp_total += line_mrp
        subtotal += line_total
        item_count += item.quantity

        lines.append(
            CartLineDTO(
                variant_id=snap.variant_id,
                product_slug=snap.product_slug,
                product_title=snap.product_title,
                brand_name=snap.brand_name,
                sku=snap.sku,
                size=snap.size,
                color_name=snap.color_name,
                color_hex=snap.color_hex,
                image_url=snap.image_url,
                quantity=item.quantity,
                mrp=snap.mrp,
                unit_price=snap.selling_price,
                line_mrp_total=line_mrp,
                line_total=line_total,
                available_qty=available_qty,
                in_stock=available_qty >= item.quantity,
            )
        )

    coupon = get_active_coupon(cart.coupon_code) if cart.coupon_code else None
    coupon_discount = compute_coupon_discount(coupon, subtotal)
    applied_coupon_code = coupon.code if coupon and coupon_discount > Decimal("0.00") else ""
    applied_coupon_desc = coupon.description if applied_coupon_code else ""

    taxable_amount = _money(max(Decimal("0.00"), subtotal - coupon_discount))
    gst_amount = _money(taxable_amount * GST_RATE) if taxable_amount > Decimal("0.00") else Decimal("0.00")

    if not lines:
        delivery_fee = Decimal("0.00")
    elif cart.delivery_speed == Cart.DeliverySpeed.EXPRESS:
        delivery_fee = EXPRESS_DELIVERY_FEE_INR
    else:
        delivery_fee = STANDARD_DELIVERY_FEE_INR

    grand_total = _money(taxable_amount + gst_amount + delivery_fee)
    catalog_savings = _money(max(Decimal("0.00"), mrp_total - subtotal))
    total_savings = _money(catalog_savings + coupon_discount)

    return CartSummaryDTO(
        cart_id=cart.id,
        user_id=cart.user_id,
        session_key=cart.session_key,
        items=lines,
        item_count=item_count,
        mrp_total=_money(mrp_total),
        subtotal=_money(subtotal),
        catalog_savings=catalog_savings,
        coupon_code=applied_coupon_code,
        coupon_description=applied_coupon_desc,
        coupon_discount=coupon_discount,
        taxable_amount=taxable_amount,
        gst_rate_percent=18,
        gst_amount=gst_amount,
        delivery_speed=cart.delivery_speed,
        delivery_fee=delivery_fee,
        grand_total=grand_total,
        total_savings=total_savings,
    )
