package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.KeyboardArrowDown
import com.example.data.i18n.LocalLiteMode
import com.example.data.model.CartItem
import com.example.data.model.Product
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.components.SlickoGlassFloatingBar
import com.example.ui.components.SlickoIcons
import com.example.ui.components.cart.BankOfferMaximizerSheet
import com.example.ui.components.cart.CartVariantPickerSheet
import com.example.ui.components.cart.CouponBottomSheet
import com.example.ui.components.cart.SavingsProgressBar
import com.example.ui.components.cart.SwipeableCartRow
import com.example.ui.components.cart.WhatsAppCartShareButton
import com.example.ui.components.toPillTone
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle
import com.example.viewmodel.SlickoUiState

@Composable
fun CartScreen(
    uiState: SlickoUiState,
    onUpdateQuantity: (itemId: String, delta: Int) -> Unit,
    onUpdateVariant: (itemId: String, newSize: String, newColor: String) -> Unit = { _, _, _ -> },
    onRemoveItem: (itemId: String) -> Unit,
    onMoveToWishlist: (itemId: String) -> Unit,
    onApplyCoupon: (String) -> Unit,
    onRemoveCoupon: () -> Unit,
    onSelectBankOffer: (String?) -> Unit = {},
    onOpenProduct: (String) -> Unit,
    onProceedToCheckout: () -> Unit,
    onStartShopping: () -> Unit,
    onSaveForLater: (itemId: String) -> Unit = {},
    onMoveSavedToCart: (itemId: String) -> Unit = {},
    onRemoveSavedItem: (itemId: String) -> Unit = {},
    onUpdateGiftOptions: (isGift: Boolean?, message: String?, hidePrices: Boolean?) -> Unit = { _, _, _ -> },
    onShareCartForVotes: () -> Unit = {},
    onQuickAddToCart: (Product) -> Unit = {}
) {
    val ext = SlickoThemeTokens.extended
    val impulseCashbackPicks = remember(uiState.products, uiState.cartItems) {
        val inCartSlugs = uiState.cartItems.map { it.productSlug }.toSet()
        uiState.products
            .filter { it.isCashbackEligibleCategory && it.slug !in inCartSlugs && it.priceInr <= 1499 }
            .sortedBy { it.priceInr }
            .take(4)
    }
    val pricing = remember(
        uiState.cartItems,
        uiState.appliedCoupon,
        uiState.selectedBankOfferId,
        uiState.deliverySpeed,
        uiState.redeemSlickoCash,
        uiState.giftOptions
    ) {
        uiState.calculatePriceBreakdown(includePaymentCodFee = false)
    }
    var couponInput by remember { mutableStateOf("") }
    var showCouponSheet by remember { mutableStateOf(false) }
    var showBankMaximizer by remember { mutableStateOf(false) }
    var editingCartItem by remember { mutableStateOf<CartItem?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header + 4-Step Progress Indicator (Frosted Glass)
        Surface(color = ext.glassSurfaceStrong) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Your Cart", style = MaterialTheme.typography.displayMedium)
                    Text(
                        text = "${uiState.totalCartCount} item${if (uiState.totalCartCount == 1) "" else "s"}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                CheckoutProgressStrip(activeStep = 1)
            }
        }
        HorizontalDivider(color = ext.border)

        if (uiState.cartItems.isEmpty()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingCart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(60.dp)
                        )
                        Text("Your cart is empty", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = "Discover curated footwear, sarees, audio & lifestyle drops ready for express Bengaluru delivery.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        SlickoEspressoButton(
                            text = "Explore Deals",
                            onClick = onStartShopping
                        )
                    }
                }

                if (uiState.savedForLaterItems.isNotEmpty()) {
                    item {
                        SavedForLaterSection(
                            uiState = uiState,
                            onMoveToCart = onMoveSavedToCart,
                            onRemoveSaved = onRemoveSavedItem,
                            onOpenProduct = onOpenProduct
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Gamified Savings & Express Delivery Progress Bar
                item {
                    SavingsProgressBar(pricing = pricing)
                }

                // Category-Only ₹500 -> ₹100 Cashback Progress Tracker + Impulse-Add Chips
                item {
                    CategoryCashbackProgressCard(
                        eligibleSubtotalInr = pricing.eligibleCashbackSubtotalInr,
                        isUnlocked = pricing.isEligibleFor100Cashback,
                        remainingInr = pricing.remainingFor100CashbackInr,
                        hasIneligibleItems = pricing.hasIneligibleItems,
                        impulseAddProducts = impulseCashbackPicks,
                        onImpulseAdd = onQuickAddToCart
                    )
                }

                // Out of stock checkout guard
                if (uiState.hasOutOfStockInCart) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ext.roseBg,
                            border = BorderStroke(1.dp, ext.roseFg.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = ext.roseFg)
                                Text(
                                    text = "Remove out-of-stock items to proceed with checkout.",
                                    color = ext.roseFg,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                                )
                            }
                        }
                    }
                }

                // Swipeable Cart Items (Swipe left for amber Move to Wishlist + rose Remove)
                items(uiState.cartItems, key = { it.id }) { item ->
                    val product = uiState.productBySlug(item.productSlug) ?: return@items
                    SwipeableCartRow(
                        itemId = item.id,
                        onMoveToWishlist = { onMoveToWishlist(item.id) },
                        onRemove = { onRemoveItem(item.id) }
                    ) {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, ext.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                val variantImage = product.colors
                                    .firstOrNull { it.name.equals(item.selectedColor, ignoreCase = true) }
                                    ?.imageUrl ?: product.imageUrl ?: product.primaryDrawable
                                AsyncImage(
                                    model = variantImage,
                                    placeholder = painterResource(id = product.primaryDrawable),
                                    error = painterResource(id = product.primaryDrawable),
                                    contentDescription = product.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(92.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onOpenProduct(product.slug) }
                                )

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = product.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = { onRemoveItem(item.id) },
                                            modifier = Modifier
                                                .size(32.dp)
                                                .testTag("cart_delete_${item.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteOutline,
                                                contentDescription = "Remove item",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.background,
                                        border = BorderStroke(1.dp, ext.border),
                                        modifier = Modifier
                                            .testTag("cart_variant_chip_${item.id}")
                                            .clickable { editingCartItem = item }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "${item.selectedSize} • ${item.selectedColor}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Icon(
                                                imageVector = Icons.Filled.KeyboardArrowDown,
                                                contentDescription = "Change size or color",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        SemanticStatusPill(
                                            text = product.stockStatus.label,
                                            tone = product.stockStatus.toPillTone()
                                        )
                                        if (product.isCashbackEligibleCategory) {
                                            SemanticStatusPill("Eligible ₹100 CB", PillTone.EMERALD)
                                        }
                                    }

                                    if (!item.sellerName.isNullOrBlank()) {
                                        Text(
                                            text = "Seller: ${item.sellerName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    if (item.serviceAddOnLabels.isNotEmpty()) {
                                        Text(
                                            text = "+ ${item.serviceAddOnLabels.joinToString(", ")} (${formatInr(item.serviceAddOnTotalInr)})",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = ext.emeraldFg,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    if (item.exchangeCreditInr > 0) {
                                        Text(
                                            text = "Old-Item Exchange Applied: -${formatInr(item.exchangeCreditInr)}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = ext.emeraldFg
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val effectiveUnit = (item.sellerUnitPriceInr ?: product.unitPriceForColor(item.selectedColor)) + item.serviceAddOnTotalInr
                                        Text(
                                            text = formatInr((effectiveUnit * item.quantity - item.exchangeCreditInr).coerceAtLeast(0)),
                                            style = TabularPriceStyle.copy(fontSize = 17.sp),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.background,
                                            border = BorderStroke(1.dp, ext.border)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(
                                                    onClick = { onUpdateQuantity(item.id, -1) },
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .size(40.dp)
                                                        .testTag("cart_minus_${item.id}")
                                                ) {
                                                    Icon(Icons.Filled.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                                }
                                                Text(
                                                    text = item.quantity.toString(),
                                                    style = TabularNumericStyle.copy(fontSize = 14.sp),
                                                    modifier = Modifier.padding(horizontal = 8.dp)
                                                )
                                                IconButton(
                                                    onClick = { onUpdateQuantity(item.id, +1) },
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .size(40.dp)
                                                        .testTag("cart_plus_${item.id}")
                                                ) {
                                                    Icon(Icons.Filled.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    }

                                    // Inline Save for Later + Remove action row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.background,
                                            border = BorderStroke(1.dp, ext.border),
                                            modifier = Modifier
                                                .testTag("cart_save_for_later_${item.id}")
                                                .clickable { onSaveForLater(item.id) }
                                        ) {
                                            Text(
                                                text = "Save for Later",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.background,
                                            border = BorderStroke(1.dp, ext.border),
                                            modifier = Modifier
                                                .testTag("cart_remove_pill_${item.id}")
                                                .clickable { onRemoveItem(item.id) }
                                        ) {
                                            Text(
                                                text = "Remove",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = ext.roseFg,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // WhatsApp Cart Sync & Family Approval + Bank Offer Maximizer
                item {
                    val shareSummary = buildString {
                        append("Hey! Check my Slicko cart (${uiState.totalCartCount} items, ${formatInr(pricing.grandTotalInr)}):\n")
                        uiState.cartItems.forEach { ci ->
                            val prod = uiState.productBySlug(ci.productSlug)
                            append("• ${prod?.title ?: ci.productSlug} (${ci.selectedSize}, ${ci.selectedColor}) x${ci.quantity}\n")
                        }
                        append("Approve sizes or split UPI here: slicko://cart")
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Interactive WhatsApp Friends' Outfit Poll CTA
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cart_share_for_votes_whatsapp")
                                .clickable { onShareCartForVotes() }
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
                                    Icon(
                                        imageVector = Icons.Filled.HowToVote,
                                        contentDescription = "Share for Votes on WhatsApp",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Column {
                                        Text(
                                            text = "Share for Votes on WhatsApp",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Create a live Love It ❤️ / Skip 👎 poll link for friends",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                SemanticStatusPill("Poll Link", PillTone.EMERALD)
                            }
                        }

                        WhatsAppCartShareButton(
                            itemCount = uiState.totalCartCount,
                            totalInr = pricing.grandTotalInr,
                            cartShareText = shareSummary
                        )

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_bank_maximizer_button")
                                .clickable { showBankMaximizer = true }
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
                                            text = if (pricing.bankDiscountInr > 0) "Saving ${formatInr(pricing.bankDiscountInr)} with selected bank offer"
                                            else "Compare HDFC, ICICI, SBI & RuPay instant savings",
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
                    }
                }

                // Coupon Box + One-Tap Coupon Bottom Sheet Trigger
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
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("open_coupon_sheet_row")
                                    .clickable { showCouponSheet = true },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text("Apply Coupon", style = MaterialTheme.typography.titleMedium)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "6 coupons & bank offers",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Icon(
                                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "View all coupons",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            if (uiState.appliedCoupon != null) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ext.emeraldBg,
                                    modifier = Modifier.fillMaxWidth()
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
                                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(18.dp))
                                            Text(
                                                text = "${uiState.appliedCoupon} applied • -${formatInr(pricing.couponDiscountInr)} OFF",
                                                color = ext.emeraldFg,
                                                style = TabularNumericStyle.copy(fontSize = 13.sp)
                                            )
                                        }
                                        TextButton(onClick = onRemoveCoupon) {
                                            Text("Remove", color = ext.emeraldFg)
                                        }
                                    }
                                }
                            } else {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = couponInput,
                                        onValueChange = { couponInput = it },
                                        placeholder = { Text("Enter SLICKO10") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("coupon_input")
                                    )
                                    Button(
                                        onClick = { onApplyCoupon(couponInput) },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        modifier = Modifier
                                            .height(52.dp)
                                            .testTag("apply_coupon_button")
                                    ) {
                                        Text("Apply")
                                    }
                                }
                                if (uiState.couponError != null) {
                                    Text(
                                        text = uiState.couponError,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = ext.emeraldBg,
                                    modifier = Modifier
                                        .testTag("quick_apply_slicko10")
                                        .clickable { showCouponSheet = true }
                                ) {
                                    Text(
                                        text = "View all coupons (SLICKO10, FIRST200, UPI50) →",
                                        color = ext.emeraldFg,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Send as a Gift (+₹49) Card (Preserves ₹500 -> ₹100 Cashback Calculation)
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
                            .testTag("cart_gift_wrap_card")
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
                                        modifier = Modifier.testTag("cart_gift_wrap_checkbox")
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
                                            text = "Signature emerald & gold festive wrap + printed card",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                SemanticStatusPill("+₹49", PillTone.AMBER)
                            }

                            if (gift.isGift) {
                                OutlinedTextField(
                                    value = gift.message,
                                    onValueChange = { next -> onUpdateGiftOptions(null, next.take(180), null) },
                                    label = { Text("Personalized Greeting Card (${gift.message.length}/180)") },
                                    placeholder = { Text("Wishing you a joyful celebration! — From ${uiState.userProfile.firstName}") },
                                    maxLines = 3,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("cart_gift_message_input")
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Hide ₹ prices on packing slip",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Switch(
                                        checked = gift.hidePricesOnSlip,
                                        onCheckedChange = { onUpdateGiftOptions(null, null, it) },
                                        colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                                        modifier = Modifier.testTag("cart_hide_prices_switch")
                                    )
                                }
                            }
                        }
                    }
                }

                // Order Summary Card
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
                            Text("Order Summary", style = MaterialTheme.typography.titleLarge)
                            PriceRow("Subtotal (MRP)", formatInr(pricing.mrpTotalInr))
                            PriceRow("Product Discount", "-${formatInr(pricing.mrpDiscountInr)}", isHighlight = true)
                            if (pricing.serviceAddOnsTotalInr > 0) {
                                PriceRow("Tailoring / Warranty Add-Ons", "+${formatInr(pricing.serviceAddOnsTotalInr)}")
                            }
                            if (pricing.exchangeDiscountInr > 0) {
                                PriceRow("Old-Item Exchange Credit", "-${formatInr(pricing.exchangeDiscountInr)}", isHighlight = true)
                            }
                            if (pricing.couponDiscountInr > 0) {
                                PriceRow("Coupon (${pricing.couponCode})", "-${formatInr(pricing.couponDiscountInr)}", isHighlight = true)
                            }
                            if (pricing.bankDiscountInr > 0) {
                                PriceRow("Bank Offer Discount", "-${formatInr(pricing.bankDiscountInr)}", isHighlight = true)
                            }
                            if (pricing.giftWrapFeeInr > 0) {
                                PriceRow("Gift Wrap (Emerald & Gold)", "+${formatInr(pricing.giftWrapFeeInr)}")
                            }
                            PriceRow(
                                "Delivery",
                                if (pricing.deliveryFeeInr == 0) "Free" else formatInr(pricing.deliveryFeeInr),
                                isHighlight = pricing.deliveryFeeInr == 0
                            )
                            PriceRow("GST (18%)", formatInr(pricing.gstInr))
                            HorizontalDivider(color = ext.border)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    text = formatInr(pricing.grandTotalInr),
                                    style = TabularPriceStyle.copy(fontSize = 20.sp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (pricing.totalSavingsInr > 0) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ext.emeraldBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "You're saving ${formatInr(pricing.totalSavingsInr)} on this order",
                                        color = ext.emeraldFg,
                                        style = TabularNumericStyle.copy(fontSize = 13.sp),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Saved for Later Section below the active bag
                if (uiState.savedForLaterItems.isNotEmpty()) {
                    item {
                        SavedForLaterSection(
                            uiState = uiState,
                            onMoveToCart = onMoveSavedToCart,
                            onRemoveSaved = onRemoveSavedItem,
                            onOpenProduct = onOpenProduct
                        )
                    }
                }
            }

            // Sticky Proceed to Checkout CTA (Frosted Glass)
            SlickoGlassFloatingBar(
                topCornerRadius = 20.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column {
                        Text(
                            text = "Total Payable",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatInr(pricing.grandTotalInr),
                            style = TabularPriceStyle.copy(fontSize = 19.sp)
                        )
                    }
                    SlickoEspressoButton(
                        text = "Proceed to Checkout",
                        enabled = !uiState.hasOutOfStockInCart,
                        onClick = onProceedToCheckout,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("proceed_to_checkout_button"),
                        trailingIcon = {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    )
                }
            }
        }
    }

    if (showCouponSheet) {
        CouponBottomSheet(
            subtotalInr = pricing.subtotalInr,
            appliedCoupon = uiState.appliedCoupon,
            selectedBankOfferId = uiState.selectedBankOfferId,
            onApplyCoupon = { code ->
                couponInput = code
                onApplyCoupon(code)
            },
            onSelectBankOffer = onSelectBankOffer,
            onDismiss = { showCouponSheet = false }
        )
    }

    if (showBankMaximizer) {
        BankOfferMaximizerSheet(
            subtotalInr = pricing.subtotalInr,
            selectedBankOfferId = uiState.selectedBankOfferId,
            onSelectBankOffer = onSelectBankOffer,
            onDismiss = { showBankMaximizer = false }
        )
    }

    editingCartItem?.let { item ->
        val prod = uiState.productBySlug(item.productSlug)
        if (prod != null) {
            CartVariantPickerSheet(
                product = prod,
                currentSize = item.selectedSize,
                currentColor = item.selectedColor,
                onSaveVariant = { newSize, newColor -> onUpdateVariant(item.id, newSize, newColor) },
                onDismiss = { editingCartItem = null }
            )
        }
    }
}

@Composable
fun CheckoutProgressStrip(activeStep: Int) {
    val steps = listOf("Cart", "Address", "Payment", "Confirm")
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        steps.forEachIndexed { idx, label ->
            val stepNum = idx + 1
            val reached = stepNum <= activeStep
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            if (reached) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stepNum.toString(),
                        color = if (reached) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = TabularNumericStyle.copy(fontSize = 11.sp)
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (stepNum == activeStep) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (idx < steps.lastIndex) {
                Box(
                    modifier = Modifier
                        .width(14.dp)
                        .height(1.5.dp)
                        .background(
                            if (stepNum < activeStep) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                )
            }
        }
    }
}

@Composable
fun CategoryCashbackProgressCard(
    eligibleSubtotalInr: Int,
    isUnlocked: Boolean,
    remainingInr: Int,
    hasIneligibleItems: Boolean,
    modifier: Modifier = Modifier,
    impulseAddProducts: List<Product> = emptyList(),
    onImpulseAdd: ((Product) -> Unit)? = null
) {
    val ext = SlickoThemeTokens.extended
    val isLiteMode = LocalLiteMode.current
    val targetProgress = (eligibleSubtotalInr.toFloat() / 500f).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(
            durationMillis = if (isLiteMode) 0 else 460,
            easing = FastOutSlowInEasing
        ),
        label = "cashbackProgressFill"
    )
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) ext.emeraldBg else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            if (isUnlocked) ext.emeraldFg.copy(alpha = 0.35f) else ext.border
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("category_cashback_progress_card")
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
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CardGiftcard,
                        contentDescription = null,
                        tint = ext.emeraldFg,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isUnlocked) "₹100 Smart Wallet Cashback Unlocked!"
                        else "Add ${formatInr(remainingInr)} in eligible items for ₹100 Cashback",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isUnlocked) ext.emeraldFg else MaterialTheme.colorScheme.onSurface
                    )
                }
                SemanticStatusPill(
                    text = "${formatInr(eligibleSubtotalInr.coerceAtMost(500))} / ₹500",
                    tone = if (isUnlocked) PillTone.EMERALD else PillTone.AMBER
                )
            }
            LinearProgressIndicator(
                progress = { animatedProgress },
                color = ext.emeraldFg,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(999.dp))
            )
            if (!isUnlocked && impulseAddProducts.isNotEmpty() && onImpulseAdd != null) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Quick-add eligible picks to unlock ₹100 Cashback:",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(impulseAddProducts, key = { "impulse_${it.slug}" }) { pick ->
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = ext.emeraldBg,
                                border = BorderStroke(1.dp, ext.emeraldFg.copy(alpha = 0.30f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("cashback_impulse_chip_${pick.slug}")
                                    .clickable { onImpulseAdd(pick) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = "Add ${pick.title}",
                                        tint = ext.emeraldFg,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${pick.brand} • ${formatInr(pick.priceInr)}",
                                        style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                        color = ext.emeraldFg,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Text(
                text = buildString {
                    append("Qualifying categories: Men's, Women's, Kids' Clothing, Footwear, Watches & Perfumes.")
                    if (hasIneligibleItems) append(" Non-eligible items are excluded from the ₹500 threshold.")
                    if (isUnlocked) append(" ₹100 credits to Smart Wallet on order placement.")
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (isUnlocked) ext.emeraldFg.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PriceRow(label: String, value: String, isHighlight: Boolean = false) {
    val ext = SlickoThemeTokens.extended
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value,
            style = TabularNumericStyle.copy(fontSize = 14.sp),
            color = if (isHighlight) ext.emeraldFg else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SavedForLaterSection(
    uiState: SlickoUiState,
    onMoveToCart: (String) -> Unit,
    onRemoveSaved: (String) -> Unit,
    onOpenProduct: (String) -> Unit
) {
    val ext = SlickoThemeTokens.extended
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("saved_for_later_section")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Saved for Later (${uiState.savedForLaterItems.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                SemanticStatusPill("Variants Preserved", PillTone.SKY)
            }

            uiState.savedForLaterItems.forEachIndexed { idx, item ->
                val prod = uiState.productBySlug(item.productSlug) ?: return@forEachIndexed
                if (idx > 0) HorizontalDivider(color = ext.border.copy(alpha = 0.7f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val img = prod.colors
                        .firstOrNull { it.name.equals(item.selectedColor, true) }
                        ?.imageUrl ?: prod.imageUrl ?: prod.primaryDrawable
                    AsyncImage(
                        model = img,
                        placeholder = painterResource(id = prod.primaryDrawable),
                        error = painterResource(id = prod.primaryDrawable),
                        contentDescription = prod.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenProduct(prod.slug) }
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = prod.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${item.selectedSize} • ${item.selectedColor} • ${formatInr(item.sellerUnitPriceInr ?: prod.unitPriceForColor(item.selectedColor))}",
                            style = TabularNumericStyle.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ext.emeraldBg,
                                modifier = Modifier
                                    .testTag("move_saved_to_cart_${item.id}")
                                    .clickable { onMoveToCart(item.id) }
                            ) {
                                Text(
                                    text = "Move to Cart",
                                    color = ext.emeraldFg,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, ext.border),
                                modifier = Modifier
                                    .testTag("remove_saved_${item.id}")
                                    .clickable { onRemoveSaved(item.id) }
                            ) {
                                Text(
                                    text = "Remove",
                                    color = ext.roseFg,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
