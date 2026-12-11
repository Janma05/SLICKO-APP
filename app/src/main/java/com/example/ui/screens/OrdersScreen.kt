package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Surface
import com.example.data.i18n.LocalLiteMode
import com.example.data.model.Order
import com.example.data.model.OrderServiceAction
import com.example.data.model.OrderStatus
import com.example.data.model.SubscriptionPlan
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.orders.LiveOrderTickerBanner
import com.example.ui.components.orders.ReturnPickupSheet
import com.example.ui.components.orders.SizeExchangeSheet
import com.example.ui.components.orders.SubscriptionsManagementCard
import com.example.ui.components.slickoTactileClickable
import com.example.ui.components.toPillTone
import com.example.ui.theme.EditorialDisplayStyle
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle

@Composable
fun OrdersScreen(
    orders: List<Order>,
    orderServiceActions: Map<String, OrderServiceAction> = emptyMap(),
    subscriptions: List<SubscriptionPlan> = emptyList(),
    onOpenOrderTracking: (String) -> Unit,
    onReorder: (String) -> Unit = {},
    onRequestSizeExchange: (orderNumber: String, itemTitle: String, newSize: String) -> Unit = { _, _, _ -> },
    onScheduleReturnPickup: (orderNumber: String, reason: String, slot: String) -> Unit = { _, _, _ -> },
    onSubmitSplitReturnOrReplacement: (
        orderNumber: String,
        isReplacement: Boolean,
        reason: String,
        replacementVariant: String,
        refundMode: String,
        slot: String
    ) -> Unit = { orderNum, _, reason, _, _, slot -> onScheduleReturnPickup(orderNum, reason, slot) },
    onToggleSubscriptionPause: (String) -> Unit = {},
    onSkipSubscription: (String) -> Unit = {}
) {
    val ext = SlickoThemeTokens.extended
    val isLiteMode = LocalLiteMode.current
    val filters = listOf("All Orders", "Delivered", "Processing", "Cancelled")
    var activeFilter by remember { mutableStateOf("All Orders") }
    var exchangeOrder by remember { mutableStateOf<Order?>(null) }
    var returnOrder by remember { mutableStateOf<Order?>(null) }
    var expandedActionsOrderNum by remember { mutableStateOf<String?>(null) }

    val visibleOrders = remember(orders, activeFilter) {
        when (activeFilter) {
            "Delivered" -> orders.filter { it.status == OrderStatus.DELIVERED }
            "Processing" -> orders.filter {
                it.status == OrderStatus.PROCESSING ||
                    it.status == OrderStatus.SHIPPED ||
                    it.status == OrderStatus.OUT_FOR_DELIVERY
            }
            "Cancelled" -> orders.filter { it.status == OrderStatus.CANCELLED }
            else -> orders
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "ORDER HISTORY & COURIER",
                style = EditorialEyebrowStyle,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "My Orders",
                style = EditorialDisplayStyle.copy(fontSize = 30.sp, lineHeight = 35.sp)
            )
            Text(
                text = "Track live courier updates and download invoices",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filters) { f ->
                val selected = f == activeFilter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        )
                        .slickoTactileClickable(pressedScale = 0.96f) { activeFilter = f }
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = f,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val activeLive = orders.firstOrNull {
                it.status == OrderStatus.OUT_FOR_DELIVERY ||
                    it.status == OrderStatus.SHIPPED ||
                    it.status == OrderStatus.PROCESSING
            }
            if (activeLive != null) {
                item(key = "live_ticker") {
                    LiveOrderTickerBanner(
                        order = activeLive,
                        onTrackClick = { onOpenOrderTracking(activeLive.orderNumber) }
                    )
                }
            }
            if (subscriptions.isNotEmpty()) {
                item(key = "subscriptions_card") {
                    SubscriptionsManagementCard(
                        subscriptions = subscriptions,
                        onTogglePause = onToggleSubscriptionPause,
                        onSkipNext = onSkipSubscription
                    )
                }
            }
            items(visibleOrders, key = { it.orderNumber }) { order ->
                val isActionsExpanded = expandedActionsOrderNum == order.orderNumber
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.border),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isLiteMode || ext.isDark) 0.dp else 3.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (!isLiteMode) Modifier.animateItem() else Modifier)
                        .testTag("order_card_${order.orderNumber}")
                        .slickoTactileClickable(pressedScale = 0.98f) { onOpenOrderTracking(order.orderNumber) }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "#${order.orderNumber}",
                                    style = TabularNumericStyle.copy(fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = order.placedDate,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            SemanticStatusPill(
                                text = order.status.label,
                                tone = order.status.toPillTone()
                            )
                        }

                        // Item Thumbnails Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            order.items.take(3).forEach { item ->
                                Image(
                                    painter = painterResource(id = item.drawableRes),
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(58.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = order.items.firstOrNull()?.title ?: "Slicko Order",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val extra = order.items.size - 1
                                Text(
                                    text = if (extra > 0) "+$extra more item${if (extra > 1) "s" else ""}" else order.estimatedDelivery,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        HorizontalDivider(color = ext.border)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(
                                    text = "Total Paid",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatInr(order.totalInr),
                                    style = TabularPriceStyle.copy(fontSize = 17.sp)
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            expandedActionsOrderNum = if (isActionsExpanded) null else order.orderNumber
                                        }
                                        .padding(horizontal = 6.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "Manage",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Icon(
                                        imageVector = if (isActionsExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                        contentDescription = "Order actions",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Track",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }

                        // Active self-serve status banner (Exchange / Return Pickup)
                        val serviceAction = orderServiceActions[order.orderNumber]
                        if (serviceAction != null) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ext.emeraldBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "${serviceAction.type} • ${serviceAction.detail}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = ext.emeraldFg
                                    )
                                    Text(
                                        text = serviceAction.statusLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.emeraldFg
                                    )
                                }
                            }
                        }

                        // Progressive Disclosure: Self-Serve Action Row (Reorder, Exchange, Return) expands smoothly in 1 tap
                        AnimatedVisibility(visible = isActionsExpanded) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OrderSelfServeChip(
                                    icon = Icons.Filled.Replay,
                                    label = "Reorder",
                                    testTagValue = "reorder_${order.orderNumber}",
                                    onClick = { onReorder(order.orderNumber) },
                                    modifier = Modifier.weight(1f)
                                )
                                OrderSelfServeChip(
                                    icon = Icons.Filled.SwapHoriz,
                                    label = "Exchange",
                                    testTagValue = "exchange_${order.orderNumber}",
                                    onClick = { exchangeOrder = order },
                                    modifier = Modifier.weight(1f)
                                )
                                OrderSelfServeChip(
                                    icon = Icons.Filled.Autorenew,
                                    label = "Return",
                                    testTagValue = "return_${order.orderNumber}",
                                    onClick = { returnOrder = order },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    exchangeOrder?.let { target ->
        SizeExchangeSheet(
            order = target,
            onConfirm = { itemTitle, newSize ->
                onRequestSizeExchange(target.orderNumber, itemTitle, newSize)
            },
            onDismiss = { exchangeOrder = null }
        )
    }

    returnOrder?.let { target ->
        ReturnPickupSheet(
            order = target,
            onConfirm = { reason, slot ->
                onScheduleReturnPickup(target.orderNumber, reason, slot)
            },
            onConfirmSplit = { isReplacement, reason, replacementVariant, refundMode, slot ->
                onSubmitSplitReturnOrReplacement(
                    target.orderNumber,
                    isReplacement,
                    reason,
                    replacementVariant,
                    refundMode,
                    slot
                )
            },
            onDismiss = { returnOrder = null }
        )
    }
}

@Composable
private fun OrderSelfServeChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    testTagValue: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
            .testTag(testTagValue)
            .slickoTactileClickable(pressedScale = 0.97f) { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.size(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
