package com.example.ui.components.profile

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.SlickoCatalogData
import com.example.data.model.Address
import com.example.data.model.CashTransaction
import com.example.data.model.NotificationPreferences
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.theme.RatingGold
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoEmeraldBright
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle

@Composable
fun ReferAndEarnCard(
    userName: String,
    onCopiedFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val firstName = userName.trim().substringBefore(" ").uppercase().ifBlank { "SLICKO" }
    val referralCode = "SLICKO-${firstName}250"

    Card(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, SlickoEmeraldBright.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("refer_earn_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFF143C2E), SlickoEmerald, Color(0xFF2B2018))
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(RatingGold.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = RatingGold, modifier = Modifier.size(18.dp))
                        }
                        Column {
                            Text(
                                text = "REFER & EARN ₹250",
                                color = RatingGold,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                )
                            )
                            Text(
                                text = "Give ₹250, Get ₹250 Slicko Cash",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }

                Text(
                    text = "Invite friends in Bengaluru to try Slicko Same-Day Delivery. They get ₹250 off their first order, and you earn ₹250 Slicko Cash instantly.",
                    color = Color.White.copy(alpha = 0.82f),
                    style = MaterialTheme.typography.bodySmall
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("copy_referral_code_button")
                            .clickable {
                                clipboard.setText(AnnotatedString(referralCode))
                                onCopiedFeedback("Referral code $referralCode copied!")
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = referralCode,
                                color = Color.White,
                                style = TabularNumericStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                            )
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = "Copy referral code",
                                tint = RatingGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val shareText = "Shop Smart. Live Better on Slicko! Use my invite code $referralCode to get ₹250 instant Slicko Cash + Same-Day Bengaluru delivery: https://slicko.in/r/$referralCode"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Get ₹250 off on Slicko!")
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Slicko Referral"))
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RatingGold,
                            contentColor = Color(0xFF1F1612)
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("refer_share_button")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Share", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashLedgerBottomSheet(
    balanceInr: Int,
    transactions: List<CashTransaction>,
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
                    Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Slicko Cash Ledger", style = MaterialTheme.typography.headlineMedium)
                }
                SemanticStatusPill("2x Black Pass", PillTone.EMERALD)
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ext.emeraldBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Available Slicko Cash", style = MaterialTheme.typography.labelMedium, color = ext.emeraldFg)
                        Text(
                            text = formatInr(balanceInr),
                            style = TabularPriceStyle.copy(fontSize = 26.sp, fontWeight = FontWeight.ExtraBold),
                            color = ext.emeraldFg
                        )
                    }
                    Text(
                        text = "100% redeemable\nat UPI checkout",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.emeraldFg
                    )
                }
            }

            transactions.forEach { tx ->
                val isCredit = tx.amountDeltaInr >= 0
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (isCredit) ext.emeraldBg else ext.roseBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isCredit) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
                                    contentDescription = null,
                                    tint = if (isCredit) ext.emeraldFg else ext.roseFg,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Column {
                                Text(tx.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${tx.date} • ${tx.subtitle}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = if (isCredit) "+${formatInr(tx.amountDeltaInr)}" else "-${formatInr(-tx.amountDeltaInr)}",
                            style = TabularPriceStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                            color = if (isCredit) ext.emeraldFg else ext.roseFg
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SavedAddressesHubSheet(
    addresses: List<Address>,
    selectedAddressId: String,
    selectedPinCode: String,
    onSelectAddress: (String) -> Unit,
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
    ) -> Unit,
    onOpenPinPicker: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    var addingNew by remember { mutableStateOf(false) }
    var label by remember { mutableStateOf("Home") }
    var name by remember { mutableStateOf(addresses.firstOrNull()?.fullName ?: "") }
    var street by remember { mutableStateOf("") }
    var locality by remember { mutableStateOf("Jayanagar") }
    var pin by remember { mutableStateOf(selectedPinCode) }
    var phone by remember { mutableStateOf(addresses.firstOrNull()?.phone ?: "") }
    var landmark by remember { mutableStateOf("") }
    var gateInstructions by remember { mutableStateOf("") }
    val slotOptions = listOf("Morning (9 AM – 12 PM)", "Afternoon (12 PM – 5 PM)", "Evening (5 PM – 8 PM)")
    var preferredSlot by remember { mutableStateOf(slotOptions.last()) }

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
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = if (addingNew) "Add Bengaluru Address" else "Saved Bengaluru Addresses",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
                TextButton(onClick = { addingNew = !addingNew }) {
                    Text(if (addingNew) "Back" else "+ Add New")
                }
            }

            if (!addingNew) {
                addresses.forEach { addr ->
                    val selected = addr.id == selectedAddressId
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.background,
                        border = BorderStroke(
                            if (selected) 1.5.dp else 1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else ext.border
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectAddress(addr.id) }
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(addr.fullName, style = MaterialTheme.typography.titleSmall)
                                    SemanticStatusPill("${addr.label} • ${addr.pinCode}", PillTone.EMERALD)
                                }
                                if (selected) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(
                                text = "${addr.street}, ${addr.locality}, ${addr.city} - ${addr.pinCode}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (addr.landmark.isNotBlank()) {
                                Text(
                                    text = "Landmark: ${addr.landmark}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (addr.gateInstructions.isNotBlank()) {
                                Text(
                                    text = "Gate Note: ${addr.gateInstructions}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.emeraldFg
                                )
                            }
                            SemanticStatusPill("Preferred Slot: ${addr.preferredSlot}", PillTone.SKY)
                        }
                    }
                }

                TextButton(
                    onClick = {
                        onDismiss()
                        onOpenPinPicker()
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Quick-Switch Bengaluru PIN Hub ($selectedPinCode) →")
                }
            } else {
                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Label (Home / Work)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = street, onValueChange = { street = it }, label = { Text("Flat / House / Street") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = locality, onValueChange = { locality = it }, label = { Text("Locality") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = pin, onValueChange = { if (it.length <= 6) pin = it }, label = { Text("PIN Code") }, modifier = Modifier.weight(0.7f), singleLine = true)
                }
                OutlinedTextField(value = landmark, onValueChange = { landmark = it }, label = { Text("Landmark (e.g. Near Metro Station)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = gateInstructions, onValueChange = { gateInstructions = it }, label = { Text("Gate / Guard Instructions") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

                Text("Preferred Delivery Time Slot", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    slotOptions.forEach { slot ->
                        val chosen = preferredSlot == slot
                        FilterChip(
                            selected = chosen,
                            onClick = { preferredSlot = slot },
                            label = { Text(slot, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                SlickoEspressoButton(
                    text = "Save Bengaluru Address",
                    enabled = street.isNotBlank() && pin.length == 6,
                    onClick = {
                        onAddAddress(label, name, street, locality, pin, phone, landmark, gateInstructions, preferredSlot)
                        addingNew = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationControlCenterSheet(
    prefs: NotificationPreferences,
    onUpdate: (NotificationPreferences) -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Notification Control Center", style = MaterialTheme.typography.headlineMedium)
            }
            Text(
                text = "Fine-tune real-time Bengaluru alerts without noise.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            NotificationToggleRow(
                title = "Order Status Updates",
                subtitle = "Confirmations, packing, and GST invoices",
                checked = prefs.orderUpdates,
                onCheckedChange = { onUpdate(prefs.copy(orderUpdates = it)) }
            )
            HorizontalDivider(color = ext.border)
            NotificationToggleRow(
                title = "Out-for-Delivery Rider Alerts",
                subtitle = "Live Bengaluru hub ETA & doorstep OTP alerts",
                checked = prefs.outForDeliveryAlerts,
                onCheckedChange = { onUpdate(prefs.copy(outForDeliveryAlerts = it)) }
            )
            HorizontalDivider(color = ext.border)
            NotificationToggleRow(
                title = "Flash Drops & Upcoming Launches",
                subtitle = "Early access reminders 10 mins before drop",
                checked = prefs.flashDrops,
                onCheckedChange = { onUpdate(prefs.copy(flashDrops = it)) }
            )
            HorizontalDivider(color = ext.border)
            NotificationToggleRow(
                title = "Wishlist Price-Drop & Restock Alerts",
                subtitle = "Instant ping when saved items drop in price",
                checked = prefs.priceDropAlerts,
                onCheckedChange = { onUpdate(prefs.copy(priceDropAlerts = it)) }
            )
            HorizontalDivider(color = ext.border)
            NotificationToggleRow(
                title = "Slicko Cash & Referral Credits",
                subtitle = "Cashback earned and ₹250 referral rewards",
                checked = prefs.cashbackAlerts,
                onCheckedChange = { onUpdate(prefs.copy(cashbackAlerts = it)) }
            )
        }
    }
}

@Composable
private fun NotificationToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
        )
    }
}
