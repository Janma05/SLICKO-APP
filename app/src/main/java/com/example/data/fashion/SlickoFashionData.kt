package com.example.data.fashion

import com.example.data.model.Product
import kotlin.math.abs
import kotlin.math.roundToInt

enum class PreferredFit(val label: String, val sizeOffset: Int) {
    SNUG("Snug", -1),
    REGULAR("Regular", 0),
    RELAXED("Relaxed", 1)
}

data class FitPreferences(
    val heightCm: Int = 170,
    val weightKg: Int = 66,
    val preferredFit: PreferredFit = PreferredFit.REGULAR
) {
    val heightFeetInches: String
        get() {
            val totalInches = (heightCm / 2.54).roundToInt()
            val feet = totalInches / 12
            val inches = totalInches % 12
            return "${feet}'${inches}\""
        }
}

data class FitScoreResult(
    val recommendedSize: String,
    val matchPercent: Int,
    val headline: String,
    val detailNote: String
)

enum class SizeInclusiveTag(val label: String, val shortLabel: String) {
    PLUS_SIZE("Plus-Size (XXL–3XL)", "XXL–3XL"),
    PETITE("Petite", "Petite"),
    TALL("Tall", "Tall");

    val key: String get() = name
}

enum class ShopOccasion(
    val slug: String,
    val label: String,
    val emoji: String,
    val tagline: String,
    val accentHex: Long
) {
    WEDDING_GUEST("wedding-guest", "Wedding Guest", "✨", "Sarees & heritage silk", 0xFF8B1E3F),
    OFFICE_WORK("office-work", "Office & Work", "💼", "Watches, shirts & bags", 0xFF0F6B4E),
    COLLEGE_GENZ("college-genz", "College & GenZ", "⚡", "Sneakers, denim & audio", 0xFF2563EB),
    CHRISTMAS_FESTIVE("christmas-festive", "Christmas & Festive", "🎄", "Gifts & festive steals", 0xFFD97706),
    DATE_NIGHT("date-night", "Date Night", "🌙", "Luxe scents & evening", 0xFF7C3AED);

    val title: String get() = label
}

enum class GiftRecipient(val label: String) {
    PARTNER("Partner"),
    MOM("Mom"),
    FRIEND("Friend"),
    KIDS_NEWBORN("Kids & Newborn")
}

enum class GiftOccasion(val label: String) {
    WEDDING("Wedding"),
    CHRISTMAS("Christmas"),
    BIRTHDAY("Birthday"),
    ANNIVERSARY("Anniversary")
}

enum class GiftBudget(val label: String, val minInr: Int, val maxInr: Int) {
    UNDER_999("Under ₹999", 0, 999),
    MID_1000_2500("₹1,000–₹2,500", 1000, 2500),
    PREMIUM_2500_5000("₹2,500–₹5,000", 2500, 5000),
    LUXE_5000_PLUS("Luxe ₹5,000+", 5000, 250000)
}

data class GiftOptions(
    val isGift: Boolean = false,
    val wrapFeeInr: Int = 49,
    val message: String = "",
    val hidePricesOnSlip: Boolean = true
)

data class SharedLookVoteItem(
    val productSlug: String,
    val title: String,
    val brand: String,
    val variantLabel: String,
    val priceInr: Int,
    val drawableRes: Int,
    val imageUrl: String?,
    val loveVotes: Int = 0,
    val skipVotes: Int = 0
)

data class SharedLookComment(
    val id: String,
    val author: String,
    val note: String,
    val timestamp: String
)

data class SharedLookSession(
    val token: String,
    val title: String,
    val createdBy: String,
    val items: List<SharedLookVoteItem>,
    val comments: List<SharedLookComment>
)

enum class CraftBadgeTone { GOLD_EMERALD, ORGANIC_GREEN, LUXE_SLATE }

data class CraftTrustBadge(
    val label: String,
    val subtitle: String,
    val tone: CraftBadgeTone
)

data class OutfitBundlePiece(
    val id: String,
    val productSlug: String?,
    val title: String,
    val brand: String,
    val roleLabel: String,
    val priceInr: Int,
    val drawableRes: Int,
    val imageUrl: String?
)

data class CompleteLookBundle(
    val title: String,
    val subtitle: String,
    val bundleDiscountInr: Int = 350,
    val pieces: List<OutfitBundlePiece>
)

