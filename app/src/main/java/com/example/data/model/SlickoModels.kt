package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.data.fashion.GiftOptions
import androidx.compose.ui.graphics.Color
import java.text.NumberFormat
import java.util.Locale

enum class StockStatus(val label: String) {
    IN_STOCK("In stock"),
    ONLY_1_LEFT("Only 1 left"),
    OUT_OF_STOCK("Out of stock")
}

enum class OrderStatus(val label: String) {
    PROCESSING("Processing"),
    SHIPPED("Shipped"),
    OUT_FOR_DELIVERY("Out for Delivery"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled")
}

enum class PaymentMethodType(val title: String, val subtitle: String) {
    UPI("UPI", "G Pay, PhonePe, Paytm & UPI ID"),
    PAY_LATER("Slicko Pay Later", "₹10,000 credit • 0% interest for 15 days"),
    CARD("Credit / Debit Card", "VISA, Mastercard, RuPay"),
    NET_BANKING("Net Banking", "SBI, HDFC, ICICI, Axis & more"),
    WALLETS("Wallets", "Paytm Wallet, Amazon Pay"),
    COD("Cash on Delivery", "₹40 handling fee applies"),
    EMI("EMI Options", "No-cost & standard 3–12 mo plans")
}

enum class DeliverySpeed(val title: String, val eta: String, val feeInr: Int) {
    STANDARD("Standard Delivery", "Arrives in 3–5 business days", 0),
    EXPRESS("Express Delivery", "Arrives tomorrow by 9 PM", 99)
}

enum class SortOption(val label: String) {
    FEATURED("Featured"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low"),
    TOP_RATED("Customer Rating"),
    DISCOUNT("Biggest Discount")
}

data class ColorVariant(
    val name: String,
    val colorHex: Long,
    val imageUrl: String? = null,
    val priceDeltaInr: Int = 0
) {
    val composeColor: Color get() = Color(colorHex)
}

data class ProductReview(
    val id: String,
    val author: String,
    val rating: Int,
    val date: String,
    val comment: String,
    val verifiedBuyer: Boolean = true,
    val tags: List<String> = emptyList(),
    val hasBuyerPhoto: Boolean = false
)

data class Product(
    val slug: String,
    val title: String,
    val brand: String,
    val category: String,
    val wishlistCategory: String,
    val priceInr: Int,
    val mrpInr: Int,
    val rating: Double,
    val reviewCount: Int,
    val stockStatus: StockStatus,
    val sizes: List<String>,
    val colors: List<ColorVariant>,
    @DrawableRes val primaryDrawable: Int,
    val galleryDrawables: List<Int>,
    val description: String,
    val specifications: Map<String, String>,
    val reviews: List<ProductReview>,
    val tags: Set<String> = emptySet(),
    val isDealOfTheDay: Boolean = false,
    val imageUrl: String? = null
) {
    val discountPercent: Int
        get() = if (mrpInr > priceInr) (((mrpInr - priceInr) * 100) / mrpInr) else 0

    val isCashbackEligibleCategory: Boolean
        get() = category.equals("Fashion", ignoreCase = true) ||
            category.equals("Kids", ignoreCase = true) ||
            category.equals("Footwear", ignoreCase = true) ||
            category.equals("Watches", ignoreCase = true) ||
            tags.any { it.equals("perfume", ignoreCase = true) || it.equals("perfumes", ignoreCase = true) }

    fun unitPriceForColor(colorName: String): Int {
        val delta = colors.firstOrNull { it.name.equals(colorName, ignoreCase = true) }?.priceDeltaInr ?: 0
        return priceInr + delta
    }

    fun mrpForColor(colorName: String): Int {
        val delta = colors.firstOrNull { it.name.equals(colorName, ignoreCase = true) }?.priceDeltaInr ?: 0
        return mrpInr + delta
    }
}

data class CategoryCardItem(
    val id: String,
    val name: String,
    val filterGroup: String,
    val countLabel: String,
    val tagline: String,
    @DrawableRes val drawableRes: Int,
    val accentHex: Long,
    val imageUrl: String? = null
)

data class QuickCategoryTile(
    val id: String,
    val label: String,
    val searchCategory: String,
    val accentHex: Long,
    val imageUrl: String? = null,
    @DrawableRes val fallbackDrawable: Int = com.example.R.drawable.img_hero_fashion_1796796096217
)

data class CartItem(
    val id: String,
    val productSlug: String,
    val selectedSize: String,
    val selectedColor: String,
    val quantity: Int,
    val sellerId: String? = null,
    val sellerName: String? = null,
    val sellerUnitPriceInr: Int? = null,
    val serviceAddOnLabels: List<String> = emptyList(),
    val serviceAddOnTotalInr: Int = 0,
    val exchangeCreditInr: Int = 0,
    val isSavedForLater: Boolean = false
)

data class DeliveryPinOption(
    val pinCode: String,
    val area: String,
    val city: String,
    val state: String,
    val expressAvailable: Boolean = true
)

data class Address(
    val id: String,
    val label: String,
    val fullName: String,
    val street: String,
    val locality: String,
    val city: String,
    val state: String,
    val pinCode: String,
    val phone: String,
    val isDefault: Boolean = false,
    val landmark: String = "",
    val gateInstructions: String = "",
    val preferredSlot: String = "Anytime (9 AM – 8 PM)",
    val latitude: Double? = null,
    val longitude: Double? = null
)

data class OrderItemSummary(
    val productSlug: String,
    val title: String,
    val variantLabel: String,
    val quantity: Int,
    val unitPriceInr: Int,
    @DrawableRes val drawableRes: Int
)

data class TrackingStep(
    val stage: String,
    val subtitle: String,
    val timestamp: String,
    val isCompleted: Boolean,
    val isCurrent: Boolean
)

data class Order(
    val orderNumber: String,
    val placedDate: String,
    val estimatedDelivery: String,
    val status: OrderStatus,
    val items: List<OrderItemSummary>,
    val subtotalInr: Int,
    val discountInr: Int,
    val couponDiscountInr: Int,
    val deliveryFeeInr: Int,
    val gstInr: Int,
    val totalInr: Int,
    val paymentMethodLabel: String,
    val address: Address,
    val courierPartner: String,
    val trackingNumber: String,
    val trackingSteps: List<TrackingStep>,
    val giftOptions: GiftOptions? = null
)

data class UserProfile(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val isPremiumMember: Boolean = true,
    val isVerified: Boolean = true
) {
    val firstName: String
        get() = name.trim()
            .split(" ")
            .firstOrNull { it.isNotBlank() }
            .orEmpty()
            .ifBlank { "Shopper" }

    val defaultUpiHandle: String
        get() {
            val handleBase = firstName.lowercase()
                .replace(Regex("[^a-z0-9]"), "")
                .ifBlank { "shopper" }
            return "$handleBase@okhdfcbank"
        }

    val initials: String
        get() = name.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "SL" }
}

data class PriceBreakdown(
    val mrpTotalInr: Int,
    val subtotalInr: Int,
    val mrpDiscountInr: Int,
    val couponCode: String?,
    val couponDiscountInr: Int,
    val bankDiscountInr: Int = 0,
    val slickoCashUsedInr: Int = 0,
    val deliveryFeeInr: Int,
    val codFeeInr: Int,
    val gstInr: Int,
    val grandTotalInr: Int,
    val totalSavingsInr: Int,
    val eligibleCashbackSubtotalInr: Int = 0,
    val hasIneligibleItems: Boolean = false,
    val serviceAddOnsTotalInr: Int = 0,
    val exchangeDiscountInr: Int = 0,
    val giftWrapFeeInr: Int = 0
) {
    val isEligibleFor100Cashback: Boolean get() = eligibleCashbackSubtotalInr >= 500
    val remainingFor100CashbackInr: Int get() = (500 - eligibleCashbackSubtotalInr).coerceAtLeast(0)
}

data class SlickoNotification(
    val id: String,
    val title: String,
    val body: String,
    val timestamp: String,
    val category: String, // "Cashback & Wallet", "Live Sales", "Orders"
    val statusBadge: String = "",
    val isUnread: Boolean = true,
    val actionLabel: String? = null,
    val targetProductSlug: String? = null,
    val targetOrderNumber: String? = null,
    val targetCollection: String? = null
)

data class SupportTicket(
    val id: String,
    val topic: String,
    val orderNumber: String,
    val subject: String = "",
    val message: String,
    val preferredChannel: String = "WhatsApp",
    val createdAt: String,
    val status: String = "Open • Assigned"
)

data class UpcomingDrop(
    val id: String,
    val title: String,
    val subtitle: String,
    val startsInLabel: String,
    val productSlug: String,
    val discountBadge: String,
    @DrawableRes val drawableRes: Int
)

data class CashTransaction(
    val id: String,
    val title: String,
    val date: String,
    val amountDeltaInr: Int,
    val subtitle: String
)

data class BankOffer(
    val id: String,
    val bankName: String,
    val badge: String,
    val title: String,
    val minSpendInr: Int,
    val discountInr: Int
)

data class NotificationPreferences(
    val orderUpdates: Boolean = true,
    val outForDeliveryAlerts: Boolean = true,
    val flashDrops: Boolean = true,
    val priceDropAlerts: Boolean = true,
    val cashbackAlerts: Boolean = true
)

data class OrderServiceAction(
    val orderNumber: String,
    val type: String,
    val detail: String,
    val statusLabel: String
)

sealed interface AiTaskState<out T> {
    data object Idle : AiTaskState<Nothing>
    data object Loading : AiTaskState<Nothing>
    data class Streaming(val partialText: String) : AiTaskState<Nothing>
    data class Success<T>(val data: T) : AiTaskState<T>
    data class Error(val message: String) : AiTaskState<Nothing>
}

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false,
    val actionLabel: String? = null,
    val actionType: String? = null
)

