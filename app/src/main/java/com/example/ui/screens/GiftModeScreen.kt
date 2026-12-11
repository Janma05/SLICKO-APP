package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.fashion.GiftBudget
import com.example.data.fashion.GiftOccasion
import com.example.data.fashion.GiftOptions
import com.example.data.fashion.GiftRecipient
import com.example.data.fashion.SlickoFashionData
import com.example.data.model.Product
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoProductImage
import com.example.ui.theme.RatingGold
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoEspresso
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularPriceStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GiftModeScreen(
    products: List<Product>,
    giftOptions: GiftOptions,
    onToggleGiftWrap: (Boolean) -> Unit,
    onOpenProduct: (String) -> Unit,
    onAddToCart: (Product) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    var recipient by remember { mutableStateOf(GiftRecipient.PARTNER) }
    var occasion by remember { mutableStateOf(GiftOccasion.CHRISTMAS) }
    var budget by remember { mutableStateOf<GiftBudget?>(null) }

    val curatedGifts = remember(products, recipient, occasion, budget) {
        SlickoFashionData.filterGiftProducts(products, recipient, occasion, budget)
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("gift_mode_back")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Column {
                            Text("Slicko Gift Mode", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Text(
                                text = "Curated Indian & Festive Gifting Concierge",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    SemanticStatusPill("Wrap +₹49", PillTone.AMBER)
                    Spacer(modifier = Modifier.size(8.dp))
                }
            }
        },
        modifier = modifier.testTag("gift_mode_screen")
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Festive Gift Mode Hero Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(SlickoEmerald, Color(0xFF0A4733), SlickoEspresso)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = RatingGold, modifier = Modifier.size(20.dp))
                            Text(
                                text = "EMERALD & GOLD GIFT CONCIERGE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 0.8.sp),
                                color = RatingGold
                            )
                        }
                        Text(
                            text = "Find thoughtful gifts in 3 taps",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "Includes optional festive gift wrapping (+₹49), custom 180-char greeting card, and price-hidden packing slip.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.86f)
                        )
                    }
                }
            }

            // Quick Toggle for Festive Gift Wrap
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (giftOptions.isGift) ext.emeraldBg else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (giftOptions.isGift) SlickoEmerald else ext.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Pre-enable Gift Wrap (+₹49) in Cart", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(
                                text = "Hide ₹ prices on invoice & add emerald ribbon box",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = giftOptions.isGift,
                            onCheckedChange = onToggleGiftWrap,
                            colors = SwitchDefaults.colors(checkedTrackColor = SlickoEmerald),
                            modifier = Modifier.testTag("gift_mode_wrap_toggle")
                        )
                    }
                }
            }

            // Filter Card: Recipient + Occasion + Budget
            item {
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
                        Text("1. Who are you gifting?", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            GiftRecipient.entries.forEach { r ->
                                FilterChip(
                                    selected = recipient == r,
                                    onClick = { recipient = r },
                                    label = { Text(r.label) },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SlickoEmerald,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("gift_recipient_${r.name.lowercase()}")
                                )
                            }
                        }

                        HorizontalDivider(color = ext.border)

                        Text("2. Select Occasion", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            GiftOccasion.entries.forEach { o ->
                                FilterChip(
                                    selected = occasion == o,
                                    onClick = { occasion = o },
                                    label = { Text(o.label) },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SlickoEspresso,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("gift_occasion_${o.name.lowercase()}")
                                )
                            }
                        }

                        HorizontalDivider(color = ext.border)

                        Text("3. Budget Range (₹)", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = budget == null,
                                onClick = { budget = null },
                                label = { Text("All Budgets") },
                                shape = RoundedCornerShape(999.dp)
                            )
                            GiftBudget.entries.forEach { b ->
                                FilterChip(
                                    selected = budget == b,
                                    onClick = { budget = if (budget == b) null else b },
                                    label = { Text(b.label) },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SlickoEmerald,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("gift_budget_${b.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${curatedGifts.size} Curated Gifts for ${recipient.label}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    SemanticStatusPill(occasion.label, PillTone.EMERALD)
                }
            }

            items(curatedGifts, key = { it.slug }) { product ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gift_item_${product.slug}")
                        .clickable { onOpenProduct(product.slug) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SlickoProductImage(
                            imageUrl = product.imageUrl,
                            fallbackDrawableRes = product.primaryDrawable,
                            contentDescription = product.title,
                            modifier = Modifier
                                .size(82.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = product.brand.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = product.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = formatInr(product.priceInr),
                                    style = TabularPriceStyle.copy(fontSize = 15.sp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (product.isCashbackEligibleCategory) {
                                    SemanticStatusPill("₹100 Cashback", PillTone.EMERALD)
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SlickoEspresso,
                            modifier = Modifier
                                .testTag("gift_add_${product.slug}")
                                .clickable { onAddToCart(product) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = RatingGold, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "Add",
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
