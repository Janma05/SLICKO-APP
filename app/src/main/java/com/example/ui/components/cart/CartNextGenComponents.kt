package com.example.ui.components.cart

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.SlickoCatalogData
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SlickoIcons
import com.example.ui.components.SemanticStatusPill
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularPriceStyle
import kotlin.math.roundToInt

@Composable
fun WhatsAppCartShareButton(
    itemCount: Int,
    totalInr: Int,
    cartShareText: String,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    val context = LocalContext.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ext.emeraldBg,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("whatsapp_cart_sync_button")
            .clickable {
                val waIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    setPackage("com.whatsapp")
                    putExtra(Intent.EXTRA_TEXT, cartShareText)
                }
                try {
                    context.startActivity(waIntent)
                } catch (_: Exception) {
                    val fallback = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, cartShareText)
                    }
                    context.startActivity(Intent.createChooser(fallback, "Share Cart for Family Approval"))
                }
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(20.dp))
                Column {
                    Text(
                        text = "WhatsApp Cart Sync • Family Approval",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = ext.emeraldFg
                    )
                    Text(
                        text = "Share $itemCount item${if (itemCount > 1) "s" else ""} (${formatInr(totalInr)}) for size check or UPI pay",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.emeraldFg
                    )
                }
            }
            SemanticStatusPill("Share →", PillTone.EMERALD)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BankOfferMaximizerSheet(
    subtotalInr: Int,
    selectedBankOfferId: String?,
    onSelectBankOffer: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    val allOffers = SlickoCatalogData.bankOffers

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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(SlickoIcons.Bank, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Bank & Card Offer Maximizer", style = MaterialTheme.typography.headlineMedium)
            }
            Text(
                text = "Toggle your Indian bank card to compute instant discount, reward points, and No-Cost EMI.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            allOffers.forEach { offer ->
                val isSelected = selectedBankOfferId == offer.id
                val eligible = subtotalInr >= offer.minSpendInr
                val rewardPts = (subtotalInr * 0.08).roundToInt().coerceAtLeast(80)
                val rewardValueInr = (rewardPts / 4).coerceAtLeast(20)
                val netAfterBank = (subtotalInr - offer.discountInr).coerceAtLeast(1)
                val emi3Mo = (netAfterBank / 3).coerceAtLeast(1)

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.background,
                    border = BorderStroke(
                        if (isSelected) 1.5.dp else 1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else ext.border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bank_maximizer_${offer.id}")
                        .clickable {
                            if (eligible) {
                                onSelectBankOffer(if (isSelected) null else offer.id)
                                onDismiss()
                            }
                        }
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
                                Text(offer.bankName, style = MaterialTheme.typography.titleMedium)
                                SemanticStatusPill(offer.badge, if (isSelected) PillTone.EMERALD else PillTone.SKY)
                            }
                            if (isSelected) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            }
                        }
                        Text(offer.title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        HorizontalDivider(color = ext.border)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Instant Savings", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = if (eligible) "-${formatInr(offer.discountInr)}" else "Min ${formatInr(offer.minSpendInr)}",
                                    style = TabularPriceStyle.copy(fontSize = 13.sp),
                                    color = if (eligible) ext.emeraldFg else ext.amberFg
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Card Rewards", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("+$rewardPts pts (≈${formatInr(rewardValueInr)})", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("No-Cost EMI", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${formatInr(emi3Mo)}/mo × 3", style = TabularPriceStyle.copy(fontSize = 12.sp))
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.size(4.dp))
        }
    }
}
