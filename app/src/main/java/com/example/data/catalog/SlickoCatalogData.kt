package com.example.data.catalog

import com.example.R
import com.example.data.model.Address
import com.example.data.model.BankOffer
import com.example.data.model.CartItem
import com.example.data.model.CashTransaction
import com.example.data.model.CategoryCardItem
import com.example.data.model.ColorVariant
import com.example.data.model.DeliveryPinOption
import com.example.data.model.Order
import com.example.data.model.OrderItemSummary
import com.example.data.model.OrderStatus
import com.example.data.model.Product
import com.example.data.model.ProductReview
import com.example.data.model.QuickCategoryTile
import com.example.data.model.StockStatus
import com.example.data.model.TrackingStep
import com.example.data.model.UpcomingDrop

object SlickoCatalogData {

    val heroBannerDrawable = R.drawable.img_hero_fashion_1796796096217
    val sneakerDrawable = R.drawable.img_prod_sneakers_1796796096825
    val audioDrawable = R.drawable.img_prod_audio_1796796097627
    val lifestyleDrawable = R.drawable.img_prod_lifestyle_1796796096628

    // Distinct high-res campaign backgrounds: Wedding (royal maroon/gold bridal silk) vs Festive (warm diyas/evening lights)
    const val WEDDING_BG_URL =
        "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?auto=format&fit=crop&w=1200&q=80"
    const val FESTIVE_BG_URL =
        "https://images.unsplash.com/photo-1605810230434-7631ac76ec81?auto=format&fit=crop&w=1200&q=80"
    const val CHRISTMAS_BG_URL =
        "https://images.unsplash.com/photo-1512909006721-3d6018887383?auto=format&fit=crop&w=1200&q=80"

    val bengaluruPins = listOf(
        DeliveryPinOption("560041", "Jayanagar 4th Block", "Bengaluru", "Karnataka"),
        DeliveryPinOption("560038", "Indiranagar", "Bengaluru", "Karnataka"),
        DeliveryPinOption("560034", "Koramangala", "Bengaluru", "Karnataka"),
        DeliveryPinOption("560102", "HSR Layout", "Bengaluru", "Karnataka"),
        DeliveryPinOption("560001", "MG Road", "Bengaluru", "Karnataka"),
        DeliveryPinOption("560066", "Whitefield", "Bengaluru", "Karnataka")
    )

    fun addressesFor(fullName: String, phone: String): List<Address> {
        val safeName = fullName.trim().ifBlank { "Slicko Member" }
        val safePhone = phone.trim().ifBlank { "+91 98765 43210" }
        return listOf(
            Address(
                id = "addr_1",
                label = "Home",
                fullName = safeName,
                street = "No. 42, 11th Main Road, 4th Block",
                locality = "Jayanagar",
                city = "Bengaluru",
                state = "Karnataka",
                pinCode = "560041",
                phone = safePhone,
                isDefault = true,
                landmark = "Near Jayanagar BDA Complex",
                gateInstructions = "Ring bell twice; leave with security if away",
                preferredSlot = "Evening (5 PM – 8 PM)"
            ),
            Address(
                id = "addr_2",
                label = "Work",
                fullName = safeName,
                street = "Tower B, 6th Floor, MG Road Business Park",
                locality = "MG Road",
                city = "Bengaluru",
                state = "Karnataka",
                pinCode = "560001",
                phone = safePhone,
                isDefault = false,
                landmark = "Opposite Trinity Metro Station",
                gateInstructions = "Drop at Tower B Reception Desk",
                preferredSlot = "Work Hours (10 AM – 6 PM)"
            )
        )
    }

    val defaultAddresses = addressesFor("Slicko Member", "+91 98765 43210")

    val upcomingDrops = listOf(
        UpcomingDrop(
            id = "drop_af1_midnight",
            title = "Nike Air Force 1 Vault Restock",
            subtitle = "Flat 60% off • Only 50 pairs for Bengaluru",
            startsInLabel = "Tonight • 8:00 PM",
            productSlug = "nike-air-force-1",
            discountBadge = "60% OFF",
            drawableRes = sneakerDrawable
        ),
        UpcomingDrop(
            id = "drop_boat_anc",
            title = "boAt Airdopes Midnight Audio Drop",
            subtitle = "₹1,099 flash price + extra UPI50 cashback",
            startsInLabel = "Tomorrow • 12:00 PM",
            productSlug = "boat-airdopes-141",
            discountBadge = "₹1,099",
            drawableRes = audioDrawable
        ),
        UpcomingDrop(
            id = "drop_levis_linen",
            title = "Levi's Bengaluru Linen Edit",
            subtitle = "Early Prime access before public launch",
            startsInLabel = "Fri • 6:00 PM",
            productSlug = "levis-terracotta-overshirt",
            discountBadge = "EARLY ACCESS",
            drawableRes = heroBannerDrawable
        )
    )

    val bankOffers = listOf(
        BankOffer(
            id = "hdfc_10",
            bankName = "HDFC Bank",
            badge = "10% INSTANT",
            title = "10% instant discount up to ₹300 on HDFC Credit & Debit Cards",
            minSpendInr = 2000,
            discountInr = 250
        ),
        BankOffer(
            id = "icici_emi",
            bankName = "ICICI Bank",
            badge = "NO-COST EMI",
            title = "₹150 instant off + 0% No-Cost EMI for 3 & 6 months",
            minSpendInr = 1500,
            discountInr = 150
        ),
        BankOffer(
            id = "sbi_cashback",
            bankName = "SBI Cards",
            badge = "₹200 OFF",
            title = "Flat ₹200 instant discount on SBI YONO & RuPay cards",
            minSpendInr = 2500,
            discountInr = 200
        )
    )

    // Demo account presets removed — real accounts are registered via SlickoAccountVault / Google Sign-In

