package com.example.ui.components.ai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.mutableIntStateOf
import com.example.ai.AiReviewSummaryResult
import com.example.ai.AiTripCapsulePlan
import com.example.data.model.AiChatMessage
import com.example.data.model.AiTaskState
import com.example.data.model.Product
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.components.SlickoProductImage
import com.example.ui.theme.RatingGold
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoEmeraldBright
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularPriceStyle
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SlickoAiCopilotSheet(
    messages: List<AiChatMessage>,
    aiState: AiTaskState<String>,
    onSendPrompt: (String) -> Unit,
    onExecuteAction: (String) -> Unit,
    onDismiss: () -> Unit,
    catalog: List<Product> = emptyList(),
    tripPackerState: AiTaskState<AiTripCapsulePlan> = AiTaskState.Idle,
    onGenerateTripPlan: (destination: String, days: Int, budgetInr: Int, vibe: String) -> Unit = { _, _, _, _ -> },
    onAddTripItemsToCart: (List<String>) -> Unit = {},
    onOpenProduct: (String) -> Unit = {}
) {
    val ext = SlickoThemeTokens.extended
    var activeTab by remember { mutableIntStateOf(0) }
    var input by remember { mutableStateOf("") }
    var tripDestination by remember { mutableStateOf("Goa") }
    var tripDays by remember { mutableIntStateOf(3) }
    var tripBudgetInr by remember { mutableIntStateOf(5000) }
    var tripVibe by remember { mutableStateOf("Beach & Resort") }

    val quickPrompts = listOf(
        "Build me a ₹5,000 gym starter kit",
        "Apply the best coupon to my cart",
        "Compare top sneakers under ₹4,000",
        "Where is my latest order?"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(SlickoEmerald, Color(0xFF3B261D)))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (activeTab == 0) Icons.Filled.AutoAwesome else Icons.Filled.Luggage,
                            contentDescription = null,
                            tint = RatingGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (activeTab == 0) "Ask Slicko AI Co-Pilot" else "AI Trip Capsule Packer",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = if (activeTab == 0) "Powered by Gemini • Live catalog & cart aware"
                            else "Gemini Wardrobe + Catalog Day-by-Day Planner",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                SemanticStatusPill("Gemini AI", PillTone.EMERALD)
            }

            // Segmented Mode Toggle: AI Chat | Trip Packer
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(0 to "AI Chat", 1 to "Trip Packer").forEach { (idx, label) ->
                        val selected = activeTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (selected) SlickoEmerald else Color.Transparent)
                                .testTag("copilot_tab_$idx")
                                .clickable { activeTab = idx }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (activeTab == 0) {
                // Quick Prompt Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickPrompts) { prompt ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, ext.border),
                            modifier = Modifier
                                .testTag("copilot_prompt_${prompt.take(12).lowercase().replace(" ", "_")}")
                                .clickable { onSendPrompt(prompt) }
                        ) {
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                // Chat History List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 200.dp, max = 330.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (msg.isUser) Alignment.End else Alignment.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (msg.isUser) 16.dp else 4.dp,
                                    bottomEnd = if (msg.isUser) 4.dp else 16.dp
                                ),
                                color = if (msg.isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
                                border = if (msg.isUser) null else BorderStroke(1.dp, ext.border),
                                modifier = Modifier.fillMaxWidth(0.9f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (msg.isStreaming && msg.text.isBlank()) {
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text("Slicko AI is crafting recommendations…", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            com.example.ui.components.SlickoShimmerBox(modifier = Modifier.fillMaxWidth().height(10.dp))
                                            com.example.ui.components.SlickoShimmerBox(modifier = Modifier.fillMaxWidth(0.72f).height(10.dp))
                                        }
                                    } else {
                                        Text(
                                            text = msg.text,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (msg.isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    if (!msg.isUser && !msg.isStreaming && msg.actionLabel != null && msg.actionType != null) {
                                        Button(
                                            onClick = { onExecuteAction(msg.actionType) },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = ext.ctaEspresso,
                                                contentColor = ext.onCtaEspresso
                                            ),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier.testTag("copilot_action_${msg.actionType.lowercase()}")
                                        ) {
                                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.size(6.dp))
                                            Text(msg.actionLabel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (aiState is AiTaskState.Error) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.roseBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = ext.roseFg, modifier = Modifier.size(18.dp))
                            Text(
                                text = aiState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.roseFg,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Input Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        placeholder = { Text("Ask for kits, size advice, coupons…") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("copilot_input_field")
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (input.isNotBlank()) {
                                    val text = input
                                    input = ""
                                    onSendPrompt(text)
                                }
                            },
                            enabled = aiState !is AiTaskState.Loading && aiState !is AiTaskState.Streaming,
                            modifier = Modifier.testTag("copilot_send_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send to Slicko AI", tint = Color.White)
                        }
                    }
                }
            } else {
                // AI Capsule Wardrobe & Trip Packer Tab
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 260.dp, max = 460.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Destination", style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(listOf("Goa", "Coorg", "Jaipur Wedding", "Manali", "Mumbai Work")) { preset ->
                                    val selected = tripDestination.equals(preset, ignoreCase = true)
                                    FilterChip(
                                        selected = selected,
                                        onClick = { tripDestination = preset },
                                        label = { Text(preset) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = SlickoEmerald,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = tripDestination,
                                onValueChange = { tripDestination = it },
                                label = { Text("Or enter any destination") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("trip_destination_input")
                            )
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Duration & Budget (₹)", style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(listOf(2, 3, 4, 5, 7)) { d ->
                                    FilterChip(
                                        selected = tripDays == d,
                                        onClick = { tripDays = d },
                                        label = { Text("$d Days") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = SlickoEmerald,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(listOf(3000, 5000, 8000, 15000)) { b ->
                                    FilterChip(
                                        selected = tripBudgetInr == b,
                                        onClick = { tripBudgetInr = b },
                                        label = { Text(formatInr(b)) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ext.ctaEspresso,
                                            selectedLabelColor = ext.onCtaEspresso
                                        )
                                    )
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("Beach & Resort", "Wedding Festive", "Smart Casual", "Hill Station").forEach { v ->
                                    FilterChip(
                                        selected = tripVibe == v,
                                        onClick = { tripVibe = v },
                                        label = { Text(v, style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = SlickoEmerald,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }
                        }
                    }

                    item {
                        SlickoEspressoButton(
                            text = if (tripPackerState is AiTaskState.Loading) "Curating Capsule with Gemini…" else "Generate AI Trip Capsule",
                            onClick = {
                                onGenerateTripPlan(tripDestination, tripDays, tripBudgetInr, tripVibe)
                            },
                            enabled = tripPackerState !is AiTaskState.Loading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("generate_trip_capsule_button")
                        )
                    }

                    when (tripPackerState) {
                        AiTaskState.Idle -> {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = ext.emeraldBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Gemini blends your delivered Virtual Wardrobe with live Slicko catalog pieces to craft a day-by-day packing checklist within your ₹ budget.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.emeraldFg,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                        AiTaskState.Loading, is AiTaskState.Streaming -> {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    com.example.ui.components.SlickoInlineShimmerCard(
                                        title = "Building your $tripDays-day $tripDestination packing list…",
                                        subtitle = "Balancing your wardrobe & Bengaluru catalog within budget"
                                    )
                                    com.example.ui.components.SlickoCatalogSkeletonGrid(isApparelOrSaree = true)
                                }
                            }
                        }
                        is AiTaskState.Error -> {
                            item {
                                Surface(shape = RoundedCornerShape(12.dp), color = ext.roseBg, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = tripPackerState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.roseFg,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                        is AiTaskState.Success -> {
                            val plan = tripPackerState.data
                            val recommendedProducts = plan.recommendedSlugs.mapNotNull { slug ->
                                catalog.firstOrNull { it.slug == slug }
                            }
                            item {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                                    border = BorderStroke(1.dp, SlickoEmerald.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(plan.tripTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                        SemanticStatusPill(plan.climateNote, PillTone.SKY)
                                        Text(plan.packingSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                        plan.outfitDays.forEach { day ->
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.surface,
                                                border = BorderStroke(1.dp, ext.border),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    Text(
                                                        text = "${day.dayLabel} • ${day.lookTitle}",
                                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                        color = SlickoEmerald
                                                    )
                                                    Text(day.stylingTip, style = MaterialTheme.typography.bodySmall)
                                                }
                                            }
                                        }

                                        if (plan.ownedWardrobeTips.isNotEmpty()) {
                                            Text("From Your Delivered Wardrobe", style = MaterialTheme.typography.labelLarge)
                                            plan.ownedWardrobeTips.forEach { tip ->
                                                Text("• $tip", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }

                                        if (recommendedProducts.isNotEmpty()) {
                                            val bundleSum = recommendedProducts.sumOf { it.priceInr }
                                            Text("Missing Pieces to Pack (${recommendedProducts.size})", style = MaterialTheme.typography.labelLarge)
                                            recommendedProducts.forEach { p ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(MaterialTheme.colorScheme.surface)
                                                        .clickable {
                                                            onDismiss()
                                                            onOpenProduct(p.slug)
                                                        }
                                                        .padding(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    SlickoProductImage(
                                                        imageUrl = p.imageUrl,
                                                        fallbackDrawableRes = p.primaryDrawable,
                                                        contentDescription = p.title,
                                                        modifier = Modifier
                                                            .size(48.dp)
                                                            .clip(RoundedCornerShape(10.dp))
                                                    )
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(p.title, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                        Text(formatInr(p.priceInr), style = TabularPriceStyle.copy(fontSize = 13.sp), color = SlickoEmerald)
                                                    }
                                                }
                                            }
                                            SlickoEspressoButton(
                                                text = "Add All ${recommendedProducts.size} Pieces to Cart • ${formatInr(bundleSum)}",
                                                onClick = {
                                                    onAddTripItemsToCart(recommendedProducts.map { it.slug })
                                                    onDismiss()
                                                },
                                                trailingIcon = {
                                                    Icon(Icons.Filled.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("add_trip_capsule_to_cart_button")
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiOutfitStylistCard(
    primaryProduct: Product,
    companions: List<Product>,
    stylistState: AiTaskState<String>,
    onRequestStylistNote: () -> Unit,
    onAddFullLook: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    val lookItems = listOf(primaryProduct) + companions.take(2)
    val rawTotal = lookItems.sumOf { it.priceInr }
    val bundleTotal = (rawTotal * 0.85).roundToInt()

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, SlickoEmerald.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("ai_outfit_stylist_card")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text("AI Outfit & Room Stylist", style = MaterialTheme.typography.titleMedium)
                }
                SemanticStatusPill("Save 15%", PillTone.EMERALD)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                lookItems.forEachIndexed { index, item ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Image(
                            painter = painterResource(id = item.primaryDrawable),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(66.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Text(
                            text = item.brand,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = formatInr(item.priceInr),
                            style = TabularPriceStyle.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (index < lookItems.lastIndex) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Gemini Stylist Note block
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    when (stylistState) {
                        AiTaskState.Idle -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Want Gemini to explain why this 3-piece pairing works?",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = onRequestStylistNote,
                                    modifier = Modifier.testTag("generate_stylist_note_button")
                                ) {
                                    Text("Style Tip")
                                }
                            }
                        }
                        AiTaskState.Loading -> {
                            com.example.ui.components.SlickoInlineShimmerCard(
                                title = "Styling your Bengaluru look with Gemini…"
                            )
                        }
                        is AiTaskState.Streaming -> {
                            Text(stylistState.partialText, style = MaterialTheme.typography.bodySmall)
                        }
                        is AiTaskState.Success -> {
                            Text(
                                text = stylistState.data,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        is AiTaskState.Error -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stylistState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.roseFg,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = onRequestStylistNote) { Text("Retry") }
                            }
                        }
                    }
                }
            }

            SlickoEspressoButton(
                text = "Add Full Look • ${formatInr(bundleTotal)} (Save 15%)",
                onClick = onAddFullLook,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_full_look_button")
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiReviewSummaryCloud(
    summaryState: AiTaskState<AiReviewSummaryResult>,
    onGenerateSummary: () -> Unit,
    onSelectSentimentTag: (String?) -> Unit,
    selectedSentimentTag: String?,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
            .fillMaxWidth()
            .testTag("ai_review_summary_cloud")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text("AI Review Summary", style = MaterialTheme.typography.titleMedium)
                }
                TextButton(
                    onClick = onGenerateSummary,
                    modifier = Modifier.testTag("summarize_reviews_ai_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(if (summaryState is AiTaskState.Success) "Refresh AI" else "Summarize with AI")
                }
            }

            when (summaryState) {
                AiTaskState.Idle -> {
                    Text(
                        text = "Tap \"Summarize with AI\" to distill verified buyer reviews into pros, fit watch-outs, and tappable sentiment pills via Gemini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                AiTaskState.Loading, is AiTaskState.Streaming -> {
                    com.example.ui.components.SlickoInlineShimmerCard(
                        title = "Analyzing verified buyer sentiment with Gemini…"
                    )
                }
                is AiTaskState.Error -> {
                    Surface(shape = RoundedCornerShape(12.dp), color = ext.roseBg, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = ext.roseFg, modifier = Modifier.size(18.dp))
                            Text(summaryState.message, style = MaterialTheme.typography.bodySmall, color = ext.roseFg)
                        }
                    }
                }
                is AiTaskState.Success -> {
                    val data = summaryState.data
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ext.emeraldBg.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.ThumbUp, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(14.dp))
                                Text("What Buyers Love", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = ext.emeraldFg)
                            }
                            data.whatBuyersLove.forEach { bullet ->
                                Text("• $bullet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }

                    if (data.headsUp.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ext.amberBg.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = ext.amberFg, modifier = Modifier.size(14.dp))
                                    Text("Heads Up", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = ext.amberFg)
                                }
                                data.headsUp.forEach { bullet ->
                                    Text("• $bullet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        data.sentimentPills.forEach { pill ->
                            val selected = selectedSentimentTag == pill.label
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    onSelectSentimentTag(if (selected) null else pill.label)
                                },
                                label = {
                                    Text(
                                        text = "${if (pill.isPositive) "★" else "⚠"} ${pill.label} (${pill.count})",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (pill.isPositive) MaterialTheme.colorScheme.primary else ext.amberFg,
                                    selectedLabelColor = if (pill.isPositive) MaterialTheme.colorScheme.onPrimary else Color.White
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
