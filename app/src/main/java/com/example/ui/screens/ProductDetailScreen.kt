package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import coil.compose.AsyncImage
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.AiReviewSummaryResult
import com.example.data.model.AiTaskState
import com.example.data.model.Product
import com.example.data.model.StockStatus
import com.example.data.model.TeamDealState
import com.example.data.model.formatInr
import com.example.data.model.formatReviewCount
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.components.SlickoGlassFloatingBar
import com.example.ui.components.SlickoGlassSurface
import com.example.ui.components.ai.AiOutfitStylistCard
import com.example.data.fashion.FitPreferences
import com.example.data.fashion.OutfitBundlePiece
import com.example.data.fashion.PreferredFit
import com.example.data.fashion.SlickoFashionData
import com.example.data.geo.GeoPoint
import com.example.data.i18n.LocalSlickoStrings
import com.example.data.marketplace.ExchangeCondition
import com.example.data.marketplace.ProductQuestion
import com.example.data.marketplace.SlickoMarketplaceData
import com.example.ui.components.ai.AiReviewSummaryCloud
import com.example.ui.components.product.ArTryOnModal
import com.example.ui.components.product.CategoryServiceAddOnsCard
import com.example.ui.components.product.ColorMorphGallery
import com.example.ui.components.product.CompleteTheLookBundleCard
import com.example.ui.components.product.CraftTrustBadgePill
import com.example.ui.components.product.FitConfidenceBadge
import com.example.ui.components.product.FitPredictorPill
import com.example.ui.components.product.FrequentlyBoughtTogetherCard
import com.example.ui.components.product.PriceHistorySparkline
import com.example.ui.components.product.ProductQaSection
import com.example.ui.components.product.SellerBuyBoxCard
import com.example.ui.components.product.SellerComparisonDrawer
import com.example.ui.components.product.SmartFitScoreModal
import com.example.ui.components.product.StickyMiniAddBar
import com.example.ui.components.product.SubscribeAndSaveCard
import com.example.ui.components.product.TeamDealCard
import com.example.ui.components.product.VerifiedReviewsSection
import com.example.ui.components.toPillTone
import com.example.ui.theme.RatingGold
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle
import kotlin.math.roundToInt