object SlickoFashionData {

    fun isApparelOrFootwear(product: Product): Boolean {
        val text = "${product.category} ${product.brand} ${product.title}".lowercase()
        return text.contains("fashion") || text.contains("clothing") || text.contains("footwear") ||
            text.contains("shoe") || text.contains("sneaker") || text.contains("saree") ||
            text.contains("kurta") || text.contains("shirt") || text.contains("jean") ||
            text.contains("dress") || text.contains("lounge") || text.contains("kids") ||
            text.contains("wedding") || product.sizes.any { it.startsWith("UK") || it in setOf("S", "M", "L", "XL") }
    }

    fun computeFitScore(
        product: Product,
        prefs: FitPreferences,
        selectedSize: String? = null
    ): FitScoreResult {
        val availableSizes = product.sizes.ifEmpty { listOf("Standard") }
        if (availableSizes.size == 1 && (availableSizes.first() == "Free Size" || availableSizes.first() == "Standard")) {
            return FitScoreResult(
                recommendedSize = availableSizes.first(),
                matchPercent = 97,
                headline = "97% Fit Match in ${availableSizes.first()} • Tailored Drape",
                detailNote = "Comfortably fits ${prefs.heightCm} cm (${prefs.heightFeetInches}) • ${prefs.weightKg} kg with ${prefs.preferredFit.label.lowercase()} drape."
            )
        }

        val isFootwear = availableSizes.any { it.startsWith("UK", ignoreCase = true) }
        val baseIndex = if (isFootwear) {
            val ukSize = when {
                prefs.heightCm < 162 -> 6
                prefs.heightCm < 169 -> 7
                prefs.heightCm < 176 -> 8
                prefs.heightCm < 183 -> 9
                prefs.heightCm < 190 -> 10
                else -> 11
            } + if (prefs.preferredFit == PreferredFit.RELAXED) 1 else 0
            val targetLabel = "UK ${ukSize.coerceIn(6, 11)}"
            availableSizes.indexOfFirst { it.equals(targetLabel, ignoreCase = true) }
                .takeIf { it >= 0 } ?: (availableSizes.size / 2)
        } else {
            val bmiProxy = prefs.weightKg / ((prefs.heightCm / 100.0) * (prefs.heightCm / 100.0))
            val rawTier = when {
                bmiProxy < 19.5 && prefs.heightCm < 168 -> 0 // XS / S
                bmiProxy < 23.2 -> 1 // M
                bmiProxy < 26.8 -> 2 // L
                bmiProxy < 30.5 -> 3 // XL
                else -> 4 // XXL
            }
            val adjusted = (rawTier + prefs.preferredFit.sizeOffset).coerceIn(0, availableSizes.lastIndex)
            adjusted
        }

        val recSize = availableSizes.getOrElse(baseIndex) { availableSizes.first() }
        val activeSize = selectedSize?.takeIf { it in availableSizes } ?: recSize
        val activeIdx = availableSizes.indexOf(activeSize).coerceAtLeast(0)
        val distance = abs(activeIdx - baseIndex)

        val matchPercent = when (distance) {
            0 -> if (prefs.preferredFit == PreferredFit.REGULAR) 95 else 93
            1 -> 86
            else -> 74
        }

        val headline = when {
            distance == 0 && prefs.preferredFit == PreferredFit.RELAXED ->
                "$matchPercent% Fit Match in Size $recSize • Relaxed Drape"
            distance == 0 && prefs.preferredFit == PreferredFit.SNUG ->
                "$matchPercent% Fit Match in Size $recSize • Contoured Fit"
            distance == 0 ->
                "$matchPercent% Fit Match in Size $recSize • True to Size"
            activeIdx < baseIndex ->
                "$matchPercent% Match • Size up to $recSize for ${prefs.preferredFit.label.lowercase()} drape"
            else ->
                "$matchPercent% Match • Size down to $recSize for best fit"
        }

        val detailNote = "Calibrated for ${prefs.heightCm} cm (${prefs.heightFeetInches}), ${prefs.weightKg} kg • ${prefs.preferredFit.label} preference"
        return FitScoreResult(
            recommendedSize = recSize,
            matchPercent = matchPercent,
            headline = headline,
            detailNote = detailNote
        )
    }

