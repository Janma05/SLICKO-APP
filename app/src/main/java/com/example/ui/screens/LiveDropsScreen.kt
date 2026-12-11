package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.fashion.LiveDropChatMessage
import com.example.data.fashion.LiveDropData
import com.example.data.i18n.LocalLiteMode
import com.example.data.model.Product
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.components.SlickoProductImage
import com.example.ui.theme.RatingGold
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle
import kotlinx.coroutines.delay

@Composable
fun LiveDropsScreen(
    catalog: List<Product>,
    userName: String,
    onGrabDealToCart: (Product, Int) -> Unit,
    onBuyNowDeal: (Product, Int) -> Unit,
    onApplyDropCoupon: (String) -> Unit,
    onOpenProduct: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SlickoThemeTokens.extended
    val isLiteMode = LocalLiteMode.current
    val rooms = remember(catalog) { LiveDropData.buildLiveRooms(catalog) }
    var selectedRoomId by remember { mutableStateOf(rooms.first().id) }
    val activeRoom = rooms.firstOrNull { it.id == selectedRoomId } ?: rooms.first()
    val featuredProduct = remember(activeRoom, catalog) {
        catalog.firstOrNull { it.slug == activeRoom.featuredProduct.productSlug } ?: catalog.first()
    }
    val lineupProducts = remember(activeRoom, catalog) {
        activeRoom.lineupSlugs.mapNotNull { slug -> catalog.firstOrNull { it.slug == slug } }
    }

    var stockRemaining by remember(activeRoom.id) { mutableIntStateOf(activeRoom.featuredProduct.stockRemaining) }
    var viewerCount by remember(activeRoom.id) { mutableIntStateOf(activeRoom.viewerCount) }
    var heartCount by remember(activeRoom.id) { mutableIntStateOf(342) }
    var chatInput by remember { mutableStateOf("") }
    val chatMessages = remember(activeRoom.id) {
        mutableStateListOf<LiveDropChatMessage>().apply { addAll(activeRoom.initialChat) }
    }

    // Subtle live viewer & reaction pulse (disabled in Data-Saver Lite Mode)
    LaunchedEffect(activeRoom.id, isLiteMode) {
        if (!isLiteMode) {
            while (true) {
                delay(4500L)
                viewerCount += (-4..9).random()
                if (viewerCount < 300) viewerCount = 300
                heartCount += (1..5).random()
            }
        }
    }

    val pulseScale = if (isLiteMode) {
        1f
    } else {
        val transition = rememberInfiniteTransition(label = "live_badge_pulse")
        transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.07f,
            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
            label = "live_pulse"
        ).value
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("live_drops_back")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Column {
                            Text(
                                text = "Slicko Live Shopping Drops",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Creator-hosted flash steals • 60-Min Bengaluru stock",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFFDC2626),
                        modifier = Modifier.scale(pulseScale)
                    ) {
                        Text(
                            text = "● LIVE",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }
        },
        modifier = modifier.testTag("live_drops_screen")
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Room Switcher Pills
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(rooms, key = { it.id }) { room ->
                        val active = room.id == activeRoom.id
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) Color(room.accentHex) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (active) Color(room.accentHex) else ext.border),
                            modifier = Modifier
                                .testTag("live_room_pill_${room.id}")
                                .clickable { selectedRoomId = room.id }
                        ) {
                            Text(
                                text = room.title,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Studio Stage Visual Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, Color(activeRoom.accentHex).copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(256.dp)
                        .testTag("live_stage_card")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        SlickoProductImage(
                            imageUrl = featuredProduct.imageUrl,
                            fallbackDrawableRes = featuredProduct.primaryDrawable,
                            contentDescription = activeRoom.title,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color.Black.copy(alpha = 0.58f),
                                        0.45f to Color(activeRoom.accentHex).copy(alpha = 0.25f),
                                        1.0f to Color.Black.copy(alpha = 0.88f)
                                    )
                                )
                        )

                        // Top overlay: Host & Live Viewers
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter)
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.Black.copy(alpha = 0.55f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFEF4444))
                                    )
                                    Text(
                                        text = "${activeRoom.hostName} (${activeRoom.hostHandle})",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.Black.copy(alpha = 0.55f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.Visibility, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = "$viewerCount",
                                        color = Color.White,
                                        style = TabularNumericStyle.copy(fontSize = 11.sp)
                                    )
                                }
                            }
                        }

                        // Bottom overlay: Show Title + Reaction Tapper
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = RatingGold
                                ) {
                                    Text(
                                        text = activeRoom.featuredProduct.dropTag,
                                        color = Color(0xFF291D0A),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = activeRoom.title,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                                )
                                Text(
                                    text = activeRoom.hostSpecialty,
                                    color = Color.White.copy(alpha = 0.85f),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xFFE11D48),
                                modifier = Modifier
                                    .testTag("live_heart_reaction_button")
                                    .clickable { heartCount += 1 }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Filled.Favorite, contentDescription = "Send heart", tint = Color.White, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "$heartCount",
                                        color = Color.White,
                                        style = TabularNumericStyle.copy(fontSize = 12.sp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Pinned Flash-Deal Product Card with Live Stock Bar
            item {
                val stockRatio = (stockRemaining.toFloat() / activeRoom.featuredProduct.stockTotal.toFloat()).coerceIn(0f, 1f)
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, SlickoEmerald.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("live_pinned_deal_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onOpenProduct(featuredProduct.slug) }
                        ) {
                            SlickoProductImage(
                                imageUrl = featuredProduct.imageUrl,
                                fallbackDrawableRes = featuredProduct.primaryDrawable,
                                contentDescription = featuredProduct.title,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(featuredProduct.brand.uppercase(), style = MaterialTheme.typography.labelSmall, color = SlickoEmerald)
                                Text(
                                    text = featuredProduct.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = formatInr(activeRoom.featuredProduct.flashPriceInr),
                                        style = TabularPriceStyle.copy(fontSize = 17.sp),
                                        color = SlickoEmerald
                                    )
                                    Text(
                                        text = formatInr(featuredProduct.priceInr),
                                        style = TabularNumericStyle.copy(
                                            fontSize = 12.sp,
                                            textDecoration = TextDecoration.LineThrough
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Only $stockRemaining of ${activeRoom.featuredProduct.stockTotal} left at drop price",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ext.roseFg
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = ext.emeraldBg,
                                modifier = Modifier.clickable { onApplyDropCoupon(activeRoom.couponCode) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = ext.emeraldFg, modifier = Modifier.size(12.dp))
                                    Text(
                                        text = "Apply ${activeRoom.couponCode}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ext.emeraldFg
                                    )
                                }
                            }
                        }

                        LinearProgressIndicator(
                            progress = { stockRatio },
                            color = ext.roseFg,
                            trackColor = ext.border,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (stockRemaining > 1) stockRemaining -= 1
                                    onGrabDealToCart(featuredProduct, activeRoom.featuredProduct.flashPriceInr)
                                },
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("live_grab_add_cart")
                            ) {
                                Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Drop", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                            }
                            SlickoEspressoButton(
                                text = "Buy Now",
                                onClick = {
                                    if (stockRemaining > 1) stockRemaining -= 1
                                    onBuyNowDeal(featuredProduct, activeRoom.featuredProduct.flashPriceInr)
                                },
                                trailingIcon = {
                                    Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("live_grab_buy_now")
                            )
                        }
                    }
                }
            }

            // Live Shopper Chat Room
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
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
                            Text("Live Room Chat", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            SemanticStatusPill("${chatMessages.size} msgs", PillTone.SKY)
                        }

                        chatMessages.takeLast(5).forEach { msg ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (msg.isHost) ext.emeraldBg else MaterialTheme.colorScheme.background,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = msg.author,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (msg.isHost) ext.emeraldFg else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "• ${msg.cityTag}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(msg.text, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = chatInput,
                                onValueChange = { chatInput = it },
                                placeholder = { Text("Ask host about sizing, fabric or ETA…") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("live_chat_input")
                            )
                            Button(
                                onClick = {
                                    if (chatInput.isNotBlank()) {
                                        chatMessages.add(
                                            LiveDropChatMessage(
                                                id = "u_${System.currentTimeMillis()}",
                                                author = userName.substringBefore(" ").ifBlank { "You" },
                                                cityTag = "Bengaluru",
                                                text = chatInput.trim()
                                            )
                                        )
                                        chatInput = ""
                                    }
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = SlickoEmerald),
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("live_chat_send")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send live message", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // Up Next in This Show Lineup
            if (lineupProducts.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Up Next in This Live Show", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(lineupProducts, key = { it.slug }) { prod ->
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, ext.border),
                                    modifier = Modifier
                                        .width(150.dp)
                                        .clickable { onOpenProduct(prod.slug) }
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        SlickoProductImage(
                                            imageUrl = prod.imageUrl,
                                            fallbackDrawableRes = prod.primaryDrawable,
                                            contentDescription = prod.title,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(92.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                        Text(prod.brand, style = MaterialTheme.typography.labelSmall, color = SlickoEmerald, maxLines = 1)
                                        Text(prod.title, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(formatInr(prod.priceInr), style = TabularPriceStyle.copy(fontSize = 13.sp))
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
