package com.example.data.catalog

import com.example.data.model.SlickoNotification
import com.example.data.model.SupportTicket

data class HelpFaqItem(
    val id: String,
    val topic: String,
    val question: String,
    val answer: String,
    val keywords: List<String> = emptyList()
)

object SupportAndAlertsData {

    const val FILTER_ALL = "All Updates"
    const val FILTER_CASHBACK = "Cashback & Wallet"
    const val FILTER_SALES = "Live Sales"
    const val FILTER_ORDERS = "Orders"

    val notificationFilters = listOf(
        FILTER_ALL,
        FILTER_CASHBACK,
        FILTER_SALES,
        FILTER_ORDERS
    )

    val faqTopics = listOf(
        "All",
        "Cashback & Wallet",
        "UPI & Refunds",
        "Sarees & Returns",
        "Orders & Delivery"
    )

    val issueCategories = listOf(
        "Cashback & Smart Wallet",
        "Order Delivery & PIN Code",
        "UPI & Refund Timeline",
        "Banarasi Saree Return / Exchange",
        "Size Swap & Product Quality"
    )

    val defaultNotifications: List<SlickoNotification> = listOf(
        SlickoNotification(
            id = "notif_cb_100_credited",
            title = "₹100 Cashback Credited to Smart Wallet",
            body = "Your eligible ₹500+ Women's Clothing order qualified! ₹100 has been credited instantly to your Slicko Smart Wallet for your next checkout.",
            timestamp = "12 mins ago",
            category = FILTER_CASHBACK,
            statusBadge = "+₹100 WALLET",
            isUnread = true,
            actionLabel = "Open Smart Wallet",
            targetCollection = "wallet"
        ),
        SlickoNotification(
            id = "notif_xmas_live_sale",
            title = "Christmas & Festive Live Sale — Up to 45% OFF",
            body = "Live now across Watches & Perfumes! Grab Titan chronographs & luxury Eau de Parfum before the countdown ends. Extra ₹300 off with code WATCH45.",
            timestamp = "42 mins ago",
            category = FILTER_SALES,
            statusBadge = "LIVE SALE",
            isUnread = true,
            actionLabel = "Shop Festive Live Sale",
            targetCollection = "festive-live-sale"
        ),
        SlickoNotification(
            id = "notif_blr_ofd_12345",
            title = "Bengaluru Order #SLK12345 Out for Delivery",
            body = "Rider Rajesh K. is near Jayanagar (PIN 560041). Share 4-digit Delivery OTP 4829 at doorstep for secure handover before 7:00 PM.",
            timestamp = "2 hrs ago",
            category = FILTER_ORDERS,
            statusBadge = "OTP: 4829",
            isUnread = true,
            actionLabel = "Track Order #SLK12345",
            targetOrderNumber = "SLK12345"
        ),
        SlickoNotification(
            id = "notif_royal_wedding_sarees",
            title = "Royal Wedding Collection: Banarasi Silk Sarees Drop",
            body = "Handwoven Varanasi Katan Silk sarees with 0.8m unstitched zari blouse piece just arrived in 4 bridal shades — eligible for ₹100 Smart Wallet cashback.",
            timestamp = "5 hrs ago",
            category = FILTER_SALES,
            statusBadge = "WEDDING EDIT",
            isUnread = true,
            actionLabel = "Explore Wedding Collection",
            targetProductSlug = "banarasi-silk-saree",
            targetCollection = "wedding-collection"
        ),
        SlickoNotification(
            id = "notif_unscratched_reward",
            title = "Unscratched Reward Card Waiting in Smart Wallet",
            body = "You have an unclaimed festive scratch card worth up to ₹250 Slicko Cash! Reveal it before 11 Dec 2026 to use with UPI or Pay Later.",
            timestamp = "Yesterday",
            category = FILTER_CASHBACK,
            statusBadge = "SCRATCH CARD",
            isUnread = false,
            actionLabel = "Reveal Scratch Card",
            targetCollection = "wallet"
        )
    )

