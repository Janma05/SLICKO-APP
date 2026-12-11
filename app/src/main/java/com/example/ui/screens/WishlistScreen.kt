package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.GpsFixed
import com.example.data.model.Product
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.components.SlickoGlassFloatingBar
import com.example.ui.components.shared.PriceSniperSheet
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle
import com.example.viewmodel.SlickoUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WishlistScreen(
    uiState: SlickoUiState,
    onBack: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onRemoveWishlist: (String) -> Unit,
    onMoveToCart: (Product) -> Unit,
    onBulkAddToCart: (Collection<String>) -> Unit,
    onAssignToBoard: (slug: String, boardName: String) -> Unit = { _, _ -> },
    onCreateBoard: (String) -> Unit = {},
    onTogglePriceDropAlert: (String) -> Unit = {},
    onSetPriceSniper: (slug: String, targetPriceInr: Int, autoBuy: Boolean) -> Unit = { _, _, _ -> },
    onShareWishlistForVotes: () -> Unit = {}
) {
    val ext = SlickoThemeTokens.extended
    val boardTabs = remember(uiState.wishlistBoards) {
        listOf("All Saved") + uiState.wishlistBoards.keys.toList()
    }
    var selectedBoard by remember { mutableStateOf("All Saved") }
    var showNewBoardDialog by remember { mutableStateOf(false) }
    var newBoardName by remember { mutableStateOf("") }
    var assignBoardSlug by remember { mutableStateOf<String?>(null) }
    var sniperProduct by remember { mutableStateOf<Product?>(null) }

    val wishlistedProducts = remember(uiState.products, uiState.wishlistSlugs, uiState.wishlistBoards, selectedBoard) {
        uiState.products.filter { p ->
            val isSaved = uiState.wishlistSlugs.contains(p.slug)
            if (!isSaved) false
            else if (selectedBoard == "All Saved") true
            else uiState.wishlistBoards[selectedBoard]?.contains(p.slug) == true
        }
    }

    var selectedSlugs by remember(uiState.wishlistSlugs) {
        mutableStateOf(uiState.wishlistSlugs)
    }
    val activeSelectedCount = wishlistedProducts.count { selectedSlugs.contains(it.slug) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("wishlist_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        Text("Wishlist Boards", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = "${uiState.wishlistSlugs.size} saved • ${uiState.wishlistBoards.size} boards",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                TextButton(
                    onClick = { showNewBoardDialog = true },
                    modifier = Modifier.testTag("create_wishlist_board_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("New Board")
                }
            }

            // Multi-Board Filter Chips (All Saved, Sneaker Wishlist, Gym Gear, Gift Ideas...)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(boardTabs) { board ->
                    val selected = board == selectedBoard
                    val count = if (board == "All Saved") uiState.wishlistSlugs.size
                    else uiState.wishlistBoards[board]?.count { uiState.wishlistSlugs.contains(it) } ?: 0
                    FilterChip(
                        selected = selected,
                        onClick = { selectedBoard = board },
                        label = { Text("$board ($count)") },
                        shape = RoundedCornerShape(999.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = ext.border
                        ),
                        modifier = Modifier.testTag("wishlist_board_${board.lowercase().replace(" ", "_")}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Share Wishlist for Votes on WhatsApp CTA Banner
            if (wishlistedProducts.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ext.emeraldBg,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 10.dp)
                        .testTag("wishlist_share_for_votes_whatsapp")
                        .clickable { onShareWishlistForVotes() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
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
                                tint = ext.emeraldFg
                            )
                            Column {
                                Text(
                                    text = "Share for Votes on WhatsApp",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ext.emeraldFg
                                )
                                Text(
                                    text = "Let friends vote Love It ❤️ or Skip 👎 on your saved looks",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.emeraldFg.copy(alpha = 0.85f)
                                )
                            }
                        }
                        SemanticStatusPill("Create Poll", PillTone.EMERALD)
                    }
                }
            }

            if (wishlistedProducts.isEmpty()) {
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
                            imageVector = Icons.Outlined.FavoriteBorder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(56.dp)
                        )
                        Text("No items in $selectedBoard", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "Assign saved favorites to boards or tap the heart on any product.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 112.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val rows = wishlistedProducts.chunked(2)
                    items(rows) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { product ->
                                val isChecked = selectedSlugs.contains(product.slug)
                                val hasPriceAlert = uiState.priceDropAlertSlugs.contains(product.slug)
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, ext.border),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onOpenProduct(product.slug) }
                                ) {
                                    Column {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(1f)
                                        ) {
                                            Image(
                                                painter = painterResource(id = product.primaryDrawable),
                                                contentDescription = product.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            Checkbox(
                                                checked = isChecked,
                                                onCheckedChange = { checked ->
                                                    selectedSlugs = if (checked) selectedSlugs + product.slug
                                                    else selectedSlugs - product.slug
                                                },
                                                modifier = Modifier.align(Alignment.TopStart)
                                            )
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(8.dp)
                                                    .size(30.dp)
                                            ) {
                                                IconButton(onClick = { onRemoveWishlist(product.slug) }) {
                                                    Icon(
                                                        Icons.Filled.Close,
                                                        contentDescription = "Remove from wishlist",
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                            if (product.discountPercent > 0) {
                                                Surface(
                                                    color = ext.emeraldBg,
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier
                                                        .align(Alignment.BottomStart)
                                                        .padding(8.dp)
                                                ) {
                                                    Text(
                                                        text = "-${product.discountPercent}%",
                                                        color = ext.emeraldFg,
                                                        style = TabularNumericStyle.copy(fontSize = 11.sp),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = product.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 2,
                                                minLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = formatInr(product.priceInr),
                                                    style = TabularPriceStyle.copy(fontSize = 15.sp)
                                                )
                                                Text(
                                                    text = formatInr(product.mrpInr),
                                                    style = TabularNumericStyle.copy(
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Normal,
                                                        textDecoration = TextDecoration.LineThrough
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }

                                            // Price Drop Alert + Board Tag Row
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = if (hasPriceAlert) ext.emeraldBg else MaterialTheme.colorScheme.background,
                                                    border = BorderStroke(1.dp, if (hasPriceAlert) MaterialTheme.colorScheme.primary else ext.border),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("price_alert_${product.slug}")
                                                        .clickable { onTogglePriceDropAlert(product.slug) }
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = if (hasPriceAlert) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsNone,
                                                            contentDescription = "Price drop alert",
                                                            tint = if (hasPriceAlert) ext.emeraldFg else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.size(13.dp)
                                                        )
                                                        Text(
                                                            text = if (hasPriceAlert) " Alert ON" else " Alert",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                            color = if (hasPriceAlert) ext.emeraldFg else MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = MaterialTheme.colorScheme.background,
                                                    border = BorderStroke(1.dp, ext.border),
                                                    modifier = Modifier
                                                        .testTag("assign_board_${product.slug}")
                                                        .clickable { assignBoardSlug = product.slug }
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.FolderSpecial,
                                                        contentDescription = "Assign board",
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.padding(6.dp).size(14.dp)
                                                    )
                                                }
                                            }

                                            // Price-Drop Sniper Target Pill
                                            val sniperRule = uiState.priceSnipers[product.slug]
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (sniperRule != null) ext.amberBg else MaterialTheme.colorScheme.background,
                                                border = BorderStroke(1.dp, if (sniperRule != null) ext.amberFg.copy(alpha = 0.35f) else ext.border),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("price_sniper_${product.slug}")
                                                    .clickable { sniperProduct = product }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.GpsFixed,
                                                        contentDescription = "Set Price Sniper",
                                                        tint = if (sniperRule != null) ext.amberFg else MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        text = if (sniperRule != null) " Snipe ≤ ${formatInr(sniperRule.targetPriceInr)}" else " Set Price Sniper",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                                        color = if (sniperRule != null) ext.amberFg else MaterialTheme.colorScheme.primary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }

                                            OutlinedButton(
                                                onClick = { onMoveToCart(product) },
                                                shape = RoundedCornerShape(12.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("wishlist_move_to_cart_${product.slug}")
                                            ) {
                                                Text("Move to Cart", style = MaterialTheme.typography.labelMedium)
                                            }
                                        }
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Sticky Bulk Add Bar (Frosted Glass)
        if (wishlistedProducts.isNotEmpty()) {
            SlickoGlassFloatingBar(
                topCornerRadius = 20.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    SlickoEspressoButton(
                        text = "Move Selected to Cart ($activeSelectedCount)",
                        enabled = activeSelectedCount > 0,
                        onClick = {
                            val toAdd = wishlistedProducts.filter { selectedSlugs.contains(it.slug) }.map { it.slug }
                            onBulkAddToCart(toAdd)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wishlist_bulk_add_button"),
                        trailingIcon = {
                            Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    )
                }
            }
        }
    }

    if (showNewBoardDialog) {
        AlertDialog(
            onDismissRequest = { showNewBoardDialog = false },
            title = { Text("Create Wishlist Board") },
            text = {
                OutlinedTextField(
                    value = newBoardName,
                    onValueChange = { newBoardName = it },
                    label = { Text("e.g. Weekend Trip, Diwali Gifts") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newBoardName.isNotBlank()) {
                            onCreateBoard(newBoardName)
                            selectedBoard = newBoardName.trim()
                            newBoardName = ""
                            showNewBoardDialog = false
                        }
                    }
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewBoardDialog = false }) { Text("Cancel") }
            }
        )
    }

    assignBoardSlug?.let { slug ->
        ModalBottomSheet(
            onDismissRequest = { assignBoardSlug = null },
            containerColor = ext.glassSurfaceStrong
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Organize into Boards", style = MaterialTheme.typography.headlineMedium)
                uiState.wishlistBoards.keys.forEach { boardName ->
                    val inBoard = uiState.wishlistBoards[boardName]?.contains(slug) == true
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (inBoard) ext.emeraldBg else MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, if (inBoard) MaterialTheme.colorScheme.primary else ext.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAssignToBoard(slug, boardName) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(boardName, style = MaterialTheme.typography.titleSmall)
                            SemanticStatusPill(if (inBoard) "Saved ✓" else "Add", if (inBoard) PillTone.EMERALD else PillTone.SKY)
                        }
                    }
                }
            }
        }
    }

    sniperProduct?.let { prod ->
        PriceSniperSheet(
            product = prod,
            existingRule = uiState.priceSnipers[prod.slug],
            onSave = { targetInr, autoBuy ->
                onSetPriceSniper(prod.slug, targetInr, autoBuy)
                sniperProduct = null
            },
            onDismiss = { sniperProduct = null }
        )
    }
}
