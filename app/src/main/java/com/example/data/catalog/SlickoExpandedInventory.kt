package com.example.data.catalog

import com.example.R
import com.example.data.model.ColorVariant
import com.example.data.model.Product
import com.example.data.model.ProductReview
import com.example.data.model.StockStatus

/**
 * Expanded Slicko Inventory (26 curated Indian-market flagship SKUs across all departments).
 * Every item ships with authentic INR pricing, multi-colour swatch variants, detailed specs,
 * verified buyer reviews, and full compatibility with Fit Match, 30-Day Price History,
 * Multi-Seller Buy Box, Slicko Assured, 60-Min Express, Cashback ₹500→₹100, and Compare 2/4.
 */
object SlickoExpandedInventory {

    val kanchipuramSareeDrawable = R.drawable.img_inv_kanchipuram_saree_1796971351034
    val seikoWatchDrawable = R.drawable.img_inv_seiko_watch_1796971348936
    val sonyXm5Drawable = R.drawable.img_inv_sony_xm5_1796971364324
    val leatherToteDrawable = R.drawable.img_inv_leather_tote_1796971352541
    val sherwaniKurtaDrawable = R.drawable.img_inv_sherwani_kurta_1796971353527

    private val sneakerFallback = R.drawable.img_prod_sneakers_1796796096825
    private val audioFallback = R.drawable.img_prod_audio_1796796097627
    private val lifestyleFallback = R.drawable.img_prod_lifestyle_1796796096628
    private val fashionFallback = R.drawable.img_hero_fashion_1796796096217

