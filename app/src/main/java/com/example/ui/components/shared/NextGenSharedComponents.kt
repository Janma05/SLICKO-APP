package com.example.ui.components.shared

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Order
import com.example.data.model.PriceSniperRule
import com.example.data.model.Product
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularPriceStyle
import kotlin.math.roundToInt
import kotlin.math.sqrt

@Composable
fun ShakeToSupportDetector(
    onShakeDetected: () -> Unit
) {
    val context = LocalContext.current
    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        var lastShakeMs = 0L

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val values = event?.values ?: return
                val gX = values[0] / SensorManager.GRAVITY_EARTH
                val gY = values[1] / SensorManager.GRAVITY_EARTH
                val gZ = values[2] / SensorManager.GRAVITY_EARTH
                val gForce = sqrt(gX * gX + gY * gY + gZ * gZ)
                val now = System.currentTimeMillis()
                if (gForce > 2.65f && now - lastShakeMs > 2500L) {
                    lastShakeMs = now
                    onShakeDetected()
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (accelerometer != null) {
            sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShakeToSupportSheet(
    latestOrder: Order?,
    onOpenAiCopilot: () -> Unit,
    onOpenOrderTracking: (String) -> Unit,
    onScheduleCallback: () -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Shake-to-Support Resolver", style = MaterialTheme.typography.headlineMedium)
            }
            Text(
                text = if (latestOrder != null) "Need instant help with Order #${latestOrder.orderNumber} (${latestOrder.status.label})?"
                else "How can Slicko Bengaluru Concierge help you right now?",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (latestOrder != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onDismiss()
                            onOpenOrderTracking(latestOrder.orderNumber)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Track / Open-Box OTP for #${latestOrder.orderNumber}", style = MaterialTheme.typography.titleSmall)
                            Text(latestOrder.estimatedDelivery, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        SemanticStatusPill("Open", PillTone.EMERALD)
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onDismiss()
                        onOpenAiCopilot()
                    }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Resolve with Slicko AI Co-Pilot", style = MaterialTheme.typography.titleSmall)
                        Text("Instant coupon, sizing & order status resolution", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            SlickoEspressoButton(
                text = "Request 2-Min Bengaluru Callback",
                onClick = {
                    onScheduleCallback()
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shake_support_callback_button"),
                trailingIcon = {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            )
        }
    }
}

@Composable
fun OfflineSyncBanner(
    isOffline: Boolean,
    pendingCount: Int,
    onSyncNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    if (!isOffline && pendingCount == 0) return

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isOffline) ext.amberBg else ext.emeraldBg,
        border = BorderStroke(1.dp, if (isOffline) ext.amberFg.copy(alpha = 0.35f) else ext.emeraldFg.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("offline_sync_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (isOffline) Icons.Filled.CloudOff else Icons.Filled.CloudQueue,
                    contentDescription = null,
                    tint = if (isOffline) ext.amberFg else ext.emeraldFg,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isOffline) "Bengaluru Metro Offline Mode • $pendingCount cart update(s) cached"
                    else "$pendingCount queued cart update(s) ready to sync",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isOffline) ext.amberFg else ext.emeraldFg
                )
            }
            TextButton(onClick = onSyncNow) {
                Text("Sync Now")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriceSniperSheet(
    product: Product,
    existingRule: PriceSniperRule?,
    onSave: (targetPriceInr: Int, autoBuy: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val minTarget = (product.priceInr * 0.55).roundToInt().coerceAtLeast(299)
    val maxTarget = (product.priceInr - 50).coerceAtLeast(minTarget + 50)
    var targetSlider by remember(product.slug) {
        mutableFloatStateOf((existingRule?.targetPriceInr ?: ((product.priceInr * 0.85).roundToInt())).toFloat().coerceIn(minTarget.toFloat(), maxTarget.toFloat()))
    }
    var autoBuyEnabled by remember(product.slug) {
        mutableStateOf(existingRule?.autoBuyViaUpiAutoPay ?: false)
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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.GpsFixed, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Price-Drop Sniper Watchlist", style = MaterialTheme.typography.headlineMedium)
            }
            Text(
                text = "${product.title} • Current Price: ${formatInr(product.priceInr)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Your Target Price", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = formatInr(targetSlider.roundToInt()),
                    style = TabularPriceStyle.copy(fontSize = 20.sp, fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Slider(
                value = targetSlider,
                onValueChange = { targetSlider = it },
                valueRange = minTarget.toFloat()..maxTarget.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("1-Tap Auto-Buy via UPI AutoPay", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Auto-place order immediately when a flash drop hits your target",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = autoBuyEnabled,
                    onCheckedChange = { autoBuyEnabled = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
                )
            }

            Spacer(modifier = Modifier.size(2.dp))

            SlickoEspressoButton(
                text = if (autoBuyEnabled) "Arm Auto-Buy Sniper at ${formatInr(targetSlider.roundToInt())}"
                else "Set Price Alert at ${formatInr(targetSlider.roundToInt())}",
                onClick = {
                    onSave(targetSlider.roundToInt(), autoBuyEnabled)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("confirm_price_sniper_button")
            )
        }
    }
}
