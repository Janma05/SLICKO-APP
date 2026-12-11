package com.example.ui.components.product

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import coil.compose.AsyncImage
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.i18n.LocalLiteMode
import com.example.data.model.ColorVariant
import com.example.data.model.Product
import com.example.data.model.StockStatus
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.components.SlickoGlassFloatingBar
import com.example.ui.components.SlickoGlassPill
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularPriceStyle

@Composable
fun ColorMorphGallery(
    product: Product,
    selectedColor: ColorVariant?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLiteMode = LocalLiteMode.current
    val pagerState = rememberPagerState(pageCount = { product.galleryDrawables.size })
    val morphRadius = remember { Animatable(0f) }
    var isVideoShowcasePlaying by remember { mutableStateOf(false) }
    val isApparelOrSaree = remember(product.category, product.title) {
        val cat = product.category.lowercase()
        val title = product.title.lowercase()
        cat.contains("fashion") || cat.contains("clothing") || cat.contains("saree") ||
            cat.contains("ethnic") || cat.contains("wedding") || cat.contains("kids") ||
            cat.contains("women") || cat.contains("men") || title.contains("saree") ||
            title.contains("kurta") || title.contains("lehenga")
    }

    LaunchedEffect(selectedColor?.name) {
        if (pagerState.currentPage != 0) {
            pagerState.animateScrollToPage(0)
        }
        if (isLiteMode) {
            morphRadius.snapTo(1f)
        } else {
            morphRadius.snapTo(0f)
            morphRadius.animateTo(1f, animationSpec = tween(420))
        }
    }

    LaunchedEffect(isVideoShowcasePlaying) {
        if (isVideoShowcasePlaying && product.galleryDrawables.size > 1) {
            while (isVideoShowcasePlaying) {
                kotlinx.coroutines.delay(1300L)
                val next = (pagerState.currentPage + 1) % product.galleryDrawables.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(if (isApparelOrSaree) 4f / 5f else 1f)
            .background(MaterialTheme.colorScheme.surface)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            var scale by remember { mutableFloatStateOf(1f) }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, _, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 2.5f)
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = { scale = if (scale > 1.2f) 1f else 2f }
                        )
                    }
            ) {
                val pageModel: Any = if (page == 0) {
                    selectedColor?.imageUrl ?: product.imageUrl ?: product.galleryDrawables[page]
                } else {
                    product.colors.getOrNull(page)?.imageUrl ?: product.galleryDrawables[page]
                }
                Crossfade(
                    targetState = pageModel,
                    animationSpec = tween(durationMillis = if (isLiteMode) 0 else 240),
                    label = "pdpSwatchCrossfade"
                ) { activeModel ->
                    AsyncImage(
                        model = activeModel,
                        placeholder = painterResource(id = product.galleryDrawables[page]),
                        error = painterResource(id = product.galleryDrawables[page]),
                        contentDescription = "${product.title} ${selectedColor?.name.orEmpty()} photo ${page + 1}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(scaleX = scale, scaleY = scale)
                    )
                }
            }
        }

        // Circular Color-Morph Reveal Ripple on Swatch Selection
        if (selectedColor != null && morphRadius.value < 0.99f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val maxR = size.maxDimension * 0.9f
                val alpha = (1f - morphRadius.value) * 0.42f
                drawCircle(
                    color = selectedColor.composeColor.copy(alpha = alpha),
                    radius = maxR * morphRadius.value,
                    center = Offset(size.width / 2f, size.height / 2f)
                )
            }
        }

        // Subtle Colorway Indicator Chip (Frosted Glass)
        if (selectedColor != null) {
            SlickoGlassPill(
                strong = true,
                elevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(selectedColor.composeColor)
                    )
                    Text(
                        text = selectedColor.name,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Back Button (Frosted Glass, >= 48dp touch target)
        SlickoGlassPill(
            strong = true,
            elevation = 3.dp,
            modifier = Modifier
                .statusBarsPadding()
                .padding(14.dp)
                .size(48.dp)
                .align(Alignment.TopStart)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("pdp_back_button")
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Video Showcase Toggle Pill (Bottom-End)
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = if (isVideoShowcasePlaying) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.65f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(14.dp)
                .testTag("gallery_video_toggle")
                .clickable { isVideoShowcasePlaying = !isVideoShowcasePlaying }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = if (isVideoShowcasePlaying) Icons.Filled.StopCircle else Icons.Filled.PlayCircle,
                    contentDescription = "Toggle video showcase",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (isVideoShowcasePlaying) "Playing 360°" else "Video Look",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        // Pagination Dots
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.Black.copy(alpha = 0.35f))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(product.galleryDrawables.size) { index ->
                val active = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(if (active) 18.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (active) Color.White else Color.White.copy(alpha = 0.5f))
                )
            }
        }
    }
}

