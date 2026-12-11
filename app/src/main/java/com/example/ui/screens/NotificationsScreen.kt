package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.SupportAndAlertsData
import com.example.data.model.NotificationPreferences
import com.example.data.model.SlickoNotification
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.components.profile.NotificationControlCenterSheet
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle

@Composable
fun NotificationsScreen(
    notifications: List<SlickoNotification>,
    notificationPrefs: NotificationPreferences,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onClearRead: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenSmartWallet: () -> Unit,
    onOpenOrderTracking: (String) -> Unit,
    onOpenFestiveSale: () -> Unit,
    onOpenWeddingCollection: () -> Unit,
    onShopNow: () -> Unit,
    onUpdatePrefs: (NotificationPreferences) -> Unit
) {
    val ext = SlickoThemeTokens.extended
    var selectedFilter by remember { mutableStateOf(SupportAndAlertsData.FILTER_ALL) }
    var showPrefsSheet by remember { mutableStateOf(false) }

    val unreadCount = remember(notifications) { notifications.count { it.isUnread } }
    val readCount = remember(notifications) { notifications.count { !it.isUnread } }

    val categoryCounts = remember(notifications) {
        mapOf(
            SupportAndAlertsData.FILTER_ALL to notifications.size,
            SupportAndAlertsData.FILTER_CASHBACK to notifications.count { it.category == SupportAndAlertsData.FILTER_CASHBACK },
            SupportAndAlertsData.FILTER_SALES to notifications.count { it.category == SupportAndAlertsData.FILTER_SALES },
            SupportAndAlertsData.FILTER_ORDERS to notifications.count { it.category == SupportAndAlertsData.FILTER_ORDERS }
        )
    }

    val filteredNotifications = remember(notifications, selectedFilter) {
        when (selectedFilter) {
            SupportAndAlertsData.FILTER_ALL -> notifications
            else -> notifications.filter { it.category == selectedFilter }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        // Header & Bulk Controls
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("notifications_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Notifications", style = MaterialTheme.typography.headlineMedium)
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (unreadCount > 0) SlickoEmerald else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.testTag("notifications_unread_badge")
                                ) {
                                    Text(
                                        text = if (unreadCount > 0) "$unreadCount Unread" else "0 Unread",
                                        style = TabularNumericStyle.copy(fontSize = 11.sp),
                                        color = if (unreadCount > 0) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Smart Wallet cashbacks, live festive drops & Bengaluru delivery alerts",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = { showPrefsSheet = true },
                        modifier = Modifier.testTag("notifications_prefs_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = "Notification preferences",
                            tint = SlickoEmerald
                        )
                    }
                }

                // Bulk Action Row: Mark all as read + Clear read
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onMarkAllRead,
                        enabled = unreadCount > 0,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (unreadCount > 0) SlickoEmerald.copy(alpha = 0.55f) else ext.border
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = SlickoEmerald
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("notifications_mark_all_read")
                    ) {
                        Icon(Icons.Filled.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Mark all as read",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    OutlinedButton(
                        onClick = onClearRead,
                        enabled = readCount > 0,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (readCount > 0) ext.border else ext.border.copy(alpha = 0.5f)
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("notifications_clear_read")
                    ) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Clear read ($readCount)",
                            style = TabularNumericStyle.copy(fontSize = 12.sp)
                        )
                    }
                }

                // Category Filter Tabs with live item counts
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(SupportAndAlertsData.notificationFilters) { filter ->
                        val active = filter == selectedFilter
                        val count = categoryCounts[filter] ?: 0
                        FilterChip(
                            selected = active,
                            onClick = { selectedFilter = filter },
                            label = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = filter,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (active) Color.White.copy(alpha = 0.22f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = count.toString(),
                                            style = TabularNumericStyle.copy(fontSize = 10.sp),
                                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            },
                            shape = RoundedCornerShape(999.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SlickoEmerald,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("notif_filter_${filter.lowercase().replace(" ", "_")}")
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = ext.border)

        if (filteredNotifications.isEmpty()) {
            // Empty State: "You're all caught up!" with CTA back to Shop
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .testTag("notifications_empty_state")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(ext.emeraldBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsNone,
                                contentDescription = null,
                                tint = ext.emeraldFg,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Text(
                            text = "You're all caught up!",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (selectedFilter == SupportAndAlertsData.FILTER_ALL) {
                                "No pending alerts right now. Shop ₹500+ in eligible categories to unlock instant ₹100 Smart Wallet cashback."
                            } else {
                                "No alerts in $selectedFilter right now. Explore our Christmas & Festive Live Sale or Royal Wedding Collection."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        SlickoEspressoButton(
                            text = "Back to Shop",
                            onClick = onShopNow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("notifications_empty_shop_cta")
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredNotifications, key = { it.id }) { notif ->
                        NotificationAlertCard(
                            notif = notif,
                            onCardTap = { onMarkRead(notif.id) },
                            onActionTap = {
                                onMarkRead(notif.id)
                                when {
                                    notif.targetOrderNumber != null -> onOpenOrderTracking(notif.targetOrderNumber)
                                    notif.targetCollection == "wallet" -> onOpenSmartWallet()
                                    notif.targetCollection == "festive-live-sale" -> onOpenFestiveSale()
                                    notif.targetProductSlug != null -> onOpenProduct(notif.targetProductSlug)
                                    notif.targetCollection == "wedding-collection" -> onOpenWeddingCollection()
                                    notif.category == SupportAndAlertsData.FILTER_CASHBACK -> onOpenSmartWallet()
                                    else -> onShopNow()
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showPrefsSheet) {
        NotificationControlCenterSheet(
            prefs = notificationPrefs,
            onUpdate = onUpdatePrefs,
            onDismiss = { showPrefsSheet = false }
        )
    }
}

@Composable
private fun NotificationAlertCard(
    notif: SlickoNotification,
    onCardTap: () -> Unit,
    onActionTap: () -> Unit
) {
    val ext = SlickoThemeTokens.extended

    val icon = when (notif.category) {
        SupportAndAlertsData.FILTER_CASHBACK -> Icons.Filled.AccountBalanceWallet
        SupportAndAlertsData.FILTER_ORDERS -> Icons.Filled.Inventory2
        else -> Icons.Filled.AutoAwesome
    }
    val iconBg = when (notif.category) {
        SupportAndAlertsData.FILTER_CASHBACK -> if (notif.isUnread) SlickoEmerald else ext.emeraldBg
        SupportAndAlertsData.FILTER_ORDERS -> if (notif.isUnread) Color(0xFF0369A1) else ext.skyBg
        else -> if (notif.isUnread) Color(0xFFB45309) else ext.amberBg
    }
    val iconTint = when (notif.category) {
        SupportAndAlertsData.FILTER_CASHBACK -> if (notif.isUnread) Color.White else ext.emeraldFg
        SupportAndAlertsData.FILTER_ORDERS -> if (notif.isUnread) Color.White else ext.skyFg
        else -> if (notif.isUnread) Color.White else ext.amberFg
    }
    val pillTone = when (notif.category) {
        SupportAndAlertsData.FILTER_CASHBACK -> PillTone.EMERALD
        SupportAndAlertsData.FILTER_ORDERS -> PillTone.SKY
        else -> PillTone.AMBER
    }
    val badgeLabel = notif.statusBadge.ifBlank { notif.category.uppercase() }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (notif.isUnread) {
                ext.emeraldBg.copy(alpha = 0.32f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (notif.isUnread) 1.5.dp else 1.dp,
            color = if (notif.isUnread) SlickoEmerald.copy(alpha = 0.45f) else ext.border
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("notification_card_${notif.id}")
            .clickable { onCardTap() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = notif.category,
                    tint = iconTint,
                    modifier = Modifier.size(21.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SemanticStatusPill(badgeLabel, pillTone)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = notif.timestamp,
                            style = TabularNumericStyle.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (notif.isUnread) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(SlickoEmerald)
                                    .testTag("notif_unread_dot_${notif.id}")
                            )
                        }
                    }
                }

                Text(
                    text = notif.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (notif.isUnread) FontWeight.ExtraBold else FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = notif.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (notif.actionLabel != null) {
                    Row(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onActionTap() }
                            .padding(vertical = 4.dp)
                            .testTag("notif_action_${notif.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = notif.actionLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = SlickoEmerald
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = SlickoEmerald,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}
