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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DataSaverOn
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import com.example.data.cloud.SlickoGoogleSignInButton
import com.example.data.cloud.signOutGoogleCloud
import com.example.data.geo.GeoPoint
import com.example.data.i18n.AppLanguage
import com.example.data.model.NotificationPreferences
import com.example.data.model.formatInr
import com.example.ui.components.PinSelectorBottomSheet
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.components.slickoTactileClickable
import com.example.ui.components.profile.CashLedgerBottomSheet
import com.example.ui.components.profile.NotificationControlCenterSheet
import com.example.ui.components.profile.ReferAndEarnCard
import com.example.ui.components.profile.RewardsPassCard
import com.example.ui.components.profile.SavedAddressesHubSheet
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.EditorialDisplayStyle
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.viewmodel.SlickoUiState
import com.example.widget.SlickoHomeWidgetProvider
import com.google.firebase.auth.FirebaseUser

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    uiState: SlickoUiState,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleOfflineFallback: (Boolean) -> Unit,
    onUpdateProfile: (name: String, email: String, phone: String) -> Unit,
    onSelectPin: (pin: String, city: String) -> Unit,
    onSelectAddress: (String) -> Unit = {},
    onAddAddress: (
        label: String,
        fullName: String,
        street: String,
        locality: String,
        pinCode: String,
        phone: String,
        landmark: String,
        gateInstructions: String,
        preferredSlot: String
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    onUpdateNotificationPrefs: (NotificationPreferences) -> Unit = {},
    onShowFeedback: (String) -> Unit = {},
    onToggleNetworkOffline: (Boolean) -> Unit = {},
    onOpenShakeSupport: () -> Unit = {},
    onOpenSmartWallet: () -> Unit = {},
    onOpenOrders: () -> Unit,
    onOpenWishlist: () -> Unit,
    onLogout: () -> Unit,
    onSavePinnedLocation: (pinCode: String, areaName: String, coords: GeoPoint, landmark: String) -> Unit = { pin, _, _, _ ->
        onSelectPin(pin, "Bengaluru")
    },
    onOpenAdminLogistics: () -> Unit = {},
    onOpenSellerPortal: () -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit = {},
    onToggleLiteMode: (Boolean) -> Unit = {},
    onOpenWardrobe: () -> Unit = {},
    onOpenGiftMode: () -> Unit = {},
    onOpenSharedLook: () -> Unit = {},
    onGoogleAuthSuccess: (FirebaseUser?) -> Unit = {},
    onSyncCloudNow: () -> Unit = {},
    onPrepareCloudSignOut: () -> Unit = {},
    onOpenSnapToShop: () -> Unit = {},
    onOpenTrialBag: () -> Unit = {},
    onOpenLiveDrops: () -> Unit = {}
) {
    val ext = SlickoThemeTokens.extended
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val user = uiState.userProfile

    var showEditSheet by remember { mutableStateOf(false) }
    var showPinSheet by remember { mutableStateOf(false) }
    var showAddressesSheet by remember { mutableStateOf(false) }
    var showPaymentsSheet by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showLedgerSheet by remember { mutableStateOf(false) }

    val enabledNotifCount = listOf(
        uiState.notificationPrefs.orderUpdates,
        uiState.notificationPrefs.outForDeliveryAlerts,
        uiState.notificationPrefs.flashDrops,
        uiState.notificationPrefs.priceDropAlerts,
        uiState.notificationPrefs.cashbackAlerts
    ).count { it }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "ACCOUNT & PASS",
                    style = EditorialEyebrowStyle,
                    color = AntiqueGold
                )
                Text(
                    text = "My Profile",
                    style = EditorialDisplayStyle,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Metallic Slicko Rewards & Membership Pass Card (Live Balance + Smart Wallet Hub)
        item {
            RewardsPassCard(
                user = user,
                slickoCashInr = uiState.slickoCashBalanceInr,
                isDarkMode = uiState.isDarkMode,
                onToggleDarkMode = onToggleDarkMode,
                onOpenLedger = onOpenSmartWallet,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }

        // Refer & Earn ₹250 Card with native Share Sheet
        item {
            ReferAndEarnCard(
                userName = user.name,
                onCopiedFeedback = onShowFeedback,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }

        // Google Cloud Sync Card (Firebase Firestore + Credential Manager)
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, if (uiState.cloudUserUid != null) SlickoEmerald else ext.border),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .testTag("profile_cloud_sync_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (uiState.cloudUserUid != null) Icons.Filled.CloudDone else Icons.Filled.CloudSync,
                                contentDescription = null,
                                tint = SlickoEmerald
                            )
                            Column {
                                Text("SLICKO Cloud Sync", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = uiState.cloudSyncStatus,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        SemanticStatusPill(
                            text = if (uiState.cloudUserUid != null) "Live" else "Local",
                            tone = if (uiState.cloudUserUid != null) PillTone.EMERALD else PillTone.SKY
                        )
                    }

                    if (uiState.cloudUserUid == null) {
                        SlickoGoogleSignInButton(
                            label = "Connect Google for Cloud Sync",
                            onAuthSuccess = onGoogleAuthSuccess,
                            onAuthError = onShowFeedback,
                            modifier = Modifier.fillMaxWidth(),
                            testTagValue = "profile_google_signin_button"
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SlickoEspressoButton(
                                text = if (uiState.isCloudSyncing) "Syncing…" else "Sync Now",
                                onClick = onSyncCloudNow,
                                enabled = !uiState.isCloudSyncing,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("profile_cloud_sync_now_button")
                            )
                            OutlinedButton(
                                onClick = {
                                    signOutGoogleCloud(
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        beforeAuthSignOut = onPrepareCloudSignOut,
                                        onSignOutComplete = { onShowFeedback("Disconnected Google Cloud Sync") }
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("profile_cloud_disconnect_button")
                            ) {
                                Text("Disconnect")
                            }
                        }
                    }
                }
            }
        }

        // Android Home-Screen Widget Card (Wallet, Live Order ETA & 60-Min Hub)
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.border),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .testTag("profile_home_widget_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                            Icon(Icons.Filled.Widgets, contentDescription = null, tint = SlickoEmerald)
                            Column {
                                Text("SLICKO Home-Screen Widget", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Glance Wallet (${formatInr(uiState.slickoCashBalanceInr)}), 60-Min Hub & Order ETA",
                                    style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Normal),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        SemanticStatusPill("4×2", PillTone.AMBER)
                    }
                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                val mgr = AppWidgetManager.getInstance(context)
                                val provider = ComponentName(context, SlickoHomeWidgetProvider::class.java)
                                if (mgr.isRequestPinAppWidgetSupported) {
                                    mgr.requestPinAppWidget(provider, null, null)
                                    onShowFeedback("Pin SLICKO Widget prompt opened!")
                                } else {
                                    onShowFeedback("Long-press your Android home screen → Widgets → SLICKO")
                                }
                            } else {
                                onShowFeedback("Long-press your Android home screen → Widgets → SLICKO")
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SlickoEmerald),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_pin_widget_button")
                    ) {
                        Text("Pin Widget to Home Screen", color = SlickoEmerald, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Profile Header Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.border),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape)
                                    .background(SlickoEmerald),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = user.initials,
                                    color = Color.White,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(user.name, style = MaterialTheme.typography.headlineSmall)
                                Text(
                                    text = user.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = user.phone,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = { showEditSheet = true },
                            modifier = Modifier.testTag("profile_edit_button")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit profile", tint = MaterialTheme.colorScheme.primary)
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = ext.emeraldBg,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Verified, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "Premium Member • Verified",
                                    color = ext.emeraldFg,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                        SemanticStatusPill("${uiState.selectedCity} ${uiState.selectedPinCode}", PillTone.SKY)
                    }
                }
            }
        }

        // Preferences Card (Theme Toggle + Offline API Adapter)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "PREFERENCES & EXPERIENCE",
                    style = EditorialEyebrowStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.border),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Filled.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text("Dark Theme", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "Velvet Night & Champagne Gold (#12080C)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        Switch(
                            checked = uiState.isDarkMode,
                            onCheckedChange = onToggleDarkMode,
                            colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.testTag("theme_toggle_switch")
                        )
                    }

                    HorizontalDivider(color = ext.border, modifier = Modifier.padding(horizontal = 16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.CloudOff, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("Standalone Preview Mode", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = if (uiState.useOfflineFallback) "Offline adapter active" else "Django DRF: 10.0.2.2:8000",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = uiState.useOfflineFallback,
                            onCheckedChange = onToggleOfflineFallback,
                            colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.testTag("offline_adapter_switch")
                        )
                    }

                    HorizontalDivider(color = ext.border, modifier = Modifier.padding(horizontal = 16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.WifiOff, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("Bengaluru Metro Offline Mode", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = if (uiState.isNetworkOffline) "Queueing cart updates (${uiState.offlinePendingSyncCount} pending)"
                                    else "Simulate underground network drop & sync queue",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = uiState.isNetworkOffline,
                            onCheckedChange = onToggleNetworkOffline,
                            colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.testTag("metro_offline_switch")
                        )
                    }

                    HorizontalDivider(color = ext.border, modifier = Modifier.padding(horizontal = 16.dp))

                    // Data-Saver Lite Mode Switch
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.DataSaverOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("Data-Saver \"Lite Mode\"", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = if (uiState.isLiteMode) "Low-bandwidth images & reduced animations ON"
                                    else "Reduce image bandwidth & disable heavy motion",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = uiState.isLiteMode,
                            onCheckedChange = onToggleLiteMode,
                            colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.testTag("profile_lite_mode_switch")
                        )
                    }

                    HorizontalDivider(color = ext.border, modifier = Modifier.padding(horizontal = 16.dp))

                    // Regional Language Selector (EN | ಕನ್ನಡ | हिं)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Translate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("App Language", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = uiState.appLanguage.nativeName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AppLanguage.entries.forEach { lang ->
                                val selected = uiState.appLanguage == lang
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) SlickoEmerald else MaterialTheme.colorScheme.background,
                                    border = BorderStroke(1.dp, if (selected) SlickoEmerald else ext.border),
                                    modifier = Modifier
                                        .testTag("profile_lang_${lang.code}")
                                        .slickoTactileClickable(pressedScale = 0.97f) { onSelectLanguage(lang) }
                                ) {
                                    Text(
                                        text = lang.pillLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                }
            }
        }

        // Section 1: Shopping, Wardrobe & Discovery
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "SHOPPING & WARDROBE",
                    style = EditorialEyebrowStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.border),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        ProfileNavRow(Icons.Filled.ReceiptLong, "My Orders", "${uiState.orders.size} orders", onOpenOrders, "profile_orders_row")
                        HorizontalDivider(color = ext.border, modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileNavRow(Icons.Filled.Favorite, "My Wishlist", "${uiState.wishlistSlugs.size} saved", onOpenWishlist, "profile_wishlist_row")
                        HorizontalDivider(color = ext.border, modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileNavRow(Icons.Filled.Checkroom, "My Virtual Wardrobe", "Style delivered outfits & find 1-tap matches", onOpenWardrobe, "profile_wardrobe_row")
                        HorizontalDivider(color = ext.border, modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileNavRow(Icons.Filled.CardGiftcard, "Slicko Gift Mode Finder", "Shop by recipient, occasion & ₹ budget", onOpenGiftMode, "profile_gift_mode_row")
                        HorizontalDivider(color = ext.border, modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileNavRow(Icons.Filled.HowToVote, "Friends' Outfit Poll (WhatsApp)", "Share cart/wishlist for Love It / Skip votes", onOpenSharedLook, "profile_shared_look_row")
                        HorizontalDivider(color = ext.border, modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileNavRow(Icons.Filled.CameraAlt, "Snap-to-Shop Visual Search", "Pick a photo • Gemini Vision finds matching items", onOpenSnapToShop, "profile_snap_to_shop_row")
                        HorizontalDivider(color = ext.border, modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileNavRow(Icons.Filled.ShoppingBag, "60-Min Try Before You Buy", "Try up to 3 outfits at home • ₹199 refundable deposit", onOpenTrialBag, "profile_trial_bag_row")
                        HorizontalDivider(color = ext.border, modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileNavRow(Icons.Filled.LiveTv, "Live Shopping Drops Room", "Watch Bengaluru hosts & grab flash drops live", onOpenLiveDrops, "profile_live_drops_row")
                    }
                }
            }
        }

        // Section 2: Wallet, Addresses & Alerts
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "WALLET, ADDRESSES & ALERTS",
                    style = EditorialEyebrowStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.border),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        ProfileNavRow(Icons.Filled.AccountBalanceWallet, "Slicko Smart Wallet Hub", "${formatInr(uiState.slickoCashBalanceInr)} • Cashback, UPI Setup, Pay Later & Scratch Cards", onOpenSmartWallet, "profile_smart_wallet_row")
                        HorizontalDivider(color = ext.border, modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileNavRow(Icons.Filled.LocationOn, "Saved Bengaluru Addresses", "${uiState.addresses.size} saved • ${uiState.selectedCity} ${uiState.selectedPinCode}", { showAddressesSheet = true }, "profile_addresses_row")
                        HorizontalDivider(color = ext.border, modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileNavRow(Icons.Filled.CreditCard, "Payment Methods & UPI Setup", "UPI • ${uiState.upiId}", onOpenSmartWallet, "profile_payments_row")
                        HorizontalDivider(color = ext.border, modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileNavRow(Icons.Filled.Notifications, "Notification Control Center", "$enabledNotifCount/5 alerts active", { showNotificationsSheet = true }, "profile_notifications_row")
                        HorizontalDivider(color = ext.border, modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileNavRow(Icons.Filled.SupportAgent, "Shake / Instant Help Resolver", "Shake phone anytime or tap for instant support", onOpenShakeSupport, "profile_shake_support_row")
                    }
                }
            }
        }

        // Section 3: Partner & Operations Hub
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "PARTNER & OPERATIONS HUB",
                    style = EditorialEyebrowStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.border),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        ProfileNavRow(Icons.Filled.Storefront, "Seller Portal (Multi-Vendor Hub)", "GSTIN onboarding, listings, AWB dispatch & ₹ payouts", onOpenSellerPortal, "profile_seller_portal_row")
                        HorizontalDivider(color = ext.border, modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileNavRow(Icons.Filled.Map, "Admin Logistics & Geo Heatmap", "Bengaluru dark-store coverage, commissions & RBAC", onOpenAdminLogistics, "profile_admin_logistics_row")
                    }
                }
            }
        }

        // Logout Row
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.roseFg.copy(alpha = 0.22f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .testTag("profile_logout_button")
                    .slickoTactileClickable(pressedScale = 0.97f) { onLogout() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(ext.roseBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            tint = ext.roseFg,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "Logout",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ext.roseFg
                    )
                }
            }
        }
    }

    if (showEditSheet) {
        var name by remember { mutableStateOf(user.name) }
        var email by remember { mutableStateOf(user.email) }
        var phone by remember { mutableStateOf(user.phone) }
        ModalBottomSheet(
            onDismissRequest = { showEditSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = ext.glassSurfaceStrong
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Edit Profile", style = MaterialTheme.typography.headlineMedium)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(modifier = Modifier.height(4.dp))
                SlickoEspressoButton(
                    text = "Save Changes",
                    onClick = {
                        onUpdateProfile(name, email, phone)
                        showEditSheet = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showLedgerSheet) {
        CashLedgerBottomSheet(
            balanceInr = uiState.slickoCashBalanceInr,
            transactions = uiState.cashTransactions,
            onDismiss = { showLedgerSheet = false }
        )
    }

    if (showAddressesSheet) {
        SavedAddressesHubSheet(
            addresses = uiState.addresses,
            selectedAddressId = uiState.selectedAddressId,
            selectedPinCode = uiState.selectedPinCode,
            onSelectAddress = {
                onSelectAddress(it)
                showAddressesSheet = false
            },
            onAddAddress = onAddAddress,
            onOpenPinPicker = { showPinSheet = true },
            onDismiss = { showAddressesSheet = false }
        )
    }

    if (showPinSheet) {
        PinSelectorBottomSheet(
            currentPin = uiState.selectedPinCode,
            onSelectPin = onSelectPin,
            onDismiss = { showPinSheet = false },
            initialCoords = uiState.pinnedCoords,
            initialLandmark = uiState.pinnedLandmark,
            onSavePinnedLocation = { pin, area, coords, landmark ->
                onSavePinnedLocation(pin, area, coords, landmark)
                showPinSheet = false
            }
        )
    }

    if (showPaymentsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPaymentsSheet = false },
            containerColor = ext.glassSurfaceStrong
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Saved Payment Methods", style = MaterialTheme.typography.headlineMedium)
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.background, border = BorderStroke(1.dp, ext.border)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Primary UPI Handle", style = MaterialTheme.typography.titleSmall)
                            Text(uiState.upiId, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        SemanticStatusPill("Default", PillTone.EMERALD)
                    }
                }
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.background, border = BorderStroke(1.dp, ext.border)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("HDFC Bank VISA", style = MaterialTheme.typography.titleSmall)
                            Text("•••• •••• •••• 4821", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        SemanticStatusPill("Tokenized", PillTone.SKY)
                    }
                }
            }
        }
    }

    if (showNotificationsSheet) {
        NotificationControlCenterSheet(
            prefs = uiState.notificationPrefs,
            onUpdate = onUpdateNotificationPrefs,
            onDismiss = { showNotificationsSheet = false }
        )
    }
}

@Composable
private fun ProfileNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTagValue: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTagValue)
            .slickoTactileClickable(pressedScale = 0.97f) { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.09f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = subtitle,
                    style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
        )
    }
}
