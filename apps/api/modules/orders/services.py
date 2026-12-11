from dataclasses import asdict
from datetime import timedelta
from decimal import Decimal
import secrets

from django.db import transaction
from django.utils import timezone

from modules.cart import selectors as cart_selectors
from modules.cart import services as cart_services
from modules.inventory import services as inventory_services
from modules.orders.models import (
    Order,
    OrderItem,
    OrderStatusEvent,
    generate_order_number,
)
from modules.orders.selectors import _normalize_order_number
from modules.users import selectors as users_selectors

ALLOWED_TRANSITIONS: dict[str, set[str]] = {
    Order.Status.PENDING_PAYMENT: {Order.Status.PROCESSING, Order.Status.CANCELLED},
    Order.Status.PROCESSING: {Order.Status.SHIPPED, Order.Status.CANCELLED},
    Order.Status.SHIPPED: {Order.Status.OUT_FOR_DELIVERY},
    Order.Status.OUT_FOR_DELIVERY: {Order.Status.DELIVERED},
    Order.Status.DELIVERED: set(),
    Order.Status.CANCELLED: set(),
}

STATUS_DEFAULT_TITLES: dict[str, str] = {
    Order.Status.PENDING_PAYMENT: "Order Created — Awaiting Payment",
    Order.Status.PROCESSING: "Payment Confirmed & Packing at Hub",
    Order.Status.SHIPPED: "Dispatched via Courier Partner",
    Order.Status.OUT_FOR_DELIVERY: "Out for Delivery in Bengaluru",
    Order.Status.DELIVERED: "Delivered Safely",
    Order.Status.CANCELLED: "Order Cancelled",
}


def _unique_order_number() -> str:
    for _ in range(20):
        candidate = generate_order_number()
        if not Order.objects.filter(order_number=candidate).exists():
            return candidate
    return f"#SLK{secrets.randbelow(900000) + 100000}"


def _generate_delivery_otp() -> str:
    return f"{1000 + secrets.randbelow(9000)}"


def _generate_tracking_number(order_number: str) -> str:
    digits = order_number.replace("#SLK", "")
    return f"BD-BLR-{digits}-{secrets.randbelow(90) + 10}"


@transaction.atomic
def create_order_from_cart(
    *,
    user_id: int,
    customer_name: str,
    customer_email: str,
    customer_phone: str = "",
    address_id: int | None = None,
    address_override: dict | None = None,
) -> Order:
    """
    Lock cart pricing, reserve inventory atomically via inventory.services.reserve_stock(),
    create Order + OrderItems + initial immutable OrderStatusEvent, and clear the user cart.
    """
    cart = cart_selectors.get_cart_for_actor(user_id=user_id)
    if cart is None:
        raise ValueError("Your cart is empty.")

    summary = cart_selectors.build_cart_summary(cart)
    if not summary.items:
        raise ValueError("Your cart has no active items to check out.")

    if address_override:
        address_snapshot = dict(address_override)
    else:
        addr = users_selectors.get_address_snapshot(
            user_id=user_id, address_id=address_id
        )
        if addr is None:
            raise ValueError("A delivery address is required before checkout.")
        address_snapshot = asdict(addr)

    reservation_payload = [
        {"variant_id": line.variant_id, "quantity": line.quantity}
        for line in summary.items
    ]
    inventory_services.reserve_stock(reservation_payload)

    order_number = _unique_order_number()
    eta_days = 1 if summary.delivery_speed == "EXPRESS" else 3
    order = Order.objects.create(
        order_number=order_number,
        user_id=user_id,
        customer_name=customer_name,
        customer_email=customer_email,
        customer_phone=customer_phone,
        status=Order.Status.PENDING_PAYMENT,
        mrp_total=summary.mrp_total,
        subtotal=summary.subtotal,
        coupon_code=summary.coupon_code,
        coupon_discount=summary.coupon_discount,
        gst_amount=summary.gst_amount,
        delivery_speed=summary.delivery_speed,
        delivery_fee=summary.delivery_fee,
        cod_fee=Decimal("0.00"),
        grand_total=summary.grand_total,
        address_snapshot=address_snapshot,
        courier_partner="BlueDart Express" if summary.delivery_speed == "EXPRESS" else "Slicko Logistics",
        tracking_number=_generate_tracking_number(order_number),
        delivery_otp=_generate_delivery_otp(),
        estimated_delivery_at=timezone.now() + timedelta(days=eta_days),
    )

    OrderItem.objects.bulk_create(
        [
            OrderItem(
                order=order,
                variant_id=line.variant_id,
                product_slug=line.product_slug,
                product_title=line.product_title,
                brand_name=line.brand_name,
                sku=line.sku,
                size=line.size,
                color_name=line.color_name,
                image_url=line.image_url,
                quantity=line.quantity,
                mrp=line.mrp,
                unit_price=line.unit_price,
                line_total=line.line_total,
            )
            for line in summary.items
        ]
    )

    OrderStatusEvent.objects.create(
        order=order,
        status=Order.Status.PENDING_PAYMENT,
        title=STATUS_DEFAULT_TITLES[Order.Status.PENDING_PAYMENT],
        note="Inventory reserved for 15 minutes pending payment confirmation.",
        location=f"Bengaluru PIN {address_snapshot.get('pin_code', '560041')}",
        actor=f"user:{user_id}",
    )

    cart_services.clear_cart(user_id=user_id)
    return Order.objects.prefetch_related("items", "timeline").get(pk=order.pk)


