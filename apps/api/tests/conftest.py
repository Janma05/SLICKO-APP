from decimal import Decimal
import os

import pytest
from rest_framework.test import APIClient

from modules.cart import services as cart_services
from modules.catalog import services as catalog_services
from modules.inventory import services as inventory_services
from modules.users import services as users_services


@pytest.fixture
def api_client() -> APIClient:
    return APIClient()


@pytest.fixture
def demo_user(db):
    user = users_services.upsert_user(
        email="yuva.kishore@gmail.com",
        full_name="Yuva Kishore",
        phone="+91 98765 43210",
        password=os.environ.get("TEST_USER_PASSWORD", "slicko1234"),
        is_premium=True,
    )
    users_services.ensure_default_bengaluru_addresses(user)
    return user


@pytest.fixture
def second_customer(db):
    user = users_services.upsert_user(
        email="ananya.rao@example.in",
        full_name="Ananya Rao",
        phone="+91 98450 11223",
        password=os.environ.get("TEST_USER_PASSWORD", "slicko1234"),
    )
    users_services.ensure_default_bengaluru_addresses(user)
    return user


@pytest.fixture
def staff_admin(db):
    admin = users_services.upsert_user(
        email="admin@slicko.in",
        full_name="Slicko Operations Admin",
        phone="+91 80456 78900",
        password=os.environ.get("TEST_ADMIN_PASSWORD", "slicko-admin-2025"),
        is_staff=True,
        is_superuser=True,
    )
    users_services.ensure_default_bengaluru_addresses(admin)
    return admin


@pytest.fixture
def auth_client(api_client: APIClient, demo_user) -> APIClient:
    tokens = users_services.issue_jwt_pair(demo_user)
    api_client.credentials(HTTP_AUTHORIZATION=f"Bearer {tokens['access']}")
    return api_client


@pytest.fixture
def admin_client(staff_admin) -> APIClient:
    client = APIClient()
    tokens = users_services.issue_jwt_pair(staff_admin)
    client.credentials(HTTP_AUTHORIZATION=f"Bearer {tokens['access']}")
    return client


@pytest.fixture
def seeded_coupons(db):
    slicko10 = cart_services.upsert_coupon(
        code="SLICKO10",
        description="Flat ₹250 off on orders above ₹500",
        discount_type="FLAT",
        discount_value=Decimal("250.00"),
        min_order_inr=Decimal("500.00"),
    )
    first200 = cart_services.upsert_coupon(
        code="FIRST200",
        description="Flat ₹200 off on orders above ₹999",
        discount_type="FLAT",
        discount_value=Decimal("200.00"),
        min_order_inr=Decimal("999.00"),
    )
    return {"SLICKO10": slicko10, "FIRST200": first200}


@pytest.fixture
def make_product_variant(db):
    catalog_services.upsert_category(slug="footwear", name="Footwear")
    catalog_services.upsert_brand(slug="nike", name="Nike")

    def _factory(
        *,
        slug: str = "nike-air-force-1",
        title: str = "Nike Air Force 1 '07",
        sku: str = "NIKE-AF1-UK9-TEST",
        mrp: Decimal = Decimal("5999.00"),
        selling_price: Decimal = Decimal("2499.00"),
        stock: int = 10,
        size: str = "UK 9",
    ):
        product, variants = catalog_services.upsert_product_and_variants(
            slug=slug,
            title=title,
            category_slug="footwear",
            brand_slug="nike",
            variants_data=[
                {
                    "sku": sku,
                    "size": size,
                    "color_name": "Triple White",
                    "color_hex": "#F8FAFC",
                    "mrp": mrp,
                    "selling_price": selling_price,
                    "is_default": True,
                }
            ],
        )
        variant = variants[0]
        inventory_services.upsert_stock_item(
            variant_id=variant.id,
            sku=variant.sku,
            product_title=product.title,
            available_qty=stock,
            low_stock_threshold=5,
        )
        return product, variant

    return _factory
