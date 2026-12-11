package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.example.data.fashion.SlickoFashionData
import com.example.data.i18n.LocalLiteMode
import com.example.data.i18n.LocalSlickoLanguage
import com.example.data.i18n.LocalSlickoStrings
import com.example.data.i18n.SlickoI18n
import com.example.data.model.AiTaskState
import com.example.ui.components.ai.SlickoAiCopilotSheet
import com.example.ui.components.profile.NotificationControlCenterSheet
import com.example.ui.components.shared.ShakeToSupportDetector
import com.example.ui.components.shared.ShakeToSupportSheet
import com.example.ui.components.wallet.SmartWalletSheet
import com.example.ui.screens.AdminLogisticsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.CompareMatrixScreen
import com.example.ui.screens.GetStartedOnboardingScreen
import com.example.ui.screens.GiftModeScreen
import com.example.ui.screens.HelpCentreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveDropsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OrderSuccessScreen
import com.example.ui.screens.OrderTrackingScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SellerPortalScreen
import com.example.ui.screens.SharedLookScreen
import com.example.ui.screens.SmartWalletScreen
import com.example.ui.screens.SnapToShopScreen
import com.example.ui.screens.TryBeforeYouBuyScreen
import com.example.ui.screens.VirtualWardrobeScreen
import com.example.ui.screens.WishlistScreen
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import com.example.ui.components.SlickoBrandMark
import com.example.ui.components.SlickoGlassFloatingBar
import com.example.ui.components.slickoPressScale
import com.example.ui.theme.AntiqueGoldLuminous
import com.example.ui.theme.RoyalGarnet
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoTheme
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.viewmodel.SlickoViewModel

object SlickoRoutes {
    const val HOME = "home"
    const val CATEGORIES = "categories"
    const val CART = "cart"
    const val ORDERS = "orders"
    const val PROFILE = "profile"
    const val SEARCH = "search"
    const val WISHLIST = "wishlist"
    const val PRODUCT_DETAIL = "product/{slug}"
    const val CHECKOUT = "checkout"
    const val ORDER_SUCCESS = "checkout/success/{orderNumber}"
    const val ORDER_TRACKING = "orders/{orderNumber}"
    const val NOTIFICATIONS = "notifications"
    const val HELP_CENTRE = "help_centre"
    const val SMART_WALLET = "account/wallet"
    const val ADMIN_GEO = "admin/geo"
    const val COMPARE = "compare"
    const val SELLER_PORTAL = "seller"
    const val GIFT_MODE = "gift_mode"
    const val WARDROBE = "account/wardrobe"
    const val SHARED_LOOK = "shared_look/{token}"
    const val SNAP_TO_SHOP = "snap_to_shop"
    const val TRIAL_BAG = "trial_bag"
    const val LIVE_DROPS = "live_drops"

    fun productDetail(slug: String) = "product/$slug"
    fun orderSuccess(orderNumber: String) = "checkout/success/$orderNumber"
    fun orderTracking(orderNumber: String) = "orders/$orderNumber"
    fun sharedLook(token: String) = "shared_look/$token"
}

private data class BottomTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val bottomTabs = listOf(
    BottomTabItem(SlickoRoutes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home, "tab_home"),
    BottomTabItem(SlickoRoutes.CATEGORIES, "Categories", Icons.Filled.GridView, Icons.Outlined.GridView, "tab_categories"),
    BottomTabItem(SlickoRoutes.CART, "Cart", Icons.Filled.ShoppingCart, Icons.Outlined.ShoppingCart, "tab_cart"),
    BottomTabItem(SlickoRoutes.ORDERS, "Orders", Icons.Filled.LocalShipping, Icons.Outlined.LocalShipping, "tab_orders"),
    BottomTabItem(SlickoRoutes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.PersonOutline, "tab_profile")
)

