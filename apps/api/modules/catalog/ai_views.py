"""Slicko AI Shopping Co-Pilot & Semantic Search endpoints for Django REST API."""

from __future__ import annotations

import os
import re
from typing import Any

from rest_framework import status
from rest_framework.permissions import AllowAny
from rest_framework.request import Request
from rest_framework.response import Response
from rest_framework.views import APIView

from modules.catalog.models import Product


def _serialize_sku(product: Product) -> dict[str, Any]:
    variant = product.variants.first()
    return {
        "slug": product.slug,
        "title": product.title,
        "brand": product.brand.name if product.brand else "Slicko",
        "category": product.category.name if product.category else "Lifestyle",
        "rating_avg": float(product.rating_avg or 4.6),
        "mrp": int(variant.mrp) if variant else 0,
        "selling_price": int(variant.selling_price) if variant else 0,
        "sku": variant.sku if variant else "",
    }


def _extract_budget_inr(prompt: str) -> int | None:
    match = re.search(
        r"(?:under|below|less than|upto|up to|max|<|₹)\s*₹?\s*([\d,]{3,6})",
        prompt.lower(),
    )
    if not match:
        return None
    try:
        val = int(match.group(1).replace(",", ""))
        return val if val >= 200 else None
    except ValueError:
        return None


class AiCopilotView(APIView):
    """Conversational shopping co-pilot with deterministic catalog grounding."""

    permission_classes = [AllowAny]

    def post(self, request: Request) -> Response:
        prompt = str(request.data.get("prompt", "")).strip()
        if not prompt:
            return Response(
                {"detail": "prompt is required."},
                status=status.HTTP_400_BAD_REQUEST,
            )

        products = list(
            Product.objects.select_related("brand", "category")
            .prefetch_related("variants")[:24]
        )
        serialized = [_serialize_sku(p) for p in products]
        budget = _extract_budget_inr(prompt)

        filtered = [
            p for p in serialized if budget is None or p["selling_price"] <= budget
        ] or serialized[:3]

        q = prompt.lower()
        mode = "recommend"
        if "compare" in q or " vs " in q:
            mode = "compare"
        elif any(k in q for k in ("kit", "bundle", "starter", "build me")):
            mode = "kit_builder"

        answer = (
            f"Matched {len(filtered[:3])} live Bengaluru hub SKUs"
            + (f" under ₹{budget:,}" if budget else "")
            + " for your request."
        )

        # Optional Gemini enrichment when GEMINI_API_KEY is configured in environment
        gemini_key = os.environ.get("GEMINI_API_KEY", "").strip()
        source = "catalog-engine"
        if gemini_key:
            try:
                from google import genai  # type: ignore

                client = genai.Client(api_key=gemini_key)
                resp = client.models.generate_content(
                    model="gemini-2.5-flash",
                    contents=(
                        f"You are Slicko's Bengaluru e-commerce co-pilot. "
                        f"Answer concisely in 2 sentences for: {prompt}. "
                        f"Top matching SKUs: {filtered[:4]}"
                    ),
                )
                if getattr(resp, "text", None):
                    answer = resp.text.strip()
                    source = "gemini"
            except Exception:
                source = "catalog-engine"

        return Response(
            {
                "mode": mode,
                "source": source,
                "budget_inr": budget,
                "answer": answer,
                "recommended_products": filtered[:3],
            }
        )


class SemanticSearchView(APIView):
    """Intent-based Indian natural-language & color/budget catalog search."""

    permission_classes = [AllowAny]

    def post(self, request: Request) -> Response:
        query = str(request.data.get("query", "")).strip()
        budget = _extract_budget_inr(query)
        tokens = [
            t
            for t in re.split(r"[^a-z0-9]+", query.lower())
            if len(t) >= 3 and t not in {"under", "below", "best", "for", "with"}
        ]

        products = list(
            Product.objects.select_related("brand", "category")
            .prefetch_related("variants")[:40]
        )
        ranked = []
        for prod in products:
            item = _serialize_sku(prod)
            hay = f"{item['title']} {item['brand']} {item['category']}".lower()
            score = 0
            if budget is not None:
                score += 35 if item["selling_price"] <= budget else -30
            for tok in tokens:
                if tok in hay:
                    score += 18
            if score > 0 or not query:
                ranked.append({**item, "match_score": min(99, max(60, 55 + score))})

        ranked.sort(key=lambda r: r["match_score"], reverse=True)
        return Response(
            {
                "query": query,
                "extracted_budget_inr": budget,
                "results": ranked[:12],
            }
        )
