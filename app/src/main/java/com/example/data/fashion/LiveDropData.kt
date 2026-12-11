package com.example.data.fashion

import com.example.data.model.Product

data class LiveDropChatMessage(
    val id: String,
    val author: String,
    val cityTag: String,
    val text: String,
    val isHost: Boolean = false
)

data class LiveDropFeaturedProduct(
    val productSlug: String,
    val dropTag: String,
    val flashPriceInr: Int,
    val stockRemaining: Int,
    val stockTotal: Int
)

data class LiveDropRoom(
    val id: String,
    val title: String,
    val hostName: String,
    val hostHandle: String,
    val hostSpecialty: String,
    val viewerCount: Int,
    val couponCode: String,
    val accentHex: Long,
    val featuredProduct: LiveDropFeaturedProduct,
    val lineupSlugs: List<String>,
    val initialChat: List<LiveDropChatMessage>
)

object LiveDropData {

    fun buildLiveRooms(catalog: List<Product>): List<LiveDropRoom> {
        val sneaker = catalog.firstOrNull { it.slug.contains("nike") || it.category.contains("Footwear", true) }
            ?: catalog.first()
        val wedding = catalog.firstOrNull { it.title.contains("Saree", true) || it.title.contains("Kurta", true) || it.category.contains("Wedding", true) }
            ?: catalog.getOrElse(1) { catalog.first() }
        val audio = catalog.firstOrNull { it.slug.contains("boat") || it.category.contains("Electronics", true) || it.category.contains("Watches", true) }
            ?: catalog.getOrElse(2) { catalog.first() }

        return listOf(
            LiveDropRoom(
                id = "room_blr_streetwear",
                title = "Bengaluru Streetwear & Sneaker Drop",
                hostName = "Rohan Hegde",
                hostHandle = "@rohanstylesblr",
                hostSpecialty = "Indiranagar Sneaker Curator",
                viewerCount = 1428,
                couponCode = "SLICKO10",
                accentHex = 0xFF0F6B4E,
                featuredProduct = LiveDropFeaturedProduct(
                    productSlug = sneaker.slug,
                    dropTag = "LIVE FLASH -₹400",
                    flashPriceInr = (sneaker.priceInr - 400).coerceAtLeast(799),
                    stockRemaining = 9,
                    stockTotal = 40
                ),
                lineupSlugs = catalog.filter { it.slug != sneaker.slug }.take(4).map { it.slug },
                initialChat = listOf(
                    LiveDropChatMessage("m1", "Rohan Hegde", "HOST", "Welcome Bengaluru! Limited sizes just unlocked from Jayanagar hub — ships in 60 mins!", isHost = true),
                    LiveDropChatMessage("m2", "Nikhil", "Koramangala", "Does UK 9 fit true to size on this pair?"),
                    LiveDropChatMessage("m3", "Ananya", "Jayanagar", "Just grabbed mine! Smart Wallet cashback applied too 🔥"),
                    LiveDropChatMessage("m4", "Karthik", "Whitefield", "Show the heel cushioning close-up please!")
                )
            ),
            LiveDropRoom(
                id = "room_royal_wedding",
                title = "Royal Banarasi & Wedding Trunk Show",
                hostName = "Meera Kulkarni",
                hostHandle = "@meeracouture",
                hostSpecialty = "Handloom & Silk Mark Stylist",
                viewerCount = 2190,
                couponCode = "WEDDING15",
                accentHex = 0xFF8B1E3F,
                featuredProduct = LiveDropFeaturedProduct(
                    productSlug = wedding.slug,
                    dropTag = "SILK MARK DROP",
                    flashPriceInr = (wedding.priceInr - 500).coerceAtLeast(999),
                    stockRemaining = 6,
                    stockTotal = 25
                ),
                lineupSlugs = catalog.filter { it.slug != wedding.slug }.drop(2).take(4).map { it.slug },
                initialChat = listOf(
                    LiveDropChatMessage("w1", "Meera Kulkarni", "HOST", "Namaskara everyone! Every saree in tonight's trunk show carries Silk Mark certification.", isHost = true),
                    LiveDropChatMessage("w2", "Divya", "Malleshwaram", "Love the zari border drape! Is +₹49 festive gift wrap available?"),
                    LiveDropChatMessage("w3", "Sneha", "Indiranagar", "Ordered for my sister's sangeet — trying via 60-Min Trial Bag!")
                )
            ),
            LiveDropRoom(
                id = "room_tech_unbox",
                title = "Audio, Watches & Tech Unbox Live",
                hostName = "Vikram Nair",
                hostHandle = "@vikramunboxes",
                hostSpecialty = "Bengaluru Tech Reviewer",
                viewerCount = 984,
                couponCode = "WATCH45",
                accentHex = 0xFF3B261D,
                featuredProduct = LiveDropFeaturedProduct(
                    productSlug = audio.slug,
                    dropTag = "UNBOX STEAL",
                    flashPriceInr = (audio.priceInr - 250).coerceAtLeast(699),
                    stockRemaining = 14,
                    stockTotal = 50
                ),
                lineupSlugs = catalog.filter { it.slug != audio.slug }.drop(4).take(4).map { it.slug },
                initialChat = listOf(
                    LiveDropChatMessage("t1", "Vikram Nair", "HOST", "Live ANC mic test right now — zero background traffic noise!", isHost = true),
                    LiveDropChatMessage("t2", "Riya", "HSR Layout", "Open-Box OTP verification on delivery is so reassuring 🙌"),
                    LiveDropChatMessage("t3", "Siddharth", "JP Nagar", "Stacking HDFC 10% instant discount on this drop!")
                )
            )
        )
    }
}
