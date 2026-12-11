package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.data.model.Order
import com.example.data.model.formatInr
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.components.checkout.PostOrderScratchCard
import com.example.ui.components.orders.GstInvoiceBottomSheet
import com.example.ui.theme.RatingGold
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun OrderSuccessScreen(
    order: Order?,
    orderNumber: String,
    alreadyClaimedScratch: Boolean = false,
    onClaimScratchReward: (Int) -> Unit = {},
    onTrackOrder: () -> Unit,
    onContinueShopping: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    val ext = SlickoThemeTokens.extended
    val checkScale = remember { Animatable(0.3f) }
    val burstProgress = remember { Animatable(0f) }
    var showInvoiceSheet by remember { mutableStateOf(false) }

    LaunchedEffect(orderNumber) {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        checkScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
        )
        burstProgress.animateTo(1f, animationSpec = tween(700))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        CheckoutProgressStrip(activeStep = 4)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(150.dp),
                contentAlignment = Alignment.Center
            ) {
                // Confetti burst particles
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val p = burstProgress.value
                    val colors = listOf(SlickoEmerald, RatingGold, Color(0xFF3B261D), Color(0xFF28A77E))
                    val center = Offset(size.width / 2f, size.height / 2f)
                    for (i in 0 until 12) {
                        val angle = (i * 30.0) * Math.PI / 180.0
                        val radius = (size.minDimension * 0.28f) + (size.minDimension * 0.20f * p)
                        val pos = Offset(
                            x = center.x + (cos(angle) * radius).toFloat(),
                            y = center.y + (sin(angle) * radius).toFloat()
                        )
                        drawCircle(
                            color = colors[i % colors.size].copy(alpha = (1f - p * 0.55f).coerceIn(0f, 1f)),
                            radius = if (i % 2 == 0) 6f else 4f,
                            center = pos
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = SlickoEmerald,
                    modifier = Modifier
                        .size(88.dp)
                        .scale(checkScale.value)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Order Confirmed",
                            tint = Color.White,
                            modifier = Modifier.size(46.dp)
                        )
                    }
                }
            }

            Text(
                text = "Order Placed Successfully!",
                style = MaterialTheme.typography.displayMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground
            )

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = ext.emeraldBg
            ) {
                Text(
                    text = "Order #$orderNumber",
                    color = ext.emeraldFg,
                    style = TabularNumericStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 7.dp)
                        .testTag("confirmed_order_number")
                )
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Estimated Delivery", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = order?.estimatedDelivery ?: "Estimated by 12 Dec 2026",
                            style = MaterialTheme.typography.titleSmall,
                            color = ext.emeraldFg
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Payment", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = order?.paymentMethodLabel ?: "UPI Verified",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    if (order != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Amount Paid", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = formatInr(order.totalInr),
                                style = TabularNumericStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            // GST Invoice & 1-Tap WhatsApp Share Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("download_gst_invoice_button")
                        .clickable { showInvoiceSheet = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ReceiptLong,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "GST Invoice",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.emeraldBg,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("whatsapp_share_order_button")
                        .clickable {
                            val shareText = buildString {
                                append("Just ordered on Slicko! Order #$orderNumber")
                                order?.items?.firstOrNull()?.let { append(" • ${it.title}") }
                                order?.let { append(" (${formatInr(it.totalInr)})") }
                                append(" — Arriving to ${order?.address?.city ?: "Bengaluru"} ${order?.address?.pinCode ?: "560041"}! Track: slicko://orders/$orderNumber")
                            }
                            val waIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                setPackage("com.whatsapp")
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            try {
                                context.startActivity(waIntent)
                            } catch (_: Exception) {
                                val fallback = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(Intent.createChooser(fallback, "Share Order on WhatsApp"))
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = null,
                            tint = ext.emeraldFg,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "WhatsApp Share",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = ext.emeraldFg
                        )
                    }
                }
            }

            // Post-Checkout Haptic Scratch Card & Cashback Reward
            PostOrderScratchCard(
                orderNumber = orderNumber,
                alreadyClaimed = alreadyClaimedScratch,
                onRewardRevealed = onClaimScratchReward
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SlickoEspressoButton(
                text = "Track Order",
                onClick = onTrackOrder,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("success_track_order_button"),
                trailingIcon = {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            )
            OutlinedButton(
                onClick = onContinueShopping,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("continue_shopping_button")
            ) {
                Text("Continue Shopping", style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    if (showInvoiceSheet) {
        GstInvoiceBottomSheet(
            order = order,
            orderNumber = orderNumber,
            onDismiss = { showInvoiceSheet = false }
        )
    }
}
