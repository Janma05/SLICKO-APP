package com.example.ui.components.wallet

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.SmartWalletData
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.theme.AntiqueGoldLuminous
import com.example.ui.theme.RoyalGarnet
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoEspresso
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle
import com.example.viewmodel.SlickoUiState

@Composable
fun WalletHubSectionCard(
    badgeNumber: String,
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(ext.emeraldBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(19.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$badgeNumber. $title",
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

// 1. WALLET BALANCE & ADD TO WALLET HERO CARD
@Composable
fun WalletHeroBalanceCard(
    balanceInr: Int,
    memberName: String,
    isPrime: Boolean,
    defaultUpiId: String,
    onAddMoney: (amountInr: Int, viaLabel: String) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var customAmountText by remember { mutableStateOf("500") }
    var lastAddedBanner by remember { mutableStateOf<String?>(null) }

    Card(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.2.dp, AntiqueGoldLuminous.copy(alpha = 0.45f)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wallet_hero_balance_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF4E101E), RoyalGarnet, Color(0xFF241219), Color(0xFF14090D))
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
                            text = "1. AVAILABLE WALLET BALANCE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp
                            ),
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color(0xFFFCD34D).copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = if (isPrime) "Black Pass Prime • ${memberName.substringBefore(" ")}" else memberName,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFFDE68A),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = formatInr(balanceInr),
                    style = TabularPriceStyle.copy(fontSize = 36.sp),
                    color = Color.White,
                    modifier = Modifier.testTag("wallet_balance_value")
                )

                // Confirmation Banner on Add Money
                AnimatedVisibility(visible = lastAddedBanner != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF064E3B),
                        border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wallet_topup_confirmation_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color(0xFF6EE7B7), modifier = Modifier.size(18.dp))
                            Text(
                                text = lastAddedBanner.orEmpty(),
                                style = TabularNumericStyle.copy(fontSize = 12.sp),
                                color = Color.White
                            )
                        }
                    }
                }

                // Quick Top-Up Preset Pills (+₹200, +₹500, +₹1,000, +₹2,000)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SmartWalletData.quickTopUpAmounts) { amt ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
                            modifier = Modifier
                                .testTag("wallet_quick_topup_$amt")
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onAddMoney(amt, "Instant UPI Top-Up ($defaultUpiId)")
                                    lastAddedBanner = "${formatInr(amt)} credited instantly to Smart Wallet!"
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

                // Custom ₹ Amount Input + Add Money CTA
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customAmountText,
                        onValueChange = { input ->
                            if (input.length <= 5 && input.all { it.isDigit() }) {
                                customAmountText = input
                            }
                        },
                        prefix = { Text("₹ ", color = Color.White, fontWeight = FontWeight.Bold) },
                        singleLine = true,
                        placeholder = { Text("Custom ₹", color = Color.White.copy(alpha = 0.65f)) },
                        textStyle = TabularNumericStyle.copy(color = Color.White, fontSize = 15.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFCD34D),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.38f),
                            focusedContainerColor = Color.White.copy(alpha = 0.10f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.08f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("wallet_custom_topup_input")
                    )
                    Button(
                        onClick = {
                            val amt = customAmountText.toIntOrNull() ?: 0
                            if (amt > 0) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onAddMoney(amt, "Add Money via UPI ($defaultUpiId)")
                                lastAddedBanner = "${formatInr(amt)} added to Smart Wallet & ledger!"
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFCD34D),
                            contentColor = Color(0xFF281912)
                        ),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("wallet_add_money_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Money", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

// 2. CASHBACK EARNED & 3. CUSTOMER REWARDS
@Composable
fun CashbackAndRewardsSection(
    lifetimeCashbackInr: Int,
    loyaltyCoins: Int,
    onShopEligibleCategories: () -> Unit,
    onConvertCoinsToCash: () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    val convertibleRupees = loyaltyCoins / 10
    val tierProgress = (loyaltyCoins.coerceAtMost(500) / 500f)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 2. Cashback Earned
        WalletHubSectionCard(
            badgeNumber = "2",
            title = "Cashback Earned",
            subtitle = "Lifetime earnings from ₹500+ eligible orders & scratched rewards",
            icon = Icons.Filled.CardGiftcard
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = formatInr(lifetimeCashbackInr),
                        style = TabularPriceStyle.copy(fontSize = 26.sp),
                        color = SlickoEmerald,
                        modifier = Modifier.testTag("wallet_lifetime_cashback_value")
                    )
                    Text(
                        text = "Total ₹ Cashback Credited",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SemanticStatusPill("100% Spendable", PillTone.EMERALD)
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ext.emeraldBg,
                border = BorderStroke(1.dp, SlickoEmerald.copy(alpha = 0.30f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onShopEligibleCategories() }
                    .testTag("wallet_cashback_shop_cta")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Shop ₹500 → Get ₹100 Cashback",
                            style = TabularNumericStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold),
                            color = ext.emeraldFg
                        )
                        Text(
                            text = "Active on Men's, Women's & Kids' Clothing",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.emeraldFg.copy(alpha = 0.85f)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "Shop",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ext.emeraldFg
                        )
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(15.dp))
                    }
                }
            }
        }

        // 3. Customer Rewards (10 Coins = ₹1)
        WalletHubSectionCard(
            badgeNumber = "3",
            title = "Customer Rewards",
            subtitle = "Loyalty Coins tracker • 10 Coins = ₹1 instant Wallet Cash",
            icon = Icons.Filled.Stars
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "$loyaltyCoins Loyalty Coins",
                        style = TabularPriceStyle.copy(fontSize = 22.sp),
                        color = SlickoEmerald,
                        modifier = Modifier.testTag("wallet_loyalty_coins_value")
                    )
                    Text(
                        text = "Redeemable value: ${formatInr(convertibleRupees)} (10 Coins = ₹1)",
                        style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SemanticStatusPill("Gold Tier", PillTone.AMBER)
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(
                    progress = { tierProgress },
                    color = SlickoEmerald,
                    trackColor = ext.emeraldBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Text(
                    text = "${loyaltyCoins.coerceAtMost(500)} / 500 coins toward Platinum 2x Cashback Tier",
                    style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = onConvertCoinsToCash,
                enabled = convertibleRupees > 0,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SlickoEmerald, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("wallet_convert_coins_button")
            ) {
                Text(
                    text = if (convertibleRupees > 0) "Convert to ${formatInr(convertibleRupees)} Wallet Cash"
                    else "Earn 10+ Coins to Convert",
                    style = TabularNumericStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

// 4. COLLECTED OFFERS & VOUCHERS
@Composable
fun CollectedVouchersSection(
    appliedCoupon: String?,
    collectedCodes: Set<String>,
    onApplyVoucher: (String) -> Unit,
    onFeedback: (String) -> Unit
) {
    val ext = SlickoThemeTokens.extended
    val clipboard = LocalClipboardManager.current
    var copiedCode by remember { mutableStateOf<String?>(null) }

    WalletHubSectionCard(
        badgeNumber = "4",
        title = "Collected Offers & Vouchers",
        subtitle = "Copy promo codes or tap Collect & Apply directly to your Cart",
        icon = Icons.Filled.LocalOffer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SmartWalletData.collectedVouchers.chunked(2).forEach { rowOffers ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowOffers.forEach { voucher ->
                        val isApplied = appliedCoupon == voucher.code
                        val isCopied = copiedCode == voucher.code
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isApplied) ext.emeraldBg else MaterialTheme.colorScheme.background,
                            border = BorderStroke(
                                width = if (isApplied) 1.5.dp else 1.dp,
                                color = if (isApplied) SlickoEmerald else ext.border
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("wallet_voucher_${voucher.code}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SemanticStatusPill(voucher.categoryBadge, PillTone.AMBER)
                                Text(
                                    text = voucher.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = voucher.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                // Code Copy Chip
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, ext.border),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            clipboard.setText(AnnotatedString(voucher.code))
                                            copiedCode = voucher.code
                                            onFeedback("Copied promo code ${voucher.code}")
                                        }
                                        .testTag("wallet_copy_${voucher.code}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = voucher.code,
                                            style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.ExtraBold),
                                            color = SlickoEmerald
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", tint = SlickoEmerald, modifier = Modifier.size(12.dp))
                                            Text(
                                                text = if (isCopied) "Copied ✓" else "Copy",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = SlickoEmerald
                                            )
                                        }
                                    }
                                }

                                // Collect & Apply Toggle Button
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isApplied) SlickoEmerald else SlickoEspresso,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onApplyVoucher(voucher.code) }
                                        .testTag("wallet_apply_${voucher.code}")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 7.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = when {
                                                isApplied -> "Applied ✓"
                                                collectedCodes.contains(voucher.code) -> "Apply Now"
                                                else -> "Collect & Apply"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 5. INTERACTIVE SCRATCH CARDS HUB
@Composable
fun ScratchCardsHubSection(
    revealedIds: Set<String>,
    onRevealCard: (id: String, rewardInr: Int, title: String) -> Unit
) {
    WalletHubSectionCard(
        badgeNumber = "5",
        title = "Interactive Scratch Cards",
        subtitle = "Rub the metallic emerald-and-gold foil past 42% (or tap Reveal) to credit ₹50–₹100",
        icon = Icons.Filled.AutoAwesome
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(SmartWalletData.scratchCards, key = { it.id }) { offer ->
                InteractiveScratchCard(
                    offer = offer,
                    isRevealed = revealedIds.contains(offer.id),
                    onRevealed = { onRevealCard(offer.id, offer.rewardInr, offer.title) },
                    modifier = Modifier.width(232.dp)
                )
            }
        }
    }
}

// 6. SLICKO PAY LATER & 7. UPI PAYMENTS QUICK HUB
@Composable
fun PayLaterAndUpiHubSection(
    uiState: SlickoUiState,
    onTogglePayLater: (Boolean) -> Unit,
    onUpiFeedback: (String) -> Unit,
    onGoToCheckout: () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    var showQrCode by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 6. SLICKO Pay Later (₹5,000 Limit • 0% Interest • 30 Days)
        WalletHubSectionCard(
            badgeNumber = "6",
            title = "SLICKO Pay Later",
            subtitle = "0% Interest • 30 Days for Christmas & Royal Wedding shopping",
            icon = Icons.Filled.Schedule
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.emeraldBg,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Approved Limit", style = MaterialTheme.typography.labelSmall, color = ext.emeraldFg)
                        Text(
                            text = formatInr(uiState.payLaterLimitInr),
                            style = TabularPriceStyle.copy(fontSize = 20.sp),
                            color = ext.emeraldFg
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Current Due", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = formatInr(uiState.payLaterDueInr),
                            style = TabularPriceStyle.copy(fontSize = 20.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "1-Tap Pay Later at Checkout",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Next bill generates 1 Jan 2027 • Repay via UPI or Wallet by 5 Jan",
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

        // 7. UPI Payments Quick Hub
        WalletHubSectionCard(
            badgeNumber = "7",
            title = "UPI Payments Quick Hub",
            subtitle = "Zero-fee instant UPI launchers, QR scan & direct checkout",
            icon = Icons.Filled.QrCode2
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SmartWalletData.upiQuickApps.forEach { (app, tag) ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, ext.border),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onUpiFeedback("$app ready for instant zero-fee UPI payment") }
                            .testTag("wallet_upi_app_${app.lowercase().replace(" ", "_")}")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(app, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold))
                            Text(tag, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = SlickoEmerald)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.emeraldBg,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showQrCode = !showQrCode }
                        .testTag("wallet_toggle_qr_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.QrCode2, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (showQrCode) "Hide QR" else "UPI QR Ready",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ext.emeraldFg
                        )
                    }
                }
                SlickoEspressoButton(
                    text = "Go to Checkout",
                    onClick = onGoToCheckout,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("wallet_go_checkout_button")
                )
            }

            AnimatedVisibility(visible = showQrCode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Canvas(modifier = Modifier.size(68.dp)) {
                        val cells = 9
                        val cellSize = size.width / cells
                        for (r in 0 until cells) {
                            for (c in 0 until cells) {
                                val finder = (r < 3 && c < 3) || (r < 3 && c >= cells - 3) || (r >= cells - 3 && c < 3)
                                if (finder || ((r * 7 + c * 13) % 3 == 0)) {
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
                        Text("NPCI Verified Slicko QR", style = MaterialTheme.typography.titleSmall, color = Color(0xFF111827))
                        Text("Merchant VPA: slicko.pay@okhdfcbank", style = MaterialTheme.typography.labelSmall, color = Color(0xFF4B5563))
                        Text("Scan with G Pay, PhonePe, Paytm or BHIM", style = MaterialTheme.typography.labelSmall, color = SlickoEmerald)
                    }
                }
            }
        }
    }
}
