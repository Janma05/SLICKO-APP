package com.example.ui.components.product

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.fashion.CraftBadgeTone
import com.example.data.fashion.CraftTrustBadge
import com.example.data.fashion.FitPreferences
import com.example.data.fashion.OutfitBundlePiece
import com.example.data.fashion.PreferredFit
import com.example.data.fashion.SlickoFashionData
import com.example.data.model.Product
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.components.SlickoProductImage
import com.example.ui.theme.RatingGold
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoEspresso
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle
import kotlin.math.roundToInt

@Composable
fun CraftTrustBadgePill(
    badge: CraftTrustBadge,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val (bg, fg, icon) = when (badge.tone) {
        CraftBadgeTone.GOLD_EMERALD -> Triple(Color(0xFF3B261D), RatingGold, Icons.Filled.WorkspacePremium)
        CraftBadgeTone.ORGANIC_GREEN -> Triple(Color(0xFFECFDF5), Color(0xFF0F6B4E), Icons.Filled.Eco)
        CraftBadgeTone.LUXE_SLATE -> Triple(Color(0xFF1E293B), Color(0xFFF8FAFC), Icons.Filled.Verified)
    }
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(0.8.dp, fg.copy(alpha = 0.35f)),
        modifier = modifier.testTag("craft_badge_${badge.tone.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 6.dp else 9.dp,
                vertical = if (compact) 2.5.dp else 4.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = badge.label,
                tint = fg,
                modifier = Modifier.size(if (compact) 11.dp else 13.dp)
            )
            Text(
                text = badge.label,
                color = fg,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (compact) 9.sp else 10.5.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartFitScoreModal(
    product: Product,
    fitPreferences: FitPreferences,
    onSavePreferences: (heightCm: Int, weightKg: Int, preferredFit: PreferredFit) -> Unit,
    onApplyRecommendedSize: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    var heightCm by remember(fitPreferences) { mutableIntStateOf(fitPreferences.heightCm) }
    var weightKg by remember(fitPreferences) { mutableIntStateOf(fitPreferences.weightKg) }
    var preferredFit by remember(fitPreferences) { mutableStateOf(fitPreferences.preferredFit) }

    val draftPrefs = remember(heightCm, weightKg, preferredFit) {
        FitPreferences(heightCm = heightCm, weightKg = weightKg, preferredFit = preferredFit)
    }
    val liveScore = remember(product.slug, draftPrefs) {
        SlickoFashionData.computeFitScore(product, draftPrefs)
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.Straighten, contentDescription = null, tint = SlickoEmerald)
                Column {
                    Text("Smart Fit Score Assistant", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
                    Text(
                        text = "Personalize height, weight & drape for low-return fit matching",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Live Result Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ext.emeraldBg,
                border = BorderStroke(1.5.dp, SlickoEmerald),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("fit_assistant_live_result")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(16.dp))
                            Text(
                                text = liveScore.headline,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = ext.emeraldFg
                            )
                        }
                    }
                    Text(
                        text = liveScore.detailNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.emeraldFg.copy(alpha = 0.85f)
                    )
                }
            }

            // Height Slider
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Height", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "$heightCm cm (${draftPrefs.heightFeetInches})",
                        style = TabularNumericStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = heightCm.toFloat(),
                    onValueChange = { heightCm = it.roundToInt() },
                    valueRange = 145f..200f,
                    colors = SliderDefaults.colors(thumbColor = SlickoEmerald, activeTrackColor = SlickoEmerald),
                    modifier = Modifier.testTag("fit_height_slider")
                )
            }

            // Weight Slider
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Weight", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "$weightKg kg",
                        style = TabularNumericStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = weightKg.toFloat(),
                    onValueChange = { weightKg = it.roundToInt() },
                    valueRange = 40f..125f,
                    colors = SliderDefaults.colors(thumbColor = SlickoEmerald, activeTrackColor = SlickoEmerald),
                    modifier = Modifier.testTag("fit_weight_slider")
                )
            }

            // Preferred Fit Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Preferred Fit & Drape", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PreferredFit.entries.forEach { fit ->
                        val selected = preferredFit == fit
                        FilterChip(
                            selected = selected,
                            onClick = { preferredFit = fit },
                            label = { Text(fit.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SlickoEmerald,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("fit_pref_${fit.name.lowercase()}")
                        )
                    }
                }
            }

            SlickoEspressoButton(
                text = "Save Fit Profile & Select ${liveScore.recommendedSize}",
                onClick = {
                    onSavePreferences(heightCm, weightKg, preferredFit)
                    onApplyRecommendedSize(liveScore.recommendedSize)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("fit_apply_recommended_button")
            )
        }
    }
}

@Composable
fun CompleteTheLookBundleCard(
    primary: Product,
    catalog: List<Product>,
    onAddCompleteLook: (selectedPieces: List<OutfitBundlePiece>, discountInr: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    val bundle = remember(primary.slug, catalog.size) {
        SlickoFashionData.buildCompleteLookForProduct(primary, catalog)
    }
    var checkedIds by remember(primary.slug) {
        mutableStateOf(bundle.pieces.map { it.id }.toSet())
    }
    val selectedPieces = remember(bundle, checkedIds) {
        bundle.pieces.filter { it.id in checkedIds }
    }
    val allThreeSelected = selectedPieces.size >= 3
    val rawTotal = selectedPieces.sumOf { it.priceInr }
    val appliedDiscount = if (allThreeSelected) bundle.bundleDiscountInr else 0
    val finalTotal = (rawTotal - appliedDiscount).coerceAtLeast(0)

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
            .fillMaxWidth()
            .testTag("complete_the_look_card")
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Checkroom, contentDescription = null, tint = SlickoEmerald, modifier = Modifier.size(18.dp))
                    Text(bundle.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
                SemanticStatusPill("Save ₹${bundle.bundleDiscountInr}", PillTone.EMERALD)
            }
            Text(
                text = bundle.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            bundle.pieces.forEachIndexed { idx, piece ->
                val isChecked = piece.id in checkedIds
                if (idx > 0) HorizontalDivider(color = ext.border)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            checkedIds = if (isChecked && checkedIds.size > 1) checkedIds - piece.id else checkedIds + piece.id
                        }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Checkbox(
                        checked = isChecked,
                        onCheckedChange = { checked ->
                            checkedIds = if (!checked && checkedIds.size > 1) checkedIds - piece.id else checkedIds + piece.id
                        },
                        colors = CheckboxDefaults.colors(checkedColor = SlickoEmerald)
                    )
                    SlickoProductImage(
                        imageUrl = piece.imageUrl,
                        fallbackDrawableRes = piece.drawableRes,
                        contentDescription = piece.title,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = piece.roleLabel.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = piece.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = piece.brand,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = formatInr(piece.priceInr),
                        style = TabularPriceStyle.copy(fontSize = 13.sp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            SlickoEspressoButton(
                text = if (allThreeSelected) {
                    "Add Complete Look & Save ₹${bundle.bundleDiscountInr} (${formatInr(finalTotal)})"
                } else {
                    "Add ${selectedPieces.size} Selected (${formatInr(finalTotal)})"
                },
                onClick = { onAddCompleteLook(selectedPieces, appliedDiscount) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_complete_look_button")
            )
        }
    }
}
