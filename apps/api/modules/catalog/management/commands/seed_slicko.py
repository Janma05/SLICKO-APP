"""Idempotent Slicko Seed Engine — populates all 7 modules strictly via module services."""

from dataclasses import asdict
from datetime import timedelta
from decimal import Decimal
import os

from django.core.management.base import BaseCommand
from django.utils import timezone

from modules.cart import services as cart_services
from modules.catalog import selectors as catalog_selectors
from modules.catalog import services as catalog_services
from modules.inventory import services as inventory_services
from modules.orders import services as orders_services
from modules.users import selectors as users_selectors
from modules.users import services as users_services


class Command(BaseCommand):
    help = "Idempotently seed Slicko categories, brands, products, stock, users, coupons, and sample orders."

    def handle(self, *args, **options):
        self.stdout.write(self.style.NOTICE("Seeding Slicko modular monolith..."))

        # 1. Users & Bengaluru PIN Addresses (560041, 560001)
        demo_user = users_services.upsert_user(
            email="yuva.kishore@gmail.com",
            full_name="Yuva Kishore",
            phone="+91 98765 43210",
            password=os.environ.get("SLICKO_DEMO_PASSWORD", "slicko1234"),
            is_premium=True,
        )
        users_services.ensure_default_bengaluru_addresses(demo_user)

        admin_user = users_services.upsert_user(
            email="admin@slicko.in",
            full_name="Slicko Operations Admin",
            phone="+91 80456 78900",
            password=os.environ.get("SLICKO_ADMIN_PASSWORD", "slicko-admin-2025"),
            is_staff=True,
            is_superuser=True,
            is_premium=True,
        )
        users_services.ensure_default_bengaluru_addresses(admin_user)

        home_addr = users_selectors.get_address_snapshot(user_id=demo_user.id)
        addr_dict = (
            asdict(home_addr)
            if home_addr
            else {
                "label": "Home",
                "full_name": "Yuva Kishore",
                "street": "No. 42, 11th Main Road, 4th Block",
                "locality": "Jayanagar",
                "city": "Bengaluru",
                "state": "Karnataka",
                "pin_code": "560041",
                "phone": "+91 98765 43210",
            }
        )

        # 2. Categories
        categories = [
            ("footwear", "Footwear", "footprints", "Sneakers, runners, and everyday comfort", 1),
            ("audio", "Audio & Earbuds", "headphones", "ANC headphones & TWS earbuds", 2),
            ("smartwatches", "Smartwatches", "watch", "AMOLED Bluetooth calling watches", 3),
            ("backpacks", "Backpacks & Travel", "backpack", "Everyday commuter & laptop packs", 4),
            ("fashion", "Apparel & Denim", "shirt", "Modern Indian streetwear & essentials", 5),
            ("electronics", "Tech & Gadgets", "smartphone", "Smart accessories & audio gear", 6),
        ]
        for slug, name, icon, desc, order_idx in categories:
            catalog_services.upsert_category(
                slug=slug,
                name=name,
                icon_name=icon,
                description=desc,
                display_order=order_idx,
            )

        # 3. Brands (all 10 required brands)
        brands = [
            ("nike", "Nike", "Just Do It — Iconic Court & Running Drops"),
            ("adidas", "Adidas", "Impossible Is Nothing — Boost & Originals"),
            ("puma", "Puma", "Forever Faster — Everyday Street Sneakers"),
            ("skechers", "Skechers", "The Comfort Technology Company"),
            ("boat", "boAt", "Plug Into Nirvana — India's #1 Audio Brand"),
            ("fire-boltt", "Fire-Boltt", "Smartwatches Built for Everyday India"),
            ("skybags", "Skybags", "Move In Style — Durable Backpacks"),
            ("sony", "Sony", "Flagship Industry-Leading Noise Cancellation"),
            ("levis", "Levi's", "Original Denim Craftsmanship"),
            ("samsung", "Samsung", "Precision Galaxy Sound & Smart Ecosystem"),
        ]
        for slug, name, tagline in brands:
            catalog_services.upsert_brand(slug=slug, name=name, tagline=tagline)

        # 4. Products, Variants & Inventory StockItems (including low-stock <= 5 items)
        catalog_specs = [
            {
                "slug": "nike-air-force-1",
                "title": "Nike Air Force 1 '07",
                "subtitle": "Crisp leather low-top court icon with Air cushioning",
                "description": (
                    "The radiance lives on in the Nike Air Force 1 '07, the b-ball original "
                    "that puts a fresh spin on crisp overlays, stitched durability, and all-day comfort."
                ),
                "category_slug": "footwear",
                "brand_slug": "nike",
                "image_url": "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=800",
                "badge": "FLASH DROP",
                "tags": ["sneakers", "bestseller", "bengaluru-same-day"],
                "specs": {"Upper": "Full-Grain Leather", "Sole": "Encapsulated Air Rubber"},
                "is_featured": True,
                "rating_avg": Decimal("4.80"),
                "variants": [
                    {"sku": "NIKE-AF1-UK7-WHT", "size": "UK 7", "color_name": "Triple White", "color_hex": "#F8FAFC", "mrp": 5999, "selling_price": 2499, "stock": 18, "is_default": True},
                    {"sku": "NIKE-AF1-UK8-WHT", "size": "UK 8", "color_name": "Triple White", "color_hex": "#F8FAFC", "mrp": 5999, "selling_price": 2499, "stock": 12},
                    {"sku": "NIKE-AF1-UK9-EMR", "size": "UK 9", "color_name": "Emerald Trim", "color_hex": "#0F6B4E", "mrp": 5999, "selling_price": 2499, "stock": 3},
                ],
            },
            {
                "slug": "boat-airdopes-141",
                "title": "boAt Airdopes 141",
                "subtitle": "42H Playback, ENx™ Environmental Noise Cancellation, ASAP™ Charge",
                "description": (
                    "Built for Indian commutes with 8mm boAt Signature Sound drivers, "
                    "IPX4 sweat resistance, and instant wake-n-pair Bluetooth 5.3."
                ),
                "category_slug": "audio",
                "brand_slug": "boat",
                "image_url": "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=800",
                "badge": "UNDER ₹1,499",
                "tags": ["earbuds", "audio", "under-1999"],
                "specs": {"Playback": "42 Hours", "Water Resistance": "IPX4", "Driver": "8mm"},
                "is_featured": True,
                "rating_avg": Decimal("4.50"),
                "variants": [
                    {"sku": "BOAT-AD141-BLK", "size": "Standard", "color_name": "Bold Black", "color_hex": "#18181B", "mrp": 4490, "selling_price": 1299, "stock": 42, "is_default": True},
                    {"sku": "BOAT-AD141-MNT", "size": "Standard", "color_name": "Emerald Mint", "color_hex": "#10B981", "mrp": 4490, "selling_price": 1349, "stock": 4},
                ],
            },
            {
                "slug": "fire-boltt-ninja-call",
                "title": "Fire-Boltt Ninja Call Pro Plus",
                "subtitle": "1.83\" HD Display, Bluetooth Calling, 100+ Sports Modes",
                "description": (
                    "Stay connected right from your wrist with built-in speaker & mic, "
                    "AI voice assistant, SpO2 monitoring, and 7-day battery backup."
                ),
                "category_slug": "smartwatches",
                "brand_slug": "fire-boltt",
                "image_url": "https://images.unsplash.com/photo-1579586337278-3befd40fd17a?w=800",
                "badge": "81% OFF",
                "tags": ["smartwatch", "bluetooth-calling", "fitness"],
                "specs": {"Display": "1.83 inch HD", "Battery": "7 Days", "Calling": "Bluetooth 5.1"},
                "is_featured": True,
                "rating_avg": Decimal("4.40"),
                "variants": [
                    {"sku": "FBLT-NCALL-OBS", "size": "44mm", "color_name": "Obsidian Black", "color_hex": "#111827", "mrp": 7999, "selling_price": 1499, "stock": 25, "is_default": True},
                    {"sku": "FBLT-NCALL-ESP", "size": "44mm", "color_name": "Espresso Leather", "color_hex": "#3B261D", "mrp": 7999, "selling_price": 1599, "stock": 10},
                ],
            },
            {
                "slug": "skybags-backpack",
                "title": "Skybags Brat 22L Backpack",
                "subtitle": "Water-resistant everyday commuter & 15.6\" laptop backpack",
                "description": (
                    "Lightweight polyester daypack featuring padded ergonomic shoulder straps, "
                    "front quick-access organizer pocket, and 12-month pan-India warranty."
                ),
                "category_slug": "backpacks",
                "brand_slug": "skybags",
                "image_url": "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=800",
                "badge": "UNDER ₹999",
                "tags": ["backpack", "travel", "under-999"],
                "specs": {"Capacity": "22 Litres", "Material": "Water-Resistant Polyester"},
                "is_featured": True,
                "rating_avg": Decimal("4.60"),
                "variants": [
                    {"sku": "SKY-BRAT-22L-EMR", "size": "22L", "color_name": "Forest Emerald", "color_hex": "#0F6B4E", "mrp": 2299, "selling_price": 999, "stock": 30, "is_default": True},
                    {"sku": "SKY-BRAT-22L-NVY", "size": "22L", "color_name": "Midnight Navy", "color_hex": "#1E3A5F", "mrp": 2299, "selling_price": 999, "stock": 14},
                ],
            },
            {
                "slug": "puma-smash-v2",
                "title": "Puma Smash V2 Sneakers",
                "subtitle": "Tennis-inspired suede silhouette with SoftFoam+ sockliner",
                "description": (
                    "Soft suede upper paired with a durable rubber cupsole gives the Puma Smash V2 "
                    "effortless everyday versatility for Bengaluru streets."
                ),
                "category_slug": "footwear",
                "brand_slug": "puma",
                "image_url": "https://images.unsplash.com/photo-1608231387042-66d1773070a5?w=800",
                "badge": "TRENDING",
                "tags": ["sneakers", "suede", "casual"],
                "specs": {"Upper": "Soft Suede", "Insole": "SoftFoam+ Comfort"},
                "is_featured": True,
                "rating_avg": Decimal("4.55"),
                "variants": [
                    {"sku": "PUMA-SMV2-UK8-WHT", "size": "UK 8", "color_name": "Chalk / Emerald", "color_hex": "#E7E5E4", "mrp": 3999, "selling_price": 1899, "stock": 4, "is_default": True},
                    {"sku": "PUMA-SMV2-UK9-ESP", "size": "UK 9", "color_name": "Espresso Suede", "color_hex": "#3B261D", "mrp": 3999, "selling_price": 1999, "stock": 11},
                ],
            },
            {
                "slug": "sony-wh-1000xm5",
                "title": "Sony WH-1000XM5",
                "subtitle": "Flagship Wireless Industry-Leading ANC Over-Ear Headphones",
                "description": (
                    "Powered by two processors controlling 8 microphones for unprecedented "
                    "noise cancellation, crystal-clear hands-free calls, and 30-hour battery life."
                ),
                "category_slug": "audio",
                "brand_slug": "sony",
                "image_url": "https://images.unsplash.com/photo-1618366712010-f4ae9c647dcb?w=800",
                "badge": "NO-COST EMI",
                "tags": ["flagship", "anc", "no-cost-emi"],
                "specs": {"Battery": "30 Hours ANC On", "Microphones": "8 Beamforming Mics"},
                "is_featured": True,
                "rating_avg": Decimal("4.90"),
                "variants": [
                    {"sku": "SONY-XM5-BLK", "size": "Over-Ear", "color_name": "Midnight Black", "color_hex": "#0F172A", "mrp": 34990, "selling_price": 26990, "stock": 2, "is_default": True},
                    {"sku": "SONY-XM5-SLV", "size": "Over-Ear", "color_name": "Platinum Silver", "color_hex": "#CBD5E1", "mrp": 34990, "selling_price": 26990, "stock": 7},
                ],
            },
            {
                "slug": "adidas-ultraboost",
                "title": "Adidas Ultraboost Light",
                "subtitle": "Epic energy return with Light BOOST midsole & Primeknit+ upper",
                "description": (
                    "30% lighter BOOST cushioning engineered for high-mileage runners and all-day "
                    "city comfort with Continental™ Rubber traction."
                ),
                "category_slug": "footwear",
                "brand_slug": "adidas",
                "image_url": "https://images.unsplash.com/photo-1556906781-9a412961c28c?w=800",
                "badge": "TOP RATED",
                "tags": ["running", "sneakers", "no-cost-emi"],
                "specs": {"Midsole": "Light BOOST", "Outsole": "Continental Rubber"},
                "is_featured": True,
                "rating_avg": Decimal("4.85"),
                "variants": [
                    {"sku": "ADID-UBL-UK8-BLK", "size": "UK 8", "color_name": "Core Black", "color_hex": "#18181B", "mrp": 18999, "selling_price": 8999, "stock": 9, "is_default": True},
                    {"sku": "ADID-UBL-UK9-WHT", "size": "UK 9", "color_name": "Cloud White", "color_hex": "#F5F5F4", "mrp": 18999, "selling_price": 8999, "stock": 5},
                ],
            },
            {
                "slug": "skechers-go-walk-max",
                "title": "Skechers Go Walk Max",
                "subtitle": "5GEN cushioned slip-on walking shoes with Air-Cooled Goga Mat",
                "description": "Featherweight breathable mesh upper built for effortless daily walks.",
                "category_slug": "footwear",
                "brand_slug": "skechers",
                "image_url": "https://images.unsplash.com/photo-1595950653106-6c9ebd614d3a?w=800",
                "badge": "COMFORT PICK",
                "tags": ["walking", "footwear"],
                "specs": {"Insole": "Air-Cooled Goga Mat"},
                "is_featured": False,
                "rating_avg": Decimal("4.60"),
                "variants": [
                    {"sku": "SKCH-GWM-UK8-GRY", "size": "UK 8", "color_name": "Slate Grey", "color_hex": "#64748B", "mrp": 5499, "selling_price": 2999, "stock": 16, "is_default": True},
                ],
            },
            {
                "slug": "levis-511-slim-denim",
                "title": "Levi's 511 Slim Fit Stretch Jeans",
                "subtitle": "Modern slim-fit denim woven with Levi's Flex comfort stretch",
                "description": "Tailored narrow cut from hip to ankle for versatile day-to-night wear.",
                "category_slug": "fashion",
                "brand_slug": "levis",
                "image_url": "https://images.unsplash.com/photo-1542272604-787c3835535d?w=800",
                "badge": "CLASSIC",
                "tags": ["denim", "fashion"],
                "specs": {"Fit": "Slim Fit", "Fabric": "98% Cotton, 2% Elastane"},
                "is_featured": False,
                "rating_avg": Decimal("4.50"),
                "variants": [
                    {"sku": "LEVI-511-32-IND", "size": "32", "color_name": "Dark Indigo", "color_hex": "#1E293B", "mrp": 4199, "selling_price": 2299, "stock": 22, "is_default": True},
                ],
            },
            {
                "slug": "samsung-galaxy-buds2-pro",
                "title": "Samsung Galaxy Buds2 Pro",
                "subtitle": "24-bit Hi-Fi Audio, Intelligent ANC & 360 Spatial Sound",
                "description": "Studio-grade coaxial 2-way speakers with seamless Galaxy ecosystem switching.",
                "category_slug": "electronics",
                "brand_slug": "samsung",
                "image_url": "https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?w=800",
                "badge": "24-BIT HI-FI",
                "tags": ["audio", "electronics", "anc"],
                "specs": {"Audio": "24-bit Hi-Fi", "Water Resistance": "IPX7"},
                "is_featured": False,
                "rating_avg": Decimal("4.75"),
                "variants": [
                    {"sku": "SMSG-B2P-GRP", "size": "Standard", "color_name": "Graphite", "color_hex": "#334155", "mrp": 17999, "selling_price": 9999, "stock": 8, "is_default": True},
                ],
            },
        ]

        variants_by_sku = {}
        for spec in catalog_specs:
            product, saved_variants = catalog_services.upsert_product_and_variants(
                slug=spec["slug"],
                title=spec["title"],
                subtitle=spec["subtitle"],
                description=spec["description"],
                category_slug=spec["category_slug"],
                brand_slug=spec["brand_slug"],
                image_url=spec["image_url"],
                badge=spec["badge"],
                tags=spec["tags"],
                specs=spec["specs"],
                is_featured=spec["is_featured"],
                rating_avg=spec["rating_avg"],
                variants_data=spec["variants"],
            )
            for v_spec, variant in zip(spec["variants"], saved_variants, strict=False):
                variants_by_sku[variant.sku] = (product, variant)
                inventory_services.upsert_stock_item(
                    variant_id=variant.id,
                    sku=variant.sku,
                    product_title=product.title,
                    available_qty=v_spec["stock"],
                    low_stock_threshold=5,
                )

        # 5. Live Flash Deals with ends_at countdown timestamps
        now = timezone.now()
        flash_deals = [
            ("nike-air-force-1", "NIKE-AF1-UK7-WHT", "Sneaker Vault: Air Force 1 at 58% Off", Decimal("2499.00"), 58, now + timedelta(hours=6), "LIMITED DROP", 1),
            ("boat-airdopes-141", "BOAT-AD141-BLK", "Bengaluru Commute Audio Steal", Decimal("1299.00"), 71, now + timedelta(hours=8), "UNDER ₹1,499", 2),
            ("fire-boltt-ninja-call", "FBLT-NCALL-OBS", "Bluetooth Calling Watch Mega Deal", Decimal("1499.00"), 81, now + timedelta(hours=10), "FLASH 81% OFF", 3),
            ("sony-wh-1000xm5", "SONY-XM5-BLK", "Flagship ANC with 6M No-Cost EMI", Decimal("26990.00"), 23, now + timedelta(hours=14), "NO-COST EMI", 4),
        ]
        for prod_slug, sku, headline, price, disc, ends_at, badge_txt, disp in flash_deals:
            catalog_services.upsert_flash_deal(
                product_slug=prod_slug,
                variant_sku=sku,
                headline=headline,
                deal_price=price,
                discount_percent=disc,
                ends_at=ends_at,
                badge_text=badge_txt,
                display_order=disp,
            )

        # 6. Seed Verified Customer Reviews (idempotent check via catalog selector)
        if not catalog_selectors.list_product_reviews("nike-air-force-1").exists():
            catalog_services.create_review(
                product_slug="nike-air-force-1",
                user_id=demo_user.id,
                author_name="Yuva Kishore",
                rating=5,
                title="Authentic pair delivered same-day in Jayanagar!",
                comment="Box came sealed with genuine tags. Fit is true to UK 8 and super clean.",
            )
            catalog_services.create_review(
                product_slug="sony-wh-1000xm5",
                user_id=demo_user.id,
                author_name="Yuva Kishore",
                rating=5,
                title="Unmatched ANC on Bengaluru flights",
                comment="Blocks cabin hum effortlessly and multipoint Bluetooth works seamlessly.",
            )

        # 7. Coupons (SLICKO10 -> -₹250, FIRST200 -> -₹200, UPI50 -> -₹50)
        cart_services.upsert_coupon(
            code="SLICKO10",
            description="Flat ₹250 off on orders above ₹500",
            discount_type="FLAT",
            discount_value=Decimal("250.00"),
            min_order_inr=Decimal("500.00"),
        )
        cart_services.upsert_coupon(
            code="FIRST200",
            description="Flat ₹200 welcome savings on orders above ₹999",
            discount_type="FLAT",
            discount_value=Decimal("200.00"),
            min_order_inr=Decimal("999.00"),
        )
        cart_services.upsert_coupon(
            code="UPI50",
            description="Instant ₹50 off on UPI & QR orders",
            discount_type="FLAT",
            discount_value=Decimal("50.00"),
            min_order_inr=Decimal("299.00"),
        )

        # 8. Sample Historical & Active Orders (#SLK12345, #SLK12344, #SLK28473, #SLK28472, #SLK28471)
        def _item_payload(sku: str, qty: int = 1) -> dict:
            prod, var = variants_by_sku[sku]
            return {
                "variant_id": var.id,
                "product_slug": prod.slug,
                "product_title": prod.title,
                "brand_name": prod.brand.name,
                "sku": var.sku,
                "size": var.size,
                "color_name": var.color_name,
                "image_url": prod.image_url,
                "quantity": qty,
                "mrp": var.mrp,
                "unit_price": var.selling_price,
            }

        today_base = timezone.localtime(now).replace(minute=15, second=0, microsecond=0)
        sample_orders = [
            {
                "order_number": "#SLK12345",
                "status": "DELIVERED",
                "payment_method": "UPI",
                "coupon_code": "SLICKO10",
                "coupon_discount": Decimal("250.00"),
                "created_at": today_base.replace(hour=6),
                "items": [_item_payload("NIKE-AF1-UK7-WHT", 1), _item_payload("BOAT-AD141-BLK", 1)],
                "timeline": [
                    ("PENDING_PAYMENT", "Order placed via Slicko Android App.", "Bengaluru PIN 560041"),
                    ("PROCESSING", "UPI payment confirmed via yuva@okhdfcbank.", "Bengaluru Fulfillment Hub"),
                    ("SHIPPED", "Dispatched via BlueDart Express.", "Peenya Sortation Center"),
                    ("OUT_FOR_DELIVERY", "Rider Rajesh is 1.2 km away.", "Jayanagar 4th Block"),
                    ("DELIVERED", "Handed over with OTP verification.", "Jayanagar 4th Block, 560041"),
                ],
            },
            {
                "order_number": "#SLK12344",
                "status": "OUT_FOR_DELIVERY",
                "payment_method": "CARD",
                "coupon_code": "",
                "coupon_discount": Decimal("0.00"),
                "created_at": today_base.replace(hour=12),
                "items": [_item_payload("FBLT-NCALL-OBS", 1), _item_payload("SKY-BRAT-22L-EMR", 1)],
                "timeline": [
                    ("PENDING_PAYMENT", "Checkout initiated.", "Bengaluru PIN 560041"),
                    ("PROCESSING", "Card payment verified (Visa •••• 4242).", "Bengaluru Fulfillment Hub"),
                    ("SHIPPED", "Handed over to BlueDart Express.", "Bommanahalli Hub"),
                    ("OUT_FOR_DELIVERY", "Out for delivery — share OTP 4829 at doorstep.", "Jayanagar Delivery Station"),
                ],
            },
            {
                "order_number": "#SLK28473",
                "status": "SHIPPED",
                "payment_method": "EMI",
                "coupon_code": "SLICKO10",
                "coupon_discount": Decimal("250.00"),
                "created_at": today_base.replace(hour=12, minute=45),
                "items": [_item_payload("SONY-XM5-BLK", 1)],
                "timeline": [
                    ("PENDING_PAYMENT", "6-Month No-Cost EMI selected.", "Bengaluru PIN 560001"),
                    ("PROCESSING", "EMI authorization confirmed.", "Bengaluru Fulfillment Hub"),
                    ("SHIPPED", "In transit via BlueDart Air Express.", "MG Road Hub, 560001"),
                ],
            },
            {
                "order_number": "#SLK28472",
                "status": "PROCESSING",
                "payment_method": "UPI",
                "coupon_code": "",
                "coupon_discount": Decimal("0.00"),
                "created_at": today_base.replace(hour=18),
                "items": [_item_payload("ADID-UBL-UK8-BLK", 1)],
                "timeline": [
                    ("PENDING_PAYMENT", "Order created from mobile bag.", "Bengaluru PIN 560041"),
                    ("PROCESSING", "Payment captured; quality-checking box before dispatch.", "Bengaluru Fulfillment Hub"),
                ],
            },
            {
                "order_number": "#SLK28471",
                "status": "DELIVERED",
                "payment_method": "COD",
                "coupon_code": "",
                "coupon_discount": Decimal("0.00"),
                "cod_fee": Decimal("40.00"),
                "created_at": today_base.replace(hour=18, minute=30),
                "items": [_item_payload("PUMA-SMV2-UK8-WHT", 1)],
                "timeline": [
                    ("PENDING_PAYMENT", "COD order confirmed (+₹40 fee).", "Bengaluru PIN 560041"),
                    ("PROCESSING", "Packed at Bengaluru Hub.", "Bengaluru Fulfillment Hub"),
                    ("SHIPPED", "Dispatched via Slicko Logistics.", "Koramangala Hub"),
                    ("OUT_FOR_DELIVERY", "Rider en route.", "Jayanagar 4th Block"),
                    ("DELIVERED", "Delivered and cash collected.", "Jayanagar 4th Block, 560041"),
                ],
            },
        ]

        for order_spec in sample_orders:
            orders_services.seed_sample_order(
                order_number=order_spec["order_number"],
                user_id=demo_user.id,
                customer_name=demo_user.full_name,
                customer_email=demo_user.email,
                customer_phone=demo_user.phone,
                status=order_spec["status"],
                payment_method=order_spec["payment_method"],
                address_snapshot=addr_dict,
                items_data=order_spec["items"],
                timeline_steps=order_spec["timeline"],
                created_at=order_spec["created_at"],
                coupon_code=order_spec["coupon_code"],
                coupon_discount=order_spec["coupon_discount"],
                cod_fee=order_spec.get("cod_fee", Decimal("0.00")),
            )

        low_stock_count = inventory_services.scan_and_flag_low_stock_alerts()

        self.stdout.write(
            self.style.SUCCESS(
                f"Slicko seed complete: {len(categories)} categories, {len(brands)} brands, "
                f"{len(catalog_specs)} products, {len(sample_orders)} orders, "
                f"{low_stock_count} low-stock SKU alert(s)."
            )
        )