@Composable
fun SlickoApp(viewModel: SlickoViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val haptics = LocalHapticFeedback.current

    // Toast / Snackbar observer
    LaunchedEffect(uiState.toast?.id) {
        val event = uiState.toast ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = event.message,
            actionLabel = event.actionLabel,
            duration = SnackbarDuration.Short
        )
        if (result == SnackbarResult.ActionPerformed && event.actionRoute != null) {
            navController.navigate(event.actionRoute) {
                launchSingleTop = true
            }
        }
        viewModel.clearToast()
    }

    val i18nStrings = remember(uiState.appLanguage) { SlickoI18n.stringsFor(uiState.appLanguage) }

    var authStartInSignUp by remember { mutableStateOf(true) }

    CompositionLocalProvider(
        LocalSlickoLanguage provides uiState.appLanguage,
        LocalSlickoStrings provides i18nStrings,
        LocalLiteMode provides uiState.isLiteMode
    ) {
    SlickoTheme(darkTheme = uiState.isDarkMode) {
        if (!uiState.isSettingsLoaded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    SlickoBrandMark(showTagline = true)
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        } else if (!uiState.isAuthenticated && !uiState.hasCompletedOnboarding) {
            GetStartedOnboardingScreen(
                onGetStarted = {
                    authStartInSignUp = !uiState.hasRegisteredAccounts
                    viewModel.completeOnboarding()
                },
                onAlreadyHaveAccount = {
                    authStartInSignUp = false
                    viewModel.completeOnboarding()
                }
            )
        } else if (!uiState.isAuthenticated) {
            AuthScreen(
                initialSignUpMode = authStartInSignUp,
                isLoading = uiState.authLoading,
                authError = uiState.authError,
                suggestCreateAccount = uiState.authSuggestCreateAccount,
                suggestSignIn = uiState.authSuggestSignIn,
                onClearError = { viewModel.clearAuthFeedback() },
                onRevisitOnboarding = { viewModel.revisitOnboarding() },
                onLogin = { email, pwd -> viewModel.signInWithEmail(email, pwd) },
                onSignUp = { name, email, phone, pwd, confirmPwd ->
                    viewModel.registerAccount(name, email, phone, pwd, confirmPwd)
                },
                onGoogleAuthSuccess = { viewModel.onGoogleAuthSuccess(it) },
                onGoogleAuthError = { viewModel.showToast(it) }
            )
        } else {
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route
            val showBottomBar = currentRoute in setOf(
                SlickoRoutes.HOME,
                SlickoRoutes.CATEGORIES,
                SlickoRoutes.CART,
                SlickoRoutes.ORDERS,
                SlickoRoutes.PROFILE
            )
            var showAiCopilot by remember { mutableStateOf(false) }
            var showShakeSupport by remember { mutableStateOf(false) }
            var showSmartWallet by remember { mutableStateOf(false) }
            var showGlobalNotifications by remember { mutableStateOf(false) }

            // Smooth spring bounce animation state for storefront cart badge on add / qty update
            var lastAnimatedCartCount by remember { mutableIntStateOf(uiState.totalCartCount) }
            val cartBadgeScale = remember { Animatable(1f) }
            val cartBadgeOffsetY = remember { Animatable(0f) }
            val cartIconScale = remember { Animatable(1f) }

            LaunchedEffect(uiState.totalCartCount, showBottomBar, uiState.isLiteMode) {
                if (showBottomBar && uiState.totalCartCount != lastAnimatedCartCount) {
                    val increased = uiState.totalCartCount > lastAnimatedCartCount
                    lastAnimatedCartCount = uiState.totalCartCount
                    if (uiState.totalCartCount > 0 && !uiState.isLiteMode) {
                        coroutineScope {
                            launch {
                                cartBadgeScale.animateTo(
                                    targetValue = if (increased) 1.42f else 1.24f,
                                    animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing)
                                )
                                cartBadgeScale.animateTo(
                                    targetValue = 1f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                            launch {
                                cartBadgeOffsetY.animateTo(
                                    targetValue = if (increased) -5f else -3f,
                                    animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing)
                                )
                                cartBadgeOffsetY.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                            launch {
                                cartIconScale.animateTo(
                                    targetValue = if (increased) 1.14f else 1.07f,
                                    animationSpec = tween(durationMillis = 90, easing = FastOutSlowInEasing)
                                )
                                cartIconScale.animateTo(
                                    targetValue = 1f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                )
                            }
                        }
                    } else {
                        cartBadgeScale.snapTo(1f)
                        cartBadgeOffsetY.snapTo(0f)
                        cartIconScale.snapTo(1f)
                    }
                }
            }

            ShakeToSupportDetector {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                showShakeSupport = true
            }

            val ext = SlickoThemeTokens.extended

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = if (ext.isDark) Color(0xFF2F141E) else RoyalGarnet,
                            contentColor = Color(0xFFFDF8F5),
                            actionColor = AntiqueGoldLuminous,
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                },
                floatingActionButton = {
                    if (currentRoute == SlickoRoutes.HOME || currentRoute == SlickoRoutes.CATEGORIES) {
                        val fabInteraction = remember { MutableInteractionSource() }
                        val fabContainerColor = when {
                            uiState.isLiteMode && ext.isDark -> Color(0xFF1F1016)
                            uiState.isLiteMode -> RoyalGarnet
                            ext.isDark -> Color(0xD81F1016)
                            else -> Color(0xE86B141A)
                        }
                        ExtendedFloatingActionButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showAiCopilot = true
                            },
                            interactionSource = fabInteraction,
                            containerColor = fabContainerColor,
                            contentColor = if (ext.isDark) AntiqueGoldLuminous else Color(0xFFFDF8F5),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .padding(bottom = 16.dp)
                                .slickoPressScale(fabInteraction, pressedScale = 0.97f)
                                .border(
                                    border = BorderStroke(
                                        1.dp,
                                        if (ext.isDark) AntiqueGoldLuminous.copy(alpha = 0.55f) else AntiqueGoldLuminous.copy(alpha = 0.45f)
                                    ),
                                    shape = RoundedCornerShape(999.dp)
                                )
                                .testTag("ask_slicko_ai_fab"),
                            icon = {
                                Icon(
                                    Icons.Filled.AutoAwesome,
                                    contentDescription = "Ask Slicko AI",
                                    tint = AntiqueGoldLuminous
                                )
                            },
                            text = {
                                Text("Ask Slicko", fontWeight = FontWeight.Bold)
                            }
                        )
                    }
                },
                bottomBar = {
                    if (showBottomBar) {
                        SlickoGlassFloatingBar(topCornerRadius = 22.dp) {
                            NavigationBar(
                                containerColor = Color.Transparent,
                                tonalElevation = 0.dp
                            ) {
                                bottomTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            navController.navigate(tab.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = {
                                            if (tab.route == SlickoRoutes.CART) {
                                                BadgedBox(
                                                    badge = {
                                                        androidx.compose.animation.AnimatedVisibility(
                                                            visible = uiState.totalCartCount > 0,
                                                            enter = scaleIn(
                                                                animationSpec = spring(
                                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                                    stiffness = Spring.StiffnessMedium
                                                                )
                                                            ) + fadeIn(tween(120)),
                                                            exit = scaleOut(tween(120)) + fadeOut(tween(120))
                                                        ) {
                                                            Badge(
                                                                containerColor = if (ext.isDark) AntiqueGoldLuminous else RoyalGarnet,
                                                                contentColor = if (ext.isDark) Color(0xFF1C0C11) else Color.White,
                                                                modifier = Modifier
                                                                    .testTag("storefront_cart_badge")
                                                                    .graphicsLayer {
                                                                        scaleX = cartBadgeScale.value
                                                                        scaleY = cartBadgeScale.value
                                                                        translationY = cartBadgeOffsetY.value * density
                                                                    }
                                                            ) {
                                                                AnimatedContent(
                                                                    targetState = uiState.totalCartCount,
                                                                    transitionSpec = {
                                                                        if (targetState > initialState) {
                                                                            (slideInVertically { height -> height } + fadeIn(tween(120))) togetherWith
                                                                                (slideOutVertically { height -> -height } + fadeOut(tween(100)))
                                                                        } else {
                                                                            (slideInVertically { height -> -height } + fadeIn(tween(120))) togetherWith
                                                                                (slideOutVertically { height -> height } + fadeOut(tween(100)))
                                                                        }
                                                                    },
                                                                    label = "cart_badge_count_transition"
                                                                ) { count ->
                                                                    Text(
                                                                        text = count.toString(),
                                                                        style = TabularNumericStyle.copy(
                                                                            fontSize = 10.sp,
                                                                            fontWeight = FontWeight.Bold
                                                                        )
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                        contentDescription = tab.label,
                                                        modifier = Modifier.graphicsLayer {
                                                            scaleX = cartIconScale.value
                                                            scaleY = cartIconScale.value
                                                        }
                                                    )
                                                }
                                            } else {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            }
                                        },
                                        label = {
                                            val localizedLabel = when (tab.route) {
                                                SlickoRoutes.HOME -> i18nStrings.tabHome
                                                SlickoRoutes.CATEGORIES -> i18nStrings.tabCategories
                                                SlickoRoutes.CART -> i18nStrings.tabCart
                                                SlickoRoutes.ORDERS -> i18nStrings.tabOrders
                                                SlickoRoutes.PROFILE -> i18nStrings.tabProfile
                                                else -> tab.label
                                            }
                                            Text(
                                                text = localizedLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            indicatorColor = if (ext.isDark) {
                                                ext.goldAccent.copy(alpha = 0.18f)
                                            } else {
                                                MaterialTheme.colorScheme.primaryContainer
                                            }
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = SlickoRoutes.HOME,
                    modifier = if (showBottomBar) Modifier.padding(bottom = innerPadding.calculateBottomPadding()) else Modifier
                ) {
                    composable(SlickoRoutes.HOME) {
                        HomeScreen(
                            uiState = uiState,
                            onOpenSearch = { navController.navigate(SlickoRoutes.SEARCH) },
                            onOpenWishlist = { navController.navigate(SlickoRoutes.WISHLIST) },
                            onOpenCart = {
                                navController.navigate(SlickoRoutes.CART) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onOpenAiCopilot = { showAiCopilot = true },
                            onOpenCategorySearch = { cat ->
                                viewModel.applyPresetCategorySearch(cat)
                                navController.navigate(SlickoRoutes.SEARCH)
                            },
                            onOpenUnder999Search = {
                                viewModel.applyUnder999Search()
                                navController.navigate(SlickoRoutes.SEARCH)
                            },
                            onOpenBrandSearch = { brand ->
                                viewModel.applyBrandSearch(brand)
                                navController.navigate(SlickoRoutes.SEARCH)
                            },
                            onVoiceQuerySubmitted = { spoken ->
                                viewModel.applyVoiceSearchQuery(spoken)
                                navController.navigate(SlickoRoutes.SEARCH)
                            },
                            onOpenProduct = { slug ->
                                viewModel.recordProductViewed(slug)
                                navController.navigate(SlickoRoutes.productDetail(slug))
                            },
                            onToggleWishlist = { viewModel.toggleWishlist(it) },
                            onQuickAddToCart = { viewModel.addToCart(it) },
                            onQuickAddVariantToCart = { product, size, color ->
                                viewModel.addToCart(product, size, color, 1)
                            },
                            onToggleUpcomingDropAlert = { id, title ->
                                viewModel.toggleUpcomingDropAlert(id, title)
                            },
                            onSelectPin = { pin, city -> viewModel.selectDeliveryPin(pin, city) },
                            onToggleExpress60Min = { viewModel.toggleExpress60Min(it) },
                            onCheckInDailyStreak = { viewModel.checkInDailyStreak() },
                            onConvertCoins = { viewModel.convertCoinsToCash() },
                            onOpenOrderTracking = { orderNum -> navController.navigate(SlickoRoutes.orderTracking(orderNum)) },
                            onSyncOfflineQueue = { viewModel.syncOfflineQueueNow() },
                            onOpenOrders = {
                                navController.navigate(SlickoRoutes.ORDERS) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onOpenNotifications = { navController.navigate(SlickoRoutes.NOTIFICATIONS) },
                            onOpenHelpCentre = { navController.navigate(SlickoRoutes.HELP_CENTRE) },
                            onOpenSmartWallet = { navController.navigate(SlickoRoutes.SMART_WALLET) { launchSingleTop = true } },
                            onSavePinnedLocation = { pin, area, coords, landmark ->
                                viewModel.updatePinnedLocation(pin, area, coords, landmark)
                            },
                            onSelectLanguage = { viewModel.setAppLanguage(it) },
                            onToggleLiteMode = { viewModel.setLiteMode(it) },
                            onSelectOccasion = { occ ->
                                viewModel.applyOccasionFilter(occ)
                                navController.navigate(SlickoRoutes.SEARCH)
                            },
                            onOpenGiftMode = {
                                navController.navigate(SlickoRoutes.GIFT_MODE) { launchSingleTop = true }
                            },
                            onOpenWardrobe = {
                                navController.navigate(SlickoRoutes.WARDROBE) { launchSingleTop = true }
                            },
                            onOpenSharedLook = {
                                navController.navigate(SlickoRoutes.sharedLook(uiState.activeSharedLookToken)) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenSnapToShop = {
                                navController.navigate(SlickoRoutes.SNAP_TO_SHOP) { launchSingleTop = true }
                            },
                            onOpenTrialBag = {
                                navController.navigate(SlickoRoutes.TRIAL_BAG) { launchSingleTop = true }
                            },
                            onOpenLiveDrops = {
                                navController.navigate(SlickoRoutes.LIVE_DROPS) { launchSingleTop = true }
                            },
                            onOpenProfile = {
                                navController.navigate(SlickoRoutes.PROFILE) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }

                    composable(SlickoRoutes.CATEGORIES) {
                        CategoriesScreen(
                            onSelectCategory = { cat ->
                                viewModel.applyPresetCategorySearch(cat)
                                navController.navigate(SlickoRoutes.SEARCH)
                            }
                        )
                    }

                    composable(SlickoRoutes.CART) {
                        CartScreen(
                            uiState = uiState,
                            onUpdateQuantity = { id, delta -> viewModel.updateCartQuantity(id, delta) },
                            onUpdateVariant = { id, size, color -> viewModel.updateCartItemVariant(id, size, color) },
                            onRemoveItem = { viewModel.removeCartItem(it) },
                            onMoveToWishlist = { viewModel.moveCartItemToWishlist(it) },
                            onApplyCoupon = { viewModel.applyCoupon(it) },
                            onRemoveCoupon = { viewModel.removeCoupon() },
                            onSelectBankOffer = { viewModel.selectBankOffer(it) },
                            onOpenProduct = { slug ->
                                viewModel.recordProductViewed(slug)
                                navController.navigate(SlickoRoutes.productDetail(slug))
                            },
                            onProceedToCheckout = {
                                viewModel.clearBuyNow()
                                navController.navigate(SlickoRoutes.CHECKOUT)
                            },
                            onStartShopping = {
                                navController.navigate(SlickoRoutes.HOME) {
                                    launchSingleTop = true
                                }
                            },
                            onSaveForLater = { viewModel.saveCartItemForLater(it) },
                            onMoveSavedToCart = { viewModel.moveSavedItemToCart(it) },
                            onRemoveSavedItem = { viewModel.removeSavedForLaterItem(it) },
                            onUpdateGiftOptions = { isGift, msg, hidePrices ->
                                viewModel.updateGiftOptions(isGift, msg, hidePrices)
                            },
                            onShareCartForVotes = {
                                val session = viewModel.createSharedLookFromCart()
                                navController.navigate(SlickoRoutes.sharedLook(session.token)) { launchSingleTop = true }
                            },
                            onQuickAddToCart = { viewModel.addToCart(it) }
                        )
                    }

                    composable(SlickoRoutes.ORDERS) {
                        OrdersScreen(
                            orders = uiState.orders,
                            orderServiceActions = uiState.orderServiceActions,
                            subscriptions = uiState.subscriptions,
                            onOpenOrderTracking = { num -> navController.navigate(SlickoRoutes.orderTracking(num)) },
                            onReorder = { viewModel.reorderOrder(it) },
                            onRequestSizeExchange = { num, itemTitle, newSize ->
                                viewModel.requestSizeExchange(num, itemTitle, newSize)
                            },
                            onScheduleReturnPickup = { num, reason, slot ->
                                viewModel.scheduleReturnPickup(num, reason, slot)
                            },
                            onSubmitSplitReturnOrReplacement = { orderNum, isReplacement, reason, replacementVariant, refundMode, slot ->
                                viewModel.submitSplitReturnOrReplacement(
                                    orderNumber = orderNum,
                                    isReplacement = isReplacement,
                                    reason = reason,
                                    replacementVariant = replacementVariant,
                                    refundMode = refundMode,
                                    slot = slot
                                )
                            },
                            onToggleSubscriptionPause = { viewModel.toggleSubscriptionPause(it) },
                            onSkipSubscription = { viewModel.skipNextSubscription(it) }
                        )
                    }

                    composable(SlickoRoutes.PROFILE) {
                        ProfileScreen(
                            uiState = uiState,
                            onToggleDarkMode = { viewModel.toggleDarkMode(it) },
                            onToggleOfflineFallback = { viewModel.toggleOfflineFallback(it) },
                            onUpdateProfile = { name, email, phone -> viewModel.updateUserProfile(name, email, phone) },
                            onSelectPin = { pin, city -> viewModel.selectDeliveryPin(pin, city) },
                            onSelectAddress = { viewModel.selectAddress(it) },
                            onAddAddress = { label, name, street, locality, pin, phone, landmark, gate, slot ->
                                viewModel.addAddress(label, name, street, locality, pin, phone, landmark, gate, slot)
                            },
                            onUpdateNotificationPrefs = { viewModel.updateNotificationPrefs(it) },
                            onShowFeedback = { viewModel.showToast(it) },
                            onToggleNetworkOffline = { viewModel.setNetworkOffline(it) },
                            onOpenShakeSupport = { showShakeSupport = true },
                            onOpenSmartWallet = { navController.navigate(SlickoRoutes.SMART_WALLET) { launchSingleTop = true } },
                            onOpenOrders = {
                                navController.navigate(SlickoRoutes.ORDERS) { launchSingleTop = true }
                            },
                            onOpenWishlist = { navController.navigate(SlickoRoutes.WISHLIST) },
                            onLogout = { viewModel.logout() },
                            onSavePinnedLocation = { pin, area, coords, landmark ->
                                viewModel.updatePinnedLocation(pin, area, coords, landmark)
                            },
                            onOpenAdminLogistics = {
                                navController.navigate(SlickoRoutes.ADMIN_GEO) { launchSingleTop = true }
                            },
                            onOpenSellerPortal = {
                                navController.navigate(SlickoRoutes.SELLER_PORTAL) { launchSingleTop = true }
                            },
                            onSelectLanguage = { viewModel.setAppLanguage(it) },
                            onToggleLiteMode = { viewModel.setLiteMode(it) },
                            onOpenWardrobe = {
                                navController.navigate(SlickoRoutes.WARDROBE) { launchSingleTop = true }
                            },
                            onOpenGiftMode = {
                                navController.navigate(SlickoRoutes.GIFT_MODE) { launchSingleTop = true }
                            },
                            onOpenSharedLook = {
                                navController.navigate(SlickoRoutes.sharedLook(uiState.activeSharedLookToken)) {
                                    launchSingleTop = true
                                }
                            },
                            onGoogleAuthSuccess = { viewModel.onGoogleAuthSuccess(it) },
                            onSyncCloudNow = { viewModel.syncAccountToCloudNow() },
                            onPrepareCloudSignOut = { viewModel.prepareForCloudSignOut() },
                            onOpenSnapToShop = {
                                navController.navigate(SlickoRoutes.SNAP_TO_SHOP) { launchSingleTop = true }
                            },
                            onOpenTrialBag = {
                                navController.navigate(SlickoRoutes.TRIAL_BAG) { launchSingleTop = true }
                            },
                            onOpenLiveDrops = {
                                navController.navigate(SlickoRoutes.LIVE_DROPS) { launchSingleTop = true }
                            }
                        )
                    }

                    composable(SlickoRoutes.SEARCH) {
                        SearchScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onQueryChange = { viewModel.updateSearchQuery(it) },
                            onCommitSearch = { viewModel.commitSearchQuery(it) },
                            onVoiceQueryParsed = { viewModel.applyVoiceSearchQuery(it) },
                            onApplyFilters = { viewModel.updateSearchFilters(it) },
                            onResetFilters = { viewModel.resetSearchFilters() },
                            onSortChange = { viewModel.updateSortOption(it) },
                            onOpenProduct = { slug ->
                                viewModel.recordProductViewed(slug)
                                navController.navigate(SlickoRoutes.productDetail(slug))
                            },
                            onToggleWishlist = { viewModel.toggleWishlist(it) },
                            onQuickAddToCart = { viewModel.addToCart(it) },
                            onQuickAddVariantToCart = { product, size, color ->
                                viewModel.addToCart(product, size, color, 1)
                            },
                            onToggleCompare = { viewModel.toggleCompareProduct(it) },
                            onClearCompare = { viewModel.clearCompare() },
                            onToggleAssuredFilter = { viewModel.toggleSlickoAssuredFilter() },
                            onOpenCompareMatrix = {
                                navController.navigate(SlickoRoutes.COMPARE) { launchSingleTop = true }
                            },
                            onSelectOccasion = { occ -> viewModel.applyOccasionFilter(occ) },
                            onToggleSizeInclusive = { tag -> viewModel.toggleSizeInclusiveFilter(tag) },
                            onOpenSnapToShop = {
                                navController.navigate(SlickoRoutes.SNAP_TO_SHOP) { launchSingleTop = true }
                            }
                        )
                    }

                    composable(SlickoRoutes.WISHLIST) {
                        WishlistScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onOpenProduct = { slug ->
                                viewModel.recordProductViewed(slug)
                                navController.navigate(SlickoRoutes.productDetail(slug))
                            },
                            onRemoveWishlist = { viewModel.toggleWishlist(it) },
                            onMoveToCart = { viewModel.addToCart(it) },
                            onBulkAddToCart = { viewModel.moveWishlistItemsToCart(it) },
                            onAssignToBoard = { slug, board -> viewModel.assignProductToWishlistBoard(slug, board) },
                            onCreateBoard = { viewModel.createWishlistBoard(it) },
                            onTogglePriceDropAlert = { viewModel.togglePriceDropAlert(it) },
                            onSetPriceSniper = { slug, target, autoBuy ->
                                viewModel.setPriceSniper(slug, target, autoBuy)
                            },
                            onShareWishlistForVotes = {
                                val session = viewModel.createSharedLookFromWishlist()
                                navController.navigate(SlickoRoutes.sharedLook(session.token)) { launchSingleTop = true }
                            }
                        )
                    }

                    composable(
                        route = SlickoRoutes.PRODUCT_DETAIL,
                        arguments = listOf(navArgument("slug") { type = NavType.StringType }),
                        deepLinks = listOf(navDeepLink { uriPattern = "slicko://product/{slug}" })
                    ) { entry ->
                        val slug = entry.arguments?.getString("slug").orEmpty()
                        val product = uiState.productBySlug(slug) ?: uiState.products.first()
                        LaunchedEffect(product.slug) {
                            viewModel.recordProductViewed(product.slug)
                        }
                        ProductDetailScreen(
                            product = product,
                            allProducts = uiState.products,
                            isWishlisted = uiState.wishlistSlugs.contains(product.slug),
                            reviewSummaryState = uiState.reviewSummaryStates[product.slug] ?: AiTaskState.Idle,
                            stylistNoteState = uiState.stylistNoteStates[product.slug] ?: AiTaskState.Idle,
                            teamDealState = uiState.teamDeals[product.slug],
                            onBack = { navController.popBackStack() },
                            onToggleWishlist = { viewModel.toggleWishlist(product.slug) },
                            onAddToCart = { size, color, qty ->
                                viewModel.addToCart(product, size, color, qty)
                            },
                            onBuyNow = { size, color, qty ->
                                viewModel.startBuyNow(product, size, color, qty)
                                navController.navigate(SlickoRoutes.CHECKOUT)
                            },
                            onAddBundleToCart = { size, color ->
                                viewModel.addBundleToCart(product, size, color)
                            },
                            onSummarizeReviewsAi = { viewModel.summarizeProductReviewsWithAi(product) },
                            onGenerateStylistNoteAi = {
                                val companions = uiState.products.filter { it.slug != product.slug }.take(2)
                                viewModel.generateOutfitStylistNoteWithAi(product, companions)
                            },
                            onJoinTeamDeal = { member -> viewModel.joinOrInviteTeamDeal(product.slug, member) },
                            onSubscribeProduct = { cadence -> viewModel.subscribeToProduct(product, cadence) },
                            userCoords = uiState.deliveryPromise.customerCoords,
                            selectedPinCode = uiState.selectedPinCode,
                            preferredSellerId = uiState.selectedSellerByProduct[product.slug],
                            customQuestions = uiState.customProductQuestions[product.slug].orEmpty(),
                            upvotedQuestionIds = uiState.upvotedQuestionIds,
                            helpfulReviewIds = uiState.helpfulReviewIds,
                            onSelectSeller = { sellerId, sellerName, priceInr ->
                                viewModel.selectSellerForProduct(product.slug, sellerId, sellerName, priceInr)
                            },
                            onAskQuestion = { question -> viewModel.submitProductQuestion(product.slug, question) },
                            onUpvoteQuestion = { qId -> viewModel.upvoteProductQuestion(qId) },
                            onToggleReviewHelpful = { rId -> viewModel.toggleReviewHelpful(rId) },
                            onAddToCartConfigured = { size, color, qty, sellerId, sellerName, unitPriceInr, addOnLabels, addOnTotalInr, exchangeCreditInr ->
                                viewModel.addToCart(
                                    product = product,
                                    size = size,
                                    color = color,
                                    quantity = qty,
                                    sellerId = sellerId,
                                    sellerName = sellerName,
                                    sellerUnitPriceInr = unitPriceInr,
                                    serviceAddOnLabels = addOnLabels,
                                    serviceAddOnTotalInr = addOnTotalInr,
                                    exchangeCreditInr = exchangeCreditInr
                                )
                            },
                            onBuyNowConfigured = { size, color, qty, sellerId, sellerName, unitPriceInr, addOnLabels, addOnTotalInr, exchangeCreditInr ->
                                viewModel.startBuyNow(
                                    product = product,
                                    size = size,
                                    color = color,
                                    quantity = qty,
                                    sellerId = sellerId,
                                    sellerName = sellerName,
                                    sellerUnitPriceInr = unitPriceInr,
                                    serviceAddOnLabels = addOnLabels,
                                    serviceAddOnTotalInr = addOnTotalInr,
                                    exchangeCreditInr = exchangeCreditInr
                                )
                                navController.navigate(SlickoRoutes.CHECKOUT)
                            },
                            fitPreferences = uiState.fitPreferences,
                            backInStockAlertKeys = uiState.backInStockAlertKeys,
                            onSaveFitPreferences = { h, w, fit ->
                                viewModel.updateFitPreferences(h, w, fit)
                            },
                            onToggleBackInStockAlert = { variantLabel ->
                                viewModel.toggleBackInStockAlert(product.slug, variantLabel, product.title)
                            },
                            onAddCompleteLook = { pieces, size, color, savingsInr ->
                                viewModel.addCompleteLookBundleToCart(product, pieces, size, color, savingsInr)
                            },
                            onAddToTrialBag = { size, color ->
                                viewModel.addToTrialBag(product, size, color)
                            },
                            userName = uiState.userProfile.name,
                            userFirstName = uiState.userProfile.firstName
                        )
                    }

                    composable(SlickoRoutes.CHECKOUT) {
                        CheckoutScreen(
                            uiState = uiState,
                            onBack = {
                                viewModel.clearBuyNow()
                                navController.popBackStack()
                            },
                            onSelectAddress = { viewModel.selectAddress(it) },
                            onAddAddress = { label, name, street, locality, pin, phone, landmark, gate, slot ->
                                viewModel.addAddress(label, name, street, locality, pin, phone, landmark, gate, slot)
                            },
                            onSelectDeliverySpeed = { viewModel.setDeliverySpeed(it) },
                            onSelectPaymentMethod = { viewModel.setPaymentMethod(it) },
                            onToggleRedeemSlickoCash = { viewModel.toggleRedeemSlickoCash(it) },
                            onTogglePayLater = { viewModel.togglePayLater(it) },
                            onToggleUpiAutoPay = { viewModel.toggleUpiAutoPay(it) },
                            onSelectBankOffer = { viewModel.selectBankOffer(it) },
                            onUpiIdChange = { viewModel.updateUpiId(it) },
                            onVerifyUpi = { viewModel.verifyUpiId() },
                            onUpiDeepLinkFeedback = { viewModel.showToast(it) },
                            onPayNow = { paymentLabel ->
                                viewModel.placeOrder(paymentLabel) { newOrderNum ->
                                    navController.navigate(SlickoRoutes.orderSuccess(newOrderNum)) {
                                        popUpTo(SlickoRoutes.CART) { inclusive = false }
                                    }
                                }
                            },
                            onApplyAutoBestOffers = {
                                viewModel.applyAutoBestOffers(useBuyNowIfActive = true)
                            },
                            onUpdateGiftOptions = { isGift, msg, hidePrices ->
                                viewModel.updateGiftOptions(isGift, msg, hidePrices)
                            }
                        )
                    }

                    composable(
                        route = SlickoRoutes.ORDER_SUCCESS,
                        arguments = listOf(navArgument("orderNumber") { type = NavType.StringType })
                    ) { entry ->
                        val orderNumber = entry.arguments?.getString("orderNumber").orEmpty()
                        val order = uiState.orders.firstOrNull { it.orderNumber == orderNumber }
                        OrderSuccessScreen(
                            order = order,
                            orderNumber = orderNumber,
                            alreadyClaimedScratch = uiState.claimedScratchOrderNumbers.contains(orderNumber),
                            onClaimScratchReward = { reward -> viewModel.claimScratchCardReward(orderNumber, reward) },
                            onTrackOrder = {
                                navController.navigate(SlickoRoutes.orderTracking(orderNumber)) {
                                    popUpTo(SlickoRoutes.HOME) { inclusive = false }
                                }
                            },
                            onContinueShopping = {
                                navController.navigate(SlickoRoutes.HOME) {
                                    popUpTo(SlickoRoutes.HOME) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(
                        route = SlickoRoutes.ORDER_TRACKING,
                        arguments = listOf(navArgument("orderNumber") { type = NavType.StringType }),
                        deepLinks = listOf(navDeepLink { uriPattern = "slicko://orders/{orderNumber}" })
                    ) { entry ->
                        val orderNumber = entry.arguments?.getString("orderNumber").orEmpty()
                        val order = uiState.orders.firstOrNull { it.orderNumber == orderNumber } ?: uiState.orders.first()
                        OrderTrackingScreen(
                            order = order,
                            isRefreshing = uiState.isRefreshingOrder,
                            onRefresh = { viewModel.refreshOrderTracking(order.orderNumber) },
                            onMessageRider = {
                                viewModel.showToast("Rider Rajesh K. notified: Call on arrival at gate")
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(SlickoRoutes.NOTIFICATIONS) {
                        NotificationsScreen(
                            notifications = uiState.notifications,
                            notificationPrefs = uiState.notificationPrefs,
                            onBack = { navController.popBackStack() },
                            onMarkRead = { viewModel.markNotificationRead(it) },
                            onMarkAllRead = { viewModel.markAllNotificationsRead() },
                            onClearRead = { viewModel.clearReadNotifications() },
                            onOpenProduct = { slug ->
                                viewModel.recordProductViewed(slug)
                                navController.navigate(SlickoRoutes.productDetail(slug))
                            },
                            onOpenSmartWallet = { navController.navigate(SlickoRoutes.SMART_WALLET) { launchSingleTop = true } },
                            onOpenOrderTracking = { orderNum ->
                                navController.navigate(SlickoRoutes.orderTracking(orderNum))
                            },
                            onOpenFestiveSale = {
                                viewModel.applyPresetCategorySearch("Watches")
                                navController.navigate(SlickoRoutes.SEARCH)
                            },
                            onOpenWeddingCollection = {
                                viewModel.applyPresetCategorySearch("Wedding")
                                navController.navigate(SlickoRoutes.SEARCH)
                            },
                            onShopNow = {
                                navController.navigate(SlickoRoutes.HOME) {
                                    popUpTo(SlickoRoutes.HOME) { inclusive = true }
                                }
                            },
                            onUpdatePrefs = { viewModel.updateNotificationPrefs(it) }
                        )
                    }

                    composable(SlickoRoutes.HELP_CENTRE) {
                        HelpCentreScreen(
                            tickets = uiState.supportTickets,
                            orderNumbers = uiState.orders.map { it.orderNumber },
                            onBack = { navController.popBackStack() },
                            onTrackOrder = { orderNum ->
                                navController.navigate(SlickoRoutes.orderTracking(orderNum))
                            },
                            onOpenSmartWallet = { navController.navigate(SlickoRoutes.SMART_WALLET) { launchSingleTop = true } },
                            onOpenOrders = {
                                navController.navigate(SlickoRoutes.ORDERS) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onSubmitTicket = { topic, orderNum, subject, msg, channel ->
                                viewModel.submitSupportTicket(topic, orderNum, subject, msg, channel)
                            }
                        )
                    }

                    composable(
                        route = SlickoRoutes.SMART_WALLET,
                        deepLinks = listOf(navDeepLink { uriPattern = "slicko://account/wallet" })
                    ) {
                        SmartWalletScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onTopUpWallet = { amount, via -> viewModel.topUpWallet(amount, via) },
                            onConvertCoinsAtTenToOne = { viewModel.convertCoinsAtTenToOne() },
                            onApplyCoupon = { code -> viewModel.applyCoupon(code) },
                            onRevealScratchCard = { id, reward, label -> viewModel.revealWalletScratchCard(id, reward, label) },
                            onTogglePayLater = { viewModel.togglePayLater(it) },
                            onVerifyAndLinkUpiId = { viewModel.verifyAndSaveDefaultUpiId(it) },
                            onSetDefaultUpiId = { viewModel.setDefaultUpiId(it) },
                            onRemoveLinkedUpiId = { viewModel.removeLinkedUpiId(it) },
                            onTogglePinLock = { viewModel.toggleWalletPinLock(it) },
                            onToggleCashbackShield = { viewModel.toggleCashbackAutoCreditShield(it) },
                            onSelectBankOffer = { viewModel.selectBankOffer(it) },
                            onShopEligibleCategories = {
                                viewModel.applyPresetCategorySearch("Fashion")
                                navController.navigate(SlickoRoutes.SEARCH)
                            },
                            onGoToCheckout = {
                                viewModel.clearBuyNow()
                                navController.navigate(SlickoRoutes.CHECKOUT)
                            },
                            onFeedback = { viewModel.showToast(it) }
                        )
                    }

                    composable(SlickoRoutes.ADMIN_GEO) {
                        AdminLogisticsScreen(
                            onBack = { navController.popBackStack() },
                            commissionSlabs = uiState.commissionSlabs,
                            activeAdminRole = uiState.activeAdminRole,
                            onUpdateCommissionSlab = { group, delta -> viewModel.updateCommissionSlab(group, delta) },
                            onSwitchAdminRole = { role -> viewModel.switchAdminRole(role) }
                        )
                    }

                    composable(SlickoRoutes.COMPARE) {
                        val comparedProducts = remember(uiState.compareSlugs, uiState.products) {
                            uiState.compareSlugs.mapNotNull { uiState.productBySlug(it) }
                        }
                        CompareMatrixScreen(
                            products = comparedProducts,
                            deliveryBadge = uiState.deliveryPromise.shortExpressBadge,
                            pinCode = uiState.selectedPinCode,
                            pinnedCoords = uiState.pinnedCoords,
                            onBack = { navController.popBackStack() },
                            onRemoveProduct = { slug -> viewModel.toggleCompareProduct(slug) },
                            onClearAll = { viewModel.clearCompare() },
                            onOpenProduct = { slug ->
                                viewModel.recordProductViewed(slug)
                                navController.navigate(SlickoRoutes.productDetail(slug))
                            },
                            onAddToCart = { product -> viewModel.addToCart(product) }
                        )
                    }

                    composable(SlickoRoutes.SELLER_PORTAL) {
                        SellerPortalScreen(
                            uiState = uiState,
                            onUpdateOnboarding = { name, gstin, addr ->
                                viewModel.updateSellerProfileOnboarding(name, gstin, addr)
                            },
                            onAddListing = { title, cat, price, stock, sponsored ->
                                viewModel.addSellerPortalListing(title, cat, price, stock, sponsored)
                            },
                            onToggleSponsored = { viewModel.toggleSellerListingSponsored(it) },
                            onRestockListing = { id, delta -> viewModel.restockSellerListing(id, delta) },
                            onAdvanceOrderStage = { viewModel.advanceSellerOrderStage(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = SlickoRoutes.GIFT_MODE,
                        deepLinks = listOf(navDeepLink { uriPattern = "slicko://gift-mode" })
                    ) {
                        GiftModeScreen(
                            products = uiState.products,
                            giftOptions = uiState.giftOptions,
                            onToggleGiftWrap = { enabled -> viewModel.updateGiftOptions(enabled, null, null) },
                            onOpenProduct = { slug ->
                                viewModel.recordProductViewed(slug)
                                navController.navigate(SlickoRoutes.productDetail(slug))
                            },
                            onAddToCart = { product -> viewModel.addToCart(product) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = SlickoRoutes.WARDROBE,
                        deepLinks = listOf(navDeepLink { uriPattern = "slicko://account/wardrobe" })
                    ) {
                        VirtualWardrobeScreen(
                            orders = uiState.orders,
                            catalog = uiState.products,
                            onOpenProduct = { slug ->
                                viewModel.recordProductViewed(slug)
                                navController.navigate(SlickoRoutes.productDetail(slug))
                            },
                            onAddToCart = { product -> viewModel.addToCart(product) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = SlickoRoutes.SHARED_LOOK,
                        arguments = listOf(navArgument("token") { type = NavType.StringType }),
                        deepLinks = listOf(navDeepLink { uriPattern = "slicko://shared-look/{token}" })
                    ) { entry ->
                        val token = entry.arguments?.getString("token").orEmpty()
                        val session = uiState.sharedLookSessions[token]
                            ?: uiState.sharedLookSessions[uiState.activeSharedLookToken]
                            ?: SlickoFashionData.defaultSharedLookSession(uiState.products)
                        SharedLookScreen(
                            session = session,
                            onVoteItem = { prodSlug, isLove ->
                                viewModel.voteOnSharedLookItem(session.token, prodSlug, isLove)
                            },
                            onPostComment = { author, note ->
                                viewModel.addSharedLookComment(session.token, author, note)
                            },
                            onOpenProduct = { slug ->
                                viewModel.recordProductViewed(slug)
                                navController.navigate(SlickoRoutes.productDetail(slug))
                            },
                            onBack = { navController.popBackStack() },
                            isCloudSignedIn = uiState.cloudUserUid != null,
                            isCloudSyncing = uiState.isCloudSyncing,
                            isTokenSyncedToCloud = session.token in uiState.syncedSharedLookTokens,
                            onGoogleAuthSuccess = { viewModel.onGoogleAuthSuccess(it) },
                            onGoogleAuthError = { viewModel.showToast(it) },
                            onSyncPollToCloud = { viewModel.publishSharedLookToCloud(session.token) },
                            onJoinPollByToken = { joinCode ->
                                viewModel.joinCloudSharedLookPoll(joinCode)
                            }
                        )
                    }

                    composable(
                        route = SlickoRoutes.SNAP_TO_SHOP,
                        deepLinks = listOf(navDeepLink { uriPattern = "slicko://snap-to-shop" })
                    ) {
                        SnapToShopScreen(
                            catalog = uiState.products,
                            visualSearchState = uiState.visualSearchState,
                            onAnalyzeBitmap = { bmp, hint ->
                                viewModel.analyzePhotoForVisualSearch(bmp, hint)
                            },
                            onResetVisualSearch = { viewModel.resetVisualSearch() },
                            onOpenProduct = { slug ->
                                viewModel.recordProductViewed(slug)
                                navController.navigate(SlickoRoutes.productDetail(slug))
                            },
                            onAddToCart = { product -> viewModel.addToCart(product) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = SlickoRoutes.TRIAL_BAG,
                        deepLinks = listOf(navDeepLink { uriPattern = "slicko://trial-bag" })
                    ) {
                        TryBeforeYouBuyScreen(
                            session = uiState.trialBagSession,
                            deliveryPromise = uiState.deliveryPromise,
                            catalog = uiState.products,
                            onAddProductToTrialBag = { product -> viewModel.addToTrialBag(product) },
                            onRemoveFromTrialBag = { slug -> viewModel.removeFromTrialBag(slug) },
                            onSelectSlot = { slot -> viewModel.selectTrialSlot(slot) },
                            onBookTrialBag = { viewModel.bookTrialBag() },
                            onAdvanceTrialStage = { viewModel.advanceTrialBagStage() },
                            onToggleKeepItem = { slug, kept -> viewModel.toggleTrialItemKept(slug, kept) },
                            onCompleteTrialSettlement = { viewModel.completeTrialSettlement() },
                            onResetTrialBag = { viewModel.resetTrialBag() },
                            onOpenProduct = { slug ->
                                viewModel.recordProductViewed(slug)
                                navController.navigate(SlickoRoutes.productDetail(slug))
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = SlickoRoutes.LIVE_DROPS,
                        deepLinks = listOf(navDeepLink { uriPattern = "slicko://live-drops" })
                    ) {
                        LiveDropsScreen(
                            catalog = uiState.products,
                            userName = uiState.userProfile.name,
                            onGrabDealToCart = { product, flashPrice ->
                                viewModel.grabLiveDropToCart(product, flashPrice)
                            },
                            onBuyNowDeal = { product, flashPrice ->
                                viewModel.buyNowLiveDrop(product, flashPrice)
                                navController.navigate(SlickoRoutes.CHECKOUT)
                            },
                            onApplyDropCoupon = { code -> viewModel.applyCoupon(code) },
                            onOpenProduct = { slug ->
                                viewModel.recordProductViewed(slug)
                                navController.navigate(SlickoRoutes.productDetail(slug))
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }

            if (showAiCopilot) {
                SlickoAiCopilotSheet(
                    messages = uiState.copilotMessages,
                    aiState = uiState.copilotState,
                    onSendPrompt = { viewModel.sendCopilotMessage(it) },
                    onExecuteAction = { tag ->
                        viewModel.executeCopilotAction(tag)
                        if (tag == "APPLY_COUPON" || tag == "ADD_GYM_KIT") {
                            showAiCopilot = false
                            navController.navigate(SlickoRoutes.CART) { launchSingleTop = true }
                        } else if (tag == "TRACK_ORDER") {
                            showAiCopilot = false
                            uiState.orders.firstOrNull()?.let { latest ->
                                navController.navigate(SlickoRoutes.orderTracking(latest.orderNumber))
                            }
                        }
                    },
                    onDismiss = { showAiCopilot = false },
                    catalog = uiState.products,
                    tripPackerState = uiState.tripPackerState,
                    onGenerateTripPlan = { dest, days, budget, vibe ->
                        viewModel.generateTripCapsulePlan(dest, days, budget, vibe)
                    },
                    onAddTripItemsToCart = { slugs ->
                        viewModel.addTripCapsuleItemsToCart(slugs)
                        navController.navigate(SlickoRoutes.CART) { launchSingleTop = true }
                    },
                    onOpenProduct = { slug ->
                        viewModel.recordProductViewed(slug)
                        navController.navigate(SlickoRoutes.productDetail(slug))
                    }
                )
            }

            if (showShakeSupport) {
                ShakeToSupportSheet(
                    latestOrder = uiState.orders.firstOrNull(),
                    onOpenAiCopilot = {
                        showShakeSupport = false
                        showAiCopilot = true
                    },
                    onOpenOrderTracking = { num ->
                        showShakeSupport = false
                        navController.navigate(SlickoRoutes.orderTracking(num))
                    },
                    onScheduleCallback = {
                        showShakeSupport = false
                        viewModel.showToast("Priority Bengaluru support callback booked for next 5 mins!")
                    },
                    onDismiss = { showShakeSupport = false }
                )
            }

            if (showSmartWallet) {
                SmartWalletSheet(
                    uiState = uiState,
                    onTopUpWallet = { amount, via -> viewModel.topUpWallet(amount, via) },
                    onConvertCoins = { viewModel.convertCoinsToCash() },
                    onApplyCoupon = { code -> viewModel.applyCoupon(code) },
                    onRevealScratchCard = { id, reward, label -> viewModel.revealWalletScratchCard(id, reward, label) },
                    onTogglePayLater = { viewModel.togglePayLater(it) },
                    onVerifyAndSaveUpiId = { viewModel.verifyAndSaveDefaultUpiId(it) },
                    onUpiQuickFeedback = { viewModel.showToast(it) },
                    onTogglePinLock = { viewModel.toggleWalletPinLock(it) },
                    onSelectBankOffer = { viewModel.selectBankOffer(it) },
                    onDismiss = { showSmartWallet = false }
                )
            }

            if (showGlobalNotifications) {
                NotificationControlCenterSheet(
                    prefs = uiState.notificationPrefs,
                    onUpdate = { viewModel.updateNotificationPrefs(it) },
                    onDismiss = { showGlobalNotifications = false }
                )
            }
        }
    }
    }
}
