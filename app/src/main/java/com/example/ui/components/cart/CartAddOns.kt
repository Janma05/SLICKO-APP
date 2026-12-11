package com.example.ui.components.cart

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.ui.components.SlickoIcons
import androidx.compose.material.icons.filled.AccountBalance
import com.example.data.catalog.SlickoCatalogData
import com.example.data.model.PriceBreakdown
import com.example.data.model.Product
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SavingsProgressBar(
    pricing: PriceBreakdown,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    val freeExpressGoal = 3000
    val rawProgress = (pricing.subtotalInr.toFloat() / freeExpressGoal.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(550),
        label = "savingsProgress"
    )
    val remaining = (freeExpressGoal - pricing.subtotalInr).coerceAtLeast(0)
    val couponUnlocked = pricing.couponCode != null

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ext.emeraldBg,
        border = BorderStroke(1.dp, ext.emeraldFg.copy(alpha = 0.22f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("savings_progress_bar")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (couponUnlocked || remaining == 0) Icons.Filled.AutoAwesome else Icons.Filled.LocalShipping,
                        contentDescription = null,
                        tint = ext.emeraldFg,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = when {
                            couponUnlocked -> "${pricing.couponCode} Unlocked — Saving ${formatInr(pricing.totalSavingsInr)}!"
                            remaining == 0 -> "Free Express Delivery Unlocked • Saving ${formatInr(pricing.totalSavingsInr)}"
                            else -> "Add ${formatInr(remaining)} more for Free Express Delivery"
                        },
                        color = ext.emeraldFg,
                        style = TabularNumericStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    )
                }
                Text(
                    text = "${(animatedProgress * 100).roundToInt()}%",
                    color = ext.emeraldFg,
                    style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold)
                )
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                color = SlickoEmerald,
                trackColor = ext.emeraldFg.copy(alpha = 0.16f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
fun SwipeableCartRow(
    itemId: String,
    onMoveToWishlist: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val revealWidthDp = 156.dp
    val maxRevealPx = with(density) { revealWidthDp.toPx() }
    val offsetX = remember(itemId) { Animatable(0f) }
    var triggeredThresholdHaptic by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
    ) {
        // Revealed Background Action Pills (Amber Wishlist + Rose Remove)
        Row(
            modifier = Modifier
                .matchParentSize()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                .padding(end = 8.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ext.amberBg,
                border = BorderStroke(1.dp, ext.amberFg.copy(alpha = 0.25f)),
                modifier = Modifier
                    .width(70.dp)
                    .fillMaxHeight(0.86f)
                    .testTag("swipe_wishlist_$itemId")
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        scope.launch {
                            offsetX.animateTo(0f)
                            onMoveToWishlist()
                        }
                    }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(4.dp)
                ) {
                    Icon(Icons.Filled.FavoriteBorder, contentDescription = "Move to Wishlist", tint = ext.amberFg, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Save", color = ext.amberFg, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ext.roseBg,
                border = BorderStroke(1.dp, ext.roseFg.copy(alpha = 0.25f)),
                modifier = Modifier
                    .width(70.dp)
                    .fillMaxHeight(0.86f)
                    .testTag("swipe_remove_$itemId")
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        scope.launch {
                            offsetX.animateTo(0f)
                            onRemove()
                        }
                    }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(4.dp)
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove item", tint = ext.roseFg, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Remove", color = ext.roseFg, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                }
            }
        }

        // Foreground Draggable Card
        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(itemId) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            triggeredThresholdHaptic = false
                            scope.launch {
                                val target = if (offsetX.value < -maxRevealPx * 0.42f) -maxRevealPx else 0f
                                offsetX.animateTo(
                                    targetValue = target,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                                )
                            }
                        },
                        onDragCancel = {
                            triggeredThresholdHaptic = false
                            scope.launch { offsetX.animateTo(0f) }
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            scope.launch {
                                val next = (offsetX.value + dragAmount).coerceIn(-maxRevealPx, 0f)
                                if (next < -maxRevealPx * 0.55f && !triggeredThresholdHaptic) {
                                    triggeredThresholdHaptic = true
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                offsetX.snapTo(next)
                            }
                        }
                    )
                }
        ) {
            content()
        }
    }
}

private data class PromoCouponOption(
    val code: String,
    val title: String,
    val description: String,
    val discountLabel: String,
    val minSpendInr: Int
)

