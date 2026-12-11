from decimal import Decimal

from django.core.validators import MaxValueValidator, MinValueValidator
from django.db import models
from django.utils import timezone

from modules.catalog.sku_engine import (
    compute_feature_based_pricing,
    generate_ean13_barcode,
)


class Category(models.Model):
    class DepartmentType(models.TextChoices):
        CORE = "CORE", "Core Department"
        COLLECTION = "COLLECTION", "Curated Collection"

    parent = models.ForeignKey(
        "self",
        on_delete=models.SET_NULL,
        null=True,
        blank=True,
        related_name="subcategories",
    )
    slug = models.SlugField(max_length=80, unique=True)
    name = models.CharField(max_length=120)
    department_type = models.CharField(
        max_length=20,
        choices=DepartmentType.choices,
        default=DepartmentType.CORE,
        db_index=True,
    )
    icon_name = models.CharField(max_length=60, default="shopping-bag")
    tag = models.CharField(max_length=60, blank=True, default="")
    description = models.TextField(blank=True, default="")
    hero_image_url = models.URLField(blank=True, default="")
    banner_image = models.URLField(blank=True, default="")
    subcategories_meta = models.JSONField(default=list, blank=True)
    facet_schema = models.JSONField(default=dict, blank=True)
    display_order = models.PositiveIntegerField(default=0)
    is_active = models.BooleanField(default=True)
    created_at = models.DateTimeField(default=timezone.now)

    class Meta:
        db_table = "catalog_categories"
        ordering = ["display_order", "name"]

    def save(self, *args, **kwargs):
        if self.banner_image and not self.hero_image_url:
            self.hero_image_url = self.banner_image
        elif self.hero_image_url and not self.banner_image:
            self.banner_image = self.hero_image_url
        super().save(*args, **kwargs)

    def __str__(self) -> str:
        return f"{self.name} ({self.department_type})"


class CategoryAttributeSchema(models.Model):
    """Typed attribute & size filter definition backing Category.facet_schema."""

    category = models.OneToOneField(
        Category,
        on_delete=models.CASCADE,
        related_name="attribute_schema",
    )
    size_label = models.CharField(max_length=64, default="Size")
    size_system = models.JSONField(default=list, blank=True)
    attribute_facets = models.JSONField(default=list, blank=True)
    updated_at = models.DateTimeField(auto_now=True)

    class Meta:
        db_table = "catalog_category_attribute_schemas"

    def to_facet_dict(self) -> dict:
        return {
            "size_label": self.size_label,
            "size_system": self.size_system,
            "attributes": self.attribute_facets,
        }

    def __str__(self) -> str:
        return f"Schema<{self.category.slug}>"


class Brand(models.Model):
    class BrandTier(models.TextChoices):
        MASS = "MASS", "Mass & Value"
        PREMIUM = "PREMIUM", "Premium"
        LUXE = "LUXE", "Authenticated Luxe"

    slug = models.SlugField(max_length=80, unique=True)
    name = models.CharField(max_length=120)
    tier = models.CharField(
        max_length=20,
        choices=BrandTier.choices,
        default=BrandTier.PREMIUM,
        db_index=True,
    )
    tagline = models.CharField(max_length=200, blank=True, default="")
    logo_url = models.URLField(blank=True, default="")
    is_featured = models.BooleanField(default=True)
    created_at = models.DateTimeField(default=timezone.now)

    class Meta:
        db_table = "catalog_brands"
        ordering = ["name"]

    def __str__(self) -> str:
        return f"{self.name} [{self.tier}]"


class Product(models.Model):
    sku_prefix = models.CharField(max_length=32, blank=True, default="", db_index=True)
    slug = models.SlugField(max_length=160, unique=True)
    title = models.CharField(max_length=200)
    subtitle = models.CharField(max_length=240, blank=True, default="")
    description = models.TextField(blank=True, default="")
    # Primary department FK (kept as `category` for backwards compatibility with existing modules/tests)
    category = models.ForeignKey(
        Category, on_delete=models.PROTECT, related_name="products"
    )
    # Multi-category curated collections (e.g. GenZ, Luxe, WinterWear, New Arrivals)
    collections = models.ManyToManyField(
        Category, blank=True, related_name="collection_products"
    )
    brand = models.ForeignKey(
        Brand, on_delete=models.PROTECT, related_name="products"
    )
    image_url = models.URLField(blank=True, default="")
    gallery_urls = models.JSONField(default=list, blank=True)
    badge = models.CharField(max_length=60, blank=True, default="")
    tags = models.JSONField(default=list, blank=True)
    specs = models.JSONField(default=dict, blank=True)
    # PostgreSQL JSONB dynamic category-specific attributes
    attributes = models.JSONField(default=dict, blank=True)
    feature_addons = models.JSONField(default=list, blank=True)
    mrp_inr = models.DecimalField(
        max_digits=10, decimal_places=2, default=Decimal("0.00")
    )
    selling_price_inr = models.DecimalField(
        max_digits=10, decimal_places=2, default=Decimal("0.00"), db_index=True
    )
    discount_percent = models.PositiveSmallIntegerField(default=0, db_index=True)
    is_express_60min = models.BooleanField(default=False, db_index=True)
    is_luxe = models.BooleanField(default=False, db_index=True)
    is_new_arrival = models.BooleanField(default=False, db_index=True)
    is_featured = models.BooleanField(default=False, db_index=True)
    is_active = models.BooleanField(default=True, db_index=True)
    rating_avg = models.DecimalField(
        max_digits=3, decimal_places=2, default=Decimal("4.50")
    )
    review_count = models.PositiveIntegerField(default=0)
    created_at = models.DateTimeField(default=timezone.now, db_index=True)
    updated_at = models.DateTimeField(auto_now=True)

    class Meta:
        db_table = "catalog_products"
        ordering = ["-is_featured", "-created_at"]

    @property
    def primary_category(self) -> Category:
        return self.category

    def compute_discount_percent(self) -> int:
        if self.mrp_inr <= Decimal("0.00") or self.selling_price_inr >= self.mrp_inr:
            return 0
        ratio = (self.mrp_inr - self.selling_price_inr) / self.mrp_inr
        return int(round(ratio * Decimal("100")))

    def save(self, *args, **kwargs):
        self.discount_percent = self.compute_discount_percent()
        super().save(*args, **kwargs)

    def __str__(self) -> str:
        return self.title


