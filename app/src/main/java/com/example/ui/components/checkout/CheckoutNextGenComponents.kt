package com.example.ui.components.checkout

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.theme.RatingGold
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoEmeraldBright
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularPriceStyle

@Composable
fun UpiAutoPayAndSplitCard(
    upiAutoPayEnabled: Boolean,
    totalInr: Int,
    onToggleAutoPay: (Boolean) -> Unit,
    onOpenSplitBill: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier.fillMaxWidth()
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Autorenew, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text("UPI AutoPay Mandate", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "1-tap auto-pay for repeat essentials • Pause anytime",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = upiAutoPayEnabled,
                    onCheckedChange = onToggleAutoPay,
                    colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("upi_autopay_switch")
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_split_bill_button")
                    .clickable { onOpenSplitBill() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Group, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Column {
                            Text("Split Bill with Friends", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Generate individual UPI collect links (${formatInr((totalInr / 2).coerceAtLeast(1))}/person)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    SemanticStatusPill("Split →", PillTone.EMERALD)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitBillSheet(
    totalInr: Int,
    currentUserFirstName: String = "You",
    onDismiss: () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    val context = LocalContext.current
    val selfLabel = if (currentUserFirstName.equals("You", ignoreCase = true) || currentUserFirstName.isBlank()) {
        "You"
    } else {
        "$currentUserFirstName (You)"
    }
    val allFriends = listOf(selfLabel, "Rahul K.", "Meera S.", "Ananya R.")
    var splitCount by remember { mutableIntStateOf(3) }
    val activeFriends = allFriends.take(splitCount)
    val perPersonInr = (totalInr / splitCount).coerceAtLeast(1)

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Group, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Split Bill via UPI Collect", style = MaterialTheme.typography.headlineMedium)
            }
            Text(
                text = "Total Order: ${formatInr(totalInr)} • Each friend gets a direct UPI pay link.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(2, 3, 4).forEach { count ->
                    FilterChip(
                        selected = splitCount == count,
                        onClick = { splitCount = count },
                        label = { Text("Split $count Ways") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            activeFriends.forEach { friend ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(friend, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Share: ${formatInr(perPersonInr)}",
                                style = TabularPriceStyle.copy(fontSize = 14.sp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (friend.contains("You")) {
                            SemanticStatusPill("Your Share", PillTone.EMERALD)
                        } else {
                            Button(
                                onClick = {
                                    val msg = "Hey $friend! Splitting our Slicko order (${formatInr(totalInr)} total). Your share is ${formatInr(perPersonInr)}. Pay via UPI: upi://pay?pa=slicko@okaxis&pn=Slicko&am=$perPersonInr&cu=INR"
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, msg)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Send UPI Split Link to $friend"))
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SlickoEmerald)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.size(5.dp))
                                Text("Send UPI Link", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PostOrderScratchCard(
    orderNumber: String,
    alreadyClaimed: Boolean,
    onRewardRevealed: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val rewardAmount = 100
    val scratchPoints = remember(orderNumber) { mutableStateListOf<Offset>() }
    var revealed by remember(orderNumber, alreadyClaimed) { mutableStateOf(alreadyClaimed) }

    fun revealNow() {
        if (!revealed) {
            revealed = true
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onRewardRevealed(rewardAmount)
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.5.dp, RatingGold.copy(alpha = 0.65f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("post_order_scratch_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF0A3325), SlickoEmerald, Color(0xFF2E1E16))
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = RatingGold, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (revealed) "Reward Unlocked!" else "Scratch & Win Cashback",
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
                if (!revealed) {
                    TextButton(
                        onClick = { revealNow() },
                        modifier = Modifier.testTag("scratch_card_reveal_button")
                    ) {
                        Text("Tap to Reveal", color = RatingGold, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .pointerInput(orderNumber, revealed) {
                        if (!revealed) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                scratchPoints.add(change.position)
                                if (scratchPoints.size % 4 == 0) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                if (scratchPoints.size >= 14) {
                                    revealNow()
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                // Underlying Reward Layer
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SlickoEmeraldBright, modifier = Modifier.size(20.dp))
                        Text(
                            text = "+${formatInr(rewardAmount)} Slicko Cash",
                            color = RatingGold,
                            style = TabularPriceStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        )
                    }
                    Text(
                        text = "Credited instantly to your Slicko Wallet",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                // Metallic Scratch Foil Layer
                if (!revealed) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFFD4AF37), Color(0xFFF3E5AB), Color(0xFFB8860B))
                            )
                        )
                        scratchPoints.forEach { pt ->
                            drawCircle(
                                color = Color(0xFF0F6B4E).copy(alpha = 0.72f),
                                radius = 24.dp.toPx(),
                                center = pt
                            )
                        }
                    }
                    Text(
                        text = "SWIPE TO SCRATCH FOIL",
                        color = Color(0xFF2B1D14),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