@Composable
fun ProductDetailScreen(
    product: Product,
    allProducts: List<Product> = emptyList(),
    isWishlisted: Boolean,
    reviewSummaryState: AiTaskState<AiReviewSummaryResult> = AiTaskState.Idle,
    stylistNoteState: AiTaskState<String> = AiTaskState.Idle,
    teamDealState: TeamDealState? = null,
    onBack: () -> Unit,
    onToggleWishlist: () -> Unit,
    onAddToCart: (size: String, color: String, quantity: Int) -> Unit,
    onBuyNow: (size: String, color: String, quantity: Int) -> Unit = { s, c, q -> onAddToCart(s, c, q) },
    onAddBundleToCart: (size: String, color: String) -> Unit = { s, c -> onAddToCart(s, c, 1) },
    onSummarizeReviewsAi: () -> Unit = {},
    onGenerateStylistNoteAi: () -> Unit = {},
    onJoinTeamDeal: (String) -> Unit = {},
    onSubscribeProduct: (Int) -> Unit = {},
    userCoords: GeoPoint = GeoPoint(12.9296, 77.5844),
    selectedPinCode: String = "560041",
    preferredSellerId: String? = null,
    customQuestions: List<ProductQuestion> = emptyList(),
    upvotedQuestionIds: Set<String> = emptySet(),
    helpfulReviewIds: Set<String> = emptySet(),
    onSelectSeller: (sellerId: String, sellerName: String, priceInr: Int) -> Unit = { _, _, _ -> },
    onAskQuestion: (String) -> Unit = {},
    onUpvoteQuestion: (String) -> Unit = {},
    onToggleReviewHelpful: (String) -> Unit = {},
    onAddToCartConfigured: (
        size: String,
        color: String,
        quantity: Int,
        sellerId: String,
        sellerName: String,
        unitPriceInr: Int,
        addOnLabels: List<String>,
        addOnTotalInr: Int,
        exchangeCreditInr: Int
    ) -> Unit = { s, c, q, _, _, _, _, _, _ -> onAddToCart(s, c, q) },
    onBuyNowConfigured: (
        size: String,
        color: String,
        quantity: Int,
        sellerId: String,
        sellerName: String,
        unitPriceInr: Int,
        addOnLabels: List<String>,
        addOnTotalInr: Int,
        exchangeCreditInr: Int
    ) -> Unit = { s, c, q, _, _, _, _, _, _ -> onBuyNow(s, c, q) },
    fitPreferences: FitPreferences = FitPreferences(),
    backInStockAlertKeys: Set<String> = emptySet(),
    onSaveFitPreferences: (heightCm: Int, weightKg: Int, preferredFit: PreferredFit) -> Unit = { _, _, _ -> },
    onToggleBackInStockAlert: (variantLabel: String) -> Unit = {},
    onAddCompleteLook: (List<OutfitBundlePiece>, size: String, color: String, discountInr: Int) -> Unit = { _, _, _, _ -> },
    onAddToTrialBag: ((size: String, color: String) -> Unit)? = null,
    userName: String = "",
    userFirstName: String = "You"
) {
    val ext = SlickoThemeTokens.extended
    val i18n = LocalSlickoStrings.current
    val haptics = LocalHapticFeedback.current
    val listState = rememberLazyListState()

    val displayedSizes = remember(product.slug) {
        product.sizes.ifEmpty { listOf("Standard") }
    }
    val fitScoreResult = remember(product.slug, fitPreferences) {
        SlickoFashionData.computeFitScore(product, fitPreferences)
    }
    val recommendedSize = fitScoreResult.recommendedSize
    val craftBadge = remember(product.slug) {
        SlickoFashionData.getCraftBadgeForProduct(product)
    }

    var selectedSize by remember(product.slug) { mutableStateOf(recommendedSize) }
    var selectedColorVariant by remember(product.slug) { mutableStateOf(product.colors.firstOrNull()) }
    var quantity by remember(product.slug) { mutableIntStateOf(1) }
    var showFitSheet by remember { mutableStateOf(false) }
    var showArModal by remember { mutableStateOf(false) }
    var showSellerDrawer by remember { mutableStateOf(false) }
    var selectedSentimentTag by remember(product.slug) { mutableStateOf<String?>(null) }
    var selectedAddOnIds by remember(product.slug) { mutableStateOf<Set<String>>(emptySet()) }
    var exchangeEnabled by remember(product.slug) { mutableStateOf(false) }
    var selectedExchangeBrandIndex by remember(product.slug) { mutableIntStateOf(0) }
    var selectedExchangeCondition by remember(product.slug) { mutableStateOf(ExchangeCondition.FLAWLESS) }

    val selectedColorName = selectedColorVariant?.name ?: "Default"
    val allSellerOffers = remember(product.slug, selectedColorName) {
        SlickoMarketplaceData.getSellerOffersForProduct(product, selectedColorName)
    }
    val winningOffer = remember(product.slug, selectedColorName, selectedPinCode, userCoords, preferredSellerId) {
        SlickoMarketplaceData.selectWinningBuyBox(
            product = product,
            selectedColorName = selectedColorName,
            customerPinCode = selectedPinCode,
            customerCoords = userCoords,
            preferredSellerId = preferredSellerId
        )
    }
    val availableAddOns = remember(product.slug) { SlickoMarketplaceData.getServiceAddOnsForProduct(product) }
    val selectedAddOns = remember(availableAddOns, selectedAddOnIds) {
        availableAddOns.filter { it.id in selectedAddOnIds }
    }
    val addOnTotalInr = remember(selectedAddOns) { selectedAddOns.sumOf { it.priceInr } }
    val exchangeCreditInr = remember(exchangeEnabled, selectedExchangeBrandIndex, selectedExchangeCondition) {
        if (!exchangeEnabled) 0
        else {
            val brand = SlickoMarketplaceData.exchangeBrands.getOrElse(selectedExchangeBrandIndex) {
                SlickoMarketplaceData.exchangeBrands.first()
            }
            (brand.baseValueInr * selectedExchangeCondition.multiplier).roundToInt()
        }
    }

    val activePriceInr = (winningOffer.sellingPriceInr + addOnTotalInr - exchangeCreditInr).coerceAtLeast(199)
    val activeMrpInr = winningOffer.mrpInr
    val activeDiscountPercent = if (activeMrpInr > winningOffer.sellingPriceInr) {
        (((activeMrpInr - winningOffer.sellingPriceInr) * 100) / activeMrpInr)
    } else product.discountPercent
    val companionProducts = remember(product.slug, allProducts) {
        allProducts.filter { it.slug != product.slug }.take(2)
    }
    val isOutOfStock = product.stockStatus == StockStatus.OUT_OF_STOCK

    val showStickyMiniBar by remember {
        derivedStateOf { listState.firstVisibleItemIndex >= 2 }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Pinch-Zoom ColorMorphGallery
            item {
                ColorMorphGallery(
                    product = product,
                    selectedColor = selectedColorVariant,
                    onBack = onBack
                )
            }

            // 2. Primary Product Info Card (Brand, Title, Rating, Price, Stock, AR Try-On, Wishlist)
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = product.brand.uppercase(),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = ext.emeraldBg,
                                    modifier = Modifier
                                        .testTag("pdp_ar_tryon_button")
                                        .clickable { showArModal = true }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ViewInAr,
                                            contentDescription = "AR Try-On",
                                            tint = ext.emeraldFg,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "AR Try-On",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = ext.emeraldFg
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onToggleWishlist()
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(48.dp)
                                        .testTag("pdp_wishlist_button")
                                ) {
                                    Icon(
                                        imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = if (isWishlisted) "Remove from wishlist" else "Add to wishlist",
                                        tint = if (isWishlisted) ext.roseFg else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Text(
                            text = product.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = RatingGold, modifier = Modifier.size(16.dp))
                            Text(
                                text = "${product.rating}",
                                style = TabularNumericStyle.copy(fontSize = 13.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "(${formatReviewCount(product.reviewCount)} reviews)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            SemanticStatusPill(product.stockStatus.label, product.stockStatus.toPillTone())
                        }

                        // Unified Scannable Price, MRP, Discount & Cashback Cluster
                        SlickoGlassSurface(
                            shape = RoundedCornerShape(16.dp),
                            strong = false,
                            elevation = 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pdp_price_cluster")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = formatInr(activePriceInr),
                                        style = TabularPriceStyle.copy(fontSize = 26.sp),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    if (activeMrpInr > activePriceInr) {
                                        Text(
                                            text = formatInr(activeMrpInr),
                                            style = TabularNumericStyle.copy(
                                                fontSize = 14.sp,
                                                textDecoration = TextDecoration.LineThrough
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(bottom = 3.dp)
                                        )
                                        SemanticStatusPill("$activeDiscountPercent% OFF", PillTone.EMERALD)
                                    }
                                }
                                Text(
                                    text = "Inclusive of all taxes${if (activeMrpInr > activePriceInr) " • You save ${formatInr(activeMrpInr - activePriceInr)}" else ""}",
                                    style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (product.isCashbackEligibleCategory) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = ext.emeraldBg,
                                        border = BorderStroke(1.dp, ext.emeraldFg.copy(alpha = 0.25f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("pdp_cashback_eligible_pill")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.CardGiftcard,
                                                contentDescription = null,
                                                tint = ext.emeraldFg,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Eligible for ₹100 Cashback • Shop ₹500+ in qualifying categories",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = ext.emeraldFg
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (craftBadge != null) {
                            CraftTrustBadgePill(badge = craftBadge)
                        }
                    }
                }
            }

            // 3. Variant Selection Card (Colors, Sizes, Fit Predictor, Quantity)
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (product.colors.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                val colorDelta = selectedColorVariant?.priceDeltaInr ?: 0
                                val deltaSuffix = if (colorDelta > 0) " (+${formatInr(colorDelta)})" else ""
                                Text(
                                    text = "Color: $selectedColorName$deltaSuffix",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    product.colors.forEach { variant ->
                                        val isSelected = variant.name == selectedColorVariant?.name
                                        val isLight = variant.composeColor.luminance() > 0.72f
                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(variant.composeColor)
                                                .border(
                                                    width = if (isSelected) 2.5.dp else 1.dp,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else ext.border,
                                                    shape = CircleShape
                                                )
                                                .testTag("color_swatch_${variant.name}")
                                                .clickable {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    selectedColorVariant = variant
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Filled.Check,
                                                    contentDescription = "${variant.name} selected",
                                                    tint = if (isLight) Color(0xFF1C1917) else Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Select Size", style = MaterialTheme.typography.titleSmall)
                                FitPredictorPill(
                                    recommendedSize = recommendedSize,
                                    onClick = { showFitSheet = true }
                                )
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(displayedSizes) { size ->
                                    val chosen = size == selectedSize
                                    val isRecommended = size == recommendedSize
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = when {
                                            chosen -> MaterialTheme.colorScheme.primary
                                            isRecommended -> ext.emeraldBg
                                            else -> MaterialTheme.colorScheme.background
                                        },
                                        border = BorderStroke(
                                            if (chosen || isRecommended) 1.5.dp else 1.dp,
                                            if (chosen || isRecommended) MaterialTheme.colorScheme.primary else ext.border
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("size_chip_$size")
                                            .clickable {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedSize = size
                                            }
                                    ) {
                                        Text(
                                            text = if (isRecommended) "$size ★" else size,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = if (isRecommended || chosen) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = when {
                                                chosen -> MaterialTheme.colorScheme.onPrimary
                                                isRecommended -> ext.emeraldFg
                                                else -> MaterialTheme.colorScheme.onSurface
                                            },
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }

                            FitConfidenceBadge(
                                selectedSize = selectedSize,
                                recommendedSize = recommendedSize,
                                fitResult = fitScoreResult
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Quantity", style = MaterialTheme.typography.titleSmall)
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, ext.border)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { if (quantity > 1) quantity-- },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity", modifier = Modifier.size(16.dp))
                                    }
                                    Text(
                                        text = quantity.toString(),
                                        style = TabularNumericStyle.copy(fontSize = 15.sp),
                                        modifier = Modifier.padding(horizontal = 10.dp)
                                    )
                                    IconButton(
                                        onClick = { if (quantity < 10) quantity++ },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = "Increase quantity", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3b. Saree & Traditional Craftsmanship Metadata Card (Blouse Piece, Weave/Material & Colour Swatch Thumbnails)
            if (product.tags.any { it in setOf("saree", "ethnic", "wedding", "banarasi") }) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(0xFFB45309).copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("pdp_traditional_metadata_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFFB45309),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Handloom & Traditional Highlights",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                                )
                            }

                            val isSaree = product.tags.contains("saree") || product.tags.contains("banarasi")
                            val inclusionText = product.specifications["Length"]
                                ?: product.specifications["Includes"]
                                ?: "5.5m Saree + 0.8m Unstitched Zari Blouse Piece Included"
                            val fabricText = product.specifications["Fabric"] ?: "Pure Katan Silk Blend with Gold Zari Weave"
                            val originText = product.specifications["Origin"] ?: "Authentic Handloom Certified"

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ext.emeraldBg,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Filled.Checkroom, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(14.dp))
                                            Text(
                                                text = if (isSaree) "Blouse Piece Included" else "Set Includes",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = ext.emeraldFg
                                            )
                                        }
                                        Text(
                                            text = inclusionText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.background,
                                    border = BorderStroke(1.dp, ext.border),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Filled.Verified, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(14.dp))
                                            Text(
                                                text = "Weave & Material",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = Color(0xFFB45309)
                                            )
                                        }
                                        Text(
                                            text = fabricText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "Craftsmanship: $originText • Tap any shade below to preview live drape",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (product.colors.size > 1) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(product.colors) { variant ->
                                        val active = variant.name == selectedColorVariant?.name
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier
                                                .testTag("saree_swatch_preview_${variant.name}")
                                                .clickable {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    selectedColorVariant = variant
                                                }
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(56.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .border(
                                                        width = if (active) 2.dp else 1.dp,
                                                        color = if (active) MaterialTheme.colorScheme.primary else ext.border,
                                                        shape = RoundedCornerShape(12.dp)
                                                    )
                                            ) {
                                                AsyncImage(
                                                    model = variant.imageUrl ?: product.imageUrl ?: product.primaryDrawable,
                                                    placeholder = painterResource(id = product.primaryDrawable),
                                                    error = painterResource(id = product.primaryDrawable),
                                                    contentDescription = "${variant.name} shade preview",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                            Text(
                                                text = variant.name.substringBefore(" "),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                                    fontSize = 10.sp
                                                ),
                                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3b. Multi-Seller Buy Box & Seller Comparison Drawer Trigger
            item {
                SellerBuyBoxCard(
                    winningOffer = winningOffer,
                    allOffers = allSellerOffers,
                    onOpenSellerDrawer = { showSellerDrawer = true },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 3c. Category-Smart Service Add-Ons & Old-Item Exchange Estimator
            item {
                CategoryServiceAddOnsCard(
                    product = product,
                    selectedAddOnIds = selectedAddOnIds,
                    onToggleAddOn = { option ->
                        selectedAddOnIds = if (selectedAddOnIds.contains(option.id)) {
                            selectedAddOnIds - option.id
                        } else {
                            selectedAddOnIds + option.id
                        }
                    },
                    exchangeEnabled = exchangeEnabled,
                    selectedExchangeBrandIndex = selectedExchangeBrandIndex,
                    selectedExchangeCondition = selectedExchangeCondition,
                    onToggleExchange = { exchangeEnabled = it },
                    onSelectExchangeBrand = { selectedExchangeBrandIndex = it },
                    onSelectExchangeCondition = { selectedExchangeCondition = it },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 4. 30-Day Price History Sparkline
            item {
                PriceHistorySparkline(
                    product = product,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 4b. Complete the Look 3-Item AI Bundler (Save ₹350)
            item {
                CompleteTheLookBundleCard(
                    primary = product,
                    catalog = allProducts,
                    onAddCompleteLook = { pieces, discount ->
                        onAddCompleteLook(pieces, selectedSize, selectedColorName, discount)
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 5. Team Deal (Group-Buy 25% Off)
            item {
                TeamDealCard(
                    product = product,
                    dealState = teamDealState,
                    onJoinOrInvite = onJoinTeamDeal,
                    userCoords = userCoords,
                    currentUserFirstName = userFirstName,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 6. Subscribe & Save 10%
            item {
                SubscribeAndSaveCard(
                    product = product,
                    onSubscribe = onSubscribeProduct,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 7. Frequently Bought Together & AI Outfit Stylist
            item {
                FrequentlyBoughtTogetherCard(
                    product = product,
                    onAddBundle = { onAddBundleToCart(selectedSize, selectedColorName) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            if (companionProducts.isNotEmpty()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        AiOutfitStylistCard(
                            primaryProduct = product,
                            companions = companionProducts,
                            stylistState = stylistNoteState,
                            onRequestStylistNote = onGenerateStylistNoteAi,
                            onAddFullLook = { onAddBundleToCart(selectedSize, selectedColorName) }
                        )
                    }
                }
            }

            // 7b. Bengaluru 60-Min Try Before You Buy Card (Apparel & Footwear)
            if (onAddToTrialBag != null && SlickoFashionData.isApparelOrFootwear(product) && !isOutOfStock) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = ext.emeraldBg),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("pdp_try_before_buy_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "60-Min Try Before You Buy (BLR)",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ext.emeraldFg
                                )
                                Text(
                                    text = "Try $selectedSize • $selectedColorName at home • ₹199 refundable deposit",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.emeraldFg.copy(alpha = 0.85f)
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onAddToTrialBag(selectedSize, selectedColorName)
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ext.emeraldFg),
                                modifier = Modifier.testTag("pdp_add_to_trial_bag_button")
                            ) {
                                Text("Try at Home", color = ext.emeraldFg, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 8. Description & Specifications
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Product Details", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = product.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        HorizontalDivider(color = ext.border)
                        product.specifications.forEach { (k, v) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(k, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(v, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                            }
                        }
                    }
                }
            }

            // 9. AI Review Digest + Verified Buyer Reviews
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    AiReviewSummaryCloud(
                        summaryState = reviewSummaryState,
                        onGenerateSummary = onSummarizeReviewsAi,
                        onSelectSentimentTag = { selectedSentimentTag = it },
                        selectedSentimentTag = selectedSentimentTag
                    )
                }
            }

            item {
                VerifiedReviewsSection(
                    product = product,
                    helpfulReviewIds = helpfulReviewIds,
                    onToggleHelpful = onToggleReviewHelpful,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 10. Searchable Buyer & Seller Q&A
            item {
                ProductQaSection(
                    product = product,
                    customQuestions = customQuestions,
                    upvotedQuestionIds = upvotedQuestionIds,
                    onAskQuestion = onAskQuestion,
                    onUpvoteQuestion = onUpvoteQuestion,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Sticky Bottom Action Bar (Primary: Add to Cart + Buy Now; Transitions to StickyMiniAddBar on scroll)
        if (!showStickyMiniBar) {
            SlickoGlassFloatingBar(
                topCornerRadius = 20.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val variantAlertKey = "${product.slug}|$selectedColorName • $selectedSize"
                    val isRestockArmed = backInStockAlertKeys.contains(variantAlertKey)

                    if (isOutOfStock) {
                        SlickoEspressoButton(
                            text = if (isRestockArmed) "Restock Alert ON ✓" else i18n.notifyWhenBack,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleBackInStockAlert("$selectedColorName • $selectedSize")
                            },
                            trailingIcon = {
                                Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("pdp_notify_back_in_stock_button")
                        )
                    } else {
                        OutlinedButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onAddToCartConfigured(
                                    selectedSize,
                                    selectedColorName,
                                    quantity,
                                    winningOffer.seller.id,
                                    winningOffer.seller.businessName,
                                    winningOffer.sellingPriceInr,
                                    selectedAddOns.map { it.title },
                                    addOnTotalInr,
                                    exchangeCreditInr
                                )
                            },
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("pdp_add_to_cart_button")
                        ) {
                            Text(
                                text = i18n.addToCart,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        SlickoEspressoButton(
                            text = i18n.buyNow,
                            onClick = {
                                onBuyNowConfigured(
                                    selectedSize,
                                    selectedColorName,
                                    quantity,
                                    winningOffer.seller.id,
                                    winningOffer.seller.businessName,
                                    winningOffer.sellingPriceInr,
                                    selectedAddOns.map { it.title },
                                    addOnTotalInr,
                                    exchangeCreditInr
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("pdp_buy_now_button")
                        )
                    }
                }
            }
        }

        StickyMiniAddBar(
            visible = showStickyMiniBar && !isOutOfStock,
            product = product,
            selectedSize = selectedSize,
            quantity = quantity,
            onAddClick = {
                onAddToCartConfigured(
                    selectedSize,
                    selectedColorName,
                    quantity,
                    winningOffer.seller.id,
                    winningOffer.seller.businessName,
                    winningOffer.sellingPriceInr,
                    selectedAddOns.map { it.title },
                    addOnTotalInr,
                    exchangeCreditInr
                )
            },
            activePriceInr = activePriceInr,
            activeImageUrl = selectedColorVariant?.imageUrl ?: product.imageUrl,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showFitSheet) {
        SmartFitScoreModal(
            product = product,
            fitPreferences = fitPreferences,
            onSavePreferences = onSaveFitPreferences,
            onApplyRecommendedSize = { selectedSize = it },
            onDismiss = { showFitSheet = false }
        )
    }

    if (showArModal) {
        ArTryOnModal(
            product = product,
            onAddToCart = {
                showArModal = false
                onAddToCart(selectedSize, selectedColorName, quantity)
            },
            onDismiss = { showArModal = false }
        )
    }

    if (showSellerDrawer) {
        SellerComparisonDrawer(
            productTitle = product.title,
            offers = allSellerOffers,
            activeSellerId = winningOffer.seller.id,
            customerPinCode = selectedPinCode,
            customerCoords = userCoords,
            onSelectSeller = { offer ->
                onSelectSeller(offer.seller.id, offer.seller.businessName, offer.sellingPriceInr)
            },
            onDismiss = { showSellerDrawer = false }
        )
    }
}
