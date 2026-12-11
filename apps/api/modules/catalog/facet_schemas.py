"""
Slicko 19-Category Taxonomy & Dynamic JSONB Facet Schema Definitions.

Covers:
  - 11 Core Departments (CORE)
  - 8 Curated Comfort, Seasonal & Specialty Collections (COLLECTION)
  - Category-specific size_system + JSONB attribute facet schemas
"""

from __future__ import annotations

from typing import Any

APPAREL_SIZE_SYSTEM = ["XS", "S", "M", "L", "XL", "XXL"]
BOTTOMSWEAR_SIZE_SYSTEM = ["28", "30", "32", "34", "36", "38", "S", "M", "L", "XL"]
KIDS_SIZE_SYSTEM = [
    "0-3M",
    "3-6M",
    "6-12M",
    "1-2Y",
    "2-4Y",
    "4-6Y",
    "6-8Y",
    "8-10Y",
    "10-12Y",
]
MATERNITY_SIZE_SYSTEM = ["S", "M", "L", "XL", "XXL"]
WATCH_SIZE_SYSTEM = ["36mm", "38mm", "40mm", "42mm", "44mm"]
FOOTWEAR_SIZE_SYSTEM = ["UK 5", "UK 6", "UK 7", "UK 8", "UK 9", "UK 10", "UK 11"]
BAGS_SIZE_SYSTEM = [
    "Small / Cabin (55cm)",
    "Medium (65cm)",
    "Large (75cm)",
    "One Size",
]
BEAUTY_SIZE_SYSTEM = ["30ml", "50ml", "100ml", "200ml", "Standard"]
HOME_SIZE_SYSTEM = ["Single", "Queen", "King", "16x16 in", "Set of 4", "One Size"]


APPAREL_FACETS: list[dict[str, Any]] = [
    {
        "key": "fabric",
        "label": "Fabric",
        "type": "multi_select",
        "options": ["Cotton", "Bamboo", "Wool", "Linen", "Modal", "Fleece", "Denim", "Satin"],
    },
    {
        "key": "fit",
        "label": "Fit",
        "type": "multi_select",
        "options": ["Oversized", "Slim", "Relaxed", "Tailored", "Regular"],
    },
    {
        "key": "occasion",
        "label": "Occasion",
        "type": "multi_select",
        "options": ["Work", "Casual", "Festive", "Lounge", "Winter", "Party"],
    },
    {
        "key": "sleeve_length",
        "label": "Sleeve Length",
        "type": "multi_select",
        "options": ["Full Sleeve", "Half Sleeve", "Sleeveless", "3/4th Sleeve"],
    },
    {
        "key": "pattern",
        "label": "Pattern",
        "type": "multi_select",
        "options": ["Solid", "Printed", "Graphic", "Checked", "Striped"],
    },
]

KIDS_FACETS: list[dict[str, Any]] = [
    {
        "key": "age_group",
        "label": "Age Group",
        "type": "multi_select",
        "options": ["0-12 Months", "1-4 Years", "4-8 Years", "8-12 Years"],
    },
    {
        "key": "gender",
        "label": "Gender",
        "type": "multi_select",
        "options": ["Boys", "Girls", "Unisex"],
    },
    {
        "key": "organic_certified",
        "label": "Organic Certified",
        "type": "boolean",
        "options": ["true", "false"],
    },
    {
        "key": "fabric",
        "label": "Fabric",
        "type": "multi_select",
        "options": ["Organic Bamboo", "100% Cotton", "Fleece", "Merino Blend", "Thermal Knit"],
    },
    {
        "key": "warmth_rating",
        "label": "Warmth Rating",
        "type": "multi_select",
        "options": ["All-Season", "Mild Winter", "Heavy Winter"],
    },
]

MATERNITY_FACETS: list[dict[str, Any]] = [
    {
        "key": "stage",
        "label": "Maternity Stage",
        "type": "multi_select",
        "options": ["Pregnancy", "Postpartum/Nursing", "Both"],
    },
    {
        "key": "nursing_access",
        "label": "Nursing Access",
        "type": "multi_select",
        "options": ["Hidden Zip", "Wrap", "Button-Down"],
    },
    {
        "key": "fabric",
        "label": "Fabric",
        "type": "multi_select",
        "options": ["Cotton", "Modal", "Bamboo", "Stretch Jersey"],
    },
]