class ProductVariant(models.Model):
    product = models.ForeignKey(
        Product, on_delete=models.CASCADE, related_name="variants"
    )
    sku = models.CharField(max_length=64, unique=True, db_index=True)
    ean13 = models.CharField(max_length=13, blank=True, default="", db_index=True)
    size = models.CharField(max_length=40, default="Standard")
    color_name = models.CharField(max_length=64, default="Classic")
    color_hex = models.CharField(max_length=16, default="#0F6B4E")
    mrp = models.DecimalField(max_digits=10, decimal_places=2)
    selling_price = models.DecimalField(max_digits=10, decimal_places=2)
    team_buy_price_inr = models.DecimalField(
        max_digits=10, decimal_places=2, default=Decimal("0.00")
    )
    emi_starting_monthly_inr = models.DecimalField(
        max_digits=10, decimal_places=2, null=True, blank=True
    )
    slicko_coins_reward = models.PositiveIntegerField(default=0)
    images = models.JSONField(default=list, blank=True)
    is_default = models.BooleanField(default=False)
    is_active = models.BooleanField(default=True)
    created_at = models.DateTimeField(default=timezone.now)

    class Meta:
        db_table = "catalog_product_variants"
        ordering = ["-is_default", "selling_price", "id"]

    @property
    def mrp_inr(self) -> Decimal:
        return self.mrp

    @property
    def selling_price_inr(self) -> Decimal:
        return self.selling_price

    @property
    def discount_percent(self) -> int:
        if self.mrp <= Decimal("0.00") or self.selling_price >= self.mrp:
            return 0
        ratio = (self.mrp - self.selling_price) / self.mrp
        return int(round(ratio * Decimal("100")))

    def save(self, *args, **kwargs):
        if self.sku and not self.ean13:
            self.ean13 = generate_ean13_barcode(self.sku)
        if self.mrp is not None and self.selling_price is not None:
            computed = compute_feature_based_pricing(
                base_mrp=Decimal(str(self.mrp)),
                base_selling=Decimal(str(self.selling_price)),
                feature_addons=[],
            )
            if not self.team_buy_price_inr or self.team_buy_price_inr <= Decimal("0.00"):
                self.team_buy_price_inr = computed["team_buy_price_inr"]
            if self.emi_starting_monthly_inr is None:
                self.emi_starting_monthly_inr = computed["emi_starting_monthly_inr"]
            if not self.slicko_coins_reward:
                self.slicko_coins_reward = int(computed["slicko_coins_reward"] or 0)
        super().save(*args, **kwargs)

    def __str__(self) -> str:
        return f"{self.product.title} ({self.sku})"


class ProductPriceHistory(models.Model):
    """30-day INR price history points powering the Deal Authenticity sparkline."""

    product = models.ForeignKey(
        Product, on_delete=models.CASCADE, related_name="price_history"
    )
    recorded_date = models.DateField(db_index=True)
    mrp_inr = models.DecimalField(max_digits=10, decimal_places=2)
    price_inr = models.DecimalField(max_digits=10, decimal_places=2)

    class Meta:
        db_table = "catalog_product_price_history"
        ordering = ["recorded_date"]
        unique_together = [("product", "recorded_date")]

    def __str__(self) -> str:
        return f"{self.product.slug} @ {self.recorded_date}: ₹{self.price_inr}"


class Review(models.Model):
    product = models.ForeignKey(
        Product, on_delete=models.CASCADE, related_name="reviews"
    )
    user_id = models.BigIntegerField(db_index=True)
    author_name = models.CharField(max_length=120)
    rating = models.PositiveSmallIntegerField(
        validators=[MinValueValidator(1), MaxValueValidator(5)]
    )
    title = models.CharField(max_length=140, blank=True, default="")
    comment = models.TextField()
    is_verified_purchase = models.BooleanField(default=True)
    created_at = models.DateTimeField(default=timezone.now)

    class Meta:
        db_table = "catalog_reviews"
        ordering = ["-created_at"]

    def __str__(self) -> str:
        return f"{self.product.slug} ({self.rating}/5)"


class FlashDeal(models.Model):
    product = models.ForeignKey(
        Product, on_delete=models.CASCADE, related_name="flash_deals"
    )
    variant = models.ForeignKey(
        ProductVariant,
        on_delete=models.SET_NULL,
        null=True,
        blank=True,
        related_name="flash_deals",
    )
    headline = models.CharField(max_length=160)
    badge_text = models.CharField(max_length=60, default="FLASH DEAL")
    deal_price = models.DecimalField(max_digits=10, decimal_places=2)
    discount_percent = models.PositiveSmallIntegerField(default=25)
    starts_at = models.DateTimeField(default=timezone.now)
    ends_at = models.DateTimeField(db_index=True)
    is_active = models.BooleanField(default=True)
    display_order = models.PositiveIntegerField(default=0)

    class Meta:
        db_table = "catalog_flash_deals"
        ordering = ["display_order", "ends_at"]

    def __str__(self) -> str:
        return f"{self.headline} ({self.product.slug})"
