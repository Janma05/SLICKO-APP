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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import com.example.data.geo.DarkStoreHub
import com.example.data.geo.PinDemandCluster
import com.example.data.geo.SlickoGeoEngine
import com.example.data.marketplace.AdminRole
import com.example.data.marketplace.CommissionSlab
import com.example.data.marketplace.SlickoMarketplaceData
import com.example.data.model.formatInr
import com.example.ui.components.maps.SlickoInteractiveMap
import com.example.ui.components.maps.SlickoMapMode
import com.example.ui.theme.RatingGold
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoEspresso
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminLogisticsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    commissionSlabs: List<CommissionSlab> = SlickoMarketplaceData.defaultCommissionSlabs,
    activeAdminRole: AdminRole = AdminRole.SUPER_ADMIN,
    onUpdateCommissionSlab: (categoryGroup: String, deltaPercent: Double) -> Unit = { _, _ -> },
    onSwitchAdminRole: (AdminRole) -> Unit = {}
) {
    val ext = SlickoThemeTokens.extended
    val clusters = remember { SlickoGeoEngine.adminDemandClusters }
    val hubs = remember { SlickoGeoEngine.darkStoreHubs }
    var selectedCluster by remember { mutableStateOf(clusters.first()) }
    var activeTab by remember { mutableStateOf(0) } // 0 = Geo Heatmap, 1 = Commissions & RBAC

    val totalOrders = remember(clusters) { clusters.sumOf { it.activeOrders } }
    val totalRevenue = remember(clusters) { clusters.sumOf { it.revenueInr } }
    val avgExpressPercent = remember(clusters) {
        if (clusters.isEmpty()) 0 else clusters.sumOf { it.expressPercent * it.activeOrders } / totalOrders.coerceAtLeast(1)
    }
    val activeHubCount = remember(hubs) { hubs.count { it.isActive } }

    val selectedClusterPromise = remember(selectedCluster) {
        SlickoGeoEngine.resolveDeliveryPromise(selectedCluster.pinCode, selectedCluster.coords)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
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
                            modifier = Modifier.testTag("admin_geo_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Column {
                            Text(
                                text = "Logistics & Geo Heatmap",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Bengaluru Dark-Store & PIN Demand Console",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        color = ext.emeraldBg,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, ext.emeraldFg.copy(alpha = 0.25f)),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(ext.emeraldFg)
                            )
                            Text(
                                text = activeAdminRole.title.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = ext.emeraldFg
                            )
                        }
                    }
                }
            }
        },
        modifier = modifier.testTag("admin_logistics_screen")
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Admin Section Switcher: Geo Heatmap vs Commissions & RBAC
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        0 to "Geo Heatmap",
                        1 to "Commissions & RBAC"
                    ).forEach { (tabIdx, label) ->
                        val selected = activeTab == tabIdx
                        FilterChip(
                            selected = selected,
                            onClick = { activeTab = tabIdx },
                            label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                            shape = RoundedCornerShape(999.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_tab_$tabIdx")
                        )
                    }
                }
            }

            if (activeTab == 1) {
                item {
                    AdminRbacRoleCard(
                        activeRole = activeAdminRole,
                        onSwitchRole = onSwitchAdminRole
                    )
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Category Commission Slabs (GST / TCS / TDS)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                items(commissionSlabs, key = { it.categoryGroup }) { slab ->
                    CommissionSlabCard(
                        slab = slab,
                        canEdit = activeAdminRole == AdminRole.SUPER_ADMIN || activeAdminRole == AdminRole.FINANCE_ADMIN,
                        onAdjust = { delta -> onUpdateCommissionSlab(slab.categoryGroup, delta) }
                    )
                }
            } else {
            // KPI Grid (2x2)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminKpiCard(
                            title = "Active Orders",
                            value = totalOrders.toString(),
                            subtitle = "Across ${clusters.size} Bengaluru PINs",
                            icon = Icons.Filled.LocalShipping,
                            accent = ext.emeraldFg,
                            modifier = Modifier.weight(1f)
                        )
                        AdminKpiCard(
                            title = "Daily GMV",
                            value = formatInr(totalRevenue),
                            subtitle = "Cashback & Express mix",
                            icon = Icons.Filled.TrendingUp,
                            accent = RatingGold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminKpiCard(
                            title = "Express 60-Min",
                            value = "$avgExpressPercent%",
                            subtitle = "Within 6.5 km radius",
                            icon = Icons.Filled.Bolt,
                            accent = ext.emeraldFg,
                            modifier = Modifier.weight(1f)
                        )
                        AdminKpiCard(
                            title = "Dark Stores",
                            value = "$activeHubCount / ${hubs.size}",
                            subtitle = "All hubs dispatching",
                            icon = Icons.Filled.Storefront,
                            accent = SlickoEspresso,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Interactive Bengaluru PIN Demand Heatmap
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Bengaluru Demand Heatmap",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Tap any PIN cluster to inspect hub load & Express SLA",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        SlickoInteractiveMap(
                            mode = SlickoMapMode.ADMIN_HEATMAP,
                            height = 240.dp,
                            demandClusters = clusters,
                            selectedClusterPin = selectedCluster.pinCode,
                            topLeftBadge = "PIN Clusters (${clusters.size})",
                            topRightBadge = "6.5 km Express Rings",
                            interactive = false,
                            onSelectCluster = { cluster -> selectedCluster = cluster }
                        )

                        // Selected Cluster Inspector Banner
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = ext.emeraldBg,
                            border = BorderStroke(1.dp, ext.emeraldFg.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("selected_cluster_inspector")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LocationOn,
                                            contentDescription = null,
                                            tint = ext.emeraldFg,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${selectedCluster.neighborhood} (${selectedCluster.pinCode})",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (selectedClusterPromise.isExpress60MinEligible) SlickoEmerald else RatingGold
                                    ) {
                                        Text(
                                            text = if (selectedClusterPromise.isExpress60MinEligible) {
                                                "⚡ ~${selectedClusterPromise.etaMinutes} min SLA"
                                            } else {
                                                "Hub Expansion Zone"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (selectedClusterPromise.isExpress60MinEligible) Color.White else Color(0xFF1C1917),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Orders: ${selectedCluster.activeOrders}",
                                        style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Express: ${selectedCluster.expressPercent}%",
                                        style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                                        color = ext.emeraldFg
                                    )
                                    Text(
                                        text = "GMV: ${formatInr(selectedCluster.revenueInr)}",
                                        style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Text(
                                    text = "Primary Hub: ${selectedClusterPromise.nearestHub.name} (${selectedClusterPromise.distanceKm} km Haversine)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Section: PIN-Code Demand Breakdown
            item {
                Text(
                    text = "Bengaluru PIN Demand Clusters",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            items(clusters, key = { it.pinCode }) { cluster ->
                val isSelected = cluster.pinCode == selectedCluster.pinCode
                PinClusterRowCard(
                    cluster = cluster,
                    isSelected = isSelected,
                    onClick = { selectedCluster = cluster }
                )
            }

            // Section: Dark-Store Fulfillment Hubs
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Active Dark-Store Hubs",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            items(hubs, key = { it.code }) { hub ->
                DarkStoreHubRowCard(hub = hub)
            }
            } // end else (Geo Heatmap tab)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminRbacRoleCard(
    activeRole: AdminRole,
    onSwitchRole: (AdminRole) -> Unit
) {
    val ext = SlickoThemeTokens.extended
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_rbac_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text("5-Role RBAC Access Console", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Switch active role to preview module permissions",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminRole.entries.forEach { role ->
                    val chosen = role == activeRole
                    FilterChip(
                        selected = chosen,
                        onClick = { onSwitchRole(role) },
                        label = { Text(role.title, fontSize = 12.sp) },
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.background
                        ),
                        modifier = Modifier.testTag("admin_role_${role.name.lowercase()}")
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ext.emeraldBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Active Scope: ${activeRole.title}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = ext.emeraldFg
                    )
                    Text(
                        text = activeRole.permissionsSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.emeraldFg
                    )
                }
            }
        }
    }
}

@Composable
private fun CommissionSlabCard(
    slab: CommissionSlab,
    canEdit: Boolean,
    onAdjust: (Double) -> Unit
) {
    val ext = SlickoThemeTokens.extended
    val sampleGross = 10000
    val commInr = (sampleGross * slab.commissionPercent / 100.0).roundToInt()
    val gstInr = (commInr * slab.gstOnCommissionPercent / 100.0).roundToInt()
    val tcsInr = (sampleGross * slab.tcsPercent / 100.0).roundToInt()
    val tdsInr = (sampleGross * slab.tdsPercent / 100.0).roundToInt()
    val netSeller = sampleGross - commInr - gstInr - tcsInr - tdsInr

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("commission_slab_${slab.categoryGroup}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Filled.Percent, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Text(slab.categoryGroup, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    }
                    Text(
                        text = slab.sampleCategories,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (canEdit) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, ext.border),
                            modifier = Modifier
                                .size(30.dp)
                                .clickable { onAdjust(-0.5) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Remove, contentDescription = "Decrease commission", modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                    Text(
                        text = "${slab.commissionPercent}%",
                        style = TabularNumericStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (canEdit) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, ext.border),
                            modifier = Modifier
                                .size(30.dp)
                                .clickable { onAdjust(0.5) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Add, contentDescription = "Increase commission", modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = ext.border)

            Text(
                text = "₹10,000 Settlement Breakdown: Comm ${formatInr(commInr)} • GST(18%) ${formatInr(gstInr)} • TCS(1%) ${formatInr(tcsInr)} • TDS(1%) ${formatInr(tdsInr)}",
                style = TabularNumericStyle.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Net Seller Payout per ₹10,000", style = MaterialTheme.typography.labelSmall)
                Text(
                    text = formatInr(netSeller),
                    style = TabularNumericStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold),
                    color = ext.emeraldFg
                )
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = value,
                style = TabularNumericStyle.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PinClusterRowCard(
    cluster: PinDemandCluster,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) ext.emeraldBg else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) ext.emeraldFg else ext.border
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_cluster_${cluster.pinCode}")
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${cluster.neighborhood} • ${cluster.pinCode}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Primary Hub: ${cluster.primaryHubCode} • ${cluster.activeOrders} active orders",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = formatInr(cluster.revenueInr),
                    style = TabularNumericStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold),
                    color = ext.emeraldFg
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LinearProgressIndicator(
                    progress = { (cluster.expressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = if (cluster.expressPercent >= 80) ext.emeraldFg else RatingGold,
                    trackColor = ext.border
                )
                Text(
                    text = "${cluster.expressPercent}% Express",
                    style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun DarkStoreHubRowCard(hub: DarkStoreHub) {
    val ext = SlickoThemeTokens.extended
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_hub_${hub.code}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ext.emeraldBg,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Storefront,
                            contentDescription = null,
                            tint = ext.emeraldFg,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = hub.name,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${hub.code} • PIN ${hub.pinCode} • ${hub.radiusKm} km radius • ${hub.basePrepMinutes}m prep",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = ext.emeraldBg
            ) {
                Text(
                    text = if (hub.isActive) "Active" else "Paused",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = ext.emeraldFg,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}