    fun matchesSizeInclusive(product: Product, tag: SizeInclusiveTag): Boolean {
        val text = "${product.category} ${product.brand} ${product.title} ${product.description}".lowercase()
        val isInclusiveCategory = text.contains("women") || text.contains("fashion") ||
            text.contains("maxi") || text.contains("lounge") || text.contains("bottom") ||
            text.contains("jean") || text.contains("kurta") || text.contains("saree") ||
            text.contains("shirt") || text.contains("wedding")
        if (!isInclusiveCategory) return false

        return when (tag) {
            SizeInclusiveTag.PLUS_SIZE ->
                product.sizes.any { it.contains("XXL", true) || it.contains("XL", true) || it.contains("3XL", true) || it == "Free Size" }
            SizeInclusiveTag.PETITE ->
                product.sizes.any { it == "XS" || it == "S" || it == "M" || it == "Free Size" || it == "30" }
            SizeInclusiveTag.TALL ->
                product.sizes.any { it == "L" || it == "XL" || it == "XXL" || it == "34" || it == "36" || it == "Free Size" }
        }
    }

    fun matchesOccasion(product: Product, occasion: ShopOccasion): Boolean {
        val text = "${product.category} ${product.brand} ${product.title} ${product.description} ${product.specifications.values.joinToString(" ")}".lowercase()
        return when (occasion) {
            ShopOccasion.WEDDING_GUEST ->
                text.contains("wedding") || text.contains("saree") || text.contains("banarasi") ||
                    text.contains("kurta") || text.contains("silk") || text.contains("jewel") ||
                    text.contains("watch") || text.contains("perfume") || text.contains("zari")
            ShopOccasion.OFFICE_WORK ->
                text.contains("watch") || text.contains("shirt") || text.contains("jean") ||
                    text.contains("bag") || text.contains("laptop") || text.contains("tissot") ||
                    text.contains("seiko") || text.contains("blazer") || text.contains("footwear") ||
                    text.contains("leather")
            ShopOccasion.COLLEGE_GENZ ->
                text.contains("sneaker") || text.contains("nike") || text.contains("puma") ||
                    text.contains("hoodie") || text.contains("overshirt") || text.contains("backpack") ||
                    text.contains("audio") || text.contains("boat") || text.contains("jean")
            ShopOccasion.CHRISTMAS_FESTIVE ->
                text.contains("festive") || text.contains("christmas") || text.contains("gift") ||
                    text.contains("saree") || text.contains("perfume") || text.contains("home") ||
                    text.contains("kids") || text.contains("watch") || product.discountPercent >= 25
            ShopOccasion.DATE_NIGHT ->
                text.contains("perfume") || text.contains("d1 milano") || text.contains("luxe") ||
                    text.contains("dress") || text.contains("silk") || text.contains("watch") ||
                    text.contains("beauty") || text.contains("serum")
        }
    }

    fun filterGiftProducts(
        products: List<Product>,
        recipient: GiftRecipient,
        occasion: GiftOccasion,
        budget: GiftBudget?
    ): List<Product> {
        val scored = products.mapNotNull { product ->
            val inBudget = budget == null || (product.priceInr in budget.minInr..budget.maxInr)
            if (!inBudget) return@mapNotNull null

            val text = "${product.category} ${product.title} ${product.brand} ${product.description}".lowercase()
            var score = 0
            when (recipient) {
                GiftRecipient.PARTNER -> if (text.contains("watch") || text.contains("perfume") || text.contains("saree") || text.contains("beauty") || text.contains("fashion")) score += 3
                GiftRecipient.MOM -> if (text.contains("saree") || text.contains("silk") || text.contains("home") || text.contains("vase") || text.contains("beauty") || text.contains("wellness")) score += 3
                GiftRecipient.FRIEND -> if (text.contains("sneaker") || text.contains("audio") || text.contains("bag") || text.contains("shirt") || text.contains("perfume") || text.contains("watch")) score += 3
                GiftRecipient.KIDS_NEWBORN -> if (text.contains("kid") || text.contains("baby") || text.contains("chicco") || text.contains("kidbea") || text.contains("toy")) score += 4
            }
            when (occasion) {
                GiftOccasion.WEDDING -> if (text.contains("wedding") || text.contains("saree") || text.contains("watch") || text.contains("home")) score += 2
                GiftOccasion.CHRISTMAS -> if (text.contains("festive") || text.contains("christmas") || text.contains("perfume") || text.contains("kids") || product.discountPercent >= 20) score += 2
                GiftOccasion.BIRTHDAY -> if (text.contains("watch") || text.contains("sneaker") || text.contains("audio") || text.contains("beauty") || text.contains("fashion")) score += 2
                GiftOccasion.ANNIVERSARY -> if (text.contains("silk") || text.contains("watch") || text.contains("luxe") || text.contains("perfume") || text.contains("home")) score += 2
            }
            product to score
        }
        val filtered = scored.filter { it.second > 0 }.sortedByDescending { it.second }.map { it.first }
        return if (filtered.isNotEmpty()) filtered else scored.map { it.first }.take(8)
    }

