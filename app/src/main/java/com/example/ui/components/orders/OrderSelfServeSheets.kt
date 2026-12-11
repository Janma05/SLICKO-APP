package com.example.ui.components.orders

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Order
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SizeExchangeSheet(
    order: Order,
    onConfirm: (itemTitle: String, newSize: String) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    val primaryItem = order.items.firstOrNull()
    val isFootwear = primaryItem?.variantLabel?.contains("UK", ignoreCase = true) == true
    val sizeOptions = if (isFootwear) {
        listOf("UK 6", "UK 7", "UK 8", "UK 9", "UK 10", "UK 11")
    } else {
        listOf("S", "M", "L", "XL", "XXL")
    }
    var selectedSize by remember { mutableStateOf(sizeOptions.getOrElse(2) { sizeOptions.first() }) }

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
                Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Free Instant Size Exchange", style = MaterialTheme.typography.headlineMedium)
            }

            if (primaryItem != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, ext.border)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = primaryItem.drawableRes),
                            contentDescription = primaryItem.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(primaryItem.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Current: ${primaryItem.variantLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Text("Select Replacement Size", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                sizeOptions.forEach { size ->
                    val chosen = selectedSize == size
                    FilterChip(
                        selected = chosen,
                        onClick = { selectedSize = size },
                        label = { Text(size) },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ext.emeraldBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Our Bengaluru rider delivers size $selectedSize and picks up your old pair in one doorstep visit — ₹0 fee.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.emeraldFg
                    )
                }
            }

            SlickoEspressoButton(
                text = "Confirm Free Size Exchange",
                onClick = {
                    onConfirm(primaryItem?.title ?: "Order Item", selectedSize)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("confirm_size_exchange_button")
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReturnPickupSheet(
    order: Order,
    onConfirm: (reason: String, slot: String) -> Unit,
    onDismiss: () -> Unit,
    onConfirmSplit: ((isReplacement: Boolean, reason: String, replacementVariant: String, refundMode: String, slot: String) -> Unit)? = null
) {
    val ext = SlickoThemeTokens.extended
    val primaryItem = order.items.firstOrNull()
    val isSareeOrEthnic = primaryItem?.title?.contains("Saree", ignoreCase = true) == true ||
        primaryItem?.title?.contains("Kurta", ignoreCase = true) == true ||
        primaryItem?.title?.contains("Lehenga", ignoreCase = true) == true
    val isFootwear = primaryItem?.variantLabel?.contains("UK", ignoreCase = true) == true

    val replacementOptions = remember(primaryItem?.title, primaryItem?.variantLabel) {
        when {
            isSareeOrEthnic -> listOf("Royal Crimson Gold", "Peacock Emerald Zari", "Ivory Temple Border", "Deep Maroon Brocade")
            isFootwear -> listOf("UK 6", "UK 7", "UK 8", "UK 9", "UK 10", "UK 11")
            else -> listOf("S", "M", "L", "XL", "XXL")
        }
    }
    val refundModes = listOf(
        "Instant Smart Wallet Credit (On Pickup Scan)",
        "Original UPI / Bank Card (2–3 hrs)"
    )
    val reasons = listOf(
        "Size / Fit didn't match",
        "Prefer another shade / variant",
        "Item damaged or defective",
        "Received wrong item"
    )
    val slots = listOf(
        "Tomorrow • 9 AM – 12 PM",
        "Tomorrow • 2 PM – 5 PM",
        "Tomorrow • 5 PM – 8 PM"
    )

    var isReplacement by remember { mutableStateOf(true) }
    var selectedReplacement by remember(replacementOptions) { mutableStateOf(replacementOptions.first()) }
    var selectedRefundMode by remember { mutableStateOf(refundModes.first()) }
    var selectedReason by remember { mutableStateOf(reasons.first()) }
    var selectedSlot by remember { mutableStateOf(slots.last()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ext.glassSurfaceStrong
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.Autorenew, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Replace or Return Order", style = MaterialTheme.typography.headlineMedium)
            }

            Text(
                text = "Order #${order.orderNumber} • Value ${formatInr(order.totalInr)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Split Lifecycle Selector: Instant Replacement vs Return for Refund
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    true to "Instant Replacement",
                    false to "Return for Refund"
                ).forEach { (optionIsReplace, label) ->
                    val chosen = isReplacement == optionIsReplace
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
                        border = BorderStroke(
                            if (chosen) 1.5.dp else 1.dp,
                            if (chosen) MaterialTheme.colorScheme.primary else ext.border
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag(if (optionIsReplace) "split_mode_replacement" else "split_mode_refund")
                            .clickable { isReplacement = optionIsReplace }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (chosen) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (optionIsReplace) "₹0 doorstep swap" else "Wallet / UPI credit",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (chosen) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (isReplacement) {
                Text(
                    text = if (isSareeOrEthnic) "Choose Replacement Saree / Ethnic Shade" else "Choose Replacement Size",
                    style = MaterialTheme.typography.titleSmall
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    replacementOptions.forEach { variant ->
                        val chosen = selectedReplacement == variant
                        FilterChip(
                            selected = chosen,
                            onClick = { selectedReplacement = variant },
                            label = { Text(variant) },
                            shape = RoundedCornerShape(10.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.background
                            )
                        )
                    }
                }
            } else {
                Text("Select Refund Destination", style = MaterialTheme.typography.titleSmall)
                refundModes.forEach { mode ->
                    val chosen = selectedRefundMode == mode
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (chosen) ext.emeraldBg else MaterialTheme.colorScheme.background,
                        border = BorderStroke(
                            if (chosen) 1.5.dp else 1.dp,
                            if (chosen) MaterialTheme.colorScheme.primary else ext.border
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedRefundMode = mode }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = mode,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (chosen) ext.emeraldFg else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (chosen) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            Text("Reason", style = MaterialTheme.typography.titleSmall)
            reasons.forEach { reason ->
                val chosen = selectedReason == reason
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (chosen) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.background,
                    border = BorderStroke(
                        if (chosen) 1.5.dp else 1.dp,
                        if (chosen) MaterialTheme.colorScheme.primary else ext.border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedReason = reason }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(reason, style = MaterialTheme.typography.bodyMedium)
                        if (chosen) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            Text("Doorstep Pickup Slot (${order.address.pinCode})", style = MaterialTheme.typography.titleSmall)
            slots.forEach { slot ->
                val chosen = selectedSlot == slot
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (chosen) ext.emeraldBg else MaterialTheme.colorScheme.background,
                    border = BorderStroke(
                        if (chosen) 1.5.dp else 1.dp,
                        if (chosen) MaterialTheme.colorScheme.primary else ext.border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedSlot = slot }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(slot, style = MaterialTheme.typography.titleSmall, color = if (chosen) ext.emeraldFg else MaterialTheme.colorScheme.onSurface)
                        if (chosen) SemanticStatusPill("Selected", PillTone.EMERALD)
                    }
                }
            }

            // Doorstep Pickup Pin Confirmation Mini-Map (Returns & Saree Colour Exchanges)
            val pickupPromise = remember(order.address.pinCode, order.address.latitude, order.address.longitude) {
                val customCoords = if (order.address.latitude != null && order.address.longitude != null) {
                    com.example.data.geo.GeoPoint(order.address.latitude, order.address.longitude)
                } else null
                com.example.data.geo.SlickoGeoEngine.resolveDeliveryPromise(order.address.pinCode, customCoords)
            }
            Text("Confirm Doorstep Pickup Pin", style = MaterialTheme.typography.titleSmall)
            com.example.ui.components.maps.SlickoInteractiveMap(
                mode = com.example.ui.components.maps.SlickoMapMode.PIN_PICKER,
                height = 126.dp,
                customerCoords = pickupPromise.customerCoords,
                hub = pickupPromise.nearestHub,
                topLeftBadge = "Pickup • ${order.address.locality} (${order.address.pinCode})",
                topRightBadge = "₹0 Pickup",
                interactive = false
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isReplacement) ext.emeraldBg else ext.skyBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isReplacement) {
                        "Instant Replacement: $selectedReplacement ships immediately from ${pickupPromise.nearestHub.name} upon rider scan — ₹0 extra fee."
                    } else {
                        "$selectedRefundMode: ${formatInr(order.totalInr)} credited automatically right after doorstep quality check."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isReplacement) ext.emeraldFg else ext.skyFg,
                    modifier = Modifier.padding(12.dp)
                )
            }

            SlickoEspressoButton(
                text = if (isReplacement) "Confirm Instant Replacement" else "Schedule Return & Refund",
                onClick = {
                    if (onConfirmSplit != null) {
                        onConfirmSplit(isReplacement, selectedReason, selectedReplacement, selectedRefundMode, selectedSlot)
                    } else {
                        onConfirm(selectedReason, selectedSlot)
                    }
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("confirm_return_pickup_button")
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GstInvoiceBottomSheet(
    order: Order?,
    orderNumber: String,
    onDismiss: () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    val context = LocalContext.current
    val totalInr = order?.totalInr ?: 0
    val gstInr = order?.gstInr ?: 0
    val cgstInr = gstInr / 2
    val sgstInr = gstInr - cgstInr
    val subtotalInr = order?.subtotalInr ?: totalInr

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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Tax Invoice (GST)", style = MaterialTheme.typography.headlineMedium)
                }
                SemanticStatusPill("Original", PillTone.EMERALD)
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Slicko Commerce Pvt. Ltd.", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "GSTIN: 29AABCS1429B1Z5 • Bengaluru, Karnataka (29)",
                        style = TabularNumericStyle.copy(fontSize = 12.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider(color = ext.border)
                    InvoiceRow("Invoice No.", "INV-$orderNumber")
                    InvoiceRow("Order Date", order?.placedDate ?: "Today")
                    InvoiceRow("Billed To", order?.address?.fullName?.ifBlank { "Slicko Customer" } ?: "Slicko Customer")
                    InvoiceRow(
                        "Ship To",
                        order?.address?.let { "${it.locality}, ${it.city} - ${it.pinCode}" } ?: "Bengaluru 560041"
                    )
                    HorizontalDivider(color = ext.border)

                    order?.items?.forEach { item ->
                        InvoiceRow(
                            label = "${item.title} ×${item.quantity}",
                            value = formatInr(item.unitPriceInr * item.quantity)
                        )
                    }

                    HorizontalDivider(color = ext.border)
                    InvoiceRow("Taxable Value", formatInr(subtotalInr))
                    InvoiceRow("CGST (9%)", formatInr(cgstInr))
                    InvoiceRow("SGST (9%)", formatInr(sgstInr))
                    if ((order?.couponDiscountInr ?: 0) > 0) {
                        InvoiceRow("Coupon Savings", "-${formatInr(order?.couponDiscountInr ?: 0)}")
                    }
                    HorizontalDivider(color = ext.border)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Grand Total (Incl. GST)", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = formatInr(totalInr),
                            style = TabularPriceStyle.copy(fontSize = 18.sp, fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            SlickoEspressoButton(
                text = "Share / Save GST Invoice",
                onClick = {
                    val invoiceText = buildString {
                        appendLine("SLICKO TAX INVOICE (GST)")
                        appendLine("Invoice: INV-$orderNumber")
                        appendLine("GSTIN: 29AABCS1429B1Z5")
                        appendLine("Billed To: ${order?.address?.fullName?.ifBlank { "Slicko Customer" } ?: "Slicko Customer"}")
                        order?.items?.forEach {
                            appendLine("• ${it.title} (${it.variantLabel}) x${it.quantity} — ${formatInr(it.unitPriceInr * it.quantity)}")
                        }
                        appendLine("CGST 9%: ${formatInr(cgstInr)} | SGST 9%: ${formatInr(sgstInr)}")
                        appendLine("Total Paid: ${formatInr(totalInr)} (${order?.paymentMethodLabel ?: "UPI"})")
                    }
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Slicko GST Invoice #$orderNumber")
                        putExtra(Intent.EXTRA_TEXT, invoiceText)
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "Save or Share GST Invoice"))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("share_gst_invoice_button"),
                trailingIcon = {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            )
        }
    }
}

@Composable
private fun InvoiceRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = TabularNumericStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        )
    }
}
