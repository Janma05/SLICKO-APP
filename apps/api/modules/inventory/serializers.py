from rest_framework import serializers


class StockSnapshotSerializer(serializers.Serializer):
    variant_id = serializers.IntegerField()
    sku = serializers.CharField()
    product_title = serializers.CharField()
    available_qty = serializers.IntegerField()
    reserved_qty = serializers.IntegerField()
    low_stock_threshold = serializers.IntegerField()
    is_low_stock_alert = serializers.BooleanField()


class RestockRequestSerializer(serializers.Serializer):
    delta_qty = serializers.IntegerField(min_value=1, max_value=10000)
