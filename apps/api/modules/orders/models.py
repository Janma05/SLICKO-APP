from decimal import Decimal
import secrets

from django.db import models
from django.utils import timezone


def generate_order_number() -> str:
    """Generate a Slicko order identifier formatted like #SLK28474."""
    return f"#SLK{10000 + secrets.randbelow(90000)}"


class Order(models.Model):
    class Status(models.TextChoices):
        PENDING_PAYMENT = "PENDING_PAYMENT", "Pending Payment"
        PROCESSING = "PROCESSING", "Processing"
        SHIPPED = "SHIPPED", "Shipped"
        OUT_FOR_DELIVERY = "OUT_FOR_DELIVERY", "Out for Delivery"
        DELIVERED = "DELIVERED", "Delivered"
        CANCELLED = "CANCELLED", "Cancelled"

    order_number = models.CharField(
        max_length=24, unique=True, db_index=True, default=generate_order_number
    )
    user_id = models.BigIntegerField(db_index=True)
    customer_name = models.CharField(max_length=120)
    customer_email = models.EmailField()
    customer_phone = models.CharField(max_length=24, blank=True, default="")
    status = models.CharField(
        max_length=24,
        choices=Status.choices,
        default=Status.PENDING_PAYMENT,
        db_index=True,
    )
    mrp_total = models.DecimalField(max_digits=12, decimal_places=2, default=Decimal("0.00"))
    subtotal = models.DecimalField(max_digits=12, decimal_places=2, default=Decimal("0.00"))
    coupon_code = models.CharField(max_length=32, blank=True, default="")
    coupon_discount = models.DecimalField(
        max_digits=12, decimal_places=2, default=Decimal("0.00")
    )
    gst_amount = models.DecimalField(max_digits=12, decimal_places=2, default=Decimal("0.00"))
    delivery_speed = models.CharField(max_length=16, default="STANDARD")
    delivery_fee = models.DecimalField(max_digits=10, decimal_places=2, default=Decimal("0.00"))
    cod_fee = models.DecimalField(max_digits=10, decimal_places=2, default=Decimal("0.00"))
    grand_total = models.DecimalField(max_digits=12, decimal_places=2, default=Decimal("0.00"))
    payment_method = models.CharField(max_length=24, blank=True, default="")
    address_snapshot = models.JSONField(default=dict)
    courier_partner = models.CharField(max_length=80, blank=True, default="BlueDart Express")
    tracking_number = models.CharField(max_length=64, blank=True, default="")
    delivery_otp = models.CharField(max_length=6, blank=True, default="")
    estimated_delivery_at = models.DateTimeField(null=True, blank=True)
    created_at = models.DateTimeField(default=timezone.now, db_index=True)
    updated_at = models.DateTimeField(auto_now=True)

    class Meta:
        db_table = "orders_orders"
        ordering = ["-created_at"]

    def __str__(self) -> str:
        return f"{self.order_number} ({self.status})"


class OrderItem(models.Model):
    order = models.ForeignKey(Order, on_delete=models.CASCADE, related_name="items")
    variant_id = models.BigIntegerField(db_index=True)
    product_slug = models.CharField(max_length=160)
    product_title = models.CharField(max_length=200)
    brand_name = models.CharField(max_length=120, blank=True, default="")
    sku = models.CharField(max_length=64)
    size = models.CharField(max_length=32, default="Standard")
    color_name = models.CharField(max_length=64, default="Classic")
    image_url = models.URLField(blank=True, default="")
    quantity = models.PositiveIntegerField(default=1)
    mrp = models.DecimalField(max_digits=10, decimal_places=2)
    unit_price = models.DecimalField(max_digits=10, decimal_places=2)
    line_total = models.DecimalField(max_digits=12, decimal_places=2)

    class Meta:
        db_table = "orders_order_items"
        ordering = ["id"]

    def __str__(self) -> str:
        return f"{self.order.order_number} - {self.sku} x{self.quantity}"


class OrderStatusEvent(models.Model):
    """Immutable append-only status timeline record for an Order."""

    order = models.ForeignKey(Order, on_delete=models.CASCADE, related_name="timeline")
    status = models.CharField(max_length=24, choices=Order.Status.choices)
    title = models.CharField(max_length=120)
    note = models.CharField(max_length=280, blank=True, default="")
    location = models.CharField(
        max_length=120, blank=True, default="Bengaluru Fulfillment Hub"
    )
    actor = models.CharField(max_length=80, blank=True, default="system")
    occurred_at = models.DateTimeField(default=timezone.now, db_index=True)

    class Meta:
        db_table = "orders_status_events"
        ordering = ["occurred_at", "id"]

    def save(self, *args, **kwargs):
        if self.pk is not None:
            raise ValueError("OrderStatusEvent records are immutable and cannot be modified.")
        return super().save(*args, **kwargs)

    def __str__(self) -> str:
        return f"{self.order.order_number} -> {self.status}"
