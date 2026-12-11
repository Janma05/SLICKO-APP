package com.example.data.marketplace

import com.example.data.geo.GeoPoint
import com.example.data.geo.SlickoGeoEngine
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.Product
import com.example.data.model.TrackingStep
import kotlin.math.roundToInt

data class SellerProfile(
    val id: String,
    val businessName: String,
    val gstin: String,
    val ratingAvg: Double,
    val fulfillmentSlaHours: Int,
    val city: String,
    val hubPinCode: String,
    val isVerified: Boolean = true
)

data class SellerListing(
    val id: String,
    val productSlug: String,
    val seller: SellerProfile,
    val sellingPriceInr: Int,
    val mrpInr: Int,
    val stockQty: Int,
    val isSlickoAssured: Boolean,
    val returnWindowDays: Int,
    val isActive: Boolean = true,
    val isSponsored: Boolean = false,
    val adBidCpcInr: Int = 0
)

data class AspectScore(
    val label: String,
    val scoreOutOf5: Double
)

enum class QaAuthorRole(val badgeLabel: String) {
    VERIFIED_BUYER("Verified Buyer"),
    SELLER("Official Seller")
}

data class ProductQuestion(
    val id: String,
    val productSlug: String,
    val questionText: String,
    val askedBy: String,
    val answerText: String,
    val answeredByName: String,
    val answeredByRole: QaAuthorRole,
    val upvotes: Int
)

data class ServiceAddOnOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val priceInr: Int
)

data class ExchangeDeviceOption(
    val brand: String,
    val baseValueInr: Int
)

enum class ExchangeCondition(val label: String, val multiplier: Double) {
    FLAWLESS("Flawless (No scratches)", 1.0),
    GOOD("Good (Minor wear)", 0.78),
    WORKING("Working (Visible wear)", 0.55)
}

enum class AdminRole(val title: String, val permissionsSummary: String) {
    SUPER_ADMIN("Super Admin", "Full platform control: commissions, hubs, payouts & RBAC"),
    OPERATIONS_ADMIN("Operations Admin", "Bengaluru dark-store dispatch, AWB SLAs & geo zones"),
    FINANCE_ADMIN("Finance Admin", "GST TCS/TDS settlements, seller payouts & wallet ledger"),
    PRODUCT_ADMIN("Product Admin", "19-category catalog QC, Slicko Assured & Buy Box rules"),
    SUPPORT_ADMIN("Support Admin", "Returns, replacements, Open-Box disputes & tickets")
}

data class CommissionSlab(
    val categoryGroup: String,
    val commissionPercent: Double,
    val gstOnCommissionPercent: Double = 18.0,
    val tcsPercent: Double = 1.0,
    val tdsPercent: Double = 1.0,
    val sampleCategories: String
)

data class SellerPortalListing(
    val id: String,
    val skuCode: String,
    val title: String,
    val category: String,
    val sellingPriceInr: Int,
    val stockQty: Int,
    val isSlickoAssured: Boolean,
    val isSponsored: Boolean,
    val adBidCpcInr: Int,
    val isActive: Boolean = true
)

data class SellerDispatchOrder(
    val orderNumber: String,
    val customerPin: String,
    val itemTitle: String,
    val qty: Int,
    val amountInr: Int,
    val awbCode: String,
    val stage: String // "Pending Pack", "Packed • AWB Ready", "Handed to Rider"
)

data class SellerSettlementStatement(
    val statementId: String,
    val periodLabel: String,
    val categoryGroup: String,
    val grossSalesInr: Int,
    val commissionPercent: Double
) {
    val commissionInr: Int get() = (grossSalesInr * commissionPercent / 100.0).roundToInt()
    val gstOnCommissionInr: Int get() = (commissionInr * 0.18).roundToInt()
    val tcsInr: Int get() = (grossSalesInr * 0.01).roundToInt()
    val tdsInr: Int get() = (grossSalesInr * 0.01).roundToInt()
    val netPayoutInr: Int get() = (grossSalesInr - commissionInr - gstOnCommissionInr - tcsInr - tdsInr).coerceAtLeast(0)
}

object SlickoMarketplaceData {

