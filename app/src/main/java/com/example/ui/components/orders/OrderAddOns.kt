package com.example.ui.components.orders

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.geo.GeoPoint
import com.example.data.geo.SlickoGeoEngine
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.ui.components.maps.SlickoInteractiveMap
import com.example.ui.components.maps.SlickoMapMode
import com.example.ui.theme.RatingGold
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle

@Composable
fun BengaluruRouteMapCard(
    order: Order,
    onMessageRider: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ext = SlickoThemeTokens.extended
    val deliveryOtp = rememberDeliveryOtp(order.orderNumber)

    val customCoords = remember(order.address.latitude, order.address.longitude) {
        val lat = order.address.latitude
        val lng = order.address.longitude
        if (lat != null && lng != null) GeoPoint(lat, lng) else null
    }
    val promise = remember(order.address.pinCode, customCoords) {
        SlickoGeoEngine.resolveDeliveryPromise(order.address.pinCode, customCoords)
    }
    val riderCoords = remember(promise, order.status) {
        if (order.status == OrderStatus.CANCELLED) {
            null
        } else {
            SlickoGeoEngine.interpolateRiderCoords(
                hub = promise.nearestHub.coords,
                doorstep = promise.customerCoords,
                status = order.status
            )
        }
    }
    val remainingKm = remember(riderCoords, promise) {
        if (riderCoords == null || order.status == OrderStatus.DELIVERED) {
            0.0
        } else {
            SlickoGeoEngine.calculateHaversineKm(riderCoords, promise.customerCoords).coerceAtLeast(0.2)
        }
    }
    val stopsAway = remember(order.status, remainingKm) {
        SlickoGeoEngine.stopsAwayForStatus(order.status, remainingKm)
    }

    val liveBadgeText = when (order.status) {
        OrderStatus.DELIVERED -> "Delivered at Doorstep"
        OrderStatus.CANCELLED -> "Shipment Cancelled"
        else -> {
            val stopLabel = if (stopsAway == 1) "1 stop away" else "$stopsAway stops away"
            "$stopLabel • ${remainingKm} km"
        }
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
            .fillMaxWidth()
            .testTag("bengaluru_route_map_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header row: Route Title + 4-Digit Delivery OTP
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.TwoWheeler,
                        contentDescription = null,
                        tint = ext.emeraldFg,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "Bengaluru Live Tracking",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${promise.nearestHub.name} → ${order.address.locality} ${order.address.pinCode}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    color = RatingGold,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.testTag("delivery_otp_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Key,
                            contentDescription = null,
                            tint = Color(0xFF1C1917),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "OTP: $deliveryOtp",
                            color = Color(0xFF1C1917),
                            style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        )
                    }
                }
            }

            // Live Interactive Vector Map: Hub -> Live Rider -> Doorstep
            SlickoInteractiveMap(
                mode = SlickoMapMode.LIVE_TRACKING,
                height = 178.dp,
                customerCoords = promise.customerCoords,
                hub = promise.nearestHub,
                riderCoords = riderCoords,
                topLeftBadge = liveBadgeText,
                topRightBadge = if (promise.isExpress60MinEligible) "⚡ ~${promise.etaMinutes} min" else "Standard",
                interactive = false
            )

            // Route Telemetry Strip: Dark Store Hub & Doorstep Pin
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Storefront,
                        contentDescription = null,
                        tint = ext.emeraldFg,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${promise.nearestHub.code} (${promise.nearestHub.pinCode})",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = ext.emeraldFg,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${promise.distanceKm} km route",
                        style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        color = ext.emeraldFg
                    )
                }
            }

            // Rider Action Pills: Call Rider & Message Rider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.emeraldBg,
                    border = BorderStroke(1.dp, ext.emeraldFg.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("call_rider_pill")
                        .clickable {
                            val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919876543210"))
                            runCatching { context.startActivity(dial) }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 11.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Call Rider", color = ext.emeraldFg, style = MaterialTheme.typography.labelLarge)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("message_rider_pill")
                        .clickable { onMessageRider() }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 11.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.ChatBubbleOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Message Rider", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

private fun rememberDeliveryOtp(orderNumber: String): String {
    val hash = (orderNumber.hashCode().let { if (it < 0) -it else it } % 9000) + 1000
    return hash.toString()
}
