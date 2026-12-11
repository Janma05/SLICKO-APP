package com.example.ui.components.product

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.geo.GeoPoint
import com.example.data.geo.SlickoGeoEngine
import com.example.data.marketplace.ExchangeCondition
import com.example.data.marketplace.ProductQuestion
import com.example.data.marketplace.QaAuthorRole
import com.example.data.marketplace.SellerListing
import com.example.data.marketplace.ServiceAddOnOption
import com.example.data.marketplace.SlickoMarketplaceData
import com.example.data.model.Product
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoAssuredBadge
import com.example.ui.theme.RatingGold
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle
import kotlin.math.roundToInt

@Composable
fun SellerBuyBoxCard(
    winningOffer: SellerListing,
    allOffers: List<SellerListing>,
    onOpenSellerDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    val otherOffers = remember(allOffers, winningOffer) {
        allOffers.filter { it.seller.id != winningOffer.seller.id }
    }
    val lowestOtherPrice = otherOffers.minOfOrNull { it.sellingPriceInr } ?: winningOffer.sellingPriceInr

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
            .fillMaxWidth()
            .testTag("seller_buy_box_card")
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Storefront,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "Sold by ${winningOffer.seller.businessName}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = RatingGold, modifier = Modifier.size(13.dp))
                                Text(
                                    text = "${winningOffer.seller.ratingAvg}",
                                    style = TabularNumericStyle.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "• ${winningOffer.returnWindowDays}-day returns • ${winningOffer.seller.city}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (winningOffer.isSlickoAssured) {
                    SlickoAssuredBadge(compact = true)
                }
            }

            if (otherOffers.isNotEmpty()) {
                HorizontalDivider(color = ext.border.copy(alpha = 0.7f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("view_more_sellers_button")
                        .clickable { onOpenSellerDrawer() }
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "View ${otherOffers.size} More Sellers starting at ${formatInr(lowestOtherPrice)}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Compare sellers",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerComparisonDrawer(
    productTitle: String,
    offers: List<SellerListing>,
    activeSellerId: String,
    customerPinCode: String,
    customerCoords: GeoPoint?,
    onSelectSeller: (SellerListing) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Compare Sellers (${offers.size})", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "Compare verified sellers for $productTitle • Ranked by price, Slicko Assured QC & Bengaluru hub distance",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            offers.forEach { offer ->
                val isSelected = offer.seller.id == activeSellerId
                val hubPromise = remember(offer.seller.hubPinCode, customerPinCode, customerCoords) {
                    SlickoGeoEngine.resolveDeliveryPromise(customerPinCode, customerCoords)
                }
                val sellerEtaText = if (offer.isSlickoAssured && hubPromise.isExpress60MinEligible) {
                    "⚡ Express ~${hubPromise.etaMinutes} mins • ${offer.seller.hubPinCode}"
                } else {
                    "Standard • Arrives in 2–3 days"
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) ext.emeraldBg else MaterialTheme.colorScheme.background
                    ),
                    border = BorderStroke(
                        if (isSelected) 1.5.dp else 1.dp,
                        if (isSelected) SlickoEmerald else ext.border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("seller_offer_${offer.seller.id}")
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = offer.seller.businessName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    if (offer.isSlickoAssured) {
                                        SlickoAssuredBadge(compact = true)
                                    }
                                }
                                Text(
                                    text = "★ ${offer.seller.ratingAvg} • GSTIN ${offer.seller.gstin.take(6)}•••• • ${offer.stockQty} in stock",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = formatInr(offer.sellingPriceInr),
                                style = TabularPriceStyle.copy(fontSize = 18.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = sellerEtaText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = ext.emeraldFg
                                )
                                Text(
                                    text = "${offer.returnWindowDays}-day return / replacement • Open-Box eligible",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Button(
                                onClick = {
                                    onSelectSeller(offer)
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) SlickoEmerald else ext.ctaEspresso
                                ),
                                modifier = Modifier.testTag("select_seller_${offer.seller.id}")
                            ) {
                                Text(
                                    text = if (isSelected) "Selected ✓" else "Select Seller",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryServiceAddOnsCard(
    product: Product,
    selectedAddOnIds: Set<String>,
    onToggleAddOn: (ServiceAddOnOption) -> Unit,
    exchangeEnabled: Boolean,
    selectedExchangeBrandIndex: Int,
    selectedExchangeCondition: ExchangeCondition,
    onToggleExchange: (Boolean) -> Unit,
    onSelectExchangeBrand: (Int) -> Unit,
    onSelectExchangeCondition: (ExchangeCondition) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    val addOns = remember(product.slug) { SlickoMarketplaceData.getServiceAddOnsForProduct(product) }
    val showExchange = remember(product.slug) { SlickoMarketplaceData.isExchangeEligible(product) }
    if (addOns.isEmpty() && !showExchange) return

    val selectedBrand = SlickoMarketplaceData.exchangeBrands.getOrElse(selectedExchangeBrandIndex) {
        SlickoMarketplaceData.exchangeBrands.first()
    }
    val exchangeValue = if (exchangeEnabled) {
        (selectedBrand.baseValueInr * selectedExchangeCondition.multiplier).roundToInt()
    } else 0

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
            .fillMaxWidth()
            .testTag("category_service_addons_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.WorkspacePremium,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp)
                )
                Column {
                    Text(
                        text = if (showExchange) "Protection & Old-Item Exchange" else "Tailoring & Ethnic Finishing",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = if (showExchange) "Add brand warranty or trade in an old device for instant discount"
                        else "Includes 0.8m matching unstitched blouse piece • Optional boutique finishing",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            addOns.forEach { option ->
                val checked = selectedAddOnIds.contains(option.id)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (checked) ext.emeraldBg else MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, if (checked) SlickoEmerald else ext.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("addon_row_${option.id}")
                        .clickable { onToggleAddOn(option) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { onToggleAddOn(option) },
                            colors = CheckboxDefaults.colors(checkedColor = SlickoEmerald)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = option.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "+${formatInr(option.priceInr)}",
                            style = TabularPriceStyle.copy(fontSize = 14.sp),
                            color = ext.emeraldFg,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }
            }

            if (showExchange) {
                HorizontalDivider(color = ext.border)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (exchangeEnabled) ext.emeraldBg else MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, if (exchangeEnabled) SlickoEmerald else ext.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exchange_widget_toggle")
                        .clickable { onToggleExchange(!exchangeEnabled) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = exchangeEnabled,
                            onCheckedChange = onToggleExchange,
                            colors = CheckboxDefaults.colors(checkedColor = SlickoEmerald)
                        )
                        Icon(
                            imageVector = Icons.Filled.Autorenew,
                            contentDescription = null,
                            tint = ext.emeraldFg,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Exchange Old Watch / Audio Device",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = if (exchangeEnabled) "Instant deduction applied at checkout"
                                else "Save up to ₹1,800 with doorstep trade-in",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (exchangeValue > 0) {
                            Text(
                                text = "-${formatInr(exchangeValue)}",
                                style = TabularPriceStyle.copy(fontSize = 14.sp),
                                color = ext.emeraldFg,
                                modifier = Modifier.padding(end = 6.dp)
                            )
                        }
                    }
                }

                if (exchangeEnabled) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Select Old Device Brand", style = MaterialTheme.typography.labelMedium)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SlickoMarketplaceData.exchangeBrands.forEachIndexed { idx, opt ->
                                FilterChip(
                                    selected = idx == selectedExchangeBrandIndex,
                                    onClick = { onSelectExchangeBrand(idx) },
                                    label = { Text(opt.brand, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SlickoEmerald,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        Text("Condition", style = MaterialTheme.typography.labelMedium)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ExchangeCondition.entries.forEach { cond ->
                                FilterChip(
                                    selected = cond == selectedExchangeCondition,
                                    onClick = { onSelectExchangeCondition(cond) },
                                    label = { Text(cond.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SlickoEmerald,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ext.emeraldBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Instant Exchange Credit: -${formatInr(exchangeValue)} deducted from payable total",
                                    style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                    color = ext.emeraldFg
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
fun ProductQaSection(
    product: Product,
    customQuestions: List<ProductQuestion>,
    upvotedQuestionIds: Set<String>,
    onAskQuestion: (String) -> Unit,
    onUpvoteQuestion: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    var searchQuery by remember(product.slug) { mutableStateOf("") }
    var askInput by remember(product.slug) { mutableStateOf("") }

    val allQuestions = remember(product.slug, customQuestions) {
        customQuestions + SlickoMarketplaceData.getDefaultQuestionsForProduct(product)
    }
    val filteredQuestions = remember(allQuestions, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) allQuestions
        else allQuestions.filter {
            it.questionText.lowercase().contains(q) || it.answerText.lowercase().contains(q)
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_qa_section")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.QuestionAnswer, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
                    Text("Questions & Answers", style = MaterialTheme.typography.titleLarge)
                }
                SemanticStatusPill("${allQuestions.size} Answered", PillTone.SKY)
            }

            // Search existing Q&A
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search Q&A (blouse, size, OTP, warranty...)") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("qa_search_input")
            )

            // Filtered Q&A list
            filteredQuestions.forEachIndexed { idx, qa ->
                val isUpvoted = upvotedQuestionIds.contains(qa.id)
                val upvoteCount = qa.upvotes + if (isUpvoted) 1 else 0
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = "Q: ${qa.questionText}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "A: ${qa.answerText}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (qa.answeredByRole == QaAuthorRole.SELLER) ext.emeraldBg else ext.skyBg
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Verified,
                                        contentDescription = null,
                                        tint = if (qa.answeredByRole == QaAuthorRole.SELLER) ext.emeraldFg else ext.skyFg,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "${qa.answeredByRole.badgeLabel} • ${qa.answeredByName}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                        color = if (qa.answeredByRole == QaAuthorRole.SELLER) ext.emeraldFg else ext.skyFg
                                    )
                                }
                            }
                        }

                        TextButton(
                            onClick = { onUpvoteQuestion(qa.id) },
                            modifier = Modifier.testTag("qa_upvote_${qa.id}")
                        ) {
                            Icon(
                                Icons.Filled.ThumbUp,
                                contentDescription = "Helpful",
                                tint = if (isUpvoted) SlickoEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$upvoteCount",
                                style = TabularNumericStyle.copy(fontSize = 12.sp),
                                color = if (isUpvoted) SlickoEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (idx < filteredQuestions.lastIndex) {
                        HorizontalDivider(color = ext.border.copy(alpha = 0.6f))
                    }
                }
            }

            HorizontalDivider(color = ext.border)

            // Inline Ask a Question input
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = askInput,
                    onValueChange = { askInput = it },
                    placeholder = { Text("Ask the seller or verified buyers...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("qa_ask_input")
                )
                Button(
                    onClick = {
                        if (askInput.isNotBlank()) {
                            onAskQuestion(askInput)
                            askInput = ""
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SlickoEmerald),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("qa_ask_submit_button")
                ) {
                    Text("Ask")
                }
            }
        }
    }
}
