package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Translate
import coil.compose.AsyncImage
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.SlickoCatalogData
import com.example.data.fashion.ShopOccasion
import com.example.data.fashion.SlickoFashionData
import com.example.data.geo.GeoPoint
import com.example.data.i18n.AppLanguage
import com.example.data.i18n.LocalLiteMode
import com.example.data.i18n.LocalSlickoStrings
import com.example.data.i18n.SlickoI18n
import com.example.data.model.OrderStatus
import com.example.data.model.Product
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.PinSelectorBottomSheet
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoBrandMark
import com.example.ui.components.SlickoElevatedCard
import com.example.ui.components.SlickoGlassPill
import com.example.ui.components.SlickoGlassSurface
import com.example.ui.components.SlickoLivePulseDot
import com.example.ui.components.SlickoProductCard
import com.example.ui.components.slickoTactileClickable
import com.example.ui.components.home.ChristmasAndCollectionsShowcase
import com.example.ui.components.home.CompleteYourStyleSection
import com.example.ui.components.home.DailyCoinStreakCard
import com.example.ui.components.home.FloatingDealTimerPill
import com.example.ui.components.home.HomeNavigationDrawerSheet
import com.example.ui.components.home.MiniFlashDealsSheet
import com.example.ui.components.home.ParallaxHeroCarousel
import com.example.ui.components.home.PromotionalOffersAndCashbackSection
import com.example.ui.components.home.RecentlyViewedShelf
import com.example.ui.components.home.ShoppableReelsStrip
import com.example.ui.components.home.StoryDropRings
import com.example.ui.components.home.UpcomingDropsSection
import com.example.ui.components.shared.OfflineSyncBanner
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.EditorialTitleStyle
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.viewmodel.SlickoUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    uiState: SlickoUiState,
    onOpenSearch: () -> Unit,
    onOpenWishlist: () -> Unit,
    onOpenCart: () -> Unit = {},
    onOpenAiCopilot: () -> Unit = {},
    onOpenCategorySearch: (String) -> Unit,
    onOpenUnder999Search: () -> Unit,
    onOpenBrandSearch: (String) -> Unit,
    onVoiceQuerySubmitted: (String) -> Unit,
    onOpenProduct: (String) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onQuickAddToCart: (Product) -> Unit,
    onQuickAddVariantToCart: (Product, String, String) -> Unit = { p, _, _ -> onQuickAddToCart(p) },
    onToggleUpcomingDropAlert: (dropId: String, title: String) -> Unit = { _, _ -> },
    onSelectPin: (pin: String, city: String) -> Unit,
    onToggleExpress60Min: (Boolean) -> Unit = {},
    onCheckInDailyStreak: () -> Unit = {},
    onConvertCoins: () -> Unit = {},
    onOpenOrderTracking: (String) -> Unit = {},
    onSyncOfflineQueue: () -> Unit = {},
    onOpenOrders: () -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    onOpenHelpCentre: () -> Unit = {},
    onOpenSmartWallet: () -> Unit = {},
    onSavePinnedLocation: (pinCode: String, areaName: String, coords: GeoPoint, landmark: String) -> Unit = { pin, _, _, _ ->
        onSelectPin(pin, "Bengaluru")
    },
    onSelectLanguage: (AppLanguage) -> Unit = {},
    onToggleLiteMode: (Boolean) -> Unit = {},
    onSelectOccasion: (ShopOccasion) -> Unit = {},
    onOpenGiftMode: () -> Unit = {},
    onOpenWardrobe: () -> Unit = {},
    onOpenSharedLook: () -> Unit = {},
    onOpenSnapToShop: () -> Unit = {},
    onOpenTrialBag: () -> Unit = {},
    onOpenLiveDrops: () -> Unit = {},
    onOpenProfile: () -> Unit = {}
) {
    val ext = SlickoThemeTokens.extended
    val i18n = LocalSlickoStrings.current
    val isLiteMode = LocalLiteMode.current
    val haptics = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    var showPinSheet by remember { mutableStateOf(false) }
    var showFlashDealsSheet by remember { mutableStateOf(false) }
    var showNavDrawer by remember { mutableStateOf(false) }

    val deliveryPromise = remember(uiState.selectedPinCode, uiState.pinnedCoords) {
        com.example.data.geo.SlickoGeoEngine.resolveDeliveryPromise(uiState.selectedPinCode, uiState.pinnedCoords)
    }

    val countdownText = remember(uiState.dealsCountdownSeconds) {
        val total = uiState.dealsCountdownSeconds.coerceAtLeast(0)
        val hrs = total / 3600
        val mins = (total % 3600) / 60
        val secs = total % 60
        String.format("%02d:%02d:%02d", hrs, mins, secs)
    }

    val isHeaderScrolled by remember {
        derivedStateOf { listState.firstVisibleItemIndex >= 1 }
    }

    val showFloatingDealPill by remember {
        derivedStateOf { listState.firstVisibleItemIndex >= 5 }
    }

    val displayProducts = remember(uiState.products, uiState.express60MinEnabled) {
        if (uiState.express60MinEnabled) {
            uiState.products.filter { it.isDealOfTheDay || it.priceInr <= 3500 }.ifEmpty { uiState.products }
        } else {
            uiState.products
        }
    }

    val dealsOfTheDay = remember(displayProducts) {
        displayProducts.filter { it.isDealOfTheDay }.ifEmpty { displayProducts.take(4) }
    }

    val recentlyViewedProducts = remember(uiState.recentlyViewedSlugs, uiState.products) {
        uiState.recentlyViewedSlugs.mapNotNull { slug -> uiState.productBySlug(slug) }
    }

    val activeOrder = remember(uiState.orders) {
        uiState.orders.firstOrNull {
            it.status == OrderStatus.OUT_FOR_DELIVERY || it.status == OrderStatus.SHIPPED || it.status == OrderStatus.PROCESSING
        }
    }

    val productRows = remember(displayProducts) { displayProducts.chunked(2) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .drawBehind {
                if (!isLiteMode) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(ext.velvetAuraTop, Color.Transparent),
                            center = Offset(size.width * 0.14f, 110f),
                            radius = size.width * 0.65f
                        ),
                        radius = size.width * 0.65f,
                        center = Offset(size.width * 0.14f, 110f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(ext.velvetAuraBottom, Color.Transparent),
                            center = Offset(size.width * 0.90f, 150f),
                            radius = size.width * 0.55f
                        ),
                        radius = size.width * 0.55f,
                        center = Offset(size.width * 0.90f, 150f)
                    )
                }
            }
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 1. Minimal-Chrome Flagship Header + Editorial Greeting + Slim Location/Locale Bar + Elevated Search + Quick-Commerce Bento Dock
            item {
                val displayFirstName = uiState.userProfile.firstName
                val timeGreeting = remember {
                    when (java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)) {
                        in 5..11 -> "Good morning"
                        in 12..16 -> "Good afternoon"
                        in 17..21 -> "Good evening"
                        else -> "Welcome back"
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Top Row: Transparent SLICKO Logo + strictly 3 clean controls (Menu, Wallet, Wishlist)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    showNavDrawer = true
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(48.dp)
                                    .testTag("home_hamburger_menu_button")
                            ) {
                                if (uiState.unreadNotificationCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.testTag("home_menu_unread_badge")
                                            ) {
                                                Text(
                                                    text = uiState.unreadNotificationCount.toString(),
                                                    style = TabularNumericStyle.copy(fontSize = 9.sp)
                                                )
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Menu,
                                            contentDescription = "Open menu drawer (${uiState.unreadNotificationCount} unread alerts)",
                                            tint = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Menu,
                                        contentDescription = "Open menu drawer",
                                        tint = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                            SlickoBrandMark(showTagline = true)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // Compact quiet Smart Wallet trigger (tabular balance, zero heavy chrome)
                            Row(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (ext.isDark) ext.goldContainer.copy(alpha = 0.45f) else ext.goldContainer.copy(alpha = 0.65f))
                                    .testTag("home_smart_wallet_pill")
                                    .slickoTactileClickable(pressedScale = 0.97f) { onOpenSmartWallet() }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccountBalanceWallet,
                                    contentDescription = "Slicko Smart Wallet",
                                    tint = ext.goldAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = formatInr(uiState.slickoCashBalanceInr),
                                    style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            IconButton(
                                onClick = onOpenWishlist,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_wishlist_button")
                            ) {
                                if (uiState.wishlistSlugs.isNotEmpty()) {
                                    BadgedBox(
                                        badge = {
                                            Badge(containerColor = ext.roseFg, contentColor = Color.White) {
                                                Text(uiState.wishlistSlugs.size.toString(), fontSize = 9.sp)
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.FavoriteBorder,
                                            contentDescription = "Wishlist",
                                            tint = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.FavoriteBorder,
                                        contentDescription = "Wishlist",
                                        tint = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }
                    }

                    // Quiet Editorial Greeting + Unified Location & Locale Strip (zero stacked boxes)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .testTag("home_personalized_greeting_card")
                                    .clickable { onOpenProfile() },
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "$timeGreeting, $displayFirstName",
                                    style = EditorialTitleStyle.copy(fontSize = 21.sp, lineHeight = 26.sp),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .testTag("home_pin_selector")
                                        .clickable { showPinSheet = true }
                                        .padding(vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = "Delivery Location",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "${uiState.selectedAddress.locality}, ${uiState.selectedCity} - ${uiState.selectedPinCode}",
                                        style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ExpandMore,
                                        contentDescription = "Change PIN code",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }

                            // Quiet Gift Mode inline action
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .testTag("home_gift_mode_pill")
                                    .slickoTactileClickable(pressedScale = 0.96f) { onOpenGiftMode() }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CardGiftcard,
                                    contentDescription = "Gift Mode",
                                    tint = ext.goldAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = i18n.giftMode,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        // Quiet Typographic Language Strip (EN · ಕನ್ನಡ · हिं) — zero boxy pill frame
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_language_switcher"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Translate,
                                    contentDescription = "Language",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(13.dp)
                                )
                                AppLanguage.entries.forEachIndexed { idx, lang ->
                                    val selected = uiState.appLanguage == lang
                                    Text(
                                        text = lang.pillLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                            fontSize = 11.sp
                                        ),
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                                                else Color.Transparent
                                            )
                                            .testTag("lang_pill_${lang.code}")
                                            .clickable {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSelectLanguage(lang)
                                            }
                                            .padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                    if (idx < AppLanguage.entries.lastIndex) {
                                        Text(
                                            text = "·",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                            Text(
                                text = if (deliveryPromise.isExpress60MinEligible) {
                                    "~${deliveryPromise.etaMinutes} min • ${deliveryPromise.nearestHub.name}"
                                } else {
                                    "Standard • ${uiState.selectedCity}"
                                },
                                style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                                color = if (uiState.express60MinEnabled) ext.emeraldFg else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Elevated Search Bar (L1 Porcelain / Velvet Card with integrated Snap-to-Shop & Voice)
                    SlickoElevatedCard(
                        shape = RoundedCornerShape(18.dp),
                        elevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("home_search_bar")
                            .slickoTactileClickable(pressedScale = 0.98f) { onOpenSearch() }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "Search products",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = i18n.searchPlaceholder,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onOpenSnapToShop()
                                    },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .testTag("home_snap_to_shop_icon")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CameraAlt,
                                        contentDescription = "Snap-to-Shop Visual Search",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onVoiceQuerySubmitted("Nike sneakers")
                                    },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Mic,
                                        contentDescription = "Voice search",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Cohesive 4-Slot Quick-Commerce Bento Dock (Replaces scattered colored pills + bulky Express banner)
                    SlickoElevatedCard(
                        shape = RoundedCornerShape(22.dp),
                        elevation = 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("express_60_min_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 1. Express 60-Min Mode Toggle Slot
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .testTag("express_60_min_switch")
                                    .slickoTactileClickable(pressedScale = 0.95f) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggleExpress60Min(!uiState.express60MinEnabled)
                                    }
                                    .padding(vertical = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (uiState.express60MinEnabled) SlickoEmerald
                                            else ext.emeraldBg
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.FlashOn,
                                        contentDescription = "Express 60-Min Mode",
                                        tint = if (uiState.express60MinEnabled) Color.White else ext.emeraldFg,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Text(
                                    text = "60m Express",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                    color = if (uiState.express60MinEnabled) ext.emeraldFg else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (uiState.express60MinEnabled) "ON • ~${deliveryPromise.etaMinutes}m" else "Tap for ~${deliveryPromise.etaMinutes}m",
                                    style = TabularNumericStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.SemiBold),
                                    color = if (uiState.express60MinEnabled) ext.emeraldFg else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(42.dp)
                                    .background(ext.border)
                            )

                            // 2. Snap-to-Shop AI Slot
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .testTag("home_pill_snap_to_shop")
                                    .slickoTactileClickable(pressedScale = 0.95f) { onOpenSnapToShop() }
                                    .padding(vertical = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(ext.garnetContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CameraAlt,
                                        contentDescription = "Snap-to-Shop AI",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = "Snap-to-Shop",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Visual AI",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(42.dp)
                                    .background(ext.border)
                            )

                            // 3. 60-Min Try at Home Slot
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .testTag("home_pill_trial_bag")
                                    .slickoTactileClickable(pressedScale = 0.95f) { onOpenTrialBag() }
                                    .padding(vertical = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(ext.goldContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ShoppingBag,
                                        contentDescription = "60-Min Try at Home",
                                        tint = ext.amberFg,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = "Try at Home",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (uiState.trialBagSession.items.isNotEmpty()) "${uiState.trialBagSession.items.size}/3 in Bag" else "60m Trial",
                                    style = TabularNumericStyle.copy(fontSize = 9.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(42.dp)
                                    .background(ext.border)
                            )

                            // 4. LIVE Drops Room Slot
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .testTag("home_pill_live_drops")
                                    .slickoTactileClickable(pressedScale = 0.95f) { onOpenLiveDrops() }
                                    .padding(vertical = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(ext.roseBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LiveTv,
                                        contentDescription = "LIVE Drops Room",
                                        tint = ext.roseFg,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = "LIVE Drops",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    SlickoLivePulseDot(color = ext.roseFg, dotSize = 5.dp)
                                    Text(
                                        text = "On Air",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                        color = ext.roseFg,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Offline Sync Banner (visible when offline or queued updates exist)
            if (uiState.isNetworkOffline || uiState.offlinePendingSyncCount > 0) {
                item {
                    OfflineSyncBanner(
                        isOffline = uiState.isNetworkOffline,
                        pendingCount = uiState.offlinePendingSyncCount,
                        onSyncNow = onSyncOfflineQueue,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                }
            }

            // 3. Active Order Live Delivery Strip (Slim Elevated Tracking Card)
            if (activeOrder != null) {
                item {
                    SlickoElevatedCard(
                        shape = RoundedCornerShape(18.dp),
                        containerColor = ext.emeraldBg,
                        borderColor = ext.emeraldFg.copy(alpha = 0.25f),
                        elevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .slickoTactileClickable(pressedScale = 0.98f) { onOpenOrderTracking(activeOrder.orderNumber) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                SlickoLivePulseDot(color = ext.emeraldFg, dotSize = 7.dp)
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Order #${activeOrder.orderNumber} • ${activeOrder.status.label}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ext.emeraldFg
                                    )
                                    Text(
                                        text = activeOrder.estimatedDelivery,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.emeraldFg.copy(alpha = 0.82f)
                                    )
                                }
                            }
                            Text(
                                text = "Track →",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = ext.emeraldFg
                            )
                        }
                    }
                }
            }

            // 4. Flagship Luxury Parallax Hero Carousel (moved right up into prime above-the-fold position!)
            item {
                ParallaxHeroCarousel(
                    onShopNow = { onOpenProduct("nike-air-force-1") },
                    onExploreNewSeason = { onOpenCategorySearch("Fashion") },
                    onExploreTechDrop = { onOpenCategorySearch("Electronics") },
                    countdownText = countdownText
                )
            }

            // 5. Story Drop Rings
            item {
                StoryDropRings(
                    countdownText = countdownText,
                    products = uiState.products,
                    onOpenProduct = onOpenProduct,
                    onQuickAddProduct = onQuickAddToCart,
                    onOpenUnder999 = onOpenUnder999Search,
                    onOpenCategory = onOpenCategorySearch
                )
            }

            // 6. Real-Photo Quick Category Tiles (9 categories: Men, Women, Kids, Footwear, Gadgets, Watches, Bags, Beauty, Home & Living)
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(SlickoCatalogData.quickCategories, key = { it.id }) { tile ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .width(72.dp)
                                .testTag("quick_cat_${tile.id}")
                                .slickoTactileClickable(pressedScale = 0.97f) { onOpenCategorySearch(tile.searchCategory) }
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.5.dp, Color(tile.accentHex).copy(alpha = 0.35f)),
                                modifier = Modifier.size(64.dp)
                            ) {
                                AsyncImage(
                                    model = SlickoFashionData.optimizeImageUrlForLiteMode(tile.imageUrl, isLiteMode) ?: tile.fallbackDrawable,
                                    placeholder = painterResource(id = tile.fallbackDrawable),
                                    error = painterResource(id = tile.fallbackDrawable),
                                    contentDescription = tile.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Text(
                                text = SlickoI18n.categoryLabel(tile.label, uiState.appLanguage),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 7b. Cross-Category Occasion Discovery Rail ("Shop by Occasion")
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = i18n.shopByOccasion,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "${i18n.giftMode} →",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .testTag("occasion_rail_gift_mode")
                                .clickable { onOpenGiftMode() }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(ShopOccasion.entries, key = { it.slug }) { occasion ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(occasion.accentHex).copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, Color(occasion.accentHex).copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .testTag("home_occasion_${occasion.slug}")
                                    .slickoTactileClickable(pressedScale = 0.97f) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectOccasion(occasion)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Text(text = occasion.emoji, fontSize = 16.sp)
                                    Column {
                                        Text(
                                            text = occasion.title,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = occasion.tagline,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 8. Deals of the Day Header + Horizontal Product Shelf
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FlashOn,
                                contentDescription = null,
                                tint = SlickoEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text("Deals of the Day", style = MaterialTheme.typography.headlineSmall)
                                Text(
                                    text = "Bengaluru vault prices • Extra ₹250 off with SLICKO10",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        SemanticStatusPill(countdownText, PillTone.AMBER)
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(dealsOfTheDay, key = { "deal_${it.slug}" }) { product ->
                            SlickoProductCard(
                                product = product,
                                isWishlisted = uiState.wishlistSlugs.contains(product.slug),
                                onProductClick = { onOpenProduct(product.slug) },
                                onToggleWishlist = { onToggleWishlist(product.slug) },
                                onQuickAdd = { onQuickAddToCart(product) },
                                deliveryBadge = uiState.deliveryPromiseBadge,
                                modifier = Modifier.width(184.dp)
                            )
                        }
                    }
                }
            }

            // 9. Shoppable 9:16 Creator Reels Strip
            item {
                ShoppableReelsStrip(
                    products = uiState.products,
                    onQuickAdd = onQuickAddToCart,
                    onOpenProduct = onOpenProduct
                )
            }

            // 10. Daily Coin Streak Gamification Card (Loyalty Section)
            item {
                DailyCoinStreakCard(
                    streakDays = uiState.dailyStreakDays,
                    checkedInToday = uiState.checkedInToday,
                    coins = uiState.slickoCoins,
                    onCheckIn = onCheckInDailyStreak,
                    onConvertCoins = onConvertCoins,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 10b. Promotional Offers & ₹500->₹100 Cashback Section (Directly below Loyalty)
            item {
                PromotionalOffersAndCashbackSection(
                    onOpenCategory = onOpenCategorySearch,
                    onOpenWallet = onOpenSmartWallet
                )
            }

            // 10c. Christmas Live Sale & Distinct Wedding vs. Festive Collection Showcase
            item {
                ChristmasAndCollectionsShowcase(
                    countdownText = countdownText,
                    onOpenWeddingCollection = { onOpenProduct("banarasi-silk-saree") },
                    onOpenFestiveCollection = { onOpenCategorySearch("festive") },
                    onOpenChristmasSale = { onOpenCategorySearch("Watches") }
                )
            }

            // 11. Upcoming Flash Drops Notify Me Shelf
            item {
                UpcomingDropsSection(
                    notifiedDropIds = uiState.upcomingDropNotifyIds,
                    onToggleNotify = onToggleUpcomingDropAlert,
                    onOpenProduct = onOpenProduct
                )
            }

            // 12. Top Brands Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Top Brands on Slicko",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(SlickoCatalogData.brandStrip, key = { it }) { brand ->
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, ext.border),
                                modifier = Modifier
                                    .testTag("brand_chip_$brand")
                                    .slickoTactileClickable(pressedScale = 0.97f) { onOpenBrandSearch(brand) }
                            ) {
                                Text(
                                    text = brand,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 13. Complete Your Style + Recently Viewed
            item {
                CompleteYourStyleSection(
                    products = uiState.products,
                    deliveryBadge = uiState.deliveryPromiseBadge,
                    onOpenProduct = onOpenProduct,
                    onQuickAdd = onQuickAddToCart
                )
            }

            if (recentlyViewedProducts.isNotEmpty()) {
                item {
                    RecentlyViewedShelf(
                        recentlyViewed = recentlyViewedProducts,
                        deliveryBadge = uiState.deliveryPromiseBadge,
                        onOpenProduct = onOpenProduct
                    )
                }
            }

            // 14. Featured Catalog 2-Column Grid Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (uiState.express60MinEnabled) {
                            "45-Min Dark Store Picks for ${uiState.userProfile.firstName}"
                        } else {
                            "Picked for ${uiState.userProfile.firstName}"
                        },
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "View All",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenSearch() }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }

            // 15. Featured 2-Column Product Grid
            items(productRows.size) { rowIndex ->
                val rowItems = productRows[rowIndex]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { product ->
                        SlickoProductCard(
                            product = product,
                            isWishlisted = uiState.wishlistSlugs.contains(product.slug),
                            onProductClick = { onOpenProduct(product.slug) },
                            onToggleWishlist = { onToggleWishlist(product.slug) },
                            onQuickAdd = { onQuickAddToCart(product) },
                            deliveryBadge = uiState.deliveryPromiseBadge,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Sticky Frosted Top Header & Address Bar when scrolled (selective glassmorphism)
        AnimatedVisibility(
            visible = isHeaderScrolled,
            enter = if (isLiteMode) fadeIn(tween(0)) else (slideInVertically(initialOffsetY = { -it }) + fadeIn(tween(200))),
            exit = if (isLiteMode) fadeOut(tween(0)) else (slideOutVertically(targetOffsetY = { -it }) + fadeOut(tween(160))),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            SlickoGlassSurface(
                shape = RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp),
                strong = false,
                elevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_sticky_glass_header")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .slickoTactileClickable(pressedScale = 0.97f) { showPinSheet = true }
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = "Delivery PIN",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${uiState.selectedAddress.locality}, ${uiState.selectedCity} - ${uiState.selectedPinCode}",
                            style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Filled.ExpandMore,
                            contentDescription = "Change PIN",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = onOpenSearch,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(40.dp)
                                .testTag("home_sticky_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = { showNavDrawer = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(40.dp)
                                .testTag("home_sticky_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = "Open menu",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Floating Deal Countdown Pill on Scroll (positioned cleanly below sticky frosted header)
        FloatingDealTimerPill(
            visible = showFloatingDealPill,
            countdownText = countdownText,
            onTapPill = { showFlashDealsSheet = true },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = if (isHeaderScrolled) 64.dp else 8.dp)
        )
    }

    if (showPinSheet) {
        PinSelectorBottomSheet(
            currentPin = uiState.selectedPinCode,
            onSelectPin = { pin, city ->
                onSelectPin(pin, city)
                showPinSheet = false
            },
            onDismiss = { showPinSheet = false },
            initialCoords = uiState.pinnedCoords,
            initialLandmark = uiState.pinnedLandmark,
            onSavePinnedLocation = { pin, area, coords, landmark ->
                onSavePinnedLocation(pin, area, coords, landmark)
                showPinSheet = false
            }
        )
    }

    if (showFlashDealsSheet) {
        MiniFlashDealsSheet(
            countdownText = countdownText,
            deals = dealsOfTheDay,
            onOpenProduct = onOpenProduct,
            onQuickAdd = onQuickAddToCart,
            onDismiss = { showFlashDealsSheet = false }
        )
    }

    if (showNavDrawer) {
        HomeNavigationDrawerSheet(
            userName = uiState.userProfile.name,
            ordersCount = uiState.orders.size,
            wishlistCount = uiState.wishlistSlugs.size,
            unreadNotificationCount = uiState.unreadNotificationCount,
            walletBalanceInr = uiState.slickoCashBalanceInr,
            onOpenOrders = onOpenOrders,
            onOpenWishlist = onOpenWishlist,
            onOpenNotifications = onOpenNotifications,
            onOpenHelpCentre = onOpenHelpCentre,
            onOpenSmartWallet = onOpenSmartWallet,
            isLiteMode = uiState.isLiteMode,
            onToggleLiteMode = onToggleLiteMode,
            onOpenGiftMode = onOpenGiftMode,
            onOpenWardrobe = onOpenWardrobe,
            onOpenSharedLook = onOpenSharedLook,
            onOpenSnapToShop = onOpenSnapToShop,
            onOpenTrialBag = onOpenTrialBag,
            onOpenLiveDrops = onOpenLiveDrops,
            onDismiss = { showNavDrawer = false }
        )
    }
}