    fun getCraftBadgeForProduct(product: Product): CraftTrustBadge? {
        val text = "${product.category} ${product.title} ${product.brand} ${product.description}".lowercase()
        return when {
            text.contains("banarasi") || (text.contains("saree") && text.contains("silk")) ->
                CraftTrustBadge(
                    label = "Silk Mark Handloom",
                    subtitle = "Certified pure handloom silk weave with authenticity hologram",
                    tone = CraftBadgeTone.GOLD_EMERALD
                )
            text.contains("kidbea") || text.contains("chicco") || text.contains("feathers closet") ||
                text.contains("gots") || text.contains("organic") || text.contains("bamboo") ->
                CraftTrustBadge(
                    label = "GOTS Organic / Conscious",
                    subtitle = "Certified skin-safe organic cotton & bamboo craft",
                    tone = CraftBadgeTone.ORGANIC_GREEN
                )
            text.contains("d1 milano") || text.contains("seiko") || text.contains("tissot") ||
                text.contains("collective") || product.category.equals("Watches", true) ||
                product.priceInr >= 5000 ->
                CraftTrustBadge(
                    label = "100% Brand Authentic",
                    subtitle = "Direct authorized brand warranty & tamper-proof seal",
                    tone = CraftBadgeTone.LUXE_SLATE
                )
            else -> null
        }
    }

    fun buildCompleteLookForProduct(
        primary: Product,
        catalog: List<Product>
    ): CompleteLookBundle {
        val text = "${primary.category} ${primary.title}".lowercase()
        val isSareeOrWedding = text.contains("saree") || text.contains("wedding") || text.contains("kurta")
        val others = catalog.filter { it.slug != primary.slug }

        val companion1 = when {
            isSareeOrWedding -> others.firstOrNull {
                it.category.contains("Beauty", true) || it.title.contains("Perfume", true) || it.title.contains("Watch", true)
            }
            text.contains("watch") -> others.firstOrNull {
                it.category.contains("Fashion", true) || it.title.contains("Shirt", true)
            }
            else -> others.firstOrNull { it.category.contains("Footwear", true) || it.category.contains("Watches", true) }
        } ?: others.firstOrNull()

        val companion2 = others.firstOrNull {
            it.slug != companion1?.slug && (it.category.contains("Watches", true) || it.category.contains("Bags", true) || it.category.contains("Beauty", true))
        } ?: others.drop(1).firstOrNull()

        val pieces = buildList {
            add(
                OutfitBundlePiece(
                    id = "piece_primary_${primary.slug}",
                    productSlug = primary.slug,
                    title = primary.title,
                    brand = primary.brand,
                    roleLabel = "Hero Piece",
                    priceInr = primary.priceInr,
                    drawableRes = primary.primaryDrawable,
                    imageUrl = primary.imageUrl
                )
            )
            if (companion1 != null) {
                add(
                    OutfitBundlePiece(
                        id = "piece_comp1_${companion1.slug}",
                        productSlug = companion1.slug,
                        title = if (isSareeOrWedding) "Zari Embroidered Potli Clutch" else companion1.title,
                        brand = if (isSareeOrWedding) "Slicko Festive Edit" else companion1.brand,
                        roleLabel = if (isSareeOrWedding) "Matching Clutch" else "Styled Pairing",
                        priceInr = if (isSareeOrWedding) 899 else companion1.priceInr,
                        drawableRes = companion1.primaryDrawable,
                        imageUrl = companion1.imageUrl
                    )
                )
            }
            if (companion2 != null) {
                add(
                    OutfitBundlePiece(
                        id = "piece_comp2_${companion2.slug}",
                        productSlug = companion2.slug,
                        title = if (isSareeOrWedding) "22K Gold-Plated Temple Jhumkas" else companion2.title,
                        brand = if (isSareeOrWedding) "Kashi Heritage Jewels" else companion2.brand,
                        roleLabel = if (isSareeOrWedding) "Festive Jewellery" else "Finishing Touch",
                        priceInr = if (isSareeOrWedding) 749 else companion2.priceInr,
                        drawableRes = companion2.primaryDrawable,
                        imageUrl = companion2.imageUrl
                    )
                )
            }
        }

        return CompleteLookBundle(
            title = if (isSareeOrWedding) "Complete the Festive Saree Look" else "Complete the Outfit • 3-Piece Edit",
            subtitle = "Select all 3 items to unlock instant ₹350 Complete-Look savings",
            bundleDiscountInr = 350,
            pieces = pieces
        )
    }

