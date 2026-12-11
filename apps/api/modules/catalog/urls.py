from django.urls import path

from modules.catalog.ai_views import AiCopilotView, SemanticSearchView
from modules.catalog.views import (
    BrandListView,
    CategoryListView,
    FlashDealListView,
    ProductDetailView,
    ProductListView,
    ProductReviewListCreateView,
)

urlpatterns = [
    path("catalog/categories/", CategoryListView.as_view(), name="catalog-categories"),
    path("catalog/brands/", BrandListView.as_view(), name="catalog-brands"),
    path("catalog/flash-deals/", FlashDealListView.as_view(), name="catalog-flash-deals"),
    path("catalog/products/", ProductListView.as_view(), name="catalog-products"),
    path("catalog/ai/copilot/", AiCopilotView.as_view(), name="catalog-ai-copilot"),
    path(
        "catalog/ai/semantic-search/",
        SemanticSearchView.as_view(),
        name="catalog-ai-semantic-search",
    ),
    path(
        "catalog/products/<slug:slug>/",
        ProductDetailView.as_view(),
        name="catalog-product-detail",
    ),
    path(
        "catalog/products/<slug:slug>/reviews/",
        ProductReviewListCreateView.as_view(),
        name="catalog-product-reviews",
    ),
]
