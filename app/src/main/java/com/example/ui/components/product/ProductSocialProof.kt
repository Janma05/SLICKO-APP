package com.example.ui.components.product

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.example.data.catalog.SlickoCatalogData
import com.example.data.marketplace.SlickoMarketplaceData
import com.example.data.model.Product
import com.example.data.model.formatInr
import com.example.data.model.formatReviewCount
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.theme.RatingGold
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle

@Composable
fun FrequentlyBoughtTogetherCard(
    product: Product,
    onAddBundle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    val companion = remember(product.slug) {
        SlickoCatalogData.products.firstOrNull { it.slug != product.slug } ?: product
    }
    val bundlePrice = (product.priceInr + companion.priceInr - 200).coerceAtLeast(product.priceInr)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
            .fillMaxWidth()
            .testTag("frequently_bought_together_card")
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
                Text("Frequently Bought Together", style = MaterialTheme.typography.titleMedium)
                SemanticStatusPill("Save ₹200", PillTone.EMERALD)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(id = product.primaryDrawable),
                    contentDescription = product.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Icon(Icons.Filled.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Image(
                    painter = painterResource(id = companion.primaryDrawable),
                    contentDescription = companion.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Pair ${product.brand} + ${companion.brand}",
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Bundle total: ${formatInr(bundlePrice)} (Save ₹200)",
                        style = TabularPriceStyle.copy(fontSize = 13.sp),
                        color = ext.emeraldFg
                    )
                }
            }

            SlickoEspressoButton(
                text = "Add Bundle to Cart • ${formatInr(bundlePrice)}",
                onClick = onAddBundle,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_bundle_button")
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VerifiedReviewsSection(
    product: Product,
    modifier: Modifier = Modifier,
    helpfulReviewIds: Set<String> = emptySet(),
    onToggleHelpful: (String) -> Unit = {}
) {
    val ext = SlickoThemeTokens.extended
    val aspectScores = remember(product.slug) { SlickoMarketplaceData.getAspectScoresForProduct(product) }
    var onlyVerifiedBuyers by remember { mutableStateOf(false) }
    var onlyWithPhotos by remember { mutableStateOf(false) }
    var sortMostHelpful by remember { mutableStateOf(false) }

    val photoReviews = remember(product.reviews) {
        product.reviews.filter { it.hasBuyerPhoto }
    }

    val filteredReviews = remember(product.reviews, onlyVerifiedBuyers, onlyWithPhotos, sortMostHelpful, helpfulReviewIds) {
        val base = product.reviews.filter { rev ->
            val verifiedMatch = !onlyVerifiedBuyers || rev.verifiedBuyer
            val photoMatch = !onlyWithPhotos || rev.hasBuyerPhoto
            verifiedMatch && photoMatch
        }
        if (sortMostHelpful) {
            base.sortedByDescending { rev ->
                rev.rating * 10 + (if (rev.hasBuyerPhoto) 5 else 0) + (if (helpfulReviewIds.contains(rev.id)) 3 else 0)
            }
        } else {
            base
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
            .fillMaxWidth()
            .testTag("verified_reviews_section")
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
                Text("Aspect Ratings & Reviews", style = MaterialTheme.typography.titleLarge)
                SemanticStatusPill("100% Verified", PillTone.EMERALD)
            }

            // Rating summary + 5-star breakdown histogram
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = RatingGold, modifier = Modifier.size(24.dp))
                        Text(
                            text = "${product.rating}",
                            style = TabularPriceStyle.copy(fontSize = 26.sp)
                        )
                    }
                    Text(
                        text = "${formatReviewCount(product.reviewCount)} reviews",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(5 to 0.76f, 4 to 0.16f, 3 to 0.05f, 2 to 0.02f, 1 to 0.01f).forEach { (star, frac) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("$star★", style = TabularNumericStyle.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            LinearProgressIndicator(
                                progress = { frac },
                                color = SlickoEmerald,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(5.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }
            }

            // Category-Specific Aspect Bars (Weave & Zari, Comfort, Dial Finish, etc.)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("aspect_ratings_panel")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "What Buyers Loved Most",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    aspectScores.forEach { aspect ->
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = aspect.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${aspect.scoreOutOf5} / 5",
                                    style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                    color = ext.emeraldFg
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (aspect.scoreOutOf5 / 5.0).toFloat().coerceIn(0f, 1f) },
                                color = SlickoEmerald,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }
            }

            // Customer Photo Gallery Strip
            if (photoReviews.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Customer Photos (${photoReviews.size})",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(photoReviews, key = { "photo_${it.id}" }) { rev ->
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onlyWithPhotos = true }
                            ) {
                                Image(
                                    painter = painterResource(id = product.primaryDrawable),
                                    contentDescription = "Customer photo by ${rev.author}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.matchParentSize()
                                )
                            }
                        }
                    }
                }
            }

            // Filter pills: Verified Buyers Only, With Photos, Most Helpful
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = onlyVerifiedBuyers,
                    onClick = { onlyVerifiedBuyers = !onlyVerifiedBuyers },
                    leadingIcon = {
                        Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(14.dp))
                    },
                    label = { Text("Verified Buyers Only", style = MaterialTheme.typography.labelSmall) },
                    shape = RoundedCornerShape(999.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("review_verified_only_toggle")
                )
                FilterChip(
                    selected = onlyWithPhotos,
                    onClick = { onlyWithPhotos = !onlyWithPhotos },
                    leadingIcon = {
                        Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(14.dp))
                    },
                    label = { Text("With Photos", style = MaterialTheme.typography.labelSmall) },
                    shape = RoundedCornerShape(999.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("review_photos_toggle")
                )
                FilterChip(
                    selected = sortMostHelpful,
                    onClick = { sortMostHelpful = !sortMostHelpful },
                    leadingIcon = {
                        Icon(Icons.Filled.ThumbUp, contentDescription = null, modifier = Modifier.size(14.dp))
                    },
                    label = { Text("Most Helpful", style = MaterialTheme.typography.labelSmall) },
                    shape = RoundedCornerShape(999.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("review_helpful_sort_toggle")
                )
            }

            HorizontalDivider(color = ext.border)

            if (filteredReviews.isEmpty()) {
                Text(
                    text = "No reviews match this filter yet. Reset filters to view verified buyer notes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                filteredReviews.forEachIndexed { idx, rev ->
                    val isHelpful = helpfulReviewIds.contains(rev.id)
                    val baseHelpful = (rev.rating * 4) + idx + if (isHelpful) 1 else 0
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(rev.author, style = MaterialTheme.typography.titleSmall)
                                if (rev.verifiedBuyer) {
                                    Icon(
                                        Icons.Filled.Verified,
                                        contentDescription = "Verified Buyer",
                                        tint = ext.emeraldFg,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Text(
                                text = "★ ${rev.rating}.0 • ${rev.date}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = rev.comment,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (rev.hasBuyerPhoto) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painter = painterResource(id = product.primaryDrawable),
                                        contentDescription = "Buyer photo by ${rev.author}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                    SemanticStatusPill("Buyer Photo", PillTone.SKY)
                                }
                            } else {
                                Spacer(modifier = Modifier.height(1.dp))
                            }

                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (isHelpful) ext.emeraldBg else MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, if (isHelpful) SlickoEmerald else ext.border),
                                modifier = Modifier
                                    .testTag("review_helpful_${rev.id}")
                                    .clickable { onToggleHelpful(rev.id) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.ThumbUp,
                                        contentDescription = "Mark helpful",
                                        tint = if (isHelpful) ext.emeraldFg else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Helpful ($baseHelpful)",
                                        style = TabularNumericStyle.copy(fontSize = 11.sp),
                                        color = if (isHelpful) ext.emeraldFg else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        if (idx < filteredReviews.lastIndex) {
                            Spacer(modifier = Modifier.height(2.dp))
                            HorizontalDivider(color = ext.border.copy(alpha = 0.6f))
                        }
                    }
                }
            }
        }
    }
}
