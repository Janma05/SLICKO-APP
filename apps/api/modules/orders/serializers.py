from rest_framework import serializers

from modules.orders.models import Order, OrderItem, OrderStatusEvent


class OrderItemSerializer(serializers.ModelSerializer):
    class Meta:
        model = OrderItem
        fields = [
            "id",
            "variant_id",
            "product_slug",
            "product_title",
            "brand_name",
            "sku",
            "size",
            "color_name",
            "image_url",
            "quantity",
            "mrp",
            "unit_price",
            "line_total",
        ]


class OrderStatusEventSerializer(serializers.ModelSerializer):
    class Meta:
        model = OrderStatusEvent
        fields = ["id", "status", "title", "note", "location", "actor", "occurred_at"]


class OrderSerializer(serializers.ModelSerializer):
    items = OrderItemSerializer(many=True, read_only=True)
    timeline = OrderStatusEventSerializer(many=True, read_only=True)

    class Meta:
        model = Order
        fields = [
            "id",
            "order_number",
            "user_id",
            "customer_name",
            "customer_email",
            "customer_phone",
            "status",
            "mrp_total",
            "subtotal",
            "coupon_code",
            "coupon_discount",
            "gst_amount",
            "delivery_speed",
            "delivery_fee",
            "cod_fee",
            "grand_total",
            "payment_method",
            "address_snapshot",
            "courier_partner",
            "tracking_number",
            "delivery_otp",
            "estimated_delivery_at",
            "items",
            "timeline",
            "created_at",
            "updated_at",
        ]


class OrderCreateSerializer(serializers.Serializer):
    address_id = serializers.IntegerField(required=False, allow_null=True)
    address_override = serializers.DictField(required=False, allow_null=True)


class OrderCancelSerializer(serializers.Serializer):
    reason = serializers.CharField(
        max_length=240, required=False, allow_blank=True, default="Cancelled by customer"
    )
