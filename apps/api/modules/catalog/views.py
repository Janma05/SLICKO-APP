from django.core.cache import cache
from drf_spectacular.utils import OpenApiParameter, extend_schema
from rest_framework import permissions, status
from rest_framework.pagination import PageNumberPagination
from rest_framework.request import Request
from rest_framework.response import Response
from rest_framework.views import APIView

from modules.catalog import selectors as catalog_selectors
from modules.catalog import services as catalog_services
from modules.catalog.filters import (
    ProductFilter,
    apply_dynamic_attribute_filters,
)
from modules.catalog.serializers import (
    BrandSerializer,
    CategorySerializer,
    FlashDealSerializer,
    ProductCatalogResponseSerializer,
    ProductDetailSerializer,
    ProductListSerializer,
    ReviewCreateSerializer,
    ReviewSerializer,
)
from modules.inventory import selectors as inventory_selectors


class CatalogPagination(PageNumberPagination):
    page_size = 24
    page_size_query_param = "page_size"
    max_page_size = 100


class CategoryListView(APIView):
    permission_classes = [permissions.AllowAny]

    @extend_schema(
        tags=["Catalog"],
        summary="List all 19 Slicko categories (11 Core Departments + 8 Curated Collections) with live counts and JSONB facet schemas",
        responses={200: CategorySerializer(many=True)},
    )
    def get(self, request: Request) -> Response:
        cache_key = "slicko:catalog:categories:v2"
        cached = cache.get(cache_key)
        if cached is not None:
            return Response(cached)

        categories = list(catalog_selectors.list_categories())
        counts = catalog_selectors.get_category_product_counts()
        serialized = CategorySerializer(
            categories, many=True, context={"category_counts": counts}
        ).data

        payload = {
            "total_categories": len(serialized),
            "core_departments": [
                c for c in serialized if c.get("department_type") == "CORE"
            ],
            "curated_collections": [
                c for c in serialized if c.get("department_type") == "COLLECTION"
            ],
            "results": serialized,
        }
        cache.set(cache_key, payload, timeout=120)
        return Response(payload)


class BrandListView(APIView):
    permission_classes = [permissions.AllowAny]

    @extend_schema(
        tags=["Catalog"],
        summary="List catalog brands with tier metadata (MASS, PREMIUM, LUXE)",
        responses={200: BrandSerializer(many=True)},
    )
    def get(self, request: Request) -> Response:
        brands = catalog_selectors.list_brands()
        return Response(BrandSerializer(brands, many=True).data)


class FlashDealListView(APIView):
    permission_classes = [permissions.AllowAny]

    @extend_schema(
        tags=["Catalog"],
        summary="List live flash deals with ends_at countdown timestamps",
        responses={200: FlashDealSerializer(many=True)},
    )
    def get(self, request: Request) -> Response:
        deals = catalog_selectors.list_active_flash_deals()
        return Response(FlashDealSerializer(deals, many=True).data)


