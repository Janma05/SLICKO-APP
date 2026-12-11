package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.HelpFaqItem
import com.example.data.catalog.SupportAndAlertsData
import com.example.data.model.SupportTicket
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoEmeraldPressed
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle

@Composable
fun HelpCentreScreen(
    tickets: List<SupportTicket>,
    orderNumbers: List<String>,
    onBack: () -> Unit,
    onTrackOrder: (String) -> Unit,
    onOpenSmartWallet: () -> Unit,
    onOpenOrders: () -> Unit,
    onSubmitTicket: (
        topic: String,
        orderNumber: String,
        subject: String,
        message: String,
        preferredChannel: String
    ) -> SupportTicket
) {
    val ext = SlickoThemeTokens.extended
    var faqQuery by remember { mutableStateOf("") }
    var selectedTopic by remember { mutableStateOf("All") }
    var expandedFaqId by remember { mutableStateOf<String?>(SupportAndAlertsData.faqs.first().id) }

    val orderOptions = remember(orderNumbers) {
        val base = listOf("#SLK12345", "#SLK12344")
        val extras = orderNumbers.map { if (it.startsWith("#")) it else "#$it" }
        (extras + base).distinct() + "General Inquiry"
    }
    var selectedOrder by remember(orderOptions) { mutableStateOf(orderOptions.first()) }
    var selectedIssueCategory by remember { mutableStateOf(SupportAndAlertsData.issueCategories.first()) }
    var subjectInput by remember { mutableStateOf("") }
    var detailsInput by remember { mutableStateOf("") }
    var preferredChannel by remember { mutableStateOf("WhatsApp") }
    var formError by remember { mutableStateOf<String?>(null) }
    var lastSubmittedTicket by remember { mutableStateOf<SupportTicket?>(null) }

    val matchingFaqs = remember(faqQuery, selectedTopic) {
        val q = faqQuery.trim().lowercase()
        SupportAndAlertsData.faqs.filter { faq ->
            val topicOk = selectedTopic == "All" || faq.topic.equals(selectedTopic, ignoreCase = true)
            val queryOk = q.isBlank() ||
                faq.question.lowercase().contains(q) ||
                faq.answer.lowercase().contains(q) ||
                faq.topic.lowercase().contains(q) ||
                faq.keywords.any { it.lowercase().contains(q) }
            topicOk && queryOk
        }
    }

    val latestOrderId = remember(orderNumbers) {
        orderNumbers.firstOrNull()?.removePrefix("#") ?: "SLK12345"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        // Top App Bar
        Surface(color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("help_centre_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        Text("Help Centre", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = "24x7 Indian Shopper Support • Bengaluru Desk",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                SemanticStatusPill("24x7 Live", PillTone.EMERALD)
            }
        }
        HorizontalDivider(color = ext.border)

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 720.dp

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Emerald Hero Search Banner
                item {
                    HeroSearchBanner(
                        query = faqQuery,
                        onQueryChange = { faqQuery = it },
                        onQuickSuggestion = { suggestion ->
                            faqQuery = suggestion
                            selectedTopic = "All"
                        }
                    )
                }

                // 2. Four Quick Self-Serve Action Cards
                item {
                    QuickSelfServeGrid(
                        isWide = isWide,
                        onTrackOrder = { onTrackOrder(latestOrderId) },
                        onSmartWallet = onOpenSmartWallet,
                        onReturnsSwaps = {
                            selectedTopic = "Sarees & Returns"
                            faqQuery = ""
                            expandedFaqId = "faq_banarasi_saree_returns"
                            onOpenOrders()
                        },
                        onUpiSecurity = {
                            selectedTopic = "UPI & Refunds"
                            faqQuery = ""
                            expandedFaqId = "faq_refund_timelines"
                        }
                    )
                }

                // 3 & 4. Adaptive Two-Column (Wide) or Stacked (Compact) FAQ Accordion + Ticket Form & Tracker
                if (isWide) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(1.05f),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FaqAccordionSection(
                                    selectedTopic = selectedTopic,
                                    onSelectTopic = { selectedTopic = it },
                                    faqs = matchingFaqs,
                                    faqQuery = faqQuery,
                                    expandedFaqId = expandedFaqId,
                                    onToggleFaq = { id -> expandedFaqId = if (expandedFaqId == id) null else id }
                                )
                            }
                            Column(
                                modifier = Modifier.weight(0.95f),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                SupportRequestFormCard(
                                    orderOptions = orderOptions,
                                    selectedOrder = selectedOrder,
                                    onSelectOrder = { selectedOrder = it },
                                    selectedCategory = selectedIssueCategory,
                                    onSelectCategory = { selectedIssueCategory = it },
                                    subject = subjectInput,
                                    onSubjectChange = { subjectInput = it; formError = null },
                                    details = detailsInput,
                                    onDetailsChange = { detailsInput = it; formError = null },
                                    preferredChannel = preferredChannel,
                                    onSelectChannel = { preferredChannel = it },
                                    formError = formError,
                                    lastSubmittedTicket = lastSubmittedTicket,
                                    onSubmit = {
                                        if (subjectInput.trim().length < 3 || detailsInput.trim().length < 6) {
                                            formError = "Please enter a brief subject and at least 6 characters of details."
                                        } else {
                                            lastSubmittedTicket = onSubmitTicket(
                                                selectedIssueCategory,
                                                selectedOrder,
                                                subjectInput.trim(),
                                                detailsInput.trim(),
                                                preferredChannel
                                            )
                                            subjectInput = ""
                                            detailsInput = ""
                                            formError = null
                                        }
                                    }
                                )
                                RecentTicketsSection(tickets = tickets)
                            }
                        }
                    }
                } else {
                    item {
                        FaqAccordionSection(
                            selectedTopic = selectedTopic,
                            onSelectTopic = { selectedTopic = it },
                            faqs = matchingFaqs,
                            faqQuery = faqQuery,
                            expandedFaqId = expandedFaqId,
                            onToggleFaq = { id -> expandedFaqId = if (expandedFaqId == id) null else id }
                        )
                    }
                    item {
                        SupportRequestFormCard(
                            orderOptions = orderOptions,
                            selectedOrder = selectedOrder,
                            onSelectOrder = { selectedOrder = it },
                            selectedCategory = selectedIssueCategory,
                            onSelectCategory = { selectedIssueCategory = it },
                            subject = subjectInput,
                            onSubjectChange = { subjectInput = it; formError = null },
                            details = detailsInput,
                            onDetailsChange = { detailsInput = it; formError = null },
                            preferredChannel = preferredChannel,
                            onSelectChannel = { preferredChannel = it },
                            formError = formError,
                            lastSubmittedTicket = lastSubmittedTicket,
                            onSubmit = {
                                if (subjectInput.trim().length < 3 || detailsInput.trim().length < 6) {
                                    formError = "Please enter a brief subject and at least 6 characters of details."
                                } else {
                                    lastSubmittedTicket = onSubmitTicket(
                                        selectedIssueCategory,
                                        selectedOrder,
                                        subjectInput.trim(),
                                        detailsInput.trim(),
                                        preferredChannel
                                    )
                                    subjectInput = ""
                                    detailsInput = ""
                                    formError = null
                                }
                            }
                        )
                    }
                    item {
                        RecentTicketsSection(tickets = tickets)
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun HeroSearchBanner(
    query: String,
    onQueryChange: (String) -> Unit,
    onQuickSuggestion: (String) -> Unit
) {
    val suggestions = listOf("₹100 cashback", "UPI refund", "saree blouse piece", "560041")
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("help_hero_search_banner")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(SlickoEmerald, SlickoEmeraldPressed)
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "How can we help you today?",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = "Instant answers on ₹100 Smart Wallet cashback, UPI refunds, Banarasi saree exchanges & Bengaluru deliveries.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.88f)
                )

                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = SlickoEmerald)
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = SlickoEmerald)
                            }
                        }
                    },
                    placeholder = {
                        Text(
                            text = "Try \"₹100 cashback\", \"UPI refund\", \"saree blouse piece\"...",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedTextColor = Color(0xFF1C1917),
                        unfocusedTextColor = Color(0xFF1C1917),
                        focusedBorderColor = Color(0xFFFCD34D),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("help_faq_search_input")
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(suggestions) { chip ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .clickable { onQuickSuggestion(chip) }
                                .testTag("help_quick_chip_${chip.lowercase().replace(" ", "_")}")
                        ) {
                            Text(
                                text = chip,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class QuickActionSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentBg: Color,
    val accentFg: Color,
    val onClick: () -> Unit
)

@Composable
private fun QuickSelfServeGrid(
    isWide: Boolean,
    onTrackOrder: () -> Unit,
    onSmartWallet: () -> Unit,
    onReturnsSwaps: () -> Unit,
    onUpiSecurity: () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    val actions = listOf(
        QuickActionSpec(
            id = "track_order",
            title = "Track Your Order",
            subtitle = "Live Bengaluru OTP & ETA",
            icon = Icons.Filled.LocalShipping,
            accentBg = ext.skyBg,
            accentFg = ext.skyFg,
            onClick = onTrackOrder
        ),
        QuickActionSpec(
            id = "smart_wallet_cashback",
            title = "Smart Wallet & ₹100 Cashback",
            subtitle = "₹500+ eligible categories",
            icon = Icons.Filled.AccountBalanceWallet,
            accentBg = ext.emeraldBg,
            accentFg = ext.emeraldFg,
            onClick = onSmartWallet
        ),
        QuickActionSpec(
            id = "returns_size_swaps",
            title = "Returns & Size Swaps",
            subtitle = "Free 7-day doorstep pickup",
            icon = Icons.Filled.Autorenew,
            accentBg = ext.amberBg,
            accentFg = ext.amberFg,
            onClick = onReturnsSwaps
        ),
        QuickActionSpec(
            id = "upi_payment_security",
            title = "UPI & Payment Security",
            subtitle = "Instant wallet & 2–24h UPI",
            icon = Icons.Filled.VerifiedUser,
            accentBg = ext.roseBg,
            accentFg = ext.roseFg,
            onClick = onUpiSecurity
        )
    )

    if (isWide) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            actions.forEach { spec ->
                QuickActionCard(spec = spec, modifier = Modifier.weight(1f))
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            actions.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { spec ->
                        QuickActionCard(spec = spec, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionCard(spec: QuickActionSpec, modifier: Modifier = Modifier) {
    val ext = SlickoThemeTokens.extended
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = modifier
            .testTag("help_quick_action_${spec.id}")
            .clickable { spec.onClick() }
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(spec.accentBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = spec.icon,
                    contentDescription = spec.title,
                    tint = spec.accentFg,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = spec.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = spec.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FaqAccordionSection(
    selectedTopic: String,
    onSelectTopic: (String) -> Unit,
    faqs: List<HelpFaqItem>,
    faqQuery: String,
    expandedFaqId: String?,
    onToggleFaq: (String) -> Unit
) {
    val ext = SlickoThemeTokens.extended

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Indian E-Commerce FAQs", style = MaterialTheme.typography.titleLarge)
            Text(
                text = "${faqs.size} topics",
                style = TabularNumericStyle.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(SupportAndAlertsData.faqTopics) { topic ->
                val active = topic == selectedTopic
                FilterChip(
                    selected = active,
                    onClick = { onSelectTopic(topic) },
                    label = {
                        Text(
                            text = topic,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    },
                    shape = RoundedCornerShape(999.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SlickoEmerald,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("faq_topic_${topic.lowercase().replace(" ", "_")}")
                )
            }
        }

        if (faqs.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No matching FAQs for \"$faqQuery\". Raise a support request right below and our Bengaluru desk will respond quickly.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp)
                )
            }
        } else {
            faqs.forEach { faq ->
                val expanded = expandedFaqId == faq.id
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(if (expanded) 1.5.dp else 1.dp, if (expanded) SlickoEmerald else ext.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("faq_item_${faq.id}")
                        .clickable { onToggleFaq(faq.id) }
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.HelpOutline,
                                    contentDescription = null,
                                    tint = SlickoEmerald,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = faq.topic,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = SlickoEmerald
                                    )
                                    Text(
                                        text = faq.question,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = if (expanded) "Collapse" else "Expand",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        AnimatedVisibility(visible = expanded) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                HorizontalDivider(color = ext.border)
                                Text(
                                    text = faq.answer,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SupportRequestFormCard(
    orderOptions: List<String>,
    selectedOrder: String,
    onSelectOrder: (String) -> Unit,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    subject: String,
    onSubjectChange: (String) -> Unit,
    details: String,
    onDetailsChange: (String) -> Unit,
    preferredChannel: String,
    onSelectChannel: (String) -> Unit,
    formError: String?,
    lastSubmittedTicket: SupportTicket?,
    onSubmit: () -> Unit
) {
    val ext = SlickoThemeTokens.extended
    var orderDropdownOpen by remember { mutableStateOf(false) }
    var categoryDropdownOpen by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(ext.emeraldBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = ext.emeraldFg)
                }
                Column {
                    Text("Raise a Support Request", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Instant ticket ID & live Bengaluru agent assignment",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Emerald Confirmation Banner when a ticket was just submitted
            AnimatedVisibility(visible = lastSubmittedTicket != null) {
                lastSubmittedTicket?.let { tkt ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SlickoEmerald,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("help_ticket_confirmation_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFFFCD34D),
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Ticket ${tkt.id} Created • Open & Assigned",
                                    style = TabularNumericStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "We'll send live updates for ${tkt.orderNumber} via ${tkt.preferredChannel}.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }
            }

            // Order ID Dropdown Selector (#SLK12345, #SLK12344, General Inquiry)
            ExposedDropdownMenuBox(
                expanded = orderDropdownOpen,
                onExpandedChange = { orderDropdownOpen = !orderDropdownOpen }
            ) {
                OutlinedTextField(
                    value = selectedOrder,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Order ID") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = orderDropdownOpen) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .testTag("help_ticket_order_selector")
                )
                ExposedDropdownMenu(
                    expanded = orderDropdownOpen,
                    onDismissRequest = { orderDropdownOpen = false }
                ) {
                    orderOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option, style = TabularNumericStyle.copy(fontSize = 14.sp)) },
                            onClick = {
                                onSelectOrder(option)
                                orderDropdownOpen = false
                            }
                        )
                    }
                }
            }

            // Issue Category Dropdown
            ExposedDropdownMenuBox(
                expanded = categoryDropdownOpen,
                onExpandedChange = { categoryDropdownOpen = !categoryDropdownOpen }
            ) {
                OutlinedTextField(
                    value = selectedCategory,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Issue Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownOpen) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .testTag("help_ticket_category_selector")
                )
                ExposedDropdownMenu(
                    expanded = categoryDropdownOpen,
                    onDismissRequest = { categoryDropdownOpen = false }
                ) {
                    SupportAndAlertsData.issueCategories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category) },
                            onClick = {
                                onSelectCategory(category)
                                categoryDropdownOpen = false
                            }
                        )
                    }
                }
            }

            // Subject Field
            OutlinedTextField(
                value = subject,
                onValueChange = onSubjectChange,
                label = { Text("Subject") },
                placeholder = { Text("e.g., ₹100 cashback status or saree colour exchange") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("help_ticket_subject_input")
            )

            // Details Textarea
            OutlinedTextField(
                value = details,
                onValueChange = onDetailsChange,
                label = { Text("Details") },
                placeholder = { Text("Share order details, PIN code (560041), or refund reference...") },
                minLines = 3,
                maxLines = 5,
                isError = formError != null,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("help_ticket_message_input")
            )

            // Preferred Update Channel Toggle (WhatsApp vs Email)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Preferred Update Channel",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ChannelToggleChip(
                        label = "WhatsApp",
                        icon = Icons.Filled.Chat,
                        selected = preferredChannel == "WhatsApp",
                        onClick = { onSelectChannel("WhatsApp") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("help_channel_whatsapp")
                    )
                    ChannelToggleChip(
                        label = "Email",
                        icon = Icons.Filled.Email,
                        selected = preferredChannel == "Email",
                        onClick = { onSelectChannel("Email") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("help_channel_email")
                    )
                }
            }

            if (formError != null) {
                Text(
                    text = formError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelSmall
                )
            }

            SlickoEspressoButton(
                text = "Submit Support Request",
                onClick = onSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("help_ticket_submit_button")
            )
        }
    }
}

@Composable
private fun ChannelToggleChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) SlickoEmerald else MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, if (selected) SlickoEmerald else ext.border),
        modifier = modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 11.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun RecentTicketsSection(tickets: List<SupportTicket>) {
    val ext = SlickoThemeTokens.extended
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Your Recent Tickets", style = MaterialTheme.typography.titleLarge)
            SemanticStatusPill("${tickets.size} Active", PillTone.SKY)
        }

        if (tickets.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No support tickets raised yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp)
                )
            }
        } else {
            tickets.forEach { ticket ->
                val isOpen = ticket.status.contains("Open", ignoreCase = true)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (isOpen) SlickoEmerald.copy(alpha = 0.4f) else ext.border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("support_ticket_${ticket.id}")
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
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isOpen) SlickoEmerald else ext.amberFg,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = ticket.id,
                                    style = TabularNumericStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                )
                            }
                            SemanticStatusPill(
                                text = ticket.status,
                                tone = if (isOpen) PillTone.EMERALD else PillTone.AMBER
                            )
                        }

                        if (ticket.subject.isNotBlank()) {
                            Text(
                                text = ticket.subject,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Text(
                            text = ticket.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${ticket.orderNumber} • ${ticket.topic}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = SlickoEmerald,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${ticket.preferredChannel} • ${ticket.createdAt}",
                                style = TabularNumericStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
