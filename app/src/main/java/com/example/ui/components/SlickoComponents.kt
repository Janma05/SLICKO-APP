package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import coil.compose.AsyncImage
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.catalog.SlickoCatalogData
import com.example.data.fashion.SlickoFashionData
import com.example.data.geo.GeoPoint
import com.example.data.geo.SlickoGeoEngine
import com.example.data.i18n.LocalLiteMode
import com.example.data.marketplace.SlickoMarketplaceData
import com.example.data.model.OrderStatus
import com.example.data.model.Product
import com.example.data.model.StockStatus
import com.example.data.model.formatInr
import com.example.ui.components.maps.DoorstepPinPickerModal
import com.example.ui.components.product.CraftTrustBadgePill
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.AntiqueGoldLuminous
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.RatingGold
import com.example.ui.theme.RoyalGarnet
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle

@Composable
fun SlickoProductImage(
    imageUrl: String?,
    fallbackDrawableRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val isLiteMode = LocalLiteMode.current
    val resolvedModel = remember(imageUrl, isLiteMode, fallbackDrawableRes) {
        SlickoFashionData.optimizeImageUrlForLiteMode(imageUrl, isLiteMode) ?: fallbackDrawableRes
    }
    AsyncImage(
        model = resolvedModel,
        placeholder = painterResource(id = fallbackDrawableRes),
        error = painterResource(id = fallbackDrawableRes),
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier
    )
}

@Composable
fun SlickoBrandMark(
    modifier: Modifier = Modifier,
    showTagline: Boolean = false,
    wordmarkColor: Color = MaterialTheme.colorScheme.onBackground,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    val ext = SlickoThemeTokens.extended
    val useDarkModeLogo = ext.isDark || wordmarkColor.luminance() > 0.55f
    val logoRes = if (useDarkModeLogo) {
        R.drawable.slicko_wordmark_dark
    } else {
        R.drawable.slicko_wordmark_light
    }

    // Left-aligned transparent container (zero opaque white bounding box)
    Column(
        modifier = modifier
            .background(Color.Transparent)
            .testTag("slicko_header_logo"),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = logoRes),
            contentDescription = "Slicko — Shop Smart. Live Better.",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .height(if (showTagline) 36.dp else 32.dp)
                .background(Color.Transparent)
        )
        if (showTagline) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "SHOP SMART. LIVE BETTER.",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.0.sp
                ),
                color = if (useDarkModeLogo) {
                    AntiqueGoldLuminous.copy(alpha = 0.90f)
                } else {
                    accentColor.copy(alpha = 0.85f)
                },
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun SlickoEspressoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    val haptics = LocalHapticFeedback.current
    val extended = SlickoThemeTokens.extended
    val interactionSource = remember { MutableInteractionSource() }
    Button(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onClick()
        },
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .height(56.dp)
            .slickoPressScale(interactionSource, pressedScale = 0.97f),
        shape = RoundedCornerShape(999.dp),
        border = if (enabled) BorderStroke(1.dp, extended.goldAccent.copy(alpha = if (extended.isDark) 0.65f else 0.38f)) else null,
        colors = ButtonDefaults.buttonColors(
            containerColor = extended.ctaEspresso,
            contentColor = extended.onCtaEspresso,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        contentPadding = PaddingValues(horizontal = 24.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
        )
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailingIcon()
        }
    }
}

enum class PillTone { EMERALD, AMBER, SKY, ROSE }

@Composable
fun SemanticStatusPill(
    text: String,
    tone: PillTone,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    val (bg, fg) = when (tone) {
        PillTone.EMERALD -> ext.emeraldBg to ext.emeraldFg
        PillTone.AMBER -> ext.amberBg to ext.amberFg
        PillTone.SKY -> ext.skyBg to ext.skyFg
        PillTone.ROSE -> ext.roseBg to ext.roseFg
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = text,
            color = fg,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun SlickoAssuredBadge(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Surface(
        modifier = modifier.testTag("slicko_assured_badge"),
        color = RoyalGarnet,
        border = BorderStroke(1.dp, AntiqueGoldLuminous.copy(alpha = 0.85f)),
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 6.dp else 9.dp,
                vertical = if (compact) 2.5.dp else 4.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = "Slicko Assured",
                tint = AntiqueGoldLuminous,
                modifier = Modifier.size(if (compact) 11.dp else 13.dp)
            )
            Text(
                text = "Slicko Assured",
                color = Color(0xFFFDF8F5),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (compact) 9.sp else 10.5.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                maxLines = 1
            )
        }
    }
}

