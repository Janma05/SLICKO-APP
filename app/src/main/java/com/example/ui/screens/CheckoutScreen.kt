package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import coil.compose.AsyncImage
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Address
import com.example.data.model.DeliverySpeed
import com.example.data.model.PaymentMethodType
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.components.SlickoGlassFloatingBar
import com.example.ui.components.SlickoIcons
import com.example.ui.components.cart.BankOfferMaximizerSheet
import com.example.ui.components.checkout.SlideToPayButton
import com.example.ui.components.checkout.SplitBillSheet
import com.example.ui.components.checkout.UpiAppLauncherGrid
import com.example.ui.components.checkout.UpiAutoPayAndSplitCard
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle
import com.example.viewmodel.SlickoUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    uiState: SlickoUiState,
    onBack: () -> Unit,
    onSelectAddress: (String) -> Unit,
    onAddAddress: (
        label: String,
        fullName: String,
        street: String,
        locality: String,
        pinCode: String,
        phone: String,
        landmark: String,
        gateInstructions: String,
        preferredSlot: String
    ) -> Unit,
    onSelectDeliverySpeed: (DeliverySpeed) -> Unit,
    onSelectPaymentMethod: (PaymentMethodType) -> Unit,
    onToggleRedeemSlickoCash: (Boolean) -> Unit = {},
    onTogglePayLater: (Boolean) -> Unit = {},
    onToggleUpiAutoPay: (Boolean) -> Unit = {},
    onSelectBankOffer: (String?) -> Unit = {},
    onUpiIdChange: (String) -> Unit,
    onVerifyUpi: () -> Unit,
    onUpiDeepLinkFeedback: (String) -> Unit,
    onPayNow: (paymentLabel: String) -> Unit,
    onApplyAutoBestOffers: () -> Unit = {},
    onUpdateGiftOptions: (isGift: Boolean?, message: String?, hidePrices: Boolean?) -> Unit = { _, _, _ -> }
) {
    val ext = SlickoThemeTokens.extended
    val pricing = remember(
        uiState.cartItems,
        uiState.buyNowItem,
        uiState.appliedCoupon,
        uiState.selectedBankOfferId,
        uiState.deliverySpeed,
        uiState.selectedPaymentMethod,
        uiState.redeemSlickoCash,
        uiState.slickoCashBalanceInr,
        uiState.giftOptions
    ) {
        uiState.calculatePriceBreakdown(includePaymentCodFee = true, useBuyNowIfActive = true)
    }

    var showAddressSheet by remember { mutableStateOf(false) }
    var showSplitBillSheet by remember { mutableStateOf(false) }
    var showBankMaximizerSheet by remember { mutableStateOf(false) }
    var selectedUpiApp by remember { mutableStateOf("G Pay") }
    var cardNumber by remember { mutableStateOf("") }
    var cardExpiry by remember { mutableStateOf("") }
    var cardCvv by remember { mutableStateOf("") }
    var selectedBank by remember { mutableStateOf("HDFC Bank") }
    var selectedWallet by remember { mutableStateOf("Paytm") }
    var selectedEmiMonths by remember { mutableIntStateOf(3) }

    // Idempotent Payment Guard & Recoverable Retry State (zero double-charge risk)
    val checkoutIdempotencyKey = remember(
        uiState.activeCheckoutItems.size,
        pricing.grandTotalInr,
        uiState.selectedPaymentMethod
    ) {
        val hash = (pricing.grandTotalInr * 31 + uiState.activeCheckoutItems.size * 17 + uiState.selectedPaymentMethod.ordinal)
            .let { if (it < 0) -it else it } % 9000 + 1000
        "SLK-IDEM-$hash"
    }
    var lastSubmittedKey by remember { mutableStateOf<String?>(null) }
    var paymentRetryError by remember { mutableStateOf<String?>(null) }
    var slideResetCounter by remember { mutableIntStateOf(0) }

    val paymentSummaryLabel = when (uiState.selectedPaymentMethod) {
        PaymentMethodType.UPI -> "$selectedUpiApp UPI • ${uiState.upiId.ifBlank { uiState.userProfile.defaultUpiHandle }}"
        PaymentMethodType.PAY_LATER -> "Slicko Pay Later (0% • 15 Days)"
        PaymentMethodType.CARD -> "Card •••• ${cardNumber.takeLast(4).ifBlank { "4821" }}"
        PaymentMethodType.NET_BANKING -> "Net Banking • $selectedBank"
        PaymentMethodType.WALLETS -> "$selectedWallet Wallet"
        PaymentMethodType.COD -> "Cash on Delivery (+₹40)"
        PaymentMethodType.EMI -> "EMI • $selectedEmiMonths Months"
    }

    fun executeIdempotentPayment() {
        if (uiState.isPlacingOrder || lastSubmittedKey == checkoutIdempotencyKey) return
        if (uiState.selectedPaymentMethod == PaymentMethodType.CARD && cardNumber.isNotBlank() && cardNumber.filter { it.isDigit() }.length < 12) {
            paymentRetryError = "Card number looks incomplete. Fix card digits or retry safely with UPI — your card was not charged."
            slideResetCounter++
            return
        }
        paymentRetryError = null
        lastSubmittedKey = checkoutIdempotencyKey
        onPayNow("$paymentSummaryLabel • #$checkoutIdempotencyKey")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header + Stepper (Frosted Glass)
        Surface(color = ext.glassSurfaceStrong) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("checkout_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text("Checkout & Payment", style = MaterialTheme.typography.headlineMedium)
                }
                Box(modifier = Modifier.padding(horizontal = 6.dp)) {
                    CheckoutProgressStrip(activeStep = 3)
                }
            }
        }
        HorizontalDivider(color = ext.border)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 0. Express Buy Now Direct Item Banner (Preserves existing Cart untouched)
            val directBuyItem = uiState.buyNowItem
            if (directBuyItem != null) {
                val directProduct = uiState.productBySlug(directBuyItem.productSlug)
                if (directProduct != null) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_buy_now_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                val img = directProduct.colors
                                    .firstOrNull { it.name.equals(directBuyItem.selectedColor, true) }
                                    ?.imageUrl ?: directProduct.imageUrl ?: directProduct.primaryDrawable
                                AsyncImage(
                                    model = img,
                                    placeholder = painterResource(id = directProduct.primaryDrawable),
                                    error = painterResource(id = directProduct.primaryDrawable),
                                    contentDescription = directProduct.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    SemanticStatusPill("Express Buy Now • Cart Untouched", PillTone.SKY)
                                    Text(
                                        text = directProduct.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "${directBuyItem.selectedSize} • ${directBuyItem.selectedColor} • Qty ${directBuyItem.quantity}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = formatInr(directProduct.unitPriceForColor(directBuyItem.selectedColor) * directBuyItem.quantity),
                                    style = TabularPriceStyle.copy(fontSize = 15.sp),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // 0b. Category-Only ₹100 Smart Wallet Cashback Eligibility Tracker
            item {
                CategoryCashbackProgressCard(
                    eligibleSubtotalInr = pricing.eligibleCashbackSubtotalInr,
                    isUnlocked = pricing.isEligibleFor100Cashback,
                    remainingInr = pricing.remainingFor100CashbackInr,
                    hasIneligibleItems = pricing.hasIneligibleItems
                )
            }

            // 0c. Compact Delivery Location & Serviceability Mini-Map Card (Cart & Buy Now)
            item {
                val promise = uiState.deliveryPromise
                val addr = uiState.selectedAddress
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_geo_serviceability_card")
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
                            Text(
                                text = "Pinned Delivery & Serviceability",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            SemanticStatusPill(
                                text = if (promise.isExpress60MinEligible) "⚡ ~${promise.etaMinutes}m Express" else "Standard ETA",
                                tone = if (promise.isExpress60MinEligible) PillTone.EMERALD else PillTone.AMBER
                            )
                        }

                        com.example.ui.components.maps.SlickoInteractiveMap(
                            mode = com.example.ui.components.maps.SlickoMapMode.PIN_PICKER,
                            height = 128.dp,
                            customerCoords = promise.customerCoords,
                            hub = promise.nearestHub,
                            topLeftBadge = "${promise.nearestHub.name} • ${promise.distanceKm} km",
                            topRightBadge = if (promise.isCodAvailable) "COD Ready" else "Prepaid",
                            interactive = false
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${addr.label} • ${uiState.pinnedAreaName} (${uiState.selectedPinCode})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                                )
                                Text(
                                    text = uiState.pinnedLandmark.ifBlank { addr.street },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            SemanticStatusPill(
                                text = if (pricing.isEligibleFor100Cashback) "₹100 CB Active" else "₹500→₹100 CB",
                                tone = if (pricing.isEligibleFor100Cashback) PillTone.EMERALD else PillTone.SKY
                            )
                        }
                    }
                }
            }

            // 0d. Auto-Best-Offer Checkout Stacker Engine
            item {
                val hasActiveStack = pricing.couponDiscountInr > 0 || pricing.bankDiscountInr > 0
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, if (hasActiveStack) MaterialTheme.colorScheme.primary else ext.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_auto_best_offer_stacker")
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Auto-Best-Offer Stacker",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Combines SLICKO10 / SCENT45 + Bank Offer + ₹100 Cashback + Smart Wallet",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = onApplyAutoBestOffers,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("apply_best_offer_stack_button")
                            ) {
                                Text(
                                    text = if (hasActiveStack) "Re-Optimize" else "Apply Best",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }

                        HorizontalDivider(color = ext.border.copy(alpha = 0.7f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("1. Best Coupon", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = if (pricing.couponDiscountInr > 0) "${pricing.couponCode} (-${formatInr(pricing.couponDiscountInr)})" else "Tap Apply Best",
                                style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                color = if (pricing.couponDiscountInr > 0) ext.emeraldFg else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("2. Partner Bank Offer", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = if (pricing.bankDiscountInr > 0) "HDFC / ICICI (-${formatInr(pricing.bankDiscountInr)})" else "Up to ₹300 off",
                                style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                color = if (pricing.bankDiscountInr > 0) ext.emeraldFg else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("3. Category Cashback", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = if (pricing.isEligibleFor100Cashback) "+₹100 Smart Wallet Credit" else "${formatInr(pricing.remainingFor100CashbackInr)} away",
                                style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                color = if (pricing.isEligibleFor100Cashback) ext.emeraldFg else ext.amberFg
                            )
                        }
                        if (pricing.serviceAddOnsTotalInr > 0 || pricing.exchangeDiscountInr > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("4. Add-Ons / Exchange", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = buildString {
                                        if (pricing.serviceAddOnsTotalInr > 0) append("+${formatInr(pricing.serviceAddOnsTotalInr)} ")
                                        if (pricing.exchangeDiscountInr > 0) append("-${formatInr(pricing.exchangeDiscountInr)} Exch")
                                    }.trim(),
                                    style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                    color = ext.emeraldFg
                                )
                            }
                        }
                        if (pricing.giftWrapFeeInr > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("5. Festive Gift Wrap", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "+${formatInr(pricing.giftWrapFeeInr)} (Prices hidden: ${if (uiState.giftOptions.hidePricesOnSlip) "Yes" else "No"})",
                                    style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                    color = ext.amberFg
                                )
                            }
                        }
                        if (pricing.grandTotalInr >= 3000) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ext.skyBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "No-Cost EMI (3/6/9/12 mo) & Mandatory Open-Box Verification unlocked on this order (>= ₹3,000)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = ext.skyFg,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 0e. Send as a Gift (+₹49) Add-On Card
            item {
                val gift = uiState.giftOptions
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (gift.isGift) ext.amberBg.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        if (gift.isGift) 1.5.dp else 1.dp,
                        if (gift.isGift) ext.amberFg.copy(alpha = 0.45f) else ext.border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_gift_wrap_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onUpdateGiftOptions(!gift.isGift, null, null) },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Checkbox(
                                    checked = gift.isGift,
                                    onCheckedChange = { onUpdateGiftOptions(it, null, null) },
                                    modifier = Modifier.testTag("checkout_gift_wrap_checkbox")
                                )
                                Icon(
                                    imageVector = Icons.Filled.CardGiftcard,
                                    contentDescription = "Send as a Gift",
                                    tint = ext.amberFg,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "Send as a Gift (+₹49)",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "Festive emerald-gold box + printed greeting card",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            SemanticStatusPill(if (gift.isGift) "Added" else "+₹49", PillTone.AMBER)
                        }

                        if (gift.isGift) {
                            OutlinedTextField(
                                value = gift.message,
                                onValueChange = { next -> onUpdateGiftOptions(null, next.take(180), null) },
                                label = { Text("Greeting Card Message (${gift.message.length}/180)") },
                                placeholder = { Text("Happy celebrations! Enjoy your gift.") },
                                maxLines = 3,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("checkout_gift_message_input")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Hide ₹ prices on packing slip",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                                )
                                Switch(
                                    checked = gift.hidePricesOnSlip,
                                    onCheckedChange = { onUpdateGiftOptions(null, null, it) },
                                    colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.testTag("checkout_hide_prices_switch")
                                )
                            }
                        }
                    }
                }
            }

            // 1. Delivery Address Card
            item {
                val addr = uiState.selectedAddress
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.border)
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
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text("Delivery Address", style = MaterialTheme.typography.titleMedium)
                                SemanticStatusPill(addr.label, PillTone.EMERALD)
                            }
                            TextButton(
                                onClick = { showAddressSheet = true },
                                modifier = Modifier.testTag("change_address_button")
                            ) {
                                Text("Change")
                            }
                        }
                        Text(addr.fullName, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${addr.street}, ${addr.locality}\n${addr.city}, ${addr.state} - ${addr.pinCode}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = addr.phone,
                            style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (addr.landmark.isNotBlank() || addr.gateInstructions.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, ext.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    if (addr.landmark.isNotBlank()) {
                                        Text(
                                            text = "Landmark: ${addr.landmark}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    if (addr.gateInstructions.isNotBlank()) {
                                        Text(
                                            text = "Gate Note: ${addr.gateInstructions}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.emeraldFg
                                        )
                                    }
                                    Text(
                                        text = "Preferred Slot: ${addr.preferredSlot}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Delivery Speed Selector
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.border)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Delivery Speed", style = MaterialTheme.typography.titleMedium)
                        }

                        DeliverySpeed.entries.forEach { speed ->
                            val selected = uiState.deliverySpeed == speed
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                else MaterialTheme.colorScheme.background,
                                border = BorderStroke(
                                    if (selected) 1.5.dp else 1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else ext.border
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectDeliverySpeed(speed) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(
                                            selected = selected,
                                            onClick = { onSelectDeliverySpeed(speed) }
                                        )
                                        Column {
                                            Text(speed.title, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                text = speed.eta,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (speed.feeInr == 0) "Free" else formatInr(speed.feeInr),
                                        style = TabularNumericStyle.copy(fontSize = 14.sp),
                                        color = if (speed.feeInr == 0) ext.emeraldFg else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2b. Redeem Slicko Cash Wallet Card
            if (uiState.slickoCashBalanceInr > 0) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            if (uiState.redeemSlickoCash) 1.5.dp else 1.dp,
                            if (uiState.redeemSlickoCash) MaterialTheme.colorScheme.primary else ext.border
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("Apply Smart Wallet Balance", style = MaterialTheme.typography.titleMedium)
                                        if (uiState.redeemSlickoCash && pricing.slickoCashUsedInr > 0) {
                                            SemanticStatusPill("-${formatInr(pricing.slickoCashUsedInr)}", PillTone.EMERALD)
                                        }
                                    }
                                    Text(
                                        text = "Smart Wallet balance: ${formatInr(uiState.slickoCashBalanceInr)} • Instant deduction",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = uiState.redeemSlickoCash,
                                onCheckedChange = onToggleRedeemSlickoCash,
                                colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.testTag("redeem_slicko_cash_switch")
                            )
                        }
                    }
                }
            }

            // 2c. Bank Offer Maximizer + UPI AutoPay Mandate & Split Bill with Friends
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_bank_maximizer_row")
                            .clickable { showBankMaximizerSheet = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(SlickoIcons.Bank, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text("Bank & Card Offer Maximizer", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text(
                                        text = if (pricing.bankDiscountInr > 0) "Saving ${formatInr(pricing.bankDiscountInr)} instant discount"
                                        else "Tap to maximize instant card/UPI discount",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (pricing.bankDiscountInr > 0) ext.emeraldFg else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            SemanticStatusPill(
                                if (pricing.bankDiscountInr > 0) "Applied ✓" else "Compare",
                                if (pricing.bankDiscountInr > 0) PillTone.EMERALD else PillTone.SKY
                            )
                        }
                    }

                    UpiAutoPayAndSplitCard(
                        upiAutoPayEnabled = uiState.upiAutoPayEnabled,
                        totalInr = pricing.grandTotalInr,
                        onToggleAutoPay = onToggleUpiAutoPay,
                        onOpenSplitBill = { showSplitBillSheet = true }
                    )
                }
            }

            // 3. Indian Payment Rails Accordion
            item {
                Text(
                    text = "Payment Method",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PaymentMethodType.entries.forEach { method ->
                        val expanded = uiState.selectedPaymentMethod == method
                        PaymentAccordionItem(
                            method = method,
                            icon = paymentIcon(method),
                            expanded = expanded,
                            onSelect = { onSelectPaymentMethod(method) }
                        ) {
                            when (method) {
                                PaymentMethodType.UPI -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        UpiAppLauncherGrid(
                                            selectedApp = selectedUpiApp,
                                            amountInr = pricing.grandTotalInr,
                                            onSelectApp = { selectedUpiApp = it },
                                            onDeepLinkAttempt = { appName, launched ->
                                                onUpiDeepLinkFeedback(
                                                    if (launched) "Opening $appName UPI..."
                                                    else "$appName selected • Slide below to pay ${formatInr(pricing.grandTotalInr)}"
                                                )
                                            }
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedTextField(
                                                value = uiState.upiId,
                                                onValueChange = onUpiIdChange,
                                                label = { Text("Enter UPI ID") },
                                                singleLine = true,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("upi_id_input")
                                            )
                                            Button(
                                                onClick = onVerifyUpi,
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                                modifier = Modifier
                                                    .height(52.dp)
                                                    .testTag("verify_upi_button")
                                            ) {
                                                Text(if (uiState.isUpiVerified) "Verified" else "Verify")
                                            }
                                        }
                                        if (uiState.isUpiVerified) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(16.dp))
                                                Text(
                                                    text = "Verified UPI Handle • ${uiState.userProfile.name.ifBlank { uiState.userProfile.firstName }}",
                                                    color = ext.emeraldFg,
                                                    style = MaterialTheme.typography.labelMedium
                                                )
                                            }
                                        }
                                        // Scannable QR Preview Card
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.background,
                                            border = BorderStroke(1.dp, ext.border),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                StyledUpiQrPreview(modifier = Modifier.size(64.dp))
                                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                    Text("Scan & Pay via any UPI App", style = MaterialTheme.typography.titleSmall)
                                                    Text(
                                                        text = "Instant confirmation for ${formatInr(pricing.grandTotalInr)} • Zero fee",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                PaymentMethodType.PAY_LATER -> {
                                    val remainingLimit = (uiState.payLaterLimitInr - pricing.grandTotalInr).coerceAtLeast(0)
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = ext.emeraldBg,
                                            border = BorderStroke(1.dp, ext.emeraldFg.copy(alpha = 0.25f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "Pre-Approved Limit: ${formatInr(uiState.payLaterLimitInr)}",
                                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = ext.emeraldFg
                                                    )
                                                    Text(
                                                        text = "0% interest for 15 days • Balance after order: ${formatInr(remainingLimit)}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = ext.emeraldFg.copy(alpha = 0.85f)
                                                    )
                                                }
                                                Switch(
                                                    checked = uiState.payLaterEnabled,
                                                    onCheckedChange = onTogglePayLater,
                                                    colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                                                    modifier = Modifier.testTag("checkout_pay_later_switch")
                                                )
                                            }
                                        }
                                        Text(
                                            text = "Pay seamlessly now and settle your consolidated Slicko Pay Later bill on the 5th via UPI.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                PaymentMethodType.CARD -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            listOf("VISA", "Mastercard", "RuPay").forEach { net ->
                                                SemanticStatusPill(net, PillTone.SKY)
                                            }
                                        }
                                        OutlinedTextField(
                                            value = cardNumber,
                                            onValueChange = { if (it.length <= 19) cardNumber = it },
                                            label = { Text("Card Number") },
                                            placeholder = { Text("4532 •••• •••• 4821") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            OutlinedTextField(
                                                value = cardExpiry,
                                                onValueChange = { if (it.length <= 5) cardExpiry = it },
                                                label = { Text("MM/YY") },
                                                singleLine = true,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedTextField(
                                                value = cardCvv,
                                                onValueChange = { if (it.length <= 3) cardCvv = it },
                                                label = { Text("CVV") },
                                                singleLine = true,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }

                                PaymentMethodType.NET_BANKING -> {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("SBI", "HDFC Bank", "ICICI", "Axis").forEach { bank ->
                                            FilterChip(
                                                selected = selectedBank == bank,
                                                onClick = { selectedBank = bank },
                                                label = { Text(bank) }
                                            )
                                        }
                                    }
                                }

                                PaymentMethodType.WALLETS -> {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("Paytm", "Amazon Pay").forEach { w ->
                                            FilterChip(
                                                selected = selectedWallet == w,
                                                onClick = { selectedWallet = w },
                                                label = { Text(w) }
                                            )
                                        }
                                    }
                                }

                                PaymentMethodType.COD -> {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = ext.amberBg,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Pay via Cash or UPI QR at your doorstep. A ₹40 handling fee has been added to your total.",
                                            color = ext.amberFg,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }

                                PaymentMethodType.EMI -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(3, 6, 9, 12).forEach { months ->
                                            val perMonth = (pricing.grandTotalInr / months).coerceAtLeast(1)
                                            val chosen = selectedEmiMonths == months
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (chosen) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                                else MaterialTheme.colorScheme.background,
                                                border = BorderStroke(1.dp, if (chosen) MaterialTheme.colorScheme.primary else ext.border),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { selectedEmiMonths = months }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(12.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "$months Months ${if (months <= 6) "• No-Cost EMI" else "• 14% p.a."}",
                                                        style = MaterialTheme.typography.titleSmall
                                                    )
                                                    Text(
                                                        text = "${formatInr(perMonth)}/mo",
                                                        style = TabularPriceStyle.copy(fontSize = 14.sp),
                                                        color = MaterialTheme.colorScheme.primary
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
        }

        // Sticky Footer with Idempotent Payment Retry Banner + Tactile Slide-to-Pay Bar + SSL/PCI DSS badge (Frosted Glass)
        SlickoGlassFloatingBar(
            topCornerRadius = 20.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimatedVisibility(visible = paymentRetryError != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ext.roseBg,
                        border = BorderStroke(1.dp, ext.roseFg.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_idempotent_retry_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = paymentRetryError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = ext.roseFg
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        lastSubmittedKey = null
                                        paymentRetryError = null
                                        executeIdempotentPayment()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ext.ctaEspresso,
                                        contentColor = ext.onCtaEspresso
                                    ),
                                    modifier = Modifier.testTag("checkout_safe_retry_button")
                                ) {
                                    Text("Retry Safely", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                }
                                TextButton(
                                    onClick = {
                                        paymentRetryError = null
                                        lastSubmittedKey = null
                                        onSelectPaymentMethod(PaymentMethodType.UPI)
                                    },
                                    modifier = Modifier.testTag("checkout_retry_switch_upi_button")
                                ) {
                                    Text("Switch to UPI", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }
                }

                SlideToPayButton(
                    amountInr = pricing.grandTotalInr,
                    isProcessing = uiState.isPlacingOrder,
                    enabled = uiState.activeCheckoutItems.isNotEmpty() && lastSubmittedKey != checkoutIdempotencyKey,
                    resetTrigger = slideResetCounter,
                    onSlideConfirmed = { executeIdempotentPayment() }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = ext.emeraldFg,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "256-bit SSL • Idempotent Guard #$checkoutIdempotencyKey",
                        style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showAddressSheet) {
        AddressSelectorSheet(
            addresses = uiState.addresses,
            selectedId = uiState.selectedAddressId,
            defaultRecipientName = uiState.userProfile.name,
            defaultPhone = uiState.userProfile.phone,
            onSelect = {
                onSelectAddress(it)
                showAddressSheet = false
            },
            onAddNew = { label, name, street, locality, pin, phone, landmark, gateNote, slot ->
                onAddAddress(label, name, street, locality, pin, phone, landmark, gateNote, slot)
                showAddressSheet = false
            },
            onDismiss = { showAddressSheet = false }
        )
    }

    if (showSplitBillSheet) {
        SplitBillSheet(
            totalInr = pricing.grandTotalInr,
            currentUserFirstName = uiState.userProfile.firstName,
            onDismiss = { showSplitBillSheet = false }
        )
    }

    if (showBankMaximizerSheet) {
        BankOfferMaximizerSheet(
            subtotalInr = pricing.subtotalInr,
            selectedBankOfferId = uiState.selectedBankOfferId,
            onSelectBankOffer = onSelectBankOffer,
            onDismiss = { showBankMaximizerSheet = false }
        )
    }
}

@Composable
private fun PaymentAccordionItem(
    method: PaymentMethodType,
    icon: ImageVector,
    expanded: Boolean,
    onSelect: () -> Unit,
    content: @Composable () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (expanded) 1.5.dp else 1.dp,
            color = if (expanded) MaterialTheme.colorScheme.primary else ext.border
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("payment_method_${method.name.lowercase()}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect() }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RadioButton(selected = expanded, onClick = onSelect)
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Text(method.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = method.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                ) {
                    HorizontalDivider(color = ext.border, modifier = Modifier.padding(bottom = 12.dp))
                    content()
                }
            }
        }
    }
}

@Composable
private fun StyledUpiQrPreview(modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.onSurface
    val emerald = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(10.dp))
            .padding(6.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cells = 7
            val step = size.width / cells
            val pattern = listOf(
                1, 1, 1, 0, 1, 1, 1,
                1, 0, 1, 1, 1, 0, 1,
                1, 1, 1, 0, 1, 1, 1,
                0, 1, 0, 2, 0, 1, 0,
                1, 1, 1, 1, 0, 1, 1,
                1, 0, 1, 0, 1, 0, 1,
                1, 1, 1, 0, 1, 1, 0
            )
            pattern.forEachIndexed { i, v ->
                if (v > 0) {
                    val col = i % cells
                    val row = i / cells
                    drawRect(
                        color = if (v == 2) emerald else primary,
                        topLeft = Offset(col * step, row * step),
                        size = Size(step * 0.85f, step * 0.85f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddressSelectorSheet(
    addresses: List<Address>,
    selectedId: String,
    defaultRecipientName: String = "",
    defaultPhone: String = "",
    onSelect: (String) -> Unit,
    onAddNew: (
        label: String,
        fullName: String,
        street: String,
        locality: String,
        pinCode: String,
        phone: String,
        landmark: String,
        gateInstructions: String,
        preferredSlot: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var addingNew by remember { mutableStateOf(false) }
    var label by remember { mutableStateOf("Home") }
    var name by remember { mutableStateOf(defaultRecipientName.ifBlank { addresses.firstOrNull()?.fullName.orEmpty() }) }
    var street by remember { mutableStateOf("") }
    var locality by remember { mutableStateOf("Indiranagar") }
    var pin by remember { mutableStateOf("560038") }
    var phone by remember { mutableStateOf(defaultPhone.ifBlank { addresses.firstOrNull()?.phone.orEmpty() }) }
    var landmark by remember { mutableStateOf("") }
    var gateInstructions by remember { mutableStateOf("") }
    val slotOptions = listOf("Morning (9 AM – 12 PM)", "Afternoon (12 PM – 5 PM)", "Evening (5 PM – 8 PM)")
    var preferredSlot by remember { mutableStateOf(slotOptions.last()) }
    val ext = SlickoThemeTokens.extended

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (addingNew) "Add New Address" else "Saved Addresses",
                    style = MaterialTheme.typography.headlineMedium
                )
                TextButton(onClick = { addingNew = !addingNew }) {
                    Text(if (addingNew) "Back to Saved" else "+ Add New")
                }
            }

            if (!addingNew) {
                addresses.forEach { addr ->
                    val selected = addr.id == selectedId
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.background,
                        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else ext.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(addr.id) }
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(addr.fullName, style = MaterialTheme.typography.titleSmall)
                                SemanticStatusPill(addr.label, PillTone.EMERALD)
                            }
                            Text(
                                text = "${addr.street}, ${addr.locality}, ${addr.city} - ${addr.pinCode}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (addr.landmark.isNotBlank()) {
                                Text(
                                    text = "Landmark: ${addr.landmark}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (addr.gateInstructions.isNotBlank()) {
                                Text(
                                    text = "Gate: ${addr.gateInstructions}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.emeraldFg
                                )
                            }
                        }
                    }
                }
            } else {
                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Label (Home / Work)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = street, onValueChange = { street = it }, label = { Text("House / Flat / Street") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = locality, onValueChange = { locality = it }, label = { Text("Locality") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = pin, onValueChange = { if (it.length <= 6) pin = it }, label = { Text("PIN Code") }, modifier = Modifier.weight(0.7f), singleLine = true)
                }
                OutlinedTextField(value = landmark, onValueChange = { landmark = it }, label = { Text("Landmark (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = gateInstructions, onValueChange = { gateInstructions = it }, label = { Text("Gate / Guard Instructions") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    slotOptions.forEach { slot ->
                        FilterChip(
                            selected = preferredSlot == slot,
                            onClick = { preferredSlot = slot },
                            label = { Text(slot, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
                SlickoEspressoButton(
                    text = "Save & Deliver Here",
                    enabled = street.isNotBlank() && pin.length == 6,
                    onClick = { onAddNew(label, name, street, locality, pin, phone, landmark, gateInstructions, preferredSlot) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private fun paymentIcon(method: PaymentMethodType): ImageVector = when (method) {
    PaymentMethodType.UPI -> Icons.Filled.QrCode2
    PaymentMethodType.PAY_LATER -> Icons.Filled.Schedule
    PaymentMethodType.CARD -> Icons.Filled.CreditCard
    PaymentMethodType.NET_BANKING -> SlickoIcons.Bank
    PaymentMethodType.WALLETS -> Icons.Filled.AccountBalanceWallet
    PaymentMethodType.COD -> Icons.Filled.Payments
    PaymentMethodType.EMI -> Icons.Filled.CalendarMonth
}