    val sellers: List<SellerProfile> = listOf(
        SellerProfile(
            id = "seller_kashi_handloom",
            businessName = "Kashi Handloom House",
            gstin = "09AAACK4821B1Z4",
            ratingAvg = 4.8,
            fulfillmentSlaHours = 4,
            city = "Bengaluru (Jayanagar Hub)",
            hubPinCode = "560041",
            isVerified = true
        ),
        SellerProfile(
            id = "seller_slicko_vault",
            businessName = "Slicko Official Vault",
            gstin = "29AABCS9102K1Z9",
            ratingAvg = 4.9,
            fulfillmentSlaHours = 2,
            city = "Bengaluru (Koramangala Hub)",
            hubPinCode = "560095",
            isVerified = true
        ),
        SellerProfile(
            id = "seller_deccan_retail",
            businessName = "Deccan Luxe & Retail",
            gstin = "29AAECD7741M1Z2",
            ratingAvg = 4.6,
            fulfillmentSlaHours = 6,
            city = "Bengaluru (Indiranagar Hub)",
            hubPinCode = "560038",
            isVerified = true
        ),
        SellerProfile(
            id = "seller_whitefield_traders",
            businessName = "Whitefield Omni Commerce",
            gstin = "29AAFCW3390N1Z8",
            ratingAvg = 4.4,
            fulfillmentSlaHours = 12,
            city = "Bengaluru (Whitefield Hub)",
            hubPinCode = "560066",
            isVerified = true
        )
    )

    val sponsoredProductSlugs: Set<String> = setOf(
        "banarasi-silk-saree",
        "nalli-kanchipuram-bridal-saree",
        "seiko-presage-automatic-watch",
        "sony-wh-1000xm5-anc",
        "da-milano-italian-leather-tote",
        "nike-air-force-1",
        "boat-airdopes-141",
        "d1-milano-chronograph"
    )

    fun isProductSlickoAssured(product: Product): Boolean {
        return product.rating >= 4.4 || product.priceInr >= 1200 || product.isDealOfTheDay
    }

    fun isProductSponsored(product: Product): Boolean {
        return sponsoredProductSlugs.contains(product.slug) || product.tags.contains("sponsored")
    }

    fun getSellerOffersForProduct(
        product: Product,
        selectedColorName: String = product.colors.firstOrNull()?.name ?: "Default"
    ): List<SellerListing> {
        val basePrice = product.unitPriceForColor(selectedColorName)
        val baseMrp = product.mrpForColor(selectedColorName)
        val isTraditional = product.slug.contains("saree", true) ||
            product.title.contains("saree", true) ||
            product.title.contains("kurta", true) ||
            product.tags.any { it.equals("wedding", true) || it.equals("festive", true) }

        val orderedSellers = if (isTraditional) {
            listOf(sellers[0], sellers[1], sellers[2], sellers[3])
        } else {
            listOf(sellers[1], sellers[2], sellers[0], sellers[3])
        }

        val priceDeltas = listOf(0, 60, 120, -40)
        val assuredFlags = listOf(true, true, false, false)
        val returnDays = listOf(10, 10, 7, 7)
        val stockCounts = listOf(18, 12, 7, 4)

        return orderedSellers.mapIndexed { idx, seller ->
            val offerPrice = (basePrice + priceDeltas[idx]).coerceAtLeast(299)
            SellerListing(
                id = "${product.slug}_${seller.id}",
                productSlug = product.slug,
                seller = seller,
                sellingPriceInr = offerPrice,
                mrpInr = baseMrp.coerceAtLeast(offerPrice),
                stockQty = stockCounts[idx],
                isSlickoAssured = assuredFlags[idx],
                returnWindowDays = returnDays[idx],
                isActive = true,
                isSponsored = idx == 0 && isProductSponsored(product),
                adBidCpcInr = if (idx == 0 && isProductSponsored(product)) 14 else 0
            )
        }
    }

    /**
     * Buy Box Ranking Selector:
     * Scores offers by lowest sellingPriceInr, Slicko Assured badge, seller rating,
     * and Haversine proximity to the customer's pinned Bengaluru dark-store hub.
     */
    fun selectWinningBuyBox(
        product: Product,
        selectedColorName: String,
        customerPinCode: String,
        customerCoords: GeoPoint?,
        preferredSellerId: String? = null
    ): SellerListing {
        val offers = getSellerOffersForProduct(product, selectedColorName).filter { it.isActive && it.stockQty > 0 }
        if (!preferredSellerId.isNullOrBlank()) {
            offers.firstOrNull { it.seller.id == preferredSellerId }?.let { return it }
        }
        val promise = SlickoGeoEngine.resolveDeliveryPromise(customerPinCode, customerCoords)
        val lowestPrice = offers.minOfOrNull { it.sellingPriceInr }?.coerceAtLeast(1) ?: 1

        return offers.maxByOrNull { offer ->
            val priceScore = (lowestPrice.toDouble() / offer.sellingPriceInr.toDouble()) * 42.0
            val assuredScore = if (offer.isSlickoAssured) 22.0 else 0.0
            val ratingScore = (offer.seller.ratingAvg / 5.0) * 20.0
            val hubCoords = SlickoGeoEngine.pinLookups[offer.seller.hubPinCode]?.coords ?: promise.nearestHub.coords
            val distKm = SlickoGeoEngine.calculateHaversineKm(promise.customerCoords, hubCoords)
            val proximityScore = ((15.0 - distKm).coerceIn(0.0, 15.0) / 15.0) * 16.0
            priceScore + assuredScore + ratingScore + proximityScore
        } ?: offers.first()
    }

