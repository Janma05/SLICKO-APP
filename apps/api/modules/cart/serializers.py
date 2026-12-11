from rest_framework import serializers

from modules.cart.models import Cart, Coupon


class CartLineSerializer(serializers.Serializer):
    variant_id = serializers.IntegerField()
    product_slug = serializers.CharField()
    product_title = serializers.CharField()
    brand_name = serializers.CharField()
    sku = serializers.CharField()
    size = serializers.CharField()
    color_name = serializers.CharField()
    color_hex = serializers.CharField()
    image_url = serializers.CharField()
    quantity = serializers.IntegerField()
    mrp = serializers.DecimalField(max_digits=10, decimal_places=2)
    unit_price = serializers.DecimalField(max_digits=10, decimal_places=2)
    line_mrp_total = serializers.DecimalField(max_digits=10, decimal_places=2)
    line_total = serializers.DecimalField(max_digits=10, decimal_places=2)
    available_qty = serializers.IntegerField()
    in_stock = serializers.BooleanField()


class CartSummarySerializer(serializers.Serializer):
    cart_id = serializers.IntegerField()
    user_id = serializers.IntegerField(allow_null=True)
    session_key = serializers.CharField(allow_null=True)
    items = CartLineSerializer(many=True)
    item_count = serializers.IntegerField()
    mrp_total = serializers.DecimalField(max_digits=10, decimal_places=2)
    subtotal = serializers.DecimalField(max_digits=10, decimal_places=2)
    catalog_savings = serializers.DecimalField(max_digits=10, decimal_places=2)
    coupon_code = serializers.CharField(allow_blank=True)
    coupon_description = serializers.CharField(allow_blank=True)
    coupon_discount = serializers.DecimalField(max_digits=10, decimal_places=2)
    taxable_amount = serializers.DecimalField(max_digits=10, decimal_places=2)
    gst_rate_percent = serializers.IntegerField()
    gst_amount = serializers.DecimalField(max_digits=10, decimal_places=2)
    delivery_speed = serializers.ChoiceField(choices=Cart.DeliverySpeed.choices)
    delivery_fee = serializers.DecimalField(max_digits=10, decimal_places=2)
    grand_total = serializers.DecimalField(max_digits=10, decimal_places=2)
    total_savings = serializers.DecimalField(max_digits=10, decimal_places=2)


class CartItemMutationSerializer(serializers.Serializer):
    variant_id = serializers.IntegerField(min_value=1)
    quantity = serializers.IntegerField(min_value=0, max_value=20, default=1)
    increment = serializers.BooleanField(default=True)


class CouponApplySerializer(serializers.Serializer):
    code = serializers.CharField(max_length=32, allow_blank=True)


class DeliverySpeedSerializer(serializers.Serializer):
    delivery_speed = serializers.ChoiceField(choices=Cart.DeliverySpeed.choices)


class CouponSerializer(serializers.ModelSerializer):
    class Meta:
        model = Coupon
        fields = [
            "code",
            "description",
            "discount_type",
            "discount_value",
            "max_discount_inr",
            "min_order_inr",
            "expires_at",
        ]
