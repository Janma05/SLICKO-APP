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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.data.fashion.ShopOccasion
import com.example.data.fashion.SizeInclusiveTag
import com.example.data.model.Product
import com.example.data.model.SearchFilterState
import com.example.data.model.SortOption
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.components.SlickoProductCard
import com.example.ui.components.search.BarcodeLensSheet
import com.example.ui.components.search.CompareProductsSheet
import com.example.ui.components.search.CompareTrayBar
import com.example.ui.components.search.PriceHistogramFilter
import com.example.ui.components.search.QuickViewProductSheet
import com.example.ui.components.search.VoiceSearchSheet
import com.example.ui.theme.SlickoThemeTokens
import com.example.viewmodel.SlickoUiState

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    uiState: SlickoUiState,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onCommitSearch: (String) -> Unit,
    onVoiceQueryParsed: (String) -> Unit,
    onApplyFilters: (SearchFilterState) -> Unit,
    onResetFilters: () -> Unit,
    onSortChange: (SortOption) -> Unit,
    onOpenProduct: (String) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onQuickAddToCart: (Product) -> Unit,
    onQuickAddVariantToCart: (Product, String, String) -> Unit = { p, _, _ -> onQuickAddToCart(p) },
    onToggleCompare: (String) -> Unit = {},
    onClearCompare: () -> Unit = {},
    onToggleAssuredFilter: () -> Unit = {},
    onOpenCompareMatrix: () -> Unit = {},
    onSelectOccasion: (ShopOccasion?) -> Unit = {},
    onToggleSizeInclusive: (SizeInclusiveTag) -> Unit = {},
    onOpenSnapToShop: () -> Unit = {}
) {
    val ext = SlickoThemeTokens.extended
    val results = remember(uiState.products, uiState.searchFilters) { uiState.filteredProducts() }
    val comparedProducts = remember(uiState.compareSlugs, uiState.products) {
        uiState.compareSlugs.mapNotNull { uiState.productBySlug(it) }
    }
    var showFilterSheet by remember { mutableStateOf(false) }
    var showSortSheet by remember { mutableStateOf(false) }
    var showBarcodeLens by remember { mutableStateOf(false) }
    var showVoiceSheet by remember { mutableStateOf(false) }
    var showCompareSheet by remember { mutableStateOf(false) }
    var quickViewProduct by remember { mutableStateOf<Product?>(null) }

    val activeChips = remember(uiState.searchFilters) {
        buildList {
            uiState.searchFilters.selectedCategories.forEach { add(it) }
            uiState.searchFilters.selectedBrands.forEach { add(it) }
            uiState.searchFilters.selectedSizes.forEach { add(it) }
            uiState.searchFilters.occasionSlug?.let { slug ->
                ShopOccasion.entries.firstOrNull { it.slug == slug }?.let { add("${it.emoji} ${it.title}") }
            }
            uiState.searchFilters.sizeInclusiveTag?.let { key ->
                SizeInclusiveTag.entries.firstOrNull { it.key == key }?.let { add(it.label) }
            }
            if (uiState.searchFilters.isCustomPriceActive) {
                add("${formatInr(uiState.searchFilters.minPriceInr)}–${formatInr(uiState.searchFilters.maxPriceInr)}")
            }
            if (uiState.searchFilters.onlySlickoAssured) {
                add("Slicko Assured")
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
        // Search Header with Barcode Lens & Voice-to-Cart Mic
        Surface(color = ext.glassSurfaceStrong) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("search_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    OutlinedTextField(
                        value = uiState.searchFilters.query,
                        onValueChange = onQueryChange,
                        placeholder = { Text("Search sneakers, boAt...") },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (uiState.searchFilters.query.isNotEmpty()) {
                                    IconButton(onClick = { onQueryChange("") }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Clear search")
                                    }
                                } else {
                                    IconButton(
                                        onClick = onOpenSnapToShop,
                                        modifier = Modifier.testTag("search_snap_to_shop_button")
                                    ) {
                                        Icon(Icons.Filled.CameraAlt, contentDescription = "Snap-to-Shop Visual Search", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(
                                        onClick = { showBarcodeLens = true },
                                        modifier = Modifier.testTag("search_barcode_lens_button")
                                    ) {
                                        Icon(Icons.Filled.QrCodeScanner, contentDescription = "Barcode Lens", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(
                                        onClick = { showVoiceSheet = true },
                                        modifier = Modifier.testTag("search_voice_button")
                                    ) {
                                        Icon(Icons.Filled.Mic, contentDescription = "Voice Search", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onCommitSearch(uiState.searchFilters.query) }),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = ext.border,
                            focusedBorderColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_input")
                    )
                }

                // Active parsed filter chips strip
                if (activeChips.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        items(activeChips) { label ->
                            SemanticStatusPill(label, PillTone.EMERALD)
                        }
                        item {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = ext.roseBg,
                                modifier = Modifier.clickable { onResetFilters() }
                            ) {
                                Text(
                                    text = "Clear ×",
                                    color = ext.roseFg,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Result count + sticky Sort & Filter pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (results.isEmpty()) "0 results" else "Showing 1–${results.size} of ${results.size} results",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val assuredActive = uiState.searchFilters.onlySlickoAssured
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (assuredActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, if (assuredActive) MaterialTheme.colorScheme.primary else ext.border),
                            modifier = Modifier
                                .testTag("search_assured_toggle")
                                .clickable { onToggleAssuredFilter() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Verified,
                                    contentDescription = "Filter Slicko Assured",
                                    tint = if (assuredActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Assured",
                                    color = if (assuredActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, ext.border),
                            modifier = Modifier
                                .testTag("search_sort_button")
                                .clickable { showSortSheet = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text("Sort", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        val filterCount = uiState.searchFilters.activeFilterCount
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (filterCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, if (filterCount > 0) MaterialTheme.colorScheme.primary else ext.border),
                            modifier = Modifier
                                .testTag("search_filter_button")
                                .clickable { showFilterSheet = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Tune,
                                    contentDescription = null,
                                    tint = if (filterCount > 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (filterCount > 0) "Filters ($filterCount)" else "Filters",
                                    color = if (filterCount > 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }

                // Size-Inclusive Discovery Chips (Plus-Size XXL-3XL, Petite, Tall) + Occasion Pills
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    items(SizeInclusiveTag.entries, key = { "size_${it.key}" }) { tag ->
                        val selected = uiState.searchFilters.sizeInclusiveTag == tag.key
                        FilterChip(
                            selected = selected,
                            onClick = { onToggleSizeInclusive(tag) },
                            label = { Text(tag.label, style = MaterialTheme.typography.labelSmall) },
                            shape = RoundedCornerShape(999.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.background
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = ext.border
                            ),
                            modifier = Modifier.testTag("search_size_inclusive_${tag.key}")
                        )
                    }
                    items(ShopOccasion.entries, key = { "occ_${it.slug}" }) { occ ->
                        val selected = uiState.searchFilters.occasionSlug == occ.slug
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectOccasion(if (selected) null else occ) },
                            label = { Text("${occ.emoji} ${occ.title}", style = MaterialTheme.typography.labelSmall) },
                            shape = RoundedCornerShape(999.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(occ.accentHex),
                                selectedLabelColor = Color.White,
                                containerColor = MaterialTheme.colorScheme.background
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = ext.border
                            ),
                            modifier = Modifier.testTag("search_occasion_${occ.slug}")
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = ext.border)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (uiState.searchFilters.query.isBlank() && uiState.recentSearches.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Recent Searches",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.recentSearches.forEach { term ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, ext.border),
                                    modifier = Modifier.clickable {
                                        onQueryChange(term)
                                        onCommitSearch(term)
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.History,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(term, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (results.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp)
                            .testTag("search_zero_results_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text("No matching products found", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = if (activeChips.isNotEmpty()) {
                                    "${activeChips.size} active filter${if (activeChips.size == 1) "" else "s"} narrowed results to 0. Reset filters or try a popular Bengaluru drop."
                                } else {
                                    "Try adjusting your price histogram or exploring a popular Bengaluru collection below."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            SlickoEspressoButton(
                                text = if (activeChips.isNotEmpty()) "Reset All Filters (${activeChips.size})" else "Reset Search & Filters",
                                onClick = onResetFilters,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("zero_results_reset_filters_button")
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Banarasi Saree", "Nike Sneakers", "boAt", "Kurta").forEach { suggestion ->
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.background,
                                        border = BorderStroke(1.dp, ext.border),
                                        modifier = Modifier
                                            .testTag("zero_results_suggestion_${suggestion.lowercase().replace(" ", "_")}")
                                            .clickable {
                                                onResetFilters()
                                                onQueryChange(suggestion)
                                                onCommitSearch(suggestion)
                                            }
                                    ) {
                                        Text(
                                            text = suggestion,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                val rows = results.chunked(2)
                items(rows) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { product ->
                            SlickoProductCard(
                                product = product,
                                isWishlisted = uiState.wishlistSlugs.contains(product.slug),
                                deliveryBadge = uiState.deliveryPromiseBadge,
                                onProductClick = { onOpenProduct(product.slug) },
                                onLongPress = { quickViewProduct = product },
                                onToggleWishlist = { onToggleWishlist(product.slug) },
                                onQuickAdd = { onQuickAddToCart(product) },
                                isCompared = uiState.compareSlugs.contains(product.slug),
                                onToggleCompare = { onToggleCompare(product.slug) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
                if (comparedProducts.isNotEmpty()) {
                    item { Spacer(modifier = Modifier.height(78.dp)) }
                }
            }
        }
        }

        // Floating Compare Tray (Compare up to 4 Items)
        CompareTrayBar(
            comparedProducts = comparedProducts,
            onOpenCompare = { onOpenCompareMatrix() },
            onClearCompare = onClearCompare,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showSortSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSortSheet = false },
            containerColor = ext.glassSurfaceStrong
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Sort Results", style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(6.dp))
                SortOption.entries.forEach { opt ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSortChange(opt)
                                showSortSheet = false
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = uiState.searchFilters.sortOption == opt,
                            onClick = {
                                onSortChange(opt)
                                showSortSheet = false
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(opt.label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        MultiFacetFilterSheet(
            initial = uiState.searchFilters,
            allProducts = uiState.products,
            onDismiss = { showFilterSheet = false },
            onApply = { updated ->
                onApplyFilters(updated)
                showFilterSheet = false
            }
        )
    }

    if (showBarcodeLens) {
        BarcodeLensSheet(
            onBarcodeMatched = { slug ->
                showBarcodeLens = false
                onOpenProduct(slug)
            },
            onDismiss = { showBarcodeLens = false }
        )
    }

    if (showVoiceSheet) {
        VoiceSearchSheet(
            onVoiceQueryParsed = { spoken ->
                showVoiceSheet = false
                onVoiceQueryParsed(spoken)
            },
            onDismiss = { showVoiceSheet = false }
        )
    }

    quickViewProduct?.let { prod ->
        QuickViewProductSheet(
            product = prod,
            deliveryBadge = uiState.deliveryPromiseBadge,
            onAddToCart = { size, color -> onQuickAddVariantToCart(prod, size, color) },
            onOpenFullDetails = { onOpenProduct(prod.slug) },
            onDismiss = { quickViewProduct = null }
        )
    }

    if (showCompareSheet && comparedProducts.isNotEmpty()) {
        CompareProductsSheet(
            products = comparedProducts,
            deliveryBadge = uiState.deliveryPromiseBadge,
            onRemove = { slug ->
                onToggleCompare(slug)
                if (comparedProducts.size <= 1) showCompareSheet = false
            },
            onAddToCart = onQuickAddToCart,
            onDismiss = { showCompareSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun MultiFacetFilterSheet(
    initial: SearchFilterState,
    allProducts: List<Product>,
    onDismiss: () -> Unit,
    onApply: (SearchFilterState) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember { mutableStateOf(initial) }
    var brandSearch by remember { mutableStateOf("") }
    val ext = SlickoThemeTokens.extended

    val categories = listOf("Footwear", "Electronics", "Fashion", "Sports", "Home", "Beauty")
    val pricePresets = listOf(
        "0_1000" to "₹0 – ₹1,000",
        "1000_3000" to "₹1,000 – ₹3,000",
        "3000_5000" to "₹3,000 – ₹5,000",
        "5000_plus" to "₹5,000+"
    )
    val allBrands = listOf("Nike", "Adidas", "Puma", "Skechers", "boAt", "Levi's", "Samsung", "Skybags")
    val filteredBrands = allBrands.filter { it.contains(brandSearch, ignoreCase = true) }
    val ukSizes = listOf("UK 6", "UK 7", "UK 8", "UK 9", "UK 10", "UK 11", "S", "M", "L", "XL")
    val liveMatchCount = remember(draft, allProducts) {
        SlickoUiState(products = allProducts, searchFilters = draft).filteredProducts().size
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ext.glassSurfaceStrong
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Filters", style = MaterialTheme.typography.headlineMedium)
                TextButton(
                    onClick = { draft = SearchFilterState(query = draft.query, sortOption = draft.sortOption) },
                    modifier = Modifier.testTag("filter_reset_button")
                ) {
                    Text("Reset")
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Price Distribution Histogram Slider + Presets
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Price Distribution & Range", style = MaterialTheme.typography.titleMedium)
                    PriceHistogramFilter(
                        allProducts = allProducts,
                        minPrice = draft.minPriceInr,
                        maxPrice = draft.maxPriceInr,
                        onRangeChange = { min, max ->
                            draft = draft.copy(
                                minPriceInr = min,
                                maxPriceInr = max,
                                selectedPriceRangeId = null
                            )
                        }
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pricePresets.forEach { (id, label) ->
                            val selected = draft.selectedPriceRangeId == id
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    val (minP, maxP) = when (id) {
                                        "0_1000" -> 0 to 1000
                                        "1000_3000" -> 1000 to 3000
                                        "3000_5000" -> 3000 to 5000
                                        else -> 5000 to 10000
                                    }
                                    draft = if (selected) {
                                        draft.copy(selectedPriceRangeId = null, minPriceInr = 0, maxPriceInr = 10000)
                                    } else {
                                        draft.copy(selectedPriceRangeId = id, minPriceInr = minP, maxPriceInr = maxP)
                                    }
                                },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }

                HorizontalDivider(color = ext.border)

                // Categories with counts
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Category", style = MaterialTheme.typography.titleMedium)
                    categories.forEach { cat ->
                        val count = allProducts.count { it.category.equals(cat, true) }
                        val checked = draft.selectedCategories.contains(cat)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val next = draft.selectedCategories.toMutableSet()
                                    if (checked) next.remove(cat) else next.add(cat)
                                    draft = draft.copy(selectedCategories = next)
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = {
                                        val next = draft.selectedCategories.toMutableSet()
                                        if (checked) next.remove(cat) else next.add(cat)
                                        draft = draft.copy(selectedCategories = next)
                                    }
                                )
                                Text(cat, style = MaterialTheme.typography.bodyMedium)
                            }
                            Text(
                                text = "($count)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                HorizontalDivider(color = ext.border)

                // Searchable Brand List
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Brand", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = brandSearch,
                        onValueChange = { brandSearch = it },
                        placeholder = { Text("Filter brands (Nike, Puma...)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        filteredBrands.forEach { brand ->
                            val selected = draft.selectedBrands.contains(brand)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    val next = draft.selectedBrands.toMutableSet()
                                    if (selected) next.remove(brand) else next.add(brand)
                                    draft = draft.copy(selectedBrands = next)
                                },
                                label = { Text(brand) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }

                HorizontalDivider(color = ext.border)

                // UK Sizes (6-11)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("UK Size", style = MaterialTheme.typography.titleMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ukSizes.forEach { size ->
                            val selected = draft.selectedSizes.contains(size)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    val next = draft.selectedSizes.toMutableSet()
                                    if (selected) next.remove(size) else next.add(size)
                                    draft = draft.copy(selectedSizes = next)
                                },
                                label = { Text(size) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(0.4f)
                        .height(52.dp)
                ) {
                    Text("Cancel")
                }
                SlickoEspressoButton(
                    text = "Show $liveMatchCount Products",
                    onClick = { onApply(draft) },
                    modifier = Modifier
                        .weight(0.6f)
                        .testTag("apply_filter_button")
                )
            }
        }
    }
}
