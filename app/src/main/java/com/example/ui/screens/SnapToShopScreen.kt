package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ai.VisualSearchMatchResult
import com.example.data.model.AiTaskState
import com.example.data.model.Product
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.components.SlickoProductImage
import com.example.ui.theme.RatingGold
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoEspresso
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularPriceStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class SampleVisualLook(
    val id: String,
    val label: String,
    val hint: String,
    val drawableRes: Int
)

private val sampleVisualLooks = listOf(
    SampleVisualLook(
        id = "sneaker_street",
        label = "Street Sneakers",
        hint = "White minimalist streetwear sneakers",
        drawableRes = R.drawable.img_prod_sneakers_1796796096825
    ),
    SampleVisualLook(
        id = "festive_apparel",
        label = "Terracotta & Festive",
        hint = "Warm terracotta & handloom Indian festive wear",
        drawableRes = R.drawable.img_prod_lifestyle_1796796096628
    ),
    SampleVisualLook(
        id = "audio_tech",
        label = "Audio & Tech",
        hint = "Wireless earbuds, headphones or smart watch",
        drawableRes = R.drawable.img_prod_audio_1796796097627
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SnapToShopScreen(
    catalog: List<Product>,
    visualSearchState: AiTaskState<VisualSearchMatchResult>,
    onAnalyzeBitmap: (bitmap: Bitmap, hint: String) -> Unit,
    onResetVisualSearch: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onAddToCart: (Product) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var styleHint by remember { mutableStateOf("") }
    var decodeError by remember { mutableStateOf<String?>(null) }

    // Zero-permission Android Photo Picker (Google Play Policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            decodeError = null
            scope.launch {
                val bmp = decodeScaledBitmapFromUri(context, uri, maxDim = 960)
                if (bmp != null) {
                    selectedBitmap = bmp
                    onAnalyzeBitmap(bmp, styleHint)
                } else {
                    decodeError = "Could not read selected image. Please pick another photo."
                }
            }
        }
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("snap_to_shop_back")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Column {
                            Text(
                                text = "Snap-to-Shop Visual Search",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Gemini Vision • Instant catalog match",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    SemanticStatusPill("Gemini Vision", PillTone.EMERALD)
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }
        },
        modifier = modifier.testTag("snap_to_shop_screen")
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Upload & Preview Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = BorderStroke(1.dp, SlickoEmerald.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(SlickoEmerald, Color(0xFF0A4733), SlickoEspresso)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CameraAlt,
                                        contentDescription = null,
                                        tint = RatingGold,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Spot a Look? Find It in Seconds",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Pick any outfit, sneaker, watch or screenshot — zero storage permission needed",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }

                            if (selectedBitmap != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(190.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                ) {
                                    Image(
                                        bitmap = selectedBitmap!!.asImageBitmap(),
                                        contentDescription = "Uploaded style photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color.Black.copy(alpha = 0.65f),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(10.dp)
                                            .clickable {
                                                selectedBitmap = null
                                                onResetVisualSearch()
                                            }
                                    ) {
                                        Text(
                                            text = "Clear Photo",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = styleHint,
                                onValueChange = { styleHint = it },
                                placeholder = {
                                    Text(
                                        "Optional hint (e.g. 'under ₹2,500' or 'wedding guest')",
                                        color = Color.White.copy(alpha = 0.72f),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                                    .testTag("snap_style_hint_input")
                            )

                            SlickoEspressoButton(
                                text = if (selectedBitmap == null) "Pick Photo to Match" else "Pick Another Photo",
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                trailingIcon = {
                                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("snap_pick_photo_button")
                            )
                        }
                    }
                }
            }

            if (decodeError != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ext.roseBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = decodeError!!,
                            color = ext.roseFg,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            // 1-Tap Curated Look Samples
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Or Try an Instant Look Scan",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(sampleVisualLooks, key = { it.id }) { sample ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, ext.border),
                                modifier = Modifier
                                    .width(126.dp)
                                    .testTag("snap_sample_${sample.id}")
                                    .clickable {
                                        scope.launch {
                                            val bmp = decodeScaledBitmapFromResource(context, sample.drawableRes, maxDim = 768)
                                            if (bmp != null) {
                                                selectedBitmap = bmp
                                                styleHint = sample.hint
                                                onAnalyzeBitmap(bmp, sample.hint)
                                            }
                                        }
                                    }
                            ) {
                                Column {
                                    Image(
                                        painter = painterResource(id = sample.drawableRes),
                                        contentDescription = sample.label,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(82.dp)
                                    )
                                    Text(
                                        text = sample.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Live Gemini Vision Result State
            item {
                when (visualSearchState) {
                    AiTaskState.Idle -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = SlickoEmerald,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "Upload any outfit photo or tap a sample card above. Gemini Vision extracts colors, fabric DNA, and matches live SLICKO catalog SKUs.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    AiTaskState.Loading, is AiTaskState.Streaming -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            com.example.ui.components.SlickoInlineShimmerCard(
                                title = "Scanning silhouette, palette & weave…",
                                subtitle = "Matching against Slicko's verified Bengaluru catalog via Gemini Vision"
                            )
                            com.example.ui.components.SlickoCatalogSkeletonGrid(isApparelOrSaree = true)
                        }
                    }

                    is AiTaskState.Error -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = ext.roseBg,
                            border = BorderStroke(1.dp, ext.roseFg.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = ext.roseFg)
                                    Text(
                                        text = visualSearchState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.roseFg
                                    )
                                }
                                if (selectedBitmap != null) {
                                    OutlinedButton(
                                        onClick = { onAnalyzeBitmap(selectedBitmap!!, styleHint) },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Retry Visual Scan")
                                    }
                                }
                            }
                        }
                    }

                    is AiTaskState.Success -> {
                        val result = visualSearchState.data
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, SlickoEmerald.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("snap_result_summary_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Detected: ${result.detectedItem}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.weight(1f)
                                    )
                                    SemanticStatusPill(result.suggestedCategory, PillTone.EMERALD)
                                }

                                Text(
                                    text = result.stylistInsight,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    result.dominantColors.forEach { colorName ->
                                        SemanticStatusPill("🎨 $colorName", PillTone.AMBER)
                                    }
                                    result.styleTags.forEach { tag ->
                                        SemanticStatusPill("#$tag", PillTone.SKY)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Ranked Matched Products from Catalog
            if (visualSearchState is AiTaskState.Success) {
                val result = visualSearchState.data
                val matchedProducts = result.matchedSlugs.mapNotNull { slug ->
                    catalog.firstOrNull { it.slug == slug }
                }.ifEmpty {
                    val tokens = (result.searchKeywords + result.suggestedCategory).map { it.lowercase() }
                    catalog.filter { p ->
                        val hay = "${p.title} ${p.brand} ${p.category}".lowercase()
                        tokens.any { t -> t.length >= 3 && hay.contains(t) }
                    }.take(5)
                }

                item {
                    Text(
                        text = "Visual Matches in Slicko Catalog (${matchedProducts.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                items(matchedProducts, key = { it.slug }) { product ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, ext.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("snap_match_card_${product.slug}")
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
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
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
                                Text(
                                    text = formatInr(product.priceInr),
                                    style = TabularPriceStyle.copy(fontSize = 15.sp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = SlickoEmerald,
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("snap_add_cart_${product.slug}")
                                    .clickable { onAddToCart(product) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.AddShoppingCart,
                                        contentDescription = "Add ${product.title} to cart",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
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

private suspend fun decodeScaledBitmapFromUri(
    context: Context,
    uri: Uri,
    maxDim: Int
): Bitmap? = withContext(Dispatchers.IO) {
    try {
        val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: return@withContext null
        scaleBitmapSafely(raw, maxDim)
    } catch (_: Exception) {
        null
    }
}

private suspend fun decodeScaledBitmapFromResource(
    context: Context,
    resId: Int,
    maxDim: Int
): Bitmap? = withContext(Dispatchers.IO) {
    try {
        val raw = BitmapFactory.decodeResource(context.resources, resId) ?: return@withContext null
        scaleBitmapSafely(raw, maxDim)
    } catch (_: Exception) {
        null
    }
}

private fun scaleBitmapSafely(bitmap: Bitmap, maxDim: Int): Bitmap {
    val w = bitmap.width
    val h = bitmap.height
    if (w <= maxDim && h <= maxDim) return bitmap
    val ratio = minOf(maxDim.toFloat() / w.toFloat(), maxDim.toFloat() / h.toFloat())
    val targetW = (w * ratio).toInt().coerceAtLeast(1)
    val targetH = (h * ratio).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
}