WATCH_FACETS: list[dict[str, Any]] = [
    {
        "key": "movement",
        "label": "Movement",
        "type": "multi_select",
        "options": ["Swiss Automatic", "Quartz", "Chronograph", "Smartwatch"],
    },
    {
        "key": "strap_material",
        "label": "Strap Material",
        "type": "multi_select",
        "options": ["Stainless Steel", "Leather", "Silicone", "Polycarbonate"],
    },
    {
        "key": "water_resistance",
        "label": "Water Resistance",
        "type": "multi_select",
        "options": ["3 ATM", "5 ATM", "10 ATM"],
    },
    {
        "key": "dial_color",
        "label": "Dial Color",
        "type": "multi_select",
        "options": ["Midnight Black", "Emerald Green", "Sunburst Blue", "Champagne", "Silver"],
    },
]

FOOTWEAR_FACETS: list[dict[str, Any]] = [
    {
        "key": "shoe_type",
        "label": "Shoe Type",
        "type": "multi_select",
        "options": ["Sneakers", "Running", "Formal", "Loafers", "Sandals"],
    },
    {
        "key": "sole_material",
        "label": "Sole Material",
        "type": "multi_select",
        "options": ["Rubber", "EVA", "Air-Cushioned", "Memory Foam"],
    },
    {
        "key": "upper_material",
        "label": "Upper Material",
        "type": "multi_select",
        "options": ["Leather", "Mesh", "Suede", "Knit"],
    },
    {
        "key": "closure",
        "label": "Closure",
        "type": "multi_select",
        "options": ["Lace-Up", "Slip-On", "Velcro"],
    },
]

BAGS_FACETS: list[dict[str, Any]] = [
    {
        "key": "capacity_liters",
        "label": "Capacity",
        "type": "multi_select",
        "options": ["Under 15L", "15L-25L", "26L-40L", "45L+ Cabin", "70L+ Check-In"],
    },
    {
        "key": "laptop_compartment",
        "label": "Laptop Compartment",
        "type": "multi_select",
        "options": ['13"', '15"', '16"', "None"],
    },
    {
        "key": "water_resistant",
        "label": "Water Resistant",
        "type": "boolean",
        "options": ["true", "false"],
    },
    {
        "key": "wheel_type",
        "label": "Wheel Type",
        "type": "multi_select",
        "options": ["360° Spinner", "None"],
    },
]

BEAUTY_FACETS: list[dict[str, Any]] = [
    {
        "key": "skin_type",
        "label": "Skin Type",
        "type": "multi_select",
        "options": ["Oily", "Dry", "Sensitive", "All"],
    },
    {
        "key": "concern",
        "label": "Concern",
        "type": "multi_select",
        "options": ["Hydration", "Glow", "SPF", "Anti-Aging", "Fragrance"],
    },
    {
        "key": "formulation",
        "label": "Formulation",
        "type": "multi_select",
        "options": ["Serum", "Cream", "EDP Perfume", "Gel", "Oil"],
    },
    {
        "key": "cruelty_free",
        "label": "Cruelty-Free",
        "type": "boolean",
        "options": ["true", "false"],
    },
]

HOME_FACETS: list[dict[str, Any]] = [
    {
        "key": "material",
        "label": "Material",
        "type": "multi_select",
        "options": ["300 TC Cotton", "Ceramic", "Linen", "Brass", "Percale Cotton"],
    },
    {
        "key": "room_type",
        "label": "Room Type",
        "type": "multi_select",
        "options": ["Bedroom", "Living Room", "Dining"],
    },
    {
        "key": "care_instructions",
        "label": "Care",
        "type": "multi_select",
        "options": ["Machine Washable", "Hand Wash Only", "Wipe Clean"],
    },
]

