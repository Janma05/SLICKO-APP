package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.i18n.LocalLiteMode
import com.example.ui.theme.SlickoThemeTokens

/**
 * Taste-calibrated Frosted Glassmorphism Surface for SLICKO.
 *
 * Uses translucent ivory/plum glass fill, a subtle vertical specular sheen,
 * and a 1dp top-lit metallic/ivory border for crisp legibility in both
 * Light ("Royal Bridal Garnet & Antique Gold") and Dark ("Velvet Night & Antique Gold").
 * Automatically falls back to a clean solid low-overhead surface when Data-Saver Lite Mode
 * / reduced transparency is active.
 */
@Composable
fun SlickoGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
    strong: Boolean = false,
    accentTint: Color? = null,
    elevation: Dp = 4.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val ext = SlickoThemeTokens.extended
    val isLiteMode = LocalLiteMode.current

    val baseFill = when {
        isLiteMode -> MaterialTheme.colorScheme.surface
        accentTint != null -> accentTint
        strong -> ext.glassSurfaceStrong
        else -> ext.glassSurface
    }

    val topSpecular = if (ext.isDark) {
        ext.goldAccent.copy(alpha = if (strong) 0.12f else 0.08f)
    } else {
        Color.White.copy(alpha = if (strong) 0.65f else 0.45f)
    }

    val borderBrush = if (isLiteMode) {
        Brush.verticalGradient(listOf(ext.border, ext.border))
    } else {
        Brush.verticalGradient(
            0.0f to ext.glassTopHighlight,
            0.35f to ext.glassBorder,
            1.0f to ext.glassBorder.copy(alpha = if (ext.isDark) 0.24f else 0.14f)
        )
    }

    Box(
        modifier = modifier
            .then(
                if (!isLiteMode && elevation > 0.dp) {
                    Modifier.shadow(
                        elevation = elevation,
                        shape = shape,
                        ambientColor = if (ext.isDark) Color.Black else ext.garnetPrimary.copy(alpha = 0.18f),
                        spotColor = if (ext.isDark) Color.Black else ext.garnetPrimary.copy(alpha = 0.22f)
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(baseFill)
            .then(
                if (!isLiteMode) {
                    Modifier.background(
                        Brush.verticalGradient(
                            0.0f to topSpecular,
                            0.42f to Color.Transparent,
                            1.0f to if (ext.isDark) ext.garnetPrimary.copy(alpha = 0.08f) else ext.goldAccent.copy(alpha = 0.04f)
                        )
                    )
                } else {
                    Modifier
                }
            )
            .border(
                border = BorderStroke(1.dp, borderBrush),
                shape = shape
            ),
        content = content
    )
}

/**
 * Pill-shaped frosted glass badge, trigger, or selector chip.
 */
@Composable
fun SlickoGlassPill(
    modifier: Modifier = Modifier,
    strong: Boolean = false,
    accentTint: Color? = null,
    elevation: Dp = 2.dp,
    content: @Composable BoxScope.() -> Unit
) {
    SlickoGlassSurface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        strong = strong,
        accentTint = accentTint,
        elevation = elevation,
        content = content
    )
}

/**
 * L1 Elevated Porcelain / Velvet Luxury Card:
 * Crisp solid surface on the L0 canvas with subtle ambient drop-shadow in Light Mode
 * and hairline champagne-gold top specular highlight in Dark Mode.
 */
@Composable
fun SlickoElevatedCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    containerColor: Color = MaterialTheme.colorScheme.surface,
    elevation: Dp = 4.dp,
    borderColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val ext = SlickoThemeTokens.extended
    val isLiteMode = LocalLiteMode.current
    val effectiveBorder = borderColor ?: ext.border

    Box(
        modifier = modifier
            .then(
                if (!isLiteMode && elevation > 0.dp) {
                    Modifier.shadow(
                        elevation = elevation,
                        shape = shape,
                        ambientColor = if (ext.isDark) Color.Black.copy(alpha = 0.65f) else Color(0x1F261215),
                        spotColor = if (ext.isDark) Color.Black.copy(alpha = 0.72f) else Color(0x186B141A)
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(containerColor)
            .border(
                width = 1.dp,
                color = effectiveBorder,
                shape = shape
            ),
        content = content
    )
}

/**
 * Docked / Sticky frosted glass bar for bottom navigation, PDP action bars,
 * sticky mini add bars, and cart/checkout summary docks.
 * Features a subtle luminous metallic top hairline that separates the bar from scrolling content.
 */
@Composable
fun SlickoGlassFloatingBar(
    modifier: Modifier = Modifier,
    topCornerRadius: Dp = 0.dp,
    content: @Composable () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    val isLiteMode = LocalLiteMode.current
    val shape = if (topCornerRadius > 0.dp) {
        RoundedCornerShape(topStart = topCornerRadius, topEnd = topCornerRadius)
    } else {
        RoundedCornerShape(0.dp)
    }

    val topGlowBrush = Brush.horizontalGradient(
        0.0f to ext.glassBorder,
        0.25f to ext.goldAccent.copy(alpha = if (ext.isDark) 0.55f else 0.35f),
        0.5f to if (ext.isDark) ext.goldAccent.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.85f),
        0.75f to ext.goldAccent.copy(alpha = if (ext.isDark) 0.55f else 0.35f),
        1.0f to ext.glassBorder
    )

    Surface(
        color = if (isLiteMode) MaterialTheme.colorScheme.surface else ext.glassSurfaceStrong,
        shape = shape,
        shadowElevation = if (isLiteMode) 4.dp else 10.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (!isLiteMode) {
                        Modifier.background(
                            Brush.verticalGradient(
                                0.0f to if (ext.isDark) ext.goldAccent.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.42f),
                                1.0f to Color.Transparent
                            )
                        )
                    } else {
                        Modifier
                    }
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(if (isLiteMode) Brush.horizontalGradient(listOf(ext.border, ext.border)) else topGlowBrush)
            )
            content()
        }
    }
}

