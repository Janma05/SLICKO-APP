from decimal import Decimal
import uuid

from django.db import transaction

from modules.cart.models import Cart, CartItem, Coupon
from modules.cart.selectors import (
    CartSummaryDTO,
    build_cart_summary,
    compute_coupon_discount,
    get_active_coupon,
)
from modules.catalog import selectors as catalog_selectors
from modules.inventory import selectors as inventory_selectors


def get_or_create_cart(*, user_id: int | None = None, session_key: str | None = None) -> Cart:
    if user_id:
        cart, _ = Cart.objects.get_or_create(user_id=user_id)
        return cart
    resolved_session = (session_key or "").strip() or f"slk-guest-{uuid.uuid4().hex[:16]}"
    cart, _ = Cart.objects.get_or_create(session_key=resolved_session)
    return cart


@transaction.atomic
def add_or_update_item(
    *,
    cart: Cart,
    variant_id: int,
    quantity: int,
    increment: bool = False,
) -> CartSummaryDTO:
    snapshot = catalog_selectors.get_variant_snapshot(variant_id)
    if snapshot is None or not snapshot.is_active:
        raise ValueError("Selected product variant does not exist or is inactive.")

    existing = CartItem.objects.filter(cart=cart, variant_id=variant_id).first()
    target_qty = (existing.quantity + quantity) if (increment and existing) else quantity

    if target_qty <= 0:
        if existing:
            existing.delete()
        return build_cart_summary(cart)

    stock = inventory_selectors.get_stock_snapshot(variant_id)
    if stock is None or stock.available_qty < target_qty:
        avail = stock.available_qty if stock else 0
        raise ValueError(
            f"Only {avail} unit(s) available for {snapshot.product_title} ({snapshot.sku})."
        )

    CartItem.objects.update_or_create(
        cart=cart,
        variant_id=variant_id,
        defaults={"quantity": target_qty},
    )
    cart.save(update_fields=["updated_at"])
    return build_cart_summary(cart)


@transaction.atomic
def remove_item(*, cart: Cart, variant_id: int) -> CartSummaryDTO:
    CartItem.objects.filter(cart=cart, variant_id=variant_id).delete()
    cart.save(update_fields=["updated_at"])
    return build_cart_summary(cart)


@transaction.atomic
def apply_coupon(*, cart: Cart, code: str) -> CartSummaryDTO:
    normalized = (code or "").strip().upper()
    if not normalized:
        cart.coupon_code = ""
        cart.save(update_fields=["coupon_code", "updated_at"])
        return build_cart_summary(cart)

    coupon = get_active_coupon(normalized)
    if coupon is None:
        raise ValueError(f"Coupon '{normalized}' is invalid or expired.")

    summary = build_cart_summary(cart)
    if summary.subtotal < coupon.min_order_inr:
        raise ValueError(
            f"Coupon '{coupon.code}' requires a minimum cart subtotal of ₹{coupon.min_order_inr}."
        )
    if compute_coupon_discount(coupon, summary.subtotal) <= Decimal("0.00"):
        raise ValueError(f"Coupon '{coupon.code}' cannot be applied to an empty cart.")

    cart.coupon_code = coupon.code
    cart.save(update_fields=["coupon_code", "updated_at"])
    return build_cart_summary(cart)


@transaction.atomic
def set_delivery_speed(*, cart: Cart, delivery_speed: str) -> CartSummaryDTO:
    valid = {choice for choice, _ in Cart.DeliverySpeed.choices}
    normalized = (delivery_speed or "").strip().upper()
    if normalized not in valid:
        raise ValueError("Delivery speed must be STANDARD or EXPRESS.")
    cart.delivery_speed = normalized
    cart.save(update_fields=["delivery_speed", "updated_at"])
    return build_cart_summary(cart)


@transaction.atomic
def merge_guest_cart_into_user(*, session_key: str, user_id: int) -> None:
    """Merge guest X-Cart-Session items, coupon, and delivery choice into user's cart on login."""
    if not session_key or not user_id:
        return

    guest_cart = (
        Cart.objects.prefetch_related("items").filter(session_key=session_key).first()
    )
    if guest_cart is None:
        return

    user_cart, _ = Cart.objects.get_or_create(user_id=user_id)
    guest_items = list(guest_cart.items.all())

    for g_item in guest_items:
        existing = CartItem.objects.filter(
            cart=user_cart, variant_id=g_item.variant_id
        ).first()
        merged_qty = (existing.quantity + g_item.quantity) if existing else g_item.quantity
        stock = inventory_selectors.get_stock_snapshot(g_item.variant_id)
        if stock and stock.available_qty > 0:
            merged_qty = min(merged_qty, stock.available_qty)
        CartItem.objects.update_or_create(
            cart=user_cart,
            variant_id=g_item.variant_id,
            defaults={"quantity": merged_qty},
        )

    if guest_cart.coupon_code and not user_cart.coupon_code:
        user_cart.coupon_code = guest_cart.coupon_code
    if guest_cart.delivery_speed == Cart.DeliverySpeed.EXPRESS:
        user_cart.delivery_speed = Cart.DeliverySpeed.EXPRESS
    user_cart.save(update_fields=["coupon_code", "delivery_speed", "updated_at"])
    guest_cart.delete()


@transaction.atomic
def clear_cart(*, user_id: int | None = None, session_key: str | None = None) -> None:
    cart = None
    if user_id:
        cart = Cart.objects.filter(user_id=user_id).first()
    elif session_key:
        cart = Cart.objects.filter(session_key=session_key).first()
    if cart is None:
        return
    cart.items.all().delete()
    cart.coupon_code = ""
    cart.delivery_speed = Cart.DeliverySpeed.STANDARD
    cart.save(update_fields=["coupon_code", "delivery_speed", "updated_at"])


def upsert_coupon(
    *,
    code: str,
    description: str,
    discount_type: str,
    discount_value: Decimal,
    min_order_inr: Decimal = Decimal("0.00"),
    max_discount_inr: Decimal | None = None,
    is_active: bool = True,
) -> Coupon:
    coupon, _ = Coupon.objects.update_or_create(
        code=code.strip().upper(),
        defaults={
            "description": description,
            "discount_type": discount_type,
            "discount_value": discount_value,
            "min_order_inr": min_order_inr,
            "max_discount_inr": max_discount_inr,
            "is_active": is_active,
        },
    )
    return coupon
