package com.example.data.i18n

import androidx.compose.runtime.compositionLocalOf

enum class AppLanguage(val code: String, val pillLabel: String, val nativeName: String) {
    EN("en", "EN", "English"),
    KN("kn", "ಕನ್ನಡ", "ಕನ್ನಡ"),
    HI("hi", "हिं", "हिन्दी");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}

data class SlickoStrings(
    val tabHome: String,
    val tabCategories: String,
    val tabCart: String,
    val tabOrders: String,
    val tabProfile: String,
    val searchPlaceholder: String,
    val buyNow: String,
    val addToCart: String,
    val smartWallet: String,
    val trackOrder: String,
    val findMyFitScore: String,
    val giftMode: String,
    val virtualWardrobe: String,
    val shareForVotes: String,
    val notifyWhenBack: String,
    val shopByOccasion: String,
    val liteModeLabel: String,
    val verifiedFestiveDeal: String,
    val completeTheLook: String
)

object SlickoI18n {
    private val english = SlickoStrings(
        tabHome = "Home",
        tabCategories = "Categories",
        tabCart = "Cart",
        tabOrders = "Orders",
        tabProfile = "Profile",
        searchPlaceholder = "Search Banarasi sarees, watches, Nike...",
        buyNow = "Buy Now",
        addToCart = "Add to Cart",
        smartWallet = "Smart Wallet",
        trackOrder = "Track Order",
        findMyFitScore = "Find My Fit Score",
        giftMode = "Gift Mode",
        virtualWardrobe = "My Wardrobe",
        shareForVotes = "Share for Votes on WhatsApp",
        notifyWhenBack = "Notify Me When Back",
        shopByOccasion = "Shop by Occasion",
        liteModeLabel = "Lite Mode",
        verifiedFestiveDeal = "Verified Festive Deal • Lowest price in 30 days",
        completeTheLook = "Complete the Look • Save ₹350"
    )

    private val kannada = SlickoStrings(
        tabHome = "ಮುಖಪುಟ",
        tabCategories = "ವರ್ಗಗಳು",
        tabCart = "ಕಾರ್ಟ್",
        tabOrders = "ಆರ್ಡರ್‌ಗಳು",
        tabProfile = "ಪ್ರೊಫೈಲ್",
        searchPlaceholder = "ಬನಾರಸಿ ಸೀರೆ, ವಾಚ್, ಶೂ ಹುಡುಕಿ...",
        buyNow = "ಈಗಲೇ ಖರೀದಿಸಿ",
        addToCart = "ಕಾರ್ಟ್‌ಗೆ ಸೇರಿಸಿ",
        smartWallet = "ಸ್ಮಾರ್ಟ್ ವಾಲೆಟ್",
        trackOrder = "ಆರ್ಡರ್ ಟ್ರ್ಯಾಕ್",
        findMyFitScore = "ನನ್ನ ಫಿಟ್ ಸ್ಕೋರ್",
        giftMode = "ಗಿಫ್ಟ್ ಮೋಡ್",
        virtualWardrobe = "ನನ್ನ ವಾರ್ಡ್‌ರೋಬ್",
        shareForVotes = "ವಾಟ್ಸಾಪ್‌ನಲ್ಲಿ ವೋಟ್ ಕೇಳಿ",
        notifyWhenBack = "ಸ್ಟಾಕ್ ಬಂದಾಗ ತಿಳಿಸಿ",
        shopByOccasion = "ಸಂದರ್ಭಕ್ಕೆ ತಕ್ಕ ಶಾಪಿಂಗ್",
        liteModeLabel = "ಲೈಟ್ ಮೋಡ್",
        verifiedFestiveDeal = "ದೃಢೀಕೃತ ಹಬ್ಬದ ಡೀಲ್ • 30 ದಿನಗಳಲ್ಲಿ ಕಡಿಮೆ ಬೆಲೆ",
        completeTheLook = "ಪೂರ್ಣ ಲುಕ್ • ₹350 ಉಳಿಸಿ"
    )

    private val hindi = SlickoStrings(
        tabHome = "होम",
        tabCategories = "श्रेणियाँ",
        tabCart = "कार्ट",
        tabOrders = "ऑर्डर",
        tabProfile = "प्रोफ़ाइल",
        searchPlaceholder = "बनारसी साड़ी, घड़ी, जूते खोजें...",
        buyNow = "अभी खरीदें",
        addToCart = "कार्ट में जोड़ें",
        smartWallet = "स्मार्ट वॉलेट",
        trackOrder = "ऑर्डर ट्रैक करें",
        findMyFitScore = "मेरा फ़िट स्कोर",
        giftMode = "गिफ्ट मोड",
        virtualWardrobe = "मेरा वॉर्डरोब",
        shareForVotes = "WhatsApp पर वोट लें",
        notifyWhenBack = "स्टॉक आने पर बताएं",
        shopByOccasion = "अवसर के अनुसार शॉपिंग",
        liteModeLabel = "लाइट मोड",
        verifiedFestiveDeal = "वेरिफ़ाइड फेस्टिव डील • 30 दिनों की सबसे कम कीमत",
        completeTheLook = "कम्प्लीट लुक • ₹350 बचाएं"
    )

    fun stringsFor(language: AppLanguage): SlickoStrings = when (language) {
        AppLanguage.EN -> english
        AppLanguage.KN -> kannada
        AppLanguage.HI -> hindi
    }

    fun categoryLabel(category: String, language: AppLanguage): String {
        if (language == AppLanguage.EN) return category
        return when (language) {
            AppLanguage.KN -> when {
                category.contains("Fashion", true) -> "ಫ್ಯಾಷನ್"
                category.contains("Watch", true) -> "ವಾಚ್‌ಗಳು"
                category.contains("Footwear", true) -> "ಪಾದರಕ್ಷೆ"
                category.contains("Wedding", true) || category.contains("Saree", true) -> "ಮದುವೆ & ಸೀರೆ"
                category.contains("Kids", true) -> "ಮಕ್ಕಳ ಉಡುಪು"
                category.contains("Beauty", true) -> "ಸೌಂದರ್ಯ"
                category.contains("Home", true) -> "ಮನೆ ಅಲಂಕಾರ"
                category.contains("Electronic", true) || category.contains("Audio", true) -> "ಎಲೆಕ್ಟ್ರಾನಿಕ್ಸ್"
                else -> category
            }
            AppLanguage.HI -> when {
                category.contains("Fashion", true) -> "फ़ैशन"
                category.contains("Watch", true) -> "घड़ियाँ"
                category.contains("Footwear", true) -> "फ़ुटवियर"
                category.contains("Wedding", true) || category.contains("Saree", true) -> "शादी और साड़ी"
                category.contains("Kids", true) -> "किड्स वियर"
                category.contains("Beauty", true) -> "ब्यूटी"
                category.contains("Home", true) -> "होम डेकोर"
                category.contains("Electronic", true) || category.contains("Audio", true) -> "इलेक्ट्रॉनिक्स"
                else -> category
            }
            AppLanguage.EN -> category
        }
    }
}

val LocalSlickoLanguage = compositionLocalOf { AppLanguage.EN }
val LocalSlickoStrings = compositionLocalOf { SlickoI18n.stringsFor(AppLanguage.EN) }
val LocalLiteMode = compositionLocalOf { false }