data class ShoppableReel(
    val id: String,
    val creatorHandle: String,
    val title: String,
    val caption: String,
    val productSlug: String,
    val viewsLabel: String,
    val durationLabel: String,
    @DrawableRes val drawableRes: Int
)

data class PriceSniperRule(
    val productSlug: String,
    val targetPriceInr: Int,
    val autoBuyViaUpiAutoPay: Boolean
)

data class SubscriptionPlan(
    val id: String,
    val productSlug: String,
    val title: String,
    val cadenceDays: Int,
    val nextDeliveryLabel: String,
    val isPaused: Boolean = false,
    val pricePerDeliveryInr: Int,
    @DrawableRes val drawableRes: Int
)

data class TeamDealState(
    val productSlug: String,
    val joinedMembers: List<String>,
    val targetCount: Int = 3,
    val discountPercent: Int = 25
) {
    val isUnlocked: Boolean get() = joinedMembers.size >= targetCount
}

data class SearchFilterState(
    val query: String = "",
    val selectedCategories: Set<String> = emptySet(),
    val selectedPriceRangeId: String? = null,
    val minPriceInr: Int = 0,
    val maxPriceInr: Int = 10000,
    val selectedBrands: Set<String> = emptySet(),
    val selectedSizes: Set<String> = emptySet(),
    val onlySlickoAssured: Boolean = false,
    val occasionSlug: String? = null,
    val sizeInclusiveTag: String? = null,
    val sortOption: SortOption = SortOption.FEATURED
) {
    val isCustomPriceActive: Boolean
        get() = minPriceInr > 0 || maxPriceInr < 10000

    val activeFilterCount: Int
        get() = selectedCategories.size +
            (if (selectedPriceRangeId != null || isCustomPriceActive) 1 else 0) +
            selectedBrands.size +
            selectedSizes.size +
            (if (onlySlickoAssured) 1 else 0) +
            (if (occasionSlug != null) 1 else 0) +
            (if (sizeInclusiveTag != null) 1 else 0)
}

fun formatInr(amount: Int): String {
    val formatter = NumberFormat.getIntegerInstance(Locale("en", "IN"))
    return "₹${formatter.format(amount)}"
}

fun formatReviewCount(count: Int): String {
    val formatter = NumberFormat.getIntegerInstance(Locale("en", "IN"))
    return formatter.format(count)
}
