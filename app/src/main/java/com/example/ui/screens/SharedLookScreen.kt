package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.OutlinedButton
import com.example.data.cloud.SlickoGoogleSignInButton
import com.example.data.fashion.SharedLookSession
import com.example.data.model.formatInr
import com.example.ui.components.PillTone
import com.example.ui.components.SemanticStatusPill
import com.example.ui.components.SlickoEspressoButton
import com.example.ui.components.SlickoProductImage
import com.example.ui.theme.SlickoEmerald
import com.example.ui.theme.SlickoThemeTokens
import com.example.ui.theme.TabularNumericStyle
import com.example.ui.theme.TabularPriceStyle
import com.google.firebase.auth.FirebaseUser

@Composable
fun SharedLookScreen(
    session: SharedLookSession,
    onVoteItem: (productSlug: String, isLove: Boolean) -> Unit,
    onPostComment: (author: String, note: String) -> Unit,
    onOpenProduct: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    isCloudSignedIn: Boolean = false,
    isCloudSyncing: Boolean = false,
    isTokenSyncedToCloud: Boolean = false,
    onGoogleAuthSuccess: (FirebaseUser?) -> Unit = {},
    onGoogleAuthError: (String) -> Unit = {},
    onSyncPollToCloud: () -> Unit = {},
    onJoinPollByToken: (String) -> Unit = {}
) {
    val ext = SlickoThemeTokens.extended
    val context = LocalContext.current
    val shareUrl = "https://slicko.in/shared-look/${session.token}"
    var friendName by remember { mutableStateOf("") }
    var friendNote by remember { mutableStateOf("") }
    var joinPollCode by remember { mutableStateOf("") }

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
                        IconButton(onClick = onBack, modifier = Modifier.testTag("shared_look_back")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Column {
                            Text("Friends' Outfit Poll", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Text(
                                text = "Public Link • No login needed to vote",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    SemanticStatusPill("Live Poll", PillTone.EMERALD)
                    Spacer(modifier = Modifier.size(8.dp))
                }
            }
        },
        modifier = modifier.testTag("shared_look_screen")
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // WhatsApp Share Link Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ext.emeraldBg),
                    border = BorderStroke(1.dp, SlickoEmerald.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = session.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ext.emeraldFg
                        )
                        Text(
                            text = "Shared by ${session.createdBy} • $shareUrl",
                            style = TabularNumericStyle.copy(fontSize = 11.sp),
                            color = ext.emeraldFg.copy(alpha = 0.85f)
                        )
                        SlickoEspressoButton(
                            text = "Share on WhatsApp for Votes",
                            onClick = {
                                val text = "Help me pick my outfit on SLICKO! Vote live using code ${session.token} → $shareUrl"
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share SLICKO Poll on WhatsApp"))
                            },
                            trailingIcon = {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shared_look_whatsapp_button")
                        )
                    }
                }
            }

            // Live Firestore Cloud Sync Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, if (isTokenSyncedToCloud) SlickoEmerald else ext.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shared_look_cloud_sync_card")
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isTokenSyncedToCloud) Icons.Filled.CloudDone else Icons.Filled.CloudSync,
                                    contentDescription = null,
                                    tint = SlickoEmerald,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text("Live Cloud Poll Sync", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text(
                                        text = if (isTokenSyncedToCloud) "Real-time Firestore sync ON • Code ${session.token}"
                                        else "Sync votes & notes live across friends' devices",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            SemanticStatusPill(
                                text = if (isTokenSyncedToCloud) "Cloud Live" else "Local",
                                tone = if (isTokenSyncedToCloud) PillTone.EMERALD else PillTone.SKY
                            )
                        }

                        if (!isCloudSignedIn) {
                            SlickoGoogleSignInButton(
                                label = "Sign in with Google for Live Poll Sync",
                                onAuthSuccess = onGoogleAuthSuccess,
                                onAuthError = onGoogleAuthError,
                                modifier = Modifier.fillMaxWidth(),
                                testTagValue = "shared_look_google_signin_button"
                            )
                        } else {
                            OutlinedButton(
                                onClick = onSyncPollToCloud,
                                enabled = !isCloudSyncing,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SlickoEmerald),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("shared_look_publish_cloud_button")
                            ) {
                                Text(
                                    text = when {
                                        isCloudSyncing -> "Syncing to SLICKO Cloud…"
                                        isTokenSyncedToCloud -> "Push Latest Votes to Cloud (${session.token})"
                                        else -> "Publish Poll Live to SLICKO Cloud"
                                    },
                                    color = SlickoEmerald,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = joinPollCode,
                                    onValueChange = { joinPollCode = it.uppercase() },
                                    label = { Text("Join friend's poll code") },
                                    placeholder = { Text("SLK-LOOK-2026") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = {
                                        if (joinPollCode.isNotBlank()) {
                                            onJoinPollByToken(joinPollCode)
                                            joinPollCode = ""
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("shared_look_join_code_button")
                                ) {
                                    Text("Join")
                                }
                            }
                        }
                    }
                }
            }

            // Votable Look Items
            items(session.items, key = { it.productSlug }) { item ->
                val totalVotes = (item.loveVotes + item.skipVotes).coerceAtLeast(1)
                val loveRatio = item.loveVotes.toFloat() / totalVotes.toFloat()

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shared_vote_card_${item.productSlug}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onOpenProduct(item.productSlug) }
                        ) {
                            SlickoProductImage(
                                imageUrl = item.imageUrl,
                                fallbackDrawableRes = item.drawableRes,
                                contentDescription = item.title,
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(item.brand.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(item.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(item.variantLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatInr(item.priceInr), style = TabularPriceStyle.copy(fontSize = 15.sp))
                            }
                        }

                        LinearProgressIndicator(
                            progress = { loveRatio },
                            color = SlickoEmerald,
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
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ext.emeraldBg,
                                border = BorderStroke(1.dp, SlickoEmerald.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("vote_love_${item.productSlug}")
                                    .clickable { onVoteItem(item.productSlug, true) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Favorite, contentDescription = null, tint = ext.roseFg, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = "Love It (${item.loveVotes})",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = ext.emeraldFg
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, ext.border),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("vote_skip_${item.productSlug}")
                                    .clickable { onVoteItem(item.productSlug, false) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.ThumbDown, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = "Skip (${item.skipVotes})",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Friends' Notes (No Account Required)
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.ChatBubbleOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text("Friends' Notes (${session.comments.size})", style = MaterialTheme.typography.titleMedium)
                        }

                        session.comments.forEach { comment ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.background,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(comment.author, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                        Text(comment.timestamp, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(comment.note, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }

                        HorizontalDivider(color = ext.border)

                        OutlinedTextField(
                            value = friendName,
                            onValueChange = { friendName = it },
                            label = { Text("Your Name (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = friendNote,
                            onValueChange = { friendNote = it },
                            label = { Text("Drop a quick style tip...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shared_look_note_input")
                        )
                        SlickoEspressoButton(
                            text = "Post Note",
                            onClick = {
                                if (friendNote.isNotBlank()) {
                                    onPostComment(friendName, friendNote)
                                    friendNote = ""
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shared_look_post_note_button")
                        )
                    }
                }
            }
        }
    }
}
