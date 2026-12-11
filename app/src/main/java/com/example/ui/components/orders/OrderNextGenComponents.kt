package com.example.ui.components.orders

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.SubscriptionPlan
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoGlassSurface
import com.example.ui.components.SlickoLivePulseDot
import com.example.ui.components.slickoTactileClickable
import com.example.ui.theme.RatingGold
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoEmeraldBright
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle

@Composable
fun LiveOrderTickerBanner(
    order: Order,
    onTrackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentStage = when (order.status) {
        OrderStatus.PROCESSING -> 0
        OrderStatus.SHIPPED -> 1
        OrderStatus.OUT_FOR_DELIVERY -> 2
        OrderStatus.DELIVERED -> 3
        OrderStatus.CANCELLED -> 0
    }
    val stages = listOf("Packed", "BLR Hub", "On Way", "Doorstep")

    SlickoGlassSurface(
        shape = RoundedCornerShape(24.dp),
        strong = true,
        accentTint = Color(0xEE11241D),
        elevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_order_ticker_banner")
            .slickoTactileClickable(pressedScale = 0.98f) { onTrackClick() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(SlickoEmerald),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalShipping,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            SlickoLivePulseDot(color = RatingGold, dotSize = 6.dp)
                            Text(
                                text = "LIVE ACTIVITY • #${order.orderNumber}",
                                color = RatingGold,
                                style = TabularNumericStyle.copy(
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.9.sp
                                )
                            )
                        }
                        Text(
                            text = "${order.status.label} • 4 stops away in ${order.address.pinCode}",
                            color = Color.White,
                            style = TabularNumericStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, SlickoEmeraldBright.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .size(40.dp)
                        .clickable {
                            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919876543210"))
                            context.startActivity(dialIntent)
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = "Call rider",
                            tint = SlickoEmeraldBright,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // 4-Stage Visual Courier Step Tracker
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    stages.forEachIndexed { idx, _ ->
                        val reached = idx <= currentStage
                        val isActive = idx == currentStage
                        Box(
                            modifier = Modifier
                                .size(if (isActive) 12.dp else 9.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isActive -> RatingGold
                                        reached -> SlickoEmeraldBright
                                        else -> Color.White.copy(alpha = 0.24f)
                                    }
                                )
                        )
                        if (idx < stages.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(2.5.dp)
                                    .background(
                                        if (idx < currentStage) SlickoEmeraldBright
                                        else Color.White.copy(alpha = 0.16f)
                                    )
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    stages.forEachIndexed { idx, label ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = if (idx == currentStage) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = when {
                                idx == currentStage -> RatingGold
                                idx < currentStage -> Color.White.copy(alpha = 0.85f)
                                else -> Color.White.copy(alpha = 0.45f)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OpenBoxChecklistCard(
    order: Order,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    val checks = remember(order.orderNumber) {
        mutableStateListOf(
            "Factory tamper-evident seal intact" to false,
            "Product model & IMEI/SKU match GST invoice" to false,
            "All cables, warranty card & accessories inside" to false,
            "Zero physical scratches or box damage" to false
        )
    }
    val allVerified = checks.all { it.second }
    val requiresOpenBox = order.totalInr >= 3000 || order.items.any { it.unitPriceInr >= 3000 }
    val deliveryOtp = remember(order.orderNumber) {
        val digits = order.orderNumber.filter { it.isDigit() }.takeLast(4).padStart(4, '4')
        digits
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            if (allVerified || requiresOpenBox) 1.5.dp else 1.dp,
            if (allVerified) MaterialTheme.colorScheme.primary else if (requiresOpenBox) ext.amberFg else ext.border
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("open_box_checklist_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text("Open-Box Verification", style = MaterialTheme.typography.titleMedium)
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (allVerified) ext.emeraldBg else ext.amberBg
                ) {
                    Text(
                        text = "OTP: $deliveryOtp",
                        color = if (allVerified) ext.emeraldFg else ext.amberFg,
                        style = TabularNumericStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold),
                        modifier = Modifier
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("open_box_otp_badge")
                    )
                }
            }

            if (requiresOpenBox) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ext.amberBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "MANDATORY OPEN-BOX CHECK (>= ₹3,000) • Rider must unseal & verify item before OTP handover.",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ext.amberFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Text(
                text = "Inspect electronics, watches & silk sarees with rider before sharing your 4-digit handover OTP:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            checks.forEachIndexed { idx, (label, checked) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { checks[idx] = label to !checked }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { checks[idx] = label to it },
                        colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                    )
                    Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                }
            }

            if (allVerified) {
                Surface(shape = RoundedCornerShape(12.dp), color = ext.emeraldBg, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(16.dp))
                        Text(
                            text = "All 4 Open-Box checks verified! Safe to share OTP $deliveryOtp.",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ext.emeraldFg
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SubscriptionsManagementCard(
    subscriptions: List<SubscriptionPlan>,
    onTogglePause: (String) -> Unit,
    onSkipNext: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    if (subscriptions.isEmpty()) return

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
            .fillMaxWidth()
            .testTag("subscriptions_management_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Autorenew, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text("Subscribe & Save 10%", style = MaterialTheme.typography.titleMedium)
                }
                SemanticStatusPill("${subscriptions.size} Active", PillTone.EMERALD)
            }

            subscriptions.forEachIndexed { idx, sub ->
                if (idx > 0) HorizontalDivider(color = ext.border)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = sub.drawableRes),
                        contentDescription = sub.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sub.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = "Every ${sub.cadenceDays} days • ${formatInr(sub.pricePerDeliveryInr)} • ${if (sub.isPaused) "Paused" else "Active"}",
                            style = TabularPriceStyle.copy(fontSize = 12.sp),
                            color = if (sub.isPaused) ext.amberFg else ext.emeraldFg
                        )
                        Text(sub.nextDeliveryLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { onSkipNext(sub.id) }) {
                        Text("Skip Next")
                    }
                    TextButton(onClick = { onTogglePause(sub.id) }) {
                        Text(if (sub.isPaused) "Resume Plan" else "Pause Plan")
                    }
                }
            }
        }
    }
}
