package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.fashion.SlickoFashionData
import com.example.data.model.Order
import com.example.data.model.OrderItemSummary
import com.example.data.model.OrderStatus
import com.example.data.model.Product
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoProductImage
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoEspresso
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularPriceStyle

@Composable
fun VirtualWardrobeScreen(
    orders: List<Order>,
    catalog: List<Product>,
    onOpenProduct: (String) -> Unit,
    onAddToCart: (Product) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    val ownedItems = remember(orders, catalog) {
        val delivered = orders
            .filter { it.status == OrderStatus.DELIVERED }
            .flatMap { it.items }
            .distinctBy { it.productSlug }
        if (delivered.isNotEmpty()) delivered
        else orders.flatMap { it.items }.distinctBy { it.productSlug }.ifEmpty {
            catalog.take(2).map { p ->
                OrderItemSummary(
                    productSlug = p.slug,
                    title = p.title,
                    variantLabel = p.colors.firstOrNull()?.name ?: p.category,
                    quantity = 1,
                    unitPriceInr = p.priceInr,
                    drawableRes = p.primaryDrawable
                )
            }
        }
    }
    var expandedSlug by remember(ownedItems) { mutableStateOf(ownedItems.firstOrNull()?.productSlug) }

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
                        IconButton(onClick = onBack, modifier = Modifier.testTag("wardrobe_back")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Column {
                            Text("My Virtual Wardrobe", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Text(
                                text = "Auto-synced from your delivered Slicko purchases",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    SemanticStatusPill("${ownedItems.size} Owned", PillTone.EMERALD)
                    Spacer(modifier = Modifier.size(8.dp))
                }
            }
        },
        modifier = modifier.testTag("virtual_wardrobe_screen")
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ext.emeraldBg,
                    border = BorderStroke(1.dp, SlickoEmerald.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.Checkroom, contentDescription = null, tint = ext.emeraldFg)
                        Text(
                            text = "Tap any item in your wardrobe to discover matching sarees, watches, footwear, and accessories from Slicko.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.emeraldFg
                        )
                    }
                }
            }

            items(ownedItems, key = { it.productSlug }) { item ->
                val isExpanded = expandedSlug == item.productSlug
                val matches = remember(item.productSlug, catalog) {
                    SlickoFashionData.findWardrobeMatches(item.productSlug, item.title, catalog)
                }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(if (isExpanded) 1.5.dp else 1.dp, if (isExpanded) SlickoEmerald else ext.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wardrobe_item_${item.productSlug}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = item.drawableRes),
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(70.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onOpenProduct(item.productSlug) }
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(item.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("Variant: ${item.variantLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Owned • Bought at ${formatInr(item.unitPriceInr)}", style = MaterialTheme.typography.labelSmall, color = ext.emeraldFg)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isExpanded) SlickoEmerald else MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, if (isExpanded) SlickoEmerald else ext.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("find_matches_${item.productSlug}")
                                .clickable { expandedSlug = if (isExpanded) null else item.productSlug }
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 9.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (isExpanded) Color.White else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = if (isExpanded) "Showing ${matches.size} Matching Picks" else "Find Matching Items",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isExpanded) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        if (isExpanded) {
                            HorizontalDivider(color = ext.border)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(matches, key = { it.slug }) { match ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.background,
                                        border = BorderStroke(1.dp, ext.border),
                                        modifier = Modifier
                                            .size(width = 148.dp, height = 198.dp)
                                            .clickable { onOpenProduct(match.slug) }
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(8.dp),
                                            verticalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                SlickoProductImage(
                                                    imageUrl = match.imageUrl,
                                                    fallbackDrawableRes = match.primaryDrawable,
                                                    contentDescription = match.title,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .size(height = 96.dp, width = 132.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                )
                                                Text(
                                                    text = match.title,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(formatInr(match.priceInr), style = TabularPriceStyle.copy(fontSize = 12.sp))
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = SlickoEspresso,
                                                    modifier = Modifier.clickable { onAddToCart(match) }
                                                ) {
                                                    Text(
                                                        text = "+ Bag",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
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
    }
}
