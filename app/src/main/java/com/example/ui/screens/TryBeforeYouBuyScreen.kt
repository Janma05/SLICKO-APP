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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.fashion.TrialBagSession
import com.example.data.fashion.TrialBagStage
import com.example.data.fashion.TryBeforeYouBuyData
import com.example.data.geo.DeliveryPromiseResult
import com.example.data.model.Product
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.components.SlickoProductImage
import com.example.ui.theme.RatingGold
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoEspresso
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle

@Composable
fun TryBeforeYouBuyScreen(
    session: TrialBagSession,
    deliveryPromise: DeliveryPromiseResult,
    catalog: List<Product>,
    onAddProductToTrialBag: (Product) -> Unit,
    onRemoveFromTrialBag: (String) -> Unit,
    onSelectSlot: (String) -> Unit,
    onBookTrialBag: () -> Unit,
    onAdvanceTrialStage: () -> Unit,
    onToggleKeepItem: (String, Boolean) -> Unit,
    onCompleteTrialSettlement: () -> Unit,
    onResetTrialBag: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    val settlement = remember(session.items, session.refundableDepositInr) {
        TryBeforeYouBuyData.computeSettlement(session.items, session.refundableDepositInr)
    }
    val eligibleSuggestions = remember(catalog, session.items) {
        val inBag = session.items.map { it.productSlug }.toSet()
        TryBeforeYouBuyData.eligibleProducts(catalog).filterNot { it.slug in inBag }.take(8)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("trial_bag_back")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Column {
                            Text(
                                text = "Try Before You Buy",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "60-Min Bengaluru Trial Bag • Keep only what fits",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    SemanticStatusPill(
                        text = "${session.items.size}/${TryBeforeYouBuyData.MAX_TRIAL_ITEMS} Items",
                        tone = PillTone.EMERALD
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }
        },
        modifier = modifier.testTag("try_before_you_buy_screen")
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Bengaluru Trial Promise Banner
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = BorderStroke(1.dp, SlickoEmerald.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF0A4733), SlickoEmerald, SlickoEspresso)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = RatingGold
                                ) {
                                    Text(
                                        text = "₹199 REFUNDABLE DEPOSIT",
                                        color = Color(0xFF291D0A),
                                        style = TabularNumericStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.ExtraBold),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.White.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = if (deliveryPromise.isExpress60MinEligible) {
                                            "⚡ ${deliveryPromise.etaMinutes} Min Hub"
                                        } else {
                                            "Same-Day Slot"
                                        },
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Try up to 3 Outfits or Sneakers at Home",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                            Text(
                                text = "Fulfilled from ${deliveryPromise.nearestHub.name} (${deliveryPromise.pinCode}). Rider waits 15 minutes at your doorstep — pay only for what you keep!",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                            LinearProgressIndicator(
                                progress = { session.items.size.toFloat() / TryBeforeYouBuyData.MAX_TRIAL_ITEMS.toFloat() },
                                color = RatingGold,
                                trackColor = Color.White.copy(alpha = 0.22f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                        }
                    }
                }
            }

            // Stage Status Tracker Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("trial_stage_card")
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
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = when (session.stage) {
                                        TrialBagStage.DOORSTEP_TRIAL -> Icons.Filled.Timer
                                        TrialBagStage.SETTLED -> Icons.Filled.CheckCircle
                                        else -> Icons.Filled.LocalShipping
                                    },
                                    contentDescription = null,
                                    tint = SlickoEmerald
                                )
                                Column {
                                    Text(
                                        text = session.stage.label,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = session.stage.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (session.stage == TrialBagStage.DOORSTEP_TRIAL) {
                                SemanticStatusPill("${session.trialMinutesRemaining}m left", PillTone.AMBER)
                            }
                        }

                        if (session.stage == TrialBagStage.PACKING || session.stage == TrialBagStage.EN_ROUTE_60_MIN) {
                            OutlinedButton(
                                onClick = onAdvanceTrialStage,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("trial_advance_stage_button")
                            ) {
                                Text(
                                    if (session.stage == TrialBagStage.PACKING) {
                                        "Simulate Rider Dispatch (${session.riderName})"
                                    } else {
                                        "Simulate Rider Arrived • Start 15-Min Trial"
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Slot Selector (in DRAFT stage)
            if (session.stage == TrialBagStage.DRAFT) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Choose Trial Delivery Slot",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(TryBeforeYouBuyData.availableSlots) { slot ->
                                val selected = session.slotLabel == slot
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) SlickoEmerald else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, if (selected) SlickoEmerald else ext.border),
                                    modifier = Modifier.clickable { onSelectSlot(slot) }
                                ) {
                                    Text(
                                        text = slot,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Items in Trial Bag
            item {
                Text(
                    text = "Your Trial Bag (${session.items.size}/${TryBeforeYouBuyData.MAX_TRIAL_ITEMS})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            if (session.items.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Checkroom, contentDescription = null, tint = SlickoEmerald, modifier = Modifier.size(30.dp))
                            Text("Your Trial Bag is empty", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(
                                text = "Add up to 3 apparel or footwear pieces below to try at home before paying.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(session.items, key = { it.productSlug }) { item ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (session.stage == TrialBagStage.DOORSTEP_TRIAL && !item.kept) ext.roseFg.copy(alpha = 0.45f) else ext.border
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("trial_item_${item.productSlug}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { onOpenProduct(item.productSlug) }
                            ) {
                                SlickoProductImage(
                                    imageUrl = item.imageUrl,
                                    fallbackDrawableRes = item.drawableRes,
                                    contentDescription = item.title,
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(item.brand.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(item.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("Size ${item.selectedSize} • ${item.selectedColor}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(formatInr(item.priceInr), style = TabularPriceStyle.copy(fontSize = 14.sp))
                                }
                                if (session.stage == TrialBagStage.DRAFT) {
                                    IconButton(onClick = { onRemoveFromTrialBag(item.productSlug) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove from trial bag", tint = ext.roseFg)
                                    }
                                }
                            }

                            if (session.stage == TrialBagStage.DOORSTEP_TRIAL) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (item.kept) SlickoEmerald else MaterialTheme.colorScheme.background,
                                        border = BorderStroke(1.dp, if (item.kept) SlickoEmerald else ext.border),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("trial_keep_${item.productSlug}")
                                            .clickable { onToggleKeepItem(item.productSlug, true) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(vertical = 9.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = if (item.kept) Color.White else SlickoEmerald,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Keep Item",
                                                color = if (item.kept) Color.White else MaterialTheme.colorScheme.onSurface,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (!item.kept) ext.roseBg else MaterialTheme.colorScheme.background,
                                        border = BorderStroke(1.dp, if (!item.kept) ext.roseFg else ext.border),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("trial_return_${item.productSlug}")
                                            .clickable { onToggleKeepItem(item.productSlug, false) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(vertical = 9.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Filled.Replay,
                                                contentDescription = null,
                                                tint = ext.roseFg,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Return to Rider",
                                                color = if (!item.kept) ext.roseFg else MaterialTheme.colorScheme.onSurface,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Settlement Breakdown & Primary Action
            if (session.items.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, SlickoEmerald.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("trial_settlement_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (session.stage == TrialBagStage.DRAFT) "Booking Summary" else "Live Doorstep Settlement",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            SummaryLine("Items Kept (${settlement.keptCount})", formatInr(settlement.keptSubtotalInr))
                            SummaryLine("Returned to Rider", "${settlement.returnedCount} items (₹0 fee)")
                            SummaryLine("Refundable Trial Deposit", formatInr(settlement.refundableDepositInr))
                            if (settlement.walletRefundInr > 0) {
                                SummaryLine(
                                    "Instant Smart Wallet Refund",
                                    "+${formatInr(settlement.walletRefundInr)}",
                                    highlightColor = SlickoEmerald
                                )
                            }
                            HorizontalDivider(color = ext.border)
                            SummaryLine(
                                label = if (session.stage == TrialBagStage.DRAFT) "Payable Now (Refundable)" else "Net Payable Now",
                                value = formatInr(
                                    if (session.stage == TrialBagStage.DRAFT) session.refundableDepositInr else settlement.netPayableNowInr
                                ),
                                bold = true
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            when (session.stage) {
                                TrialBagStage.DRAFT -> {
                                    SlickoEspressoButton(
                                        text = "Book 60-Min Trial Bag • ${formatInr(session.refundableDepositInr)} Deposit",
                                        onClick = onBookTrialBag,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("book_trial_bag_button")
                                    )
                                }

                                TrialBagStage.DOORSTEP_TRIAL -> {
                                    SlickoEspressoButton(
                                        text = if (settlement.keptCount > 0) {
                                            "Confirm & Pay ${formatInr(settlement.netPayableNowInr)} for ${settlement.keptCount} Kept"
                                        } else {
                                            "Return All & Refund ₹199 to Smart Wallet"
                                        },
                                        onClick = onCompleteTrialSettlement,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("complete_trial_settlement_button")
                                    )
                                }

                                TrialBagStage.SETTLED -> {
                                    OutlinedButton(
                                        onClick = onResetTrialBag,
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Start a New Bengaluru Trial Bag")
                                    }
                                }

                                else -> Unit
                            }
                        }
                    }
                }
            }

            // Quick-Add Eligible Apparel & Footwear
            if (session.stage == TrialBagStage.DRAFT && session.items.size < TryBeforeYouBuyData.MAX_TRIAL_ITEMS) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Eligible for 60-Min Home Trial",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(eligibleSuggestions, key = { it.slug }) { product ->
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, ext.border),
                                    modifier = Modifier.width(160.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        SlickoProductImage(
                                            imageUrl = product.imageUrl,
                                            fallbackDrawableRes = product.primaryDrawable,
                                            contentDescription = product.title,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(106.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { onOpenProduct(product.slug) }
                                        )
                                        Text(
                                            text = product.brand.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = product.title,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(formatInr(product.priceInr), style = TabularPriceStyle.copy(fontSize = 13.sp))
                                        OutlinedButton(
                                            onClick = { onAddProductToTrialBag(product) },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("trial_quick_add_${product.slug}")
                                        ) {
                                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Add to Bag", style = MaterialTheme.typography.labelSmall)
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

@Composable
private fun SummaryLine(
    label: String,
    value: String,
    bold: Boolean = false,
    highlightColor: Color? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = TabularNumericStyle.copy(
                fontSize = if (bold) 16.sp else 13.sp,
                fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold
            ),
            color = highlightColor ?: MaterialTheme.colorScheme.onSurface
        )
    }
}