@Composable
fun FitPredictorPill(
    recommendedSize: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = ext.emeraldBg,
        border = BorderStroke(1.dp, ext.emeraldFg.copy(alpha = 0.25f)),
        modifier = modifier
            .testTag("fit_predictor_pill")
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = ext.emeraldFg,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "True to size • Recommended: $recommendedSize",
                color = ext.emeraldFg,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FitPredictorSheet(
    product: Product,
    recommendedSize: String,
    userName: String = "",
    onApplyRecommendedSize: (String) -> Unit,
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
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.Straighten, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text("Fit & Size Predictor", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = if (userName.isNotBlank()) {
                            "Based on $userName's Slicko fit profile & 12k+ reviews"
                        } else {
                            "Based on your Slicko fit profile & 12k+ reviews"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Fit Meter
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("89% say True to Size", style = MaterialTheme.typography.titleSmall)
                        SemanticStatusPill("96% Fit Confidence", PillTone.EMERALD)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(Modifier.weight(1f).height(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant))
                        Box(Modifier.weight(1.4f).height(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                        Box(Modifier.weight(1f).height(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Runs Small", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("True to Size", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                        Text("Runs Large", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Text("Brand Fit Comparison", style = MaterialTheme.typography.titleMedium)
            listOf(
                Triple("Nike (This item)", recommendedSize, "Standard forefoot • True to UK"),
                Triple("Adidas Court", recommendedSize, "Slightly snug toe box"),
                Triple("Puma Smash", recommendedSize, "Relaxed SoftFoam fit"),
                Triple("Skechers Arch Fit", recommendedSize, "Roomy athletic width")
            ).forEach { (brand, size, note) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Checkroom, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Column {
                            Text(brand, style = MaterialTheme.typography.titleSmall)
                            Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    SemanticStatusPill(size, PillTone.SKY)
                }
            }

            // Visual Measurement Guide Chart
            Text("Visual Measurement Guide (UK / EU / CM)", style = MaterialTheme.typography.titleMedium)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("UK Size", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                        Text("EU Size", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                        Text("Foot Length", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                    }
                    listOf(
                        Triple("UK 7", "EU 41", "25.4 cm"),
                        Triple("UK 8", "EU 42.5", "26.2 cm"),
                        Triple("UK 9 ★", "EU 44", "27.1 cm"),
                        Triple("UK 10", "EU 45", "27.9 cm")
                    ).forEach { (uk, eu, cm) ->
                        val isRec = uk.startsWith(recommendedSize)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isRec) ext.emeraldBg else Color.Transparent)
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(uk, style = MaterialTheme.typography.labelMedium, color = if (isRec) ext.emeraldFg else MaterialTheme.colorScheme.onSurface)
                            Text(eu, style = MaterialTheme.typography.labelMedium, color = if (isRec) ext.emeraldFg else MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(cm, style = MaterialTheme.typography.labelMedium, color = if (isRec) ext.emeraldFg else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            SlickoEspressoButton(
                text = "Select Recommended Size ($recommendedSize)",
                onClick = {
                    onApplyRecommendedSize(recommendedSize)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("apply_recommended_size_button")
            )
        }
    }
}

@Composable
fun StickyMiniAddBar(
    visible: Boolean,
    product: Product,
    selectedSize: String,
    quantity: Int,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
    activePriceInr: Int = product.priceInr,
    activeImageUrl: String? = product.imageUrl
) {
    val ext = SlickoThemeTokens.extended
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)
        ) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        SlickoGlassFloatingBar(
            topCornerRadius = 20.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AsyncImage(
                    model = activeImageUrl ?: product.primaryDrawable,
                    placeholder = painterResource(id = product.primaryDrawable),
                    error = painterResource(id = product.primaryDrawable),
                    contentDescription = product.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatInr(activePriceInr * quantity),
                            style = TabularPriceStyle.copy(fontSize = 15.sp),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "• $selectedSize",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                val available = product.stockStatus != StockStatus.OUT_OF_STOCK
                SlickoEspressoButton(
                    text = if (available) "Add" else "Sold Out",
                    enabled = available,
                    onClick = onAddClick,
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("sticky_mini_add_button")
                )
            }
        }
    }
}
