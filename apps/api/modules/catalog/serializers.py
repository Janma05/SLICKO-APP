from rest_framework import serializers

from modules.catalog.models import (
    Brand,
    Category,
    FlashDeal,
    Product,
    ProductPriceHistory,
    ProductVariant,
    Review,
)


class CategorySerializer(serializers.ModelSerializer):
    product_count = serializers.SerializerMethodField()
    subcategories = serializers.JSONField(source="subcategories_meta", read_only=True)

    class Meta:
        model = Category
        fields = [
            "id",
            "parent_id",
            "slug",
            "name",
            "department_type",
            "icon_name",
            "tag",
            "description",
            "hero_image_url",
            "banner_image",
            "subcategories",
            "facet_schema",
            "product_count",
            "display_order",
        ]

    def get_product_count(self, obj: Category) -> int:
        counts_map = self.context.get("category_counts")
        if counts_map is not None:
            return counts_map.get(obj.slug, 0)
        return obj.products.filter(is_active=True).count()


class BrandSerializer(serializers.ModelSerializer):
    class Meta:
        model = Brand
        fields = ["id", "slug", "name", "tier", "tagline", "logo_url", "is_featured"]


class ProductVariantSerializer(serializers.ModelSerializer):
    mrp_inr = serializers.DecimalField(
        source="mrp", max_digits=10, decimal_places=2, read_only=True
    )
    selling_price_inr = serializers.DecimalField(
        source="selling_price", max_digits=10, decimal_places=2, read_only=True
    )
    discount_percent = serializers.IntegerField(read_only=True)
    available_qty = serializers.SerializerMethodField()
    in_stock = serializers.SerializerMethodField()

    class Meta:
        model = ProductVariant
        fields = [
            "id",
            "sku",
            "ean13",
            "size",
            "color_name",
            "color_hex",
            "mrp",
            "selling_price",
            "mrp_inr",
            "selling_price_inr",
            "discount_percent",
            "team_buy_price_inr",
            "emi_starting_monthly_inr",
            "slicko_coins_reward",
            "images",
            "is_default",
            "available_qty",
            "in_stock",
        ]

    def get_available_qty(self, obj: ProductVariant) -> int:
        stock_map = self.context.get("stock_map", {})
        snap = stock_map.get(obj.id)
        return snap.available_qty if snap else 0

    def get_in_stock(self, obj: ProductVariant) -> bool:
        return self.get_available_qty(obj) > 0


class ProductPriceHistorySerializer(serializers.ModelSerializer):
    class Meta:
        model = ProductPriceHistory
        fields = ["recorded_date", "mrp_inr", "price_inr"]


class ReviewSerializer(serializers.ModelSerializer):
    class Meta:
        model = Review
        fields = [
            "id",
            "user_id",
            "author_name",
            "rating",
            "title",
            "comment",
            "is_verified_purchase",
            "created_at",
        ]


class ReviewCreateSerializer(serializers.Serializer):
    rating = serializers.IntegerField(min_value=1, max_value=5)
    title = serializers.CharField(
        max_length=140, required=False, allow_blank=True, default=""
    )
    comment = serializers.CharField(max_length=2000)


class ProductListSerializer(serializers.ModelSerializer):
    category = CategorySerializer(read_only=True)
    primary_category = CategorySerializer(source="category", read_only=True)
    collections = serializers.SlugRelatedField(
        many=True, read_only=True, slug_field="slug"
    )
    brand = BrandSerializer(read_only=True)
    default_variant = serializers.SerializerMethodField()

    class Meta:
        model = Product
        fields = [
            "id",
            "sku_prefix",
            "slug",
            "title",
            "subtitle",
            "category",
            "primary_category",
            "collections",
            "brand",
            "image_url",
            "gallery_urls",
            "badge",
            "tags",
            "attributes",
            "feature_addons",
            "mrp_inr",
            "selling_price_inr",
            "discount_percent",
            "is_express_60min",
            "is_luxe",
            "is_new_arrival",
            "is_featured",
            "rating_avg",
            "review_count",
            "default_variant",
        ]

    def get_default_variant(self, obj: Product) -> dict | None:
        variants = list(obj.variants.all())
        if not variants:
            return None
        chosen = next((v for v in variants if v.is_default), variants[0])
        return ProductVariantSerializer(chosen, context=self.context).data


class ProductDetailSerializer(serializers.ModelSerializer):
    category = CategorySerializer(read_only=True)
    primary_category = CategorySerializer(source="category", read_only=True)
    collections = serializers.SlugRelatedField(
        many=True, read_only=True, slug_field="slug"
    )
    brand = BrandSerializer(read_only=True)
    variants = ProductVariantSerializer(many=True, read_only=True)
    price_history = ProductPriceHistorySerializer(many=True, read_only=True)
    reviews = serializers.SerializerMethodField()
    complete_the_vibe = serializers.SerializerMethodField()

    class Meta:
        model = Product
        fields = [
            "id",
            "sku_prefix",
            "slug",
            "title",
            "subtitle",
            "description",
            "category",
            "primary_category",
            "collections",
            "brand",
            "image_url",
            "gallery_urls",
            "badge",
            "tags",
            "specs",
            "attributes",
            "feature_addons",
            "mrp_inr",
            "selling_price_inr",
            "discount_percent",
            "is_express_60min",
            "is_luxe",
            "is_new_arrival",
            "is_featured",
            "rating_avg",
            "review_count",
            "variants",
            "price_history",
            "reviews",
            "complete_the_vibe",
            "created_at",
        ]

    def get_reviews(self, obj: Product) -> list[dict]:
        recent = obj.reviews.all()[:10]
        return ReviewSerializer(recent, many=True).data

    def get_complete_the_vibe(self, obj: Product) -> list[dict]:
        recs = self.context.get("complete_the_vibe", [])
        return ProductListSerializer(recs, many=True, context=self.context).data


class ProductCatalogResponseSerializer(serializers.Serializer):
    count = serializers.IntegerField()
    next = serializers.CharField(allow_null=True)
    previous = serializers.CharField(allow_null=True)
    active_facet_schema = serializers.DictField()
    facets = serializers.DictField()
    results = ProductListSerializer(many=True)


class FlashDealSerializer(serializers.ModelSerializer):
    product_slug = serializers.CharField(source="product.slug", read_only=True)
    product_title = serializers.CharField(source="product.title", read_only=True)
    product_image_url = serializers.CharField(
        source="product.image_url", read_only=True
    )
    brand_name = serializers.CharField(source="product.brand.name", read_only=True)
    variant_id = serializers.IntegerField(
        source="variant.id", read_only=True, allow_null=True
    )
    mrp = serializers.DecimalField(
        source="variant.mrp",
        max_digits=10,
        decimal_places=2,
        read_only=True,
        allow_null=True,
    )

    class Meta:
        model = FlashDeal
        fields = [
            "id",
            "headline",
            "badge_text",
            "product_slug",
            "product_title",
            "product_image_url",
            "brand_name",
            "variant_id",
            "mrp",
            "deal_price",
            "discount_percent",
            "starts_at",
            "ends_at",
        ]