    val initialCashTransactions = listOf(
        CashTransaction("tx_cb_500", "₹100 Cashback • Eligible Order ₹500+", "07 Dec 2026", +100, "Men's, Women's, Kids', Watches & Perfumes promo"),
        CashTransaction("tx_1", "Welcome Black Pass Bonus", "01 Dec 2026", +500, "Credited on Premium membership activation"),
        CashTransaction("tx_2", "5% Cashback • #SLK12344", "30 Nov 2026", +150, "Skybags Brat 30L Commuter Backpack"),
        CashTransaction("tx_3", "Referral Reward • Arjun M.", "21 Nov 2026", +250, "Friend completed first Slicko order"),
        CashTransaction("tx_4", "Redeemed on #SLK12342", "18 Nov 2026", -250, "Instant wallet checkout redemption")
    )

    val initialWishlistBoards = mapOf(
        "Sneaker Wishlist" to setOf("nike-air-force-1"),
        "Gym Gear" to setOf("boat-airdopes-141"),
        "Gift Ideas" to setOf("levis-terracotta-overshirt", "artisan-ceramic-vase-set")
    )

    val quickCategories = listOf(
        QuickCategoryTile(
            id = "men",
            label = "Men",
            searchCategory = "Fashion",
            accentHex = 0xFF0F6B4E,
            imageUrl = "https://images.unsplash.com/photo-1516826957135-700dedea698c?auto=format&fit=crop&w=400&q=80",
            fallbackDrawable = heroBannerDrawable
        ),
        QuickCategoryTile(
            id = "women",
            label = "Women",
            searchCategory = "Fashion",
            accentHex = 0xFF9D4E3B,
            imageUrl = "https://images.unsplash.com/photo-1610030469983-98e550d6193c?auto=format&fit=crop&w=400&q=80",
            fallbackDrawable = heroBannerDrawable
        ),
        QuickCategoryTile(
            id = "kids",
            label = "Kids",
            searchCategory = "Kids",
            accentHex = 0xFFD97706,
            imageUrl = "https://images.unsplash.com/photo-1519238263530-99bdd11df2ea?auto=format&fit=crop&w=400&q=80",
            fallbackDrawable = heroBannerDrawable
        ),
        QuickCategoryTile(
            id = "footwear",
            label = "Footwear",
            searchCategory = "Footwear",
            accentHex = 0xFF1C1917,
            imageUrl = "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=400&q=80",
            fallbackDrawable = sneakerDrawable
        ),
        QuickCategoryTile(
            id = "gadgets",
            label = "Gadgets",
            searchCategory = "Electronics",
            accentHex = 0xFF1D4ED8,
            imageUrl = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=400&q=80",
            fallbackDrawable = audioDrawable
        ),
        QuickCategoryTile(
            id = "watches",
            label = "Watches",
            searchCategory = "Watches",
            accentHex = 0xFF78350F,
            imageUrl = "https://images.unsplash.com/photo-1524592094714-0f0654e20314?auto=format&fit=crop&w=400&q=80",
            fallbackDrawable = audioDrawable
        ),
        QuickCategoryTile(
            id = "bags",
            label = "Bags",
            searchCategory = "Sports",
            accentHex = 0xFF3B261D,
            imageUrl = "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=400&q=80",
            fallbackDrawable = lifestyleDrawable
        ),
        QuickCategoryTile(
            id = "beauty",
            label = "Beauty",
            searchCategory = "Beauty",
            accentHex = 0xFFBE185D,
            imageUrl = "https://images.unsplash.com/photo-1541643600914-78b084683601?auto=format&fit=crop&w=400&q=80",
            fallbackDrawable = lifestyleDrawable
        ),
        QuickCategoryTile(
            id = "home",
            label = "Home & Living",
            searchCategory = "Home",
            accentHex = 0xFF7C5A43,
            imageUrl = "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=400&q=80",
            fallbackDrawable = lifestyleDrawable
        )
    )

    val categoryCards = listOf(
        CategoryCardItem(
            id = "cat_fashion",
            name = "Fashion",
            filterGroup = "Fashion",
            countLabel = "25k+ products",
            tagline = "Ethnic silk, denim & everyday wear",
            drawableRes = heroBannerDrawable,
            accentHex = 0xFF3B261D,
            imageUrl = "https://images.unsplash.com/photo-1610030469983-98e550d6193c?auto=format&fit=crop&w=700&q=80"
        ),
        CategoryCardItem(
            id = "cat_watches",
            name = "Watches",
            filterGroup = "Watches",
            countLabel = "Up to 45% OFF",
            tagline = "Chronographs & luxury timepieces",
            drawableRes = audioDrawable,
            accentHex = 0xFF78350F,
            imageUrl = "https://images.unsplash.com/photo-1524592094714-0f0654e20314?auto=format&fit=crop&w=700&q=80"
        ),
        CategoryCardItem(
            id = "cat_electronics",
            name = "Electronics",
            filterGroup = "Electronics",
            countLabel = "12k+ products",
            tagline = "Audio, wearables & smart tech",
            drawableRes = audioDrawable,
            accentHex = 0xFF0F6B4E,
            imageUrl = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=700&q=80"
        ),
        CategoryCardItem(
            id = "cat_footwear",
            name = "Footwear",
            filterGroup = "Fashion",
            countLabel = "9k+ products",
            tagline = "Court sneakers & everyday kicks",
            drawableRes = sneakerDrawable,
            accentHex = 0xFF1C1917,
            imageUrl = "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=700&q=80"
        ),
        CategoryCardItem(
            id = "cat_beauty",
            name = "Beauty",
            filterGroup = "Beauty",
            countLabel = "Up to 45% OFF",
            tagline = "Fine perfumes, oud & skincare",
            drawableRes = lifestyleDrawable,
            accentHex = 0xFF9F1239,
            imageUrl = "https://images.unsplash.com/photo-1541643600914-78b084683601?auto=format&fit=crop&w=700&q=80"
        ),
        CategoryCardItem(
            id = "cat_kids",
            name = "Kids",
            filterGroup = "Fashion",
            countLabel = "7k+ products",
            tagline = "Festive & organic everyday outfits",
            drawableRes = heroBannerDrawable,
            accentHex = 0xFFD97706,
            imageUrl = "https://images.unsplash.com/photo-1519238263530-99bdd11df2ea?auto=format&fit=crop&w=700&q=80"
        ),
        CategoryCardItem(
            id = "cat_home",
            name = "Home",
            filterGroup = "Home",
            countLabel = "8k+ products",
            tagline = "Warm ceramic decor & living",
            drawableRes = lifestyleDrawable,
            accentHex = 0xFF785139,
            imageUrl = "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=700&q=80"
        ),
        CategoryCardItem(
            id = "cat_sports",
            name = "Sports",
            filterGroup = "Sports",
            countLabel = "6k+ products",
            tagline = "Urban backpacks & training gear",
            drawableRes = sneakerDrawable,
            accentHex = 0xFF047857,
            imageUrl = "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=700&q=80"
        )
    )

