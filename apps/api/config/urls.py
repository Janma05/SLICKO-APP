"""Slicko API URL configuration serving OpenAPI 3.1 schema and interactive Scalar docs."""

from django.contrib import admin
from django.http import HttpRequest, HttpResponse
from django.urls import include, path
from drf_spectacular.utils import extend_schema
from drf_spectacular.views import SpectacularAPIView
from rest_framework import serializers
from rest_framework.permissions import AllowAny
from rest_framework.response import Response
from rest_framework.views import APIView


class HealthResponseSerializer(serializers.Serializer):
    status = serializers.CharField()
    service = serializers.CharField()
    version = serializers.CharField()
    region = serializers.CharField()


class HealthCheckView(APIView):
    permission_classes = [AllowAny]

    @extend_schema(
        tags=["System"],
        summary="API health check",
        responses={200: HealthResponseSerializer},
    )
    def get(self, request: HttpRequest) -> Response:
        return Response(
            {
                "status": "ok",
                "service": "slicko-api",
                "version": "1.0.0",
                "region": "ap-south-1-bengaluru",
            }
        )


def scalar_docs_view(request: HttpRequest) -> HttpResponse:
    """Serve interactive Scalar API Reference backed by /api/schema/."""
    html = """<!doctype html>
<html lang="en">
  <head>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1" />
    <title>Slicko API Reference — Scalar</title>
    <style>
      body { margin: 0; background: #0B0F0E; }
    </style>
  </head>
  <body>
    <script
      id="api-reference"
      data-url="/api/schema/"
      data-configuration='{"theme":"kepler","darkMode":true,"layout":"modern"}'
    ></script>
    <script src="https://cdn.jsdelivr.net/npm/@scalar/api-reference"></script>
  </body>
</html>"""
    return HttpResponse(html, content_type="text/html; charset=utf-8")


urlpatterns = [
    path("admin/", admin.site.urls),
    # OpenAPI 3.1 Schema & Interactive Scalar Docs
    path("api/schema/", SpectacularAPIView.as_view(), name="openapi-schema"),
    path("api/docs/", scalar_docs_view, name="scalar-docs"),
    # System Health
    path("api/v1/health/", HealthCheckView.as_view(), name="api-health"),
    # 7 Bounded-Context Modules
    path("api/v1/", include("modules.users.urls")),
    path("api/v1/", include("modules.catalog.urls")),
    path("api/v1/", include("modules.inventory.urls")),
    path("api/v1/", include("modules.cart.urls")),
    path("api/v1/", include("modules.orders.urls")),
    path("api/v1/", include("modules.payments.urls")),
    path("api/v1/", include("modules.analytics.urls")),
]
