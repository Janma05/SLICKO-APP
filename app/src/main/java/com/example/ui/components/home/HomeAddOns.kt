package com.example.ui.components.home

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.catalog.SlickoCatalogData
import com.example.data.i18n.LocalLiteMode
import com.example.data.model.Product
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.components.SlickoGlassPill
import com.example.ui.components.SlickoLivePulseDot
import com.example.ui.components.slickoTactileClickable
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.AntiqueGoldLuminous
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.RatingGold
import com.example.ui.theme.RoyalGarnet
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoEspresso
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle
import kotlinx.coroutines.delay
import kotlin.math.absoluteValue

data class StoryDropItem(
    val id: String,
    val title: String,
    val badge: String,
    val headline: String,
    val subline: String,
    @DrawableRes val imageRes: Int,
    val ringColors: List<Color>,
    val ctaLabel: String,
    val targetSlug: String?,
    val targetAction: String // "product", "under999", "footwear", "all"
)

val slickoStoryDrops = listOf(
    StoryDropItem(
        id = "flash_drops",
        title = "Flash Drops",
        badge = "LIVE • 58% OFF",
        headline = "Nike Air Force 1 '07 Low",
        subline = "Limited Bengaluru vault drop at ₹2,499 with instant SLICKO10 eligibility.",
        imageRes = SlickoCatalogData.sneakerDrawable,
        ringColors = listOf(RoyalGarnet, AntiqueGoldLuminous),
        ctaLabel = "Shop This Look",
        targetSlug = "nike-air-force-1",
        targetAction = "product"
    ),
    StoryDropItem(
        id = "under_999",
        title = "Under ₹999",
        badge = "BUDGET FINDS",
        headline = "Curated Home & Botanical Skincare",
        subline = "Hand-thrown stoneware vases & Kashmiri saffron serums starting at ₹749.",
        imageRes = SlickoCatalogData.lifestyleDrawable,
        ringColors = listOf(AntiqueGoldLuminous, Color(0xFF8C263B)),
        ctaLabel = "Shop Under ₹999",
        targetSlug = null,
        targetAction = "under999"
    ),
    StoryDropItem(
        id = "sneaker_vault",
        title = "Sneaker Vault",
        badge = "AUTHENTICATED",
        headline = "Court Heritage & Everyday Kicks",
        subline = "Nike, Adidas & Puma silhouettes with UK 6–11 fit predictor.",
        imageRes = SlickoCatalogData.heroBannerDrawable,
        ringColors = listOf(RoyalGarnet, AntiqueGold),
        ctaLabel = "Shop This Look",
        targetSlug = null,
        targetAction = "footwear"
    ),
    StoryDropItem(
        id = "blr_same_day",
        title = "Bengaluru\nSame-Day",
        badge = "PIN 560041 EXPRESS",
        headline = "Audio & Smart Tech Today",
        subline = "Order boAt Airdopes & Fire-Boltt Ninja Call before 5 PM for tonight's drop.",
        imageRes = SlickoCatalogData.audioDrawable,
        ringColors = listOf(SlickoEmerald, AntiqueGoldLuminous),
        ctaLabel = "Shop This Look",
        targetSlug = "boat-airdopes-141",
        targetAction = "product"
    )
)

