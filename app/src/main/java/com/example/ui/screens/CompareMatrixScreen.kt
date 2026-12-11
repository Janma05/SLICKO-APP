package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.geo.GeoPoint
import com.example.data.marketplace.SlickoMarketplaceData
import com.example.data.model.Product
import com.example.data.model.StockStatus
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.theme.RatingGold
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle

@Composable
fun CompareMatrixScreen(
    products: List<Product>,
    deliveryBadge: String,
    pinCode: String,
    pinnedCoords: GeoPoint?,
    onBack: () -> Unit,
    onRemoveProduct: (String) -> Unit,
    onClearAll: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onAddToCart: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    var onlyDifferences by remember { mutableStateOf(false) }
    val horizontalScroll = rememberScrollState()

    val allSpecKeys = remember(products) {
        products.flatMap { it.specifications.keys }.distinct()
    }

    val matrixRows = remember(products, allSpecKeys, deliveryBadge, pinCode, pinnedCoords) {
        buildList<Pair<String, List<String>>> {
            add("Selling Price" to products.map { formatInr(it.priceInr) })
            add("Discount" to products.map { if (it.discountPercent > 0) "${it.discountPercent}% OFF" else "MRP" })
            add("Buyer Rating" to products.map { "★ ${it.rating} (${it.reviewCount})" })
            add(
                "Winning Seller" to products.map { prod ->
                    val offer = SlickoMarketplaceData.selectWinningBuyBox(
                        prod,
                        prod.colors.firstOrNull()?.name ?: "Default",
                        pinCode,
                        pinnedCoords
                    )
                    "${offer.seller.businessName} (★ ${offer.seller.ratingAvg})"
                }
            )
            add(
                "Slicko Assured" to products.map { prod ->
                    if (SlickoMarketplaceData.isProductSlickoAssured(prod)) "Yes • QC Verified" else "Standard"
                }
            )
            add("Express 60-Min" to products.map { deliveryBadge })
            add("Cashback ₹500→₹100" to products.map { if (it.isCashbackEligibleCategory) "Eligible (+₹100)" else "Standard" })
            add(
                "Warranty / Return" to products.map { prod ->
                    if (prod.category.equals("Watches", true) || prod.category.equals("Electronics", true)) {
                        "1-Yr Brand • Open-Box"
                    } else {
                        "10-Day Free Exchange"
                    }
                }
            )
            allSpecKeys.forEach { key ->
                add(key to products.map { it.specifications[key] ?: "—" })
            }
        }
    }

    val visibleRows = remember(matrixRows, onlyDifferences) {
        if (!onlyDifferences) matrixRows
        else matrixRows.filter { (_, values) -> values.distinct().size > 1 }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("compare_matrix_screen")
    ) {
        // Sticky Header
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("compare_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Column {
                            Text("Compare Products (${products.size}/4)", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "Side-by-side price, seller, warranty & specs",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (products.isNotEmpty()) {
                        TextButton(
                            onClick = onClearAll,
                            modifier = Modifier.testTag("compare_matrix_clear_all")
                        ) {
                            Text("Clear All", color = ext.roseFg)
                        }
                    }
                }

                // Highlight / Show Only Differences Toggle
                if (products.size >= 2) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, ext.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Filled.CompareArrows,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Show Only Differences",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }
                            Switch(
                                checked = onlyDifferences,
                                onCheckedChange = { onlyDifferences = it },
                                colors = SwitchDefaults.colors(checkedTrackColor = SlickoEmerald),
                                modifier = Modifier.testTag("compare_only_differences_switch")
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = ext.border)

        if (products.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        Icons.Filled.CompareArrows,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(56.dp)
                    )
                    Text("No items selected to compare", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "Tap + Compare on up to 4 products in the same category to compare specs side by side.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    SlickoEspressoButton(text = "Browse Catalog", onClick = onBack)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Sticky-style Product Header Strip
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(horizontalScroll),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Spacer(modifier = Modifier.width(106.dp))
                        products.forEach { prod ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, ext.border),
                                modifier = Modifier.width(156.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        AsyncImage(
                                            model = prod.imageUrl ?: prod.primaryDrawable,
                                            placeholder = painterResource(id = prod.primaryDrawable),
                                            error = painterResource(id = prod.primaryDrawable),
                                            contentDescription = prod.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(92.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(4.dp)
                                                .size(26.dp)
                                        ) {
                                            IconButton(onClick = { onRemoveProduct(prod.slug) }) {
                                                Icon(Icons.Filled.Close, contentDescription = "Remove", modifier = Modifier.size(13.dp))
                                            }
                                        }
                                    }
                                    Text(
                                        text = prod.brand.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = prod.title,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 2,
                                        minLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(formatInr(prod.priceInr), style = TabularPriceStyle.copy(fontSize = 15.sp))
                                        if (SlickoMarketplaceData.isProductSlickoAssured(prod)) {
                                            Icon(Icons.Filled.Verified, contentDescription = "Slicko Assured", tint = SlickoEmerald, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                    val available = prod.stockStatus != StockStatus.OUT_OF_STOCK
                                    Button(
                                        onClick = { onAddToCart(prod) },
                                        enabled = available,
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ext.ctaEspresso,
                                            contentColor = ext.onCtaEspresso
                                        ),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("compare_add_${prod.slug}")
                                    ) {
                                        Text(if (available) "Add to Cart" else "Sold Out", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }

                // Spec Matrix Rows
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, ext.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(horizontalScroll)
                                .padding(vertical = 8.dp)
                        ) {
                            visibleRows.forEachIndexed { idx, (label, values) ->
                                val isDifferent = values.distinct().size > 1
                                Row(
                                    modifier = Modifier
                                        .background(
                                            if (isDifferent) ext.emeraldBg.copy(alpha = 0.45f)
                                            else Color.Transparent
                                        )
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.width(106.dp)) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (isDifferent) {
                                            Text(
                                                text = "Differs",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = ext.emeraldFg
                                            )
                                        }
                                    }
                                    values.forEach { cellValue ->
                                        Box(modifier = Modifier.width(156.dp)) {
                                            Text(
                                                text = cellValue,
                                                style = TabularNumericStyle.copy(
                                                    fontSize = 12.sp,
                                                    fontWeight = if (label == "Selling Price") FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = if (label == "Discount" || label == "Slicko Assured") ext.emeraldFg else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                if (idx < visibleRows.lastIndex) {
                                    HorizontalDivider(color = ext.border.copy(alpha = 0.6f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
