from decimal import Decimal

from django.db import models
from django.utils import timezone


class Coupon(models.Model):
    class DiscountType(models.TextChoices):
        FLAT = "FLAT", "Flat INR Off"
        PERCENT = "PERCENT", "Percentage Off"

    code = models.CharField(max_length=32, unique=True, db_index=True)
    description = models.CharField(max_length=200, blank=True, default="")
    discount_type = models.CharField(
        max_length=16, choices=DiscountType.choices, default=DiscountType.FLAT
    )
    discount_value = models.DecimalField(max_digits=10, decimal_places=2)
    max_discount_inr = models.DecimalField(
        max_digits=10, decimal_places=2, null=True, blank=True
    )
    min_order_inr = models.DecimalField(
        max_digits=10, decimal_places=2, default=Decimal("0.00")
    )
    is_active = models.BooleanField(default=True)
    expires_at = models.DateTimeField(null=True, blank=True)
    created_at = models.DateTimeField(default=timezone.now)

    class Meta:
        db_table = "cart_coupons"
        ordering = ["code"]

    def __str__(self) -> str:
        return self.code


class Cart(models.Model):
    class DeliverySpeed(models.TextChoices):
        STANDARD = "STANDARD", "Standard (Free)"
        EXPRESS = "EXPRESS", "Express (₹99)"

    user_id = models.BigIntegerField(null=True, blank=True, unique=True, db_index=True)
    session_key = models.CharField(
        max_length=128, null=True, blank=True, unique=True, db_index=True
    )
    coupon_code = models.CharField(max_length=32, blank=True, default="")
    delivery_speed = models.CharField(
        max_length=16,
        choices=DeliverySpeed.choices,
        default=DeliverySpeed.STANDARD,
    )
    created_at = models.DateTimeField(default=timezone.now)
    updated_at = models.DateTimeField(auto_now=True)

    class Meta:
        db_table = "cart_carts"

    def __str__(self) -> str:
        owner = f"user:{self.user_id}" if self.user_id else f"session:{self.session_key}"
        return f"Cart({owner})"


class CartItem(models.Model):
    cart = models.ForeignKey(Cart, on_delete=models.CASCADE, related_name="items")
    variant_id = models.BigIntegerField(db_index=True)
    quantity = models.PositiveIntegerField(default=1)
    added_at = models.DateTimeField(default=timezone.now)
    updated_at = models.DateTimeField(auto_now=True)

    class Meta:
        db_table = "cart_items"
        unique_together = [("cart", "variant_id")]
        ordering = ["added_at", "id"]

    def __str__(self) -> str:
        return f"CartItem(cart={self.cart_id}, variant={self.variant_id}, qty={self.quantity})"
