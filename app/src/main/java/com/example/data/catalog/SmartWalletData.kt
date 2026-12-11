package com.example.data.catalog

import com.example.data.model.CashTransaction

data class SmartWalletVoucher(
    val code: String,
    val title: String,
    val subtitle: String,
    val categoryBadge: String,
    val minSpendLabel: String
)

data class SmartWalletScratchOffer(
    val id: String,
    val title: String,
    val subtitle: String,
    val rewardInr: Int,
    val badgeText: String
)

data class PartnerBankCardOffer(
    val id: String,
    val bankName: String,
    val badge: String,
    val headline: String,
    val details: String,
    val promoCode: String,
    val emiBadge: String
)

object SmartWalletData {

    val quickTopUpAmounts: List<Int> = listOf(200, 500, 1000, 2000)

    fun linkedUpiIdsFor(handlePrefix: String): List<String> {
        val clean = handlePrefix.lowercase().replace(Regex("[^a-z0-9]"), "").ifBlank { "shopper" }
        return listOf(
            "$clean@okhdfcbank",
            "$clean.slicko@ybl"
        )
    }

    val defaultLinkedUpiIds: List<String> = linkedUpiIdsFor("shopper")

    val collectedVouchers: List<SmartWalletVoucher> = listOf(
        SmartWalletVoucher(
            code = "CASHBACK100",
            title = "Flat ₹100 Wallet Cashback",
            subtitle = "Shop ₹500+ on Men's, Women's & Kids' Clothing for instant Smart Wallet credit",
            categoryBadge = "Eligible Apparel",
            minSpendLabel = "Min ₹500"
        ),
        SmartWalletVoucher(
            code = "SLICKO10",
            title = "Flat ₹250 Instant OFF",
            subtitle = "Instant cart savings across festive, footwear & daily essentials",
            categoryBadge = "All Categories",
            minSpendLabel = "No Min"
        ),
        SmartWalletVoucher(
            code = "SCENT45",
            title = "Up to 45% OFF Watches & Perfumes",
            subtitle = "Extra ₹350 festive savings on Titan watches & luxury Eau de Parfum",
            categoryBadge = "Watches & Perfumes",
            minSpendLabel = "Min ₹999"
        ),
        SmartWalletVoucher(
            code = "ROYALWED15",
            title = "15% OFF Banarasi Silk Sarees",
            subtitle = "Save up to ₹500 on Royal Wedding Collection Katan Silk sarees with blouse piece",
            categoryBadge = "Wedding Sarees",
            minSpendLabel = "Min ₹1,999"
        )
    )

    val scratchCards: List<SmartWalletScratchOffer> = listOf(
        SmartWalletScratchOffer(
            id = "scratch_christmas_100",
            title = "Christmas Festive Foil",
            subtitle = "Rub to uncover up to ₹100 instant wallet cash",
            rewardInr = 100,
            badgeText = "FESTIVE BONUS"
        ),
        SmartWalletScratchOffer(
            id = "scratch_wedding_75",
            title = "Royal Wedding Reward",
            subtitle = "Unlocked from Bengaluru apparel order",
            rewardInr = 75,
            badgeText = "SILK EDIT"
        ),
        SmartWalletScratchOffer(
            id = "scratch_upi_50",
            title = "UPI Super Saver",
            subtitle = "Instant credit on verified UPI linkage",
            rewardInr = 50,
            badgeText = "UPI REWARD"
        )
    )

    val partnerBankOffers: List<PartnerBankCardOffer> = listOf(
        PartnerBankCardOffer(
            id = "hdfc_smart_offer",
            bankName = "HDFC Bank",
            badge = "10% INSTANT",
            headline = "Flat ₹400 OFF on Watches & Perfumes",
            details = "Instant discount on HDFC Credit/Debit cards & EasyEMI on carts ₹2,000+",
            promoCode = "HDFC400",
            emiBadge = "6-Mo No-Cost EMI"
        ),
        PartnerBankCardOffer(
            id = "icici_smart_offer",
            bankName = "ICICI Bank",
            badge = "CASHBACK",
            headline = "₹300 Instant Cashback on Wedding Sarees",
            details = "Valid on ICICI Coral, Sapphiro & Amazon Pay Credit Cards above ₹2,500",
            promoCode = "ICICI300",
            emiBadge = "6-Mo No-Cost EMI"
        ),
        PartnerBankCardOffer(
            id = "sbi_rupay_upi_offer",
            bankName = "SBI / RuPay Credit on UPI",
            badge = "RUPAY UPI",
            headline = "₹250 Instant OFF via RuPay Credit on UPI",
            details = "Link your SBI or RuPay Credit Card on G Pay, PhonePe, Paytm or BHIM",
            promoCode = "RUPAY250",
            emiBadge = "Zero Conv. Fee"
        )
    )

    val upiQuickApps: List<Pair<String, String>> = listOf(
        "G Pay" to "Instant UPI",
        "PhonePe" to "1-Tap Pay",
        "Paytm" to "UPI Lite",
        "BHIM" to "NPCI Direct"
    )

    fun activityLedgerFor(upiHandle: String): List<CashTransaction> {
        val safeUpi = upiHandle.ifBlank { "shopper@okhdfcbank" }
        return listOf(
            CashTransaction(
                id = "tx_cb_100",
                title = "₹100 Cashback • Eligible Apparel Order",
                date = "09 Dec 2026, 11:40 AM",
                amountDeltaInr = +100,
                subtitle = "Shop ₹500 → Get ₹100 promotion credited"
            ),
            CashTransaction(
                id = "tx_topup_500",
                title = "UPI Top-Up via G Pay",
                date = "08 Dec 2026, 06:15 PM",
                amountDeltaInr = +500,
                subtitle = "$safeUpi • Instant credit"
            ),
            CashTransaction(
                id = "tx_order_debit",
                title = "Redeemed on Order #SLK12344",
                date = "06 Dec 2026, 02:05 PM",
                amountDeltaInr = -250,
                subtitle = "Applied Smart Wallet balance at checkout"
            ),
            CashTransaction(
                id = "tx_welcome_300",
                title = "Slicko Prime Joining Reward",
                date = "01 Dec 2026, 09:30 AM",
                amountDeltaInr = +300,
                subtitle = "Black Pass Prime welcome bonus"
            )
        )
    }

    val defaultActivityLedger: List<CashTransaction> = activityLedgerFor("shopper@okhdfcbank")
}