# Complete 19-category catalog taxonomy (11 Core Departments + 8 Curated Collections)
CATEGORY_DEFINITIONS: list[dict[str, Any]] = [
    # --- A. 11 CORE DEPARTMENTS ---
    {
        "slug": "mens-clothing",
        "name": "Men's Clothing",
        "department_type": "CORE",
        "icon_name": "shirt",
        "tag": "Core Dept",
        "display_order": 1,
        "description": "Tailored formal shirts, structured blazers, knitwear, polos, chinos, and festive kurtas.",
        "banner_image": "https://images.unsplash.com/photo-1507679799987-c73779587ccf?w=900",
        "subcategories": [
            "Formal Shirts",
            "Blazers & Suits",
            "Polo & Casual Tees",
            "Denim & Chinos",
            "Ethnic Kurtas",
            "Knitwear",
        ],
        "facet_schema": {
            "size_label": "Apparel Size",
            "size_system": APPAREL_SIZE_SYSTEM,
            "attributes": APPAREL_FACETS,
        },
    },
    {
        "slug": "womens-clothing",
        "name": "Women's Clothing",
        "department_type": "CORE",
        "icon_name": "sparkles",
        "tag": "Trending",
        "display_order": 2,
        "description": "Flowy dresses, tailored blouses, denim, ethnic kurta sets, co-ords, and crisp outerwear.",
        "banner_image": "https://images.unsplash.com/photo-1483985988355-763728e1935b?w=900",
        "subcategories": [
            "Dresses & Jumpsuits",
            "Tops & Blouses",
            "Jeans & Trousers",
            "Kurtas & Ethnic Sets",
            "Co-ords",
            "Outerwear",
        ],
        "facet_schema": {
            "size_label": "Apparel Size",
            "size_system": APPAREL_SIZE_SYSTEM,
            "attributes": APPAREL_FACETS,
        },
    },
    {
        "slug": "kids-baby",
        "name": "Kids' & Baby",
        "department_type": "CORE",
        "icon_name": "smile",
        "tag": "Family",
        "display_order": 3,
        "description": "Boys & girls everyday sets, organic bamboo infant wear, and festive kids outfits.",
        "banner_image": "https://images.unsplash.com/photo-1519238263530-99bdd11df2ea?w=900",
        "subcategories": [
            "Boys Clothing",
            "Girls Clothing",
            "Organic Bamboo Infant Wear",
            "Party & Festive Kids",
            "Everyday Sets",
        ],
        "facet_schema": {
            "size_label": "Age Size",
            "size_system": KIDS_SIZE_SYSTEM,
            "attributes": KIDS_FACETS,
        },
    },
    {
        "slug": "watches",
        "name": "Watches",
        "department_type": "CORE",
        "icon_name": "watch",
        "tag": "Flagship",
        "display_order": 4,
        "description": "Swiss automatics, Italian minimalist polycarbonates, chronographs, and AMOLED smartwatches.",
        "banner_image": "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=900",
        "subcategories": [
            "Luxury & Swiss Automatic",
            "Minimalist Analog",
            "Chronographs",
            "Smartwatches",
            "Dress Watches",
        ],
        "facet_schema": {
            "size_label": "Case Diameter",
            "size_system": WATCH_SIZE_SYSTEM,
            "attributes": WATCH_FACETS,
        },
    },
    {
        "slug": "footwear-shoes",
        "name": "Footwear & Shoes",
        "department_type": "CORE",
        "icon_name": "footprints",
        "tag": "Bestseller",
        "display_order": 5,
        "description": "Hype streetwear sneakers, marathon runners, formal Goodyear-welt leathers, and loafers.",
        "banner_image": "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=900",
        "subcategories": [
            "Hype & Streetwear Sneakers",
            "Running & Walking",
            "Formal Leather",
            "Loafers & Boots",
            "Sandals & Ethnic Footwear",
        ],
        "facet_schema": {
            "size_label": "UK Size",
            "size_system": FOOTWEAR_SIZE_SYSTEM,
            "attributes": FOOTWEAR_FACETS,
        },
    },
    {
        "slug": "bags-luggage",
        "name": "Bags & Luggage",
        "department_type": "CORE",
        "icon_name": "briefcase",
        "tag": "Travel",
        "display_order": 6,
        "description": "Ergonomic laptop backpacks, structured leather totes, cabin spinner trolleys, and duffels.",
        "banner_image": "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=900",
        "subcategories": [
            "Laptop Backpacks",
            "Totes & Handbags",
            "Crossbody & Slings",
            "Cabin & Check-In Trolleys",
            "Duffel Bags",
        ],
        "facet_schema": {
            "size_label": "Size / Cabin Class",
            "size_system": BAGS_SIZE_SYSTEM,
            "attributes": BAGS_FACETS,
        },
    },
    {
        "slug": "beauty",
        "name": "Beauty",
        "department_type": "CORE",
        "icon_name": "droplets",
        "tag": "Clean Care",
        "display_order": 7,
        "description": "Clinical serums, Ayurvedic botanicals, luxury EDP fragrances, haircare, and men's grooming.",
        "banner_image": "https://images.unsplash.com/photo-1596462502278-27bfdc403348?w=900",
        "subcategories": [
            "Skincare & Serums",
            "Makeup",
            "Perfumes & Fragrances",
            "Haircare",
            "Men's Grooming",
        ],
        "facet_schema": {
            "size_label": "Pack Volume",
            "size_system": BEAUTY_SIZE_SYSTEM,
            "attributes": BEAUTY_FACETS,
        },
    },
    {
        "slug": "home-living",
        "name": "Home & Living",
        "department_type": "CORE",
        "icon_name": "home",
        "tag": "Living",
        "display_order": 8,
        "description": "300 TC cotton bedsheets, artisanal ceramic decor, linen table runners, and warm ambient lamps.",
        "banner_image": "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?w=900",
        "subcategories": [
            "Bedsheets & Quilts",
            "Cushion Covers",
            "Table & Kitchen Linen",
            "Decor & Ceramics",
            "Lamps & Lighting",
        ],
        "facet_schema": {
            "size_label": "Dimensions / Size",
            "size_system": HOME_SIZE_SYSTEM,
            "attributes": HOME_FACETS,
        },
    },
    {
        "slug": "babyshop",
        "name": "BabyShop",
        "department_type": "CORE",
        "icon_name": "baby",
        "tag": "Newborn",
        "display_order": 9,
        "description": "GOTS-certified organic rompers, muslin swaddles, anti-colic feeding essentials, and newborn gift sets.",
        "banner_image": "https://images.unsplash.com/photo-1522771930-78848d9293e8?w=900",
        "subcategories": [
            "Rompers & Bodysuits",
            "Swaddles & Blankets",
            "Feeding & Bibs",
            "Nursery Essentials",
            "Newborn Gift Sets",
        ],
        "facet_schema": {
            "size_label": "Baby Age",
            "size_system": KIDS_SIZE_SYSTEM[:5],
            "attributes": KIDS_FACETS,
        },
    },
    {
        "slug": "genz",
        "name": "GenZ",
        "department_type": "CORE",
        "icon_name": "flame",
        "tag": "FWD Drop",
        "display_order": 10,
        "description": "Oversized heavyweight graphic tees, parachute cargos, Y2K crops, varsity jackets, and chunky kicks.",
        "banner_image": "https://images.unsplash.com/photo-1529139574466-a303027c1d8b?w=900",
        "subcategories": [
            "Oversized Graphic Tees",
            "Parachute & Cargo Pants",
            "Y2K Crop Tops",
            "Varsity Jackets",
            "Chunky Sneakers",
        ],
        "facet_schema": {
            "size_label": "Drop Size",
            "size_system": APPAREL_SIZE_SYSTEM,
            "attributes": APPAREL_FACETS,
        },
    },
    {
        "slug": "luxe",
        "name": "Luxe",
        "department_type": "CORE",
        "icon_name": "crown",
        "tag": "Authenticated",
        "display_order": 11,
        "description": "Authenticated designer apparel, Swiss horology, full-grain leather goods, and limited capsules.",
        "banner_image": "https://images.unsplash.com/photo-1490481651871-ab68de25d43d?w=900",
        "subcategories": [
            "Designer Apparel",
            "Luxury Timepieces",
            "Premium Leather Goods",
            "Limited-Edition Capsules",
        ],
        "facet_schema": {
            "size_label": "Size / Case",
            "size_system": APPAREL_SIZE_SYSTEM + ["40mm", "42mm", "One Size"],
            "attributes": APPAREL_FACETS[:3] + WATCH_FACETS[:2],
        },
    },
    # --- B. 8 CURATED COMFORT, SEASONAL & SPECIALTY COLLECTIONS ---
    {
        "slug": "winterwear",
        "name": "WinterWear",
        "department_type": "COLLECTION",
        "icon_name": "snowflake",
        "tag": "Seasonal",
        "display_order": 12,
        "description": "Pure merino wool pullovers, lightweight down puffers, cardigans, fleeces, and thermal layers.",
        "banner_image": "https://images.unsplash.com/photo-1516762689617-e1cffcef479d?w=900",
        "subcategories": ["Woollen Pullovers", "Thermals", "Cardigans", "Fleeces", "Puffer Jackets"],
        "facet_schema": {
            "size_label": "Apparel Size",
            "size_system": APPAREL_SIZE_SYSTEM,
            "attributes": APPAREL_FACETS,
        },
    },
    {
        "slug": "night-maxi",
        "name": "Night Maxi",
        "department_type": "COLLECTION",
        "icon_name": "moon",
        "tag": "Comfort Edit",
        "display_order": 13,
        "description": "Full-length breathable pure cotton, buttery modal, and botanical-printed night maxis.",
        "banner_image": "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?w=900",
        "subcategories": ["Pure Cotton Maxis", "Modal Lounge Maxis", "Floral Printed Maxis", "Kaftan Maxis"],
        "facet_schema": {
            "size_label": "Apparel Size",
            "size_system": APPAREL_SIZE_SYSTEM,
            "attributes": APPAREL_FACETS,
        },
    },
    {
        "slug": "sleepwear",
        "name": "Sleepwear",
        "department_type": "COLLECTION",
        "icon_name": "cloud-moon",
        "tag": "Night Edit",
        "display_order": 14,
        "description": "2-piece notched-collar pyjama sets, satin sleep shirts, and breathable cotton shorts sets.",
        "banner_image": "https://images.unsplash.com/photo-1582719188393-bb71ca45dbb9?w=900",
        "subcategories": ["2-Piece Pyjama Sets", "Satin Sleep Shirts", "Cotton Shorts Sets"],
        "facet_schema": {
            "size_label": "Apparel Size",
            "size_system": APPAREL_SIZE_SYSTEM,
            "attributes": APPAREL_FACETS,
        },
    },
    {
        "slug": "loungewear",
        "name": "Loungewear",
        "department_type": "COLLECTION",
        "icon_name": "coffee",
        "tag": "All-Day Soft",
        "display_order": 15,
        "description": "Relaxed WFH co-ord sets, combed jersey tees, and cloud-soft everyday comfort knits.",
        "banner_image": "https://images.unsplash.com/photo-1556905055-8f358a7a47b2?w=900",
        "subcategories": ["Homewear Co-ords", "Soft Jersey Tees", "All-Day Comfort Knits"],
        "facet_schema": {
            "size_label": "Apparel Size",
            "size_system": APPAREL_SIZE_SYSTEM,
            "attributes": APPAREL_FACETS,
        },
    },
    {
        "slug": "new-arrivals",
        "name": "New Arrivals",
        "department_type": "COLLECTION",
        "icon_name": "sparkles",
        "tag": "Last 30 Days",
        "display_order": 16,
        "description": "Dynamic drop feed auto-flagged for fresh products launched across Slicko within the last 30 days.",
        "banner_image": "https://images.unsplash.com/photo-1441986300917-64674bd600d8?w=900",
        "subcategories": ["This Week's Drops", "Trending Fresh Stock", "Bengaluru Express New"],
        "facet_schema": {
            "size_label": "Size",
            "size_system": APPAREL_SIZE_SYSTEM + ["UK 8", "UK 9", "40mm", "One Size"],
            "attributes": APPAREL_FACETS[:3],
        },
    },
    {
        "slug": "bottomswear",
        "name": "Bottomswear",
        "department_type": "COLLECTION",
        "icon_name": "scissors",
        "tag": "Everyday Fit",
        "display_order": 17,
        "description": "Tapered joggers, breezy cotton palazzos, sculpted leggings, wide-leg trousers, and track pants.",
        "banner_image": "https://images.unsplash.com/photo-1541099649105-f69ad21f3246?w=900",
        "subcategories": ["Joggers", "Palazzos", "Leggings", "Wide-Leg Trousers", "Track Pants"],
        "facet_schema": {
            "size_label": "Waist / Size",
            "size_system": BOTTOMSWEAR_SIZE_SYSTEM,
            "attributes": APPAREL_FACETS,
        },
    },
    {
        "slug": "maternity",
        "name": "Maternity",
        "department_type": "COLLECTION",
        "icon_name": "heart",
        "tag": "Mom Care",
        "display_order": 18,
        "description": "Hidden-zip nursing dresses, bump-friendly stretch leggings, and breathable feeding night maxis.",
        "banner_image": "https://images.unsplash.com/photo-1519689680058-324335c77eba?w=900",
        "subcategories": [
            "Nursing-Access Dresses",
            "Bump-Friendly Leggings",
            "Maternity Nightwear",
            "Feeding Maxis",
        ],
        "facet_schema": {
            "size_label": "Maternity Size",
            "size_system": MATERNITY_SIZE_SYSTEM,
            "attributes": MATERNITY_FACETS,
        },
    },
    {
        "slug": "kids-winter-wear",
        "name": "Kids Winter Wear",
        "department_type": "COLLECTION",
        "icon_name": "snowflake",
        "tag": "Cozy Kids",
        "display_order": 19,
        "description": "Warm kids' woollen sets, soft cotton thermal inners, hooded sweaters, and brushed fleece joggers.",
        "banner_image": "https://images.unsplash.com/photo-1514090458221-65bb69cf63e6?w=900",
        "subcategories": [
            "Kids' Woollen Sets",
            "Thermal Inners",
            "Hooded Sweaters",
            "Fleece Joggers",
        ],
        "facet_schema": {
            "size_label": "Kids Age Size",
            "size_system": KIDS_SIZE_SYSTEM,
            "attributes": KIDS_FACETS,
        },
    },
]

CATEGORY_SCHEMA_MAP: dict[str, dict[str, Any]] = {
    item["slug"]: item["facet_schema"] for item in CATEGORY_DEFINITIONS
}