    fun getAspectScoresForProduct(product: Product): List<AspectScore> {
        val lowerTitle = product.title.lowercase()
        val lowerCat = product.category.lowercase()
        return when {
            lowerTitle.contains("saree") || lowerTitle.contains("silk") || lowerTitle.contains("kurta") -> listOf(
                AspectScore("Weave & Zari", 4.8),
                AspectScore("Colour Accuracy", 4.7),
                AspectScore("Blouse Piece Quality", 4.6),
                AspectScore("Drape & Comfort", 4.8)
            )
            lowerCat.contains("footwear") || lowerTitle.contains("shoe") || lowerTitle.contains("sneaker") || lowerTitle.contains("nike") -> listOf(
                AspectScore("Comfort & Cushion", 4.7),
                AspectScore("True to Size", 4.6),
                AspectScore("Sole Grip", 4.8),
                AspectScore("Build Durability", 4.5)
            )
            lowerCat.contains("watch") || lowerTitle.contains("watch") || lowerTitle.contains("milano") -> listOf(
                AspectScore("Dial Finish", 4.9),
                AspectScore("Strap Quality", 4.7),
                AspectScore("Weight & Feel", 4.6),
                AspectScore("Water Resistance", 4.5)
            )
            lowerCat.contains("electronics") || lowerTitle.contains("airdopes") || lowerTitle.contains("earbud") -> listOf(
                AspectScore("Sound & Bass", 4.6),
                AspectScore("Battery Life", 4.7),
                AspectScore("Call Clarity", 4.4),
                AspectScore("Build Finish", 4.5)
            )
            else -> listOf(
                AspectScore("Fabric / Material", 4.7),
                AspectScore("True to Fit", 4.6),
                AspectScore("Colour Accuracy", 4.7),
                AspectScore("Value for Money", 4.8)
            )
        }
    }

    fun getDefaultQuestionsForProduct(product: Product): List<ProductQuestion> {
        val lowerTitle = product.title.lowercase()
        val lowerCat = product.category.lowercase()
        return when {
            lowerTitle.contains("saree") || lowerTitle.contains("silk") -> listOf(
                ProductQuestion(
                    id = "qa_${product.slug}_1",
                    productSlug = product.slug,
                    questionText = "Does this Banarasi saree include an unstitched running blouse piece?",
                    askedBy = "Meera Nair",
                    answerText = "Yes! Every saree ships with a matching 0.8m unstitched jacquard blouse piece. You can also opt for Fall & Pico (+₹149) or Custom Stitched Blouse (+₹299) above.",
                    answeredByName = "Kashi Handloom House",
                    answeredByRole = QaAuthorRole.SELLER,
                    upvotes = 29
                ),
                ProductQuestion(
                    id = "qa_${product.slug}_2",
                    productSlug = product.slug,
                    questionText = "Is the gold zari heavy for a full-day Bengaluru wedding?",
                    askedBy = "Shruti Rao",
                    answerText = "Wore it for 7 hours at my sister's muhurtham—surprisingly lightweight and the zari border stayed crisp without catching.",
                    answeredByName = "Ananya K.",
                    answeredByRole = QaAuthorRole.VERIFIED_BUYER,
                    upvotes = 17
                )
            )
            lowerCat.contains("watch") || lowerCat.contains("electronics") -> listOf(
                ProductQuestion(
                    id = "qa_${product.slug}_1",
                    productSlug = product.slug,
                    questionText = "Is Open-Box delivery available before sharing the OTP?",
                    askedBy = "Karthik M.",
                    answerText = "Yes, all Slicko Assured electronics and watches above ₹3,000 include mandatory Open-Box inspection with our Bengaluru delivery partner before OTP handover.",
                    answeredByName = "Slicko Official Vault",
                    answeredByRole = QaAuthorRole.SELLER,
                    upvotes = 34
                ),
                ProductQuestion(
                    id = "qa_${product.slug}_2",
                    productSlug = product.slug,
                    questionText = "Does the GST invoice carry the official brand warranty?",
                    askedBy = "Rohan S.",
                    answerText = "Yes, downloaded the GST invoice right from My Orders and registered warranty smoothly.",
                    answeredByName = "Arjun V.",
                    answeredByRole = QaAuthorRole.VERIFIED_BUYER,
                    upvotes = 12
                )
            )
            else -> listOf(
                ProductQuestion(
                    id = "qa_${product.slug}_1",
                    productSlug = product.slug,
                    questionText = "Should I order my regular size or size up?",
                    askedBy = "Siddharth R.",
                    answerText = "True to Indian standard sizing. If you prefer a relaxed fit, our free instant doorstep size exchange in Bengaluru has ₹0 extra fee.",
                    answeredByName = "Slicko Official Vault",
                    answeredByRole = QaAuthorRole.SELLER,
                    upvotes = 21
                ),
                ProductQuestion(
                    id = "qa_${product.slug}_2",
                    productSlug = product.slug,
                    questionText = "Does this qualify for the ₹500 → ₹100 Smart Wallet Cashback?",
                    askedBy = "Divya P.",
                    answerText = "Yes! Mine credited ₹100 instantly to Smart Wallet once the order was placed.",
                    answeredByName = "Priya D.",
                    answeredByRole = QaAuthorRole.VERIFIED_BUYER,
                    upvotes = 15
                )
            )
        }
    }

