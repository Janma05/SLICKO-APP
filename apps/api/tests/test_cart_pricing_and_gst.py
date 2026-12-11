from decimal import Decimal

import pytest

from modules.cart import selectors as cart_selectors
from modules.cart import services as cart_services


@pytest.mark.django_db
def test_slicko10_coupon_express_delivery_and_18_percent_gst_rounding(
    demo_user,
    seeded_coupons,
    make_product_variant,
):
    _, variant = make_product_variant(
        slug="nike-af1-gst",
        sku="NIKE-AF1-GST-01",
        mrp=Decimal("5999.00"),
        selling_price=Decimal("2499.00"),
        stock=10,
    )

    cart = cart_services.get_or_create_cart(user_id=demo_user.id)
    cart_services.add_or_update_item(
        cart=cart, variant_id=variant.id, quantity=1, increment=False
    )
    cart_services.apply_coupon(cart=cart, code="SLICKO10")
    summary = cart_services.set_delivery_speed(cart=cart, delivery_speed="EXPRESS")

    # Subtotal = 2499.00, SLICKO10 = -250.00 -> taxable = 2249.00
    # 18% GST on 2249.00 = 404.82 (ROUND_HALF_UP)
    # Express Delivery = 99.00
    # Grand Total = 2249.00 + 404.82 + 99.00 = 2752.82
    assert summary.mrp_total == Decimal("5999.00")
    assert summary.subtotal == Decimal("2499.00")
    assert summary.coupon_code == "SLICKO10"
    assert summary.coupon_discount == Decimal("250.00")
    assert summary.taxable_amount == Decimal("2249.00")
    assert summary.gst_rate_percent == 18
    assert summary.gst_amount == Decimal("404.82")
    assert summary.delivery_fee == Decimal("99.00")
    assert summary.grand_total == Decimal("2752.82")
    assert summary.total_savings == Decimal("3750.00")


@pytest.mark.django_db
def test_coupon_enforces_minimum_order_threshold(
    demo_user,
    seeded_coupons,
    make_product_variant,
):
    _, cheap_variant = make_product_variant(
        slug="socks-pack-low",
        sku="SOCKS-399",
        mrp=Decimal("599.00"),
        selling_price=Decimal("399.00"),
        stock=15,
    )
    cart = cart_services.get_or_create_cart(user_id=demo_user.id)
    cart_services.add_or_update_item(
        cart=cart, variant_id=cheap_variant.id, quantity=1, increment=False
    )

    with pytest.raises(ValueError, match="minimum cart subtotal"):
        cart_services.apply_coupon(cart=cart, code="SLICKO10")

    # Standard delivery remains free
    summary = cart_selectors.build_cart_summary(cart)
    assert summary.delivery_fee == Decimal("0.00")
    assert summary.coupon_discount == Decimal("0.00")
    assert summary.gst_amount == Decimal("71.82")


@pytest.mark.django_db
def test_guest_cart_merges_into_user_cart_on_login(
    demo_user,
    seeded_coupons,
    make_product_variant,
):
    _, variant_a = make_product_variant(
        slug="nike-merge-a",
        sku="NIKE-MERGE-A",
        mrp=Decimal("5999.00"),
        selling_price=Decimal("2499.00"),
        stock=10,
    )
    _, variant_b = make_product_variant(
        slug="boat-merge-b",
        sku="BOAT-MERGE-B",
        mrp=Decimal("4490.00"),
        selling_price=Decimal("1299.00"),
        stock=10,
    )

    # User already has 1x variant_a in persistent cart
    user_cart = cart_services.get_or_create_cart(user_id=demo_user.id)
    cart_services.add_or_update_item(
        cart=user_cart, variant_id=variant_a.id, quantity=1, increment=False
    )

    # Guest adds 1x variant_a + 2x variant_b + SLICKO10 + EXPRESS under X-Cart-Session
    guest_session = "slk-guest-merge-test-001"
    guest_cart = cart_services.get_or_create_cart(session_key=guest_session)
    cart_services.add_or_update_item(
        cart=guest_cart, variant_id=variant_a.id, quantity=1, increment=False
    )
    cart_services.add_or_update_item(
        cart=guest_cart, variant_id=variant_b.id, quantity=2, increment=False
    )
    cart_services.apply_coupon(cart=guest_cart, code="SLICKO10")
    cart_services.set_delivery_speed(cart=guest_cart, delivery_speed="EXPRESS")

    # Merge guest session into authenticated user
    cart_services.merge_guest_cart_into_user(
        session_key=guest_session, user_id=demo_user.id
    )

    assert cart_selectors.get_cart_for_actor(session_key=guest_session) is None
    merged_cart = cart_selectors.get_cart_for_actor(user_id=demo_user.id)
    summary = cart_selectors.build_cart_summary(merged_cart)

    qty_by_variant = {line.variant_id: line.quantity for line in summary.items}
    assert qty_by_variant[variant_a.id] == 2
    assert qty_by_variant[variant_b.id] == 2
    assert summary.coupon_code == "SLICKO10"
    assert summary.delivery_speed == "EXPRESS"
    assert summary.delivery_fee == Decimal("99.00")
