from __future__ import annotations

import re
from datetime import timedelta

import django_filters
from django.db.models import Q, QuerySet
from django.utils import timezone

from modules.catalog.models import Product

SAFE_ATTR_KEY_RE = re.compile(r"^[a-z][a-z0-9_]{0,39}$")
ATTR_PARAM_RE = re.compile(r"^attr\[([a-z][a-z0-9_]{0,39})\]$")


class ProductFilter(django_filters.FilterSet):
    search = django_filters.CharFilter(method="filter_search")
    category = django_filters.CharFilter(method="filter_category_or_collection")
    collection = django_filters.CharFilter(method="filter_category_or_collection")
    brand = django_filters.CharFilter(method="filter_brand_csv")
    min_price = django_filters.NumberFilter(method="filter_min_price")
    max_price = django_filters.NumberFilter(method="filter_max_price")
    size = django_filters.CharFilter(method="filter_size")
    color = django_filters.CharFilter(method="filter_color")
    min_rating = django_filters.NumberFilter(field_name="rating_avg", lookup_expr="gte")
    express_60min = django_filters.BooleanFilter(field_name="is_express_60min")
    luxe = django_filters.BooleanFilter(field_name="is_luxe")
    new_arrival = django_filters.BooleanFilter(method="filter_new_arrival")
    tag = django_filters.CharFilter(method="filter_tag")
    featured = django_filters.BooleanFilter(field_name="is_featured")
    flash_deal = django_filters.BooleanFilter(method="filter_flash_deal")
    ordering = django_filters.OrderingFilter(
        fields=(
            ("min_selling_price", "price"),
            ("rating_avg", "rating"),
            ("discount_percent", "discount"),
            ("created_at", "newest"),
        )
    )

    class Meta:
        model = Product
        fields = [
            "search",
            "category",
            "collection",
            "brand",
            "min_price",
            "max_price",
            "size",
            "color",
            "min_rating",
            "express_60min",
            "luxe",
            "new_arrival",
            "tag",
            "featured",
            "flash_deal",
        ]

    def filter_search(self, queryset, name, value):
        term = (value or "").strip()
        if not term:
            return queryset
        return queryset.filter(
            Q(title__icontains=term)
            | Q(subtitle__icontains=term)
            | Q(description__icontains=term)
            | Q(brand__name__icontains=term)
            | Q(category__name__icontains=term)
            | Q(collections__name__icontains=term)
            | Q(variants__sku__icontains=term)
        ).distinct()

    def filter_category_or_collection(self, queryset, name, value):
        slugs = [s.strip().lower() for s in (value or "").split(",") if s.strip()]
        if not slugs:
            return queryset

        query = Q(category__slug__in=slugs) | Q(collections__slug__in=slugs)
        if "new-arrivals" in slugs:
            cutoff = timezone.now() - timedelta(days=30)
            query |= Q(is_new_arrival=True) | Q(created_at__gte=cutoff)
        if "luxe" in slugs:
            query |= Q(is_luxe=True)
        return queryset.filter(query).distinct()

    def filter_brand_csv(self, queryset, name, value):
        slugs = [slug.strip().lower() for slug in (value or "").split(",") if slug.strip()]
        if not slugs:
            return queryset
        return queryset.filter(brand__slug__in=slugs)

    def filter_min_price(self, queryset, name, value):
        if value is None:
            return queryset
        return queryset.filter(
            variants__selling_price__gte=value, variants__is_active=True
        ).distinct()

    def filter_max_price(self, queryset, name, value):
        if value is None:
            return queryset
        return queryset.filter(
            variants__selling_price__lte=value, variants__is_active=True
        ).distinct()

    def filter_size(self, queryset, name, value):
        sizes = [s.strip() for s in (value or "").split(",") if s.strip()]
        if not sizes:
            return queryset
        return queryset.filter(variants__size__in=sizes, variants__is_active=True).distinct()

    def filter_color(self, queryset, name, value):
        term = (value or "").strip()
        if not term:
            return queryset
        return queryset.filter(
            Q(variants__color_name__icontains=term)
            | Q(variants__color_hex__iexact=term)
        ).distinct()

    def filter_new_arrival(self, queryset, name, value):
        if not value:
            return queryset
        cutoff = timezone.now() - timedelta(days=30)
        return queryset.filter(Q(is_new_arrival=True) | Q(created_at__gte=cutoff)).distinct()

    def filter_tag(self, queryset, name, value):
        term = (value or "").strip()
        if not term:
            return queryset
        return queryset.filter(tags__icontains=term)

    def filter_flash_deal(self, queryset, name, value):
        if not value:
            return queryset
        now = timezone.now()
        return queryset.filter(
            flash_deals__is_active=True,
            flash_deals__starts_at__lte=now,
            flash_deals__ends_at__gt=now,
        ).distinct()


def extract_dynamic_attr_params(query_params) -> dict[str, list[str]]:
    """Parse validated attr[<key>]=val1,val2 parameters safely for JSONB filtering."""
    parsed: dict[str, list[str]] = {}
    for raw_key in query_params.keys():
        match = ATTR_PARAM_RE.match(raw_key)
        if not match:
            continue
        attr_key = match.group(1)
        if not SAFE_ATTR_KEY_RE.match(attr_key):
            continue
        values: list[str] = []
        for raw_val in query_params.getlist(raw_key):
            for token in raw_val.split(","):
                cleaned = token.strip()
                if cleaned:
                    values.append(cleaned)
        if values:
            parsed[attr_key] = values
    return parsed


def apply_dynamic_attribute_filters(
    queryset: QuerySet[Product], query_params
) -> QuerySet[Product]:
    """
    Apply PostgreSQL JSONB attribute filters safely (e.g. ?attr[movement]=Automatic&attr[fabric]=Cotton,Linen).
    """
    attr_filters = extract_dynamic_attr_params(query_params)
    for key, values in attr_filters.items():
        q_attr = Q()
        for val in values:
            lowered = val.lower()
            if lowered in ("true", "false"):
                bool_val = lowered == "true"
                q_attr |= Q(**{f"attributes__{key}": bool_val}) | Q(
                    **{f"attributes__{key}__iexact": lowered}
                )
            else:
                q_attr |= Q(**{f"attributes__{key}__icontains": val})
        queryset = queryset.filter(q_attr)
    return queryset.distinct()