private val availableCoupons = listOf(
    PromoCouponOption("SLICKO10", "Flat ₹250 Off Storewide", "Instant savings on all Slicko orders with no minimum cart value.", "-₹250", 0),
    PromoCouponOption("FIRST200", "Welcome Member Savings", "Flat ₹200 off on orders above ₹1,500 across Fashion & Tech.", "-₹200", 1500),
    PromoCouponOption("UPI50", "Instant UPI Bonus", "Extra ₹50 instant cashback discount when paying via G Pay / PhonePe / Paytm.", "-₹50", 500)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CouponBottomSheet(
    subtotalInr: Int,
    appliedCoupon: String?,
    selectedBankOfferId: String? = null,
    onApplyCoupon: (String) -> Unit,
    onSelectBankOffer: (String?) -> Unit = {},
    onDismiss: () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    val haptics = LocalHapticFeedback.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text("Available Slicko Coupons", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "One-tap apply • Best value highlighted automatically",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            availableCoupons.forEach { promo ->
                val isApplied = appliedCoupon == promo.code
                val isEligible = subtotalInr >= promo.minSpendInr
                val progress = if (promo.minSpendInr == 0) 1f else (subtotalInr.toFloat() / promo.minSpendInr.toFloat()).coerceIn(0f, 1f)
                val needed = (promo.minSpendInr - subtotalInr).coerceAtLeast(0)

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isApplied) ext.emeraldBg else MaterialTheme.colorScheme.background,
                    border = BorderStroke(
                        width = if (isApplied) 1.5.dp else 1.dp,
                        color = if (isApplied) MaterialTheme.colorScheme.primary else ext.border
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = promo.code,
                                        color = MaterialTheme.colorScheme.primary,
                                        style = TabularNumericStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                SemanticStatusPill(promo.discountLabel, PillTone.EMERALD)
                            }

                            if (isApplied) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(16.dp))
                                    Text("Applied", color = ext.emeraldFg, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                }
                            } else {
                                Button(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onApplyCoupon(promo.code)
                                        onDismiss()
                                    },
                                    enabled = isEligible,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.testTag("sheet_apply_${promo.code.lowercase()}")
                                ) {
                                    Text("Apply", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }

                        Text(promo.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = promo.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (promo.minSpendInr > 0) {
                            LinearProgressIndicator(
                                progress = { progress },
                                color = if (isEligible) SlickoEmerald else MaterialTheme.colorScheme.tertiary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(CircleShape)
                            )
                            Text(
                                text = if (isEligible) "Eligible! Min spend ${formatInr(promo.minSpendInr)} met"
                                else "Add ${formatInr(needed)} more to unlock ${promo.code}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isEligible) ext.emeraldFg else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Bank Offers Wallet (HDFC, ICICI, SBI)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 6.dp)
            ) {
                Icon(SlickoIcons.Bank, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Partner Bank Offers", style = MaterialTheme.typography.titleLarge)
            }

            SlickoCatalogData.bankOffers.forEach { bank ->
                val isSelected = selectedBankOfferId == bank.id
                val eligible = subtotalInr >= bank.minSpendInr
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) ext.emeraldBg else MaterialTheme.colorScheme.background,
                    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) MaterialTheme.colorScheme.primary else ext.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(bank.bankName, style = MaterialTheme.typography.titleSmall)
                                SemanticStatusPill(bank.badge, PillTone.SKY)
                            }
                            Text(bank.title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = if (eligible) "Eligible • Save ${formatInr(bank.discountInr)}"
                                else "Min spend ${formatInr(bank.minSpendInr)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (eligible) ext.emeraldFg else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSelectBankOffer(if (isSelected) null else bank.id)
                            },
                            enabled = eligible || isSelected,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) ext.ctaEspresso else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("apply_bank_${bank.id}")
                        ) {
                            Text(if (isSelected) "Applied" else "Apply", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CartVariantPickerSheet(
    product: Product,
    currentSize: String,
    currentColor: String,
    onSaveVariant: (newSize: String, newColor: String) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    var sizeDraft by remember { mutableStateOf(currentSize) }
    var colorDraft by remember { mutableStateOf(currentColor) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Switch Variant", style = MaterialTheme.typography.headlineMedium)
            Text(product.title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Size", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    product.sizes.forEach { sz ->
                        val active = sz == sizeDraft
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else ext.border),
                            modifier = Modifier.clickable { sizeDraft = sz }
                        ) {
                            Text(
                                text = sz,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            if (product.colors.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Color", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        product.colors.forEach { col ->
                            val active = col.name == colorDraft
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) ext.emeraldBg else MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else ext.border),
                                modifier = Modifier.clickable { colorDraft = col.name }
                            ) {
                                Text(
                                    text = col.name,
                                    color = if (active) ext.emeraldFg else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            SlickoEspressoButton(
                text = "Update Cart Item",
                onClick = {
                    onSaveVariant(sizeDraft, colorDraft)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_cart_variant_button")
            )
        }
    }
}