@transaction.atomic
def attach_payment_method_and_cod_fee(
    *,
    order_number: str,
    payment_method: str,
    cod_fee_inr: Decimal = Decimal("0.00"),
) -> Order:
    normalized = _normalize_order_number(order_number)
    order = Order.objects.select_for_update().get(order_number=normalized)
    delta_cod = cod_fee_inr - order.cod_fee
    order.payment_method = payment_method
    order.cod_fee = cod_fee_inr
    order.grand_total = order.grand_total + delta_cod
    order.save(update_fields=["payment_method", "cod_fee", "grand_total", "updated_at"])
    return order


@transaction.atomic
def transition_order_status(
    *,
    order_number: str,
    new_status: str,
    note: str = "",
    location: str = "Bengaluru Fulfillment Hub",
    actor: str = "system",
    courier_partner: str | None = None,
    tracking_number: str | None = None,
) -> Order:
    normalized_num = _normalize_order_number(order_number)
    target_status = (new_status or "").strip().upper()
    valid_statuses = {choice for choice, _ in Order.Status.choices}
    if target_status not in valid_statuses:
        raise ValueError(f"Unsupported order status: {new_status}")

    order = (
        Order.objects.select_for_update()
        .prefetch_related("items")
        .filter(order_number=normalized_num)
        .first()
    )
    if order is None:
        raise ValueError(f"Order {normalized_num} not found.")

    if order.status == target_status:
        return Order.objects.prefetch_related("items", "timeline").get(pk=order.pk)

    allowed = ALLOWED_TRANSITIONS.get(order.status, set())
    if target_status not in allowed:
        raise ValueError(
            f"Cannot transition order {order.order_number} from {order.status} to {target_status}."
        )

    previous_status = order.status
    order.status = target_status
    update_fields = ["status", "updated_at"]
    if courier_partner:
        order.courier_partner = courier_partner
        update_fields.append("courier_partner")
    if tracking_number:
        order.tracking_number = tracking_number
        update_fields.append("tracking_number")
    order.save(update_fields=update_fields)

    if (
        target_status == Order.Status.CANCELLED
        and previous_status == Order.Status.PENDING_PAYMENT
    ):
        release_items = [(item.variant_id, item.quantity) for item in order.items.all()]
        inventory_services.release_reserved_stock(release_items)

    OrderStatusEvent.objects.create(
        order=order,
        status=target_status,
        title=STATUS_DEFAULT_TITLES.get(target_status, target_status.title()),
        note=note or f"Status updated from {previous_status} to {target_status}.",
        location=location,
        actor=actor,
    )
    return Order.objects.prefetch_related("items", "timeline").get(pk=order.pk)


@transaction.atomic
def seed_sample_order(
    *,
    order_number: str,
    user_id: int,
    customer_name: str,
    customer_email: str,
    customer_phone: str,
    status: str,
    payment_method: str,
    address_snapshot: dict,
    items_data: list[dict],
    timeline_steps: list[tuple[str, str, str]],
    created_at,
    coupon_code: str = "",
    coupon_discount: Decimal = Decimal("0.00"),
    delivery_speed: str = "STANDARD",
    delivery_fee: Decimal = Decimal("0.00"),
    cod_fee: Decimal = Decimal("0.00"),
) -> Order:
    """Idempotent seed helper for creating historical sample orders via orders.services."""
    normalized = _normalize_order_number(order_number)
    existing = Order.objects.filter(order_number=normalized).first()
    if existing is not None:
        return existing

    mrp_total = sum(Decimal(str(i["mrp"])) * i["quantity"] for i in items_data)
    subtotal = sum(Decimal(str(i["unit_price"])) * i["quantity"] for i in items_data)
    taxable = max(Decimal("0.00"), subtotal - coupon_discount)
    gst_amount = (taxable * Decimal("0.18")).quantize(Decimal("0.01"))
    grand_total = (taxable + gst_amount + delivery_fee + cod_fee).quantize(Decimal("0.01"))

    order = Order.objects.create(
        order_number=normalized,
        user_id=user_id,
        customer_name=customer_name,
        customer_email=customer_email,
        customer_phone=customer_phone,
        status=status,
        mrp_total=mrp_total,
        subtotal=subtotal,
        coupon_code=coupon_code,
        coupon_discount=coupon_discount,
        gst_amount=gst_amount,
        delivery_speed=delivery_speed,
        delivery_fee=delivery_fee,
        cod_fee=cod_fee,
        grand_total=grand_total,
        payment_method=payment_method,
        address_snapshot=address_snapshot,
        courier_partner="BlueDart Express",
        tracking_number=_generate_tracking_number(normalized),
        delivery_otp="4829",
        estimated_delivery_at=created_at + timedelta(days=2),
        created_at=created_at,
    )

    OrderItem.objects.bulk_create(
        [
            OrderItem(
                order=order,
                variant_id=item["variant_id"],
                product_slug=item["product_slug"],
                product_title=item["product_title"],
                brand_name=item.get("brand_name", ""),
                sku=item["sku"],
                size=item.get("size", "Standard"),
                color_name=item.get("color_name", "Classic"),
                image_url=item.get("image_url", ""),
                quantity=item["quantity"],
                mrp=Decimal(str(item["mrp"])),
                unit_price=Decimal(str(item["unit_price"])),
                line_total=(Decimal(str(item["unit_price"])) * item["quantity"]).quantize(
                    Decimal("0.01")
                ),
            )
            for item in items_data
        ]
    )

    for idx, (step_status, note, location) in enumerate(timeline_steps):
        OrderStatusEvent.objects.create(
            order=order,
            status=step_status,
            title=STATUS_DEFAULT_TITLES.get(step_status, step_status),
            note=note,
            location=location,
            actor="seed_engine",
            occurred_at=created_at + timedelta(hours=idx * 4),
        )

    return order
