from rest_framework import serializers


class HourlySalesPointSerializer(serializers.Serializer):
    time_slot = serializers.CharField()
    revenue_inr = serializers.DecimalField(max_digits=14, decimal_places=2)
    orders_count = serializers.IntegerField()


class LowStockAlertItemSerializer(serializers.Serializer):
    variant_id = serializers.IntegerField()
    sku = serializers.CharField()
    product_title = serializers.CharField()
    available_qty = serializers.IntegerField()
    reserved_qty = serializers.IntegerField()
    low_stock_threshold = serializers.IntegerField()
    is_low_stock_alert = serializers.BooleanField()


class RecentAdminOrderSerializer(serializers.Serializer):
    order_number = serializers.CharField()
    customer_name = serializers.CharField()
    status = serializers.CharField()
    payment_method = serializers.CharField()
    grand_total = serializers.DecimalField(max_digits=12, decimal_places=2)
    created_at = serializers.DateTimeField()


class AdminDashboardSerializer(serializers.Serializer):
    total_revenue_inr = serializers.DecimalField(max_digits=14, decimal_places=2)
    active_orders = serializers.IntegerField()
    total_orders = serializers.IntegerField()
    delivered_orders = serializers.IntegerField()
    conversion_rate_percent = serializers.DecimalField(max_digits=5, decimal_places=2)
    active_products = serializers.IntegerField()
    low_stock_alert_count = serializers.IntegerField()
    low_stock_alerts = LowStockAlertItemSerializer(many=True)
    hourly_sales_series = HourlySalesPointSerializer(many=True)
    recent_orders = RecentAdminOrderSerializer(many=True)


class AdminCreateProductSerializer(serializers.Serializer):
    title = serializers.CharField(max_length=200)
    subtitle = serializers.CharField(max_length=240, required=False, allow_blank=True, default="")
    description = serializers.CharField(required=False, allow_blank=True, default="")
    category_slug = serializers.SlugField(max_length=80)
    brand_slug = serializers.SlugField(max_length=80)
    sku = serializers.CharField(max_length=64, required=False, allow_blank=True, default="")
    size = serializers.CharField(max_length=32, required=False, default="Standard")
    color_name = serializers.CharField(max_length=64, required=False, default="Emerald")
    color_hex = serializers.CharField(max_length=16, required=False, default="#0F6B4E")
    mrp = serializers.DecimalField(max_digits=10, decimal_places=2)
    selling_price = serializers.DecimalField(max_digits=10, decimal_places=2)
    initial_stock = serializers.IntegerField(min_value=0, max_value=100000, default=15)
    low_stock_threshold = serializers.IntegerField(min_value=1, max_value=100, default=5)
    image_url = serializers.URLField(required=False, allow_blank=True, default="")
    badge = serializers.CharField(max_length=60, required=False, allow_blank=True, default="NEW DROP")
    tags = serializers.ListField(
        child=serializers.CharField(max_length=40), required=False, default=list
    )
    specs = serializers.DictField(required=False, default=dict)
    feature_addons = serializers.ListField(
        child=serializers.DictField(), required=False, default=list
    )
    is_featured = serializers.BooleanField(required=False, default=False)


class AdminCreatedProductResponseSerializer(serializers.Serializer):
    product_id = serializers.IntegerField()
    sku_prefix = serializers.CharField(required=False, allow_blank=True)
    slug = serializers.CharField()
    title = serializers.CharField()
    variant_id = serializers.IntegerField()
    sku = serializers.CharField()
    ean13 = serializers.CharField(required=False, allow_blank=True)
    mrp = serializers.DecimalField(max_digits=10, decimal_places=2)
    selling_price = serializers.DecimalField(max_digits=10, decimal_places=2)
    team_buy_price_inr = serializers.DecimalField(
        max_digits=10, decimal_places=2, required=False
    )
    emi_starting_monthly_inr = serializers.DecimalField(
        max_digits=10, decimal_places=2, required=False, allow_null=True
    )
    slicko_coins_reward = serializers.IntegerField(required=False, default=0)
    available_qty = serializers.IntegerField()
    is_low_stock_alert = serializers.BooleanField()


class AdminOrderStatusUpdateSerializer(serializers.Serializer):
    status = serializers.ChoiceField(
        choices=[
            "PENDING_PAYMENT",
            "PROCESSING",
            "SHIPPED",
            "OUT_FOR_DELIVERY",
            "DELIVERED",
            "CANCELLED",
        ]
    )
    note = serializers.CharField(max_length=280, required=False, allow_blank=True, default="")
    location = serializers.CharField(
        max_length=120, required=False, default="Bengaluru Fulfillment Hub"
    )
    courier_partner = serializers.CharField(
        max_length=80, required=False, allow_blank=True, allow_null=True
    )
    tracking_number = serializers.CharField(
        max_length=64, required=False, allow_blank=True, allow_null=True
    )