class ProductListView(APIView):
    permission_classes = [permissions.AllowAny]

    @extend_schema(
        tags=["Catalog"],
        summary="Search and dynamically facet-filter products across all 19 categories",
        parameters=[
            OpenApiParameter(
                "search",
                str,
                description="Full-text search across title, brand, category, collections, SKU",
            ),
            OpenApiParameter(
                "category",
                str,
                description="Primary department or curated collection slug (e.g. watches, genz, maternity)",
            ),
            OpenApiParameter(
                "collection",
                str,
                description="Curated collection slug (e.g. winterwear, luxe, new-arrivals)",
            ),
            OpenApiParameter("brand", str, description="Comma-separated brand slugs"),
            OpenApiParameter("min_price", float, description="Minimum selling price in INR"),
            OpenApiParameter("max_price", float, description="Maximum selling price in INR"),
            OpenApiParameter("size", str, description="Comma-separated variant sizes"),
            OpenApiParameter("color", str, description="Color name or hex"),
            OpenApiParameter("min_rating", float, description="Minimum average rating (e.g. 4.5)"),
            OpenApiParameter("express_60min", bool, description="Bengaluru 60-Min Express eligible only"),
            OpenApiParameter("luxe", bool, description="Authenticated Luxury products only"),
            OpenApiParameter(
                "attr[fabric]",
                str,
                description="Dynamic JSONB attribute filter (e.g. attr[movement]=Automatic, attr[fabric]=Cotton)",
            ),
            OpenApiParameter(
                "ordering",
                str,
                description="price, -price, rating, -rating, discount, -discount, newest, -newest",
            ),
        ],
        responses={200: ProductCatalogResponseSerializer},
    )
    def get(self, request: Request) -> Response:
        base_qs = catalog_selectors.get_product_queryset()
        filtered = ProductFilter(request.query_params, queryset=base_qs).qs
        filtered = apply_dynamic_attribute_filters(filtered, request.query_params)

        active_cat_slug = (
            request.query_params.get("category")
            or request.query_params.get("collection")
            or ""
        ).split(",")[0].strip()
        active_category = catalog_selectors.get_category_by_slug(active_cat_slug)
        live_facets = catalog_selectors.compute_live_facets(filtered, active_category)

        paginator = CatalogPagination()
        page = paginator.paginate_queryset(filtered, request, view=self)
        items = list(page) if page is not None else list(filtered)

        variant_ids = [v.id for p in items for v in p.variants.all()]
        stock_map = inventory_selectors.get_stock_map(variant_ids)
        serializer = ProductListSerializer(
            items, many=True, context={"stock_map": stock_map}
        )

        if page is not None:
            response = paginator.get_paginated_response(serializer.data)
            response.data["active_facet_schema"] = (
                active_category.facet_schema if active_category else {}
            )
            response.data["facets"] = live_facets
            return response

        return Response(
            {
                "count": len(items),
                "next": None,
                "previous": None,
                "active_facet_schema": (
                    active_category.facet_schema if active_category else {}
                ),
                "facets": live_facets,
                "results": serializer.data,
            }
        )


class ProductDetailView(APIView):
    permission_classes = [permissions.AllowAny]

    @extend_schema(
        tags=["Catalog"],
        summary="Get product detail with variants, live stock, 30-day price history, and Complete the Vibe recommendations",
        responses={200: ProductDetailSerializer},
    )
    def get(self, request: Request, slug: str) -> Response:
        product = catalog_selectors.get_product_by_slug(slug)
        if product is None:
            return Response(
                {"detail": "Product not found."}, status=status.HTTP_404_NOT_FOUND
            )
        recs = catalog_selectors.get_complete_the_vibe_recommendations(product, limit=3)
        variant_ids = [
            *(v.id for v in product.variants.all()),
            *(v.id for rec in recs for v in rec.variants.all()),
        ]
        stock_map = inventory_selectors.get_stock_map(variant_ids)
        return Response(
            ProductDetailSerializer(
                product,
                context={"stock_map": stock_map, "complete_the_vibe": recs},
            ).data
        )


class ProductReviewListCreateView(APIView):
    def get_permissions(self):
        if self.request.method == "POST":
            return [permissions.IsAuthenticated()]
        return [permissions.AllowAny()]

    @extend_schema(
        tags=["Catalog"],
        summary="List reviews for a product",
        responses={200: ReviewSerializer(many=True)},
    )
    def get(self, request: Request, slug: str) -> Response:
        reviews = catalog_selectors.list_product_reviews(slug)
        return Response(ReviewSerializer(reviews, many=True).data)

    @extend_schema(
        tags=["Catalog"],
        summary="Submit a product review",
        request=ReviewCreateSerializer,
        responses={201: ReviewSerializer},
    )
    def post(self, request: Request, slug: str) -> Response:
        serializer = ReviewCreateSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        try:
            review = catalog_services.create_review(
                product_slug=slug,
                user_id=request.user.id,
                author_name=getattr(request.user, "full_name", "") or request.user.email,
                rating=serializer.validated_data["rating"],
                title=serializer.validated_data.get("title", ""),
                comment=serializer.validated_data["comment"],
            )
        except ValueError as exc:
            return Response({"detail": str(exc)}, status=status.HTTP_404_NOT_FOUND)
        return Response(ReviewSerializer(review).data, status=status.HTTP_201_CREATED)