    val faqs: List<HelpFaqItem> = listOf(
        HelpFaqItem(
            id = "faq_cashback_500",
            topic = "Cashback & Wallet",
            question = "How does the \"Shop for ₹500 and get ₹100 cashback\" rule work?",
            answer = "Add ₹500 or more from selected eligible categories — Men's Clothing, Women's Clothing, Kids' Clothing, Footwear, Watches, and Perfumes. Non-eligible items are excluded from the ₹500 threshold. Once your eligible subtotal reaches ₹500, ₹100 is automatically credited to your Slicko Smart Wallet upon order placement.",
            keywords = listOf("500", "100", "₹100 cashback", "eligible", "categories", "smart wallet")
        ),
        HelpFaqItem(
            id = "faq_combine_wallet_upi",
            topic = "Cashback & Wallet",
            question = "Can I combine Smart Wallet balance with UPI or Bank Card Offers at checkout?",
            answer = "Yes! Toggle 'Apply Smart Wallet Balance' at Checkout to deduct your available ₹ balance first, and pay the remaining amount seamlessly via G Pay, PhonePe, Paytm, BHIM, verified UPI ID, or eligible HDFC / ICICI / SBI Card Offers. You can also choose Slicko Pay Later (₹10,000 limit, 0% interest for 15 days).",
            keywords = listOf("combine", "smart wallet", "upi", "card offers", "pay later", "checkout")
        ),
        HelpFaqItem(
            id = "faq_refund_timelines",
            topic = "UPI & Refunds",
            question = "What are the refund timelines for Smart Wallet, UPI, and Bank Cards?",
            answer = "• Smart Wallet Refund: Instant credit the moment our courier scans your return pickup.\n• UPI Refund (G Pay / PhonePe / Paytm / BHIM): 2–24 hours directly to your linked bank account.\n• Debit / Credit Cards & Net Banking: 3–5 business days as per bank settlement cycles.",
            keywords = listOf("upi refund", "refund", "timeline", "instant", "bank", "wallet", "24 hours")
        ),
        HelpFaqItem(
            id = "faq_banarasi_saree_returns",
            topic = "Sarees & Returns",
            question = "What is the 7-day return & colour exchange policy for Banarasi Silk Sarees?",
            answer = "Banarasi Silk Sarees and Royal Wedding Collection garments include a free 7-day return or colour/shade exchange. Please ensure the Varanasi Silk-Mark authenticity tag is intact, the saree is unworn, and the included 0.8m unstitched brocade blouse piece remains uncut.",
            keywords = listOf("saree blouse piece", "banarasi", "silk", "blouse", "0.8m", "return", "exchange", "colour")
        ),
        HelpFaqItem(
            id = "faq_bengaluru_pin_delivery",
            topic = "Orders & Delivery",
            question = "How do I update my Bengaluru delivery PIN code (560041) or reschedule a delivery slot?",
            answer = "Tap your Bengaluru PIN pill (e.g., 560041 Jayanagar, 560038 Indiranagar, 560034 Koramangala) from Home or Profile to update delivery availability before dispatch. For an Out for Delivery order like #SLK12345, open Order Tracking to message rider Rajesh K. or request an evening slot (6 PM – 9 PM) with your 4-digit OTP.",
            keywords = listOf("560041", "bengaluru", "pin", "reschedule", "delivery", "slot", "otp", "track")
        )
    )

    val initialSupportTickets: List<SupportTicket> = listOf(
        SupportTicket(
            id = "TKT-4812",
            topic = "Order Delivery & PIN Code",
            orderNumber = "#SLK12344",
            subject = "Evening delivery preference for PIN 560041",
            message = "Requested contactless drop at Jayanagar 4th Block security gate if delivered before 6 PM.",
            preferredChannel = "WhatsApp",
            createdAt = "08 Dec, 04:20 PM",
            status = "In Review"
        )
    )
}
