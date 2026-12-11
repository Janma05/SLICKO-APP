package com.example.ui.components.wallet

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.SlickoCatalogData
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle
import com.example.viewmodel.SlickoUiState

private data class WalletCouponOffer(
    val code: String,
    val title: String,
    val subtitle: String
)

private data class WalletScratchItem(
    val id: String,
    val label: String,
    val rewardInr: Int,
    val accentStart: Color,
    val accentEnd: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartWalletSheet(
    uiState: SlickoUiState,
    onTopUpWallet: (amountInr: Int, viaLabel: String) -> Unit,
    onConvertCoins: () -> Unit,
    onApplyCoupon: (String) -> Unit,
    onRevealScratchCard: (cardId: String, rewardInr: Int, label: String) -> Unit,
    onTogglePayLater: (Boolean) -> Unit,
    onVerifyAndSaveUpiId: (String) -> Boolean,
    onUpiQuickFeedback: (String) -> Unit,
    onTogglePinLock: (Boolean) -> Unit,
    onSelectBankOffer: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    val haptics = LocalHapticFeedback.current
    var customTopUpText by remember { mutableStateOf("500") }
    var upiDraft by remember(uiState.upiId) { mutableStateOf(uiState.upiId) }
    var showQrPreview by remember { mutableStateOf(false) }

    val collectedCoupons = remember {
        listOf(
            WalletCouponOffer("SLICKO10", "Flat ₹250 OFF", "Valid on all orders • Instant checkout savings"),
            WalletCouponOffer("FIRST200", "Save ₹200", "Min cart ₹1,500 • Ethnic & Fashion"),
            WalletCouponOffer("UPI50", "Extra ₹50 OFF", "Pay via G Pay, PhonePe or Paytm UPI"),
            WalletCouponOffer("WATCH45", "Extra ₹300 OFF", "Watches & Perfumes spotlight (min ₹1,000)")
        )
    }

    val scratchCards = remember {
        listOf(
            WalletScratchItem(
                id = "scratch_festive_75",
                label = "Festive Cashback Card",
                rewardInr = 75,
                accentStart = Color(0xFF0F6B4E),
                accentEnd = Color(0xFF065F46)
            ),
            WalletScratchItem(
                id = "scratch_upi_50",
                label = "UPI Super Saver Card",
                rewardInr = 50,
                accentStart = Color(0xFF78350F),
                accentEnd = Color(0xFFB45309)
            )
        )
    }

    val cashbackTotalInr = remember(uiState.cashTransactions) {
        uiState.cashTransactions.filter { it.amountDeltaInr > 0 }.sumOf { it.amountDeltaInr }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("smart_wallet_hub_sheet"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Slicko Smart Wallet",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold)
                        )
                        Text(
                            text = "Balance, ₹100 cashback, UPI setup, Pay Later & offers",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    SemanticStatusPill("10-in-1 Hub", PillTone.EMERALD)
                }
            }

            // 1. WALLET BALANCE + ADD TO WALLET TOP-UP
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF0D4E3A), Color(0xFF14532D), Color(0xFF3B261D))
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = Color(0xFFFCD34D),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "1. WALLET BALANCE",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp
                                        ),
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.White.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "100% Usable at Checkout",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text(
                                text = formatInr(uiState.slickoCashBalanceInr),
                                style = TabularPriceStyle.copy(fontSize = 34.sp),
                                color = Color.White,
                                modifier = Modifier.testTag("wallet_balance_value")
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(250, 500, 1000).forEach { amt ->
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color.White.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
                                        modifier = Modifier
                                            .testTag("wallet_quick_topup_$amt")
                                            .clickable {
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onTopUpWallet(amt, "Instant UPI Top-Up (${uiState.upiId})")
                                            }
                                    ) {
                                        Text(
                                            text = "+${formatInr(amt)}",
                                            style = TabularNumericStyle.copy(fontSize = 12.sp),
                                            color = Color(0xFFFDE68A),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = customTopUpText,
                                    onValueChange = { input ->
                                        if (input.length <= 5 && input.all { it.isDigit() }) {
                                            customTopUpText = input
                                        }
                                    },
                                    prefix = { Text("₹", color = Color.White) },
                                    singleLine = true,
                                    placeholder = { Text("Amount", color = Color.White.copy(alpha = 0.6f)) },
                                    textStyle = TabularNumericStyle.copy(color = Color.White, fontSize = 14.sp),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("wallet_custom_topup_input")
                                )
                                Button(
                                    onClick = {
                                        val amt = customTopUpText.toIntOrNull() ?: 0
                                        if (amt > 0) {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onTopUpWallet(amt, "Add to Wallet via UPI")
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFFCD34D),
                                        contentColor = Color(0xFF291D0A)
                                    ),
                                    modifier = Modifier
                                        .height(52.dp)
                                        .testTag("wallet_add_money_button")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add to Wallet", fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }
            }

            // 2. CASHBACK EARNED (Itemized ₹100 Eligible Order Ledger)
            item {
                WalletSectionCard(
                    number = "2",
                    title = "Cashback Earned",
                    subtitle = "Total lifetime credits: ${formatInr(cashbackTotalInr)} • ₹100 on every ₹500+ eligible order",
                    icon = Icons.Filled.CardGiftcard
                ) {
                    uiState.cashTransactions.take(4).forEachIndexed { idx, tx ->
                        if (idx > 0) HorizontalDivider(color = ext.border)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tx.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${tx.date} • ${tx.subtitle}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            val positive = tx.amountDeltaInr >= 0
                            Text(
                                text = (if (positive) "+" else "-") + formatInr(kotlin.math.abs(tx.amountDeltaInr)),
                                style = TabularPriceStyle.copy(fontSize = 14.sp),
                                color = if (positive) ext.emeraldFg else ext.roseFg
                            )
                        }
                    }
                }
            }

            // 3. CUSTOMER REWARDS (Slicko Coins & Black Pass Tier)
            item {
                WalletSectionCard(
                    number = "3",
                    title = "Customer Rewards",
                    subtitle = if (uiState.userProfile.isPremiumMember) "Black Pass Prime Tier • 5% Extra Cashback" else "Standard Rewards Member",
                    icon = Icons.Filled.Stars
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${uiState.slickoCoins} Slicko Coins",
                                style = TabularPriceStyle.copy(fontSize = 20.sp),
                                color = SlickoEmerald
                            )
                            Text(
                                text = "100 Coins = ₹50 instant Wallet Cash",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = onConvertCoins,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SlickoEmerald),
                            modifier = Modifier.testTag("wallet_convert_coins_button")
                        ) {
                            Text("Convert ₹50", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 4. COLLECTED OFFERS (Saved Coupons with 1-Tap Apply)
            item {
                WalletSectionCard(
                    number = "4",
                    title = "Collected Offers",
                    subtitle = "Tap any coupon to apply directly to your Slicko Cart",
                    icon = Icons.Filled.LocalOffer
                ) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(collectedCoupons, key = { it.code }) { offer ->
                            val isApplied = uiState.appliedCoupon == offer.code
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isApplied) ext.emeraldBg else MaterialTheme.colorScheme.background,
                                border = BorderStroke(
                                    width = if (isApplied) 1.5.dp else 1.dp,
                                    color = if (isApplied) SlickoEmerald else ext.border
                                ),
                                modifier = Modifier
                                    .width(180.dp)
                                    .testTag("wallet_coupon_${offer.code}")
                                    .clickable { onApplyCoupon(offer.code) }
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = offer.code,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                            color = SlickoEmerald
                                        )
                                        Text(
                                            text = if (isApplied) "Applied ✓" else "Apply",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isApplied) ext.emeraldFg else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(offer.title, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = offer.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. SCRATCH CARDS (Interactive Tap-to-Reveal)
            item {
                WalletSectionCard(
                    number = "5",
                    title = "Scratch Cards",
                    subtitle = "Tap locked cards to reveal instant ₹ Wallet rewards",
                    icon = Icons.Filled.AutoAwesome
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        scratchCards.forEach { card ->
                            val revealed = uiState.revealedWalletScratchIds.contains(card.id)
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, ext.border),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(110.dp)
                                    .testTag("wallet_scratch_${card.id}")
                                    .clickable(enabled = !revealed) {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onRevealScratchCard(card.id, card.rewardInr, card.label)
                                    }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (revealed) Brush.linearGradient(listOf(ext.emeraldBg, ext.emeraldBg))
                                            else Brush.linearGradient(listOf(card.accentStart, card.accentEnd))
                                        )
                                        .padding(12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (revealed) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(20.dp))
                                            Text(
                                                text = "Won ${formatInr(card.rewardInr)}!",
                                                style = TabularPriceStyle.copy(fontSize = 16.sp),
                                                color = ext.emeraldFg
                                            )
                                            Text(
                                                text = "Credited to Wallet",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ext.emeraldFg.copy(alpha = 0.85f)
                                            )
                                        }
                                    } else {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color(0xFFFCD34D), modifier = Modifier.size(22.dp))
                                            Text(
                                                text = card.label,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White
                                            )
                                            Text(
                                                text = "Tap to Scratch",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFFDE68A)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. PAY LATER (Slicko Pay Later ₹10,000 Credit Line Toggle)
            item {
                WalletSectionCard(
                    number = "6",
                    title = "Slicko Pay Later",
                    subtitle = "Pre-approved ${formatInr(uiState.payLaterLimitInr)} credit line • 0% interest for 15 days",
                    icon = Icons.Filled.Schedule
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (uiState.payLaterEnabled) "Active • ${formatInr(uiState.payLaterLimitInr)} available"
                                else "Activate 1-Tap Pay Later",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (uiState.payLaterEnabled) ext.emeraldFg else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Consolidate orders into one monthly bill on the 5th",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = uiState.payLaterEnabled,
                            onCheckedChange = onTogglePayLater,
                            colors = SwitchDefaults.colors(checkedTrackColor = SlickoEmerald),
                            modifier = Modifier.testTag("wallet_pay_later_switch")
                        )
                    }
                }
            }

            // 7. UPI PAYMENTS (G Pay, PhonePe, Paytm, BHIM + QR Code Preview)
            item {
                WalletSectionCard(
                    number = "7",
                    title = "UPI Payments",
                    subtitle = "Instant zero-fee UPI apps & Scan-to-Pay QR",
                    icon = Icons.Filled.QrCode2
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("G Pay", "PhonePe", "Paytm", "BHIM").forEach { app ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, ext.border),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("wallet_upi_app_${app.lowercase().replace(" ", "_")}")
                                    .clickable {
                                        onUpiQuickFeedback("$app selected as quick UPI app")
                                    }
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = app,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.emeraldBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wallet_toggle_qr_button")
                            .clickable { showQrPreview = !showQrPreview }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.QrCode2, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (showQrPreview) "Hide Slicko UPI QR" else "Show Scannable Slicko UPI QR",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = ext.emeraldFg
                                )
                            }
                            SemanticStatusPill("BHIM UPI", PillTone.EMERALD)
                        }
                    }

                    if (showQrPreview) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Canvas(modifier = Modifier.size(72.dp)) {
                                val cells = 9
                                val cellSize = size.width / cells
                                for (r in 0 until cells) {
                                    for (c in 0 until cells) {
                                        val isFinder = (r < 3 && c < 3) || (r < 3 && c >= cells - 3) || (r >= cells - 3 && c < 3)
                                        val filled = isFinder || ((r * 7 + c * 13) % 3 == 0)
                                        if (filled) {
                                            drawRect(
                                                color = Color(0xFF111827),
                                                topLeft = Offset(c * cellSize, r * cellSize),
                                                size = Size(cellSize - 1f, cellSize - 1f)
                                            )
                                        }
                                    }
                                }
                            }
                            Column {
                                Text("Scan with any UPI app", style = MaterialTheme.typography.titleSmall, color = Color(0xFF111827))
                                Text("Merchant: slicko.pay@okhdfcbank", style = MaterialTheme.typography.labelSmall, color = Color(0xFF4B5563))
                                Text("100% NPCI Verified", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = SlickoEmerald)
                            }
                        }
                    }
                }
            }

            // 8. UPI ID SETUP (Input, Regex Validate, Verify & Set Default)
            item {
                WalletSectionCard(
                    number = "8",
                    title = "UPI ID Setup",
                    subtitle = "Synced with Checkout • Set your default verified UPI handle",
                    icon = Icons.Filled.CheckCircle
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = upiDraft,
                            onValueChange = { upiDraft = it },
                            label = { Text("Enter UPI ID (name@bank)") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("wallet_upi_id_input")
                        )
                        SlickoEspressoButton(
                            text = if (uiState.isUpiVerified && upiDraft == uiState.upiId) "Verified" else "Verify",
                            onClick = { onVerifyAndSaveUpiId(upiDraft) },
                            modifier = Modifier.testTag("wallet_verify_upi_button")
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SemanticStatusPill(
                            text = if (uiState.isUpiVerified) "Default Verified: ${uiState.upiId}" else "Default: ${uiState.upiId}",
                            tone = if (uiState.isUpiVerified) PillTone.EMERALD else PillTone.SKY
                        )
                    }
                }
            }

            // 9. SECURE PAYMENTS (256-Bit SSL + Transaction PIN Lock Toggle)
            item {
                WalletSectionCard(
                    number = "9",
                    title = "Secure Payments",
                    subtitle = "256-bit SSL Encryption • PCI-DSS Level 1 Compliant",
                    icon = Icons.Filled.Security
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
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = SlickoEmerald, modifier = Modifier.size(18.dp))
                            Column {
                                Text("Wallet Transaction PIN Lock", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = if (uiState.walletPinLockEnabled) "Protected on all wallet redemptions"
                                    else "Enable PIN confirmation for extra safety",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = uiState.walletPinLockEnabled,
                            onCheckedChange = onTogglePinLock,
                            colors = SwitchDefaults.colors(checkedTrackColor = SlickoEmerald),
                            modifier = Modifier.testTag("wallet_pin_lock_switch")
                        )
                    }
                }
            }

            // 10. CARD OFFERS (HDFC, ICICI, SBI Bank Discounts)
            item {
                WalletSectionCard(
                    number = "10",
                    title = "Card Offers",
                    subtitle = "Instant bank discounts & No-Cost EMI ready at checkout",
                    icon = Icons.Filled.CreditCard
                ) {
                    SlickoCatalogData.bankOffers.forEach { offer ->
                        val selected = uiState.selectedBankOfferId == offer.id
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) ext.emeraldBg else MaterialTheme.colorScheme.background,
                            border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) SlickoEmerald else ext.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wallet_bank_offer_${offer.id}")
                                .clickable { onSelectBankOffer(if (selected) null else offer.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(offer.bankName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        SemanticStatusPill(offer.badge, PillTone.AMBER)
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = offer.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = if (selected) "Selected" else "Apply",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SlickoEmerald
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WalletSectionCard(
    number: String,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ext.emeraldBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(18.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$number. $title",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            content()
        }
    }
}
