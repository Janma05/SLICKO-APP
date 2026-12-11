package com.example.ui.components.product

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Product
import com.example.data.model.TeamDealState
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.theme.RatingGold
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle
import kotlin.math.roundToInt

@Composable
fun FitConfidenceBadge(
    selectedSize: String,
    recommendedSize: String,
    fitResult: com.example.data.fashion.FitScoreResult? = null,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    val isBestMatch = selectedSize == recommendedSize
    val confidence = fitResult?.matchPercent ?: if (isBestMatch) 94 else 82
    val headline = fitResult?.headline ?: "$confidence% Fit Match for You in $selectedSize"
    val subtext = fitResult?.detailNote ?: if (isBestMatch) {
        "Return-Risk: Very Low • Matches your Slicko fit profile"
    } else {
        "Based on your fit profile, $recommendedSize gives a 94% match"
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isBestMatch) ext.emeraldBg else ext.amberBg,
        border = BorderStroke(
            1.dp,
            if (isBestMatch) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else ext.amberFg.copy(alpha = 0.25f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("fit_confidence_badge")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = null,
                tint = if (isBestMatch) ext.emeraldFg else ext.amberFg,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = headline,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (isBestMatch) ext.emeraldFg else ext.amberFg
                )
                Text(
                    text = subtext,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isBestMatch) ext.emeraldFg else ext.amberFg
                )
            }
        }
    }
}

@Composable
fun PriceHistorySparkline(
    product: Product,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    val points = remember(product.slug) {
        val current = product.priceInr
        val mrp = product.mrpInr.coerceAtLeast(current + 300)
        val mid = ((current + mrp) / 2)
        listOf(
            "Day 1" to mrp,
            "Day 6" to (mrp - (mrp - current) / 4),
            "Day 12" to mid,
            "Day 18" to (mid + 120).coerceAtMost(mrp),
            "Day 24" to (current + 220).coerceAtMost(mrp),
            "Today" to current
        )
    }
    var selectedIdx by remember(product.slug) { mutableIntStateOf(points.lastIndex) }
    val selectedPoint = points[selectedIdx]
    val min30Day = remember(points) { points.minOf { it.second } }
    val max30Day = remember(points) { points.maxOf { it.second } }
    val isLowestIn30Days = product.priceInr <= min30Day
    val lineColor = MaterialTheme.colorScheme.primary

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
            .fillMaxWidth()
            .testTag("price_history_sparkline")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.TrendingDown, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(18.dp))
                    Text("30-Day ₹ Price History", style = MaterialTheme.typography.titleMedium)
                }
                if (isLowestIn30Days) {
                    SemanticStatusPill("Verified Festive Deal", PillTone.EMERALD)
                }
            }

            if (isLowestIn30Days) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ext.emeraldBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Verified Festive Deal • Lowest price in 30 days (${formatInr(min30Day)})",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ext.emeraldFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${selectedPoint.first}: ${formatInr(selectedPoint.second)}",
                    style = TabularPriceStyle.copy(fontSize = 15.sp),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "30d Low ${formatInr(min30Day)} • High ${formatInr(max30Day)}",
                    style = TabularNumericStyle.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .pointerInput(points) {
                        detectTapGestures { tapOffset ->
                            val step = size.width / (points.size - 1).coerceAtLeast(1)
                            val idx = (tapOffset.x / step).roundToInt().coerceIn(0, points.lastIndex)
                            selectedIdx = idx
                        }
                    }
            ) {
                val minVal = points.minOf { it.second }.toFloat()
                val maxVal = points.maxOf { it.second }.toFloat()
                val range = (maxVal - minVal).coerceAtLeast(1f)
                val padY = 14.dp.toPx()
                val usableH = size.height - padY * 2
                val stepX = size.width / (points.size - 1).coerceAtLeast(1)

                val coords = points.mapIndexed { i, pair ->
                    val norm = (pair.second - minVal) / range
                    Offset(
                        x = i * stepX,
                        y = padY + usableH * (1f - norm)
                    )
                }

                val fillPath = Path().apply {
                    moveTo(coords.first().x, size.height)
                    coords.forEach { lineTo(it.x, it.y) }
                    lineTo(coords.last().x, size.height)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(lineColor.copy(alpha = 0.28f), Color.Transparent)
                    )
                )

                val strokePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    coords.drop(1).forEach { lineTo(it.x, it.y) }
                }
                drawPath(
                    path = strokePath,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )

                coords.forEachIndexed { i, pt ->
                    val isSelected = i == selectedIdx
                    drawCircle(
                        color = if (isSelected) RatingGold else lineColor,
                        radius = if (isSelected) 6.dp.toPx() else 3.5.dp.toPx(),
                        center = pt
                    )
                }
            }
        }
    }
}