    fun findWardrobeMatches(
        ownedSlug: String,
        ownedTitle: String,
        catalog: List<Product>
    ): List<Product> {
        val lower = ownedTitle.lowercase()
        val candidates = catalog.filter { it.slug != ownedSlug }
        val matched = candidates.filter { p ->
            val pText = "${p.category} ${p.title}".lowercase()
            when {
                lower.contains("saree") || lower.contains("kurta") ->
                    pText.contains("watch") || pText.contains("beauty") || pText.contains("perfume") || pText.contains("footwear")
                lower.contains("shoe") || lower.contains("sneaker") || lower.contains("nike") || lower.contains("puma") ->
                    pText.contains("jean") || pText.contains("shirt") || pText.contains("bag") || pText.contains("watch")
                lower.contains("watch") ->
                    pText.contains("shirt") || pText.contains("saree") || pText.contains("jean") || pText.contains("perfume")
                else ->
                    pText.contains("footwear") || pText.contains("watch") || pText.contains("fashion")
            }
        }
        return (if (matched.isNotEmpty()) matched else candidates).take(4)
    }

    fun optimizeImageUrlForLiteMode(url: String?, isLiteMode: Boolean): String? {
        if (url.isNullOrBlank() || !isLiteMode) return url
        return if (url.contains("unsplash.com")) {
            val base = url.substringBefore("?")
            "$base?auto=format&fit=crop&w=400&q=60"
        } else if (url.contains("?")) {
            "$url&w=400&q=60"
        } else {
            "$url?w=400&q=60"
        }
    }

    fun defaultSharedLookSession(
        catalog: List<Product>,
        ownerName: String = "Shopper"
    ): SharedLookSession {
        val saree = catalog.firstOrNull { it.title.contains("Saree", true) } ?: catalog.first()
        val alt = catalog.firstOrNull { it.slug != saree.slug && (it.category.contains("Fashion", true) || it.category.contains("Watches", true)) }
            ?: catalog.getOrElse(1) { saree }
        val cleanOwner = ownerName.trim().ifBlank { "Shopper" }
        val firstName = cleanOwner.substringBefore(" ")
        return SharedLookSession(
            token = "SLK-LOOK-2026",
            title = "${firstName}'s Bengaluru Wedding & Festive Shortlist",
            createdBy = cleanOwner,
            items = listOf(
                SharedLookVoteItem(
                    productSlug = saree.slug,
                    title = "${saree.title} (Crimson Red)",
                    brand = saree.brand,
                    variantLabel = "Royal Crimson Gold • Free Size",
                    priceInr = saree.priceInr,
                    drawableRes = saree.primaryDrawable,
                    imageUrl = saree.imageUrl,
                    loveVotes = 5,
                    skipVotes = 1
                ),
                SharedLookVoteItem(
                    productSlug = alt.slug,
                    title = alt.title,
                    brand = alt.brand,
                    variantLabel = "Royal Emerald Edit",
                    priceInr = alt.priceInr,
                    drawableRes = alt.primaryDrawable,
                    imageUrl = alt.imageUrl,
                    loveVotes = 3,
                    skipVotes = 0
                )
            ),
            comments = listOf(
                SharedLookComment("c1", "Ananya R.", "Crimson Banarasi zari looks regal for the evening reception!", "12 mins ago"),
                SharedLookComment("c2", "Rohan M.", "Love option 1 — pair it with gold jhumkas!", "6 mins ago")
            )
        )
    }
}
