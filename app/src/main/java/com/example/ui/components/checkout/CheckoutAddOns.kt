package com.example.ui.components.checkout

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.formatInr
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoEmeraldBright
import com.example.ui.theme.SlickoEspresso
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularPriceStyle
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private data class UpiAppOption(
    val name: String,
    val badge: String,
    val accentColor: Color,
    val packageScheme: String
)

private val upiApps = listOf(
    UpiAppOption("G Pay", "G", Color(0xFF1A73E8), "upi://pay"),
    UpiAppOption("PhonePe", "Pe", Color(0xFF5F259F), "upi://pay"),
    UpiAppOption("Paytm", "Py", Color(0xFF00BAF2), "upi://pay"),
    UpiAppOption("BHIM", "BH", Color(0xFF0F6B4E), "upi://pay")
)

@Composable
fun UpiAppLauncherGrid(
    selectedApp: String,
    amountInr: Int,
    onSelectApp: (String) -> Unit,
    onDeepLinkAttempt: (appName: String, launchedExternal: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val ext = SlickoThemeTokens.extended

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "1-Tap UPI App Launch",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        upiApps.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEach { app ->
                    val chosen = selectedApp == app.name
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (chosen) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.background,
                        border = BorderStroke(
                            width = if (chosen) 1.5.dp else 1.dp,
                            color = if (chosen) MaterialTheme.colorScheme.primary else ext.border
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("upi_app_${app.name.lowercase().replace(" ", "_")}")
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectApp(app.name)
                                val uri = Uri.parse(
                                    "${app.packageScheme}?pa=slicko@okhdfcbank&pn=Slicko&am=$amountInr&cu=INR&tn=SlickoOrder"
                                )
                                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                val launched = runCatching {
                                    if (intent.resolveActivity(context.packageManager) != null) {
                                        context.startActivity(intent)
                                        true
                                    } else false
                                }.getOrDefault(false)
                                onDeepLinkAttempt(app.name, launched)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(app.accentColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = app.badge,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Text(
                                    text = app.name,
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.OpenInNew,
                                contentDescription = "Open ${app.name}",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SlideToPayButton(
    amountInr: Int,
    isProcessing: Boolean,
    enabled: Boolean,
    onSlideConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
    resetTrigger: Int = 0
) {
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var isCompleted by remember { mutableStateOf(false) }
    var lastHapticQuarter by remember { mutableIntStateOf(0) }
    val thumbOffsetPx = remember { Animatable(0f) }

    LaunchedEffect(isProcessing, resetTrigger) {
        if ((!isProcessing && isCompleted) || resetTrigger > 0) {
            isCompleted = false
            lastHapticQuarter = 0
            thumbOffsetPx.snapTo(0f)
        }
    }

    val thumbSize = 48.dp
    val horizontalPadding = 5.dp

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .testTag("slide_to_pay_bar")
    ) {
        val maxDragPx = with(density) {
            (maxWidth - thumbSize - (horizontalPadding * 2)).toPx().coerceAtLeast(1f)
        }
        val progress = (thumbOffsetPx.value / maxDragPx).coerceIn(0f, 1f)

        val trackColor by animateColorAsState(
            targetValue = when {
                !enabled -> MaterialTheme.colorScheme.surfaceVariant
                isCompleted || progress > 0.72f -> SlickoEmerald
                else -> SlickoEspresso
            },
            label = "slideTrackColor"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp))
                .background(trackColor)
                // Tap fallback for accessibility & automated testing
                .clickable(enabled = enabled && !isProcessing && !isCompleted) {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    isCompleted = true
                    scope.launch {
                        thumbOffsetPx.animateTo(maxDragPx, spring(dampingRatio = Spring.DampingRatioLowBouncy))
                        onSlideConfirmed()
                    }
                }
                .padding(horizontal = horizontalPadding),
            contentAlignment = Alignment.CenterStart
        ) {
            // Emerald fill trail behind thumb
            Box(
                modifier = Modifier
                    .fillMaxWidth((progress + 0.16f).coerceIn(0f, 1f))
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SlickoEmerald.copy(alpha = progress * 0.65f))
            )

            // Centered CTA Label
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when {
                        isProcessing -> "Confirming Payment..."
                        isCompleted -> "Payment Authorized ✓"
                        else -> "Slide to Pay ${formatInr(amountInr)} →"
                    },
                    color = Color.White.copy(alpha = if (isCompleted || isProcessing) 1f else (1f - progress * 0.55f).coerceIn(0.35f, 1f)),
                    style = TabularPriceStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold)
                )
            }

            // Draggable Thumb Handle
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isCompleted) SlickoEmeraldBright else Color.White,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .offset { IntOffset(thumbOffsetPx.value.roundToInt(), 0) }
                    .size(thumbSize)
                    .testTag("slide_to_pay_thumb")
                    .pointerInput(enabled, isProcessing, isCompleted, maxDragPx) {
                        if (!enabled || isProcessing || isCompleted) return@pointerInput
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                lastHapticQuarter = 0
                                scope.launch {
                                    if (thumbOffsetPx.value >= maxDragPx * 0.82f) {
                                        isCompleted = true
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        thumbOffsetPx.animateTo(maxDragPx, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                                        onSlideConfirmed()
                                    } else {
                                        thumbOffsetPx.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                                    }
                                }
                            },
                            onDragCancel = {
                                lastHapticQuarter = 0
                                scope.launch { thumbOffsetPx.animateTo(0f) }
                            },
                            onHorizontalDrag = { _, dragAmount ->
                                scope.launch {
                                    val next = (thumbOffsetPx.value + dragAmount).coerceIn(0f, maxDragPx)
                                    val quarter = ((next / maxDragPx) * 4f).toInt()
                                    if (quarter > lastHapticQuarter && quarter in 1..3) {
                                        lastHapticQuarter = quarter
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    thumbOffsetPx.snapTo(next)
                                }
                            }
                        )
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    when {
                        isProcessing -> com.example.ui.components.SlickoShimmerBox(
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.size(22.dp)
                        )
                        isCompleted -> Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Confirmed",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        else -> Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Slide to Pay",
                            tint = SlickoEspresso,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}