    fun getServiceAddOnsForProduct(product: Product): List<ServiceAddOnOption> {
        val lowerTitle = product.title.lowercase()
        val lowerCat = product.category.lowercase()
        return when {
            lowerTitle.contains("saree") || lowerTitle.contains("silk") || lowerTitle.contains("kurta") || lowerTitle.contains("ethnic") -> listOf(
                ServiceAddOnOption(
                    id = "addon_fall_pico",
                    title = "Fall & Pico Finishing",
                    subtitle = "Hand-stitched matching cotton fall & precision pico edging",
                    priceInr = 149
                ),
                ServiceAddOnOption(
                    id = "addon_custom_blouse",
                    title = "Custom Stitched Blouse",
                    subtitle = "Tailored using the included 0.8m unstitched blouse piece",
                    priceInr = 299
                )
            )
            lowerCat.contains("watch") || lowerCat.contains("electronics") -> listOf(
                ServiceAddOnOption(
                    id = "addon_ext_warranty",
                    title = "1-Year Extended Brand Warranty",
                    subtitle = "Covers movement/battery & accidental damage with doorstep pickup",
                    priceInr = 399
                )
            )
            else -> emptyList()
        }
    }

    fun isExchangeEligible(product: Product): Boolean {
        val lowerCat = product.category.lowercase()
        return lowerCat.contains("watch") || lowerCat.contains("electronics")
    }

    val exchangeBrands: List<ExchangeDeviceOption> = listOf(
        ExchangeDeviceOption("Titan / Fossil Watch", 900),
        ExchangeDeviceOption("Casio / Seiko Watch", 1250),
        ExchangeDeviceOption("boAt / Noise / OnePlus Audio", 600),
        ExchangeDeviceOption("Apple / Samsung / Sony", 1800)
    )

    fun build8StageAwbTimeline(order: Order): List<TrackingStep> {
        val promise = SlickoGeoEngine.resolveDeliveryPromise(order.address.pinCode)
        val hubName = promise.nearestHub.name
        val completedCount = when (order.status) {
            OrderStatus.PROCESSING -> 3
            OrderStatus.SHIPPED -> 5
            OrderStatus.OUT_FOR_DELIVERY -> 7
            OrderStatus.DELIVERED -> 8
            OrderStatus.CANCELLED -> 1
        }
        val stages = listOf(
            Triple("Order Placed", "Received & payment verified (${order.paymentMethodLabel})", order.placedDate),
            Triple("Seller Confirmed", "Inventory locked by verified marketplace seller", order.placedDate),
            Triple("Quality Checked & Packed", "Slicko Assured tamper-evident seal applied", order.placedDate),
            Triple("AWB Generated", "AWB ${order.trackingNumber} assigned to ${order.courierPartner}", "Day 1 • 11:20 AM"),
            Triple("In Transit", "Line-haul dispatched toward Bengaluru sorting facility", "Day 1 • 06:45 PM"),
            Triple("Reached Bengaluru Hub", "Arrived at $hubName (${promise.nearestHub.pinCode})", "Day 2 • 07:10 AM"),
            Triple("Out for Delivery", "Bengaluru rider en route • Open-Box OTP ready", "Today • 09:30 AM"),
            Triple("Delivered", "Handed over at ${order.address.locality} ${order.address.pinCode}", order.estimatedDelivery)
        )
        return stages.mapIndexed { idx, (stage, sub, time) ->
            val stepNum = idx + 1
            TrackingStep(
                stage = stage,
                subtitle = sub,
                timestamp = if (stepNum <= completedCount) time else "Upcoming",
                isCompleted = stepNum < completedCount || (order.status == OrderStatus.DELIVERED && stepNum == 8),
                isCurrent = stepNum == completedCount && order.status != OrderStatus.DELIVERED
            )
        }
    }

