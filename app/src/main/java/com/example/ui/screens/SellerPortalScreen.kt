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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.SlickoCatalogData
import com.example.data.marketplace.SellerDispatchOrder
import com.example.data.marketplace.SellerPortalListing
import com.example.data.marketplace.SellerSettlementStatement
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoAssuredBadge
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.theme.RatingGold
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle
import com.example.viewmodel.SlickoUiState

private enum class SellerTab(val label: String) {
    ONBOARDING("Onboarding"),
    LISTINGS("Listings & Ads"),
    ORDERS("Orders & AWB"),
    PAYOUTS("₹ Payouts")
}

@Composable
fun SellerPortalScreen(
    uiState: SlickoUiState,
    onUpdateOnboarding: (businessName: String, gstin: String, pickupAddress: String) -> Unit,
    onAddListing: (title: String, category: String, priceInr: Int, stockQty: Int, isSponsored: Boolean) -> Unit,
    onToggleSponsored: (String) -> Unit,
    onRestockListing: (String, Int) -> Unit,
    onAdvanceOrderStage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    var activeTab by remember { mutableStateOf(SellerTab.LISTINGS) }

    val totalGrossSales = remember(uiState.sellerSettlements) {
        uiState.sellerSettlements.sumOf { it.grossSalesInr }
    }
    val totalNetPayout = remember(uiState.sellerSettlements) {
        uiState.sellerSettlements.sumOf { it.netPayoutInr }
    }
    val activeSponsoredCount = remember(uiState.sellerListings) {
        uiState.sellerListings.count { it.isSponsored }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("seller_portal_back_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Slicko Seller Hub",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        Icons.Filled.Verified,
                                        contentDescription = "Verified seller",
                                        tint = SlickoEmerald,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = "${uiState.sellerBusinessName} • GSTIN ${uiState.sellerGstin}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        SemanticStatusPill("Assured Seller", PillTone.EMERALD)
                        Spacer(modifier = Modifier.size(8.dp))
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(SellerTab.entries) { tab ->
                            val selected = activeTab == tab
                            FilterChip(
                                selected = selected,
                                onClick = { activeTab = tab },
                                label = { Text(tab.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                shape = RoundedCornerShape(999.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    containerColor = MaterialTheme.colorScheme.background
                                ),
                                modifier = Modifier.testTag("seller_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                    HorizontalDivider(color = ext.border)
                }
            }
        },
        modifier = modifier.testTag("seller_portal_screen")
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Seller Summary KPI Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SellerMetricTile(
                        label = "Active SKUs",
                        value = "${uiState.sellerListings.size}",
                        hint = "$activeSponsoredCount Sponsored",
                        modifier = Modifier.weight(1f)
                    )
                    SellerMetricTile(
                        label = "Gross Sales",
                        value = formatInr(totalGrossSales),
                        hint = "Cycle GMV",
                        modifier = Modifier.weight(1f)
                    )
                    SellerMetricTile(
                        label = "Net Payout",
                        value = formatInr(totalNetPayout),
                        hint = "Post GST/TCS",
                        highlight = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            when (activeTab) {
                SellerTab.ONBOARDING -> {
                    item {
                        SellerOnboardingCard(
                            initialBusinessName = uiState.sellerBusinessName,
                            initialGstin = uiState.sellerGstin,
                            initialPickupAddress = uiState.sellerPickupAddress,
                            onSave = onUpdateOnboarding
                        )
                    }
                }

                SellerTab.LISTINGS -> {
                    item {
                        QuickAddListingCard(onAddListing = onAddListing)
                    }
                    item {
                        Text(
                            text = "Your Marketplace Listings (${uiState.sellerListings.size})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    items(uiState.sellerListings, key = { it.id }) { listing ->
                        SellerListingCard(
                            listing = listing,
                            onToggleSponsored = { onToggleSponsored(listing.id) },
                            onRestock = { delta -> onRestockListing(listing.id, delta) }
                        )
                    }
                }

                SellerTab.ORDERS -> {
                    item {
                        Text(
                            text = "AWB Dispatch Queue (${uiState.sellerDispatchOrders.size})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    items(uiState.sellerDispatchOrders, key = { it.orderNumber }) { dispatchOrder ->
                        SellerDispatchOrderCard(
                            order = dispatchOrder,
                            onAdvanceStage = { onAdvanceOrderStage(dispatchOrder.orderNumber) }
                        )
                    }
                }

                SellerTab.PAYOUTS -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ext.emeraldBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Settlement Formula: Gross ₹ − Category Commission − 18% GST on Commission − 1% GST TCS − 1% Income Tax TDS = Net Bank Payout.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.emeraldFg,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    items(uiState.sellerSettlements, key = { it.statementId }) { stmt ->
                        SellerSettlementCard(statement = stmt)
                    }
                }
            }
        }
    }
}

@Composable
private fun SellerMetricTile(
    label: String,
    value: String,
    hint: String,
    highlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlight) ext.emeraldBg else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, if (highlight) ext.emeraldFg.copy(alpha = 0.35f) else ext.border),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = value,
                style = TabularNumericStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
                color = if (highlight) ext.emeraldFg else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(hint, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun SellerOnboardingCard(
    initialBusinessName: String,
    initialGstin: String,
    initialPickupAddress: String,
    onSave: (String, String, String) -> Unit
) {
    val ext = SlickoThemeTokens.extended
    var businessName by remember(initialBusinessName) { mutableStateOf(initialBusinessName) }
    var gstin by remember(initialGstin) { mutableStateOf(initialGstin) }
    var pickupAddress by remember(initialPickupAddress) { mutableStateOf(initialPickupAddress) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text("GSTIN & Bengaluru Pickup Onboarding", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Verified KYC unlocks Slicko Assured & 60-Min Express Dispatch",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = businessName,
                onValueChange = { businessName = it },
                label = { Text("Registered Business Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = gstin,
                onValueChange = { gstin = it.uppercase().take(15) },
                label = { Text("15-Digit GSTIN") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = pickupAddress,
                onValueChange = { pickupAddress = it },
                label = { Text("Bengaluru Warehouse / Pickup Hub Address") },
                modifier = Modifier.fillMaxWidth()
            )

            SlickoEspressoButton(
                text = "Save & Verify Seller Profile",
                onClick = { onSave(businessName, gstin, pickupAddress) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_seller_onboarding_button")
            )
        }
    }
}

@Composable
private fun QuickAddListingCard(
    onAddListing: (title: String, category: String, priceInr: Int, stockQty: Int, isSponsored: Boolean) -> Unit
) {
    val ext = SlickoThemeTokens.extended
    val categories = remember { SlickoCatalogData.categoryCards.map { it.name }.take(8) }
    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(categories.firstOrNull() ?: "Sarees") }
    var priceText by remember { mutableStateOf("2499") }
    var stockText by remember { mutableStateOf("25") }
    var isSponsored by remember { mutableStateOf(false) }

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
            Text("Add New SKU Listing", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Product Title (e.g., Mysore Silk Zari Saree)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("seller_new_listing_title")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 12.sp) },
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Selling Price (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = stockText,
                    onValueChange = { stockText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Stock Qty") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Promote as Sponsored Listing", style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = "CPC bid ₹12 • Pin in top 2 Search slots",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = isSponsored,
                    onCheckedChange = { isSponsored = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
                )
            }

            SlickoEspressoButton(
                text = "Publish SKU to Slicko",
                onClick = {
                    val price = priceText.toIntOrNull() ?: 1499
                    val stock = stockText.toIntOrNull() ?: 10
                    if (title.isNotBlank()) {
                        onAddListing(title, selectedCategory, price, stock, isSponsored)
                        title = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("publish_seller_listing_button")
            )
        }
    }
}

@Composable
private fun SellerListingCard(
    listing: SellerPortalListing,
    onToggleSponsored: () -> Unit,
    onRestock: (Int) -> Unit
) {
    val ext = SlickoThemeTokens.extended
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (listing.isSponsored) RatingGold.copy(alpha = 0.6f) else ext.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("seller_listing_${listing.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = listing.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${listing.skuCode} • ${listing.category}",
                        style = TabularNumericStyle.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = formatInr(listing.sellingPriceInr),
                    style = TabularPriceStyle.copy(fontSize = 15.sp),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (listing.isSlickoAssured) SlickoAssuredBadge()
                if (listing.isSponsored) {
                    SemanticStatusPill("Sponsored • ₹${listing.adBidCpcInr} CPC", PillTone.AMBER)
                }
            }

            HorizontalDivider(color = ext.border)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Stock Stepper
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Stock:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, ext.border),
                        modifier = Modifier
                            .size(30.dp)
                            .clickable { onRestock(-5) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Remove, contentDescription = "Decrease stock", modifier = Modifier.size(16.dp))
                        }
                    }
                    Text(
                        text = "${listing.stockQty}",
                        style = TabularNumericStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, ext.border),
                        modifier = Modifier
                            .size(30.dp)
                            .clickable { onRestock(5) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Add, contentDescription = "Increase stock", modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // Sponsored Ads Toggle
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (listing.isSponsored) ext.amberBg else MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, if (listing.isSponsored) ext.amberFg.copy(alpha = 0.45f) else ext.border),
                    modifier = Modifier
                        .testTag("toggle_sponsored_${listing.id}")
                        .clickable { onToggleSponsored() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Filled.Campaign,
                            contentDescription = null,
                            tint = if (listing.isSponsored) ext.amberFg else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (listing.isSponsored) "Ads Active" else "Boost Ad",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (listing.isSponsored) ext.amberFg else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SellerDispatchOrderCard(
    order: SellerDispatchOrder,
    onAdvanceStage: () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    val isCompleted = order.stage == "Handed to Rider"
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("seller_dispatch_${order.orderNumber}")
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
                Text(
                    text = "#${order.orderNumber} • PIN ${order.customerPin}",
                    style = TabularNumericStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold)
                )
                SemanticStatusPill(
                    text = order.stage,
                    tone = when (order.stage) {
                        "Handed to Rider" -> PillTone.EMERALD
                        "Packed • AWB Ready" -> PillTone.SKY
                        else -> PillTone.AMBER
                    }
                )
            }
            Text(
                text = "${order.itemTitle} ×${order.qty}",
                style = MaterialTheme.typography.titleSmall
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                    Text(
                        text = "AWB: ${order.awbCode}",
                        style = TabularNumericStyle.copy(fontSize = 12.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = formatInr(order.amountInr),
                    style = TabularPriceStyle.copy(fontSize = 14.sp)
                )
            }

            if (!isCompleted) {
                SlickoEspressoButton(
                    text = if (order.stage == "Pending Pack") "Mark Packed & Print AWB" else "Hand Over to Rider",
                    onClick = onAdvanceStage,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("advance_dispatch_${order.orderNumber}")
                )
            } else {
                Surface(shape = RoundedCornerShape(10.dp), color = ext.emeraldBg, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(15.dp))
                        Text(
                            text = "Dispatched to Bengaluru Dark-Store Rider",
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
private fun SellerSettlementCard(statement: SellerSettlementStatement) {
    val ext = SlickoThemeTokens.extended
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(statement.statementId, style = TabularNumericStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold))
                    Text(
                        text = "${statement.periodLabel} • ${statement.categoryGroup}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SemanticStatusPill("Settled", PillTone.EMERALD)
            }
            HorizontalDivider(color = ext.border)
            SettlementLine("Gross Sales", formatInr(statement.grossSalesInr))
            SettlementLine("Marketplace Commission (${statement.commissionPercent}%)", "-${formatInr(statement.commissionInr)}")
            SettlementLine("GST on Commission (18%)", "-${formatInr(statement.gstOnCommissionInr)}")
            SettlementLine("GST TCS (1%)", "-${formatInr(statement.tcsInr)}")
            SettlementLine("Income Tax TDS (1%)", "-${formatInr(statement.tdsInr)}")
            HorizontalDivider(color = ext.border)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Net Bank Payout", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Text(
                    text = formatInr(statement.netPayoutInr),
                    style = TabularPriceStyle.copy(fontSize = 16.sp, fontWeight = FontWeight.ExtraBold),
                    color = ext.emeraldFg
                )
            }
        }
    }
}

@Composable
private fun SettlementLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold))
    }
}