fun StockStatus.toPillTone(): PillTone = when (this) {
    StockStatus.IN_STOCK -> PillTone.EMERALD
    StockStatus.ONLY_1_LEFT -> PillTone.AMBER
    StockStatus.OUT_OF_STOCK -> PillTone.ROSE
}

fun OrderStatus.toPillTone(): PillTone = when (this) {
    OrderStatus.DELIVERED -> PillTone.EMERALD
    OrderStatus.SHIPPED, OrderStatus.OUT_FOR_DELIVERY -> PillTone.AMBER
    OrderStatus.PROCESSING -> PillTone.SKY
    OrderStatus.CANCELLED -> PillTone.ROSE
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SlickoProductCard(
    product: Product,
    isWishlisted: Boolean,
    onProductClick: () -> Unit,
    onToggleWishlist: () -> Unit,
    onQuickAdd: () -> Unit,
    modifier: Modifier = Modifier,
    deliveryBadge: String? = null,
    onLongPress: (() -> Unit)? = null,
    isCompared: Boolean = false,
    onToggleCompare: (() -> Unit)? = null
) {
    val haptics = LocalHapticFeedback.current
    val ext = SlickoThemeTokens.extended
    val isLiteMode = LocalLiteMode.current
    val craftBadge = remember(product.slug) { SlickoFashionData.getCraftBadgeForProduct(product) }
    val isApparelOrSaree = remember(product.category, product.title) {
        val cat = product.category.lowercase()
        val title = product.title.lowercase()
        cat.contains("fashion") || cat.contains("clothing") || cat.contains("saree") ||
            cat.contains("ethnic") || cat.contains("wedding") || cat.contains("kids") ||
            cat.contains("women") || cat.contains("men") || title.contains("saree") ||
            title.contains("kurta") || title.contains("lehenga")
    }
    var selectedSwatchIndex by remember(product.slug) { mutableStateOf(0) }
    val activeSwatch = product.colors.getOrNull(selectedSwatchIndex)
    val resolvedImageModel = remember(product.imageUrl, activeSwatch?.imageUrl, isLiteMode) {
        val rawUrl = activeSwatch?.imageUrl ?: product.imageUrl
        SlickoFashionData.optimizeImageUrlForLiteMode(rawUrl, isLiteMode) ?: product.primaryDrawable
    }
    val heartPopScale = remember { Animatable(1f) }
    var previousWishlisted by remember(product.slug) { mutableStateOf(isWishlisted) }
    LaunchedEffect(isWishlisted, isLiteMode) {
        if (isWishlisted != previousWishlisted) {
            previousWishlisted = isWishlisted
            if (!isLiteMode) {
                heartPopScale.animateTo(
                    targetValue = if (isWishlisted) 1.34f else 0.86f,
                    animationSpec = tween(durationMillis = 90, easing = FastOutSlowInEasing)
                )
                heartPopScale.animateTo(
                    targetValue = if (isWishlisted) 1.08f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            } else {
                heartPopScale.snapTo(1f)
            }
        }
    }
    val heartTint by animateColorAsState(
        targetValue = if (isWishlisted) ext.roseFg else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "heartTint"
    )

    val cardInteraction = remember { MutableInteractionSource() }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .slickoPressScale(cardInteraction, pressedScale = 0.97f)
            .testTag("product_card_${product.slug}")
            .combinedClickable(
                interactionSource = cardInteraction,
                indication = LocalIndication.current,
                onClick = { onProductClick() },
                onLongClick = {
                    if (onLongPress != null) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongPress()
                    }
                }
            ),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isCompared) 1.5.dp else 1.dp,
            color = if (isCompared) MaterialTheme.colorScheme.primary else ext.border
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isLiteMode || ext.isDark) 0.dp else 3.dp)
    ) {
        Column {
            // Gallery-grade 4:5 portrait media framing with edge-to-edge imagery & frosted floating chrome
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 5f)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Crossfade(
                    targetState = resolvedImageModel,
                    animationSpec = tween(durationMillis = if (isLiteMode) 0 else 220),
                    label = "cardSwatchCrossfade"
                ) { imgModel ->
                    AsyncImage(
                        model = imgModel,
                        placeholder = painterResource(id = product.primaryDrawable),
                        error = painterResource(id = product.primaryDrawable),
                        contentDescription = product.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Subtle bottom vignette for crisp legibility of floating rating/compare badges
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.24f))
                            )
                        )
                )

                if (product.discountPercent > 0) {
                    SlickoGlassPill(
                        strong = true,
                        elevation = 2.dp,
                        accentTint = if (ext.isDark) Color(0xCC3E1522) else Color(0xDE6B141A),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "${product.discountPercent}% OFF",
                            color = AntiqueGoldLuminous,
                            style = TabularNumericStyle.copy(fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleWishlist()
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .testTag("wishlist_toggle_${product.slug}")
                ) {
                    SlickoGlassPill(
                        strong = true,
                        elevation = 2.dp,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (isWishlisted) "Remove from wishlist" else "Add to wishlist",
                                tint = heartTint,
                                modifier = Modifier
                                    .size(17.dp)
                                    .scale(heartPopScale.value)
                            )
                        }
                    }
                }

                SlickoGlassPill(
                    strong = true,
                    elevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Rating",
                            tint = ext.goldAccent,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${product.rating}",
                            style = TabularNumericStyle.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                if (onToggleCompare != null) {
                    SlickoGlassPill(
                        strong = true,
                        accentTint = if (isCompared) SlickoEmerald.copy(alpha = 0.92f) else null,
                        elevation = 2.dp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .size(32.dp)
                            .testTag("compare_toggle_${product.slug}")
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleCompare()
                            }
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isCompared) Icons.Filled.Check else Icons.Filled.CompareArrows,
                                contentDescription = if (isCompared) "Comparing ${product.title}" else "Compare ${product.title}",
                                tint = if (isCompared) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }

            // Quiet Luxury Typographic Footer
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Eyebrow: Brand + subtle Assured / Sponsored quiet text
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = product.brand.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp,
                                fontSize = 9.5.sp
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (SlickoMarketplaceData.isProductSlickoAssured(product)) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = "Slicko Assured",
                                tint = ext.goldAccent,
                                modifier = Modifier
                                    .size(12.dp)
                                    .testTag("slicko_assured_badge")
                            )
                        }
                    }
                    if (SlickoMarketplaceData.isProductSponsored(product)) {
                        Text(
                            text = "Ad",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }

                Text(
                    text = product.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        lineHeight = 18.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Sleek inline swatch dots
                if (product.colors.size > 1) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 1.dp)
                    ) {
                        product.colors.take(4).forEachIndexed { idx, variant ->
                            val isChosen = idx == selectedSwatchIndex
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(variant.composeColor)
                                    .border(
                                        width = if (isChosen) 2.dp else 1.dp,
                                        color = if (isChosen) MaterialTheme.colorScheme.primary else ext.border,
                                        shape = CircleShape
                                    )
                                    .testTag("card_swatch_${product.slug}_$idx")
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedSwatchIndex = idx
                                    }
                            )
                        }
                        if (product.colors.size > 4) {
                            Text(
                                text = "+${product.colors.size - 4}",
                                style = TabularNumericStyle.copy(fontSize = 9.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Single quiet metadata line (combines stock / craft / cashback / express cleanly)
                val metaParts = remember(product.slug, product.stockStatus, product.isCashbackEligibleCategory, deliveryBadge, craftBadge) {
                    buildList {
                        if (product.stockStatus == StockStatus.ONLY_1_LEFT) {
                            add("Only 1 left")
                        } else if (product.isCashbackEligibleCategory) {
                            add("₹100 CB")
                        }
                        if (craftBadge != null) {
                            add(craftBadge.label)
                        } else if (!deliveryBadge.isNullOrBlank()) {
                            add(deliveryBadge)
                        }
                    }.take(2).joinToString(" • ")
                }
                if (metaParts.isNotEmpty()) {
                    Text(
                        text = metaParts,
                        style = TabularNumericStyle.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Medium),
                        color = if (product.stockStatus == StockStatus.ONLY_1_LEFT) ext.amberFg else ext.emeraldFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = if (product.isCashbackEligibleCategory) {
                            Modifier.testTag("cashback_eligible_badge_${product.slug}")
                        } else {
                            Modifier
                        }
                    )
                }

                Spacer(modifier = Modifier.height(1.dp))

                // Aligned Price + Strikethrough MRP + Elevated Circular Quick-Add (+)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = formatInr(product.priceInr),
                            style = TabularPriceStyle.copy(fontSize = 16.5.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                        if (product.mrpInr > product.priceInr) {
                            Text(
                                text = formatInr(product.mrpInr),
                                style = TabularNumericStyle.copy(
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Normal,
                                    textDecoration = TextDecoration.LineThrough
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    val canQuickAdd = product.stockStatus != StockStatus.OUT_OF_STOCK
                    val quickAddInteraction = remember { MutableInteractionSource() }
                    var justAdded by remember(product.slug) { mutableStateOf(false) }
                    LaunchedEffect(justAdded) {
                        if (justAdded) {
                            delay(900L)
                            justAdded = false
                        }
                    }
                    val quickAddBg by animateColorAsState(
                        targetValue = when {
                            !canQuickAdd -> MaterialTheme.colorScheme.surfaceVariant
                            justAdded -> SlickoEmerald
                            else -> ext.ctaEspresso
                        },
                        animationSpec = tween(durationMillis = if (isLiteMode) 0 else 180),
                        label = "quickAddBg"
                    )
                    Surface(
                        shape = CircleShape,
                        color = quickAddBg,
                        shadowElevation = if (isLiteMode) 0.dp else 2.dp,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(38.dp)
                            .slickoPressScale(quickAddInteraction, pressedScale = 0.90f)
                            .clip(CircleShape)
                            .testTag("quick_add_${product.slug}")
                            .clickable(
                                interactionSource = quickAddInteraction,
                                indication = LocalIndication.current,
                                enabled = canQuickAdd
                            ) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                justAdded = true
                                onQuickAdd()
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AnimatedContent(
                                targetState = justAdded,
                                transitionSpec = {
                                    if (isLiteMode) {
                                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                    } else {
                                        (scaleIn(
                                            initialScale = 0.6f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMedium
                                            )
                                        ) + fadeIn(tween(120))) togetherWith
                                            (scaleOut(targetScale = 0.7f, animationSpec = tween(90)) + fadeOut(tween(90)))
                                    }
                                },
                                label = "quickAddIconMorph"
                            ) { added ->
                                Icon(
                                    imageVector = if (added) Icons.Filled.Check else Icons.Filled.Add,
                                    contentDescription = if (added) "Added ${product.title} to cart" else "Quick add ${product.title} to cart",
                                    tint = when {
                                        !canQuickAdd -> MaterialTheme.colorScheme.onSurfaceVariant
                                        added -> Color.White
                                        else -> ext.onCtaEspresso
                                    },
                                    modifier = Modifier.size(18.dp)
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
fun PinSelectorBottomSheet(
    currentPin: String,
    initialCoords: GeoPoint? = null,
    initialLandmark: String = "",
    onSelectPin: (pin: String, city: String) -> Unit,
    onSavePinnedLocation: ((pinCode: String, areaName: String, coords: GeoPoint, landmark: String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var customPin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var nonServiceablePin by remember { mutableStateOf<String?>(null) }
    var notifyRequestedForPin by remember { mutableStateOf<String?>(null) }
    var showMapPinPicker by remember { mutableStateOf(false) }
    val ext = SlickoThemeTokens.extended
    val currentPromise = remember(currentPin, initialCoords) {
        SlickoGeoEngine.resolveDeliveryPromise(currentPin, initialCoords)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ext.glassSurfaceStrong
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Choose Delivery Location",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Delivery speeds & Express eligibility depend on your Bengaluru PIN code.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customPin,
                    onValueChange = { input ->
                        if (input.length <= 6 && input.all { it.isDigit() }) {
                            customPin = input
                            pinError = null
                            if (input.length < 6) nonServiceablePin = null
                        }
                    },
                    label = { Text("Enter 6-digit PIN") },
                    singleLine = true,
                    isError = pinError != null,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("custom_pin_input"),
                    shape = RoundedCornerShape(14.dp)
                )
                SlickoEspressoButton(
                    text = "Apply",
                    onClick = {
                        if (customPin.length == 6) {
                            if (SlickoGeoEngine.isServiceableBengaluruPin(customPin)) {
                                onSelectPin(customPin, "Bengaluru")
                                onDismiss()
                            } else {
                                nonServiceablePin = customPin
                                pinError = null
                            }
                        } else {
                            pinError = "Enter 6 digits"
                        }
                    },
                    modifier = Modifier.testTag("apply_pin_button")
                )
            }
            if (pinError != null) {
                Text(
                    text = pinError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelSmall
                )
            }

            // Non-Serviceable PIN Graceful Fallback Card (never a dead-end)
            if (nonServiceablePin != null) {
                val blockedPin = nonServiceablePin!!
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ext.amberBg,
                    border = BorderStroke(1.2.dp, ext.amberFg.copy(alpha = 0.40f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("non_serviceable_pin_fallback")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "60-Min Express not live in PIN $blockedPin yet",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = ext.amberFg
                        )
                        Text(
                            text = "You can still order via Insured Standard Courier (3–5 days, Prepaid), or switch back to a Bengaluru 60-Min hub.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("pin_fallback_jayanagar_button")
                                    .clickable {
                                        onSelectPin("560041", "Bengaluru")
                                        onDismiss()
                                    }
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Use Jayanagar 560041",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, ext.border),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("pin_fallback_standard_courier_button")
                                    .clickable {
                                        onSelectPin(blockedPin, "Pan-India Courier")
                                        onDismiss()
                                    }
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Standard Courier (3–5d)",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (notifyRequestedForPin == blockedPin) ext.emeraldBg else Color.Transparent,
                            modifier = Modifier
                                .testTag("pin_fallback_notify_button")
                                .clickable { notifyRequestedForPin = blockedPin }
                        ) {
                            Text(
                                text = if (notifyRequestedForPin == blockedPin) {
                                    "✓ Alert saved — we'll notify you when 60-Min launches in $blockedPin"
                                } else {
                                    "🔔 Notify me when 60-Min Express reaches $blockedPin"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (notifyRequestedForPin == blockedPin) ext.emeraldFg else ext.amberFg,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Drop Exact Doorstep Pin on Map CTA
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ext.emeraldBg,
                border = BorderStroke(1.2.dp, ext.emeraldFg.copy(alpha = 0.40f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("drop_doorstep_pin_map_button")
                    .clickable { showMapPinPicker = true }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.MyLocation, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(20.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Drop Exact Doorstep Pin on Map",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = ext.emeraldFg
                        )
                        Text(
                            text = "${currentPromise.fullExpressPromise} (${currentPromise.distanceKm} km)",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.emeraldFg.copy(alpha = 0.85f)
                        )
                    }
                    SemanticStatusPill("GPS Map", PillTone.EMERALD)
                }
            }

            Text(
                text = "Bengaluru Quick Picks",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            SlickoCatalogData.bengaluruPins.forEach { option ->
                val isSelected = option.pinCode == currentPin
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else ext.border,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable {
                            onSelectPin(option.pinCode, option.city)
                            onDismiss()
                        },
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.surface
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
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = "${option.area}, ${option.city}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "PIN ${option.pinCode} • ${option.state}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (isSelected) {
                            SemanticStatusPill("Selected", PillTone.EMERALD)
                        }
                    }
                }
            }
        }
    }

    if (showMapPinPicker) {
        DoorstepPinPickerModal(
            initialPin = currentPin,
            initialCoords = initialCoords,
            initialLandmark = initialLandmark,
            onConfirmPin = { pin, area, coords, landmark ->
                if (onSavePinnedLocation != null) {
                    onSavePinnedLocation(pin, area, coords, landmark)
                } else {
                    onSelectPin(pin, "Bengaluru")
                }
                showMapPinPicker = false
                onDismiss()
            },
            onDismiss = { showMapPinPicker = false }
        )
    }
}