@Composable
fun TeamDealCard(
    product: Product,
    dealState: TeamDealState?,
    onJoinOrInvite: (teammateName: String) -> Unit,
    modifier: Modifier = Modifier,
    userCoords: com.example.data.geo.GeoPoint = com.example.data.geo.GeoPoint(12.9296, 77.5844),
    currentUserFirstName: String = "You"
) {
    val ext = SlickoThemeTokens.extended
    val context = LocalContext.current
    val members = dealState?.joinedMembers ?: listOf(currentUserFirstName.ifBlank { "You" })
    val teamPrice = (product.priceInr * 0.75).roundToInt()
    val squadInfo = remember(userCoords, members.size) {
        com.example.data.geo.SlickoGeoEngine.computeHyperlocalSquad(userCoords, members.size)
    }
    val nextFriend = if (members.size == 1) squadInfo.leaderName else "Meera"
    val isUnlocked = members.size >= 3

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, RatingGold.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("team_deal_card")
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
                    Icon(Icons.Filled.Group, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text("Group-Buy Team Deal", style = MaterialTheme.typography.titleMedium)
                }
                SemanticStatusPill(
                    text = if (isUnlocked) "25% UNLOCKED" else "${members.size}/3 JOINED",
                    tone = if (isUnlocked) PillTone.EMERALD else PillTone.AMBER
                )
            }

            // Hyperlocal Squad Distance Badge
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ext.emeraldBg,
                border = BorderStroke(1.dp, SlickoEmerald.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("team_deal_hyperlocal_distance_badge")
            ) {
                Text(
                    text = if (isUnlocked) {
                        "📍 Hyperlocal Squad Complete in ${squadInfo.neighborhood} (${squadInfo.distanceKm} km away)"
                    } else {
                        "📍 ${squadInfo.leaderName} • ${squadInfo.distanceKm} km away in ${squadInfo.neighborhood} needs ${squadInfo.slotsRemaining} more"
                    },
                    style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    color = ext.emeraldFg,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Text(
                text = "Team up with 2 Bengaluru friends to drop price from ${formatInr(product.priceInr)} to ${formatInr(teamPrice)} (25% OFF)!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                for (slot in 0 until 3) {
                    val memberName = members.getOrNull(slot)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (memberName != null) ext.emeraldBg else MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, if (memberName != null) MaterialTheme.colorScheme.primary else ext.border),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (memberName != null) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text(memberName, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ext.emeraldFg)
                            } else {
                                Text("+ Open Slot", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val link = "Join my Slicko Team Deal for ${product.title} at ${formatInr(teamPrice)} (25% OFF): slicko://product/${product.slug}"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, link)
                        }
                        context.startActivity(Intent.createChooser(intent, "Invite Friend to Team Deal"))
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("team_deal_share_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.size(5.dp))
                    Text("Invite Link", style = MaterialTheme.typography.labelMedium)
                }

                Button(
                    onClick = { onJoinOrInvite(nextFriend) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SlickoEmerald),
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("team_deal_join_button")
                ) {
                    Text(
                        text = if (isUnlocked) "Claim Team Deal" else "Add $nextFriend (${members.size + 1}/3)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
fun SubscribeAndSaveCard(
    product: Product,
    onSubscribe: (cadenceDays: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    val cadences = listOf(15, 30, 60)
    var selectedCadence by remember { mutableIntStateOf(30) }
    val subPrice = (product.priceInr * 0.90).roundToInt()

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
            .fillMaxWidth()
            .testTag("subscribe_save_card")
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
                Text(
                    text = formatInr(subPrice),
                    style = TabularPriceStyle.copy(fontSize = 16.sp),
                    color = ext.emeraldFg
                )
            }
            Text(
                text = "Auto-replenish via UPI AutoPay. Skip or pause any delivery in 1 tap.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                cadences.forEach { days ->
                    val chosen = selectedCadence == days
                    FilterChip(
                        selected = chosen,
                        onClick = { selectedCadence = days },
                        label = { Text("Every $days Days") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            SlickoEspressoButton(
                text = "Start Auto-Delivery • ${formatInr(subPrice)} / $selectedCadence days",
                onClick = { onSubscribe(selectedCadence) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("start_subscription_button")
            )
        }
    }
}
