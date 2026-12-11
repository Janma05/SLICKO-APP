package com.example.ui.components.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.R
import com.example.data.i18n.LocalLiteMode
import com.example.data.model.Product
import com.example.data.model.ShoppableReel
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoLivePulseDot
import com.example.ui.components.slickoPressScale
import com.example.ui.components.slickoTactileClickable
import com.example.ui.theme.RatingGold
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoEmeraldBright
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle
import kotlinx.coroutines.delay

@Composable
fun Express60MinToggleBanner(
    enabled: Boolean,
    selectedPinCode: String,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    pinnedCoords: com.example.data.geo.GeoPoint? = null
) {
    val ext = SlickoThemeTokens.extended
    val haptics = LocalHapticFeedback.current
    val promise = remember(selectedPinCode, pinnedCoords) {
        com.example.data.geo.SlickoGeoEngine.resolveDeliveryPromise(selectedPinCode, pinnedCoords)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (enabled) SlickoEmerald else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (enabled) 1.5.dp else 1.dp,
            if (enabled) SlickoEmeraldBright else ext.border
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("express_60_min_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (enabled) RatingGold else ext.emeraldBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = if (enabled) Color(0xFF1F1612) else ext.emeraldFg,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Express 60-Min Mode",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (enabled) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        if (enabled || promise.isExpress60MinEligible) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (enabled) RatingGold else ext.emeraldBg
                            ) {
                                Text(
                                    text = if (promise.isExpress60MinEligible) "~${promise.etaMinutes} MINS" else "STANDARD",
                                    color = if (enabled) Color(0xFF1F1612) else ext.emeraldFg,
                                    style = TabularNumericStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.ExtraBold),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = if (promise.isExpress60MinEligible) {
                            "⚡ Delivered in ~${promise.etaMinutes} mins from ${promise.nearestHub.name} (${promise.distanceKm} km)"
                        } else {
                            "Outside 6.5km radius (${promise.distanceKm} km from ${promise.nearestHub.name}) • Standard Delivery"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (enabled) Color.White.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Switch(
                checked = enabled,
                onCheckedChange = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggle(it)
                },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = RatingGold,
                    checkedThumbColor = Color(0xFF1F1612)
                ),
                modifier = Modifier.testTag("express_60_min_switch")
            )
        }
    }
}

