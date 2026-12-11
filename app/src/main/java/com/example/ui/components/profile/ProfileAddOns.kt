package com.example.ui.components.profile

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.i18n.LocalLiteMode
import com.example.data.model.UserProfile
import com.example.data.model.formatInr
import com.example.ui.components.slickoTactileClickable
import com.example.ui.theme.AntiqueGoldLuminous
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.RatingGold
import com.example.ui.theme.RoyalGarnet
import com.example.ui.theme.SlickoEmeraldBright
import com.example.ui.theme.TabularPriceStyle

@Composable
fun RewardsPassCard(
    user: UserProfile,
    slickoCashInr: Int,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onOpenLedger: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val isLiteMode = LocalLiteMode.current
    val sheenOffset = if (isLiteMode) {
        0.5f
    } else {
        val shimmerTransition = rememberInfiniteTransition(label = "metallicSheen")
        val animated by shimmerTransition.animateFloat(
            initialValue = -0.4f,
            targetValue = 1.4f,
            animationSpec = infiniteRepeatable(
                animation = tween(3800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sheen"
        )
        animated
    }

    Card(
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.2.dp, AntiqueGoldLuminous.copy(alpha = 0.56f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(204.dp)
            .testTag("rewards_pass_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF12080C),
                            RoyalGarnet,
                            Color(0xFF2B0D18),
                            Color(0xFF170B11)
                        )
                    )
                )
        ) {
            // Subtle Champagne Gold metallic tilt sheen sweep (static warm glow in Lite Mode)
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (!isLiteMode) {
                    val x = size.width * sheenOffset
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.Transparent, AntiqueGoldLuminous.copy(alpha = 0.18f), Color.Transparent),
                            start = Offset(x - 130f, 0f),
                            end = Offset(x + 130f, size.height)
                        ),
                        start = Offset(x - 85f, 0f),
                        end = Offset(x + 85f, size.height),
                        strokeWidth = 96.dp.toPx()
                    )
                }
                drawCircle(
                    color = AntiqueGoldLuminous.copy(alpha = 0.14f),
                    radius = 128.dp.toPx(),
                    center = Offset(size.width * 0.92f, size.height * 0.12f)
                )
                drawCircle(
                    color = Color(0xFF8C1E2A).copy(alpha = 0.24f),
                    radius = 100.dp.toPx(),
                    center = Offset(size.width * 0.08f, size.height * 0.92f)
                )
            }

            // Inner double-hairline luxury gold frame
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(
                        width = 0.75.dp,
                        color = AntiqueGoldLuminous.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(20.dp)
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Row: Slicko Pass Monogram + 1-Tap OLED Dark Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(Color(0x28E2B84B))
                                .border(1.dp, AntiqueGoldLuminous.copy(alpha = 0.55f), RoundedCornerShape(11.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "S",
                                color = AntiqueGoldLuminous,
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "SLICKO BLACK PASS",
                                color = AntiqueGoldLuminous,
                                style = EditorialEyebrowStyle
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "${user.name} • Premium Member",
                                    color = Color(0xFFFDF8F5),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                                )
                                Icon(Icons.Filled.Verified, contentDescription = null, tint = SlickoEmeraldBright, modifier = Modifier.size(14.dp))
                            }
                        }
                    }

                    // 1-Tap OLED Dark Mode Pill
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0x26F8EFEA),
                        border = BorderStroke(1.dp, AntiqueGoldLuminous.copy(alpha = 0.34f)),
                        modifier = Modifier
                            .testTag("rewards_card_oled_toggle")
                            .slickoTactileClickable(pressedScale = 0.97f) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleDarkMode(!isDarkMode)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                contentDescription = "Toggle OLED Dark Mode",
                                tint = AntiqueGoldLuminous,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isDarkMode) "Light" else "OLED",
                                color = Color(0xFFFDF8F5),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                // Bottom Row: Slicko Cash Balance & Frosted Ledger Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccountBalanceWallet,
                                contentDescription = null,
                                tint = AntiqueGoldLuminous.copy(alpha = 0.82f),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "SLICKO CASH BALANCE",
                                color = Color(0xFFF8EFEA).copy(alpha = 0.72f),
                                style = EditorialEyebrowStyle.copy(fontSize = 9.5.sp)
                            )
                        }
                        Text(
                            text = formatInr(slickoCashInr),
                            color = Color(0xFFFDF8F5),
                            style = TabularPriceStyle.copy(fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0x5212080C),
                        border = BorderStroke(1.dp, AntiqueGoldLuminous.copy(alpha = 0.34f)),
                        modifier = Modifier
                            .testTag("open_cash_ledger_button")
                            .slickoTactileClickable(pressedScale = 0.97f) { onOpenLedger() }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Text(
                                text = "View Ledger →",
                                color = RatingGold,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold)
                            )
                            Text(
                                text = "2x Cashback Active",
                                color = Color(0xFFF8EFEA).copy(alpha = 0.80f),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                            )
                        }
                    }
                }
            }
        }
    }
}
