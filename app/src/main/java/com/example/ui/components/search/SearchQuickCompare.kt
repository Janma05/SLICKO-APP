package com.example.ui.components.search

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Product
import com.example.data.model.StockStatus
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.components.SlickoGlassSurface
import com.example.ui.components.toPillTone
import com.example.ui.theme.AntiqueGoldLuminous
import com.example.ui.theme.RatingGold
import com.example.ui.theme.RoyalGarnet
import com.example.ui.theme.SlickoEspresso
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickViewProductSheet(
    product: Product,
    deliveryBadge: String,
    onAddToCart: (size: String, color: String) -> Unit,
    onOpenFullDetails: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    val haptics = LocalHapticFeedback.current
    var selectedSize by remember(product.slug) { mutableStateOf(product.sizes.firstOrNull() ?: "Standard") }
    var selectedColor by remember(product.slug) { mutableStateOf(product.colors.firstOrNull()?.name ?: "Default") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ext.glassSurfaceStrong
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = product.primaryDrawable),
                    contentDescription = product.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SemanticStatusPill("QUICK VIEW", PillTone.EMERALD)
                        SemanticStatusPill(deliveryBadge, PillTone.SKY)
                    }
                    Text(
                        text = product.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(formatInr(product.priceInr), style = TabularPriceStyle.copy(fontSize = 19.sp))
                        if (product.discountPercent > 0) {
                            Text(
                                text = "${product.discountPercent}% OFF",
                                color = ext.emeraldFg,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select Size", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    product.sizes.forEach { size ->
                        val chosen = size == selectedSize
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, if (chosen) MaterialTheme.colorScheme.primary else ext.border),
                            modifier = Modifier.clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedSize = size
                            }
                        ) {
                            Text(
                                text = size,
                                color = if (chosen) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            if (product.colors.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Color: $selectedColor", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        product.colors.forEach { color ->
                            val chosen = color.name == selectedColor
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = if (chosen) 2.5.dp else 1.dp,
                                        color = if (chosen) MaterialTheme.colorScheme.primary else ext.border,
                                        shape = CircleShape
                                    )
                                    .padding(3.dp)
                                    .clickable { selectedColor = color.name },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(color.composeColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (chosen) {
                                        Icon(
                                            Icons.Filled.Check,
                                            contentDescription = "Selected ${color.name}",
                                            tint = if (color.colorHex > 0xFFCCCCCC) Color(0xFF1C1917) else Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        onDismiss()
                        onOpenFullDetails()
                    },
                    modifier = Modifier.testTag("quick_view_full_details")
                ) {
                    Text("Full Details")
                }
                val available = product.stockStatus != StockStatus.OUT_OF_STOCK
                SlickoEspressoButton(
                    text = if (available) "Add to Cart • ${formatInr(product.priceInr)}" else "Out of Stock",
                    enabled = available,
                    onClick = {
                        onAddToCart(selectedSize, selectedColor)
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_view_add_button")
                )
            }
        }
    }
}

@Composable
fun CompareTrayBar(
    comparedProducts: List<Product>,
    onOpenCompare: () -> Unit,
    onClearCompare: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    AnimatedVisibility(
        visible = comparedProducts.isNotEmpty(),
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it }),
        modifier = modifier
    ) {
        SlickoGlassSurface(
            shape = RoundedCornerShape(20.dp),
            strong = true,
            accentTint = if (ext.isDark) Color(0xE0241219) else Color(0xED52111F),
            elevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .border(1.dp, AntiqueGoldLuminous.copy(alpha = 0.50f), RoundedCornerShape(20.dp))
                .testTag("compare_tray_bar")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    comparedProducts.forEach { prod ->
                        Image(
                            painter = painterResource(id = prod.primaryDrawable),
                            contentDescription = prod.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, AntiqueGoldLuminous.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                        )
                    }
                    Column {
                        Text(
                            text = "Compare (${comparedProducts.size}/4)",
                            color = Color(0xFFFDF8F5),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Specs, sellers & ₹ savings",
                            color = Color(0xFFFDF8F5).copy(alpha = 0.76f),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Button(
                        onClick = onOpenCompare,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AntiqueGoldLuminous,
                            contentColor = Color(0xFF1C0C11)
                        ),
                        modifier = Modifier.testTag("open_compare_sheet_button")
                    ) {
                        Icon(Icons.Filled.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Compare →", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                    IconButton(onClick = onClearCompare, modifier = Modifier.testTag("clear_compare_button")) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear compare tray", tint = Color(0xFFFDF8F5))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompareProductsSheet(
    products: List<Product>,
    deliveryBadge: String,
    onRemove: (String) -> Unit,
    onAddToCart: (Product) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ext.glassSurfaceStrong
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Compare Items (${products.size}/3)", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "Side-by-side price, ratings, stock & specifications",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                products.forEach { product ->
                    val savedAmount = (product.mrpInr - product.priceInr).coerceAtLeast(0)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, ext.border),
                        modifier = Modifier.width(180.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Image(
                                    painter = painterResource(id = product.primaryDrawable),
                                    contentDescription = product.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(106.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(28.dp)
                                ) {
                                    IconButton(onClick = { onRemove(product.slug) }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Remove from compare", modifier = Modifier.size(14.dp))
                                    }
                                }
                            }

                            Text(product.brand.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(product.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, minLines = 2, overflow = TextOverflow.Ellipsis)

                            HorizontalDivider(color = ext.border)

                            CompareMetricRow("Price", formatInr(product.priceInr), isBold = true)
                            CompareMetricRow("You Save", "${formatInr(savedAmount)} (${product.discountPercent}%)", highlight = true)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Rating", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = RatingGold, modifier = Modifier.size(13.dp))
                                    Text("${product.rating}", style = TabularNumericStyle.copy(fontSize = 12.sp))
                                }
                            }
                            CompareMetricRow("Delivery", deliveryBadge)
                            SemanticStatusPill(product.stockStatus.label, product.stockStatus.toPillTone())

                            product.specifications.entries.take(2).forEach { (k, v) ->
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(k, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(v, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }

                            val available = product.stockStatus != StockStatus.OUT_OF_STOCK
                            Button(
                                onClick = { onAddToCart(product) },
                                enabled = available,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ext.ctaEspresso,
                                    contentColor = ext.onCtaEspresso
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (available) "Add to Cart" else "Sold Out", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompareMetricRow(
    label: String,
    value: String,
    isBold: Boolean = false,
    highlight: Boolean = false
) {
    val ext = SlickoThemeTokens.extended
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value,
            style = TabularNumericStyle.copy(
                fontSize = if (isBold) 14.sp else 11.sp,
                fontWeight = if (isBold || highlight) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (highlight) ext.emeraldFg else MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}