@Composable
fun DailyCoinStreakCard(
    streakDays: Int,
    checkedInToday: Boolean,
    coins: Int,
    onCheckIn: () -> Unit,
    onConvertCoins: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    val isLiteMode = LocalLiteMode.current
    val haptics = LocalHapticFeedback.current
    val checkInButtonInteraction = remember { MutableInteractionSource() }
    val streakCelebrationScale = remember { Animatable(1f) }
    var previousCheckedIn by remember { mutableStateOf(checkedInToday) }

    LaunchedEffect(checkedInToday, isLiteMode) {
        if (checkedInToday && !previousCheckedIn && !isLiteMode) {
            streakCelebrationScale.animateTo(
                targetValue = 1.28f,
                animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
            )
            streakCelebrationScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        previousCheckedIn = checkedInToday
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_streak_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = RatingGold, modifier = Modifier.size(20.dp))
                    Column {
                        Text("Daily Check-In Streak", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "$streakDays-Day Streak • $coins Slicko Coins",
                            style = TabularNumericStyle.copy(fontSize = 12.sp),
                            color = ext.emeraldFg
                        )
                    }
                }
                if (coins >= 100) {
                    val convertInteraction = remember { MutableInteractionSource() }
                    TextButton(
                        onClick = onConvertCoins,
                        interactionSource = convertInteraction,
                        modifier = Modifier
                            .slickoPressScale(convertInteraction, pressedScale = 0.97f)
                            .testTag("convert_coins_button")
                    ) {
                        Text(
                            text = "100 Coins → ₹50",
                            style = TabularNumericStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            // 7-day pill row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                for (day in 1..7) {
                    val completed = day <= streakDays
                    val isNewestCheckedIn = checkedInToday && day == streakDays
                    val circleBg by animateColorAsState(
                        targetValue = when {
                            completed -> SlickoEmerald
                            day == streakDays + 1 -> RatingGold.copy(alpha = 0.25f)
                            else -> MaterialTheme.colorScheme.background
                        },
                        animationSpec = tween(durationMillis = if (isLiteMode) 0 else 220),
                        label = "streakCircleBg_$day"
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .graphicsLayer {
                                    if (isNewestCheckedIn) {
                                        scaleX = streakCelebrationScale.value
                                        scaleY = streakCelebrationScale.value
                                    }
                                }
                                .clip(CircleShape)
                                .background(circleBg),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedContent(
                                targetState = completed,
                                transitionSpec = {
                                    if (isLiteMode) {
                                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                    } else {
                                        (scaleIn(initialScale = 0.55f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(tween(140))) togetherWith
                                            (scaleOut(targetScale = 0.7f, animationSpec = tween(90)) + fadeOut(tween(90)))
                                    }
                                },
                                label = "streakDayIcon_$day"
                            ) { isDone ->
                                if (isDone) {
                                    Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                } else {
                                    Text(
                                        text = "+${if (day == 7) 50 else 25}",
                                        style = TabularNumericStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Text(
                            text = "D$day",
                            style = TabularNumericStyle.copy(fontSize = 11.sp),
                            color = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onCheckIn()
                },
                enabled = !checkedInToday,
                interactionSource = checkInButtonInteraction,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ext.ctaEspresso,
                    contentColor = ext.onCtaEspresso
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .slickoPressScale(checkInButtonInteraction, pressedScale = 0.97f)
                    .testTag("daily_checkin_button")
            ) {
                AnimatedContent(
                    targetState = checkedInToday,
                    transitionSpec = {
                        if (isLiteMode) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else {
                            (fadeIn(tween(180)) + scaleIn(initialScale = 0.95f)) togetherWith fadeOut(tween(120))
                        }
                    },
                    label = "checkInLabelAnim"
                ) { done ->
                    Text(
                        text = if (done) "Checked In Today ✓ (+25 Coins Claimed)" else "Check In Today (+25 Slicko Coins)",
                        style = TabularNumericStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
fun ShoppableReelsStrip(
    products: List<Product>,
    onQuickAdd: (Product) -> Unit,
    onOpenProduct: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val reels = remember(products) {
        fun resFor(slug: String, fallback: Int): Int =
            products.firstOrNull { it.slug == slug }?.primaryDrawable ?: fallback

        listOf(
            ShoppableReel(
                id = "reel_af1",
                creatorHandle = "@blr.sneakerhead",
                title = "AF1 '07 On-Feet Lookbook",
                caption = "Styling crisp Air Force 1s for Indiranagar weekend coffee runs.",
                productSlug = "nike-air-force-1",
                viewsLabel = "24.8K",
                durationLabel = "0:28",
                drawableRes = resFor("nike-air-force-1", R.drawable.img_prod_sneakers_1796796096825)
            ),
            ShoppableReel(
                id = "reel_boat",
                creatorHandle = "@tech.ananya",
                title = "42H Battery Unboxing",
                caption = "Testing boAt Airdopes 141 ANC on the Namma Metro Purple Line.",
                productSlug = "boat-airdopes-141",
                viewsLabel = "18.2K",
                durationLabel = "0:34",
                drawableRes = resFor("boat-airdopes-141", R.drawable.img_prod_audio_1796796097627)
            ),
            ShoppableReel(
                id = "reel_shirt",
                creatorHandle = "@koramangala.fits",
                title = "Terracotta Overshirt Fit",
                caption = "Breathable cotton layering for Bengaluru evenings.",
                productSlug = "levis-terracotta-overshirt",
                viewsLabel = "11.5K",
                durationLabel = "0:22",
                drawableRes = resFor("levis-terracotta-overshirt", R.drawable.img_hero_fashion_1796796096217)
            ),
            ShoppableReel(
                id = "reel_vase",
                creatorHandle = "@home.minimal.in",
                title = "Ceramic Corner Glow-Up",
                caption = "Turning a plain entryway console into a warm studio vignette.",
                productSlug = "artisan-ceramic-vase",
                viewsLabel = "9.4K",
                durationLabel = "0:19",
                drawableRes = resFor("artisan-ceramic-vase", R.drawable.img_prod_lifestyle_1796796096628)
            )
        )
    }
    var activeReelIndex by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Shoppable Reels & Lookbooks", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "Tap any 9:16 creator reel to shop while watching",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = SlickoThemeTokens.extended.roseBg
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    SlickoLivePulseDot(color = SlickoThemeTokens.extended.roseFg, dotSize = 6.dp)
                    Text(
                        text = "LIVE 9:16",
                        color = SlickoThemeTokens.extended.roseFg,
                        style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(reels.indices.toList()) { idx ->
                val reel = reels[idx]
                val product = products.firstOrNull { it.slug == reel.productSlug }
                Card(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .width(138.dp)
                        .height(228.dp)
                        .testTag("shoppable_reel_${reel.id}")
                        .slickoTactileClickable(pressedScale = 0.97f) { activeReelIndex = idx }
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = reel.drawableRes),
                            contentDescription = reel.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.25f),
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.84f)
                                        )
                                    )
                                )
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.Black.copy(alpha = 0.55f),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                Text(reel.viewsLabel, color = Color.White, style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = reel.creatorHandle,
                                color = RatingGold,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                            Text(
                                text = reel.title,
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (product != null) {
                                Text(
                                    text = formatInr(product.priceInr),
                                    color = SlickoEmeraldBright,
                                    style = TabularPriceStyle.copy(fontSize = 12.sp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    activeReelIndex?.let { startIndex ->
        ShoppableReelPlayerDialog(
            reels = reels,
            initialIndex = startIndex,
            products = products,
            onQuickAdd = onQuickAdd,
            onOpenProduct = { slug ->
                activeReelIndex = null
                onOpenProduct(slug)
            },
            onDismiss = { activeReelIndex = null }
        )
    }
}

@Composable
private fun ShoppableReelPlayerDialog(
    reels: List<ShoppableReel>,
    initialIndex: Int,
    products: List<Product>,
    onQuickAdd: (Product) -> Unit,
    onOpenProduct: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var currentIndex by remember { mutableIntStateOf(initialIndex) }
    var liked by remember { mutableStateOf(false) }
    var progressTarget by remember(currentIndex) { mutableStateOf(0f) }
    val progress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(durationMillis = 6000, easing = LinearEasing),
        label = "reelProgress"
    )
    LaunchedEffect(currentIndex) {
        progressTarget = 0f
        delay(40L)
        progressTarget = 1f
    }

    val reel = reels[currentIndex]
    val product = products.firstOrNull { it.slug == reel.productSlug }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            Image(
                painter = painterResource(id = reel.drawableRes),
                contentDescription = reel.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clickable {
                        currentIndex = (currentIndex + 1) % reels.size
                        liked = false
                    }
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.55f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.88f)
                            )
                        )
                    )
            )

            // Top progress + creator info + close
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    color = RatingGold,
                    trackColor = Color.White.copy(alpha = 0.25f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(reel.creatorHandle, color = RatingGold, style = MaterialTheme.typography.titleSmall)
                        Text("${reel.viewsLabel} views • Tap screen for next reel", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = { liked = !liked }) {
                            Icon(
                                imageVector = if (liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Like reel",
                                tint = if (liked) Color(0xFFFB7185) else Color.White
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "Close reel", tint = Color.White)
                        }
                    }
                }
            }

            // Bottom Caption + Pinned 1-Tap Product Card
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(reel.title, color = Color.White, style = MaterialTheme.typography.headlineSmall)
                Text(reel.caption, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)

                if (product != null) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF131A17).copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, SlickoEmeraldBright.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenProduct(product.slug) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = product.primaryDrawable),
                                contentDescription = product.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(product.title, color = Color.White, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = "${formatInr(product.priceInr)} • ${product.discountPercent}% OFF",
                                    color = SlickoEmeraldBright,
                                    style = TabularPriceStyle.copy(fontSize = 13.sp)
                                )
                            }
                            Button(
                                onClick = { onQuickAdd(product) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SlickoEmerald),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("reel_add_to_cart_button")
                            ) {
                                Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("Add", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }
    }
}
