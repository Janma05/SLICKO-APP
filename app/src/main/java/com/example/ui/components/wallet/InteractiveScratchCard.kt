package com.example.ui.components.wallet

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.SmartWalletScratchOffer
import com.example.data.model.formatInr
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle

@Composable
fun InteractiveScratchCard(
    offer: SmartWalletScratchOffer,
    isRevealed: Boolean,
    onRevealed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    val haptics = LocalHapticFeedback.current
    val scratchPoints = remember(offer.id) { mutableStateListOf<Offset>() }
    val coveredCells = remember(offer.id) { mutableSetOf<Int>() }
    var cardSize by remember { mutableStateOf(IntSize.Zero) }
    var coverageFraction by remember(offer.id) { mutableFloatStateOf(0f) }

    fun markScratch(point: Offset) {
        if (isRevealed) return
        scratchPoints.add(point)
        if (cardSize.width > 0 && cardSize.height > 0) {
            val cols = 10
            val rows = 6
            val brushRadius = 42f
            val minC = (((point.x - brushRadius) / cardSize.width) * cols).toInt().coerceIn(0, cols - 1)
            val maxC = (((point.x + brushRadius) / cardSize.width) * cols).toInt().coerceIn(0, cols - 1)
            val minR = (((point.y - brushRadius) / cardSize.height) * rows).toInt().coerceIn(0, rows - 1)
            val maxR = (((point.y + brushRadius) / cardSize.height) * rows).toInt().coerceIn(0, rows - 1)
            for (r in minR..maxR) {
                for (c in minC..maxC) {
                    coveredCells.add(r * cols + c)
                }
            }
            coverageFraction = coveredCells.size / (cols * rows).toFloat()
            if (coverageFraction >= 0.42f) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onRevealed()
            }
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = if (isRevealed) 1.5.dp else 1.dp,
            color = if (isRevealed) SlickoEmerald else Color(0xFFD9A441).copy(alpha = 0.65f)
        ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .height(172.dp)
            .testTag("interactive_scratch_card_${offer.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { cardSize = it }
        ) {
            // 1. Revealed Reward Underlayer (always drawn underneath the foil)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(ext.emeraldBg, MaterialTheme.colorScheme.surface)
                        )
                    )
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = SlickoEmerald,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "WON ${formatInr(offer.rewardInr)}",
                    style = TabularPriceStyle.copy(fontSize = 24.sp),
                    color = SlickoEmerald
                )
                Text(
                    text = offer.title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SlickoEmerald.copy(alpha = 0.14f),
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    Text(
                        text = if (isRevealed) "Credited to Smart Wallet ✓" else "Scratch to claim",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = SlickoEmerald,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }

            // 2. Metallic Emerald & Gold Scratch-Off Foil Canvas Layer
            androidx.compose.animation.AnimatedVisibility(
                visible = !isRevealed,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                            .pointerInput(offer.id) {
                                detectTapGestures { offset ->
                                    markScratch(offset)
                                }
                            }
                            .pointerInput(offer.id) {
                                detectDragGestures(
                                    onDragStart = { start -> markScratch(start) },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        markScratch(change.position)
                                    }
                                )
                            }
                    ) {
                        // Metallic Emerald-and-Gold foil gradient
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF0A4F3A),
                                    Color(0xFF0F6B4E),
                                    Color(0xFFB4812B),
                                    Color(0xFF0F5E45)
                                ),
                                start = Offset.Zero,
                                end = Offset(size.width, size.height)
                            )
                        )
                        // Diagonal gold metallic shimmer stripes
                        val stripeCount = 8
                        for (i in 0 until stripeCount) {
                            val startX = (size.width / stripeCount) * i * 1.4f - 40f
                            drawLine(
                                color = Color(0xFFFDE68A).copy(alpha = 0.18f),
                                start = Offset(startX, 0f),
                                end = Offset(startX + 70f, size.height),
                                strokeWidth = 10f
                            )
                        }
                        // Erase touched/dragged strokes using BlendMode.Clear
                        scratchPoints.forEachIndexed { idx, pt ->
                            drawCircle(
                                color = Color.Transparent,
                                radius = 44f,
                                center = pt,
                                blendMode = BlendMode.Clear
                            )
                            if (idx > 0) {
                                val prev = scratchPoints[idx - 1]
                                if ((pt - prev).getDistance() < 120f) {
                                    drawLine(
                                        color = Color.Transparent,
                                        start = prev,
                                        end = pt,
                                        strokeWidth = 84f,
                                        cap = StrokeCap.Round,
                                        blendMode = BlendMode.Clear
                                    )
                                }
                            }
                        }
                    }

                    // Overlay prompt + accessible Reveal button fallback
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.Black.copy(alpha = 0.28f)
                            ) {
                                Text(
                                    text = offer.badgeText,
                                    style = TabularNumericStyle.copy(fontSize = 9.sp),
                                    color = Color(0xFFFDE68A),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xFFFCD34D),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onRevealed()
                                    }
                                    .testTag("scratch_reveal_button_${offer.id}")
                            ) {
                                Text(
                                    text = "Reveal",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color(0xFF281912),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFFDE68A),
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = offer.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (coverageFraction > 0.05f) {
                                    "Scratching ${(coverageFraction * 100).toInt()}% • Keep rubbing!"
                                } else {
                                    "Rub foil or tap Reveal"
                                },
                                style = TabularNumericStyle.copy(fontSize = 11.sp),
                                color = Color(0xFFFDE68A)
                            )
                        }
                    }
                }
            }
        }
    }
}
