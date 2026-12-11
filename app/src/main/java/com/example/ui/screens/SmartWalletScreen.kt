package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.SmartWalletData
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SlickoIcons
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.components.wallet.CashbackAndRewardsSection
import com.example.ui.components.wallet.CollectedVouchersSection
import com.example.ui.components.wallet.PayLaterAndUpiHubSection
import com.example.ui.components.wallet.ScratchCardsHubSection
import com.example.ui.components.wallet.WalletHeroBalanceCard
import com.example.ui.components.wallet.WalletHubSectionCard
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle
import com.example.viewmodel.SlickoUiState
import kotlin.math.abs

@Composable
fun SmartWalletScreen(
    uiState: SlickoUiState,
    onBack: () -> Unit,
    onTopUpWallet: (amountInr: Int, viaLabel: String) -> Unit,
    onConvertCoinsAtTenToOne: () -> Unit,
    onApplyCoupon: (String) -> Unit,
    onRevealScratchCard: (cardId: String, rewardInr: Int, label: String) -> Unit,
    onTogglePayLater: (Boolean) -> Unit,
    onVerifyAndLinkUpiId: (String) -> Boolean,
    onSetDefaultUpiId: (String) -> Unit,
    onRemoveLinkedUpiId: (String) -> Unit,
    onTogglePinLock: (Boolean) -> Unit,
    onToggleCashbackShield: (Boolean) -> Unit,
    onSelectBankOffer: (String?) -> Unit,
    onShopEligibleCategories: () -> Unit,
    onGoToCheckout: () -> Unit,
    onFeedback: (String) -> Unit
) {
    val ext = SlickoThemeTokens.extended
    val clipboard = LocalClipboardManager.current
    var newUpiDraft by remember { mutableStateOf("") }
    var upiValidationError by remember { mutableStateOf<String?>(null) }
    var copiedBankPromo by remember { mutableStateOf<String?>(null) }

    val lifetimeCashbackInr = remember(uiState.cashTransactions) {
        uiState.cashTransactions
            .filter { tx ->
                tx.amountDeltaInr > 0 && (
                    tx.title.contains("Cashback", ignoreCase = true) ||
                        tx.title.contains("Scratch", ignoreCase = true) ||
                        tx.title.contains("Reward", ignoreCase = true)
                    )
            }
            .sumOf { it.amountDeltaInr }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        // Header Bar
        Surface(color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("smart_wallet_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        Text("Slicko Smart Wallet", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = "10-Feature Hub • Scratch Cards, Pay Later & UPI",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                SemanticStatusPill(formatInr(uiState.slickoCashBalanceInr), PillTone.EMERALD)
            }
        }
        HorizontalDivider(color = ext.border)

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp)
                    .testTag("smart_wallet_screen_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Wallet Balance & Add to Wallet
                item {
                    WalletHeroBalanceCard(
                        balanceInr = uiState.slickoCashBalanceInr,
                        memberName = uiState.userProfile.name,
                        isPrime = uiState.userProfile.isPremiumMember,
                        defaultUpiId = uiState.upiId.ifBlank { uiState.userProfile.defaultUpiHandle },
                        onAddMoney = onTopUpWallet
                    )
                }

                // 2. Cashback Earned & 3. Customer Rewards
                item {
                    CashbackAndRewardsSection(
                        lifetimeCashbackInr = lifetimeCashbackInr,
                        loyaltyCoins = uiState.slickoCoins,
                        onShopEligibleCategories = onShopEligibleCategories,
                        onConvertCoinsToCash = onConvertCoinsAtTenToOne
                    )
                }

                // 4. Collected Offers & Vouchers
                item {
                    CollectedVouchersSection(
                        appliedCoupon = uiState.appliedCoupon,
                        collectedCodes = uiState.collectedVoucherCodes,
                        onApplyVoucher = onApplyCoupon,
                        onFeedback = onFeedback
                    )
                }

                // 5. Interactive Scratch Cards (Canvas Foil)
                item {
                    ScratchCardsHubSection(
                        revealedIds = uiState.revealedWalletScratchIds,
                        onRevealCard = onRevealScratchCard
                    )
                }

                // 6. SLICKO Pay Later & 7. UPI Payments Quick Hub
                item {
                    PayLaterAndUpiHubSection(
                        uiState = uiState,
                        onTogglePayLater = onTogglePayLater,
                        onUpiFeedback = onFeedback,
                        onGoToCheckout = onGoToCheckout
                    )
                }

                // 8. UPI ID Setup & Linked Handles
                item {
                    WalletHubSectionCard(
                        badgeNumber = "8",
                        title = "UPI ID Setup & Linked Handles",
                        subtitle = "Verify VPAs (name@okaxis, name@ybl, name@okicici) & manage default handle",
                        icon = Icons.Filled.CheckCircle
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newUpiDraft,
                                onValueChange = {
                                    newUpiDraft = it
                                    upiValidationError = null
                                },
                                label = { Text("Add UPI ID (e.g. name@okaxis)") },
                                singleLine = true,
                                isError = upiValidationError != null,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("wallet_upi_id_input")
                            )
                            SlickoEspressoButton(
                                text = "Verify & Link",
                                onClick = {
                                    val ok = onVerifyAndLinkUpiId(newUpiDraft)
                                    if (ok) {
                                        newUpiDraft = ""
                                        upiValidationError = null
                                    } else {
                                        upiValidationError = "Enter a valid VPA like name@okaxis, name@ybl, or name@okicici"
                                    }
                                },
                                modifier = Modifier.testTag("wallet_verify_upi_button")
                            )
                        }

                        if (upiValidationError != null) {
                            Text(
                                text = upiValidationError!!,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.linkedUpiIds.forEach { handle ->
                                val isDefault = handle.equals(uiState.upiId, ignoreCase = true)
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isDefault) ext.emeraldBg else MaterialTheme.colorScheme.background,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isDefault) SlickoEmerald.copy(alpha = 0.45f) else ext.border
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("wallet_linked_upi_$handle")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = handle,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                            Text(
                                                text = if (isDefault) "Default Checkout VPA • Verified" else "Saved Linked Handle",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isDefault) ext.emeraldFg else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (isDefault) {
                                                SemanticStatusPill("Default", PillTone.EMERALD)
                                            } else {
                                                TextButton(
                                                    onClick = { onSetDefaultUpiId(handle) },
                                                    modifier = Modifier.testTag("wallet_set_default_$handle")
                                                ) {
                                                    Text("Set Default", color = SlickoEmerald, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            if (uiState.linkedUpiIds.size > 1) {
                                                IconButton(
                                                    onClick = { onRemoveLinkedUpiId(handle) },
                                                    modifier = Modifier.testTag("wallet_remove_upi_$handle")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.DeleteOutline,
                                                        contentDescription = "Remove $handle",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(18.dp)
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

                // 9. Secure Payments & Controls
                item {
                    WalletHubSectionCard(
                        badgeNumber = "9",
                        title = "Secure Payments & Controls",
                        subtitle = "256-bit SSL Encryption • RBI & NPCI Compliant Wallet Guard",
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
                                    Text("4-Digit PIN / OTP Lock (> ₹500)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text(
                                        text = "Require PIN or OTP confirmation for wallet spends above ₹500",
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

                        HorizontalDivider(color = ext.border)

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
                                Icon(Icons.Filled.Shield, contentDescription = null, tint = SlickoEmerald, modifier = Modifier.size(18.dp))
                                Column {
                                    Text("Instant Cashback Auto-Credit Shield", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text(
                                        text = "Automatically route ₹100 eligible order rewards to Smart Wallet",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = uiState.cashbackAutoCreditShieldEnabled,
                                onCheckedChange = onToggleCashbackShield,
                                colors = SwitchDefaults.colors(checkedTrackColor = SlickoEmerald),
                                modifier = Modifier.testTag("wallet_cashback_shield_switch")
                            )
                        }
                    }
                }

                // 10. Bank & Card Offers
                item {
                    WalletHubSectionCard(
                        badgeNumber = "10",
                        title = "Bank & Card Offers",
                        subtitle = "HDFC, ICICI & SBI / RuPay Credit on UPI • 6-Mo No-Cost EMI eligible",
                        icon = SlickoIcons.Bank
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SmartWalletData.partnerBankOffers.forEach { offer ->
                                val isCopied = copiedBankPromo == offer.promoCode
                                val isSelected = uiState.selectedBankOfferId == offer.id
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isSelected) ext.emeraldBg else MaterialTheme.colorScheme.background,
                                    border = BorderStroke(
                                        if (isSelected) 1.5.dp else 1.dp,
                                        if (isSelected) SlickoEmerald else ext.border
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("wallet_bank_offer_${offer.id}")
                                        .clickable { onSelectBankOffer(if (isSelected) null else offer.id) }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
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
                                                Text(offer.bankName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold))
                                                SemanticStatusPill(offer.badge, PillTone.AMBER)
                                            }
                                            SemanticStatusPill(offer.emiBadge, PillTone.SKY)
                                        }
                                        Text(
                                            text = offer.headline,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = SlickoEmerald
                                        )
                                        Text(
                                            text = offer.details,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = MaterialTheme.colorScheme.surface,
                                                border = BorderStroke(1.dp, ext.border),
                                                modifier = Modifier
                                                    .clickable {
                                                        clipboard.setText(AnnotatedString(offer.promoCode))
                                                        copiedBankPromo = offer.promoCode
                                                        onFeedback("Copied ${offer.bankName} code ${offer.promoCode}")
                                                    }
                                                    .testTag("wallet_copy_bank_${offer.promoCode}")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = SlickoEmerald, modifier = Modifier.size(13.dp))
                                                    Text(
                                                        text = if (isCopied) "${offer.promoCode} • Copied ✓" else "Code: ${offer.promoCode}",
                                                        style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                                        color = SlickoEmerald
                                                    )
                                                }
                                            }
                                            Text(
                                                text = if (isSelected) "Selected ✓" else "Tap to Apply",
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

                // Itemized Recent Wallet & Cashback Activity Ledger
                item {
                    WalletHubSectionCard(
                        badgeNumber = "Ledger",
                        title = "Recent Wallet & Cashback Activity",
                        subtitle = "${uiState.cashTransactions.size} itemized credits & order debits",
                        icon = Icons.Filled.History
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.cashTransactions.forEachIndexed { index, tx ->
                                if (index > 0) HorizontalDivider(color = ext.border)
                                val isCredit = tx.amountDeltaInr >= 0
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .testTag("wallet_ledger_item_${tx.id}"),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = tx.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                                        )
                                        Text(
                                            text = tx.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = tx.date,
                                            style = TabularNumericStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Medium),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = (if (isCredit) "+" else "-") + formatInr(abs(tx.amountDeltaInr)),
                                        style = TabularPriceStyle.copy(fontSize = 15.sp),
                                        color = if (isCredit) ext.emeraldFg else ext.roseFg
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }
}
