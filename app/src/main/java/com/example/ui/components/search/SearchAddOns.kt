package com.example.ui.components.search

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.Product
import com.example.data.model.formatInr
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoEmeraldBright
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarcodeLensSheet(
    onBarcodeMatched: (productSlug: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = LocalHapticFeedback.current
    val ext = SlickoThemeTokens.extended

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "laserSweep")
    val laserProgress by infiniteTransition.animateFloat(
        initialValue = 0.12f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laserY"
    )

    var activeMode by remember { mutableStateOf("barcode") } // "barcode" | "visual"
    var visualMatchedMessage by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            visualMatchedMessage = "Matched photo to Slicko Vault • Top similarity: Nike Air Force 1 (96% match)"
        }
    }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (activeMode == "barcode") Icons.Filled.QrCodeScanner else Icons.Filled.ImageSearch,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text("Slicko Visual & Barcode Lens", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = if (activeMode == "barcode") "Scan in-store barcode for instant Slicko price match"
                        else "Upload a photo or tap a style to find visual matches",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Mode Toggle: Barcode Scanner | Visual Style Match
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = activeMode == "barcode",
                    onClick = { activeMode = "barcode" },
                    label = { Text("Barcode Price Match") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.weight(1f).testTag("lens_mode_barcode")
                )
                FilterChip(
                    selected = activeMode == "visual",
                    onClick = { activeMode = "visual" },
                    label = { Text("Visual Style Match") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.weight(1f).testTag("lens_mode_visual")
                )
            }

            // Camera Preview + Emerald Corner-Bracket Reticle
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF0E1512)),
                contentAlignment = Alignment.Center
            ) {
                if (hasCameraPermission) {
                    AndroidView(
                        factory = { ctx ->
                            val previewView = PreviewView(ctx)
                            val providerFuture = ProcessCameraProvider.getInstance(ctx)
                            providerFuture.addListener({
                                runCatching {
                                    val cameraProvider = providerFuture.get()
                                    val preview = Preview.Builder().build().also {
                                        it.surfaceProvider = previewView.surfaceProvider
                                    }
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        CameraSelector.DEFAULT_BACK_CAMERA,
                                        preview
                                    )
                                }
                            }, ContextCompat.getMainExecutor(ctx))
                            previewView
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.65f),
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "Camera preview requires permission.\nYou can grant access or test with simulated barcode scan below.",
                            color = Color.White.copy(alpha = 0.78f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                // Emerald Corner-Bracket Reticle & Scanning Beam
                Canvas(modifier = Modifier.fillMaxSize().padding(28.dp)) {
                    val bracketLen = 34.dp.toPx()
                    val stroke = 4.dp.toPx()
                    val w = size.width
                    val h = size.height

                    // Top-Left
                    drawLine(SlickoEmeraldBright, Offset(0f, 0f), Offset(bracketLen, 0f), stroke, StrokeCap.Round)
                    drawLine(SlickoEmeraldBright, Offset(0f, 0f), Offset(0f, bracketLen), stroke, StrokeCap.Round)
                    // Top-Right
                    drawLine(SlickoEmeraldBright, Offset(w, 0f), Offset(w - bracketLen, 0f), stroke, StrokeCap.Round)
                    drawLine(SlickoEmeraldBright, Offset(w, 0f), Offset(w, bracketLen), stroke, StrokeCap.Round)
                    // Bottom-Left
                    drawLine(SlickoEmeraldBright, Offset(0f, h), Offset(bracketLen, h), stroke, StrokeCap.Round)
                    drawLine(SlickoEmeraldBright, Offset(0f, h), Offset(0f, h - bracketLen), stroke, StrokeCap.Round)
                    // Bottom-Right
                    drawLine(SlickoEmeraldBright, Offset(w, h), Offset(w - bracketLen, h), stroke, StrokeCap.Round)
                    drawLine(SlickoEmeraldBright, Offset(w, h), Offset(w, h - bracketLen), stroke, StrokeCap.Round)

                    // Laser line
                    val y = h * laserProgress
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, SlickoEmeraldBright, Color.White, SlickoEmeraldBright, Color.Transparent)
                        ),
                        start = Offset(8f, y),
                        end = Offset(w - 8f, y),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            if (activeMode == "barcode") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.emeraldBg,
                    border = BorderStroke(1.dp, ext.emeraldFg.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("In-Store Price Beat", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ext.emeraldFg)
                            Text("Retail MRP ₹5,999 → Slicko ₹2,499", style = TabularNumericStyle.copy(fontSize = 13.sp), color = ext.emeraldFg)
                        }
                        Text("Save ₹3,500", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = ext.emeraldFg)
                    }
                }

                SlickoEspressoButton(
                    text = "Scan Barcode Match (Nike AF1 • ₹2,499)",
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onBarcodeMatched("nike-air-force-1")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("simulate_barcode_scan_button")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onBarcodeMatched("boat-airdopes-141")
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("boAt 141 • ₹1,299", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onBarcodeMatched("skybags-urban-backpack")
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Skybags • ₹1,499", style = MaterialTheme.typography.labelMedium)
                    }
                }
            } else {
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("visual_pick_photo_button")
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Pick Photo from Gallery to Match Style")
                }

                if (visualMatchedMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ext.emeraldBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onBarcodeMatched("nike-air-force-1") }
                    ) {
                        Text(
                            text = "${visualMatchedMessage!!} — Tap to view →",
                            color = ext.emeraldFg,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Text("Instant Visual Style Matches:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onBarcodeMatched("nike-air-force-1") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("White Kicks", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = { onBarcodeMatched("levis-terracotta-overshirt") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Earth Linen", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = { onBarcodeMatched("boat-airdopes-141") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("TWS Audio", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VoiceSearchSheet(
    onVoiceQueryParsed: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val ext = SlickoThemeTokens.extended

    var isListening by remember { mutableStateOf(false) }
    var liveTranscript by remember { mutableStateOf("Hold the mic & speak naturally...") }

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    val audioPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
    }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(Unit) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                liveTranscript = "Listening..."
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListening = false }
            override fun onError(error: Int) {
                isListening = false
                liveTranscript = "Try a sample voice command below"
            }
            override fun onResults(results: Bundle?) {
                isListening = false
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!spoken.isNullOrBlank()) {
                    liveTranscript = spoken
                    onVoiceQueryParsed(spoken)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!partial.isNullOrBlank()) liveTranscript = partial
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose { speechRecognizer?.destroy() }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "voiceWaves")
    val barPhases = List(7) { idx ->
        infiniteTransition.animateFloat(
            initialValue = 0.25f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 360 + (idx * 70), easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "wave_$idx"
        )
    }

    val samplePrompts = listOf(
        "Running shoes under ₹3,000 in UK 9",
        "Wireless earbuds with fast charging",
        "Puma UK 8",
        "Beauty serum under ₹1,000"
    )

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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Voice-to-Cart Search", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = liveTranscript,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isListening) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Animated Waveform Bars
            Row(
                modifier = Modifier.height(48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                barPhases.forEachIndexed { idx, anim ->
                    val factor = if (isListening) anim.value else 0.22f + ((idx % 3) * 0.08f)
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .height((44 * factor).dp)
                            .clip(CircleShape)
                            .background(if (isListening) SlickoEmerald else MaterialTheme.colorScheme.outlineVariant)
                    )
                }
            }

            // Press-and-Hold Mic Orb
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(if (isListening) SlickoEmeraldBright else SlickoEmerald)
                    .testTag("voice_hold_mic_button")
                    .pointerInput(hasAudioPermission) {
                        detectTapGestures(
                            onPress = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (!hasAudioPermission) {
                                    audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    return@detectTapGestures
                                }
                                isListening = true
                                liveTranscript = "Listening... speak your filter"
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale("en", "IN"))
                                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                                }
                                runCatching { speechRecognizer?.startListening(intent) }
                                tryAwaitRelease()
                                isListening = false
                                runCatching { speechRecognizer?.stopListening() }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Mic,
                    contentDescription = "Hold to speak",
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }

            Text(
                text = "Hold mic or tap a smart voice query:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                samplePrompts.forEach { phrase ->
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, ext.border),
                        modifier = Modifier
                            .testTag("voice_sample_${phrase.take(10).lowercase().replace(" ", "_")}")
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onVoiceQueryParsed(phrase)
                            }
                    ) {
                        Text(
                            text = "“$phrase”",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PriceHistogramFilter(
    allProducts: List<Product>,
    minPrice: Int,
    maxPrice: Int,
    onRangeChange: (min: Int, max: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val buckets = 8
    val maxScale = 10000f
    val bucketWidth = maxScale / buckets
    val counts = remember(allProducts) {
        IntArray(buckets) { idx ->
            val low = (idx * bucketWidth).toInt()
            val high = ((idx + 1) * bucketWidth).toInt()
            allProducts.count { it.priceInr in low..high }
        }
    }
    val maxCount = (counts.maxOrNull() ?: 1).coerceAtLeast(1)
    val matchingCount = allProducts.count { it.priceInr in minPrice..maxPrice }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${formatInr(minPrice)} – ${if (maxPrice >= 10000) "₹9,999+" else formatInr(maxPrice)}",
                style = TabularNumericStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "$matchingCount products in range",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Miniature vertical bar-chart histogram
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            counts.forEachIndexed { idx, count ->
                val low = (idx * bucketWidth).toInt()
                val high = ((idx + 1) * bucketWidth).toInt()
                val inSelection = high >= minPrice && low <= maxPrice
                val heightFraction = ((count.toFloat() / maxCount.toFloat()) * 0.85f + 0.15f).coerceIn(0.15f, 1f)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height((50 * heightFraction).dp)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(
                            if (inSelection) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                )
            }
        }

        RangeSlider(
            value = minPrice.toFloat().coerceIn(0f, maxScale)..maxPrice.toFloat().coerceIn(0f, maxScale),
            onValueChange = { range ->
                val snappedMin = (range.start / 250f).roundToInt() * 250
                val snappedMax = (range.endInclusive / 250f).roundToInt() * 250
                onRangeChange(snappedMin.coerceIn(0, 9500), snappedMax.coerceIn(500, 10000))
            },
            valueRange = 0f..maxScale,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("price_histogram_slider")
        )
    }
}
