package com.example.ui.components.maps

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TwoWheeler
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.geo.DarkStoreHub
import com.example.data.geo.GeoPoint
import com.example.data.geo.PinDemandCluster
import com.example.data.geo.SlickoGeoEngine
import com.example.ui.theme.RatingGold
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoEmeraldBright
import com.example.ui.theme.SlickoEspresso
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle

enum class SlickoMapMode {
    PIN_PICKER,
    LIVE_TRACKING,
    ADMIN_HEATMAP
}

@Composable
fun SlickoInteractiveMap(
    mode: SlickoMapMode,
    modifier: Modifier = Modifier,
    height: Dp = 210.dp,
    customerCoords: GeoPoint = GeoPoint(12.9296, 77.5844),
    hub: DarkStoreHub = SlickoGeoEngine.darkStoreHubs.first(),
    riderCoords: GeoPoint? = null,
    demandClusters: List<PinDemandCluster> = SlickoGeoEngine.adminDemandClusters,
    selectedClusterPin: String? = null,
    topLeftBadge: String? = null,
    topRightBadge: String? = null,
    interactive: Boolean = (mode == SlickoMapMode.PIN_PICKER),
    onPinMoved: (GeoPoint) -> Unit = {},
    onSelectCluster: (PinDemandCluster) -> Unit = {}
) {
    val ext = SlickoThemeTokens.extended
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f || isSystemInDarkTheme()
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    val pulseTransition = rememberInfiniteTransition(label = "geoPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.65f,
        animationSpec = infiniteRepeatable(tween(1150), RepeatMode.Reverse),
        label = "pulseScale"
    )

    val mapBgColors = if (isDark) {
        listOf(Color(0xFF0C1814), Color(0xFF12231D), Color(0xFF172721))
    } else {
        listOf(Color(0xFFF3EFE8), Color(0xFFEBE5DA), Color(0xFFE4DDD1))
    }
    val roadColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFF8C7D6B).copy(alpha = 0.22f)
    val arterialRoadColor = if (isDark) Color(0xFF28A77E).copy(alpha = 0.16f) else Color(0xFF0F6B4E).copy(alpha = 0.16f)
    val parkTint = if (isDark) Color(0xFF0F6B4E).copy(alpha = 0.18f) else Color(0xFF0F6B4E).copy(alpha = 0.11f)
    val lakeTint = if (isDark) Color(0xFF0369A1).copy(alpha = 0.22f) else Color(0xFF0284C7).copy(alpha = 0.14f)

    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .testTag("slicko_interactive_map_${mode.name.lowercase()}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(mapBgColors))
                .onSizeChanged { canvasSize = it }
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(mode, interactive, demandClusters) {
                        if (mode == SlickoMapMode.PIN_PICKER && interactive) {
                            detectTapGestures { offset ->
                                if (canvasSize.width > 0 && canvasSize.height > 0) {
                                    val pt = SlickoGeoEngine.canvasFractionToCoords(
                                        nx = offset.x / canvasSize.width.toFloat(),
                                        ny = offset.y / canvasSize.height.toFloat()
                                    )
                                    onPinMoved(pt)
                                }
                            }
                        } else if (mode == SlickoMapMode.ADMIN_HEATMAP) {
                            detectTapGestures { offset ->
                                if (canvasSize.width > 0 && canvasSize.height > 0) {
                                    val clicked = demandClusters.minByOrNull { cluster ->
                                        val (nx, ny) = SlickoGeoEngine.normalizeToCanvas(cluster.coords)
                                        val cx = nx * canvasSize.width
                                        val cy = ny * canvasSize.height
                                        (Offset(cx, cy) - offset).getDistance()
                                    }
                                    if (clicked != null) onSelectCluster(clicked)
                                }
                            }
                        }
                    }
                    .pointerInput(mode, interactive) {
                        if (mode == SlickoMapMode.PIN_PICKER && interactive) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                if (canvasSize.width > 0 && canvasSize.height > 0) {
                                    val pt = SlickoGeoEngine.canvasFractionToCoords(
                                        nx = change.position.x / canvasSize.width.toFloat(),
                                        ny = change.position.y / canvasSize.height.toFloat()
                                    )
                                    onPinMoved(pt)
                                }
                            }
                        }
                    }
            ) {
                val w = size.width
                val h = size.height

                // Bengaluru green spaces & lakes (Lalbagh / Cubbon / Bellandur stylized patches)
                drawCircle(parkTint, radius = w * 0.11f, center = Offset(w * 0.36f, h * 0.56f))
                drawCircle(parkTint, radius = w * 0.08f, center = Offset(w * 0.43f, h * 0.30f))
                drawCircle(lakeTint, radius = w * 0.09f, center = Offset(w * 0.68f, h * 0.65f))

                // Street grid
                for (i in 1..5) {
                    drawLine(roadColor, Offset(0f, h * i / 6f), Offset(w, h * i / 6f), 1.dp.toPx())
                }
                for (i in 1..6) {
                    drawLine(roadColor, Offset(w * i / 7f, 0f), Offset(w * i / 7f, h), 1.dp.toPx())
                }
                // Ring Road & Arterial Corridors (ORR + Mysore Rd + Bannerghatta Rd)
                val ringRoad = Path().apply {
                    moveTo(w * 0.04f, h * 0.72f)
                    quadraticTo(w * 0.42f, h * 0.16f, w * 0.95f, h * 0.38f)
                }
                drawPath(ringRoad, arterialRoadColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                val southCorridor = Path().apply {
                    moveTo(w * 0.16f, h * 0.94f)
                    quadraticTo(w * 0.46f, h * 0.58f, w * 0.88f, h * 0.76f)
                }
                drawPath(southCorridor, arterialRoadColor, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))

                when (mode) {
                    SlickoMapMode.PIN_PICKER -> {
                        // Draw all 4 Dark-Store Hubs + 6.5 km Express Radius Rings
                        SlickoGeoEngine.darkStoreHubs.forEach { ds ->
                            val (hx, hy) = SlickoGeoEngine.normalizeToCanvas(ds.coords)
                            val hubPos = Offset(hx * w, hy * h)
                            val isNearest = ds.code == hub.code
                            drawCircle(
                                color = if (isNearest) SlickoEmerald.copy(alpha = 0.18f) else SlickoEmerald.copy(alpha = 0.07f),
                                radius = w * 0.14f,
                                center = hubPos
                            )
                            drawCircle(
                                color = if (isNearest) SlickoEmerald.copy(alpha = 0.55f) else SlickoEmerald.copy(alpha = 0.25f),
                                radius = w * 0.14f,
                                center = hubPos,
                                style = Stroke(width = 1.2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
                            )
                            drawCircle(
                                color = if (isNearest) SlickoEmerald else SlickoEmerald.copy(alpha = 0.6f),
                                radius = 5.5.dp.toPx(),
                                center = hubPos
                            )
                        }

                        // Dashed connection line from nearest hub to dropped doorstep pin
                        val (hx, hy) = SlickoGeoEngine.normalizeToCanvas(hub.coords)
                        val (cx, cy) = SlickoGeoEngine.normalizeToCanvas(customerCoords)
                        val hubPos = Offset(hx * w, hy * h)
                        val pinPos = Offset(cx * w, cy * h)

                        drawLine(
                            color = SlickoEmerald,
                            start = hubPos,
                            end = pinPos,
                            strokeWidth = 2.5.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                        )

                        // Pulsing Doorstep Pin
                        drawCircle(
                            color = SlickoEspresso.copy(alpha = 0.22f),
                            radius = 15.dp.toPx() * pulseScale,
                            center = pinPos
                        )
                        drawCircle(color = Color.White, radius = 9.dp.toPx(), center = pinPos)
                        drawCircle(color = SlickoEspresso, radius = 6.dp.toPx(), center = pinPos)
                    }

                    SlickoMapMode.LIVE_TRACKING -> {
                        val (hx, hy) = SlickoGeoEngine.normalizeToCanvas(hub.coords)
                        val (cx, cy) = SlickoGeoEngine.normalizeToCanvas(customerCoords)
                        val hubPos = Offset(hx * w, hy * h)
                        val doorstepPos = Offset(cx * w, cy * h)
                        val riderPt = riderCoords ?: SlickoGeoEngine.interpolateRiderCoords(
                            hub.coords,
                            customerCoords,
                            com.example.data.model.OrderStatus.OUT_FOR_DELIVERY
                        )
                        val (rx, ry) = SlickoGeoEngine.normalizeToCanvas(riderPt)
                        val riderPos = Offset(rx * w, ry * h)

                        val ctrl = Offset((hubPos.x + doorstepPos.x) / 2f, minOf(hubPos.y, doorstepPos.y) - h * 0.14f)
                        val routePath = Path().apply {
                            moveTo(hubPos.x, hubPos.y)
                            quadraticTo(ctrl.x, ctrl.y, doorstepPos.x, doorstepPos.y)
                        }
                        drawPath(
                            path = routePath,
                            color = if (isDark) Color.White.copy(alpha = 0.28f) else Color(0xFF3B261D).copy(alpha = 0.25f),
                            style = Stroke(
                                width = 3.dp.toPx(),
                                cap = StrokeCap.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                            )
                        )
                        // Active emerald traveled line Hub -> Rider
                        drawLine(
                            color = SlickoEmeraldBright,
                            start = hubPos,
                            end = riderPos,
                            strokeWidth = 4.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        // Hub Marker
                        drawCircle(color = Color.White, radius = 7.dp.toPx(), center = hubPos)
                        drawCircle(color = SlickoEmerald, radius = 5.dp.toPx(), center = hubPos)
                        // Doorstep Marker
                        drawCircle(color = Color.White, radius = 7.dp.toPx(), center = doorstepPos)
                        drawCircle(color = SlickoEspresso, radius = 5.dp.toPx(), center = doorstepPos)
                        // Live Pulsing Rider Marker
                        drawCircle(
                            color = RatingGold.copy(alpha = 0.30f),
                            radius = 14.dp.toPx() * pulseScale,
                            center = riderPos
                        )
                        drawCircle(color = RatingGold, radius = 6.5.dp.toPx(), center = riderPos)
                    }

                    SlickoMapMode.ADMIN_HEATMAP -> {
                        // Dark-Store Express 60-Min coverage rings
                        SlickoGeoEngine.darkStoreHubs.forEach { ds ->
                            val (hx, hy) = SlickoGeoEngine.normalizeToCanvas(ds.coords)
                            val pos = Offset(hx * w, hy * h)
                            drawCircle(
                                color = SlickoEmerald.copy(alpha = 0.13f),
                                radius = w * 0.16f,
                                center = pos
                            )
                            drawCircle(
                                color = SlickoEmerald.copy(alpha = 0.45f),
                                radius = w * 0.16f,
                                center = pos,
                                style = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
                            )
                        }
                        // Demand Heat Clusters sized by activeOrders
                        demandClusters.forEach { cluster ->
                            val (cx, cy) = SlickoGeoEngine.normalizeToCanvas(cluster.coords)
                            val center = Offset(cx * w, cy * h)
                            val intensity = (cluster.activeOrders / 190f).coerceIn(0.35f, 1.0f)
                            val selected = selectedClusterPin == cluster.pinCode
                            val baseColor = when {
                                cluster.activeOrders >= 150 -> Color(0xFFDC2626)
                                cluster.activeOrders >= 110 -> Color(0xFFD97706)
                                else -> SlickoEmerald
                            }
                            drawCircle(
                                color = baseColor.copy(alpha = if (selected) 0.35f else 0.22f),
                                radius = (18f + intensity * 18f).dp.toPx() * if (selected) pulseScale else 1f,
                                center = center
                            )
                            drawCircle(
                                color = baseColor,
                                radius = (6f + intensity * 5f).dp.toPx(),
                                center = center
                            )
                            if (selected) {
                                drawCircle(
                                    color = Color.White,
                                    radius = (9f + intensity * 5f).dp.toPx(),
                                    center = center,
                                    style = Stroke(width = 2.dp.toPx())
                                )
                            }
                        }
                    }
                }
            }

            // Top Left & Top Right Floating Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (topLeftBadge != null) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFF0F261E).copy(alpha = 0.86f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = when (mode) {
                                    SlickoMapMode.PIN_PICKER -> Icons.Filled.LocationOn
                                    SlickoMapMode.LIVE_TRACKING -> Icons.Filled.TwoWheeler
                                    SlickoMapMode.ADMIN_HEATMAP -> Icons.Filled.Storefront
                                },
                                contentDescription = null,
                                tint = SlickoEmeraldBright,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = topLeftBadge,
                                style = TabularNumericStyle.copy(fontSize = 10.sp),
                                color = Color.White
                            )
                        }
                    }
                } else {
                    Box(Modifier.size(1.dp))
                }

                if (topRightBadge != null) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = RatingGold
                    ) {
                        Text(
                            text = topRightBadge,
                            style = TabularNumericStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFF1C1917),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Bottom Legend Strip
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = when (mode) {
                        SlickoMapMode.PIN_PICKER -> if (interactive) "Tap or drag map to fine-tune doorstep pin" else "${hub.name} → Doorstep (${String.format("%.1f", SlickoGeoEngine.calculateHaversineKm(hub.coords, customerCoords))} km)"
                        SlickoMapMode.LIVE_TRACKING -> "${hub.name} → Live Rider → Doorstep"
                        SlickoMapMode.ADMIN_HEATMAP -> "Tap any Bengaluru PIN cluster • Dashed = 6.5km Express"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }
    }
}
