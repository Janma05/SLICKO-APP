from concurrent.futures import ThreadPoolExecutor
from decimal import Decimal
import threading

from django.db import connections
import pytest

from modules.cart import services as cart_services
from modules.inventory import selectors as inventory_selectors
from modules.inventory import services as inventory_services
from modules.inventory.services import InsufficientStockError
from modules.orders import services as orders_services


@pytest.mark.django_db(transaction=True)
def test_concurrent_checkout_prevents_overselling_last_unit(
    demo_user,
    second_customer,
    make_product_variant,
):
    """
    Two concurrent checkout threads race for a variant with stock = 1.
    select_for_update() inside @transaction.atomic must allow exactly ONE order
    to succeed while the second fails with InsufficientStockError.
    """
    _, variant = make_product_variant(
        slug="nike-af1-last-pair",
        sku="NIKE-AF1-UK9-LAST1",
        mrp=Decimal("5999.00"),
        selling_price=Decimal("2499.00"),
        stock=1,
    )

    # Seed both shoppers' carts with quantity = 1 before racing checkout
    for shopper in (demo_user, second_customer):
        cart = cart_services.get_or_create_cart(user_id=shopper.id)
        cart_services.add_or_update_item(
            cart=cart, variant_id=variant.id, quantity=1, increment=False
        )

    barrier = threading.Barrier(2)

    def _checkout(shopper):
        # Ensure each worker thread opens and cleanly closes its own DB connection
        connections.close_all()
        try:
            barrier.wait(timeout=5)
            order = orders_services.create_order_from_cart(
                user_id=shopper.id,
                customer_name=shopper.full_name,
                customer_email=shopper.email,
                customer_phone=shopper.phone,
            )
            return ("SUCCESS", order.order_number)
        except InsufficientStockError as exc:
            return ("OUT_OF_STOCK", str(exc))
        finally:
            connections.close_all()

    with ThreadPoolExecutor(max_workers=2) as executor:
        futures = [
            executor.submit(_checkout, demo_user),
            executor.submit(_checkout, second_customer),
        ]
        results = [f.result(timeout=15) for f in futures]

    successes = [r for r in results if r[0] == "SUCCESS"]
    failures = [r for r in results if r[0] == "OUT_OF_STOCK"]

    assert len(successes) == 1, f"Expected exactly 1 winning checkout, got {results}"
    assert len(failures) == 1, f"Expected exactly 1 InsufficientStockError, got {results}"

    stock = inventory_selectors.get_stock_snapshot(variant.id)
    assert stock is not None
    assert stock.available_qty == 0
    assert stock.reserved_qty == 1
    assert stock.is_low_stock_alert is True


@pytest.mark.django_db
def test_release_and_commit_reserved_stock_lifecycle(make_product_variant):
    _, variant = make_product_variant(
        slug="nike-af1-lifecycle",
        sku="NIKE-AF1-LIFECYCLE",
        stock=6,
    )

    # Reserve 2 units -> 4 available (<= 5 threshold triggers alert), 2 reserved
    inventory_services.reserve_stock([(variant.id, 2)])
    snap = inventory_selectors.get_stock_snapshot(variant.id)
    assert snap.available_qty == 4
    assert snap.reserved_qty == 2
    assert snap.is_low_stock_alert is True

    # Release 1 unit -> 5 available, 1 reserved
    inventory_services.release_reserved_stock([(variant.id, 1)])
    snap = inventory_selectors.get_stock_snapshot(variant.id)
    assert snap.available_qty == 5
    assert snap.reserved_qty == 1

    # Commit remaining 1 reserved unit -> 5 available, 0 reserved
    inventory_services.commit_reserved_stock([(variant.id, 1)])
    snap = inventory_selectors.get_stock_snapshot(variant.id)
    assert snap.available_qty == 5
    assert snap.reserved_qty == 0