    val defaultCommissionSlabs: List<CommissionSlab> = listOf(
        CommissionSlab("Electronics & Watches", 8.0, sampleCategories = "Watches, Gadgets, Audio, Wearables"),
        CommissionSlab("Apparel & Traditional Sarees", 14.0, sampleCategories = "Men's, Women's, Kids, Wedding & Festive Sarees"),
        CommissionSlab("Beauty & Home Living", 12.0, sampleCategories = "Beauty, Perfumes, Home & Living, Babyshop"),
        CommissionSlab("Footwear & Luggage", 11.0, sampleCategories = "Footwear, Sneakers, Bags & Luggage")
    )

    val initialSellerListings: List<SellerPortalListing> = listOf(
        SellerPortalListing("sl_1", "SLK-SAR-BAN-001", "Royal Handwoven Banarasi Silk Saree", "Women's Clothing", 3499, 18, true, true, 16, true),
        SellerPortalListing("sl_2", "SLK-SAR-NAL-006", "Nalli Pure Kanchipuram Zari Bridal Silk Saree", "Women's Clothing", 14999, 11, true, true, 22, true),
        SellerPortalListing("sl_3", "SLK-WTC-SEI-007", "Seiko Presage Cocktail Time Automatic Watch", "Watches", 36500, 7, true, true, 24, true),
        SellerPortalListing("sl_4", "SLK-ELC-SNY-008", "Sony WH-1000XM5 Wireless ANC Headphones", "Electronics", 26990, 14, true, true, 19, true),
        SellerPortalListing("sl_5", "SLK-BAG-DML-009", "Da Milano Full-Grain Italian Leather Work Tote", "Bags & Luggage", 7999, 16, true, true, 15, true),
        SellerPortalListing("sl_6", "SLK-FTW-NIK-002", "Nike Air Force 1 '07 Low", "Footwear", 2499, 24, true, true, 14, true),
        SellerPortalListing("sl_7", "SLK-ELC-BOA-004", "boAt Airdopes 141 ANC TWS", "Electronics", 1299, 42, true, false, 9, true),
        SellerPortalListing("sl_8", "SLK-HOM-SPC-010", "Spaces 400 TC Egyptian Cotton King Bedsheet Set", "Home & Living", 2899, 19, true, false, 8, true)
    )

    val initialSellerDispatchOrders: List<SellerDispatchOrder> = listOf(
        SellerDispatchOrder("SLK-2026-8941", "560041", "Royal Crimson Banarasi Silk Saree (Free Size)", 1, 4299, "AWB-BLR-884129", "Pending Pack"),
        SellerDispatchOrder("SLK-2026-8942", "560095", "Nike Air Force 1 '07 Low (UK 9)", 1, 5495, "AWB-BLR-884130", "Packed • AWB Ready"),
        SellerDispatchOrder("SLK-2026-8943", "560038", "boAt Airdopes 141 ANC TWS (Obsidian)", 2, 2598, "AWB-BLR-884131", "Handed to Rider")
    )

    val defaultSettlementStatements: List<SellerSettlementStatement> = listOf(
        SellerSettlementStatement("STL-DEC-01", "01–07 Dec 2026", "Apparel & Traditional Sarees", 184500, 14.0),
        SellerSettlementStatement("STL-DEC-02", "01–07 Dec 2026", "Electronics & Watches", 242000, 8.0),
        SellerSettlementStatement("STL-DEC-03", "24–30 Nov 2026", "Footwear & Luggage", 129400, 11.0)
    )
}