    val products: List<Product> = listOf(
        // ═══════════════════════════════════════════════════════════════════════
        // 1. ROYAL BRIDAL, ETHNIC & SAREES
        // ═══════════════════════════════════════════════════════════════════════
        Product(
            slug = "nalli-kanchipuram-bridal-saree",
            title = "Nalli Pure Kanchipuram Zari Bridal Silk Saree",
            brand = "Nalli",
            category = "Fashion",
            wishlistCategory = "Fashion",
            priceInr = 14999,
            mrpInr = 22500,
            rating = 4.9,
            reviewCount = 2640,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("Free Size (6.3m + 0.8m Blouse)"),
            colors = listOf(
                ColorVariant("Bridal Garnet Gold", 0xFF6E1A2B, null, 0),
                ColorVariant("Temple Emerald", 0xFF0F6B4E, "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?auto=format&fit=crop&w=900&q=80", 500),
                ColorVariant("Royal Peacock", 0xFF0E6BA8, "https://images.unsplash.com/photo-1594463750939-ebb28c3f7f75?auto=format&fit=crop&w=900&q=80", 500),
                ColorVariant("Haldi Gold", 0xFFD4A017, "https://images.unsplash.com/photo-1617627143750-d86bc21e42bb?auto=format&fit=crop&w=900&q=80", 300)
            ),
            primaryDrawable = kanchipuramSareeDrawable,
            galleryDrawables = listOf(kanchipuramSareeDrawable, fashionFallback),
            description = "Silk Mark certified handwoven Kanchipuram bridal silk saree crafted with pure mulberry warp and antique korvai temple zari border. Includes a matching 0.8m unstitched zari brocade blouse piece.",
            specifications = mapOf(
                "Fabric" to "100% Pure Mulberry Kanchipuram Silk",
                "Length" to "5.5m Saree + 0.8m Unstitched Brocade Blouse",
                "Certification" to "Silk Mark India & Handloom Mark",
                "Occasion" to "Bridal, Muhurtham, Reception",
                "Wash Care" to "Dry Clean Only"
            ),
            reviews = listOf(
                ProductReview("ex_r1", "Lakshmi Narayanan", 5, "2 days ago", "Authentic heavy korvai weave and genuine zari lustre. Delivered in a rigid velvet keepsake box.", true, listOf("Value for Money", "True to Size"), true),
                ProductReview("ex_r2", "Bhavana Shetty", 5, "6 days ago", "The Bridal Garnet shade photographed magnificently for my sister's reception.", true, listOf("Comfort", "Value for Money"), true)
            ),
            tags = setOf("bestsellers", "trending", "wedding", "festive", "saree", "banarasi", "women", "ethnic", "luxe", "cashback"),
            isDealOfTheDay = true,
            imageUrl = null
        ),
        Product(
            slug = "manyavar-ivory-nehru-jacket-set",
            title = "Manyavar Ivory Embroidered Silk Nehru Jacket & Kurta",
            brand = "Manyavar",
            category = "Fashion",
            wishlistCategory = "Fashion",
            priceInr = 5499,
            mrpInr = 7999,
            rating = 4.8,
            reviewCount = 1940,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("S", "M", "L", "XL", "XXL"),
            colors = listOf(
                ColorVariant("Royal Ivory Gold", 0xFFF5ECD7, null, 0),
                ColorVariant("Velvet Garnet", 0xFF6E1A2B, "https://images.unsplash.com/photo-1597983073493-88cd35cf93b0?auto=format&fit=crop&w=900&q=80", 200),
                ColorVariant("Midnight Navy", 0xFF1B2A4A, "https://images.unsplash.com/photo-1507679799987-c73779587ccf?auto=format&fit=crop&w=900&q=80", 0)
            ),
            primaryDrawable = sherwaniKurtaDrawable,
            galleryDrawables = listOf(sherwaniKurtaDrawable, fashionFallback),
            description = "Three-piece wedding ensemble featuring a raw-silk Mandarin-collar Nehru waistcoat with antique gold resham embroidery, paired with a breathable cream silk kurta and tapered trouser.",
            specifications = mapOf(
                "Fabric" to "Raw Silk Waistcoat + Blended Silk Kurta",
                "Set Contents" to "Nehru Jacket, Full-Sleeve Kurta & Churidar",
                "Fit" to "Tailored Regular Fit",
                "Occasion" to "Sangeet, Wedding Guest, Diwali"
            ),
            reviews = listOf(
                ProductReview("ex_r3", "Prateek Deshpande", 5, "3 days ago", "Sharp shoulder line and subtle antique gold threadwork—zero itchiness.", true, listOf("True to Size", "Comfort"), true)
            ),
            tags = setOf("wedding", "festive", "ethnic", "men", "kurta", "luxe", "cashback"),
            isDealOfTheDay = true,
            imageUrl = null
        ),
        Product(
            slug = "fabindia-chanderi-anarkali-set",
            title = "Fabindia Chanderi Silk Floral Festive Anarkali Set",
            brand = "Fabindia",
            category = "Fashion",
            wishlistCategory = "Fashion",
            priceInr = 4299,
            mrpInr = 6490,
            rating = 4.7,
            reviewCount = 1480,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("XS", "S", "M", "L", "XL", "XXL"),
            colors = listOf(
                ColorVariant("Rose Quartz", 0xFFC86D7A, "https://images.unsplash.com/photo-1583391733981-8498408ee4b6?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Ivory Gold", 0xFFF5EFE6, "https://images.unsplash.com/photo-1496747611176-843222e1e57c?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Sage Green", 0xFF5E8C6A, "https://images.unsplash.com/photo-1515372039744-b8f02a3ae446?auto=format&fit=crop&w=900&q=80", 100)
            ),
            primaryDrawable = fashionFallback,
            galleryDrawables = listOf(fashionFallback, kanchipuramSareeDrawable),
            description = "Featherlight handloom Chanderi cotton-silk Anarkali kurta with delicate zari-trimmed organza dupatta and straight palazzo pants lined in soft mulmul.",
            specifications = mapOf(
                "Fabric" to "Chanderi Silk Cotton with Mulmul Lining",
                "Includes" to "Anarkali Kurta, Palazzo & Organza Dupatta",
                "Sleeves" to "3/4th Sleeves with Gota Edging",
                "Wash Care" to "Gentle Hand Wash / Dry Clean"
            ),
            reviews = listOf(
                ProductReview("ex_r4", "Nandini Menon", 5, "4 days ago", "Airy mulmul lining makes it comfortable even for daytime Bangalore weddings.", true, listOf("Comfort", "True to Size"), true)
            ),
            tags = setOf("wedding", "festive", "women", "ethnic", "kurta", "cashback"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1583391733981-8498408ee4b6?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "biba-georgette-festive-lehenga",
            title = "Biba Embroidered Georgette Festive Lehenga Choli",
            brand = "Biba",
            category = "Fashion",
            wishlistCategory = "Fashion",
            priceInr = 6999,
            mrpInr = 11999,
            rating = 4.8,
            reviewCount = 920,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("XS", "S", "M", "L", "XL"),
            colors = listOf(
                ColorVariant("Wine Maroon", 0xFF722F37, "https://images.unsplash.com/photo-1617627143750-d86bc21e42bb?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Emerald Zari", 0xFF0F6B4E, "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?auto=format&fit=crop&w=900&q=80", 300)
            ),
            primaryDrawable = kanchipuramSareeDrawable,
            galleryDrawables = listOf(kanchipuramSareeDrawable, fashionFallback),
            description = "Ready-to-wear flared georgette lehenga with intricate antique sequin and zari threadwork, paired with a stitched sleeveless choli and scalloped net dupatta.",
            specifications = mapOf(
                "Fabric" to "Poly-Georgette with Cancan Lining",
                "Work" to "Zari & Micro-Sequin Embroidery",
                "Includes" to "Flared Lehenga, Stitched Choli & Dupatta"
            ),
            reviews = listOf(
                ProductReview("ex_r5", "Roshni Verma", 5, "5 days ago", "Beautiful flare and pre-stitched fit right out of the Slicko garment bag.", true, listOf("True to Size"), true)
            ),
            tags = setOf("wedding", "festive", "women", "ethnic", "lehenga", "cashback"),
            isDealOfTheDay = true,
            imageUrl = "https://images.unsplash.com/photo-1617627143750-d86bc21e42bb?auto=format&fit=crop&w=900&q=80"
        ),

        // ═══════════════════════════════════════════════════════════════════════
        // 2. LUXURY & EVERYDAY WATCHES
        // ═══════════════════════════════════════════════════════════════════════
        Product(
            slug = "seiko-presage-automatic-watch",
            title = "Seiko Presage Cocktail Time Automatic Watch",
            brand = "Seiko",
            category = "Watches",
            wishlistCategory = "Electronics",
            priceInr = 36500,
            mrpInr = 43000,
            rating = 4.9,
            reviewCount = 1320,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("40mm", "42mm"),
            colors = listOf(
                ColorVariant("Mockingbird Emerald", 0xFF0F6B4E, null, 0),
                ColorVariant("Midnight Espresso", 0xFF2A1E1B, "https://images.unsplash.com/photo-1522312346375-d1a52e2b99b3?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Champagne Sunburst", 0xFFD4AF37, "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=900&q=80", 1500)
            ),
            primaryDrawable = seikoWatchDrawable,
            galleryDrawables = listOf(seikoWatchDrawable, audioFallback),
            description = "Iconic Japanese mechanical dress watch powered by Seiko Caliber 4R35 automatic movement with 41-hour power reserve, box-shaped Hardlex crystal, and seven-layer sunburst emerald dial.",
            specifications = mapOf(
                "Caliber" to "Seiko 4R35 Automatic + Manual Winding",
                "Power Reserve" to "41 Hours • Exhibition Caseback",
                "Crystal" to "Box-Shaped Hardlex",
                "Strap" to "Calfskin Leather with Deployment Clasp",
                "Warranty" to "2 Years Seiko India International Warranty"
            ),
            reviews = listOf(
                ProductReview("ex_r6", "Aditya Hegde", 5, "1 day ago", "The emerald sunburst dial shifts colour in sunlight. Authentic Seiko warranty card included.", true, listOf("Value for Money"), true)
            ),
            tags = setOf("bestsellers", "watches", "luxe", "men", "gift", "wedding", "cashback"),
            isDealOfTheDay = true,
            imageUrl = null
        ),
        Product(
            slug = "casio-gshock-ga2100-casioak",
            title = "Casio G-Shock GA-2100 Carbon Core Watch",
            brand = "Casio",
            category = "Watches",
            wishlistCategory = "Electronics",
            priceInr = 7995,
            mrpInr = 9195,
            rating = 4.9,
            reviewCount = 5820,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("44mm"),
            colors = listOf(
                ColorVariant("Stealth Black", 0xFF18181B, "https://images.unsplash.com/photo-1523170335258-f5ed11844a49?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Olive Utility", 0xFF4B5320, "https://images.unsplash.com/photo-1524592094714-0f0654e20314?auto=format&fit=crop&w=900&q=80", 200),
                ColorVariant("Royal Navy", 0xFF1E3A5F, "https://images.unsplash.com/photo-1508685096489-7aacd43bd3b1?auto=format&fit=crop&w=900&q=80", 0)
            ),
            primaryDrawable = seikoWatchDrawable,
            galleryDrawables = listOf(seikoWatchDrawable, audioFallback),
            description = "Ultra-slim 11.8mm octagonal 'CasiOak' G-Shock fortified with Carbon Core Guard structure, 200-meter water resistance, dual LED Super Illuminator, and world time across 31 time zones.",
            specifications = mapOf(
                "Structure" to "Carbon Core Guard Shock Resistant",
                "Water Resistance" to "200 Meters / 20 ATM",
                "Weight" to "51 Grams Ultra-Light",
                "Warranty" to "2 Years Casio India Official Warranty"
            ),
            reviews = listOf(
                ProductReview("ex_r7", "Varun Reddy", 5, "3 days ago", "Registered the serial number on Casio India website immediately—100% genuine.", true, listOf("Comfort", "Value for Money"), true)
            ),
            tags = setOf("bestsellers", "trending", "watches", "men", "sports", "cashback"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1523170335258-f5ed11844a49?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "fossil-jacqueline-rosegold-watch",
            title = "Fossil Jacqueline Rose-Gold Women's Watch",
            brand = "Fossil",
            category = "Watches",
            wishlistCategory = "Fashion",
            priceInr = 8495,
            mrpInr = 12495,
            rating = 4.7,
            reviewCount = 2190,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("36mm"),
            colors = listOf(
                ColorVariant("Rose Gold Blush", 0xFFD4A5A5, "https://images.unsplash.com/photo-1522312346375-d1a52e2b99b3?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Champagne Steel", 0xFFD8C39E, "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=900&q=80", 300)
            ),
            primaryDrawable = seikoWatchDrawable,
            galleryDrawables = listOf(seikoWatchDrawable),
            description = "Timeless 36mm Roman-numeral sunray dial encased in polished rose-gold stainless steel with a quick-release Milanese mesh bracelet—delivered in Fossil's signature collectible tin.",
            specifications = mapOf(
                "Case Size" to "36mm Slim 7mm Profile",
                "Movement" to "3-Hand Date Quartz",
                "Water Resistance" to "3 ATM Splash Resistant",
                "Warranty" to "2 Years Fossil India Warranty"
            ),
            reviews = listOf(
                ProductReview("ex_r8", "Ishita Bose", 5, "5 days ago", "Dainty, polished, and pairs beautifully with both ethnic bangles and office attire.", true, listOf("Value for Money"), true)
            ),
            tags = setOf("watches", "women", "gift", "festive", "cashback"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1522312346375-d1a52e2b99b3?auto=format&fit=crop&w=900&q=80"
        ),

        // ═══════════════════════════════════════════════════════════════════════
        // 3. ELECTRONICS, FLAGSHIP AUDIO & WEARABLES
        // ═══════════════════════════════════════════════════════════════════════
        Product(
            slug = "sony-wh-1000xm5-anc",
            title = "Sony WH-1000XM5 Wireless ANC Headphones",
            brand = "Sony",
            category = "Electronics",
            wishlistCategory = "Electronics",
            priceInr = 26990,
            mrpInr = 34990,
            rating = 4.9,
            reviewCount = 6410,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("Over-Ear"),
            colors = listOf(
                ColorVariant("Midnight Black", 0xFF111827, null, 0),
                ColorVariant("Platinum Silver", 0xFFD6D3D1, "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Smoky Blue", 0xFF2B3E50, "https://images.unsplash.com/photo-1583394838336-acd977736f90?auto=format&fit=crop&w=900&q=80", 500)
            ),
            primaryDrawable = sonyXm5Drawable,
            galleryDrawables = listOf(sonyXm5Drawable, audioFallback),
            description = "Industry-leading active noise cancellation driven by 8 microphones and dual Sony V1 + QN1 processors. Enjoy LDAC Hi-Res Audio, multipoint Bluetooth, crystal-clear calls, and 30-hour battery life.",
            specifications = mapOf(
                "Noise Cancellation" to "Auto NC Optimizer • 8 Mics + Dual Processor",
                "Battery Life" to "30 Hours ANC On (3 min charge = 3 hrs)",
                "Audio Codecs" to "LDAC, AAC, SBC • 30mm Carbon Driver",
                "Warranty" to "1 Year Sony India Official Warranty"
            ),
            reviews = listOf(
                ProductReview("ex_r9", "Gautam Krishnan", 5, "2 days ago", "Silences Bengaluru traffic and aircraft cabin hum effortlessly. Featherlight clamping force.", true, listOf("Battery Life", "Comfort"), true)
            ),
            tags = setOf("bestsellers", "trending", "electronics", "audio", "headphones", "luxe", "wireless"),
            isDealOfTheDay = true,
            imageUrl = null
        ),
        Product(
            slug = "apple-airpods-pro-2-usbc",
            title = "Apple AirPods Pro (2nd Gen, USB-C MagSafe)",
            brand = "Apple",
            category = "Electronics",
            wishlistCategory = "Electronics",
            priceInr = 20990,
            mrpInr = 24900,
            rating = 4.9,
            reviewCount = 9180,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("Standard"),
            colors = listOf(
                ColorVariant("Ceramic White", 0xFFF8FAFC, "https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?auto=format&fit=crop&w=900&q=80", 0)
            ),
            primaryDrawable = audioFallback,
            galleryDrawables = listOf(audioFallback, sonyXm5Drawable),
            description = "Powered by the Apple H2 chip with 2x Active Noise Cancellation, Adaptive Audio, Conversation Awareness, Personalized Spatial Audio, and IP54 dust-and-sweat resistant USB-C MagSafe case.",
            specifications = mapOf(
                "Chip" to "Apple H2 Headphone Chip + U1 Precision Finding",
                "Battery" to "Up to 30 Hours with MagSafe USB-C Case",
                "Resistance" to "IP54 Dust, Sweat & Water Resistant",
                "Warranty" to "1 Year Apple India Limited Warranty"
            ),
            reviews = listOf(
                ProductReview("ex_r10", "Rhea Kapoor", 5, "1 day ago", "Sealed Apple India unit verified with Open-Box OTP at doorstep in 48 minutes!", true, listOf("Battery Life", "Comfort"), true)
            ),
            tags = setOf("bestsellers", "trending", "electronics", "earbuds", "audio", "wireless", "luxe"),
            isDealOfTheDay = true,
            imageUrl = "https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "jbl-flip-6-portable-speaker",
            title = "JBL Flip 6 Waterproof Portable Speaker",
            brand = "JBL",
            category = "Electronics",
            wishlistCategory = "Electronics",
            priceInr = 8999,
            mrpInr = 13999,
            rating = 4.8,
            reviewCount = 4320,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("Standard"),
            colors = listOf(
                ColorVariant("Squad Black", 0xFF18181B, "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Forest Teal", 0xFF0F6B4E, "https://images.unsplash.com/photo-1545454675-3531b543be5d?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Crimson Red", 0xFFB91C1C, "https://images.unsplash.com/photo-1589003077984-894e133dabab?auto=format&fit=crop&w=900&q=80", 200)
            ),
            primaryDrawable = audioFallback,
            galleryDrawables = listOf(audioFallback),
            description = "2-way JBL Original Pro Sound system with racetrack woofer, separate tweeter, and dual passive radiators packed in an IP67 waterproof and dustproof body with 12 hours of playtime.",
            specifications = mapOf(
                "Output Power" to "30W RMS (20W Woofer + 10W Tweeter)",
                "Playtime" to "Up to 12 Hours • USB-C Charging",
                "Durability" to "IP67 Waterproof & Dustproof",
                "Pairing" to "JBL PartyBoost Multi-Speaker"
            ),
            reviews = listOf(
                ProductReview("ex_r11", "Samarth Rao", 5, "4 days ago", "Punchy bass without distortion for house parties and Coorg weekend trips.", true, listOf("Battery Life", "Value for Money"), false)
            ),
            tags = setOf("electronics", "audio", "speaker", "trending", "gift"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "marshall-emberton-2-speaker",
            title = "Marshall Emberton II Portable Bluetooth Speaker",
            brand = "Marshall",
            category = "Electronics",
            wishlistCategory = "Electronics",
            priceInr = 14999,
            mrpInr = 19999,
            rating = 4.9,
            reviewCount = 1850,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("Standard"),
            colors = listOf(
                ColorVariant("Black & Brass", 0xFF1C1917, "https://images.unsplash.com/photo-1545454675-3531b543be5d?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Cream Heritage", 0xFFF5EFE6, "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?auto=format&fit=crop&w=900&q=80", 500)
            ),
            primaryDrawable = sonyXm5Drawable,
            galleryDrawables = listOf(sonyXm5Drawable, audioFallback),
            description = "Iconic rock-and-roll textured vinyl and brass control knob housing True Stereophonic 360° sound, 30+ hours portable playtime, and IP67 rugged water resistance.",
            specifications = mapOf(
                "Soundstage" to "True Stereophonic 360° Dual 10W Class D",
                "Playtime" to "30+ Hours on Single Charge",
                "Build" to "IP67 Rugged Silicone & Metal Grille"
            ),
            reviews = listOf(
                ProductReview("ex_r12", "Kabir Sen", 5, "1 week ago", "Looks like an heirloom centerpiece on my desk and sounds phenomenally warm.", true, listOf("Battery Life"), true)
            ),
            tags = setOf("electronics", "audio", "speaker", "luxe", "gift"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1545454675-3531b543be5d?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "noise-colorfit-pro-5-max",
            title = "Noise ColorFit Pro 5 Max AMOLED Smartwatch",
            brand = "Noise",
            category = "Electronics",
            wishlistCategory = "Electronics",
            priceInr = 3999,
            mrpInr = 8999,
            rating = 4.6,
            reviewCount = 7820,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("44mm", "46mm"),
            colors = listOf(
                ColorVariant("Jet Black", 0xFF111827, "https://images.unsplash.com/photo-1579586337278-3befd40fd17a?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Espresso Leather", 0xFF4A3228, "https://images.unsplash.com/photo-1546868871-7041f2a55e12?auto=format&fit=crop&w=900&q=80", 300),
                ColorVariant("Starlight Gold", 0xFFD6C5A7, "https://images.unsplash.com/photo-1508685096489-7aacd43bd3b1?auto=format&fit=crop&w=900&q=80", 200)
            ),
            primaryDrawable = audioFallback,
            galleryDrawables = listOf(audioFallback),
            description = "1.96\" Always-On AMOLED display with VO2 Max fitness insights, functional rotating crown, SOS emergency alert, BT 5.3 Tru Sync calling, and 7-day battery endurance.",
            specifications = mapOf(
                "Display" to "1.96\" 60Hz AMOLED • 600 Nits",
                "Fitness" to "VO2 Max, Post-Workout Recovery, 100+ Modes",
                "Waterproof" to "IP68 Dust & Water Resistant"
            ),
            reviews = listOf(
                ProductReview("ex_r13", "Devika Kulkarni", 5, "3 days ago", "Super crisp AMOLED screen even outdoors under noon sun.", true, listOf("Battery Life", "Value for Money"), false)
            ),
            tags = setOf("electronics", "watches", "smartwatch", "trending", "new_arrivals"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1579586337278-3befd40fd17a?auto=format&fit=crop&w=900&q=80"
        ),

        // ═══════════════════════════════════════════════════════════════════════
        // 4. FOOTWEAR, RUNNING & SNEAKERS
        // ═══════════════════════════════════════════════════════════════════════
        Product(
            slug = "new-balance-574-heritage",
            title = "New Balance 574 Core Heritage Suede Sneakers",
            brand = "New Balance",
            category = "Footwear",
            wishlistCategory = "Footwear",
            priceInr = 7499,
            mrpInr = 10999,
            rating = 4.8,
            reviewCount = 3940,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("UK 6", "UK 7", "UK 8", "UK 9", "UK 10", "UK 11"),
            colors = listOf(
                ColorVariant("Nimbus Grey", 0xFF9CA3AF, "https://images.unsplash.com/photo-1539185441755-769473a23570?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Varsity Navy", 0xFF1E3A5F, "https://images.unsplash.com/photo-1600185365483-26d7a4cc7519?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Forest Moss", 0xFF2D5A3D, "https://images.unsplash.com/photo-1595950653106-6c9ebd614d3a?auto=format&fit=crop&w=900&q=80", 300)
            ),
            primaryDrawable = sneakerFallback,
            galleryDrawables = listOf(sneakerFallback),
            description = "The most iconic New Balance silhouette ever made—blending plush pigskin suede overlays, breathable mesh, and ENCAP midsole cushioning for effortless all-day walking.",
            specifications = mapOf(
                "Midsole" to "ENCAP Lightweight EVA + Durable Polyurethane Rim",
                "Upper" to "Premium Suede & Breathable Mesh",
                "Fit" to "True to Size • Wide Toe-Box Comfort"
            ),
            reviews = listOf(
                ProductReview("ex_r14", "Aakash Shetty", 5, "2 days ago", "Nimbus Grey suede looks ultra-clean with relaxed denim and chinos.", true, listOf("Comfort", "True to Size"), true)
            ),
            tags = setOf("bestsellers", "trending", "sneakers", "footwear", "shoes", "cashback"),
            isDealOfTheDay = true,
            imageUrl = "https://images.unsplash.com/photo-1539185441755-769473a23570?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "asics-gel-kayano-30-runner",
            title = "ASICS Gel-Kayano 30 Stability Running Shoes",
            brand = "ASICS",
            category = "Footwear",
            wishlistCategory = "Footwear",
            priceInr = 11999,
            mrpInr = 15999,
            rating = 4.9,
            reviewCount = 2410,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("UK 7", "UK 8", "UK 9", "UK 10", "UK 11"),
            colors = listOf(
                ColorVariant("Electric Midnight", 0xFF1E293B, "https://images.unsplash.com/photo-1562183241-b937e95585b6?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Glacier Mint", 0xFF6EE7B7, "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=900&q=80", 0)
            ),
            primaryDrawable = sneakerFallback,
            galleryDrawables = listOf(sneakerFallback),
            description = "Engineered for marathoners and Cubbon Park morning runs with 4D GUIDANCE SYSTEM adaptive stability, PureGEL rearfoot softness, and FF BLAST PLUS ECO cloud cushioning.",
            specifications = mapOf(
                "Cushioning" to "FF BLAST PLUS ECO + PureGEL Technology",
                "Support" to "4D GUIDANCE SYSTEM Adaptive Stability",
                "Weight" to "303g • 10mm Heel Drop"
            ),
            reviews = listOf(
                ProductReview("ex_r15", "Raghavendra M.", 5, "5 days ago", "Ran a 15K in Cubbon Park with zero knee fatigue. Worth every rupee.", true, listOf("Comfort", "True to Size"), true)
            ),
            tags = setOf("running", "sports", "footwear", "sneakers", "shoes", "cashback"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1562183241-b937e95585b6?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "clarks-whiddon-leather-oxford",
            title = "Clarks Whiddon Cap Full-Grain Leather Oxfords",
            brand = "Clarks",
            category = "Footwear",
            wishlistCategory = "Footwear",
            priceInr = 5999,
            mrpInr = 8999,
            rating = 4.7,
            reviewCount = 1620,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("UK 7", "UK 8", "UK 9", "UK 10", "UK 11"),
            colors = listOf(
                ColorVariant("Dark Tan Leather", 0xFF7C4728, "https://images.unsplash.com/photo-1614252235316-8c857d38b5f4?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Classic Black", 0xFF18181B, "https://images.unsplash.com/photo-1533867617858-e7b97e060509?auto=format&fit=crop&w=900&q=80", 0)
            ),
            primaryDrawable = sneakerFallback,
            galleryDrawables = listOf(sneakerFallback),
            description = "Boardroom-ready cap-toe Oxfords crafted in supple full-grain leather with Clarks' removable OrthoLite Ultimate Comfort footbed and flexible TPR outsole.",
            specifications = mapOf(
                "Upper" to "100% Full-Grain Burnished Leather",
                "Footbed" to "OrthoLite Cushioning with Impact Absorption",
                "Occasion" to "Formal, Office, Weddings"
            ),
            reviews = listOf(
                ProductReview("ex_r16", "Sandeep Nair", 5, "1 week ago", "Zero break-in blisters—wore them for a 10-hour conference day.", true, listOf("Comfort", "True to Size"), false)
            ),
            tags = setOf("footwear", "formal", "office", "men", "shoes", "cashback"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1614252235316-8c857d38b5f4?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "birkenstock-arizona-sandals",
            title = "Birkenstock Arizona Birko-Flor Comfort Sandals",
            brand = "Birkenstock",
            category = "Footwear",
            wishlistCategory = "Footwear",
            priceInr = 6990,
            mrpInr = 7990,
            rating = 4.9,
            reviewCount = 3150,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("UK 6", "UK 7", "UK 8", "UK 9", "UK 10"),
            colors = listOf(
                ColorVariant("Mocha Suede", 0xFF6B4F3B, "https://images.unsplash.com/photo-1603487742131-4160ec999306?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Stone Cream", 0xFFD6CFC7, "https://images.unsplash.com/photo-1549298916-b41d501d3772?auto=format&fit=crop&w=900&q=80", 0)
            ),
            primaryDrawable = sneakerFallback,
            galleryDrawables = listOf(sneakerFallback),
            description = "Made-in-Germany anatomically contoured cork-latex footbed with suede lining and dual adjustable matte-metal buckles that mold uniquely to your stride.",
            specifications = mapOf(
                "Footbed" to "Anatomical Natural Cork-Latex",
                "Upper" to "Skin-Friendly Birko-Flor Nubuck Finish",
                "Origin" to "Made in Germany • Authentic Box"
            ),
            reviews = listOf(
                ProductReview("ex_r17", "Tara Krishnan", 5, "4 days ago", "Arch support molds within a week—my go-to pair for Indiranagar walks.", true, listOf("Comfort"), true)
            ),
            tags = setOf("footwear", "sandals", "casual", "trending", "cashback"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1603487742131-4160ec999306?auto=format&fit=crop&w=900&q=80"
        ),

        // ═══════════════════════════════════════════════════════════════════════
        // 5. BAGS, LEATHER GOODS & TRAVEL
        // ═══════════════════════════════════════════════════════════════════════
        Product(
            slug = "da-milano-italian-leather-tote",
            title = "Da Milano Full-Grain Italian Leather Work Tote",
            brand = "Da Milano",
            category = "Sports",
            wishlistCategory = "Fashion",
            priceInr = 7999,
            mrpInr = 11999,
            rating = 4.9,
            reviewCount = 1490,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("One Size (Fits 15\" Laptop)"),
            colors = listOf(
                ColorVariant("Cognac Saddle", 0xFF9A5B2F, null, 0),
                ColorVariant("Garnet Wine", 0xFF6E1A2B, "https://images.unsplash.com/photo-1548036328-c9fa89d128fa?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Onyx Black", 0xFF18181B, "https://images.unsplash.com/photo-1584917865442-de89df76afd3?auto=format&fit=crop&w=900&q=80", 0)
            ),
            primaryDrawable = leatherToteDrawable,
            galleryDrawables = listOf(leatherToteDrawable, lifestyleFallback),
            description = "Handcrafted full-grain pebbled Italian leather tote with a padded 15-inch laptop sleeve, antique brass turn-lock clasp, reinforced rolled handles, and lifetime Da Milano service warranty.",
            specifications = mapOf(
                "Material" to "100% Full-Grain Italian Leather",
                "Capacity" to "Fits 15\" MacBook + Documents + Organizer",
                "Hardware" to "Brushed Antique Brass Clasp & Stud Feet",
                "Warranty" to "Lifetime Da Milano Service Warranty"
            ),
            reviews = listOf(
                ProductReview("ex_r18", "Anjali Deshmukh", 5, "2 days ago", "Structured silhouette stands upright even when empty—rich leather scent and stitching.", true, listOf("Value for Money"), true)
            ),
            tags = setOf("bestsellers", "bags", "luxe", "office", "women", "gift"),
            isDealOfTheDay = true,
            imageUrl = null
        ),
        Product(
            slug = "mokobara-transit-cabin-luggage",
            title = "Mokobara The Transit Polycarbonate Cabin Trolley 55cm",
            brand = "Mokobara",
            category = "Sports",
            wishlistCategory = "Home",
            priceInr = 5499,
            mrpInr = 9999,
            rating = 4.8,
            reviewCount = 4120,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("Cabin 55cm", "Check-in 65cm"),
            colors = listOf(
                ColorVariant("Crypto Green", 0xFF2F5241, "https://images.unsplash.com/photo-1565026057447-bc90a3dceb87?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Sunburst Yellow", 0xFFEAB308, "https://images.unsplash.com/photo-1581553680321-4fffae59fccd?auto=format&fit=crop&w=900&q=80", 200),
                ColorVariant("Obsidian Slate", 0xFF27272A, "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=900&q=80", 0)
            ),
            primaryDrawable = lifestyleFallback,
            galleryDrawables = listOf(lifestyleFallback, leatherToteDrawable),
            description = "German Makrolon polycarbonate unbreakable shell with whisper-quiet Hinomoto 360° Japanese spinner wheels, TSA-approved lock, and built-in compression pad + laundry bag.",
            specifications = mapOf(
                "Shell" to "100% German Makrolon Polycarbonate",
                "Wheels" to "360° Hinomoto Silent Japanese Spinners",
                "Weight" to "3.1 kg • Airline Cabin Compliant",
                "Warranty" to "6 Years Mokobara Warranty"
            ),
            reviews = listOf(
                ProductReview("ex_r19", "Nikhil Kamath", 5, "3 days ago", "Glides silently across Kempegowda Airport terminals and fits 4 days of outfits.", true, listOf("Value for Money"), true)
            ),
            tags = setOf("bestsellers", "bags", "travel", "luggage", "trending"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1565026057447-bc90a3dceb87?auto=format&fit=crop&w=900&q=80"
        ),

        // ═══════════════════════════════════════════════════════════════════════
        // 6. MODERN MENSWEAR & WOMENSWEAR STAPLES
        // ═══════════════════════════════════════════════════════════════════════
        Product(
            slug = "rare-rabbit-linen-mandarin-shirt",
            title = "Rare Rabbit Cotton-Linen Mandarin Collar Shirt",
            brand = "Rare Rabbit",
            category = "Fashion",
            wishlistCategory = "Fashion",
            priceInr = 2799,
            mrpInr = 3999,
            rating = 4.7,
            reviewCount = 2890,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("S", "M", "L", "XL", "XXL"),
            colors = listOf(
                ColorVariant("Off-White Linen", 0xFFF5F0E6, "https://images.unsplash.com/photo-1596755094514-f87e34085b2c?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Sage Olive", 0xFF6B7F62, "https://images.unsplash.com/photo-1602810318383-e386cc2a3ccf?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Deep Navy", 0xFF1E293B, "https://images.unsplash.com/photo-1516826957135-700dedea698c?auto=format&fit=crop&w=900&q=80", 0)
            ),
            primaryDrawable = fashionFallback,
            galleryDrawables = listOf(fashionFallback, sherwaniKurtaDrawable),
            description = "Breathable European flax-linen and combed cotton slim shirt with signature Rare Rabbit tonal embroidery, curved hem, and crisp band collar.",
            specifications = mapOf(
                "Fabric" to "55% Linen, 45% Cotton Breathable Weave",
                "Collar" to "Structured Mandarin Band Collar",
                "Fit" to "Tailored Slim Fit"
            ),
            reviews = listOf(
                ProductReview("ex_r20", "Rishabh Jain", 5, "3 days ago", "Effortless smart-casual staple—looks razor-sharp for Friday office and dinners.", true, listOf("True to Size", "Comfort"), false)
            ),
            tags = setOf("men", "shirt", "office", "trending", "new_arrivals", "cashback"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1596755094514-f87e34085b2c?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "ms-merino-wool-pullover",
            title = "Marks & Spencer Pure Merino Wool V-Neck Pullover",
            brand = "Marks & Spencer",
            category = "Fashion",
            wishlistCategory = "Fashion",
            priceInr = 3499,
            mrpInr = 4999,
            rating = 4.8,
            reviewCount = 1740,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("S", "M", "L", "XL", "XXL"),
            colors = listOf(
                ColorVariant("Burgundy Wine", 0xFF6E1A2B, "https://images.unsplash.com/photo-1576566588028-4147f3842f27?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Charcoal Melange", 0xFF374151, "https://images.unsplash.com/photo-1516762689617-e1cffcef479d?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Camel Sand", 0xFFC19A6B, "https://images.unsplash.com/photo-1591047139829-d91aecb6caea?auto=format&fit=crop&w=900&q=80", 0)
            ),
            primaryDrawable = fashionFallback,
            galleryDrawables = listOf(fashionFallback),
            description = "Fine-gauge 100% Australian extra-fine merino wool sweater engineered for itch-free warmth during chilly Bengaluru December mornings and winter flights.",
            specifications = mapOf(
                "Fabric" to "100% Extra-Fine Merino Wool (Machine Washable)",
                "Knit" to "12-Gauge Fine Ribbed Trim",
                "Occasion" to "Winter, Office Layering, Travel"
            ),
            reviews = listOf(
                ProductReview("ex_r21", "Kiran Rao", 5, "4 days ago", "Featherlight warmth without bulk—Burgundy Wine pairs great over white oxfords.", true, listOf("Comfort", "True to Size"), false)
            ),
            tags = setOf("winter", "men", "fashion", "christmas", "cashback"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1576566588028-4147f3842f27?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "vero-moda-wide-leg-trousers",
            title = "Vero Moda High-Waist Tailored Wide-Leg Trousers",
            brand = "Vero Moda",
            category = "Fashion",
            wishlistCategory = "Fashion",
            priceInr = 2299,
            mrpInr = 3699,
            rating = 4.6,
            reviewCount = 2140,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("XS", "S", "M", "L", "XL"),
            colors = listOf(
                ColorVariant("Warm Taupe", 0xFFB5A192, "https://images.unsplash.com/photo-1594633312681-425c7b97ccd1?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Espresso Brown", 0xFF3B261D, "https://images.unsplash.com/photo-1509631179647-0177331693ae?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Jet Black", 0xFF18181B, "https://images.unsplash.com/photo-1506629082955-511b1aa562c8?auto=format&fit=crop&w=900&q=80", 0)
            ),
            primaryDrawable = fashionFallback,
            galleryDrawables = listOf(fashionFallback),
            description = "Fluid pleated high-waist trousers tailored in wrinkle-resistant viscose twill with deep side pockets and concealed waist hook for effortless desk-to-dinner polish.",
            specifications = mapOf(
                "Fabric" to "Viscose-Elastane Soft Tailored Twill",
                "Rise" to "High Waist with Front Pleats",
                "Fit" to "Relaxed Wide-Leg Drape"
            ),
            reviews = listOf(
                ProductReview("ex_r22", "Shreya Iyer", 5, "2 days ago", "Elongating drape and zero creasing even after a full workday.", true, listOf("Comfort", "True to Size"), true)
            ),
            tags = setOf("women", "office", "fashion", "new_arrivals", "cashback"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1594633312681-425c7b97ccd1?auto=format&fit=crop&w=900&q=80"
        ),

        // ═══════════════════════════════════════════════════════════════════════
        // 7. BEAUTY, LUXURY AYURVEDA & SKINCARE
        // ═══════════════════════════════════════════════════════════════════════
        Product(
            slug = "forest-essentials-soundarya-cream",
            title = "Forest Essentials Soundarya Radiance Cream with 24K Gold",
            brand = "Forest Essentials",
            category = "Beauty",
            wishlistCategory = "Home",
            priceInr = 4950,
            mrpInr = 5500,
            rating = 4.9,
            reviewCount = 3420,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("30ml", "50ml"),
            colors = listOf(
                ColorVariant("24K Gold Jar", 0xFFC59B27, "https://images.unsplash.com/photo-1620916566398-39f1143ab7be?auto=format&fit=crop&w=900&q=80", 0)
            ),
            primaryDrawable = lifestyleFallback,
            galleryDrawables = listOf(lifestyleFallback),
            description = "Iconic Ayurvedic age-defying radiance cream infused with 24K Gold Bhasma, pure cow's ghee, Kashmiri saffron, and natural SPF 25 for luminous festive skin.",
            specifications = mapOf(
                "Key Ingredients" to "24K Gold Bhasma, Kashmiri Saffron, Ashwagandha",
                "Sun Protection" to "Natural Yashad Bhasma SPF 25",
                "Volume" to "50g Luxury Glass Jar"
            ),
            reviews = listOf(
                ProductReview("ex_r23", "Kavitha Nair", 5, "3 days ago", "Instant bridal glow and divine authentic saffron-sandalwood aroma.", true, listOf("Value for Money"), true)
            ),
            tags = setOf("beauty", "luxe", "wedding", "gift", "skincare"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1620916566398-39f1143ab7be?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "minimalist-vitamin-c-serum",
            title = "Minimalist 10% Vitamin C + E + Ferulic Glow Serum 30ml",
            brand = "Minimalist",
            category = "Beauty",
            wishlistCategory = "Home",
            priceInr = 664,
            mrpInr = 699,
            rating = 4.7,
            reviewCount = 14820,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("30ml"),
            colors = listOf(
                ColorVariant("UV Amber Dropper", 0xFF92400E, "https://images.unsplash.com/photo-1608248597279-f99d160bfcbc?auto=format&fit=crop&w=900&q=80", 0)
            ),
            primaryDrawable = lifestyleFallback,
            galleryDrawables = listOf(lifestyleFallback),
            description = "Dermatologist-tested Ethyl Ascorbic Acid 10% brightening serum stabilized with Centella water and Ferulic Acid—fragrance-free, non-comedogenic, and ideal for Indian skin.",
            specifications = mapOf(
                "Active" to "10% Ethyl Ascorbic Acid + 1% Acetyl Glucosamine",
                "Skin Type" to "All Skin Types • Fragrance & Essential Oil Free",
                "Volume" to "30 ml UV-Protected Bottle"
            ),
            reviews = listOf(
                ProductReview("ex_r24", "Pooja Menon", 5, "1 day ago", "Visible evening-out of dullness in 3 weeks without any irritation.", true, listOf("Value for Money"), false)
            ),
            tags = setOf("bestsellers", "beauty", "skincare", "under_999"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1608248597279-f99d160bfcbc?auto=format&fit=crop&w=900&q=80"
        ),

        // ═══════════════════════════════════════════════════════════════════════
        // 8. HOME, LIVING & KIDS
        // ═══════════════════════════════════════════════════════════════════════
        Product(
            slug = "spaces-400tc-king-bedsheet",
            title = "Spaces 400 TC Egyptian Cotton King Bedsheet Set",
            brand = "Spaces",
            category = "Home",
            wishlistCategory = "Home",
            priceInr = 2899,
            mrpInr = 4999,
            rating = 4.8,
            reviewCount = 3180,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("Queen", "King"),
            colors = listOf(
                ColorVariant("Warm Ivory Gold", 0xFFF5EFE6, "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Sage Botanical", 0xFF7A9B7E, "https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Terracotta Clay", 0xFFB5654B, "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=900&q=80", 100)
            ),
            primaryDrawable = lifestyleFallback,
            galleryDrawables = listOf(lifestyleFallback),
            description = "Hotel-grade 400 thread-count long-staple Egyptian cotton sateen king bedsheet with 2 matching pillow covers—cool, breathable, and silky soft after every wash.",
            specifications = mapOf(
                "Fabric" to "100% Egyptian Cotton Sateen (400 TC)",
                "Dimensions" to "King 274 x 274 cm + 2 Pillow Covers",
                "Care" to "Machine Washable • Colorfast Certified"
            ),
            reviews = listOf(
                ProductReview("ex_r25", "Swathi Rao", 5, "5 days ago", "Feels like a 5-star hotel suite bedsheet—generous tuck-in sizing for thick mattresses.", true, listOf("Comfort", "Value for Money"), true)
            ),
            tags = setOf("home", "bestsellers", "gift", "wedding"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "chumbak-brass-table-lamp",
            title = "Chumbak Hand-Painted Brass & Glass Ambient Table Lamp",
            brand = "Chumbak",
            category = "Home",
            wishlistCategory = "Home",
            priceInr = 2499,
            mrpInr = 3995,
            rating = 4.7,
            reviewCount = 1120,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("One Size"),
            colors = listOf(
                ColorVariant("Antique Brass", 0xFFC59B27, "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Matte Espresso", 0xFF3B261D, "https://images.unsplash.com/photo-1513506003901-1e6a229e2d15?auto=format&fit=crop&w=900&q=80", 0)
            ),
            primaryDrawable = lifestyleFallback,
            galleryDrawables = listOf(lifestyleFallback),
            description = "Warm bedside and living-room accent lamp crafted from brushed antique brass and a frosted fluted glass globe with warm 2700K LED bulb included.",
            specifications = mapOf(
                "Material" to "Brushed Brass Base + Fluted Opal Glass",
                "Bulb" to "E27 Warm White 2700K LED Included",
                "Cord" to "1.5m Braided Fabric Cord with Switch"
            ),
            reviews = listOf(
                ProductReview("ex_r26", "Meenakshi Iyer", 5, "6 days ago", "Instantly elevated our living room console with warm festive glow.", true, listOf("Value for Money"), true)
            ),
            tags = setOf("home", "festive", "christmas", "gift"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "edamamma-kids-festive-kurta",
            title = "Ed-a-Mamma Organic Cotton Kids Festive Kurta Set",
            brand = "Ed-a-Mamma",
            category = "Kids",
            wishlistCategory = "Fashion",
            priceInr = 1399,
            mrpInr = 2199,
            rating = 4.8,
            reviewCount = 1540,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("2-4Y", "4-6Y", "6-8Y", "8-10Y", "10-12Y"),
            colors = listOf(
                ColorVariant("Royal Mustard", 0xFFD97706, "https://images.unsplash.com/photo-1503919545889-aef636e10ad4?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Peacock Teal", 0xFF0F6B4E, "https://images.unsplash.com/photo-1519238263530-99bdd11df2ea?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Garnet Festive", 0xFF7F1D1D, "https://images.unsplash.com/photo-1514090458221-65bb69cf63e6?auto=format&fit=crop&w=900&q=80", 100)
            ),
            primaryDrawable = fashionFallback,
            galleryDrawables = listOf(fashionFallback),
            description = "Consciously crafted 100% organic cotton festive kurta and soft elastic-waist pyjama with plastic-free wooden buttons and a surprise seed ball tucked inside every pack.",
            specifications = mapOf(
                "Fabric" to "100% Organic Cotton • AZO-Free Dyes",
                "Buttons" to "Natural Coconut-Shell Buttons",
                "Occasion" to "Diwali, Weddings, Birthdays"
            ),
            reviews = listOf(
                ProductReview("ex_r27", "Deepa Pai", 5, "2 days ago", "Zero scratchy zari inside—my son wore it all evening happily!", true, listOf("Comfort", "True to Size"), true)
            ),
            tags = setOf("kids", "festive", "wedding", "christmas", "cashback"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1503919545889-aef636e10ad4?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "dyson-supersonic-hair-dryer",
            title = "Dyson Supersonic Hair Dryer (Prussian Blue & Copper)",
            brand = "Dyson",
            category = "Beauty",
            wishlistCategory = "Electronics",
            priceInr = 34900,
            mrpInr = 36900,
            rating = 4.9,
            reviewCount = 2910,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("Standard + 5 Magnetic Attachments"),
            colors = listOf(
                ColorVariant("Prussian Blue & Copper", 0xFF1E3A5F, "https://images.unsplash.com/photo-1522338140262-f46f5913618a?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Iron & Fuchsia", 0xFF9D174D, "https://images.unsplash.com/photo-1596462502278-27bfdc403348?auto=format&fit=crop&w=900&q=80", 0)
            ),
            primaryDrawable = lifestyleFallback,
            galleryDrawables = listOf(lifestyleFallback, audioFallback),
            description = "Fast drying with intelligent heat control measuring airflow temperature 40 times per second to prevent extreme heat damage and preserve natural shine. Includes Flyaway smoother & diffuser.",
            specifications = mapOf(
                "Motor" to "Dyson Digital Motor V9 (110,000 RPM)",
                "Attachments" to "5 Magnetic Styling Attachments + Presentation Case",
                "Warranty" to "2 Years Dyson India Official Warranty"
            ),
            reviews = listOf(
                ProductReview("ex_r28", "Neha Kulkarni", 5, "3 days ago", "Cuts drying time in half and the Flyaway attachment gives salon blow-dry smoothness.", true, listOf("Value for Money"), true)
            ),
            tags = setOf("beauty", "electronics", "luxe", "gift", "wedding"),
            isDealOfTheDay = true,
            imageUrl = "https://images.unsplash.com/photo-1522338140262-f46f5913618a?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "rayban-aviator-polarized-sunglasses",
            title = "Ray-Ban Classic Aviator Polarized Gold Sunglasses",
            brand = "Ray-Ban",
            category = "Fashion",
            wishlistCategory = "Fashion",
            priceInr = 8590,
            mrpInr = 10890,
            rating = 4.8,
            reviewCount = 4680,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("55mm (M)", "58mm (L)"),
            colors = listOf(
                ColorVariant("Gold & G-15 Green", 0xFFC59B27, "https://images.unsplash.com/photo-1511499767150-a48a237f0083?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Gunmetal Polarized", 0xFF374151, "https://images.unsplash.com/photo-1572635196237-14b3f281503f?auto=format&fit=crop&w=900&q=80", 300)
            ),
            primaryDrawable = lifestyleFallback,
            galleryDrawables = listOf(lifestyleFallback),
            description = "Original RB3025 pilot sunglasses crafted in Italy with anti-glare polarized crystal lenses, 100% UVA/UVB protection, and featherweight gold-plated metal temples.",
            specifications = mapOf(
                "Lens" to "Polarized G-15 Mineral Glass • 100% UV400",
                "Frame" to "Gold-Plated Thin Metal • Adjustable Nose Pads",
                "Origin" to "Made in Italy • Luxottica India Seal"
            ),
            reviews = listOf(
                ProductReview("ex_r29", "Vikrant Rao", 5, "4 days ago", "Zero glare during highway drives to Mysore. Luxottica warranty booklet intact.", true, listOf("Comfort", "Value for Money"), true)
            ),
            tags = setOf("fashion", "luxe", "trending", "men", "women", "gift", "cashback"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1511499767150-a48a237f0083?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "decathlon-domyos-yoga-mat-kit",
            title = "Decathlon Domyos 8mm Anti-Slip Cork Yoga Mat & Strap",
            brand = "Decathlon",
            category = "Sports",
            wishlistCategory = "Home",
            priceInr = 1999,
            mrpInr = 2999,
            rating = 4.7,
            reviewCount = 3650,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("185 x 65 cm (8mm)"),
            colors = listOf(
                ColorVariant("Natural Cork", 0xFFC29B6B, "https://images.unsplash.com/photo-1601925260368-ae2f83cf8b7f?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Forest Sage", 0xFF0F6B4E, "https://images.unsplash.com/photo-1518611012118-696072aa579a?auto=format&fit=crop&w=900&q=80", 0)
            ),
            primaryDrawable = lifestyleFallback,
            galleryDrawables = listOf(lifestyleFallback),
            description = "Eco-friendly natural cork top surface that gets grippier with moisture, backed by high-density 8mm TPE knee cushioning and a woven cotton carry strap.",
            specifications = mapOf(
                "Thickness" to "8mm Joint-Protecting Dual Density",
                "Surface" to "Antimicrobial Natural Cork Anti-Slip",
                "Includes" to "Cotton Alignment Carry Strap"
            ),
            reviews = listOf(
                ProductReview("ex_r30", "Anusha Bhat", 5, "5 days ago", "Zero slipping during Vinyasa flow and no rubber smell out of the box.", true, listOf("Comfort", "Value for Money"), false)
            ),
            tags = setOf("sports", "fitness", "yoga", "new_arrivals"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1601925260368-ae2f83cf8b7f?auto=format&fit=crop&w=900&q=80"
        ),
        Product(
            slug = "kindle-paperwhite-16gb",
            title = "Kindle Paperwhite (16GB, 6.8\" Warm-Light E-Reader)",
            brand = "Amazon",
            category = "Electronics",
            wishlistCategory = "Electronics",
            priceInr = 14999,
            mrpInr = 16999,
            rating = 4.9,
            reviewCount = 8740,
            stockStatus = StockStatus.IN_STOCK,
            sizes = listOf("16GB Wi-Fi"),
            colors = listOf(
                ColorVariant("Matte Black", 0xFF18181B, "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?auto=format&fit=crop&w=900&q=80", 0),
                ColorVariant("Agave Green", 0xFF4D7C6F, "https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=900&q=80", 500)
            ),
            primaryDrawable = audioFallback,
            galleryDrawables = listOf(audioFallback),
            description = "Glare-free 300 ppi 6.8-inch display with adjustable amber warm light, IPX8 waterproofing, USB-C charging, and up to 10 weeks of battery life on a single charge.",
            specifications = mapOf(
                "Display" to "6.8\" Glare-Free 300 PPI + Warm Light",
                "Battery" to "Up to 10 Weeks • USB-C",
                "Waterproof" to "IPX8 Rated (2m Fresh Water)"
            ),
            reviews = listOf(
                ProductReview("ex_r31", "Siddharth Hegde", 5, "3 days ago", "Warm light before bed is a game changer. Holds thousands of books easily.", true, listOf("Battery Life", "Comfort"), true)
            ),
            tags = setOf("electronics", "bestsellers", "gift", "travel"),
            isDealOfTheDay = false,
            imageUrl = "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?auto=format&fit=crop&w=900&q=80"
        )
    )
}
