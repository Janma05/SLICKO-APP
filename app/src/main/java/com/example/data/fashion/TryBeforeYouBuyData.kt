package com.example.data.fashion

import com.example.data.model.Product

enum class TrialBagStage(val label: String, val subtitle: String) {
    DRAFT("Building Trial Bag", "Pick up to 3 apparel or footwear pieces"),
    PACKING("Packing at Hub", "Quality-checked & sanitized at your Bengaluru hub"),
    EN_ROUTE_60_MIN("Rider En Route (60-Min)", "Arriving with sealed trial mirror pouch"),
    DOORSTEP_TRIAL("15-Min Doorstep Trial Active", "Try on at home • Hand returns directly to rider"),
    SETTLED("Trial Settled", "Paid only for kept pieces • Deposit adjusted")
}

data class TrialBagItem(
    val productSlug: String,
    val title: String,
    val brand: String,
    val selectedSize: String,
    val selectedColor: String,
    val priceInr: Int,
    val drawableRes: Int,
    val imageUrl: String?,
    val kept: Boolean = true
)

data class TrialBagSettlement(
    val keptCount: Int,
    val returnedCount: Int,
    val keptSubtotalInr: Int,
    val refundableDepositInr: Int,
    val depositAppliedInr: Int,
    val netPayableNowInr: Int,
    val walletRefundInr: Int
)

data class TrialBagSession(
    val id: String = "TB-BLR-2026",
    val pinCode: String = "560041",
    val hubName: String = "Jayanagar Dark Store",
    val slotLabel: String = "Express 60-Min (Today)",
    val refundableDepositInr: Int = 199,
    val stage: TrialBagStage = TrialBagStage.DRAFT,
    val items: List<TrialBagItem> = emptyList(),
    val trialMinutesRemaining: Int = 15,
    val riderName: String = "Rajesh K. • Slicko Style Rider"
)

object TryBeforeYouBuyData {
    const val MAX_TRIAL_ITEMS = 3
    const val REFUNDABLE_DEPOSIT_INR = 199

    val availableSlots = listOf(
        "Express 60-Min (Today)",
        "Evening 6:00 PM – 7:00 PM",
        "Tomorrow Morning 10:00 AM"
    )

    fun eligibleProducts(catalog: List<Product>): List<Product> =
        catalog.filter { SlickoFashionData.isApparelOrFootwear(it) }

    fun toTrialBagItem(
        product: Product,
        size: String = product.sizes.firstOrNull() ?: "M",
        color: String = product.colors.firstOrNull()?.name ?: "Default"
    ): TrialBagItem = TrialBagItem(
        productSlug = product.slug,
        title = product.title,
        brand = product.brand,
        selectedSize = size,
        selectedColor = color,
        priceInr = product.unitPriceForColor(color),
        drawableRes = product.primaryDrawable,
        imageUrl = product.imageUrl,
        kept = true
    )

    fun computeSettlement(
        items: List<TrialBagItem>,
        refundableDepositInr: Int = REFUNDABLE_DEPOSIT_INR
    ): TrialBagSettlement {
        val keptItems = items.filter { it.kept }
        val keptSubtotal = keptItems.sumOf { it.priceInr }
        val returnedCount = items.size - keptItems.size
        return if (keptItems.isEmpty()) {
            TrialBagSettlement(
                keptCount = 0,
                returnedCount = returnedCount,
                keptSubtotalInr = 0,
                refundableDepositInr = refundableDepositInr,
                depositAppliedInr = 0,
                netPayableNowInr = 0,
                walletRefundInr = refundableDepositInr
            )
        } else {
            val depositApplied = minOf(refundableDepositInr, keptSubtotal)
            val netPayable = (keptSubtotal - depositApplied).coerceAtLeast(0)
            val refund = (refundableDepositInr - depositApplied).coerceAtLeast(0)
            TrialBagSettlement(
                keptCount = keptItems.size,
                returnedCount = returnedCount,
                keptSubtotalInr = keptSubtotal,
                refundableDepositInr = refundableDepositInr,
                depositAppliedInr = depositApplied,
                netPayableNowInr = netPayable,
                walletRefundInr = refund
            )
        }
    }
}
