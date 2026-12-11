package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.ai.AiReviewSummaryResult
import com.example.ai.AiTripCapsulePlan
import com.example.ai.SlickoAiRepository
import com.example.ai.VisualSearchMatchResult
import com.example.data.api.CreateOrderRequest
import com.example.data.cloud.SlickoCloudRepository
import com.example.data.cloud.authStateFlow
import com.example.data.api.SlickoApiClient
import com.example.data.catalog.SlickoCatalogData
import com.example.data.catalog.SmartWalletData
import com.example.data.catalog.SupportAndAlertsData
import com.example.data.fashion.FitPreferences
import com.example.data.fashion.GiftOptions
import com.example.data.fashion.OutfitBundlePiece
import com.example.data.fashion.PreferredFit
import com.example.data.fashion.SharedLookComment
import com.example.data.fashion.SharedLookSession
import com.example.data.fashion.SharedLookVoteItem
import com.example.data.fashion.ShopOccasion
import com.example.data.fashion.SizeInclusiveTag
import com.example.data.fashion.SlickoFashionData
import com.example.data.fashion.TrialBagSession
import com.example.data.fashion.TrialBagStage
import com.example.data.fashion.TryBeforeYouBuyData
import com.example.data.geo.DeliveryPromiseResult
import com.example.data.geo.GeoPoint
import com.example.data.geo.SlickoGeoEngine
import com.example.data.i18n.AppLanguage
import com.example.data.marketplace.AdminRole
import com.example.data.marketplace.CommissionSlab
import com.example.data.marketplace.ProductQuestion
import com.example.data.marketplace.QaAuthorRole
import com.example.data.marketplace.SellerDispatchOrder
import com.example.data.marketplace.SellerPortalListing
import com.example.data.marketplace.SellerSettlementStatement
import com.example.data.marketplace.SlickoMarketplaceData
import com.example.data.model.Address
import com.example.data.model.AiChatMessage
import com.example.data.model.AiTaskState
import com.example.data.model.CartItem
import com.example.data.model.CashTransaction
import com.example.data.model.DeliverySpeed
import com.example.data.model.NotificationPreferences
import com.example.data.model.Order
import com.example.data.model.OrderItemSummary
import com.example.data.model.OrderServiceAction
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethodType
import com.example.data.model.PriceBreakdown
import com.example.data.model.PriceSniperRule
import com.example.data.model.Product
import com.example.data.model.SearchFilterState
import com.example.data.model.SlickoNotification
import com.example.data.model.SortOption
import com.example.data.model.StockStatus
import com.example.data.model.SubscriptionPlan
import com.example.data.model.SupportTicket
import com.example.data.model.TeamDealState
import com.example.data.model.TrackingStep
import com.example.data.model.UserProfile
import com.example.data.model.formatInr
import com.example.data.persistence.AccountAuthResult
import com.example.data.persistence.SlickoAccountVault
import com.example.data.persistence.SlickoPreferencesStore
import com.example.widget.SlickoWidgetSnapshot
import com.example.widget.SlickoWidgetSync
import com.google.firebase.Firebase
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private const val VM_AI_TAG = "SlickoViewModelAI"

data class ToastEvent(
    val id: Long = System.currentTimeMillis(),
    val message: String,
    val actionLabel: String? = null,
    val actionRoute: String? = null
)

data class SlickoUiState(
    val isDarkMode: Boolean = false,
    val isSettingsLoaded: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val isAuthenticated: Boolean = false,
    val hasRegisteredAccounts: Boolean = false,
    val authLoading: Boolean = false,
    val authError: String? = null,
    val authSuggestCreateAccount: Boolean = false,
    val authSuggestSignIn: Boolean = false,
    val authToken: String = "",
    val useOfflineFallback: Boolean = true,
    val selectedPinCode: String = "560041",
    val selectedCity: String = "Bengaluru",
    val pinnedCoords: GeoPoint? = null,
    val pinnedAreaName: String = "Jayanagar 4th Block",
    val pinnedLandmark: String = "Near BDA Complex Gate 2",
    val userProfile: UserProfile = UserProfile(),
    val products: List<Product> = SlickoCatalogData.products,
    val cartItems: List<CartItem> = SlickoCatalogData.initialCartItems,
    val appliedCoupon: String? = null,
    val couponError: String? = null,
    val wishlistSlugs: Set<String> = SlickoCatalogData.initialWishlistSlugs,
    val addresses: List<Address> = SlickoCatalogData.defaultAddresses,
    val selectedAddressId: String = SlickoCatalogData.defaultAddresses.first().id,
    val deliverySpeed: DeliverySpeed = DeliverySpeed.STANDARD,
    val selectedPaymentMethod: PaymentMethodType = PaymentMethodType.UPI,
    val upiId: String = "",
    val isUpiVerified: Boolean = false,
    val orders: List<Order> = SlickoCatalogData.initialOrders,
    val searchFilters: SearchFilterState = SearchFilterState(),
    val recentSearches: List<String> = listOf("Nike Air Force 1", "boAt Airdopes", "Sneakers", "Terracotta Shirt"),
    val dealsCountdownSeconds: Int = (4 * 3600) + (12 * 60) + 33,
    val isRefreshingOrder: Boolean = false,
    val isPlacingOrder: Boolean = false,
    val toast: ToastEvent? = null,
    // Feature Prompts 1-6 state
    val recentlyViewedSlugs: List<String> = listOf("nike-air-force-1", "boat-airdopes-141", "levis-terracotta-overshirt"),
    val upcomingDropNotifyIds: Set<String> = emptySet(),
    val compareSlugs: List<String> = emptyList(),
    val wishlistBoards: Map<String, Set<String>> = SlickoCatalogData.initialWishlistBoards,
    val priceDropAlertSlugs: Set<String> = setOf("nike-air-force-1", "boat-airdopes-141"),
    val selectedBankOfferId: String? = null,
    val slickoCashBalanceInr: Int = 650,
    val redeemSlickoCash: Boolean = false,
    val cashTransactions: List<CashTransaction> = SmartWalletData.defaultActivityLedger,
    val orderServiceActions: Map<String, OrderServiceAction> = emptyMap(),
    val notificationPrefs: NotificationPreferences = NotificationPreferences(),
    // Next-Gen 20 Capabilities state
    val express60MinEnabled: Boolean = false,
    val dailyStreakDays: Int = 3,
    val checkedInToday: Boolean = false,
    val slickoCoins: Int = 180,
    val upiAutoPayEnabled: Boolean = false,
    val claimedScratchOrderNumbers: Set<String> = emptySet(),
    val priceSnipers: Map<String, PriceSniperRule> = mapOf(
        "nike-air-force-1" to PriceSniperRule("nike-air-force-1", 2499, autoBuyViaUpiAutoPay = false)
    ),
    val subscriptions: List<SubscriptionPlan> = listOf(
        SubscriptionPlan(
            id = "sub_serum_30",
            productSlug = "minimalist-vitamin-c-serum",
            title = "Minimalist 10% Vitamin C Serum",
            cadenceDays = 30,
            nextDeliveryLabel = "Next auto-delivery: 08 Jan 2027",
            isPaused = false,
            pricePerDeliveryInr = 629,
            drawableRes = R.drawable.img_prod_lifestyle_1796796096628
        )
    ),
    val teamDeals: Map<String, TeamDealState> = emptyMap(),
    val isNetworkOffline: Boolean = false,
    val offlinePendingSyncCount: Int = 0,
    val copilotMessages: List<AiChatMessage> = listOf(
        AiChatMessage(
            id = "welcome_ai",
            isUser = false,
            text = "Namaste! I'm Slicko AI Co-Pilot powered by Gemini. Ask me to build a ₹5,000 gym starter kit, compare sneakers, apply the best coupon, or track your Bengaluru order."
        )
    ),
    val copilotState: AiTaskState<String> = AiTaskState.Idle,
    val reviewSummaryStates: Map<String, AiTaskState<AiReviewSummaryResult>> = emptyMap(),
    val stylistNoteStates: Map<String, AiTaskState<String>> = emptyMap(),
    // Smart Wallet 10-Feature Hub state
    val payLaterEnabled: Boolean = false,
    val payLaterLimitInr: Int = 5000,
    val payLaterDueInr: Int = 0,
    val walletPinLockEnabled: Boolean = true,
    val cashbackAutoCreditShieldEnabled: Boolean = true,
    val revealedWalletScratchIds: Set<String> = emptySet(),
    val linkedUpiIds: List<String> = SmartWalletData.defaultLinkedUpiIds,
    val collectedVoucherCodes: Set<String> = setOf("CASHBACK100", "SLICKO10"),
    // Separate Buy Now direct checkout item (never alters persistent cartItems)
    val buyNowItem: CartItem? = null,
    // Interactive Notifications & Help Centre Tickets
    val notifications: List<SlickoNotification> = SupportAndAlertsData.defaultNotifications,
    val supportTickets: List<SupportTicket> = SupportAndAlertsData.initialSupportTickets,
    // Multi-Vendor Marketplace & Flipkart-Grade Upgrade state
    val selectedSellerByProduct: Map<String, String> = emptyMap(),
    val savedForLaterItems: List<CartItem> = emptyList(),
    val customProductQuestions: Map<String, List<ProductQuestion>> = emptyMap(),
    val upvotedQuestionIds: Set<String> = emptySet(),
    val helpfulReviewIds: Set<String> = emptySet(),
    val sellerBusinessName: String = "Kashi Handloom House",
    val sellerGstin: String = "29AAACK4821B1Z4",
    val sellerPickupAddress: String = "4th Block, Jayanagar, Bengaluru 560041",
    val sellerListings: List<SellerPortalListing> = SlickoMarketplaceData.initialSellerListings,
    val sellerDispatchOrders: List<SellerDispatchOrder> = SlickoMarketplaceData.initialSellerDispatchOrders,
    val sellerSettlements: List<SellerSettlementStatement> = SlickoMarketplaceData.defaultSettlementStatements,
    val commissionSlabs: List<CommissionSlab> = SlickoMarketplaceData.defaultCommissionSlabs,
    val activeAdminRole: AdminRole = AdminRole.SUPER_ADMIN,
    // Fashion & Social Commerce Differentiators state
    val appLanguage: AppLanguage = AppLanguage.EN,
    val isLiteMode: Boolean = false,
    val fitPreferences: FitPreferences = FitPreferences(),
    val giftOptions: GiftOptions = GiftOptions(),
    val sharedLookSessions: Map<String, SharedLookSession> = mapOf(
        "SLK-LOOK-2026" to SlickoFashionData.defaultSharedLookSession(SlickoCatalogData.products)
    ),
    val activeSharedLookToken: String = "SLK-LOOK-2026",
    val backInStockAlertKeys: Set<String> = emptySet(),
    // 7-Feature Additive Upgrade state (Snap-to-Shop, Trip Packer, Trial Bag, Cloud Sync)
    val visualSearchState: AiTaskState<VisualSearchMatchResult> = AiTaskState.Idle,
    val tripPackerState: AiTaskState<AiTripCapsulePlan> = AiTaskState.Idle,
    val trialBagSession: TrialBagSession = TrialBagSession(),
    val cloudUserUid: String? = null,
    val cloudUserEmail: String? = null,
    val cloudSyncStatus: String = "Local Mode • Sign in with Google for Cloud Sync",
    val isCloudSyncing: Boolean = false,
    val syncedSharedLookTokens: Set<String> = emptySet()
) {
    val totalCartCount: Int get() = cartItems.sumOf { it.quantity }

    val activeCheckoutItems: List<CartItem>
        get() = buyNowItem?.let { listOf(it) } ?: cartItems

    val unreadNotificationCount: Int
        get() = notifications.count { it.isUnread }

    val selectedAddress: Address
        get() = addresses.firstOrNull { it.id == selectedAddressId } ?: addresses.first()

    val deliveryPromise: DeliveryPromiseResult
        get() = SlickoGeoEngine.resolveDeliveryPromise(selectedPinCode, pinnedCoords)

    val isSameDayDeliveryEligible: Boolean
        get() = deliveryPromise.isExpress60MinEligible

    val deliveryPromiseBadge: String
        get() = when {
            deliveryPromise.isExpress60MinEligible -> "⚡ ~${deliveryPromise.etaMinutes} mins • ${deliveryPromise.nearestHub.neighborhood}"
            else -> "Standard • ${deliveryPromise.nearestHub.neighborhood} Hub"
        }

    fun productBySlug(slug: String): Product? = products.firstOrNull { it.slug == slug }

    val hasOutOfStockInCart: Boolean
        get() = cartItems.any { item ->
            productBySlug(item.productSlug)?.stockStatus == StockStatus.OUT_OF_STOCK
        }

    fun calculatePriceBreakdown(
        includePaymentCodFee: Boolean = false,
        useBuyNowIfActive: Boolean = false
    ): PriceBreakdown {
        val items = if (useBuyNowIfActive && buyNowItem != null) listOf(buyNowItem) else cartItems
        var mrpTotal = 0
        var subtotal = 0
        var eligibleCashbackSubtotal = 0
        var hasIneligibleItems = false
        var serviceAddOnsTotal = 0
        var exchangeDiscountTotal = 0
        items.forEach { item ->
            val p = productBySlug(item.productSlug)
            if (p != null) {
                val unitPrice = item.sellerUnitPriceInr ?: p.unitPriceForColor(item.selectedColor)
                val unitMrp = p.mrpForColor(item.selectedColor).coerceAtLeast(unitPrice)
                val lineTotal = unitPrice * item.quantity
                mrpTotal += unitMrp * item.quantity
                subtotal += lineTotal
                serviceAddOnsTotal += item.serviceAddOnTotalInr * item.quantity
                exchangeDiscountTotal += item.exchangeCreditInr
                if (p.isCashbackEligibleCategory) {
                    eligibleCashbackSubtotal += lineTotal
                } else {
                    hasIneligibleItems = true
                }
            }
        }
        val mrpDiscount = (mrpTotal - subtotal).coerceAtLeast(0)
        val effectiveBase = (subtotal + serviceAddOnsTotal - exchangeDiscountTotal).coerceAtLeast(0)
        val couponDiscount = when (appliedCoupon) {
            "SLICKO10" -> if (effectiveBase > 0) 250.coerceAtMost(effectiveBase) else 0
            "CASHBACK100" -> if (effectiveBase >= 500) 100.coerceAtMost(effectiveBase) else 0
            "FIRST200" -> if (effectiveBase >= 1500) 200.coerceAtMost(effectiveBase) else 0
            "UPI50" -> if (effectiveBase >= 500) 50.coerceAtMost(effectiveBase) else 0
            "WATCH45" -> if (effectiveBase >= 1000) 300.coerceAtMost(effectiveBase) else 0
            "SCENT45" -> if (effectiveBase >= 999) 350.coerceAtMost(effectiveBase) else 0
            "ROYALWED15" -> if (effectiveBase >= 1999) (effectiveBase * 15 / 100).coerceAtMost(500) else 0
            else -> 0
        }
        val bankOffer = SlickoCatalogData.bankOffers.firstOrNull { it.id == selectedBankOfferId }
        val bankDiscount = if (bankOffer != null && effectiveBase >= bankOffer.minSpendInr) {
            bankOffer.discountInr.coerceAtMost((effectiveBase - couponDiscount).coerceAtLeast(0))
        } else 0

        val deliveryFee = if (subtotal == 0 || (deliverySpeed == DeliverySpeed.EXPRESS && subtotal >= 3000)) 0 else deliverySpeed.feeInr
        val codFee = if (includePaymentCodFee && selectedPaymentMethod == PaymentMethodType.COD && subtotal > 0) 40 else 0
        val giftWrapFee = if (giftOptions.isGift && subtotal > 0) giftOptions.wrapFeeInr else 0
        val taxable = (effectiveBase - couponDiscount - bankDiscount).coerceAtLeast(0)
        val gst = (taxable * 0.18).roundToInt()
        val preCashTotal = taxable + gst + deliveryFee + codFee + giftWrapFee
        val cashUsed = if (redeemSlickoCash && preCashTotal > 0) {
            slickoCashBalanceInr.coerceAtMost(preCashTotal)
        } else 0
        val grandTotal = (preCashTotal - cashUsed).coerceAtLeast(0)
        val totalSavings = mrpDiscount + exchangeDiscountTotal + couponDiscount + bankDiscount + cashUsed

        return PriceBreakdown(
            mrpTotalInr = mrpTotal,
            subtotalInr = subtotal,
            mrpDiscountInr = mrpDiscount,
            couponCode = appliedCoupon,
            couponDiscountInr = couponDiscount,
            bankDiscountInr = bankDiscount,
            slickoCashUsedInr = cashUsed,
            deliveryFeeInr = deliveryFee,
            codFeeInr = codFee,
            gstInr = gst,
            grandTotalInr = grandTotal,
            totalSavingsInr = totalSavings,
            eligibleCashbackSubtotalInr = eligibleCashbackSubtotal,
            hasIneligibleItems = hasIneligibleItems,
            serviceAddOnsTotalInr = serviceAddOnsTotal,
            exchangeDiscountInr = exchangeDiscountTotal,
            giftWrapFeeInr = giftWrapFee
        )
    }

    fun filteredProducts(): List<Product> {
        val f = searchFilters
        val q = f.query.trim().lowercase()
        val matched = products.filter { p ->
            val matchesQuery = q.isBlank() ||
                p.title.lowercase().contains(q) ||
                p.brand.lowercase().contains(q) ||
                p.category.lowercase().contains(q) ||
                p.tags.any { it.lowercase().contains(q) }

            val matchesCategory = f.selectedCategories.isEmpty() ||
                f.selectedCategories.any { cat ->
                    p.category.equals(cat, ignoreCase = true) ||
                        (cat.equals("Fashion", ignoreCase = true) && (p.category.equals("Footwear", ignoreCase = true) || p.category.equals("Kids", ignoreCase = true))) ||
                        (cat.equals("Gadgets", ignoreCase = true) && p.category.equals("Electronics", ignoreCase = true)) ||
                        (cat.equals("Bags", ignoreCase = true) && p.category.equals("Sports", ignoreCase = true)) ||
                        (cat.equals("Perfumes", ignoreCase = true) && p.category.equals("Beauty", ignoreCase = true)) ||
                        p.tags.any { it.equals(cat, ignoreCase = true) }
                }

            val matchesPrice = when (f.selectedPriceRangeId) {
                "0_1000" -> p.priceInr <= 1000
                "1000_3000" -> p.priceInr in 1000..3000
                "3000_5000" -> p.priceInr in 3000..5000
                "5000_plus" -> p.priceInr >= 5000
                else -> p.priceInr in f.minPriceInr..f.maxPriceInr
            }

            val matchesBrand = f.selectedBrands.isEmpty() ||
                f.selectedBrands.any { it.equals(p.brand, ignoreCase = true) }

            val matchesSize = f.selectedSizes.isEmpty() ||
                f.selectedSizes.any { size -> p.sizes.any { it.equals(size, ignoreCase = true) } }

            val matchesAssured = !f.onlySlickoAssured || SlickoMarketplaceData.isProductSlickoAssured(p)

            val selectedOccasion = f.occasionSlug?.let { slug ->
                ShopOccasion.entries.firstOrNull { it.slug == slug }
            }
            val matchesOccasion = selectedOccasion == null || SlickoFashionData.matchesOccasion(p, selectedOccasion)

            val selectedInclusive = f.sizeInclusiveTag?.let { name ->
                SizeInclusiveTag.entries.firstOrNull { it.name == name }
            }
            val matchesInclusive = selectedInclusive == null || SlickoFashionData.matchesSizeInclusive(p, selectedInclusive)

            matchesQuery && matchesCategory && matchesPrice && matchesBrand && matchesSize &&
                matchesAssured && matchesOccasion && matchesInclusive
        }

        val sorted = when (f.sortOption) {
            SortOption.FEATURED -> {
                val sponsored = matched.filter { SlickoMarketplaceData.isProductSponsored(it) }.take(2)
                val sponsoredSlugs = sponsored.map { it.slug }.toSet()
                sponsored + matched.filterNot { it.slug in sponsoredSlugs }
            }
            SortOption.PRICE_LOW_HIGH -> matched.sortedBy { it.priceInr }
            SortOption.PRICE_HIGH_LOW -> matched.sortedByDescending { it.priceInr }
            SortOption.TOP_RATED -> matched.sortedByDescending { it.rating }
            SortOption.DISCOUNT -> matched.sortedByDescending { it.discountPercent }
        }
        return sorted
    }
}

class SlickoViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsStore = SlickoPreferencesStore(application.applicationContext)
    private val accountVault = SlickoAccountVault(application.applicationContext)
    private val _uiState = MutableStateFlow(SlickoUiState())
    val uiState: StateFlow<SlickoUiState> = _uiState.asStateFlow()

    private val apiClient = SlickoApiClient(tokenProvider = { _uiState.value.authToken })
    private val aiRepository = SlickoAiRepository()
    private val cloudRepository by lazy { SlickoCloudRepository(getApplication()) }
    private val copilotHistory = mutableListOf<Content>()
    private var userCloudListenerJob: Job? = null
    private var sharedLookCloudListenerJob: Job? = null

    init {
        viewModelScope.launch {
            val hasAccounts = accountVault.hasAnyRegisteredAccounts()
            _uiState.update { it.copy(hasRegisteredAccounts = hasAccounts) }
        }

        viewModelScope.launch {
            prefsStore.settingsFlow.collect { saved ->
                _uiState.update { state ->
                    val base = state.copy(
                        isSettingsLoaded = true,
                        isDarkMode = saved.isDarkMode,
                        hasCompletedOnboarding = saved.hasCompletedOnboarding,
                        isAuthenticated = saved.isAuthenticated,
                        authToken = saved.authToken,
                        selectedPinCode = saved.selectedPinCode,
                        selectedCity = saved.selectedCity,
                        useOfflineFallback = saved.useOfflineFallback,
                        userProfile = saved.userProfile,
                        wishlistSlugs = saved.wishlistSlugs ?: state.wishlistSlugs,
                        recentSearches = saved.recentSearches,
                        appLanguage = saved.appLanguage,
                        isLiteMode = saved.isLiteMode,
                        fitPreferences = saved.fitPreferences
                    )
                    if (saved.isAuthenticated && saved.userProfile.name.isNotBlank()) {
                        applyProfilePersonalization(base, saved.userProfile)
                    } else {
                        base
                    }
                }
                syncHomeWidget()
            }
        }

        // Safe FirebaseAuth state observer (strictly auth-gated Firestore listeners; safe in JVM unit tests)
        viewModelScope.launch {
            try {
                Firebase.auth.authStateFlow().collect { firebaseUser ->
                    if (firebaseUser != null) {
                        _uiState.update { state ->
                            state.copy(
                                cloudUserUid = firebaseUser.uid,
                                cloudUserEmail = firebaseUser.email ?: state.userProfile.email,
                                cloudSyncStatus = "Connected • ${firebaseUser.email ?: firebaseUser.displayName ?: "Google Cloud"}"
                            )
                        }
                        startUserCloudListener(firebaseUser)
                    } else {
                        stopCloudListeners()
                        _uiState.update { state ->
                            state.copy(
                                cloudUserUid = null,
                                cloudUserEmail = null,
                                isCloudSyncing = false,
                                cloudSyncStatus = "Local Mode • Sign in with Google for Cloud Sync"
                            )
                        }
                    }
                }
            } catch (_: Throwable) {
                // FirebaseApp may not be initialized in standalone JVM unit tests
            }
        }

        // Live ticking Deals of the Day countdown timer
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { state ->
                    val next = if (state.dealsCountdownSeconds > 0) state.dealsCountdownSeconds - 1 else (4 * 3600) + (12 * 60) + 33
                    state.copy(dealsCountdownSeconds = next)
                }
            }
        }
    }

    fun showToast(message: String, actionLabel: String? = null, actionRoute: String? = null) {
        _uiState.update {
            it.copy(toast = ToastEvent(message = message, actionLabel = actionLabel, actionRoute = actionRoute))
        }
    }

    fun clearToast() {
        _uiState.update { it.copy(toast = null) }
    }

    fun toggleDarkMode(enabled: Boolean) {
        _uiState.update { it.copy(isDarkMode = enabled) }
        viewModelScope.launch { prefsStore.setDarkMode(enabled) }
    }

    fun toggleOfflineFallback(enabled: Boolean) {
        _uiState.update { it.copy(useOfflineFallback = enabled) }
        viewModelScope.launch { prefsStore.setOfflineFallback(enabled) }
        showToast(if (enabled) "Standalone Offline Adapter enabled" else "Live Django API mode (10.0.2.2:8000)")
    }

    fun selectDeliveryPin(pin: String, city: String) {
        val resolved = SlickoGeoEngine.resolveDeliveryPromise(pin, null)
        _uiState.update {
            it.copy(
                selectedPinCode = pin,
                selectedCity = city,
                pinnedCoords = resolved.customerCoords,
                pinnedAreaName = resolved.areaName
            )
        }
        viewModelScope.launch { prefsStore.setSelectedPin(pin, city) }
        syncHomeWidget()
        val etaNote = if (resolved.isExpress60MinEligible) {
            "⚡ ~${resolved.etaMinutes} mins from ${resolved.nearestHub.name}"
        } else {
            "Standard delivery via ${resolved.nearestHub.name}"
        }
        showToast("Delivering to $city $pin • $etaNote")
    }

    fun updatePinnedLocation(
        pinCode: String,
        areaName: String,
        coords: GeoPoint,
        landmark: String
    ) {
        val resolved = SlickoGeoEngine.resolveDeliveryPromise(pinCode, coords)
        _uiState.update { state ->
            val updatedAddresses = state.addresses.map { addr ->
                if (addr.id == state.selectedAddressId) {
                    addr.copy(
                        pinCode = pinCode,
                        locality = areaName.ifBlank { addr.locality },
                        landmark = landmark.ifBlank { addr.landmark },
                        latitude = coords.lat,
                        longitude = coords.lng
                    )
                } else addr
            }
            state.copy(
                selectedPinCode = pinCode,
                selectedCity = "Bengaluru",
                pinnedCoords = coords,
                pinnedAreaName = areaName.ifBlank { resolved.areaName },
                pinnedLandmark = landmark.trim(),
                addresses = updatedAddresses
            )
        }
        viewModelScope.launch { prefsStore.setSelectedPin(pinCode, "Bengaluru") }
        syncHomeWidget()
        showToast("Doorstep pin saved ($pinCode) • ${resolved.fullExpressPromise}")
    }

    // Onboarding & Real Account Authentication (No Demo Login)
    private fun applyProfilePersonalization(
        state: SlickoUiState,
        profile: UserProfile
    ): SlickoUiState {
        val fullName = profile.name.trim().ifBlank { "Shopper" }
        val firstName = profile.firstName
        val phone = profile.phone.trim().ifBlank { "+91 98765 43210" }
        val personalUpi = profile.defaultUpiHandle
        val previousName = state.userProfile.name

        val personalizedAddresses = state.addresses.map { addr ->
            if (addr.id == "addr_1" || addr.id == "addr_2" || addr.fullName == "Slicko Member" || addr.fullName == previousName) {
                addr.copy(fullName = fullName, phone = phone)
            } else addr
        }
        val primaryAddr = personalizedAddresses.firstOrNull { it.id == state.selectedAddressId }
            ?: personalizedAddresses.first()

        val personalizedOrders = state.orders.map { order ->
            val updatedAddr = if (order.address.id == "addr_1" || order.address.id == "addr_2" || order.address.fullName == "Slicko Member" || order.address.fullName == previousName) {
                order.address.copy(fullName = fullName, phone = phone)
            } else order.address
            val updatedPayment = if (order.paymentMethodLabel.startsWith("UPI • ")) {
                "UPI • $personalUpi"
            } else order.paymentMethodLabel
            val updatedSteps = order.trackingSteps.map { step ->
                if (step.stage == "Delivered" && (step.subtitle.contains("Handed directly") || step.subtitle.contains("recipient"))) {
                    step.copy(subtitle = "Handed directly to $fullName")
                } else step
            }
            order.copy(
                address = updatedAddr,
                paymentMethodLabel = updatedPayment,
                trackingSteps = updatedSteps
            )
        }

        val nextUpi = if (state.upiId.isBlank() || state.upiId.startsWith("shopper@")) personalUpi else state.upiId
        val nextLinkedUpis = SmartWalletData.linkedUpiIdsFor(firstName)
        val nextLedger = SmartWalletData.activityLedgerFor(nextUpi)

        val updatedLooks = state.sharedLookSessions.toMutableMap()
        val defaultLook = updatedLooks["SLK-LOOK-2026"]
        if (defaultLook != null) {
            updatedLooks["SLK-LOOK-2026"] = defaultLook.copy(
                title = "${firstName}'s Bengaluru Wedding & Festive Shortlist",
                createdBy = fullName
            )
        }

        val updatedCopilot = state.copilotMessages.map { msg ->
            if (msg.id == "welcome_ai") {
                msg.copy(
                    text = "Namaste $firstName! I'm Slicko AI Co-Pilot powered by Gemini. Ask me to build a ₹5,000 gym starter kit, compare sneakers, apply the best coupon, or track your Bengaluru order."
                )
            } else msg
        }

        return state.copy(
            userProfile = profile,
            addresses = personalizedAddresses,
            selectedAddressId = primaryAddr.id,
            upiId = nextUpi,
            linkedUpiIds = nextLinkedUpis,
            cashTransactions = if (state.cashTransactions == SmartWalletData.defaultActivityLedger) nextLedger else state.cashTransactions,
            orders = personalizedOrders,
            sharedLookSessions = updatedLooks,
            copilotMessages = updatedCopilot
        )
    }

    fun completeOnboarding() {
        _uiState.update { it.copy(hasCompletedOnboarding = true, authError = null) }
        viewModelScope.launch { prefsStore.setOnboardingCompleted(true) }
    }

    fun revisitOnboarding() {
        _uiState.update { it.copy(hasCompletedOnboarding = false, authError = null) }
    }

    fun clearAuthFeedback() {
        _uiState.update {
            it.copy(
                authError = null,
                authSuggestCreateAccount = false,
                authSuggestSignIn = false
            )
        }
    }

    fun registerAccount(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String
    ) {
        if (_uiState.value.authLoading) return
        _uiState.update {
            it.copy(
                authLoading = true,
                authError = null,
                authSuggestCreateAccount = false,
                authSuggestSignIn = false
            )
        }
        viewModelScope.launch {
            when (val result = accountVault.registerAccount(fullName, email, phone, password, confirmPassword)) {
                is AccountAuthResult.Success -> {
                    val account = result.account
                    val profile = UserProfile(
                        name = account.fullName,
                        email = account.email,
                        phone = account.phone,
                        isPremiumMember = true,
                        isVerified = true
                    )
                    val token = "slicko_session_${account.id}_${System.currentTimeMillis()}"
                    _uiState.update { state ->
                        applyProfilePersonalization(
                            state.copy(
                                isAuthenticated = true,
                                hasCompletedOnboarding = true,
                                hasRegisteredAccounts = true,
                                authLoading = false,
                                authError = null,
                                authToken = token
                            ),
                            profile
                        )
                    }
                    prefsStore.setOnboardingCompleted(true)
                    prefsStore.setAuthenticated(true, token)
                    prefsStore.updateProfile(profile)
                    syncHomeWidget()
                    showToast("Welcome to Slicko, ${profile.firstName}! Your account is ready.")
                }
                is AccountAuthResult.Error -> {
                    _uiState.update {
                        it.copy(
                            authLoading = false,
                            authError = result.message,
                            authSuggestCreateAccount = result.suggestCreateAccount,
                            authSuggestSignIn = result.suggestSignIn
                        )
                    }
                }
            }
        }
    }

    fun signInWithEmail(email: String, password: String) {
        if (_uiState.value.authLoading) return
        _uiState.update {
            it.copy(
                authLoading = true,
                authError = null,
                authSuggestCreateAccount = false,
                authSuggestSignIn = false
            )
        }
        viewModelScope.launch {
            when (val result = accountVault.authenticate(email, password)) {
                is AccountAuthResult.Success -> {
                    val account = result.account
                    val profile = UserProfile(
                        name = account.fullName,
                        email = account.email,
                        phone = account.phone,
                        isPremiumMember = true,
                        isVerified = true
                    )
                    val token = "slicko_session_${account.id}_${System.currentTimeMillis()}"
                    _uiState.update { state ->
                        applyProfilePersonalization(
                            state.copy(
                                isAuthenticated = true,
                                hasCompletedOnboarding = true,
                                hasRegisteredAccounts = true,
                                authLoading = false,
                                authError = null,
                                authToken = token
                            ),
                            profile
                        )
                    }
                    prefsStore.setOnboardingCompleted(true)
                    prefsStore.setAuthenticated(true, token)
                    prefsStore.updateProfile(profile)
                    syncHomeWidget()
                    showToast("Welcome back, ${profile.firstName}!")
                }
                is AccountAuthResult.Error -> {
                    _uiState.update {
                        it.copy(
                            authLoading = false,
                            authError = result.message,
                            authSuggestCreateAccount = result.suggestCreateAccount,
                            authSuggestSignIn = result.suggestSignIn
                        )
                    }
                }
            }
        }
    }

    fun logout() {
        stopCloudListeners()
        try {
            Firebase.auth.signOut()
        } catch (_: Throwable) {
            // Safe when FirebaseApp is unavailable in JVM tests
        }
        _uiState.update {
            it.copy(
                isAuthenticated = false,
                authToken = "",
                authError = null,
                authLoading = false,
                cloudUserUid = null,
                cloudUserEmail = null,
                isCloudSyncing = false,
                cloudSyncStatus = "Local Mode • Sign in with Google for Cloud Sync"
            )
        }
        viewModelScope.launch {
            prefsStore.setAuthenticated(false, "")
            val hasAccounts = accountVault.hasAnyRegisteredAccounts()
            _uiState.update { it.copy(hasRegisteredAccounts = hasAccounts) }
        }
    }

    fun updateUserProfile(name: String, email: String, phone: String) {
        val current = _uiState.value.userProfile
        val updated = current.copy(
            name = name.trim().ifBlank { current.name },
            email = email.trim().ifBlank { current.email },
            phone = phone.trim().ifBlank { current.phone }
        )
        _uiState.update { state -> applyProfilePersonalization(state, updated) }
        viewModelScope.launch {
            prefsStore.updateProfile(updated)
            accountVault.updateAccountProfile(updated.email, updated.name, updated.phone)
        }
        showToast("Profile updated for ${updated.name}")
    }

    // Wishlist
    fun toggleWishlist(slug: String) {
        var added = false
        _uiState.update { state ->
            val updated = state.wishlistSlugs.toMutableSet()
            if (updated.contains(slug)) {
                updated.remove(slug)
            } else {
                updated.add(slug)
                added = true
            }
            state.copy(wishlistSlugs = updated)
        }
        viewModelScope.launch { prefsStore.saveWishlist(_uiState.value.wishlistSlugs) }
        showToast(if (added) "Saved to Wishlist" else "Removed from Wishlist")
    }

    fun moveWishlistItemsToCart(slugs: Collection<String>) {
        var moved = 0
        slugs.forEach { slug ->
            val p = _uiState.value.productBySlug(slug)
            if (p != null && p.stockStatus != StockStatus.OUT_OF_STOCK) {
                addToCartInternal(
                    product = p,
                    size = p.sizes.firstOrNull() ?: "Standard",
                    color = p.colors.firstOrNull()?.name ?: "Default",
                    quantity = 1
                )
                moved++
            }
        }
        if (moved > 0) {
            showToast("Added $moved item${if (moved > 1) "s" else ""} to Cart", "View Cart", "cart")
        }
    }

    // Cart
    fun addToCart(
        product: Product,
        size: String = product.sizes.firstOrNull() ?: "Standard",
        color: String = product.colors.firstOrNull()?.name ?: "Default",
        quantity: Int = 1,
        sellerId: String? = null,
        sellerName: String? = null,
        sellerUnitPriceInr: Int? = null,
        serviceAddOnLabels: List<String> = emptyList(),
        serviceAddOnTotalInr: Int = 0,
        exchangeCreditInr: Int = 0
    ) {
        if (product.stockStatus == StockStatus.OUT_OF_STOCK) {
            showToast("Currently out of stock")
            return
        }
        addToCartInternal(
            product = product,
            size = size,
            color = color,
            quantity = quantity,
            sellerId = sellerId,
            sellerName = sellerName,
            sellerUnitPriceInr = sellerUnitPriceInr,
            serviceAddOnLabels = serviceAddOnLabels,
            serviceAddOnTotalInr = serviceAddOnTotalInr,
            exchangeCreditInr = exchangeCreditInr
        )
        showToast("Added to Cart", "View Cart", "cart")
    }

    private fun addToCartInternal(
        product: Product,
        size: String,
        color: String,
        quantity: Int,
        sellerId: String? = null,
        sellerName: String? = null,
        sellerUnitPriceInr: Int? = null,
        serviceAddOnLabels: List<String> = emptyList(),
        serviceAddOnTotalInr: Int = 0,
        exchangeCreditInr: Int = 0
    ) {
        _uiState.update { state ->
            val winningOffer = SlickoMarketplaceData.selectWinningBuyBox(
                product = product,
                selectedColorName = color,
                customerPinCode = state.selectedPinCode,
                customerCoords = state.pinnedCoords,
                preferredSellerId = sellerId ?: state.selectedSellerByProduct[product.slug]
            )
            val resolvedSellerId = sellerId ?: winningOffer.seller.id
            val resolvedSellerName = sellerName ?: winningOffer.seller.businessName
            val resolvedUnitPrice = sellerUnitPriceInr ?: winningOffer.sellingPriceInr

            val existing = state.cartItems.indexOfFirst {
                it.productSlug == product.slug &&
                    it.selectedSize == size &&
                    it.selectedColor == color &&
                    it.sellerId == resolvedSellerId &&
                    it.serviceAddOnLabels == serviceAddOnLabels
            }
            val updated = state.cartItems.toMutableList()
            if (existing >= 0) {
                val current = updated[existing]
                val maxQty = if (product.stockStatus == StockStatus.ONLY_1_LEFT) 1 else 10
                updated[existing] = current.copy(quantity = (current.quantity + quantity).coerceAtMost(maxQty))
            } else {
                updated.add(
                    CartItem(
                        id = "cart_${System.currentTimeMillis()}_${product.slug}",
                        productSlug = product.slug,
                        selectedSize = size,
                        selectedColor = color,
                        quantity = quantity,
                        sellerId = resolvedSellerId,
                        sellerName = resolvedSellerName,
                        sellerUnitPriceInr = resolvedUnitPrice,
                        serviceAddOnLabels = serviceAddOnLabels,
                        serviceAddOnTotalInr = serviceAddOnTotalInr,
                        exchangeCreditInr = exchangeCreditInr,
                        isSavedForLater = false
                    )
                )
            }
            state.copy(
                cartItems = updated,
                offlinePendingSyncCount = if (state.isNetworkOffline) state.offlinePendingSyncCount + 1 else state.offlinePendingSyncCount
            )
        }
    }

    fun updateCartQuantity(itemId: String, delta: Int) {
        _uiState.update { state ->
            val updated = state.cartItems.mapNotNull { item ->
                if (item.id != itemId) item
                else {
                    val product = state.productBySlug(item.productSlug)
                    val maxQty = if (product?.stockStatus == StockStatus.ONLY_1_LEFT) 1 else 10
                    val nextQty = item.quantity + delta
                    if (nextQty <= 0) null else item.copy(quantity = nextQty.coerceAtMost(maxQty))
                }
            }
            state.copy(cartItems = updated)
        }
    }

    fun removeCartItem(itemId: String) {
        _uiState.update { state ->
            state.copy(cartItems = state.cartItems.filterNot { it.id == itemId })
        }
        showToast("Item removed from cart")
    }

    fun moveCartItemToWishlist(itemId: String) {
        val item = _uiState.value.cartItems.firstOrNull { it.id == itemId } ?: return
        _uiState.update { state ->
            state.copy(
                cartItems = state.cartItems.filterNot { it.id == itemId },
                wishlistSlugs = state.wishlistSlugs + item.productSlug
            )
        }
        viewModelScope.launch { prefsStore.saveWishlist(_uiState.value.wishlistSlugs) }
        showToast("Moved to Wishlist")
    }

    fun applyCoupon(rawCode: String) {
        val code = rawCode.trim().uppercase()
        val subtotal = _uiState.value.calculatePriceBreakdown().subtotalInr
        when (code) {
            "SLICKO10" -> {
                _uiState.update { it.copy(appliedCoupon = "SLICKO10", couponError = null, collectedVoucherCodes = it.collectedVoucherCodes + "SLICKO10") }
                showToast("Coupon SLICKO10 applied! Saved ₹250")
            }
            "CASHBACK100" -> {
                _uiState.update { it.copy(appliedCoupon = "CASHBACK100", couponError = null, collectedVoucherCodes = it.collectedVoucherCodes + "CASHBACK100") }
                showToast("CASHBACK100 collected & applied! ₹100 savings active")
            }
            "SCENT45" -> {
                _uiState.update { it.copy(appliedCoupon = "SCENT45", couponError = null, collectedVoucherCodes = it.collectedVoucherCodes + "SCENT45") }
                showToast("SCENT45 applied! Up to 45% OFF Watches & Perfumes")
            }
            "ROYALWED15" -> {
                _uiState.update { it.copy(appliedCoupon = "ROYALWED15", couponError = null, collectedVoucherCodes = it.collectedVoucherCodes + "ROYALWED15") }
                showToast("ROYALWED15 applied! 15% OFF Banarasi Silk Sarees")
            }
            "FIRST200" -> {
                if (subtotal >= 1500) {
                    _uiState.update { it.copy(appliedCoupon = "FIRST200", couponError = null) }
                    showToast("Coupon FIRST200 applied! Saved ₹200")
                } else {
                    _uiState.update { it.copy(couponError = "Add ₹${1500 - subtotal} more to unlock FIRST200") }
                }
            }
            "UPI50" -> {
                if (subtotal >= 500) {
                    _uiState.update { it.copy(appliedCoupon = "UPI50", couponError = null) }
                    showToast("Coupon UPI50 applied! Extra ₹50 off on UPI")
                } else {
                    _uiState.update { it.copy(couponError = "Minimum cart value ₹500 for UPI50") }
                }
            }
            "WATCH45" -> {
                if (subtotal >= 1000) {
                    _uiState.update { it.copy(appliedCoupon = "WATCH45", couponError = null) }
                    showToast("Coupon WATCH45 applied! Extra ₹300 off Watches & Perfumes")
                } else {
                    _uiState.update { it.copy(couponError = "Minimum cart value ₹1,000 for WATCH45") }
                }
            }
            else -> {
                _uiState.update { it.copy(couponError = "Try CASHBACK100, SLICKO10, SCENT45, or ROYALWED15") }
            }
        }
    }

    fun applyVoiceSearchQuery(spokenText: String) {
        val lower = spokenText.lowercase()
        val maxPriceRegex = Regex("""(?:under|below|less than)\s*₹?\s*(\d[\d,]*)""")
        val maxPrice = maxPriceRegex.find(lower)
            ?.groupValues?.getOrNull(1)
            ?.replace(",", "")
            ?.toIntOrNull()

        val ukSizeRegex = Regex("""uk\s*(\d{1,2})""")
        val detectedSize = ukSizeRegex.find(lower)?.groupValues?.getOrNull(1)?.let { "UK $it" }

        val knownBrands = listOf("Nike", "Adidas", "Puma", "Skechers", "boAt", "Levi's", "Samsung", "Skybags")
        val detectedBrands = knownBrands.filter { lower.contains(it.lowercase()) }.toSet()

        val detectedCategories = buildSet {
            if (lower.contains("sneaker") || lower.contains("shoe") || lower.contains("running") || lower.contains("footwear")) add("Footwear")
            if (lower.contains("earbud") || lower.contains("wireless") || lower.contains("charging") || lower.contains("watch") || lower.contains("electronic") || lower.contains("audio")) add("Electronics")
            if (lower.contains("shirt") || lower.contains("fashion")) add("Fashion")
            if (lower.contains("vase") || lower.contains("home")) add("Home")
            if (lower.contains("serum") || lower.contains("beauty")) add("Beauty")
            if (lower.contains("backpack") || lower.contains("bag") || lower.contains("sport")) add("Sports")
        }

        val cleanedQuery = if (detectedCategories.isNotEmpty() || detectedBrands.isNotEmpty()) "" else spokenText.trim()

        _uiState.update {
            it.copy(
                searchFilters = SearchFilterState(
                    query = cleanedQuery,
                    selectedCategories = detectedCategories,
                    selectedBrands = detectedBrands,
                    selectedSizes = if (detectedSize != null) setOf(detectedSize) else emptySet(),
                    minPriceInr = 0,
                    maxPriceInr = (maxPrice ?: 10000).coerceIn(500, 10000)
                )
            )
        }
        commitSearchQuery(spokenText)
        showToast("Voice filters applied: \"$spokenText\"")
    }

    fun applyUnder999Search() {
        _uiState.update {
            it.copy(
                searchFilters = SearchFilterState(
                    query = "",
                    minPriceInr = 0,
                    maxPriceInr = 1000,
                    selectedPriceRangeId = "0_1000"
                )
            )
        }
    }

    fun removeCoupon() {
        _uiState.update { it.copy(appliedCoupon = null, couponError = null) }
    }

    // Search & Filter
    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchFilters = it.searchFilters.copy(query = query)) }
    }

    fun commitSearchQuery(query: String) {
        val clean = query.trim()
        if (clean.isBlank()) return
        val updated = (listOf(clean) + _uiState.value.recentSearches.filterNot { it.equals(clean, true) }).take(8)
        _uiState.update { it.copy(recentSearches = updated) }
        viewModelScope.launch { prefsStore.saveRecentSearches(updated) }
    }

    fun applyPresetCategorySearch(category: String) {
        _uiState.update {
            it.copy(
                searchFilters = SearchFilterState(
                    query = "",
                    selectedCategories = if (category == "All") emptySet() else setOf(category)
                )
            )
        }
    }

    fun applyBrandSearch(brand: String) {
        _uiState.update {
            it.copy(
                searchFilters = SearchFilterState(
                    query = "",
                    selectedBrands = setOf(brand)
                )
            )
        }
    }

    fun updateSearchFilters(newFilters: SearchFilterState) {
        _uiState.update { it.copy(searchFilters = newFilters) }
    }

    fun updateSortOption(sort: SortOption) {
        _uiState.update { it.copy(searchFilters = it.searchFilters.copy(sortOption = sort)) }
    }

    fun resetSearchFilters() {
        _uiState.update {
            it.copy(searchFilters = SearchFilterState(query = it.searchFilters.query))
        }
    }

    // Checkout & Addresses
    fun selectAddress(addressId: String) {
        _uiState.update { it.copy(selectedAddressId = addressId) }
    }

    fun addAddress(
        label: String,
        fullName: String,
        street: String,
        locality: String,
        pinCode: String,
        phone: String,
        landmark: String = "",
        gateInstructions: String = "",
        preferredSlot: String = "Evening (5 PM – 8 PM)"
    ) {
        val newAddress = Address(
            id = "addr_${System.currentTimeMillis()}",
            label = label.ifBlank { "Other" },
            fullName = fullName.ifBlank { _uiState.value.userProfile.name },
            street = street.trim(),
            locality = locality.trim().ifBlank { "Bengaluru" },
            city = "Bengaluru",
            state = "Karnataka",
            pinCode = pinCode.trim().ifBlank { _uiState.value.selectedPinCode },
            phone = phone.trim().ifBlank { _uiState.value.userProfile.phone },
            landmark = landmark.trim(),
            gateInstructions = gateInstructions.trim(),
            preferredSlot = preferredSlot
        )
        _uiState.update {
            it.copy(
                addresses = listOf(newAddress) + it.addresses,
                selectedAddressId = newAddress.id,
                selectedPinCode = newAddress.pinCode
            )
        }
        showToast("Address saved & selected")
    }

    fun setDeliverySpeed(speed: DeliverySpeed) {
        _uiState.update { it.copy(deliverySpeed = speed) }
    }

    fun setPaymentMethod(method: PaymentMethodType) {
        _uiState.update { it.copy(selectedPaymentMethod = method) }
    }

    fun updateUpiId(value: String) {
        _uiState.update { it.copy(upiId = value, isUpiVerified = false) }
    }

    fun verifyUpiId(): Boolean {
        val state = _uiState.value
        val valid = state.upiId.contains("@") && state.upiId.length >= 5
        val holderName = state.userProfile.name.ifBlank { "your Slicko account" }
        val exampleHandle = state.userProfile.defaultUpiHandle
        _uiState.update { it.copy(isUpiVerified = valid) }
        showToast(if (valid) "UPI ID verified for $holderName" else "Enter a valid UPI ID (e.g. $exampleHandle)")
        return valid
    }

    fun startBuyNow(
        product: Product,
        size: String = product.sizes.firstOrNull() ?: "Standard",
        color: String = product.colors.firstOrNull()?.name ?: "Default",
        quantity: Int = 1,
        sellerId: String? = null,
        sellerName: String? = null,
        sellerUnitPriceInr: Int? = null,
        serviceAddOnLabels: List<String> = emptyList(),
        serviceAddOnTotalInr: Int = 0,
        exchangeCreditInr: Int = 0
    ) {
        if (product.stockStatus == StockStatus.OUT_OF_STOCK) {
            showToast("Currently out of stock")
            return
        }
        _uiState.update { state ->
            val winningOffer = SlickoMarketplaceData.selectWinningBuyBox(
                product = product,
                selectedColorName = color,
                customerPinCode = state.selectedPinCode,
                customerCoords = state.pinnedCoords,
                preferredSellerId = sellerId ?: state.selectedSellerByProduct[product.slug]
            )
            state.copy(
                buyNowItem = CartItem(
                    id = "buynow_${System.currentTimeMillis()}_${product.slug}",
                    productSlug = product.slug,
                    selectedSize = size,
                    selectedColor = color,
                    quantity = quantity.coerceIn(1, 10),
                    sellerId = sellerId ?: winningOffer.seller.id,
                    sellerName = sellerName ?: winningOffer.seller.businessName,
                    sellerUnitPriceInr = sellerUnitPriceInr ?: winningOffer.sellingPriceInr,
                    serviceAddOnLabels = serviceAddOnLabels,
                    serviceAddOnTotalInr = serviceAddOnTotalInr,
                    exchangeCreditInr = exchangeCreditInr
                )
            )
        }
    }

    fun clearBuyNow() {
        _uiState.update { it.copy(buyNowItem = null) }
    }

    fun placeOrder(paymentDetailLabel: String, onOrderPlaced: (String) -> Unit) {
        val state = _uiState.value
        val checkoutItems = state.activeCheckoutItems
        val hasOos = checkoutItems.any { state.productBySlug(it.productSlug)?.stockStatus == StockStatus.OUT_OF_STOCK }
        if (checkoutItems.isEmpty() || hasOos || state.isPlacingOrder) return
        val isBuyNowOrder = state.buyNowItem != null

        viewModelScope.launch {
            _uiState.update { it.copy(isPlacingOrder = true) }
            val pricing = state.calculatePriceBreakdown(includePaymentCodFee = true, useBuyNowIfActive = true)

            val apiResult = apiClient.attemptOrderSubmission(
                useOfflineFallback = state.useOfflineFallback,
                request = CreateOrderRequest(
                    addressId = state.selectedAddress.id,
                    paymentMethod = state.selectedPaymentMethod.name,
                    deliverySpeed = state.deliverySpeed.name,
                    couponCode = state.appliedCoupon,
                    totalInr = pricing.grandTotalInr
                )
            )

            // Brief realistic payment confirmation pause
            delay(450L)

            val generatedNumber = apiResult.getOrNull()?.orderNumber
                ?: "SLK${(12346..99999).random()}"

            val nowStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(Date())
            val etaStr = if (state.deliverySpeed == DeliverySpeed.EXPRESS) {
                "Arriving Tomorrow by 9:00 PM"
            } else {
                "Estimated by 12 Dec 2026"
            }

            val orderItems = checkoutItems.mapNotNull { item ->
                val p = state.productBySlug(item.productSlug) ?: return@mapNotNull null
                OrderItemSummary(
                    productSlug = p.slug,
                    title = p.title,
                    variantLabel = "${item.selectedSize} • ${item.selectedColor}",
                    quantity = item.quantity,
                    unitPriceInr = p.unitPriceForColor(item.selectedColor),
                    drawableRes = p.primaryDrawable
                )
            }

            val newOrder = Order(
                orderNumber = generatedNumber,
                placedDate = nowStr,
                estimatedDelivery = etaStr,
                status = OrderStatus.PROCESSING,
                items = orderItems,
                subtotalInr = pricing.subtotalInr,
                discountInr = pricing.mrpDiscountInr,
                couponDiscountInr = pricing.couponDiscountInr,
                deliveryFeeInr = pricing.deliveryFeeInr + pricing.codFeeInr,
                gstInr = pricing.gstInr,
                totalInr = pricing.grandTotalInr,
                paymentMethodLabel = paymentDetailLabel,
                address = state.selectedAddress,
                courierPartner = if (state.deliverySpeed == DeliverySpeed.EXPRESS) "BlueDart Express Air" else "Delhivery Priority",
                trackingNumber = "SLK-BLR-${(1000000..9999999).random()}",
                trackingSteps = listOf(
                    TrackingStep("Ordered", "Order confirmed & payment verified", nowStr, true, true),
                    TrackingStep("Shipped", "Packing at Slicko Bengaluru Fulfillment Center", "Expected within 6 hrs", false, false),
                    TrackingStep("Out for Delivery", "Local courier dispatch in ${state.selectedAddress.pinCode}", "Pending", false, false),
                    TrackingStep("Delivered", etaStr, "Pending", false, false)
                )
            )

            // Strictly credit ₹100 Smart Wallet Cashback ONLY when eligible-category subtotal >= ₹500
            val earnedCashback = if (pricing.isEligibleFor100Cashback) 100 else 0
            val newTxns = buildList {
                if (pricing.slickoCashUsedInr > 0) {
                    add(
                        CashTransaction(
                            id = "tx_redeem_${System.currentTimeMillis()}",
                            title = "Redeemed on #$generatedNumber",
                            date = nowStr.substringBefore(","),
                            amountDeltaInr = -pricing.slickoCashUsedInr,
                            subtitle = "Applied Smart Wallet balance at checkout"
                        )
                    )
                }
                if (earnedCashback > 0) {
                    add(
                        CashTransaction(
                            id = "tx_cb100_${System.currentTimeMillis()}",
                            title = "₹100 Cashback • #$generatedNumber",
                            date = nowStr.substringBefore(","),
                            amountDeltaInr = +100,
                            subtitle = "Eligible ₹500+ Apparel/Footwear/Watches/Perfumes order"
                        )
                    )
                }
            }

            val cashbackNotif = if (earnedCashback > 0) {
                SlickoNotification(
                    id = "notif_cb_${System.currentTimeMillis()}",
                    title = "₹100 Cashback Credited to Smart Wallet!",
                    body = "Your eligible order #$generatedNumber crossed ₹500 in qualifying categories. ₹100 has been credited to your Slicko Smart Wallet.",
                    timestamp = "Just now",
                    category = SupportAndAlertsData.FILTER_CASHBACK,
                    statusBadge = "+₹100 WALLET",
                    isUnread = true,
                    actionLabel = "Open Smart Wallet",
                    targetCollection = "wallet"
                )
            } else null

            _uiState.update { current ->
                val updatedBalance = (current.slickoCashBalanceInr - pricing.slickoCashUsedInr + earnedCashback).coerceAtLeast(0)
                current.copy(
                    isPlacingOrder = false,
                    orders = listOf(newOrder) + current.orders,
                    // Preserve persistent cartItems untouched if this was a direct Buy Now order!
                    cartItems = if (isBuyNowOrder) current.cartItems else emptyList(),
                    buyNowItem = null,
                    appliedCoupon = if (isBuyNowOrder) current.appliedCoupon else null,
                    selectedBankOfferId = null,
                    redeemSlickoCash = false,
                    slickoCashBalanceInr = updatedBalance,
                    cashTransactions = newTxns + current.cashTransactions,
                    notifications = if (cashbackNotif != null) listOf(cashbackNotif) + current.notifications else current.notifications,
                    couponError = null
                )
            }
            if (earnedCashback > 0) {
                showToast("Order #$generatedNumber placed! ₹100 cashback credited to Smart Wallet")
            }
            onOrderPlaced(generatedNumber)
        }
    }

    fun refreshOrderTracking(orderNumber: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshingOrder = true) }
            apiClient.attemptOrderTrackSync(_uiState.value.useOfflineFallback, orderNumber)
            delay(500L)
            val nowShort = SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH).format(Date())

            _uiState.update { state ->
                val updatedOrders = state.orders.map { order ->
                    if (order.orderNumber != orderNumber) order
                    else if (order.status == OrderStatus.PROCESSING) {
                        order.copy(
                            status = OrderStatus.SHIPPED,
                            trackingSteps = listOf(
                                order.trackingSteps[0].copy(isCompleted = true, isCurrent = false),
                                TrackingStep("Shipped", "Dispatched from Bengaluru Fulfillment Hub", nowShort, true, true),
                                order.trackingSteps[2],
                                order.trackingSteps[3]
                            )
                        )
                    } else order
                }
                state.copy(orders = updatedOrders, isRefreshingOrder = false)
            }
            showToast("Tracking synced with courier partner")
        }
    }

    // Feature Prompts 1-6 Actions
    fun recordProductViewed(slug: String) {
        _uiState.update { state ->
            val next = (listOf(slug) + state.recentlyViewedSlugs.filterNot { it == slug }).take(8)
            state.copy(recentlyViewedSlugs = next)
        }
    }

    fun toggleUpcomingDropAlert(dropId: String, dropTitle: String) {
        var enabled = false
        _uiState.update { state ->
            val next = state.upcomingDropNotifyIds.toMutableSet()
            if (next.contains(dropId)) {
                next.remove(dropId)
            } else {
                next.add(dropId)
                enabled = true
            }
            state.copy(upcomingDropNotifyIds = next)
        }
        showToast(if (enabled) "Alert scheduled for $dropTitle" else "Drop reminder removed")
    }

    fun toggleCompareProduct(slug: String) {
        var message = ""
        _uiState.update { state ->
            val current = state.compareSlugs
            val candidate = state.productBySlug(slug)
            val existingCategory = current.firstOrNull()?.let { state.productBySlug(it)?.category }
            val next = when {
                current.contains(slug) -> {
                    message = "Removed from Compare"
                    current - slug
                }
                existingCategory != null && candidate != null && !existingCategory.equals(candidate.category, ignoreCase = true) -> {
                    message = "Compare items within $existingCategory (or clear tray first)"
                    current
                }
                current.size >= 4 -> {
                    message = "Compare tray is full (max 4 items)"
                    current
                }
                else -> {
                    message = "Added to Compare (${current.size + 1}/4)"
                    current + slug
                }
            }
            state.copy(compareSlugs = next)
        }
        if (message.isNotEmpty()) showToast(message)
    }

    fun clearCompare() {
        _uiState.update { it.copy(compareSlugs = emptyList()) }
    }

    fun updateCartItemVariant(itemId: String, newSize: String, newColor: String) {
        _uiState.update { state ->
            val updated = state.cartItems.map { item ->
                if (item.id == itemId) item.copy(selectedSize = newSize, selectedColor = newColor) else item
            }
            state.copy(cartItems = updated)
        }
        showToast("Updated to $newSize • $newColor")
    }

    fun addBundleToCart(primary: Product, size: String, color: String) {
        if (primary.stockStatus == StockStatus.OUT_OF_STOCK) {
            showToast("Currently out of stock")
            return
        }
        addToCartInternal(primary, size, color, 1)
        val companion = _uiState.value.products.firstOrNull {
            it.slug != primary.slug && it.stockStatus != StockStatus.OUT_OF_STOCK
        }
        if (companion != null) {
            addToCartInternal(
                companion,
                companion.sizes.firstOrNull() ?: "Standard",
                companion.colors.firstOrNull()?.name ?: "Default",
                1
            )
        }
        _uiState.update { it.copy(appliedCoupon = "FIRST200", couponError = null) }
        showToast("Bundle added! ₹200 bundle savings applied", "View Cart", "cart")
    }

    fun selectBankOffer(offerId: String?) {
        val offer = SlickoCatalogData.bankOffers.firstOrNull { it.id == offerId }
        val partner = SmartWalletData.partnerBankOffers.firstOrNull { it.id == offerId }
        _uiState.update { it.copy(selectedBankOfferId = offerId) }
        val msg = when {
            offer != null -> "${offer.bankName} offer applied (-₹${offer.discountInr})"
            partner != null -> "${partner.bankName} offer applied (${partner.promoCode})"
            else -> "Bank offer removed"
        }
        showToast(msg)
    }

    fun assignProductToWishlistBoard(slug: String, boardName: String) {
        _uiState.update { state ->
            val nextBoards = state.wishlistBoards.toMutableMap()
            val existing = nextBoards[boardName].orEmpty().toMutableSet()
            if (existing.contains(slug)) existing.remove(slug) else existing.add(slug)
            nextBoards[boardName] = existing
            state.copy(
                wishlistSlugs = state.wishlistSlugs + slug,
                wishlistBoards = nextBoards
            )
        }
        showToast("Updated board: $boardName")
    }

    fun createWishlistBoard(boardName: String) {
        val clean = boardName.trim()
        if (clean.isBlank()) return
        _uiState.update { state ->
            if (state.wishlistBoards.containsKey(clean)) state
            else state.copy(wishlistBoards = state.wishlistBoards + (clean to emptySet()))
        }
        showToast("Created board \"$clean\"")
    }

    fun togglePriceDropAlert(slug: String) {
        var enabled = false
        val product = _uiState.value.productBySlug(slug)
        _uiState.update { state ->
            val next = state.priceDropAlertSlugs.toMutableSet()
            if (next.contains(slug)) {
                next.remove(slug)
            } else {
                next.add(slug)
                enabled = true
            }
            val updatedNotifs = if (enabled && product != null) {
                val alertNotif = SlickoNotification(
                    id = "notif_price_drop_${slug}_${System.currentTimeMillis()}",
                    title = "Price-Drop Alert Armed: ${product.brand}",
                    body = "Tracking ${product.title} (currently ${formatInr(product.priceInr)}). We'll alert you the moment it drops!",
                    timestamp = "Just now",
                    category = SupportAndAlertsData.FILTER_SALES,
                    statusBadge = "Alert Active",
                    isUnread = true,
                    actionLabel = "View Item",
                    targetProductSlug = product.slug
                )
                listOf(alertNotif) + state.notifications
            } else state.notifications
            state.copy(priceDropAlertSlugs = next, notifications = updatedNotifs)
        }
        showToast(if (enabled) "Price-Drop Alert ON • Check Notifications" else "Price-Drop Alert turned OFF")
    }

    fun toggleRedeemSlickoCash(enabled: Boolean) {
        _uiState.update { it.copy(redeemSlickoCash = enabled) }
        showToast(if (enabled) "Slicko Cash applied at checkout" else "Slicko Cash removed")
    }

    fun reorderOrder(orderNumber: String) {
        val order = _uiState.value.orders.firstOrNull { it.orderNumber == orderNumber } ?: return
        var added = 0
        order.items.forEach { summary ->
            val product = _uiState.value.productBySlug(summary.productSlug)
            if (product != null && product.stockStatus != StockStatus.OUT_OF_STOCK) {
                addToCartInternal(
                    product = product,
                    size = product.sizes.firstOrNull() ?: "Standard",
                    color = product.colors.firstOrNull()?.name ?: "Default",
                    quantity = summary.quantity
                )
                added++
            }
        }
        if (added > 0) {
            showToast("Reordered $added item${if (added > 1) "s" else ""} to Cart", "View Cart", "cart")
        }
    }

    fun requestSizeExchange(orderNumber: String, itemTitle: String, newSize: String) {
        val action = OrderServiceAction(
            orderNumber = orderNumber,
            type = "Size Exchange",
            detail = "$itemTitle → $newSize",
            statusLabel = "Pickup Scheduled • Free Exchange"
        )
        _uiState.update { state ->
            state.copy(orderServiceActions = state.orderServiceActions + (orderNumber to action))
        }
        showToast("Free size exchange to $newSize confirmed for #$orderNumber")
    }

    fun scheduleReturnPickup(orderNumber: String, reason: String, slot: String) {
        val action = OrderServiceAction(
            orderNumber = orderNumber,
            type = "Return Pickup",
            detail = "$reason • $slot",
            statusLabel = "Refund Initiated (Instant UPI upon pickup)"
        )
        _uiState.update { state ->
            state.copy(orderServiceActions = state.orderServiceActions + (orderNumber to action))
        }
        showToast("Doorstep return pickup scheduled for #$orderNumber")
    }

    fun updateNotificationPrefs(prefs: NotificationPreferences) {
        _uiState.update { it.copy(notificationPrefs = prefs) }
    }

    // --- Next-Gen 20 Capabilities Actions ---

    fun toggleExpress60Min(enabled: Boolean) {
        _uiState.update { it.copy(express60MinEnabled = enabled) }
        showToast(
            if (enabled) "Express 60-Min ON • Koramangala & Indiranagar dark stores"
            else "Switched to Full Bengaluru Catalog"
        )
    }

    fun checkInDailyStreak() {
        val current = _uiState.value
        if (current.checkedInToday) {
            showToast("Already checked in today! Come back tomorrow for Day ${current.dailyStreakDays + 1}")
            return
        }
        val nextDay = (current.dailyStreakDays + 1).coerceAtMost(7)
        val bonusCash = if (nextDay >= 4) 25 else 0
        _uiState.update { state ->
            state.copy(
                dailyStreakDays = nextDay,
                checkedInToday = true,
                slickoCoins = state.slickoCoins + 25,
                slickoCashBalanceInr = state.slickoCashBalanceInr + bonusCash
            )
        }
        showToast(
            if (bonusCash > 0) "Day $nextDay Streak! +25 Slicko Coins & +₹$bonusCash Cash"
            else "Day $nextDay Streak! +25 Slicko Coins unlocked"
        )
    }

    fun convertCoinsToCash() {
        val current = _uiState.value
        if (current.slickoCoins < 100) {
            showToast("Collect ${100 - current.slickoCoins} more coins to redeem ₹50 Cash")
            return
        }
        val nowShort = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date())
        val tx = CashTransaction(
            id = "tx_coins_${System.currentTimeMillis()}",
            title = "Converted 100 Slicko Coins",
            date = nowShort,
            amountDeltaInr = +50,
            subtitle = "Daily Streak reward redemption"
        )
        _uiState.update { state ->
            state.copy(
                slickoCoins = state.slickoCoins - 100,
                slickoCashBalanceInr = state.slickoCashBalanceInr + 50,
                cashTransactions = listOf(tx) + state.cashTransactions
            )
        }
        showToast("₹50 Slicko Cash added to your wallet!")
    }

    fun toggleUpiAutoPay(enabled: Boolean) {
        _uiState.update { it.copy(upiAutoPayEnabled = enabled) }
        showToast(if (enabled) "UPI AutoPay Mandate armed (up to ₹5,000)" else "UPI AutoPay Mandate paused")
    }

    fun claimScratchCardReward(orderNumber: String, rewardInr: Int) {
        if (_uiState.value.claimedScratchOrderNumbers.contains(orderNumber)) return
        val nowShort = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date())
        val tx = CashTransaction(
            id = "tx_scratch_${System.currentTimeMillis()}",
            title = "Scratch Card Win • #$orderNumber",
            date = nowShort,
            amountDeltaInr = +rewardInr,
            subtitle = "Post-checkout instant cashback"
        )
        _uiState.update { state ->
            state.copy(
                claimedScratchOrderNumbers = state.claimedScratchOrderNumbers + orderNumber,
                slickoCashBalanceInr = state.slickoCashBalanceInr + rewardInr,
                cashTransactions = listOf(tx) + state.cashTransactions
            )
        }
        showToast("🎉 Won ${formatInr(rewardInr)} Slicko Cash! Credited to wallet")
    }

    fun setPriceSniper(slug: String, targetPriceInr: Int, autoBuyViaUpiAutoPay: Boolean) {
        _uiState.update { state ->
            state.copy(
                priceSnipers = state.priceSnipers + (slug to PriceSniperRule(slug, targetPriceInr, autoBuyViaUpiAutoPay)),
                priceDropAlertSlugs = state.priceDropAlertSlugs + slug
            )
        }
        showToast(
            if (autoBuyViaUpiAutoPay) "Sniper Auto-Buy armed at ≤ ${formatInr(targetPriceInr)}"
            else "Price Sniper alert set at ≤ ${formatInr(targetPriceInr)}"
        )
    }

    fun joinOrInviteTeamDeal(slug: String, teammateName: String) {
        val product = _uiState.value.productBySlug(slug) ?: return
        _uiState.update { state ->
            val existing = state.teamDeals[slug] ?: TeamDealState(slug, listOf(state.userProfile.name.substringBefore(" ")))
            val nextMembers = if (existing.joinedMembers.size < existing.targetCount) {
                existing.joinedMembers + teammateName
            } else existing.joinedMembers
            val updatedDeal = existing.copy(joinedMembers = nextMembers)
            state.copy(teamDeals = state.teamDeals + (slug to updatedDeal))
        }
        val updated = _uiState.value.teamDeals[slug]
        if (updated?.isUnlocked == true) {
            addToCartInternal(
                product = product,
                size = product.sizes.firstOrNull() ?: "Standard",
                color = product.colors.firstOrNull()?.name ?: "Default",
                quantity = 1
            )
            _uiState.update { it.copy(appliedCoupon = "SLICKO10", couponError = null) }
            showToast("Team Deal unlocked (25% OFF)! Added to cart", "View Cart", "cart")
        } else {
            showToast("$teammateName joined your Team Deal (${updated?.joinedMembers?.size ?: 2}/3)")
        }
    }

    fun subscribeToProduct(product: Product, cadenceDays: Int) {
        val discounted = (product.priceInr * 0.90).roundToInt()
        val plan = SubscriptionPlan(
            id = "sub_${product.slug}_$cadenceDays",
            productSlug = product.slug,
            title = product.title,
            cadenceDays = cadenceDays,
            nextDeliveryLabel = "Auto-delivers every $cadenceDays days • Save 10%",
            isPaused = false,
            pricePerDeliveryInr = discounted,
            drawableRes = product.primaryDrawable
        )
        _uiState.update { state ->
            val filtered = state.subscriptions.filterNot { it.productSlug == product.slug }
            state.copy(subscriptions = listOf(plan) + filtered)
        }
        showToast("Subscribed to ${product.title} every $cadenceDays days (-10%)")
    }

    fun toggleSubscriptionPause(subId: String) {
        var nowPaused = false
        _uiState.update { state ->
            val next = state.subscriptions.map { sub ->
                if (sub.id == subId) {
                    nowPaused = !sub.isPaused
                    sub.copy(isPaused = nowPaused)
                } else sub
            }
            state.copy(subscriptions = next)
        }
        showToast(if (nowPaused) "Subscription paused" else "Subscription resumed")
    }

    fun skipNextSubscription(subId: String) {
        _uiState.update { state ->
            val next = state.subscriptions.map { sub ->
                if (sub.id == subId) sub.copy(nextDeliveryLabel = "Next delivery skipped • Resumes next cycle")
                else sub
            }
            state.copy(subscriptions = next)
        }
        showToast("Skipped upcoming replenishment delivery")
    }

    fun setNetworkOffline(offline: Boolean) {
        _uiState.update { it.copy(isNetworkOffline = offline) }
        if (!offline && _uiState.value.offlinePendingSyncCount > 0) {
            syncOfflineQueueNow()
        }
    }

    fun syncOfflineQueueNow() {
        val pending = _uiState.value.offlinePendingSyncCount
        _uiState.update { it.copy(isNetworkOffline = false, offlinePendingSyncCount = 0) }
        showToast(
            if (pending > 0) "Synced $pending offline cart mutation${if (pending > 1) "s" else ""} with Slicko Cloud"
            else "Catalog & cart synced with Slicko Cloud"
        )
    }

    // --- Firebase AI Logic (Gemini) Actions ---

    fun sendCopilotMessage(rawPrompt: String) {
        val prompt = rawPrompt.trim()
        if (prompt.isBlank()) return

        val stateSnapshot = _uiState.value
        val userMsg = AiChatMessage(id = "u_${System.currentTimeMillis()}", isUser = true, text = prompt)
        val botMsgId = "b_${System.currentTimeMillis() + 1}"
        val lower = prompt.lowercase()
        val detectedAction: Pair<String, String>? = when {
            lower.contains("gym") || lower.contains("starter kit") || lower.contains("workout") ->
                "Add Gym Starter Kit to Cart" to "BUILD_GYM_KIT"
            lower.contains("coupon") || lower.contains("discount") || lower.contains("save") ->
                "Apply SLICKO10 (-₹250)" to "APPLY_BEST_COUPON"
            else -> null
        }

        _uiState.update { state ->
            state.copy(
                copilotMessages = state.copilotMessages + userMsg + AiChatMessage(
                    id = botMsgId,
                    isUser = false,
                    text = "",
                    isStreaming = true,
                    actionLabel = detectedAction?.first,
                    actionType = detectedAction?.second
                ),
                copilotState = AiTaskState.Loading
            )
        }

        val catalogSummary = buildString {
            appendLine("Delivery PIN: ${stateSnapshot.selectedCity} ${stateSnapshot.selectedPinCode} (Express 60-Min: ${stateSnapshot.express60MinEnabled})")
            appendLine("Active Cart: ${stateSnapshot.totalCartCount} items, Subtotal: ${formatInr(stateSnapshot.calculatePriceBreakdown().subtotalInr)}, Coupon: ${stateSnapshot.appliedCoupon ?: "None"}")
            appendLine("Latest Order: ${stateSnapshot.orders.firstOrNull()?.let { "#${it.orderNumber} (${it.status.label}, ETA: ${it.estimatedDelivery})" } ?: "None"}")
            appendLine("Catalog Highlights:")
            stateSnapshot.products.take(8).forEach { p ->
                appendLine("- ${p.title} (${p.brand}, ${p.category}): ${formatInr(p.priceInr)} (MRP ${formatInr(p.mrpInr)}, ${p.rating}★)")
            }
        }

        viewModelScope.launch {
            try {
                val reply = aiRepository.streamCopilotChat(
                    history = copilotHistory.toList(),
                    userPrompt = prompt,
                    catalogSummary = catalogSummary,
                    onChunk = { accumulated ->
                        _uiState.update { state ->
                            state.copy(
                                copilotState = AiTaskState.Streaming(accumulated),
                                copilotMessages = state.copilotMessages.map { msg ->
                                    if (msg.id == botMsgId) msg.copy(text = accumulated, isStreaming = true) else msg
                                }
                            )
                        }
                    }
                )
                if (reply.isNotBlank()) {
                    copilotHistory.add(content("user") { text(prompt) })
                    copilotHistory.add(content("model") { text(reply) })
                    _uiState.update { state ->
                        state.copy(
                            copilotState = AiTaskState.Success(reply),
                            copilotMessages = state.copilotMessages.map { msg ->
                                if (msg.id == botMsgId) msg.copy(text = reply, isStreaming = false) else msg
                            }
                        )
                    }
                } else {
                    val err = "Gemini returned an empty reply. Please try again."
                    _uiState.update { state ->
                        state.copy(
                            copilotState = AiTaskState.Error(err),
                            copilotMessages = state.copilotMessages.filterNot { it.id == botMsgId }
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_AI_TAG, "Copilot timed out after fallback", e)
                val err = "Slicko AI timed out. Please retry in a moment."
                _uiState.update { state ->
                    state.copy(
                        copilotState = AiTaskState.Error(err),
                        copilotMessages = state.copilotMessages.filterNot { it.id == botMsgId }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_AI_TAG, "Copilot AI request failed", e)
                val err = e.localizedMessage ?: "Slicko AI could not complete that request."
                _uiState.update { state ->
                    state.copy(
                        copilotState = AiTaskState.Error(err),
                        copilotMessages = state.copilotMessages.filterNot { it.id == botMsgId }
                    )
                }
            }
        }
    }

    fun executeCopilotAction(actionType: String) {
        when (actionType) {
            "BUILD_GYM_KIT" -> {
                val gymSlugs = listOf("nike-air-force-1", "boat-airdopes-141")
                var added = 0
                gymSlugs.forEach { slug ->
                    val p = _uiState.value.productBySlug(slug)
                    if (p != null && p.stockStatus != StockStatus.OUT_OF_STOCK) {
                        addToCartInternal(p, p.sizes.firstOrNull() ?: "Standard", p.colors.firstOrNull()?.name ?: "Default", 1)
                        added++
                    }
                }
                applyCoupon("SLICKO10")
                showToast("Gym Starter Kit ($added items + SLICKO10) added to Cart!", "View Cart", "cart")
            }
            "APPLY_BEST_COUPON" -> {
                applyCoupon("SLICKO10")
            }
        }
    }

    fun summarizeProductReviewsWithAi(product: Product) {
        _uiState.update { state ->
            state.copy(reviewSummaryStates = state.reviewSummaryStates + (product.slug to AiTaskState.Loading))
        }
        viewModelScope.launch {
            try {
                val summary = aiRepository.generateReviewSummary(product)
                _uiState.update { state ->
                    state.copy(
                        reviewSummaryStates = state.reviewSummaryStates + (product.slug to AiTaskState.Success(summary))
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_AI_TAG, "Review summary timed out", e)
                _uiState.update { state ->
                    state.copy(
                        reviewSummaryStates = state.reviewSummaryStates + (product.slug to AiTaskState.Error("Review summary timed out. Tap Retry."))
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_AI_TAG, "Review summary failed", e)
                _uiState.update { state ->
                    state.copy(
                        reviewSummaryStates = state.reviewSummaryStates + (product.slug to AiTaskState.Error(e.localizedMessage ?: "Unable to summarize reviews."))
                    )
                }
            }
        }
    }

    fun generateOutfitStylistNoteWithAi(product: Product, companions: List<Product>) {
        _uiState.update { state ->
            state.copy(stylistNoteStates = state.stylistNoteStates + (product.slug to AiTaskState.Loading))
        }
        viewModelScope.launch {
            try {
                val text = aiRepository.streamStylistRationale(
                    primary = product,
                    companions = companions,
                    onChunk = { partial ->
                        _uiState.update { state ->
                            state.copy(
                                stylistNoteStates = state.stylistNoteStates + (product.slug to AiTaskState.Streaming(partial))
                            )
                        }
                    }
                )
                if (text.isNotBlank()) {
                    _uiState.update { state ->
                        state.copy(
                            stylistNoteStates = state.stylistNoteStates + (product.slug to AiTaskState.Success(text))
                        )
                    }
                } else {
                    _uiState.update { state ->
                        state.copy(
                            stylistNoteStates = state.stylistNoteStates + (product.slug to AiTaskState.Error("Empty stylist response. Try again."))
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_AI_TAG, "Stylist note timed out", e)
                _uiState.update { state ->
                    state.copy(
                        stylistNoteStates = state.stylistNoteStates + (product.slug to AiTaskState.Error("Stylist request timed out. Tap Retry."))
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_AI_TAG, "Stylist note failed", e)
                _uiState.update { state ->
                    state.copy(
                        stylistNoteStates = state.stylistNoteStates + (product.slug to AiTaskState.Error(e.localizedMessage ?: "Stylist AI unavailable."))
                    )
                }
            }
        }
    }

    // --- Smart Wallet 10-Feature Hub Actions ---

    fun topUpWallet(amountInr: Int, viaLabel: String = "UPI Instant Top-Up") {
        if (amountInr <= 0) return
        val nowStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(Date())
        val tx = CashTransaction(
            id = "tx_topup_${System.currentTimeMillis()}",
            title = "Added to Smart Wallet",
            date = nowStr,
            amountDeltaInr = +amountInr,
            subtitle = viaLabel
        )
        _uiState.update { state ->
            state.copy(
                slickoCashBalanceInr = state.slickoCashBalanceInr + amountInr,
                cashTransactions = listOf(tx) + state.cashTransactions
            )
        }
        showToast("${formatInr(amountInr)} added to Slicko Smart Wallet")
    }

    fun convertCoinsAtTenToOne() {
        val current = _uiState.value
        val convertibleRupees = current.slickoCoins / 10
        if (convertibleRupees <= 0) {
            showToast("Earn at least 10 Loyalty Coins to convert to ₹1 Wallet Cash")
            return
        }
        val coinsUsed = convertibleRupees * 10
        val nowStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(Date())
        val tx = CashTransaction(
            id = "tx_coins10_${System.currentTimeMillis()}",
            title = "Converted $coinsUsed Loyalty Coins",
            date = nowStr,
            amountDeltaInr = +convertibleRupees,
            subtitle = "10 Coins = ₹1 instant Wallet Cash redemption"
        )
        _uiState.update { state ->
            state.copy(
                slickoCoins = state.slickoCoins - coinsUsed,
                slickoCashBalanceInr = state.slickoCashBalanceInr + convertibleRupees,
                cashTransactions = listOf(tx) + state.cashTransactions
            )
        }
        showToast("Converted $coinsUsed Coins into ${formatInr(convertibleRupees)} Wallet Cash!")
    }

    fun togglePayLater(enabled: Boolean) {
        _uiState.update { it.copy(payLaterEnabled = enabled) }
        showToast(
            if (enabled) "1-Tap SLICKO Pay Later enabled (${formatInr(_uiState.value.payLaterLimitInr)} limit • 0% interest for 30 days)"
            else "1-Tap SLICKO Pay Later paused"
        )
    }

    fun toggleWalletPinLock(enabled: Boolean) {
        _uiState.update { it.copy(walletPinLockEnabled = enabled) }
        showToast(if (enabled) "4-Digit PIN / OTP lock ON for wallet spends > ₹500" else "4-Digit PIN / OTP lock turned OFF")
    }

    fun toggleCashbackAutoCreditShield(enabled: Boolean) {
        _uiState.update { it.copy(cashbackAutoCreditShieldEnabled = enabled) }
        showToast(if (enabled) "Instant Cashback Auto-Credit Shield enabled" else "Auto-Credit Shield paused")
    }

    fun revealWalletScratchCard(cardId: String, rewardInr: Int, label: String) {
        if (_uiState.value.revealedWalletScratchIds.contains(cardId)) return
        val nowStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(Date())
        val tx = CashTransaction(
            id = "tx_scratch_$cardId",
            title = "Scratch Card Reward • $label",
            date = nowStr,
            amountDeltaInr = +rewardInr,
            subtitle = "Metallic foil card scratched & credited instantly"
        )
        _uiState.update { state ->
            state.copy(
                revealedWalletScratchIds = state.revealedWalletScratchIds + cardId,
                slickoCashBalanceInr = state.slickoCashBalanceInr + rewardInr,
                cashTransactions = listOf(tx) + state.cashTransactions
            )
        }
        showToast("Congrats! Won ${formatInr(rewardInr)} — credited to Smart Wallet")
    }

    fun verifyAndSaveDefaultUpiId(rawUpi: String): Boolean {
        val clean = rawUpi.trim().lowercase()
        val upiRegex = Regex("^[a-zA-Z0-9._-]{2,}@[a-zA-Z]{2,}$")
        val valid = upiRegex.matches(clean)
        if (valid) {
            _uiState.update { state ->
                val updatedList = (listOf(clean) + state.linkedUpiIds.filterNot { it.equals(clean, true) })
                state.copy(
                    upiId = clean,
                    isUpiVerified = true,
                    linkedUpiIds = updatedList
                )
            }
            showToast("Verified & linked UPI ID: $clean")
        } else {
            showToast("Invalid VPA format (try name@okaxis, name@ybl, or name@okicici)")
        }
        return valid
    }

    fun setDefaultUpiId(upiHandle: String) {
        _uiState.update { state ->
            state.copy(upiId = upiHandle, isUpiVerified = true)
        }
        showToast("Default UPI handle set to $upiHandle")
    }

    fun removeLinkedUpiId(upiHandle: String) {
        _uiState.update { state ->
            val remaining = state.linkedUpiIds.filterNot { it.equals(upiHandle, true) }
            val nextDefault = if (state.upiId.equals(upiHandle, true)) {
                remaining.firstOrNull().orEmpty()
            } else state.upiId
            state.copy(
                linkedUpiIds = remaining,
                upiId = nextDefault,
                isUpiVerified = nextDefault.isNotBlank()
            )
        }
        showToast("Removed UPI handle $upiHandle")
    }

    // --- Interactive Notifications & Help Centre Ticket Actions ---

    fun markNotificationRead(id: String) {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map { n ->
                    if (n.id == id) n.copy(isUnread = false) else n
                }
            )
        }
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(notifications = state.notifications.map { it.copy(isUnread = false) })
        }
        showToast("All notifications marked as read")
    }

    fun clearReadNotifications() {
        val readCount = _uiState.value.notifications.count { !it.isUnread }
        if (readCount == 0) return
        _uiState.update { state ->
            state.copy(notifications = state.notifications.filter { it.isUnread })
        }
        showToast("Cleared $readCount read ${if (readCount == 1) "alert" else "alerts"}")
    }

    fun submitSupportTicket(
        topic: String,
        orderNumber: String,
        subject: String,
        message: String,
        preferredChannel: String = "WhatsApp"
    ): SupportTicket {
        val nowStr = SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH).format(Date())
        val ticket = SupportTicket(
            id = "TKT-${(1040..9980).random()}",
            topic = topic,
            orderNumber = orderNumber.ifBlank { "General Inquiry" },
            subject = subject.trim(),
            message = message.trim(),
            preferredChannel = preferredChannel,
            createdAt = nowStr,
            status = "Open • Assigned"
        )
        _uiState.update { state ->
            state.copy(supportTickets = listOf(ticket) + state.supportTickets)
        }
        showToast("Ticket ${ticket.id} raised • Updates via $preferredChannel")
        return ticket
    }

    // --- Multi-Vendor Marketplace & Flipkart-Grade Actions ---

    fun selectSellerForProduct(productSlug: String, sellerId: String, sellerName: String, priceInr: Int) {
        _uiState.update { state ->
            state.copy(selectedSellerByProduct = state.selectedSellerByProduct + (productSlug to sellerId))
        }
        showToast("Buy Box updated: $sellerName (${formatInr(priceInr)})")
    }

    fun toggleSlickoAssuredFilter() {
        _uiState.update { state ->
            state.copy(
                searchFilters = state.searchFilters.copy(
                    onlySlickoAssured = !state.searchFilters.onlySlickoAssured
                )
            )
        }
    }

    fun saveCartItemForLater(itemId: String) {
        val target = _uiState.value.cartItems.firstOrNull { it.id == itemId } ?: return
        _uiState.update { state ->
            state.copy(
                cartItems = state.cartItems.filterNot { it.id == itemId },
                savedForLaterItems = listOf(target.copy(isSavedForLater = true)) +
                    state.savedForLaterItems.filterNot { it.id == itemId }
            )
        }
        showToast("Saved for Later • Exact colour & size kept")
    }

    fun moveSavedItemToCart(itemId: String) {
        val target = _uiState.value.savedForLaterItems.firstOrNull { it.id == itemId } ?: return
        _uiState.update { state ->
            state.copy(
                savedForLaterItems = state.savedForLaterItems.filterNot { it.id == itemId },
                cartItems = state.cartItems + target.copy(isSavedForLater = false)
            )
        }
        showToast("Moved back to active Cart")
    }

    fun removeSavedForLaterItem(itemId: String) {
        _uiState.update { state ->
            state.copy(savedForLaterItems = state.savedForLaterItems.filterNot { it.id == itemId })
        }
        showToast("Removed from Saved for Later")
    }

    fun applyAutoBestOffers(useBuyNowIfActive: Boolean = true) {
        val state = _uiState.value
        val items = if (useBuyNowIfActive && state.buyNowItem != null) listOf(state.buyNowItem) else state.cartItems
        val subtotal = items.sumOf { item ->
            val p = state.productBySlug(item.productSlug)
            val unit = item.sellerUnitPriceInr ?: p?.unitPriceForColor(item.selectedColor) ?: 0
            (unit + item.serviceAddOnTotalInr) * item.quantity - item.exchangeCreditInr
        }.coerceAtLeast(0)

        val candidateCoupons = listOf(
            "ROYALWED15" to if (subtotal >= 1999) (subtotal * 15 / 100).coerceAtMost(500) else 0,
            "SCENT45" to if (subtotal >= 999) 350.coerceAtMost(subtotal) else 0,
            "WATCH45" to if (subtotal >= 1000) 300.coerceAtMost(subtotal) else 0,
            "SLICKO10" to if (subtotal > 0) 250.coerceAtMost(subtotal) else 0,
            "FIRST200" to if (subtotal >= 1500) 200.coerceAtMost(subtotal) else 0,
            "CASHBACK100" to if (subtotal >= 500) 100.coerceAtMost(subtotal) else 0
        )
        val bestCoupon = candidateCoupons.filter { it.second > 0 }.maxByOrNull { it.second }

        val bestBank = SlickoCatalogData.bankOffers
            .filter { subtotal >= it.minSpendInr }
            .maxByOrNull { it.discountInr }

        _uiState.update {
            it.copy(
                appliedCoupon = bestCoupon?.first ?: it.appliedCoupon,
                couponError = null,
                selectedBankOfferId = bestBank?.id ?: it.selectedBankOfferId
            )
        }
        val totalBoost = (bestCoupon?.second ?: 0) + (bestBank?.discountInr ?: 0)
        if (totalBoost > 0) {
            showToast("Auto-Best Stack applied: ${bestCoupon?.first ?: "Bank Offer"} • Saving ${formatInr(totalBoost)}!")
        } else {
            showToast("Best available offers are already active")
        }
    }

    fun submitProductQuestion(productSlug: String, questionText: String) {
        val clean = questionText.trim()
        if (clean.isBlank()) return
        val newQuestion = ProductQuestion(
            id = "qa_user_${System.currentTimeMillis()}",
            productSlug = productSlug,
            questionText = clean,
            askedBy = _uiState.value.userProfile.name,
            answerText = "Thanks for asking! Our verified seller team has received your question and typically responds within 2 hours.",
            answeredByName = "Slicko Marketplace Concierge",
            answeredByRole = QaAuthorRole.SELLER,
            upvotes = 1
        )
        _uiState.update { state ->
            val existing = state.customProductQuestions[productSlug].orEmpty()
            state.copy(
                customProductQuestions = state.customProductQuestions + (productSlug to (listOf(newQuestion) + existing))
            )
        }
        showToast("Question posted to Seller & Verified Buyers")
    }

    fun upvoteProductQuestion(questionId: String) {
        _uiState.update { state ->
            val next = if (state.upvotedQuestionIds.contains(questionId)) {
                state.upvotedQuestionIds - questionId
            } else {
                state.upvotedQuestionIds + questionId
            }
            state.copy(upvotedQuestionIds = next)
        }
    }

    fun toggleReviewHelpful(reviewId: String) {
        _uiState.update { state ->
            val next = if (state.helpfulReviewIds.contains(reviewId)) {
                state.helpfulReviewIds - reviewId
            } else {
                state.helpfulReviewIds + reviewId
            }
            state.copy(helpfulReviewIds = next)
        }
    }

    fun submitSplitReturnOrReplacement(
        orderNumber: String,
        isReplacement: Boolean,
        reason: String,
        replacementVariant: String,
        refundMode: String,
        slot: String
    ) {
        val action = if (isReplacement) {
            OrderServiceAction(
                orderNumber = orderNumber,
                type = "Instant Replacement",
                detail = "Replacement ($replacementVariant) dispatches on pickup • $slot • $reason",
                statusLabel = "Replacement Dispatched"
            )
        } else {
            OrderServiceAction(
                orderNumber = orderNumber,
                type = "Return for Refund",
                detail = "$refundMode • Pickup $slot • $reason",
                statusLabel = "Pickup Scheduled"
            )
        }
        _uiState.update { state ->
            state.copy(orderServiceActions = state.orderServiceActions + (orderNumber to action))
        }
        showToast(
            if (isReplacement) "Instant Replacement ($replacementVariant) confirmed!"
            else "Return pickup booked • $refundMode"
        )
    }

    fun updateSellerProfileOnboarding(businessName: String, gstin: String, pickupAddress: String) {
        _uiState.update {
            it.copy(
                sellerBusinessName = businessName.trim().ifBlank { it.sellerBusinessName },
                sellerGstin = gstin.trim().uppercase().ifBlank { it.sellerGstin },
                sellerPickupAddress = pickupAddress.trim().ifBlank { it.sellerPickupAddress }
            )
        }
        showToast("Seller GSTIN & Pickup Hub verified")
    }

    fun addSellerPortalListing(title: String, category: String, priceInr: Int, stockQty: Int, isSponsored: Boolean) {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) return
        val sku = "SLK-${category.take(3).uppercase()}-${(100..999).random()}"
        val listing = SellerPortalListing(
            id = "sl_${System.currentTimeMillis()}",
            skuCode = sku,
            title = cleanTitle,
            category = category,
            sellingPriceInr = priceInr.coerceAtLeast(199),
            stockQty = stockQty.coerceAtLeast(1),
            isSlickoAssured = true,
            isSponsored = isSponsored,
            adBidCpcInr = if (isSponsored) 12 else 0,
            isActive = true
        )
        _uiState.update { state ->
            state.copy(sellerListings = listOf(listing) + state.sellerListings)
        }
        showToast("Listed $sku on Slicko Marketplace")
    }

    fun toggleSellerListingSponsored(listingId: String) {
        _uiState.update { state ->
            state.copy(
                sellerListings = state.sellerListings.map { item ->
                    if (item.id == listingId) {
                        val nextSponsored = !item.isSponsored
                        item.copy(isSponsored = nextSponsored, adBidCpcInr = if (nextSponsored) 14 else 0)
                    } else item
                }
            )
        }
    }

    fun restockSellerListing(listingId: String, delta: Int) {
        _uiState.update { state ->
            state.copy(
                sellerListings = state.sellerListings.map { item ->
                    if (item.id == listingId) item.copy(stockQty = (item.stockQty + delta).coerceAtLeast(0)) else item
                }
            )
        }
    }

    fun advanceSellerOrderStage(orderNumber: String) {
        _uiState.update { state ->
            state.copy(
                sellerDispatchOrders = state.sellerDispatchOrders.map { order ->
                    if (order.orderNumber != orderNumber) order
                    else {
                        val nextStage = when (order.stage) {
                            "Pending Pack" -> "Packed • AWB Ready"
                            "Packed • AWB Ready" -> "Handed to Rider"
                            else -> "Handed to Rider"
                        }
                        order.copy(stage = nextStage)
                    }
                }
            )
        }
        showToast("AWB dispatch status updated for #$orderNumber")
    }

    fun updateCommissionSlab(categoryGroup: String, deltaPercent: Double) {
        _uiState.update { state ->
            state.copy(
                commissionSlabs = state.commissionSlabs.map { slab ->
                    if (slab.categoryGroup == categoryGroup) {
                        val updated = ((slab.commissionPercent + deltaPercent) * 10.0).roundToInt() / 10.0
                        slab.copy(commissionPercent = updated.coerceIn(4.0, 25.0))
                    } else slab
                }
            )
        }
    }

    fun switchAdminRole(role: AdminRole) {
        _uiState.update { it.copy(activeAdminRole = role) }
        showToast("Switched Admin RBAC Role: ${role.title}")
    }

    // -------------------------------------------------------------------------
    // Fashion & Social Commerce Differentiators Actions
    // -------------------------------------------------------------------------

    fun setAppLanguage(language: AppLanguage) {
        _uiState.update { it.copy(appLanguage = language) }
        viewModelScope.launch { prefsStore.setAppLanguage(language) }
        showToast("Language switched to ${language.nativeName}")
    }

    fun setLiteMode(enabled: Boolean) {
        _uiState.update { it.copy(isLiteMode = enabled) }
        viewModelScope.launch { prefsStore.setLiteMode(enabled) }
        showToast(if (enabled) "Lite Mode ON • Low-data images & reduced motion" else "Standard HD Mode active")
    }

    fun updateFitPreferences(heightCm: Int, weightKg: Int, preferredFit: PreferredFit) {
        val next = FitPreferences(
            heightCm = heightCm.coerceIn(140, 205),
            weightKg = weightKg.coerceIn(38, 130),
            preferredFit = preferredFit
        )
        _uiState.update { it.copy(fitPreferences = next) }
        viewModelScope.launch { prefsStore.setFitPreferences(next) }
        showToast("Fit Profile saved (${next.heightCm} cm • ${next.weightKg} kg • ${next.preferredFit.label})")
    }

    fun updateGiftOptions(
        isGift: Boolean? = null,
        message: String? = null,
        hidePricesOnSlip: Boolean? = null
    ) {
        _uiState.update { state ->
            val cur = state.giftOptions
            val updated = cur.copy(
                isGift = isGift ?: cur.isGift,
                message = (message ?: cur.message).take(180),
                hidePricesOnSlip = hidePricesOnSlip ?: cur.hidePricesOnSlip
            )
            state.copy(giftOptions = updated)
        }
        if (isGift == true) {
            showToast("Festive Gift Wrap (+₹49) added • Prices hidden on packing slip")
        }
    }

    fun applyOccasionFilter(occasion: ShopOccasion?) {
        _uiState.update { state ->
            state.copy(
                searchFilters = state.searchFilters.copy(
                    occasionSlug = if (state.searchFilters.occasionSlug == occasion?.slug) null else occasion?.slug
                )
            )
        }
    }

    fun toggleSizeInclusiveFilter(tag: SizeInclusiveTag) {
        _uiState.update { state ->
            val current = state.searchFilters.sizeInclusiveTag
            state.copy(
                searchFilters = state.searchFilters.copy(
                    sizeInclusiveTag = if (current == tag.name) null else tag.name
                )
            )
        }
    }

    fun toggleBackInStockAlert(productSlug: String, variantLabel: String, productTitle: String) {
        val key = "$productSlug|$variantLabel"
        var armed = false
        _uiState.update { state ->
            val next = state.backInStockAlertKeys.toMutableSet()
            if (next.contains(key)) {
                next.remove(key)
            } else {
                next.add(key)
                armed = true
            }
            val nextNotifs = if (armed) {
                listOf(
                    SlickoNotification(
                        id = "notif_restock_${System.currentTimeMillis()}",
                        title = "Restock Alert Set: $productTitle",
                        body = "We'll ping you the moment $variantLabel is back in stock at your Bengaluru dark store.",
                        timestamp = "Just now",
                        category = SupportAndAlertsData.FILTER_SALES,
                        statusBadge = "Back-in-Stock",
                        isUnread = true,
                        actionLabel = "View Item",
                        targetProductSlug = productSlug
                    )
                ) + state.notifications
            } else state.notifications
            state.copy(backInStockAlertKeys = next, notifications = nextNotifs)
        }
        showToast(if (armed) "Restock Alert ON for $variantLabel" else "Restock Alert removed")
    }

    fun createSharedLookFromCart(): SharedLookSession {
        val state = _uiState.value
        val sourceItems = state.cartItems.mapNotNull { cartItem ->
            val p = state.productBySlug(cartItem.productSlug) ?: return@mapNotNull null
            SharedLookVoteItem(
                productSlug = p.slug,
                title = p.title,
                brand = p.brand,
                variantLabel = "${cartItem.selectedColor} • ${cartItem.selectedSize}",
                priceInr = cartItem.sellerUnitPriceInr ?: p.unitPriceForColor(cartItem.selectedColor),
                drawableRes = p.primaryDrawable,
                imageUrl = p.imageUrl,
                loveVotes = 2,
                skipVotes = 0
            )
        }
        return createSharedLookSession(
            title = "${state.userProfile.name.substringBefore(" ")}'s Cart Poll",
            items = sourceItems
        )
    }

    fun createSharedLookFromWishlist(): SharedLookSession {
        val state = _uiState.value
        val sourceItems = state.wishlistSlugs.mapNotNull { slug ->
            val p = state.productBySlug(slug) ?: return@mapNotNull null
            SharedLookVoteItem(
                productSlug = p.slug,
                title = p.title,
                brand = p.brand,
                variantLabel = p.colors.firstOrNull()?.name ?: p.category,
                priceInr = p.priceInr,
                drawableRes = p.primaryDrawable,
                imageUrl = p.imageUrl,
                loveVotes = 3,
                skipVotes = 0
            )
        }
        return createSharedLookSession(
            title = "${state.userProfile.name.substringBefore(" ")}'s Wishlist Outfit Poll",
            items = sourceItems
        )
    }

    private fun createSharedLookSession(
        title: String,
        items: List<SharedLookVoteItem>
    ): SharedLookSession {
        val state = _uiState.value
        val finalItems = items.ifEmpty {
            SlickoFashionData.defaultSharedLookSession(state.products).items
        }
        val token = "SLK-${(1000..9999).random()}"
        val session = SharedLookSession(
            token = token,
            title = title,
            createdBy = state.userProfile.name,
            items = finalItems,
            comments = listOf(
                SharedLookComment("c_init", "Ananya R.", "Ooh both look fab! Tap ❤️ on your favourite!", "Just now")
            )
        )
        _uiState.update {
            it.copy(
                sharedLookSessions = it.sharedLookSessions + (token to session),
                activeSharedLookToken = token
            )
        }
        return session
    }

    fun voteOnSharedLookItem(token: String, productSlug: String, isLove: Boolean) {
        _uiState.update { state ->
            val existing = state.sharedLookSessions[token] ?: return@update state
            val updated = existing.copy(
                items = existing.items.map { item ->
                    if (item.productSlug == productSlug) {
                        if (isLove) item.copy(loveVotes = item.loveVotes + 1)
                        else item.copy(skipVotes = item.skipVotes + 1)
                    } else item
                }
            )
            state.copy(sharedLookSessions = state.sharedLookSessions + (token to updated))
        }
        val stateAfter = _uiState.value
        if (stateAfter.cloudUserUid != null && token in stateAfter.syncedSharedLookTokens) {
            stateAfter.sharedLookSessions[token]?.let { updatedSession ->
                viewModelScope.launch { cloudRepository.publishSharedLookPoll(updatedSession) }
            }
        }
        showToast(if (isLove) "Voted Love It ❤️" else "Voted Skip 👎")
    }

    fun addSharedLookComment(token: String, author: String, note: String) {
        val cleanNote = note.trim()
        if (cleanNote.isBlank()) return
        val cleanAuthor = author.trim().ifBlank { "Friend" }
        _uiState.update { state ->
            val existing = state.sharedLookSessions[token] ?: return@update state
            val comment = SharedLookComment(
                id = "cmt_${System.currentTimeMillis()}",
                author = cleanAuthor,
                note = cleanNote,
                timestamp = "Just now"
            )
            val updated = existing.copy(comments = listOf(comment) + existing.comments)
            state.copy(sharedLookSessions = state.sharedLookSessions + (token to updated))
        }
        val stateAfter = _uiState.value
        if (stateAfter.cloudUserUid != null && token in stateAfter.syncedSharedLookTokens) {
            stateAfter.sharedLookSessions[token]?.let { updatedSession ->
                viewModelScope.launch { cloudRepository.publishSharedLookPoll(updatedSession) }
            }
        }
        showToast("Note posted to poll!")
    }

    fun addCompleteLookBundleToCart(
        primary: Product,
        selectedPieces: List<OutfitBundlePiece>,
        size: String,
        color: String,
        discountInr: Int
    ) {
        val state = _uiState.value
        var addedCount = 0
        selectedPieces.forEach { piece ->
            val targetProduct = piece.productSlug?.let { state.productBySlug(it) } ?: primary
            val isPrimary = targetProduct.slug == primary.slug
            addToCartInternal(
                product = targetProduct,
                size = if (isPrimary) size else (targetProduct.sizes.firstOrNull() ?: "Standard"),
                color = if (isPrimary) color else (targetProduct.colors.firstOrNull()?.name ?: "Default"),
                quantity = 1,
                sellerUnitPriceInr = if (isPrimary && selectedPieces.size >= 3) {
                    (piece.priceInr - discountInr).coerceAtLeast(199)
                } else piece.priceInr
            )
            addedCount++
        }
        val savingsMsg = if (selectedPieces.size >= 3) " • Saved ${formatInr(discountInr)}!" else ""
        showToast("Added $addedCount Complete-Look items$savingsMsg", "View Cart", "cart")
    }

    // -------------------------------------------------------------------------
    // 1. Snap-to-Shop Visual Search (Gemini Vision + Zero-Permission Photo Picker)
    // -------------------------------------------------------------------------

    fun analyzePhotoForVisualSearch(bitmap: Bitmap, hint: String = "") {
        val catalog = _uiState.value.products
        _uiState.update { it.copy(visualSearchState = AiTaskState.Loading) }
        viewModelScope.launch {
            try {
                val result = aiRepository.analyzePhotoForVisualSearch(
                    bitmap = bitmap,
                    catalog = catalog,
                    styleHint = hint
                )
                _uiState.update { it.copy(visualSearchState = AiTaskState.Success(result)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: TimeoutCancellationException) {
                Log.w(VM_AI_TAG, "Visual search timed out", e)
                _uiState.update {
                    it.copy(visualSearchState = AiTaskState.Error("Visual search timed out. Please retry with a clearer photo."))
                }
            } catch (e: Exception) {
                Log.e(VM_AI_TAG, "Visual search error: ${e.message}", e)
                _uiState.update {
                    it.copy(visualSearchState = AiTaskState.Error(e.localizedMessage ?: "Couldn't analyze photo right now. Please try again."))
                }
            }
        }
    }

    fun resetVisualSearch() {
        _uiState.update { it.copy(visualSearchState = AiTaskState.Idle) }
    }

    // -------------------------------------------------------------------------
    // 2. AI Capsule Wardrobe & Trip Packer (Gemini Structured JSON)
    // -------------------------------------------------------------------------

    fun generateTripCapsulePlan(
        destination: String,
        days: Int,
        budgetInr: Int,
        vibe: String
    ) {
        val state = _uiState.value
        val ownedTitles = state.orders
            .filter { it.status == OrderStatus.DELIVERED }
            .flatMap { it.items }
            .map { it.title }
            .distinct()
        _uiState.update { it.copy(tripPackerState = AiTaskState.Loading) }
        viewModelScope.launch {
            try {
                val plan = aiRepository.generateCapsuleTripPlan(
                    destination = destination.trim().ifBlank { "Goa" },
                    days = days.coerceIn(2, 10),
                    budgetInr = budgetInr.coerceIn(1500, 50_000),
                    vibe = vibe.ifBlank { "Smart Casual" },
                    catalog = state.products,
                    ownedWardrobeTitles = ownedTitles
                )
                _uiState.update { it.copy(tripPackerState = AiTaskState.Success(plan)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: TimeoutCancellationException) {
                Log.w(VM_AI_TAG, "Trip packer timed out", e)
                _uiState.update {
                    it.copy(tripPackerState = AiTaskState.Error("Trip Capsule request timed out. Tap Generate to retry."))
                }
            } catch (e: Exception) {
                Log.e(VM_AI_TAG, "Trip packer failed: ${e.message}", e)
                _uiState.update {
                    it.copy(tripPackerState = AiTaskState.Error(e.localizedMessage ?: "Couldn't generate trip plan right now."))
                }
            }
        }
    }

    fun addTripCapsuleItemsToCart(slugs: List<String>) {
        val state = _uiState.value
        var added = 0
        slugs.distinct().forEach { slug ->
            val p = state.productBySlug(slug)
            if (p != null && p.stockStatus != StockStatus.OUT_OF_STOCK) {
                addToCartInternal(
                    product = p,
                    size = p.sizes.firstOrNull() ?: "M",
                    color = p.colors.firstOrNull()?.name ?: "Default",
                    quantity = 1
                )
                added++
            }
        }
        if (added > 0) {
            showToast("Added $added Trip Capsule piece${if (added > 1) "s" else ""} to Cart!", "View Cart", "cart")
        }
    }

    // -------------------------------------------------------------------------
    // 3. Bengaluru 60-Min Try Before You Buy (Trial Bag)
    // -------------------------------------------------------------------------

    fun addToTrialBag(
        product: Product,
        size: String? = null,
        color: String? = null
    ) {
        if (!SlickoFashionData.isApparelOrFootwear(product)) {
            showToast("Trial Bag supports apparel & footwear only")
            return
        }
        val currentSession = _uiState.value.trialBagSession
        val activeSession = if (currentSession.stage == TrialBagStage.SETTLED) {
            TrialBagSession(
                id = "TB-BLR-${(1000..9999).random()}",
                pinCode = _uiState.value.selectedPinCode,
                hubName = _uiState.value.deliveryPromise.nearestHub.name
            )
        } else currentSession

        if (activeSession.stage != TrialBagStage.DRAFT) {
            showToast("Finish or reset your current Trial Bag to add more items")
            return
        }
        if (activeSession.items.any { it.productSlug == product.slug }) {
            showToast("${product.brand} is already in your Trial Bag", "Trial Bag", "trial_bag")
            return
        }
        if (activeSession.items.size >= TryBeforeYouBuyData.MAX_TRIAL_ITEMS) {
            showToast("Trial Bag holds up to ${TryBeforeYouBuyData.MAX_TRIAL_ITEMS} items per 60-min rider trip")
            return
        }
        val item = TryBeforeYouBuyData.toTrialBagItem(
            product = product,
            size = size ?: (product.sizes.firstOrNull() ?: "M"),
            color = color ?: (product.colors.firstOrNull()?.name ?: "Default")
        )
        _uiState.update { state ->
            state.copy(
                trialBagSession = activeSession.copy(
                    pinCode = state.selectedPinCode,
                    hubName = state.deliveryPromise.nearestHub.name,
                    items = activeSession.items + item
                )
            )
        }
        showToast("Added to 60-Min Trial Bag (${activeSession.items.size + 1}/3)", "Open Bag", "trial_bag")
    }

    fun removeFromTrialBag(productSlug: String) {
        _uiState.update { state ->
            if (state.trialBagSession.stage != TrialBagStage.DRAFT) state
            else state.copy(
                trialBagSession = state.trialBagSession.copy(
                    items = state.trialBagSession.items.filterNot { it.productSlug == productSlug }
                )
            )
        }
    }

    fun selectTrialSlot(slot: String) {
        _uiState.update { state ->
            state.copy(trialBagSession = state.trialBagSession.copy(slotLabel = slot))
        }
    }

    fun bookTrialBag() {
        val state = _uiState.value
        val session = state.trialBagSession
        if (session.items.isEmpty() || session.stage != TrialBagStage.DRAFT) return
        val bookedId = "TB-BLR-${(1000..9999).random()}"
        val updatedSession = session.copy(
            id = bookedId,
            pinCode = state.selectedPinCode,
            hubName = state.deliveryPromise.nearestHub.name,
            stage = TrialBagStage.PACKING
        )
        _uiState.update { it.copy(trialBagSession = updatedSession) }
        if (state.cloudUserUid != null) {
            viewModelScope.launch {
                cloudRepository.saveTrialBagOrder(
                    bagId = updatedSession.id,
                    pinCode = updatedSession.pinCode,
                    hubName = updatedSession.hubName,
                    slotLabel = updatedSession.slotLabel,
                    depositInr = updatedSession.refundableDepositInr,
                    status = updatedSession.stage.name,
                    itemSlugs = updatedSession.items.map { it.productSlug },
                    keptSlugs = updatedSession.items.filter { it.kept }.map { it.productSlug }
                )
            }
        }
        showToast("Trial Bag booked! Rider packing at ${updatedSession.hubName}")
    }

    fun advanceTrialBagStage() {
        val state = _uiState.value
        val nextStage = when (state.trialBagSession.stage) {
            TrialBagStage.PACKING -> TrialBagStage.EN_ROUTE_60_MIN
            TrialBagStage.EN_ROUTE_60_MIN -> TrialBagStage.DOORSTEP_TRIAL
            else -> return
        }
        val updated = state.trialBagSession.copy(stage = nextStage)
        _uiState.update { it.copy(trialBagSession = updated) }
        if (state.cloudUserUid != null) {
            viewModelScope.launch {
                cloudRepository.saveTrialBagOrder(
                    bagId = updated.id,
                    pinCode = updated.pinCode,
                    hubName = updated.hubName,
                    slotLabel = updated.slotLabel,
                    depositInr = updated.refundableDepositInr,
                    status = updated.stage.name,
                    itemSlugs = updated.items.map { it.productSlug },
                    keptSlugs = updated.items.filter { it.kept }.map { it.productSlug }
                )
            }
        }
    }

    fun toggleTrialItemKept(productSlug: String, kept: Boolean) {
        _uiState.update { state ->
            if (state.trialBagSession.stage != TrialBagStage.DOORSTEP_TRIAL) state
            else state.copy(
                trialBagSession = state.trialBagSession.copy(
                    items = state.trialBagSession.items.map { item ->
                        if (item.productSlug == productSlug) item.copy(kept = kept) else item
                    }
                )
            )
        }
    }

    fun completeTrialSettlement() {
        val state = _uiState.value
        val session = state.trialBagSession
        if (session.stage != TrialBagStage.DOORSTEP_TRIAL || session.items.isEmpty()) return

        val settlement = TryBeforeYouBuyData.computeSettlement(session.items, session.refundableDepositInr)
        val settledSession = session.copy(stage = TrialBagStage.SETTLED)
        val nowStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(Date())

        _uiState.update { cur ->
            val nextWalletBalance = cur.slickoCashBalanceInr + settlement.walletRefundInr
            val nextLedger = if (settlement.walletRefundInr > 0) {
                listOf(
                    CashTransaction(
                        id = "txn_trial_${System.currentTimeMillis()}",
                        title = "Trial Bag Deposit Refund (${session.id})",
                        date = "Just now",
                        amountDeltaInr = settlement.walletRefundInr,
                        subtitle = "All ${settlement.returnedCount} items returned at doorstep • Instant Smart Wallet credit"
                    )
                ) + cur.cashTransactions
            } else cur.cashTransactions

            val nextOrders = if (settlement.keptCount > 0) {
                val keptOrderItems = session.items.filter { it.kept }.map { item ->
                    OrderItemSummary(
                        productSlug = item.productSlug,
                        title = item.title,
                        variantLabel = "${item.selectedSize} • ${item.selectedColor}",
                        quantity = 1,
                        unitPriceInr = item.priceInr,
                        drawableRes = item.drawableRes
                    )
                }
                val orderNum = "SLK-TB-${(1000..9999).random()}"
                val trialOrder = Order(
                    orderNumber = orderNum,
                    placedDate = nowStr,
                    estimatedDelivery = "Delivered & tried at doorstep",
                    status = OrderStatus.DELIVERED,
                    items = keptOrderItems,
                    subtotalInr = settlement.keptSubtotalInr,
                    discountInr = settlement.depositAppliedInr,
                    couponDiscountInr = 0,
                    deliveryFeeInr = 0,
                    gstInr = 0,
                    totalInr = settlement.netPayableNowInr,
                    paymentMethodLabel = "Trial Bag Settlement (₹${settlement.depositAppliedInr} deposit adjusted)",
                    address = cur.selectedAddress,
                    courierPartner = "Slicko 60-Min Try Before You Buy",
                    trackingNumber = "TRIAL-$orderNum",
                    trackingSteps = listOf(
                        TrackingStep("Trial Bag Packed", session.hubName, "Completed", true, false),
                        TrackingStep("15-Min Doorstep Trial", session.riderName, "Completed", true, false),
                        TrackingStep("Settled & Delivered", "${settlement.keptCount} kept • ${settlement.returnedCount} returned", "Just now", true, true)
                    )
                )
                listOf(trialOrder) + cur.orders
            } else cur.orders

            cur.copy(
                trialBagSession = settledSession,
                slickoCashBalanceInr = nextWalletBalance,
                cashTransactions = nextLedger,
                orders = nextOrders
            )
        }

        if (state.cloudUserUid != null) {
            viewModelScope.launch {
                cloudRepository.saveTrialBagOrder(
                    bagId = settledSession.id,
                    pinCode = settledSession.pinCode,
                    hubName = settledSession.hubName,
                    slotLabel = settledSession.slotLabel,
                    depositInr = settledSession.refundableDepositInr,
                    status = settledSession.stage.name,
                    itemSlugs = settledSession.items.map { it.productSlug },
                    keptSlugs = settledSession.items.filter { it.kept }.map { it.productSlug }
                )
            }
        }
        syncHomeWidget()
        if (settlement.walletRefundInr > 0) {
            showToast("Returned all items • ${formatInr(settlement.walletRefundInr)} refunded to Smart Wallet!", "Wallet", "account/wallet")
        } else {
            showToast("Trial settled! Paid ${formatInr(settlement.netPayableNowInr)} for ${settlement.keptCount} item(s).")
        }
    }

    fun resetTrialBag() {
        val state = _uiState.value
        _uiState.update {
            it.copy(
                trialBagSession = TrialBagSession(
                    id = "TB-BLR-${(1000..9999).random()}",
                    pinCode = state.selectedPinCode,
                    hubName = state.deliveryPromise.nearestHub.name
                )
            )
        }
    }

    // -------------------------------------------------------------------------
    // 4. Interactive Live Shopping Drops Room
    // -------------------------------------------------------------------------

    fun grabLiveDropToCart(product: Product, flashPriceInr: Int) {
        addToCart(
            product = product,
            size = product.sizes.firstOrNull() ?: "Standard",
            color = product.colors.firstOrNull()?.name ?: "Default",
            quantity = 1,
            sellerId = "slicko_live_drop",
            sellerName = "Slicko Live Studio BLR",
            sellerUnitPriceInr = flashPriceInr
        )
    }

    fun buyNowLiveDrop(product: Product, flashPriceInr: Int) {
        startBuyNow(
            product = product,
            size = product.sizes.firstOrNull() ?: "Standard",
            color = product.colors.firstOrNull()?.name ?: "Default",
            quantity = 1,
            sellerId = "slicko_live_drop",
            sellerName = "Slicko Live Studio BLR",
            sellerUnitPriceInr = flashPriceInr
        )
    }

    // -------------------------------------------------------------------------
    // 5. Firebase Cloud Sync & Live Shared Look Polls (Google Credential Manager)
    // -------------------------------------------------------------------------

    fun onGoogleAuthSuccess(user: FirebaseUser?) {
        if (user == null) return
        val resolvedName = user.displayName?.takeIf { it.isNotBlank() }
            ?: user.email?.substringBefore("@")
                ?.replace(".", " ")
                ?.replace("_", " ")
                ?.split(" ")
                ?.joinToString(" ") { part -> part.replaceFirstChar { it.uppercase() } }
            ?: _uiState.value.userProfile.name.ifBlank { "Slicko Member" }
        val updatedProfile = _uiState.value.userProfile.copy(
            name = resolvedName,
            email = user.email?.takeIf { it.isNotBlank() } ?: _uiState.value.userProfile.email,
            phone = _uiState.value.userProfile.phone.ifBlank { user.phoneNumber.orEmpty() }
        )
        _uiState.update { state ->
            applyProfilePersonalization(
                state.copy(
                    isAuthenticated = true,
                    hasCompletedOnboarding = true,
                    authError = null,
                    authLoading = false,
                    authToken = "google_firebase_${user.uid}",
                    cloudUserUid = user.uid,
                    cloudUserEmail = user.email,
                    cloudSyncStatus = "Connected • ${user.email ?: updatedProfile.name}"
                ),
                updatedProfile
            )
        }
        viewModelScope.launch {
            prefsStore.setOnboardingCompleted(true)
            prefsStore.setAuthenticated(true, "google_firebase_${user.uid}")
            prefsStore.updateProfile(updatedProfile)
        }
        startUserCloudListener(user)
        syncAccountToCloudNow()
        showToast("Welcome to Slicko, ${updatedProfile.firstName}! Cloud Sync active.")
    }

    private fun startUserCloudListener(user: FirebaseUser) {
        userCloudListenerJob?.cancel()
        userCloudListenerJob = viewModelScope.launch {
            cloudRepository.observeUserCloudSnapshot()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w("SlickoCloudSync", "User snapshot listener paused: ${error.message}")
                    _uiState.update {
                        it.copy(cloudSyncStatus = "Cloud Sync standby • ${user.email ?: "Signed In"}")
                    }
                }
                .collect { snapshot ->
                    if (snapshot != null) {
                        val lang = AppLanguage.entries.firstOrNull { it.name == snapshot.appLanguage }
                        _uiState.update { state ->
                            state.copy(
                                selectedPinCode = snapshot.selectedPinCode.ifBlank { state.selectedPinCode },
                                appLanguage = lang ?: state.appLanguage,
                                wishlistSlugs = (state.wishlistSlugs + snapshot.wishlistSlugs).toSet(),
                                cloudSyncStatus = "Live Synced • ${user.email ?: snapshot.displayName}"
                            )
                        }
                        syncHomeWidget()
                    }
                }
        }
    }

    fun syncAccountToCloudNow() {
        val state = _uiState.value
        if (state.cloudUserUid == null) {
            showToast("Sign in with Google first to sync to Firestore Cloud")
            return
        }
        _uiState.update { it.copy(isCloudSyncing = true) }
        viewModelScope.launch {
            val result = cloudRepository.syncUserCloudSnapshot(
                displayName = state.userProfile.name,
                email = state.cloudUserEmail ?: state.userProfile.email,
                walletBalanceInr = state.slickoCashBalanceInr,
                slickoCoins = state.slickoCoins,
                selectedPinCode = state.selectedPinCode,
                appLanguageCode = state.appLanguage.name,
                wishlistSlugs = state.wishlistSlugs.toList()
            )
            _uiState.update {
                it.copy(
                    isCloudSyncing = false,
                    cloudSyncStatus = if (result.isSuccess) {
                        "Synced just now • ${state.cloudUserEmail ?: state.userProfile.name}"
                    } else {
                        "Sync pending • Check connection"
                    }
                )
            }
            if (result.isSuccess) {
                showToast("Account, wishlist & PIN synced to SLICKO Cloud!")
            } else {
                showToast("Cloud sync retry queued: ${result.exceptionOrNull()?.localizedMessage ?: "Offline"}")
            }
        }
    }

    fun publishSharedLookToCloud(token: String) {
        val state = _uiState.value
        if (state.cloudUserUid == null) {
            showToast("Sign in with Google to publish a live cloud poll")
            return
        }
        val session = state.sharedLookSessions[token] ?: return
        _uiState.update { it.copy(isCloudSyncing = true) }
        viewModelScope.launch {
            val result = cloudRepository.publishSharedLookPoll(session)
            _uiState.update { cur ->
                cur.copy(
                    isCloudSyncing = false,
                    syncedSharedLookTokens = if (result.isSuccess) cur.syncedSharedLookTokens + token else cur.syncedSharedLookTokens
                )
            }
            if (result.isSuccess) {
                observeSharedLookInCloud(token)
                showToast("Live Cloud Poll active! Share code $token with friends")
            } else {
                showToast("Couldn't sync poll: ${result.exceptionOrNull()?.localizedMessage ?: "Network error"}")
            }
        }
    }

    fun joinCloudSharedLookPoll(rawToken: String) {
        val cleanToken = rawToken.trim().uppercase().replace(Regex("[^A-Z0-9_\\-]"), "")
        if (cleanToken.length < 4) {
            showToast("Enter a valid poll code (e.g. SLK-LOOK-2026)")
            return
        }
        if (_uiState.value.cloudUserUid == null) {
            showToast("Sign in with Google to join a friend's live cloud poll")
            return
        }
        _uiState.update {
            it.copy(
                activeSharedLookToken = cleanToken,
                syncedSharedLookTokens = it.syncedSharedLookTokens + cleanToken
            )
        }
        observeSharedLookInCloud(cleanToken)
        showToast("Joined live cloud poll $cleanToken")
    }

    private fun observeSharedLookInCloud(token: String) {
        sharedLookCloudListenerJob?.cancel()
        sharedLookCloudListenerJob = viewModelScope.launch {
            cloudRepository.observeSharedLookPoll(
                token = token,
                catalogLookup = { slug -> _uiState.value.productBySlug(slug) }
            )
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w("SlickoCloudSync", "Shared look listener ended: ${error.message}")
                }
                .collect { remoteSession ->
                    if (remoteSession != null) {
                        _uiState.update { state ->
                            state.copy(
                                sharedLookSessions = state.sharedLookSessions + (remoteSession.token to remoteSession),
                                activeSharedLookToken = remoteSession.token,
                                syncedSharedLookTokens = state.syncedSharedLookTokens + remoteSession.token
                            )
                        }
                    }
                }
        }
    }

    fun prepareForCloudSignOut() {
        stopCloudListeners()
        _uiState.update {
            it.copy(
                cloudUserUid = null,
                cloudUserEmail = null,
                isCloudSyncing = false,
                cloudSyncStatus = "Local Mode • Sign in with Google for Cloud Sync"
            )
        }
    }

    private fun stopCloudListeners() {
        userCloudListenerJob?.cancel()
        userCloudListenerJob = null
        sharedLookCloudListenerJob?.cancel()
        sharedLookCloudListenerJob = null
    }

    // -------------------------------------------------------------------------
    // 6. Android Home-Screen Widget Synchronization
    // -------------------------------------------------------------------------

    fun syncHomeWidget() {
        try {
            val state = _uiState.value
            val latestOrder = state.orders.firstOrNull()
            val promise = state.deliveryPromise
            val hubBadge = if (promise.isExpress60MinEligible) {
                "⚡ ~${promise.etaMinutes}m BLR • ${state.selectedPinCode}"
            } else {
                "Standard • ${state.selectedPinCode}"
            }
            SlickoWidgetSync.saveAndBroadcast(
                context = getApplication(),
                snapshot = SlickoWidgetSnapshot(
                    walletBalanceInr = state.slickoCashBalanceInr,
                    slickoCoins = state.slickoCoins,
                    streakDays = state.dailyStreakDays,
                    pinCode = state.selectedPinCode,
                    hubBadge = hubBadge,
                    orderNumber = latestOrder?.orderNumber ?: "SLK-2026-8841",
                    orderStatusLabel = latestOrder?.status?.label ?: "Ready to Shop",
                    orderEtaSubtitle = latestOrder?.estimatedDelivery ?: "Express from ${promise.nearestHub.name}"
                )
            )
        } catch (_: Throwable) {
            // Safe no-op in non-widget test harnesses
        }
    }

    override fun onCleared() {
        stopCloudListeners()
        super.onCleared()
    }
}