/**
 * Ultra-responsive (<50ms visual press-down) tactile spring micro-interaction
 * for primary cards and CTAs. Automatically disables motion when Data-Saver Lite Mode is enabled.
 */
fun Modifier.slickoPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.97f
): Modifier = composed {
    val isLiteMode = LocalLiteMode.current
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !isLiteMode) pressedScale else 1f,
        animationSpec = if (isPressed) {
            tween(durationMillis = 40, easing = FastOutSlowInEasing)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        },
        label = "slickoPressScale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Convenience clickable modifier with subtle 0.97f tactile press scale & Material ripple.
 * Automatically disables scale animation when Data-Saver Lite Mode is enabled.
 */
fun Modifier.slickoTactileClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.97f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    this
        .slickoPressScale(interactionSource = interactionSource, pressedScale = pressedScale)
        .clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * Subtle live indicator dot with a soft breathing halo for LIVE & LIVE ACTIVITY badges.
 * Automatically renders as a crisp static dot when Data-Saver Lite Mode is active.
 */
@Composable
fun SlickoLivePulseDot(
    color: Color,
    modifier: Modifier = Modifier,
    dotSize: Dp = 7.dp
) {
    val isLiteMode = LocalLiteMode.current
    if (isLiteMode) {
        Box(
            modifier = modifier
                .size(dotSize)
                .clip(CircleShape)
                .background(color)
        )
        return
    }

    val pulseTransition = rememberInfiniteTransition(label = "slickoLivePulse")
    val haloScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 2.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "slickoLiveHaloScale"
    )
    val haloAlpha by pulseTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "slickoLiveHaloAlpha"
    )

    Box(
        modifier = modifier.size(dotSize + 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(dotSize)
                .graphicsLayer {
                    scaleX = haloScale
                    scaleY = haloScale
                    alpha = haloAlpha
                }
                .clip(CircleShape)
                .background(color)
        )
        Box(
            modifier = Modifier
                .size(dotSize)
                .clip(CircleShape)
                .background(color)
        )
    }
}

/**
 * Reusable shimmer placeholder block respecting Lite Mode (static solid surface fallback).
 */
@Composable
fun SlickoShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(12.dp)
) {
    val ext = SlickoThemeTokens.extended
    val isLiteMode = LocalLiteMode.current
    val baseColor = if (ext.isDark) Color(0xFF2C1720) else Color(0xFFF1E4DE)
    val highlightColor = if (ext.isDark) Color(0xFF422330) else Color(0xFFFDF8F5)

    if (isLiteMode) {
        Box(
            modifier = modifier
                .clip(shape)
                .background(baseColor)
        )
        return
    }

    val transition = rememberInfiniteTransition(label = "slickoShimmer")
    val translate by transition.animateFloat(
        initialValue = -220f,
        targetValue = 780f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1150, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "slickoShimmerOffset"
    )
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(baseColor, highlightColor, baseColor),
        start = Offset(translate, 0f),
        end = Offset(translate + 260f, 180f)
    )
    Box(
        modifier = modifier
            .clip(shape)
            .background(shimmerBrush)
    )
}

/**
 * Aspect-locked product card skeleton:
 * - 4:5 (0.8f) for apparel, sarees, ethnic, wedding & fashion
 * - 1:1 (1.0f) for footwear, watches, electronics & accessories
 */
@Composable
fun SlickoProductCardSkeleton(
    isApparelOrSaree: Boolean = true,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag(if (isApparelOrSaree) "skeleton_card_4_5" else "skeleton_card_1_1")
    ) {
        Column {
            SlickoShimmerBox(
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(if (isApparelOrSaree) 4f / 5f else 1f)
            )
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SlickoShimmerBox(modifier = Modifier.fillMaxWidth(0.45f).height(10.dp))
                SlickoShimmerBox(modifier = Modifier.fillMaxWidth(0.92f).height(14.dp))
                SlickoShimmerBox(modifier = Modifier.fillMaxWidth(0.68f).height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        SlickoShimmerBox(modifier = Modifier.width(74.dp).height(16.dp))
                        SlickoShimmerBox(modifier = Modifier.width(96.dp).height(10.dp))
                    }
                    SlickoShimmerBox(
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
        }
    }
}

/**
 * Two-column aspect-locked catalog skeleton grid replacing generic spinners.
 */
@Composable
fun SlickoCatalogSkeletonGrid(
    isApparelOrSaree: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SlickoProductCardSkeleton(
            isApparelOrSaree = isApparelOrSaree,
            modifier = Modifier.weight(1f)
        )
        SlickoProductCardSkeleton(
            isApparelOrSaree = isApparelOrSaree,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Compact shimmering inline loading block replacing raw spinners inside AI & checkout cards.
 */
@Composable
fun SlickoInlineShimmerCard(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    SlickoGlassSurface(
        shape = RoundedCornerShape(16.dp),
        strong = false,
        elevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("slicko_inline_shimmer_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SlickoShimmerBox(
                    shape = CircleShape,
                    modifier = Modifier.size(22.dp)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            SlickoShimmerBox(modifier = Modifier.fillMaxWidth().height(10.dp))
            SlickoShimmerBox(modifier = Modifier.fillMaxWidth(0.76f).height(10.dp))
        }
    }
}