@Composable
fun StoryDropRings(
    countdownText: String = "04 : 12 : 33",
    products: List<Product> = SlickoCatalogData.products,
    onOpenProduct: (String) -> Unit,
    onQuickAddProduct: (Product) -> Unit = {},
    onOpenUnder999: () -> Unit,
    onOpenCategory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeStoryIndex by remember { mutableStateOf<Int?>(null) }
    val haptics = LocalHapticFeedback.current

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        itemsIndexed(slickoStoryDrops) { idx, story ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .width(76.dp)
                    .testTag("story_ring_${story.id}")
                    .slickoTactileClickable(pressedScale = 0.97f) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        activeStoryIndex = idx
                    }
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(Brush.sweepGradient(story.ringColors))
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.background)
                        .padding(2.5.dp)
                ) {
                    Image(
                        painter = painterResource(id = story.imageRes),
                        contentDescription = story.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
                Text(
                    text = story.title.replace("\n", " "),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    if (activeStoryIndex != null) {
        StoryDropViewerDialog(
            initialIndex = activeStoryIndex!!,
            stories = slickoStoryDrops,
            countdownText = countdownText,
            products = products,
            onDismiss = { activeStoryIndex = null },
            onQuickAddFromStory = { product ->
                onQuickAddProduct(product)
            },
            onShopStory = { story ->
                activeStoryIndex = null
                when (story.targetAction) {
                    "product" -> story.targetSlug?.let(onOpenProduct)
                    "under999" -> onOpenUnder999()
                    "footwear" -> onOpenCategory("Footwear")
                    else -> onOpenCategory("All")
                }
            }
        )
    }
}

@Composable
private fun StoryDropViewerDialog(
    initialIndex: Int,
    stories: List<StoryDropItem>,
    countdownText: String,
    products: List<Product>,
    onDismiss: () -> Unit,
    onQuickAddFromStory: (Product) -> Unit,
    onShopStory: (StoryDropItem) -> Unit
) {
    var currentIndex by remember { mutableIntStateOf(initialIndex) }
    var progress by remember { mutableFloatStateOf(0f) }
    var isPaused by remember { mutableStateOf(false) }
    var addedInStoryIds by remember { mutableStateOf(emptySet<String>()) }

    LaunchedEffect(currentIndex, isPaused) {
        while (!isPaused) {
            delay(45L)
            progress += 0.01f
            if (progress >= 1f) {
                if (currentIndex < stories.lastIndex) {
                    currentIndex++
                    progress = 0f
                } else {
                    onDismiss()
                    break
                }
            }
        }
    }

    val story = stories[currentIndex]

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = true)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0A0E0C))
                .pointerInput(currentIndex) {
                    detectTapGestures(
                        onPress = {
                            isPaused = true
                            tryAwaitRelease()
                            isPaused = false
                        },
                        onTap = { offset ->
                            if (offset.x < size.width * 0.35f) {
                                if (currentIndex > 0) {
                                    currentIndex--
                                    progress = 0f
                                } else {
                                    progress = 0f
                                }
                            } else {
                                if (currentIndex < stories.lastIndex) {
                                    currentIndex++
                                    progress = 0f
                                } else {
                                    onDismiss()
                                }
                            }
                        }
                    )
                }
        ) {
            Image(
                painter = painterResource(id = story.imageRes),
                contentDescription = story.headline,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = 0.65f),
                            0.35f to Color.Transparent,
                            0.65f to Color.Black.copy(alpha = 0.35f),
                            1.0f to Color.Black.copy(alpha = 0.92f)
                        )
                    )
            )

            // Segmented top progress bars + header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    stories.forEachIndexed { idx, _ ->
                        val barValue = when {
                            idx < currentIndex -> 1f
                            idx == currentIndex -> progress.coerceIn(0f, 1f)
                            else -> 0f
                        }
                        LinearProgressIndicator(
                            progress = { barValue },
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.28f),
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(CircleShape)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = SlickoEmerald,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = story.badge,
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (isPaused) {
                            Text(
                                text = "PAUSED",
                                color = Color.White.copy(alpha = 0.8f),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("story_close_button")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close story", tint = Color.White)
                    }
                }
            }

            // Bottom editorial caption + Countdown Sticker + 1-Tap "Shop This Drop" Card
            val featuredProduct = remember(story.id, products) {
                story.targetSlug?.let { slug -> products.firstOrNull { it.slug == slug } }
                    ?: products.firstOrNull { it.isDealOfTheDay }
                    ?: products.first()
            }
            val alreadyAdded = addedInStoryIds.contains(featuredProduct.slug)

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Countdown & Price Tag Sticker Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = RatingGold,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.Timer, contentDescription = null, tint = Color(0xFF1C1917), modifier = Modifier.size(13.dp))
                            Text(
                                text = "ENDS $countdownText",
                                color = Color(0xFF1C1917),
                                style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                            )
                        }
                    }
                    Surface(
                        color = Color.Black.copy(alpha = 0.58f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = "${formatInr(featuredProduct.priceInr)} • ${featuredProduct.discountPercent}% OFF",
                            color = Color.White,
                            style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Text(
                    text = story.headline,
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White
                )
                Text(
                    text = story.subline,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.86f)
                )

                // 1-Tap "Shop This Drop" Bottom Card (adds straight to cart without leaving the story)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF151C19).copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = featuredProduct.primaryDrawable),
                            contentDescription = featuredProduct.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = featuredProduct.title,
                                color = Color.White,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${formatInr(featuredProduct.priceInr)} • 1-tap instant cart add",
                                color = Color(0xFF6EE7B7),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (alreadyAdded) SlickoEmerald else Color.White,
                            modifier = Modifier
                                .testTag("story_instant_add_button")
                                .clickable {
                                    onQuickAddFromStory(featuredProduct)
                                    addedInStoryIds = addedInStoryIds + featuredProduct.slug
                                }
                        ) {
                            Text(
                                text = if (alreadyAdded) "Added ✓" else "Shop Drop",
                                color = if (alreadyAdded) Color.White else Color(0xFF1C1917),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("story_shop_look_cta")
                        .clickable { onShopStory(story) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "${story.ctaLabel} →",
                            color = Color(0xFF1C1917),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FloatingDealTimerPill(
    visible: Boolean,
    countdownText: String,
    onTapPill: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(tween(220)),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(tween(180)),
        modifier = modifier
    ) {
        SlickoGlassPill(
            strong = true,
            accentTint = if (ext.isDark) Color(0xD41F1016) else Color(0xE86B141A),
            elevation = 8.dp,
            modifier = Modifier
                .border(1.dp, AntiqueGoldLuminous.copy(alpha = 0.55f), RoundedCornerShape(999.dp))
                .testTag("floating_deal_timer_pill")
                .slickoTactileClickable(pressedScale = 0.97f) { onTapPill() }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SlickoLivePulseDot(
                    color = AntiqueGoldLuminous,
                    dotSize = 6.dp
                )
                Text(
                    text = "Deals End in $countdownText",
                    style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                    color = Color(0xFFFDF8F5)
                )
                Surface(
                    color = AntiqueGoldLuminous,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "View",
                        color = Color(0xFF1C0C11),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiniFlashDealsSheet(
    countdownText: String,
    deals: List<Product>,
    onOpenProduct: (String) -> Unit,
    onQuickAdd: (Product) -> Unit,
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
                Column {
                    Text("Flash Deals Vault", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "Extra ₹250 off with SLICKO10",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SemanticStatusPill(countdownText, PillTone.AMBER)
            }

            deals.take(4).forEach { product ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onDismiss()
                            onOpenProduct(product.slug)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = product.primaryDrawable),
                            contentDescription = product.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(product.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(formatInr(product.priceInr), style = TabularPriceStyle.copy(fontSize = 15.sp))
                                SemanticStatusPill("${product.discountPercent}% OFF", PillTone.EMERALD)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ext.ctaEspresso,
                            modifier = Modifier
                                .size(38.dp)
                                .clickable { onQuickAdd(product) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Add, contentDescription = "Add", tint = ext.onCtaEspresso, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ParallaxHeroCarousel(
    onShopNow: () -> Unit,
    onExploreNewSeason: () -> Unit,
    onExploreTechDrop: () -> Unit,
    countdownText: String = "04:07:07"
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val haptics = LocalHapticFeedback.current
    val ext = SlickoThemeTokens.extended
    val isLiteMode = LocalLiteMode.current

    LaunchedEffect(pagerState.settledPage) {
        if (!isLiteMode) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 18.dp),
            pageSpacing = 14.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).coerceIn(-1f, 1f)
            val absOffset = pageOffset.absoluteValue
            val cardScale = if (isLiteMode) 1f else 1f - (absOffset * 0.035f)
            val imageParallaxX = if (isLiteMode) 0f else pageOffset * 44f
            val imageScale = if (isLiteMode) 1f else 1.08f - (absOffset * 0.05f)

            Card(
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(
                    1.dp,
                    if (ext.isDark) AntiqueGoldLuminous.copy(alpha = 0.28f) else RoyalGarnet.copy(alpha = 0.14f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isLiteMode) 0.dp else 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(254.dp)
                    .graphicsLayer {
                        scaleX = cardScale
                        scaleY = cardScale
                    }
                    .clickable {
                        when (page) {
                            0 -> onShopNow()
                            1 -> onExploreNewSeason()
                            else -> onExploreTechDrop()
                        }
                    }
            ) {
                when (page) {
                    0 -> HeroSlideContent(
                        drawableRes = SlickoCatalogData.heroBannerDrawable,
                        badge = "CURATED DROP",
                        floatingMeta = "LIVE • $countdownText",
                        title = "Upgrade Your Style",
                        subtitle = "Premium fashion. Delivered across Bengaluru in 60 mins.",
                        cta = "Shop Now",
                        darkOverlay = false,
                        imageParallaxX = imageParallaxX,
                        imageScale = imageScale,
                        onCta = onShopNow
                    )
                    1 -> HeroSlideContent(
                        drawableRes = SlickoCatalogData.lifestyleDrawable,
                        badge = "NEW SEASON",
                        floatingMeta = "60-MIN EXPRESS",
                        title = "Everything you need.",
                        subtitle = "Sculpted essentials for refined homes & daily commutes.",
                        cta = "Explore Edit",
                        darkOverlay = true,
                        imageParallaxX = imageParallaxX,
                        imageScale = imageScale,
                        onCta = onExploreNewSeason
                    )
                    else -> HeroSlideContent(
                        drawableRes = SlickoCatalogData.audioDrawable,
                        badge = "TECH FLASH • 65% OFF",
                        floatingMeta = "SAME-DAY BLR",
                        title = "Sound Meets Precision.",
                        subtitle = "ANC acoustics & flagship smartwatches ready today.",
                        cta = "Shop Tech",
                        darkOverlay = true,
                        imageParallaxX = imageParallaxX,
                        imageScale = imageScale,
                        onCta = onExploreTechDrop
                    )
                }
            }
        }

        // Minimal editorial pager indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) { idx ->
                val active = pagerState.currentPage == idx
                val dotWidth by animateFloatAsState(
                    targetValue = if (active) 24f else 6f,
                    animationSpec = tween(220, easing = LinearEasing),
                    label = "dotWidth"
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .height(5.dp)
                        .width(dotWidth.dp)
                        .clip(CircleShape)
                        .background(
                            if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                )
            }
        }
    }
}

@Composable
private fun HeroSlideContent(
    @DrawableRes drawableRes: Int,
    badge: String,
    floatingMeta: String,
    title: String,
    subtitle: String,
    cta: String,
    darkOverlay: Boolean,
    imageParallaxX: Float,
    imageScale: Float,
    onCta: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = imageParallaxX
                    scaleX = imageScale
                    scaleY = imageScale
                }
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (darkOverlay) {
                        Brush.verticalGradient(
                            0.0f to Color(0xFF12080C).copy(alpha = 0.25f),
                            0.45f to Color(0xFF12080C).copy(alpha = 0.62f),
                            1.0f to Color(0xFF12080C).copy(alpha = 0.94f)
                        )
                    } else {
                        Brush.horizontalGradient(
                            0.0f to Color(0xFFFAF6F2).copy(alpha = 0.96f),
                            0.58f to Color(0xFFFAF6F2).copy(alpha = 0.80f),
                            1.0f to Color.Transparent
                        )
                    }
                )
        )

        // Floating Top Frosted Pill Row (Eyebrow + Countdown/ETA)
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = badge,
                color = if (darkOverlay) AntiqueGoldLuminous else RoyalGarnet,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.3.sp,
                    fontSize = 10.sp
                )
            )
            SlickoGlassPill(
                strong = false,
                accentTint = if (darkOverlay) Color(0x991E0F15) else Color(0xCCFFFFFF),
                elevation = 0.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    SlickoLivePulseDot(
                        color = if (darkOverlay) AntiqueGoldLuminous else RoyalGarnet,
                        dotSize = 5.dp
                    )
                    Text(
                        text = floatingMeta,
                        color = if (darkOverlay) Color(0xFFF8EFEA) else Color(0xFF261215),
                        style = TabularNumericStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // Bottom Editorial Headline + High-Contrast Pill CTA
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(if (darkOverlay) 0.92f else 0.72f)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        lineHeight = 32.sp,
                        letterSpacing = (-0.56).sp
                    ),
                    color = if (darkOverlay) Color(0xFFF8EFEA) else Color(0xFF261215)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (darkOverlay) Color(0xFFF8EFEA).copy(alpha = 0.84f) else Color(0xFF6E5358),
                    maxLines = 2
                )
            }

            if (darkOverlay) {
                Surface(
                    color = AntiqueGoldLuminous,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.slickoTactileClickable(pressedScale = 0.97f) { onCta() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = cta,
                            color = Color(0xFF1C0C11),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color(0xFF1C0C11),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            } else {
                SlickoEspressoButton(
                    text = cta,
                    onClick = onCta,
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("hero_shop_now_button"),
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }
    }
}
