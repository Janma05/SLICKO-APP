package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.SlickoCatalogData
import com.example.data.i18n.LocalLiteMode
import com.example.ui.components.SlickoGlassPill
import com.example.ui.components.slickoTactileClickable
import com.example.ui.theme.AntiqueGoldLuminous
import com.example.ui.theme.EditorialDisplayStyle
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.RoyalGarnet
import com.example.ui.theme.SlickoThemeTokens

@Composable
fun CategoriesScreen(
    onSelectCategory: (String) -> Unit
) {
    val filterGroups = listOf("All", "Fashion", "Watches", "Electronics", "Beauty", "Home", "Sports")
    var selectedGroup by remember { mutableStateOf("All") }
    val ext = SlickoThemeTokens.extended
    val isLiteMode = LocalLiteMode.current

    val visibleCategories = remember(selectedGroup) {
        if (selectedGroup == "All") SlickoCatalogData.categoryCards
        else SlickoCatalogData.categoryCards.filter {
            it.filterGroup.equals(selectedGroup, true) || it.name.equals(selectedGroup, true)
        }
    }

    val leadCategory = visibleCategories.firstOrNull()
    val gridCategories = if (visibleCategories.size > 1) visibleCategories.drop(1) else emptyList()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "CURATED DEPARTMENTS",
                    style = EditorialEyebrowStyle,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Shop by Category",
                    style = EditorialDisplayStyle.copy(fontSize = 30.sp, lineHeight = 35.sp),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "19 flagship edits • 570+ Bengaluru vault SKUs.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Minimal borderless quiet filter tabs
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filterGroups) { group ->
                    val isSelected = group == selectedGroup
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            )
                            .testTag("category_pill_${group.lowercase()}")
                            .slickoTactileClickable(pressedScale = 0.96f) { selectedGroup = group }
                            .padding(horizontal = 16.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = group,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Asymmetric Featured Wide Editorial Hero Tile
        if (leadCategory != null) {
            item(key = "lead_${leadCategory.name}") {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(
                        1.dp,
                        if (ext.isDark) AntiqueGoldLuminous.copy(alpha = 0.30f) else ext.border
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isLiteMode) 0.dp else 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(216.dp)
                        .padding(horizontal = 18.dp)
                        .testTag("category_card_${leadCategory.name.lowercase()}")
                        .slickoTactileClickable(pressedScale = 0.97f) { onSelectCategory(leadCategory.name) }
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = leadCategory.imageUrl ?: leadCategory.drawableRes,
                            placeholder = painterResource(id = leadCategory.drawableRes),
                            error = painterResource(id = leadCategory.drawableRes),
                            contentDescription = leadCategory.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color.Transparent,
                                        0.38f to Color(0xFF12080C).copy(alpha = 0.32f),
                                        1.0f to Color(0xFF12080C).copy(alpha = 0.92f)
                                    )
                                )
                        )
                        SlickoGlassPill(
                            strong = true,
                            elevation = 2.dp,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "FEATURED • ${leadCategory.countLabel}",
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.6.sp
                                ),
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                            )
                        }
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = leadCategory.name,
                                    style = EditorialDisplayStyle.copy(fontSize = 25.sp, lineHeight = 29.sp),
                                    color = Color.White
                                )
                                Text(
                                    text = leadCategory.tagline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 1
                                )
                            }
                            SlickoGlassPill(
                                strong = true,
                                accentTint = AntiqueGoldLuminous.copy(alpha = 0.92f),
                                elevation = 0.dp,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Explore ${leadCategory.name}",
                                        tint = Color(0xFF1C0C11),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Tall 220dp Editorial Portrait Category Grid
        val rows = gridCategories.chunked(2)
        items(rows, key = { pair -> pair.joinToString("_") { it.name } }) { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (!isLiteMode) Modifier.animateItem() else Modifier)
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { cat ->
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, ext.border),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isLiteMode || ext.isDark) 0.dp else 3.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(220.dp)
                            .testTag("category_card_${cat.name.lowercase()}")
                            .slickoTactileClickable(pressedScale = 0.97f) { onSelectCategory(cat.name) }
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            AsyncImage(
                                model = cat.imageUrl ?: cat.drawableRes,
                                placeholder = painterResource(id = cat.drawableRes),
                                error = painterResource(id = cat.drawableRes),
                                contentDescription = cat.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            0.0f to Color.Transparent,
                                            0.42f to Color(0xFF12080C).copy(alpha = 0.28f),
                                            1.0f to Color(0xFF12080C).copy(alpha = 0.92f)
                                        )
                                    )
                            )
                            SlickoGlassPill(
                                strong = true,
                                elevation = 2.dp,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = cat.countLabel,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = PlayfairDisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 19.sp
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = cat.tagline,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.82f),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Bottom Promo Card: Trendy Looks, Better You.
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.2.dp, AntiqueGoldLuminous.copy(alpha = 0.50f)),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .slickoTactileClickable(pressedScale = 0.97f) { onSelectCategory("Footwear") }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF12080C), RoyalGarnet, Color(0xFF3A121F))
                            )
                        )
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Trendy Looks, Better You.",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.4).sp
                            ),
                            color = Color(0xFFFDF8F5)
                        )
                        Text(
                            text = "Explore curated court sneakers & seasonal drops with free delivery.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFDF8F5).copy(alpha = 0.84f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = AntiqueGoldLuminous,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Explore",
                                tint = Color(0xFF1C0C11)
                            )
                        }
                    }
                }
            }
        }
    }
}
