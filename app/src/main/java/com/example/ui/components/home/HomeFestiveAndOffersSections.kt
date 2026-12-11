package com.example.ui.components.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.DataSaverOn
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.catalog.SlickoCatalogData
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoBrandMark
import com.example.ui.components.SlickoGlassPill
import com.example.ui.components.SlickoLivePulseDot
import com.example.ui.components.slickoTactileClickable
import com.example.ui.theme.AntiqueGoldLuminous
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.RoyalGarnet
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoEspresso
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle

private data class CategoryOfferCardModel(
    val id: String,
    val badge: String,
    val title: String,
    val subtitle: String,
    val ctaLabel: String,
    val searchCategory: String,
    val startColor: Color,
    val endColor: Color,
    val icon: ImageVector
)

@Composable
fun PromotionalOffersAndCashbackSection(
    onOpenCategory: (String) -> Unit,
    onOpenWallet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    val eligibleCategories = listOf(
        "Men's Clothing",
        "Women's Clothing",
        "Kids' Clothing",
        "Watches",
        "Perfumes"
    )
    val categoryDeals = listOf(
        CategoryOfferCardModel(
            id = "watches_perfumes",
            badge = "UP TO 45% OFF",
            title = "Watches & Perfumes",
            subtitle = "Titan chronographs & Royal Oud EDP • Extra code WATCH45",
            ctaLabel = "Shop Spotlight",
            searchCategory = "Watches",
            startColor = Color(0xFF3B261D),
            endColor = Color(0xFF78350F),
            icon = Icons.Filled.Watch
        ),
        CategoryOfferCardModel(
            id = "clothing_deals",
            badge = "FLAT 40% + ₹100 CB",
            title = "Men, Women & Kids",
            subtitle = "Banarasi sarees, festive kurtas & organic kids wear",
            ctaLabel = "Explore Apparel",
            searchCategory = "Fashion",
            startColor = Color(0xFF0F6B4E),
            endColor = Color(0xFF064E3B),
            icon = Icons.Filled.Checkroom
        ),
        CategoryOfferCardModel(
            id = "jeans_tees_combo",
            badge = "COMBO OFFER",
            title = "Branded Jeans & Tees",
            subtitle = "Levi's 511 Denim + U.S. Polo Supima Tee from ₹1,999",
            ctaLabel = "Grab Combo",
            searchCategory = "Fashion",
            startColor = Color(0xFF1E3A5F),
            endColor = Color(0xFF0F172A),
            icon = Icons.Filled.LocalOffer
        )
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Cashback & Category Offers",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Instant Smart Wallet credits on every eligible ₹500+ order",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Tiered Order Cashback Banner: Shop for ₹500 and get ₹100 cashback (Refined minimal chrome)
        Card(
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, AntiqueGoldLuminous.copy(alpha = 0.35f)),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .testTag("cashback_500_get_100_banner")
                .slickoTactileClickable(pressedScale = 0.97f) { onOpenWallet() }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF0C4231), Color(0xFF135C45), Color(0xFF1F473A))
                        )
                    )
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SMART WALLET REWARD",
                            color = AntiqueGoldLuminous,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp,
                                fontSize = 10.sp
                            )
                        )
                        Text(
                            text = "₹100 INSTANT",
                            color = Color.White.copy(alpha = 0.85f),
                            style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        )
                    }

                    Text(
                        text = "Shop for ₹500 and get ₹100 cashback on each eligible order",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 25.sp
                        ),
                        color = Color.White
                    )

                    Text(
                        text = eligibleCategories.joinToString("  •  "),
                        color = Color.White.copy(alpha = 0.78f),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Auto-credited after delivery",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "View Wallet",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = AntiqueGoldLuminous
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = AntiqueGoldLuminous,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // Category Discount Cards Horizontal Carousel
        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(categoryDeals, key = { it.id }) { deal ->
                Card(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, ext.border),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    modifier = Modifier
                        .width(242.dp)
                        .testTag("promo_card_${deal.id}")
                        .slickoTactileClickable(pressedScale = 0.97f) { onOpenCategory(deal.searchCategory) }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(deal.startColor, deal.endColor)))
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = deal.badge,
                                    color = AntiqueGoldLuminous,
                                    style = TabularNumericStyle.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.8.sp
                                    )
                                )
                                Icon(
                                    imageVector = deal.icon,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = deal.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = deal.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.82f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = deal.ctaLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChristmasAndCollectionsShowcase(
    countdownText: String,
    onOpenWeddingCollection: () -> Unit,
    onOpenFestiveCollection: () -> Unit,
    onOpenChristmasSale: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "SIGNATURE EDITS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.4.sp,
                        fontSize = 10.sp
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Royal Bridal & Festive Live",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        letterSpacing = (-0.4).sp
                    )
                )
            }
            SlickoGlassPill(
                strong = true,
                accentTint = Color(0xCC6B141A),
                elevation = 2.dp,
                modifier = Modifier.testTag("christmas_header_countdown_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    SlickoLivePulseDot(color = AntiqueGoldLuminous, dotSize = 6.dp)
                    Text(
                        text = countdownText,
                        color = Color.White,
                        style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // Asymmetric Luxury Bento Grid: Tall Editorial Bridal Pillar (left) + Stacked Christmas Live & Festive Edit (right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(308.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left Tall Editorial Pillar — Royal Wedding Collection
            Card(
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.2.dp, AntiqueGoldLuminous.copy(alpha = 0.65f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .weight(1.06f)
                    .fillMaxSize()
                    .testTag("wedding_collection_card")
                    .slickoTactileClickable(pressedScale = 0.97f) { onOpenWeddingCollection() }
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = SlickoCatalogData.WEDDING_BG_URL,
                        placeholder = painterResource(id = SlickoCatalogData.heroBannerDrawable),
                        error = painterResource(id = SlickoCatalogData.heroBannerDrawable),
                        contentDescription = "Royal Wedding Collection Offers",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color(0xFF6B141A).copy(alpha = 0.25f),
                                    0.48f to Color(0xFF4A0C12).copy(alpha = 0.68f),
                                    1.0f to Color(0xFF12080C).copy(alpha = 0.96f)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "ROYAL BRIDAL",
                            color = AntiqueGoldLuminous,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.3.sp,
                                fontSize = 9.sp
                            )
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Wedding\nCollection",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    lineHeight = 26.sp,
                                    letterSpacing = (-0.4).sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "Banarasi Silk Sarees & Zari Kurtas",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.84f),
                                maxLines = 2
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "From ₹2,299",
                                    style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                    color = AntiqueGoldLuminous
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = AntiqueGoldLuminous,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Right Stacked Bento Column — Christmas Live Sale (Top) + Festive Collection (Bottom)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top Bento Tile — Christmas Live Sale
                Card(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, SlickoEmerald.copy(alpha = 0.45f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.12f)
                        .testTag("christmas_live_sale_banner")
                        .slickoTactileClickable(pressedScale = 0.97f) { onOpenChristmasSale() }
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = SlickoCatalogData.CHRISTMAS_BG_URL,
                            placeholder = painterResource(id = SlickoCatalogData.heroBannerDrawable),
                            error = painterResource(id = SlickoCatalogData.heroBannerDrawable),
                            contentDescription = "Christmas Special Live Sale",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color(0xFF0E442F).copy(alpha = 0.42f),
                                        0.55f to Color(0xFF6B141A).copy(alpha = 0.78f),
                                        1.0f to Color(0xFF14090D).copy(alpha = 0.94f)
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                SlickoLivePulseDot(color = AntiqueGoldLuminous, dotSize = 5.dp)
                                Text(
                                    text = "LIVE SALE",
                                    color = AntiqueGoldLuminous,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.sp,
                                        fontSize = 9.sp
                                    )
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "Christmas Special",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = PlayfairDisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        lineHeight = 20.sp
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = "Up to 55% OFF • Gifts & Watches",
                                    style = TabularNumericStyle.copy(fontSize = 10.sp),
                                    color = Color(0xFFFDE68A),
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }

                // Bottom Bento Tile — Festive Lights Collection
                Card(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.42f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.88f)
                        .testTag("festive_collection_card")
                        .slickoTactileClickable(pressedScale = 0.97f) { onOpenFestiveCollection() }
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = SlickoCatalogData.FESTIVE_BG_URL,
                            placeholder = painterResource(id = SlickoCatalogData.lifestyleDrawable),
                            error = painterResource(id = SlickoCatalogData.lifestyleDrawable),
                            contentDescription = "Limited-Period Festive Deals",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color(0xFF78350F).copy(alpha = 0.28f),
                                        0.55f to Color(0xFF78350F).copy(alpha = 0.72f),
                                        1.0f to Color(0xFF2B1104).copy(alpha = 0.95f)
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "FESTIVE LIGHTS",
                                color = Color(0xFFFEF3C7),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp,
                                    fontSize = 9.sp
                                )
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Festive Edit",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = PlayfairDisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = "+₹100 CB • From ₹799",
                                    style = TabularNumericStyle.copy(fontSize = 10.sp),
                                    color = Color(0xFFFEF3C7),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeNavigationDrawerSheet(
    userName: String,
    ordersCount: Int,
    wishlistCount: Int,
    unreadNotificationCount: Int = 0,
    walletBalanceInr: Int,
    onOpenOrders: () -> Unit,
    onOpenWishlist: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenHelpCentre: () -> Unit,
    onOpenSmartWallet: () -> Unit,
    isLiteMode: Boolean = false,
    onToggleLiteMode: (Boolean) -> Unit = {},
    onOpenGiftMode: () -> Unit = {},
    onOpenWardrobe: () -> Unit = {},
    onOpenSharedLook: () -> Unit = {},
    onOpenSnapToShop: () -> Unit = {},
    onOpenTrialBag: () -> Unit = {},
    onOpenLiveDrops: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ext.glassSurfaceStrong
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SlickoBrandMark(showTagline = true)
                SemanticStatusPill(
                    text = userName.trim().ifBlank { "Member" },
                    tone = PillTone.EMERALD
                )
            }

            HorizontalDivider(color = ext.border)

            DrawerMenuRow(
                icon = Icons.Filled.ReceiptLong,
                title = "My Orders",
                subtitle = "$ordersCount orders • Track, exchange or reorder",
                badgeText = "$ordersCount",
                testTagValue = "drawer_my_orders",
                onClick = {
                    onDismiss()
                    onOpenOrders()
                }
            )
            DrawerMenuRow(
                icon = Icons.Filled.Favorite,
                title = "Wishlist",
                subtitle = "$wishlistCount saved products & style boards",
                badgeText = "$wishlistCount",
                testTagValue = "drawer_wishlist",
                onClick = {
                    onDismiss()
                    onOpenWishlist()
                }
            )
            DrawerMenuRow(
                icon = Icons.Filled.Notifications,
                title = "Notifications",
                subtitle = if (unreadNotificationCount > 0) "$unreadNotificationCount unread cashback, sale & delivery alerts" else "Order alerts, ₹100 cashback & Christmas live drops",
                badgeText = if (unreadNotificationCount > 0) "$unreadNotificationCount New" else "0 New",
                badgeTone = if (unreadNotificationCount > 0) PillTone.EMERALD else PillTone.SKY,
                testTagValue = "drawer_notifications",
                onClick = {
                    onDismiss()
                    onOpenNotifications()
                }
            )
            DrawerMenuRow(
                icon = Icons.Filled.SupportAgent,
                title = "Help Centre",
                subtitle = "24x7 Bengaluru support, returns & instant callback",
                badgeText = "24x7",
                testTagValue = "drawer_help_centre",
                onClick = {
                    onDismiss()
                    onOpenHelpCentre()
                }
            )
            DrawerMenuRow(
                icon = Icons.Filled.CardGiftcard,
                title = "Slicko Gift Mode",
                subtitle = "Curate gifts by recipient, occasion & ₹ budget (+₹49 wrap)",
                badgeText = "NEW",
                badgeTone = PillTone.AMBER,
                testTagValue = "drawer_gift_mode",
                onClick = {
                    onDismiss()
                    onOpenGiftMode()
                }
            )
            DrawerMenuRow(
                icon = Icons.Filled.Checkroom,
                title = "My Virtual Wardrobe",
                subtitle = "Style your delivered outfits with 1-tap matching picks",
                badgeText = "STYLE",
                badgeTone = PillTone.EMERALD,
                testTagValue = "drawer_virtual_wardrobe",
                onClick = {
                    onDismiss()
                    onOpenWardrobe()
                }
            )
            DrawerMenuRow(
                icon = Icons.Filled.HowToVote,
                title = "Friends' Outfit Poll",
                subtitle = "Share looks on WhatsApp & let friends vote Love It / Skip",
                badgeText = "SOCIAL",
                badgeTone = PillTone.SKY,
                testTagValue = "drawer_shared_look",
                onClick = {
                    onDismiss()
                    onOpenSharedLook()
                }
            )
            DrawerMenuRow(
                icon = Icons.Filled.CameraAlt,
                title = "Snap-to-Shop Visual Search",
                subtitle = "Pick any outfit photo • Gemini Vision finds matches",
                badgeText = "AI",
                badgeTone = PillTone.EMERALD,
                testTagValue = "drawer_snap_to_shop",
                onClick = {
                    onDismiss()
                    onOpenSnapToShop()
                }
            )
            DrawerMenuRow(
                icon = Icons.Filled.ShoppingBag,
                title = "60-Min Try Before You Buy",
                subtitle = "Try 3 outfits at your Bengaluru doorstep • ₹199 deposit",
                badgeText = "BLR",
                badgeTone = PillTone.AMBER,
                testTagValue = "drawer_trial_bag",
                onClick = {
                    onDismiss()
                    onOpenTrialBag()
                }
            )
            DrawerMenuRow(
                icon = Icons.Filled.LiveTv,
                title = "Live Shopping Drops Room",
                subtitle = "Watch Bengaluru hosts & grab limited flash deals",
                badgeText = "LIVE",
                badgeTone = PillTone.ROSE,
                testTagValue = "drawer_live_drops",
                onClick = {
                    onDismiss()
                    onOpenLiveDrops()
                }
            )

            // Data-Saver Lite Mode Toggle
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, if (isLiteMode) SlickoEmerald else ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DataSaverOn,
                            contentDescription = "Lite Mode",
                            tint = SlickoEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "Data-Saver Lite Mode",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = if (isLiteMode) "Low-bandwidth images & reduced motion ON" else "Save mobile data on 3G/4G connections",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Switch(
                        checked = isLiteMode,
                        onCheckedChange = onToggleLiteMode,
                        colors = SwitchDefaults.colors(checkedTrackColor = SlickoEmerald),
                        modifier = Modifier.testTag("drawer_lite_mode_switch")
                    )
                }
            }

            HorizontalDivider(color = ext.border)

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ext.emeraldBg,
                border = BorderStroke(1.dp, SlickoEmerald.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("drawer_smart_wallet")
                    .clickable {
                        onDismiss()
                        onOpenSmartWallet()
                    }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(SlickoEmerald),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccountBalanceWallet,
                                contentDescription = "Smart Wallet",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Slicko Smart Wallet Hub",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = ext.emeraldFg
                            )
                            Text(
                                text = "Balance ${formatInr(walletBalanceInr)} • UPI, Pay Later & Scratch Cards",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.emeraldFg.copy(alpha = 0.85f)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = ext.emeraldFg
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeText: String,
    testTagValue: String,
    badgeTone: PillTone = PillTone.SKY,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTagValue)
            .slickoTactileClickable(pressedScale = 0.97f) { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SemanticStatusPill(badgeText, badgeTone)
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