    val brandStrip = listOf(
        "Nalli", "Manyavar", "Seiko", "Sony", "Apple", "Nike", "New Balance", "ASICS",
        "Da Milano", "Mokobara", "Rare Rabbit", "Levi's", "Titan", "Casio", "Dyson",
        "Forest Essentials", "Bella Vita", "Marshall", "JBL", "Ray-Ban", "Fabindia", "boAt"
    )

    private val coreProducts = listOf(
        Product(
            slug = "banarasi-silk-saree",
            title = "Royal Handwoven Banarasi Silk Saree",
            brand = "Banarasi Weaves",
            category = "Fashion",
            wishlistCategory = "Fashion",
            priceInr = 3499,
            mrpInr = 6999,
            rating = 4.9,
            reviewCount = 4820,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("Free Size (6.3m + Blouse)"),
            colors = listOf(
                ColorVariant(
                    name = "Crimson Red",
                    colorHex = 0xFF9B1C2C,
                    imageUrl = "https://images.unsplash.com/photo-1610030469983-98e550d6193c?auto=format&fit=crop&w=900&q=80",
                    priceDeltaInr = 0
                ),
                ColorVariant(
                    name = "Royal Emerald",
                    colorHex = 0xFF0F6B4E,
                    imageUrl = "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?auto=format&fit=crop&w=900&q=80",
                    priceDeltaInr = 200
                ),
                ColorVariant(
                    name = "Mustard Gold",
                    colorHex = 0xFFD4A017,
                    imageUrl = "https://images.unsplash.com/photo-1617627143750-d86bc21e42bb?auto=format&fit=crop&w=900&q=80",
                    priceDeltaInr = 100
                ),
                ColorVariant(
                    name = "Peacock Blue",
                    colorHex = 0xFF0E6BA8,
                    imageUrl = "https://images.unsplash.com/photo-1594463750939-ebb28c3f7f75?auto=format&fit=crop&w=900&q=80",
                    priceDeltaInr = 300
                )
            ),
            primaryDrawable = heroBannerDrawable,
            galleryDrawables = listOf(heroBannerDrawable, lifestyleDrawable),
            description = "Heirloom Katan Banarasi silk saree woven with authentic gold zari floral jaal motifs and a rich contrast pallu. Comes with an unstitched 0.8m zari-bordered brocade blouse piece — ideal for weddings and festive evenings.",
            specifications = mapOf(
                "Fabric" to "Pure Katan Silk Blend with Zari Weave",
                "Length" to "5.5m Saree + 0.8m Unstitched Blouse",
                "Occasion" to "Wedding, Reception, Festive Celebrations",
                "Wash Care" to "Dry Clean Only",
                "Origin" to "Varanasi, Uttar Pradesh • Handloom Mark"
            ),
            reviews = listOf(
                ProductReview("rs1", "Deepika Shenoy", 5, "1 day ago", "The Crimson Red zari shine looks breathtaking under wedding lights. Worth every rupee!", true, listOf("Value for Money", "True to Size"), true),
                ProductReview("rs2", "Kavya Ramesh", 5, "4 days ago", "Switched to Royal Emerald and it drapes effortlessly without feeling heavy.", true, listOf("Comfort", "Value for Money"), true)
            ),
            tags = setOf("bestsellers", "trending", "wedding", "festive", "saree", "women", "ethnic", "banarasi"),
            isDealOfTheDay = true,
            imageUrl = "https://images.unsplash.com/photo-1610030469983-98e550d6193c?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "titan-chronograph-watch",
            title = "Titan Edge Heritage Chronograph Watch",
            brand = "Titan",
            category = "Watches",
            wishlistCategory = "Electronics",
            priceInr = 3299,
            mrpInr = 5999,
            rating = 4.8,
            reviewCount = 7410,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("40mm", "42mm"),
            colors = listOf(
                ColorVariant("Midnight Dial", 0xFF1F2937, "https://images.unsplash.com/photo-1524592094714-0f0654e20314?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Champagne Gold", 0xFFC59B27, "https://images.unsplash.com/photo-1522312346375-d1a52e2b99b3?auto=format&fit=crop&w=900&q=80", 200)
            ),
            primaryDrawable = audioDrawable,
            galleryDrawables = listOf(audioDrawable, lifestyleDrawable),
            description = "Slim brushed stainless-steel chronograph with sapphire-coated crystal, luminous indices, and 5 ATM water resistance. Eligible for Slicko's 45% OFF Watches & Perfumes spotlight.",
            specifications = mapOf(
                "Case Diameter" to "42mm Brushed Stainless Steel",
                "Movement" to "Precision Quartz Chronograph",
                "Water Resistance" to "5 ATM / 50 Meters",
                "Warranty" to "24 Months Titan India Warranty"
            ),
            reviews = listOf(
                ProductReview("rw1", "Suresh Kamath", 5, "2 days ago", "Super clean dial and 45% off made it an instant steal for wedding gifting.", true, listOf("Value for Money"), true)
            ),
            tags = setOf("bestsellers", "trending", "watches", "men", "gift", "festive", "cashback"),
            isDealOfTheDay = true,
            imageUrl = "https://images.unsplash.com/photo-1524592094714-0f0654e20314?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "bella-vita-royal-oud-perfume",
            title = "Bella Vita Royal Oud & Saffron EDP 100ml",
            brand = "Bella Vita",
            category = "Beauty",
            wishlistCategory = "Home",
            priceInr = 849,
            mrpInr = 1549,
            rating = 4.7,
            reviewCount = 11290,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("50ml", "100ml"),
            colors = listOf(
                ColorVariant("Royal Oud", 0xFF78350F, "https://images.unsplash.com/photo-1541643600914-78b084683601?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Rose Amber", 0xFF9F1239, "https://images.unsplash.com/photo-1594035910387-fea47794261f?auto=format&fit=crop&w=900&q=80", 50)
            ),
            primaryDrawable = lifestyleDrawable,
            galleryDrawables = listOf(lifestyleDrawable),
            description = "Long-lasting unisex Eau de Parfum layered with Kashmiri saffron, warm agarwood oud, and Madagascar vanilla. Lasts 10+ hours through festive celebrations.",
            specifications = mapOf(
                "Concentration" to "Eau de Parfum (20% Perfume Oils)",
                "Top Notes" to "Saffron, Bergamot, Cardamom",
                "Base Notes" to "Smoky Oud, Amber, Sandalwood",
                "Longevity" to "10–12 Hours"
            ),
            reviews = listOf(
                ProductReview("rp1", "Aishwarya Rao", 5, "3 days ago", "Rich festive fragrance and got ₹100 cashback in my Slicko Smart Wallet!", true, listOf("Value for Money"), true)
            ),
            tags = setOf("bestsellers", "perfume", "perfumes", "beauty", "gift", "festive", "cashback"),
            isDealOfTheDay = true,
            imageUrl = "https://images.unsplash.com/photo-1541643600914-78b084683601?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "manyavar-festive-kurta-set",
            title = "Manyavar Zari Silk Festive Kurta Set",
            brand = "Manyavar",
            category = "Fashion",
            wishlistCategory = "Fashion",
            priceInr = 2299,
            mrpInr = 4199,
            rating = 4.7,
            reviewCount = 3190,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("S", "M", "L", "XL", "XXL"),
            colors = listOf(
                ColorVariant("Ivory Gold", 0xFFF5ECD7, "https://images.unsplash.com/photo-1597983073493-88cd35cf93b0?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Regal Maroon", 0xFF7F1D1D, "https://images.unsplash.com/photo-1610030469983-98e550d6193c?auto=format&fit=crop&w=900&q=80", 150)
            ),
            primaryDrawable = heroBannerDrawable,
            galleryDrawables = listOf(heroBannerDrawable),
            description = "Tailored art-silk festive kurta paired with a tapered churidar pajama featuring subtle jacquard mandarin collar detailing for weddings and Diwali evenings.",
            specifications = mapOf(
                "Fabric" to "Jacquard Art Silk Blend",
                "Fit" to "Regular Festive Fit",
                "Includes" to "Kurta + Churidar Bottom"
            ),
            reviews = listOf(
                ProductReview("rk1", "Darshan Hegde", 5, "5 days ago", "Clean collar embroidery and breathable lining for Bengaluru weather.", true, listOf("True to Size", "Comfort"), false)
            ),
            tags = setOf("wedding", "festive", "ethnic", "men", "kurta", "cashback"),
            isDealOfTheDay = true,
            imageUrl = "https://images.unsplash.com/photo-1597983073493-88cd35cf93b0?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "levis-511-slim-jeans",
            title = "Levi's 511 Slim Fit Branded Jeans",
            brand = "Levi's",
            category = "Fashion",
            wishlistCategory = "Fashion",
            priceInr = 2199,
            mrpInr = 3999,
            rating = 4.6,
            reviewCount = 8940,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("30", "32", "34", "36"),
            colors = listOf(
                ColorVariant("Dark Indigo", 0xFF1E3A5F, "https://images.unsplash.com/photo-1542272604-787c3835535d?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Charcoal Wash", 0xFF27272A, "https://images.unsplash.com/photo-1541099649105-f69ad21f3246?auto=format&fit=crop&w=900&q=80", 0)
            ),
            primaryDrawable = heroBannerDrawable,
            galleryDrawables = listOf(heroBannerDrawable),
            description = "Signature Levi's 511 slim-fit stretch denim engineered with All-Season Tech fabric for effortless weekday-to-weekend versatility.",
            specifications = mapOf(
                "Fabric" to "98% Cotton, 2% Elastane Stretch Denim",
                "Fit" to "511 Slim Fit • Mid Rise",
                "Wash" to "Eco-Waterless Indigo Rinse"
            ),
            reviews = listOf(
                ProductReview("rj1", "Manjunath K.", 5, "4 days ago", "Authentic Levi's fit and zero knee bagging after multiple washes.", true, listOf("True to Size", "Comfort"), false)
            ),
            tags = setOf("bestsellers", "jeans", "denim", "men", "branded", "cashback"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1542272604-787c3835535d?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "uspa-supima-tshirt",
            title = "U.S. Polo Assn. Supima Crew T-Shirt",
            brand = "U.S. Polo Assn.",
            category = "Fashion",
            wishlistCategory = "Fashion",
            priceInr = 799,
            mrpInr = 1499,
            rating = 4.5,
            reviewCount = 5210,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("S", "M", "L", "XL"),
            colors = listOf(
                ColorVariant("Forest Emerald", 0xFF0F6B4E, "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Crisp White", 0xFFF9FAFB, "https://images.unsplash.com/photo-1581655353564-df123a1eb820?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Jet Black", 0xFF18181B, "https://images.unsplash.com/photo-1503341504253-dff4815485f1?auto=format&fit=crop&w=900&q=80", 0)
            ),
            primaryDrawable = heroBannerDrawable,
            galleryDrawables = listOf(heroBannerDrawable),
            description = "Ultra-soft 220 GSM combed Supima cotton crew-neck tee that pairs effortlessly with branded jeans and tailored chino shorts.",
            specifications = mapOf(
                "Fabric" to "100% Bio-Washed Supima Cotton",
                "GSM" to "220 GSM Breathable Jersey",
                "Neckline" to "Ribbed Anti-Sag Crew Neck"
            ),
            reviews = listOf(
                ProductReview("rt1", "Rahul Nair", 5, "3 days ago", "Soft fabric and holds shape well. Great combo with Levi's jeans.", true, listOf("Comfort", "Value for Money"), false)
            ),
            tags = setOf("tshirt", "t-shirt", "men", "branded", "cashback"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "jack-jones-chino-shorts",
            title = "Jack & Jones Tailored Chino Shorts",
            brand = "Jack & Jones",
            category = "Fashion",
            wishlistCategory = "Fashion",
            priceInr = 999,
            mrpInr = 1899,
            rating = 4.6,
            reviewCount = 2640,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("30", "32", "34", "36"),
            colors = listOf(
                ColorVariant("Sandstone Khaki", 0xFFCDB79E, "https://images.unsplash.com/photo-1591195853828-11db59a44f6b?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Navy Ink", 0xFF1E293B, "https://images.unsplash.com/photo-1565084888279-aca607ecce0c?auto=format&fit=crop&w=900&q=80", 0)
            ),
            primaryDrawable = heroBannerDrawable,
            galleryDrawables = listOf(heroBannerDrawable),
            description = "Above-knee stretch cotton twill chino shorts tailored for warm Bengaluru weekends with deep utility pockets.",
            specifications = mapOf(
                "Fabric" to "97% Cotton Twill, 3% Elastane",
                "Length" to "9-inch Inseam",
                "Pockets" to "2 Side Slant + 2 Buttoned Welt Pockets"
            ),
            reviews = listOf(
                ProductReview("rsh1", "Nitin Rao", 5, "1 week ago", "Clean tailored length and breathable twill fabric.", true, listOf("Comfort"), false)
            ),
            tags = setOf("shorts", "men", "casual", "cashback"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1591195853828-11db59a44f6b?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "kidbea-festive-kids-set",
            title = "Kidbea Organic Cotton Festive Kids Set",
            brand = "Kidbea",
            category = "Kids",
            wishlistCategory = "Fashion",
            priceInr = 999,
            mrpInr = 1799,
            rating = 4.8,
            reviewCount = 1860,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("2-4Y", "4-6Y", "6-8Y", "8-10Y"),
            colors = listOf(
                ColorVariant("Marigold Glow", 0xFFD97706, "https://images.unsplash.com/photo-1519238263530-99bdd11df2ea?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Mint Festive", 0xFF10B981, "https://images.unsplash.com/photo-1503919545889-aef636e10ad4?auto=format&fit=crop&w=900&q=80", 0)
            ),
            primaryDrawable = heroBannerDrawable,
            galleryDrawables = listOf(heroBannerDrawable),
            description = "GOTS-certified organic bamboo-cotton festive ethnic set designed for all-day softness and zero skin irritation for kids.",
            specifications = mapOf(
                "Fabric" to "100% Organic Bamboo Cotton",
                "Certification" to "GOTS Skin-Safe Certified",
                "Occasion" to "Festive, Family Gatherings, Christmas"
            ),
            reviews = listOf(
                ProductReview("rkd1", "Shruti Kulkarni", 5, "2 days ago", "Super soft fabric for my 5-year-old and bright festive colour.", true, listOf("Comfort", "True to Size"), false)
            ),
            tags = setOf("kids", "festive", "christmas", "cashback"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1519238263530-99bdd11df2ea?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "nike-air-force-1",
            title = "Nike Air Force 1 '07 Low",
            brand = "Nike",
            category = "Footwear",
            wishlistCategory = "Footwear",
            priceInr = 2499,
            mrpInr = 5999,
            rating = 4.6,
            reviewCount = 12856,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("UK 6", "UK 7", "UK 8", "UK 9", "UK 10", "UK 11"),
            colors = listOf(
                ColorVariant("Triple White", 0xFFFDFCFA),
                ColorVariant("Obsidian Black", 0xFF1E1E1E),
                ColorVariant("Forest Emerald", 0xFF0F6B4E)
            ),
            primaryDrawable = sneakerDrawable,
            galleryDrawables = listOf(sneakerDrawable, heroBannerDrawable, sneakerDrawable),
            description = "The radiance lives on in the Nike Air Force 1 '07. Crossing hardwood comfort with off-court flair, this icon pairs crisp stitched leather overlays with encapsulated Air cushioning for all-day Bengaluru streets comfort.",
            specifications = mapOf(
                "Upper Material" to "Full-grain pebbled leather",
                "Sole" to "Non-marking rubber cupsole with pivot circles",
                "Cushioning" to "Nike Air heel unit",
                "Closure" to "Lace-up with metal dubrae",
                "Country of Origin" to "Vietnam • Imported by Nike India"
            ),
            reviews = listOf(
                ProductReview("r1", "Rohan Kulkarni", 5, "2 days ago", "Authentic pair, super clean stitching and arrived same-day in Jayanagar.", true, listOf("Comfort", "True to Size", "Value for Money"), true),
                ProductReview("r2", "Ananya Nair", 5, "1 week ago", "True to UK size. Pairs effortlessly with denim and linen trousers.", true, listOf("True to Size", "Comfort"), true),
                ProductReview("r3", "Karthik S.", 4, "2 weeks ago", "Great deal at ₹2,499 with Slicko coupon. Packaging was pristine.", true, listOf("Value for Money"), false)
            ),
            tags = setOf("bestsellers", "trending", "sneakers", "running", "shoes"),
            isDealOfTheDay = true
        ),
        Product(
            slug = "boat-airdopes-141",
            title = "boAt Airdopes 141 ANC TWS",
            brand = "boAt",
            category = "Electronics",
            wishlistCategory = "Electronics",
            priceInr = 1299,
            mrpInr = 4490,
            rating = 4.5,
            reviewCount = 34120,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("Standard"),
            colors = listOf(
                ColorVariant("Bold Black", 0xFF1F2421),
                ColorVariant("Cider Cream", 0xFFE5DACB),
                ColorVariant("Emerald Pulse", 0xFF0F6B4E)
            ),
            primaryDrawable = audioDrawable,
            galleryDrawables = listOf(audioDrawable, lifestyleDrawable),
            description = "42 hours of nonstop playback with ASAP fast charge, ENx environmental noise cancellation for crystal-clear calls, and low-latency BEAST mode engineered for commuters and gamers.",
            specifications = mapOf(
                "Playback Time" to "Up to 42 Hours total",
                "Fast Charge" to "5 mins = 75 mins playback (USB-C)",
                "Water Resistance" to "IPX4 Sweat & Splash Proof",
                "Driver Size" to "8mm Signature Bass Drivers",
                "Warranty" to "1 Year boAt India Warranty"
            ),
            reviews = listOf(
                ProductReview("r4", "Megha Rao", 5, "3 days ago", "Battery lasts almost a full week of office calls. Superb bass and fast charging.", true, listOf("Battery Life", "Value for Money"), true),
                ProductReview("r5", "Siddharth M.", 4, "6 days ago", "Compact case and crisp call mic during Bengaluru traffic.", true, listOf("Comfort", "Battery Life"), false)
            ),
            tags = setOf("bestsellers", "trending", "earbuds", "wireless", "fast charging"),
            isDealOfTheDay = true
        ),
        Product(
            slug = "fire-boltt-ninja-call",
            title = "Fire-Boltt Ninja Call Pro Plus",
            brand = "Samsung",
            category = "Electronics",
            wishlistCategory = "Electronics",
            priceInr = 1699,
            mrpInr = 4999,
            rating = 4.4,
            reviewCount = 9412,
            stockStatus = StockStatus.ONLY_1_LEFT,
            sizes = listOf("44mm", "46mm"),
            colors = listOf(
                ColorVariant("Emerald Strap", 0xFF0F6B4E),
                ColorVariant("Graphite Slate", 0xFF2D3331),
                ColorVariant("Espresso Leather", 0xFF3B261D)
            ),
            primaryDrawable = audioDrawable,
            galleryDrawables = listOf(audioDrawable, heroBannerDrawable),
            description = "Ultra-sharp 1.83\" HD display with Bluetooth calling, AI voice assistant, 100+ sports modes, SpO2 tracking, and 7-day battery endurance in an anodized matte bezel.",
            specifications = mapOf(
                "Display" to "1.83\" 240x284 Full Touch HD",
                "Calling" to "Built-in Speaker & Mic (BT 5.2)",
                "Health Suite" to "24/7 Heart Rate, SpO2, Sleep",
                "Waterproof Rating" to "IP67 Dust & Water Resistant",
                "Battery Life" to "Up to 7 Days typical use"
            ),
            reviews = listOf(
                ProductReview("r6", "Pranav Bhat", 5, "5 days ago", "Emerald strap looks much more premium than the price suggests."),
                ProductReview("r7", "Divya Shetty", 4, "1 week ago", "Clear Bluetooth calls and smooth UI responsiveness.")
            ),
            tags = setOf("new_arrivals", "trending"),
            isDealOfTheDay = true
        ),
        Product(
            slug = "skybags-urban-backpack",
            title = "Skybags Brat 30L Commuter Backpack",
            brand = "Skybags",
            category = "Sports",
            wishlistCategory = "Fashion",
            priceInr = 1499,
            mrpInr = 2999,
            rating = 4.7,
            reviewCount = 6180,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("25L", "30L"),
            colors = listOf(
                ColorVariant("Charcoal Slate", 0xFF374151),
                ColorVariant("Forest Olive", 0xFF28543F),
                ColorVariant("Warm Mocha", 0xFF4B352A)
            ),
            primaryDrawable = lifestyleDrawable,
            galleryDrawables = listOf(lifestyleDrawable, heroBannerDrawable),
            description = "Water-repellent woven twill urban backpack with padded 16-inch laptop sleeve, hidden anti-theft passport pocket, ergonomic mesh back panel, and luggage pass-through strap.",
            specifications = mapOf(
                "Capacity" to "30 Litres • Fits 16\" Laptop",
                "Material" to "600D Water-Repellent Polyester",
                "Compartments" to "3 Main + Front Quick-Access + Bottle Mesh",
                "Weight" to "620 grams",
                "Warranty" to "12 Months International Warranty"
            ),
            reviews = listOf(
                ProductReview("r8", "Vikram Joshi", 5, "4 days ago", "Fits my MacBook Pro, charger, and gym clothes easily."),
                ProductReview("r9", "Sneha Pillai", 5, "2 weeks ago", "Clean minimalist aesthetic without noisy branding.")
            ),
            tags = setOf("bestsellers", "new_arrivals"),
            isDealOfTheDay = true
        ),
        Product(
            slug = "puma-smash-v2",
            title = "Puma Smash V2 Leather Sneakers",
            brand = "Puma",
            category = "Footwear",
            wishlistCategory = "Footwear",
            priceInr = 2199,
            mrpInr = 4499,
            rating = 4.5,
            reviewCount = 8740,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("UK 6", "UK 7", "UK 8", "UK 9", "UK 10"),
            colors = listOf(
                ColorVariant("Cloud White", 0xFFF5F3EE),
                ColorVariant("Espresso Suede", 0xFF3B261D),
                ColorVariant("Pine Green", 0xFF14532D)
            ),
            primaryDrawable = sneakerDrawable,
            galleryDrawables = listOf(sneakerDrawable, heroBannerDrawable),
            description = "Tennis-inspired classic silhouette re-engineered with SoftFoam+ sockliner for plush step-in comfort and a grippy vulcanized outsole built for everyday wear.",
            specifications = mapOf(
                "Insole" to "SoftFoam+ Dual-Density Cushioning",
                "Upper" to "Soft tumbled leather",
                "Outsole" to "Durable grip rubber",
                "Fit" to "Regular fit"
            ),
            reviews = listOf(
                ProductReview("r10", "Arjun Menon", 5, "1 week ago", "SoftFoam insole makes long walks effortless.")
            ),
            tags = setOf("bestsellers", "trending", "sneakers"),
            isDealOfTheDay = true
        ),
        Product(
            slug = "levis-terracotta-overshirt",
            title = "Levi's Linen-Blend Terracotta Overshirt",
            brand = "Levi's",
            category = "Fashion",
            wishlistCategory = "Fashion",
            priceInr = 2299,
            mrpInr = 3999,
            rating = 4.8,
            reviewCount = 2190,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("S", "M", "L", "XL"),
            colors = listOf(
                ColorVariant("Terracotta Clay", 0xFF9A4C2E),
                ColorVariant("Warm Sand", 0xFFD9C7B2),
                ColorVariant("Deep Emerald", 0xFF0F6B4E)
            ),
            primaryDrawable = heroBannerDrawable,
            galleryDrawables = listOf(heroBannerDrawable, lifestyleDrawable),
            description = "Breathable cotton-linen tailored overshirt dyed in warm earth tones. Styled for effortless layering over crisp tees from Bengaluru mornings to evening coffee runs.",
            specifications = mapOf(
                "Fabric" to "55% Linen, 45% Organic Cotton",
                "Fit" to "Relaxed Tailored",
                "Wash Care" to "Cold gentle machine wash",
                "Pockets" to "Single chest utility pocket"
            ),
            reviews = listOf(
                ProductReview("r11", "Nikhil Verma", 5, "3 days ago", "Rich terracotta shade and airy linen weave. Instant favorite.")
            ),
            tags = setOf("new_arrivals", "trending"),
            isDealOfTheDay = false
        ),
        Product(
            slug = "adidas-ultrarun-sneakers",
            title = "Adidas Grand Court 2.0 Sneakers",
            brand = "Adidas",
            category = "Footwear",
            wishlistCategory = "Footwear",
            priceInr = 3499,
            mrpInr = 6599,
            rating = 4.7,
            reviewCount = 5420,
            stockStatus = StockStatus.ONLY_1_LEFT,
            sizes = listOf("UK 7", "UK 8", "UK 9", "UK 10", "UK 11"),
            colors = listOf(
                ColorVariant("Chalk White", 0xFFFAF8F5),
                ColorVariant("Core Black", 0xFF18181B)
            ),
            primaryDrawable = sneakerDrawable,
            galleryDrawables = listOf(sneakerDrawable, heroBannerDrawable),
            description = "Cloudfoam Comfort cushioning meets minimalist 70s court heritage. Made in part with recycled content for sustainable everyday motion.",
            specifications = mapOf(
                "Midsole" to "Cloudfoam Comfort Sockliner",
                "Upper" to "50% Recycled Synthetic Leather",
                "Sole" to "Flexible Cupsole Rubber"
            ),
            reviews = listOf(
                ProductReview("r12", "Tanvi Deshmukh", 5, "6 days ago", "Super comfortable right out of the box.")
            ),
            tags = setOf("new_arrivals", "sneakers"),
            isDealOfTheDay = false
        ),
        Product(
            slug = "artisan-ceramic-vase-set",
            title = "Slicko Studio Matte Ceramic Vase",
            brand = "Slicko Home",
            category = "Home",
            wishlistCategory = "Home",
            priceInr = 899,
            mrpInr = 1799,
            rating = 4.8,
            reviewCount = 1430,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("Medium 22cm", "Tall 30cm"),
            colors = listOf(
                ColorVariant("Speckled Clay", 0xFFC58250),
                ColorVariant("Stone Cream", 0xFFE9E2D8)
            ),
            primaryDrawable = lifestyleDrawable,
            galleryDrawables = listOf(lifestyleDrawable),
            description = "Hand-thrown stoneware ceramic vase finished in a warm speckled terracotta glaze. Ideal for dried eucalyptus stems or minimalist console styling.",
            specifications = mapOf(
                "Material" to "Kiln-fired Stoneware Ceramic",
                "Finish" to "Matte Speckled Tactile Glaze",
                "Height" to "22 cm"
            ),
            reviews = listOf(
                ProductReview("r13", "Aditi Sharma", 5, "1 week ago", "Looks boutique and was double-boxed safely.")
            ),
            tags = setOf("new_arrivals"),
            isDealOfTheDay = false
        ),
        Product(
            slug = "ara-veds-botanical-serum",
            title = "Ara Veds Saffron & Niacinamide Serum",
            brand = "Ara Veds",
            category = "Beauty",
            wishlistCategory = "Home",
            priceInr = 749,
            mrpInr = 1299,
            rating = 4.6,
            reviewCount = 3820,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("30ml", "50ml"),
            colors = listOf(ColorVariant("Amber Glass", 0xFF92400E)),
            primaryDrawable = lifestyleDrawable,
            galleryDrawables = listOf(lifestyleDrawable),
            description = "Ayurvedic Kashmiri saffron blended with 10% Niacinamide and Hyaluronic Acid in UV-protective amber glass for luminous, balanced skin.",
            specifications = mapOf(
                "Volume" to "30 ml Dropper Bottle",
                "Key Actives" to "10% Niacinamide, Saffron Extract, Zinc",
                "Skin Type" to "All Skin Types • Dermatologically Tested"
            ),
            reviews = listOf(
                ProductReview("r14", "Priya Sundaram", 5, "4 days ago", "Lightweight, absorbs quickly with zero stickiness.")
            ),
            tags = setOf("bestsellers"),
            isDealOfTheDay = false
        ),
        Product(
            slug = "skechers-d-lites-pro",
            title = "Skechers Arch Fit Velocity Runner",
            brand = "Skechers",
            category = "Sports",
            wishlistCategory = "Footwear",
            priceInr = 5499,
            mrpInr = 7999,
            rating = 4.9,
            reviewCount = 1920,
            stockStatus = StockStatus.OUT_OF_STOCK,
            sizes = listOf("UK 8", "UK 9", "UK 10"),
            colors = listOf(ColorVariant("Glacier White", 0xFFF3F4F6)),
            primaryDrawable = sneakerDrawable,
            galleryDrawables = listOf(sneakerDrawable),
            description = "Podiatrist-certified arch support engineered from 20 years of foot scan data with ultra-responsive lightweight midsole foam.",
            specifications = mapOf(
                "Support" to "Removable Arch Fit Insole",
                "Upper" to "Breathable Athletic Mesh",
                "Care" to "Machine Washable"
            ),
            reviews = listOf(
                ProductReview("r15", "Harish Gowda", 5, "2 weeks ago", "Unbeatable walking support for 10k+ daily steps.")
            ),
            tags = setOf("sneakers"),
            isDealOfTheDay = false
        )
    )

    val products: List<Product> = coreProducts + SlickoExpandedInventory.products

    val initialCartItems = listOf(
        CartItem(
            id = "cart_1",
            productSlug = "nike-air-force-1",
            selectedSize = "UK 9",
            selectedColor = "Triple White",
            quantity = 1
        ),
        CartItem(
            id = "cart_2",
            productSlug = "fire-boltt-ninja-call",
            selectedSize = "44mm",
            selectedColor = "Emerald Strap",
            quantity = 1
        )
    )

    val initialWishlistSlugs = setOf(
        "nike-air-force-1",
        "boat-airdopes-141",
        "levis-terracotta-overshirt",
        "artisan-ceramic-vase-set"
    )

    val initialOrders = listOf(
        Order(
            orderNumber = "SLK12345",
            placedDate = "06 Dec 2026, 11:20 AM",
            estimatedDelivery = "Arriving Today by 7:00 PM",
            status = OrderStatus.OUT_FOR_DELIVERY,
            items = listOf(
                OrderItemSummary(
                    productSlug = "nike-air-force-1",
                    title = "Nike Air Force 1 '07 Low",
                    variantLabel = "UK 9 • Triple White",
                    quantity = 1,
                    unitPriceInr = 2499,
                    drawableRes = sneakerDrawable
                ),
                OrderItemSummary(
                    productSlug = "boat-airdopes-141",
                    title = "boAt Airdopes 141 ANC TWS",
                    variantLabel = "Bold Black",
                    quantity = 1,
                    unitPriceInr = 1299,
                    drawableRes = audioDrawable
                )
            ),
            subtotalInr = 3798,
            discountInr = 6691,
            couponDiscountInr = 250,
            deliveryFeeInr = 0,
            gstInr = 639,
            totalInr = 4187,
            paymentMethodLabel = "UPI • Verified Handle",
            address = defaultAddresses.first(),
            courierPartner = "BlueDart Express Bengaluru",
            trackingNumber = "BD-BLR-8849201",
            trackingSteps = listOf(
                TrackingStep("Ordered", "Order confirmed & invoice generated", "06 Dec, 11:20 AM", true, false),
                TrackingStep("Shipped", "Picked up from Nelamangala Hub", "07 Dec, 06:45 AM", true, false),
                TrackingStep("Out for Delivery", "With delivery partner Rajesh K. near Jayanagar", "08 Dec, 09:15 AM", false, true),
                TrackingStep("Delivered", "Expected by 7:00 PM today", "Pending", false, false)
            )
        ),
        Order(
            orderNumber = "SLK12344",
            placedDate = "28 Nov 2026, 04:10 PM",
            estimatedDelivery = "Delivered on 30 Nov 2026",
            status = OrderStatus.DELIVERED,
            items = listOf(
                OrderItemSummary(
                    productSlug = "skybags-urban-backpack",
                    title = "Skybags Brat 30L Commuter Backpack",
                    variantLabel = "30L • Charcoal Slate",
                    quantity = 1,
                    unitPriceInr = 1499,
                    drawableRes = lifestyleDrawable
                )
            ),
            subtotalInr = 1499,
            discountInr = 1500,
            couponDiscountInr = 0,
            deliveryFeeInr = 0,
            gstInr = 270,
            totalInr = 1769,
            paymentMethodLabel = "G Pay UPI",
            address = defaultAddresses.first(),
            courierPartner = "Delhivery Surface",
            trackingNumber = "DLV-BLR-5519204",
            trackingSteps = listOf(
                TrackingStep("Ordered", "Order confirmed by Slicko", "28 Nov, 04:10 PM", true, false),
                TrackingStep("Shipped", "Dispatched from Bengaluru FC", "29 Nov, 08:30 AM", true, false),
                TrackingStep("Out for Delivery", "Out for delivery in 560041", "30 Nov, 10:05 AM", true, false),
                TrackingStep("Delivered", "Handed directly to recipient at doorstep", "30 Nov, 01:42 PM", true, true)
            )
        ),
        Order(
            orderNumber = "SLK12342",
            placedDate = "08 Dec 2026, 08:05 AM",
            estimatedDelivery = "Estimated by 11 Dec 2026",
            status = OrderStatus.PROCESSING,
            items = listOf(
                OrderItemSummary(
                    productSlug = "levis-terracotta-overshirt",
                    title = "Levi's Linen-Blend Terracotta Overshirt",
                    variantLabel = "L • Terracotta Clay",
                    quantity = 1,
                    unitPriceInr = 2299,
                    drawableRes = heroBannerDrawable
                )
            ),
            subtotalInr = 2299,
            discountInr = 1700,
            couponDiscountInr = 250,
            deliveryFeeInr = 0,
            gstInr = 369,
            totalInr = 2418,
            paymentMethodLabel = "HDFC VISA •••• 4821",
            address = defaultAddresses.first(),
            courierPartner = "XpressBees Air",
            trackingNumber = "XB-BLR-7731902",
            trackingSteps = listOf(
                TrackingStep("Ordered", "Payment verified • Packing in progress", "08 Dec, 08:05 AM", true, true),
                TrackingStep("Shipped", "Awaiting courier pickup", "Expected tonight", false, false),
                TrackingStep("Out for Delivery", "Will notify via SMS & app", "Pending", false, false),
                TrackingStep("Delivered", "Estimated 11 Dec 2026", "Pending", false, false)
            )
        ),
        Order(
            orderNumber = "SLK12339",
            placedDate = "15 Nov 2026, 07:45 PM",
            estimatedDelivery = "Cancelled • Refund Credited",
            status = OrderStatus.CANCELLED,
            items = listOf(
                OrderItemSummary(
                    productSlug = "puma-smash-v2",
                    title = "Puma Smash V2 Leather Sneakers",
                    variantLabel = "UK 8 • Cloud White",
                    quantity = 1,
                    unitPriceInr = 2199,
                    drawableRes = sneakerDrawable
                )
            ),
            subtotalInr = 2199,
            discountInr = 2300,
            couponDiscountInr = 0,
            deliveryFeeInr = 0,
            gstInr = 396,
            totalInr = 2595,
            paymentMethodLabel = "PhonePe UPI (Refunded)",
            address = defaultAddresses.first(),
            courierPartner = "Slicko Logistics",
            trackingNumber = "SLK-CNL-22019",
            trackingSteps = listOf(
                TrackingStep("Ordered", "Order placed", "15 Nov, 07:45 PM", true, false),
                TrackingStep("Cancelled", "Cancelled by user before dispatch • Instant UPI refund processed", "15 Nov, 08:12 PM", true, true)
            )
        )
    )
}
