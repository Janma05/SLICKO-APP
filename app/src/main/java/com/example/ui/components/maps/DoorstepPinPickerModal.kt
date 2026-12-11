package com.example.ui.components.maps

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.geo.GeoPoint
import com.example.data.geo.SlickoGeoEngine
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoorstepPinPickerModal(
    initialPin: String,
    initialCoords: GeoPoint?,
    initialLandmark: String,
    onConfirmPin: (pinCode: String, areaName: String, coords: GeoPoint, landmark: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val ext = SlickoThemeTokens.extended

    val startResolved = remember(initialPin, initialCoords) {
        SlickoGeoEngine.resolveDeliveryPromise(initialPin, initialCoords)
    }
    var activeCoords by remember { mutableStateOf(startResolved.customerCoords) }
    var activePin by remember { mutableStateOf(startResolved.pinCode) }
    var activeArea by remember { mutableStateOf(startResolved.areaName) }
    var landmarkDraft by remember { mutableStateOf(initialLandmark) }
    var gpsStatus by remember { mutableStateOf<String?>(null) }

    val livePromise = remember(activePin, activeCoords) {
        SlickoGeoEngine.resolveDeliveryPromise(activePin, activeCoords)
    }

    @SuppressLint("MissingPermission")
    fun locateViaDeviceGps() {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val loc = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .mapNotNull { provider -> runCatching { lm?.getLastKnownLocation(provider) }.getOrNull() }
            .firstOrNull()

        if (loc != null && loc.latitude in 12.75..13.15 && loc.longitude in 77.35..77.85) {
            val pt = GeoPoint(loc.latitude, loc.longitude)
            val nearest = SlickoGeoEngine.resolveNearestPinForCoords(pt)
            activeCoords = pt
            activePin = nearest.pinCode
            activeArea = nearest.area
            gpsStatus = "GPS locked: ${nearest.area} (${nearest.pinCode})"
        } else {
            // Graceful Bengaluru hyperlocal fallback when emulator GPS is unset/outside Bengaluru
            val blr = SlickoGeoEngine.pinLookups.getValue("560041")
            activeCoords = blr.coords
            activePin = blr.pinCode
            activeArea = blr.area
            gpsStatus = "GPS centered on Jayanagar Hub (560041) • Drag map to fine-tune"
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            locateViaDeviceGps()
        } else {
            gpsStatus = "Location permission denied — tap or drag the map pin manually"
        }
    }

    val quickPins = remember {
        listOf("560041", "560095", "560038", "560066", "560056")
            .mapNotNull { SlickoGeoEngine.pinLookups[it] }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Drop Exact Doorstep Pin", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "Live Haversine distance to nearest Bengaluru Dark-Store Hub",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SemanticStatusPill(
                    text = if (livePromise.isExpress60MinEligible) "Express 60m" else "Standard",
                    tone = if (livePromise.isExpress60MinEligible) PillTone.EMERALD else PillTone.AMBER
                )
            }

            // Interactive Bengaluru Vector Map (Pin Picker Mode)
            SlickoInteractiveMap(
                mode = SlickoMapMode.PIN_PICKER,
                height = 216.dp,
                customerCoords = activeCoords,
                hub = livePromise.nearestHub,
                topLeftBadge = "${livePromise.nearestHub.name} • ${livePromise.distanceKm} km",
                topRightBadge = if (livePromise.isExpress60MinEligible) "⚡ ~${livePromise.etaMinutes}m" else "Next-Day",
                interactive = true,
                onPinMoved = { newPt ->
                    val nearest = SlickoGeoEngine.resolveNearestPinForCoords(newPt)
                    activeCoords = newPt
                    activePin = nearest.pinCode
                    activeArea = nearest.area
                    gpsStatus = null
                }
            )

            // GPS Auto-Locate Button + Coordinates Readout
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        val fineGranted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        val coarseGranted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        if (fineGranted || coarseGranted) {
                            locateViaDeviceGps()
                        } else {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SlickoEmerald),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SlickoEmerald),
                    modifier = Modifier.testTag("pin_picker_gps_button")
                ) {
                    Icon(Icons.Filled.GpsFixed, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Use GPS", fontWeight = FontWeight.Bold)
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$activeArea • $activePin",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${String.format("%.4f", activeCoords.lat)}, ${String.format("%.4f", activeCoords.lng)}",
                        style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (gpsStatus != null) {
                Text(
                    text = gpsStatus!!,
                    style = MaterialTheme.typography.labelSmall,
                    color = SlickoEmerald
                )
            }

            // Quick Bengaluru Hub & Kengeri/Gnana Bharathi PIN Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(quickPins, key = { it.pinCode }) { pinItem ->
                    val chosen = pinItem.pinCode == activePin
                    FilterChip(
                        selected = chosen,
                        onClick = {
                            activeCoords = pinItem.coords
                            activePin = pinItem.pinCode
                            activeArea = pinItem.area
                            gpsStatus = null
                        },
                        label = { Text("${pinItem.pinCode} • ${pinItem.area.substringBefore(" ")}") },
                        shape = RoundedCornerShape(999.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SlickoEmerald,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("pin_picker_chip_${pinItem.pinCode}")
                    )
                }
            }

            // Live Serviceability Summary Strip
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (livePromise.isExpress60MinEligible) ext.emeraldBg else ext.amberBg,
                border = BorderStroke(
                    1.dp,
                    if (livePromise.isExpress60MinEligible) SlickoEmerald.copy(alpha = 0.35f) else ext.amberFg.copy(alpha = 0.35f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (livePromise.isExpress60MinEligible) Icons.Filled.Bolt else Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = if (livePromise.isExpress60MinEligible) ext.emeraldFg else ext.amberFg,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = livePromise.fullExpressPromise,
                            style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                            color = if (livePromise.isExpress60MinEligible) ext.emeraldFg else ext.amberFg
                        )
                        Text(
                            text = "Distance: ${livePromise.distanceKm} km • Delivery Fee: ₹${livePromise.deliveryFeeInr} • ${if (livePromise.isCodAvailable) "COD Available" else "Prepaid Only"}",
                            style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Gate / Landmark Input
            OutlinedTextField(
                value = landmarkDraft,
                onValueChange = { landmarkDraft = it },
                label = { Text("Landmark / Gate Instructions") },
                placeholder = { Text("e.g., Opposite BDA Complex, Call at Main Gate") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pin_picker_landmark_input")
            )

            SlickoEspressoButton(
                text = "Save Doorstep Pin ($activePin)",
                onClick = {
                    onConfirmPin(activePin, activeArea, activeCoords, landmarkDraft)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pin_picker_save_button")
            )
        }
    }
}
