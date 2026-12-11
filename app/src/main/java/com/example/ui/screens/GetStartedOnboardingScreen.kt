package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.remember
import com.example.R
import com.example.data.i18n.LocalLiteMode
import com.example.ui.components.SlickoBrandMark
import com.example.ui.components.slickoPressScale
import com.example.ui.components.slickoTactileClickable
import com.example.ui.theme.AntiqueGoldLuminous
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.RoyalGarnet
import com.example.ui.theme.SlickoDarkCanvas
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private data class OnboardingChapter(
    val stepBadge: String,
    val title: String,
    val subtitle: String,
    val drawableRes: Int,
    val icon: ImageVector,
    val highlights: List<String>
)

private val onboardingChapters = listOf(
    OnboardingChapter(
        stepBadge = "01 / 03 • CURATED LUXURY",
        title = "Royal Curations.\nEveryday Icons.",
        subtitle = "Discover 19 curated categories—from Banarasi bridal silks to flagship sneakers and studio audio—with live colour swatches and clear ₹ pricing.",
        drawableRes = R.drawable.img_onboarding_curated_style_1796967584601,
        icon = Icons.Filled.Checkroom,
        highlights = listOf("19 Categories", "Live Swatches", "Slicko Assured")
    ),
    OnboardingChapter(
        stepBadge = "02 / 03 • HYPERLOCAL SPEED",
        title = "60-Min Express &\nTry at Home.",
        subtitle = "Dispatched straight from Bengaluru dark stores to your door. Try up to 3 outfits at home, track riders live, and verify with Open-Box OTP.",
        drawableRes = R.drawable.img_onboarding_express_delivery_1796967587098,
        icon = Icons.Filled.Bolt,
        highlights = listOf("60-Min Express", "Try 3 at Home", "Open-Box OTP")
    ),
    OnboardingChapter(
        stepBadge = "03 / 03 • WALLET & SOCIAL AI",
        title = "Smart Wallet,\nAI & Friends' Polls.",
        subtitle = "Earn ₹100 cashback on ₹500+ apparel orders, unlock festive scratch cards, Snap-to-Shop any look with AI, and vote with friends.",
        drawableRes = R.drawable.img_onboarding_smart_wallet_1796967585426,
        icon = Icons.Filled.AccountBalanceWallet,
        highlights = listOf("₹100 Cashback", "Snap-to-Shop AI", "Outfit Polls")
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GetStartedOnboardingScreen(
    onGetStarted: () -> Unit,
    onAlreadyHaveAccount: () -> Unit
) {
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { onboardingChapters.size })
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val isLiteMode = LocalLiteMode.current
    val currentPage = pagerState.currentPage
    val isLastPage = currentPage == onboardingChapters.lastIndex

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SlickoDarkCanvas)
            .testTag("get_started_onboarding_screen")
    ) {
        // Full-bleed swipeable editorial artwork with subtle parallax depth
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val chapter = onboardingChapters[page]
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
            val scale = if (isLiteMode) 1f else 1f + (pageOffset * 0.08f).coerceAtMost(0.12f)
            val alpha = if (isLiteMode) 1f else (1f - (pageOffset * 0.35f)).coerceIn(0.6f, 1f)

            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = chapter.drawableRes),
                    contentDescription = chapter.title.replace("\n", " "),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                        }
                )
                // Top scrim for logo & skip legibility + deep editorial velvet scrim for bottom story card
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.00f to Color(0xCC12080C),
                                    0.22f to Color(0x2812080C),
                                    0.46f to Color(0x4E12080C),
                                    0.72f to Color(0xED12080C),
                                    1.00f to Color(0xFF12080C)
                                )
                            )
                        )
                )
            }
        }

        // Top Bar: Brand Logo + Skip Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SlickoBrandMark(
                showTagline = false,
                wordmarkColor = Color(0xFFF8EFEA),
                accentColor = AntiqueGoldLuminous
            )

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xB81E0F15),
                border = BorderStroke(1.dp, AntiqueGoldLuminous.copy(alpha = 0.36f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(999.dp))
                    .slickoTactileClickable(pressedScale = 0.97f) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onGetStarted()
                    }
                    .testTag("onboarding_skip_button")
            ) {
                Text(
                    text = if (isLastPage) "Sign In" else "Skip",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFFF8EFEA),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }

        // Bottom Frosted Editorial Story Card (centered & width-capped for tablet/foldable polish)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = Color(0xD81E0F15),
                border = BorderStroke(1.dp, AntiqueGoldLuminous.copy(alpha = 0.30f)),
                shadowElevation = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Subtle top specular champagne-gold highlight edge
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        AntiqueGoldLuminous.copy(alpha = 0.48f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AnimatedContent(
                            targetState = onboardingChapters[currentPage],
                            transitionSpec = {
                                if (isLiteMode) {
                                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                } else {
                                    fadeIn(tween(260, easing = FastOutSlowInEasing)) togetherWith
                                        fadeOut(tween(180))
                                }
                            },
                            label = "onboarding_story_content"
                        ) { chapter ->
                            Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                                // Quiet luxury editorial eyebrow
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = chapter.icon,
                                        contentDescription = null,
                                        tint = AntiqueGoldLuminous,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = chapter.stepBadge,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.4.sp
                                        ),
                                        color = AntiqueGoldLuminous
                                    )
                                }

                                // Editorial Playfair Display title with tighter tracking
                                Text(
                                    text = chapter.title,
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontFamily = PlayfairDisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 31.sp,
                                        lineHeight = 36.sp,
                                        letterSpacing = (-0.6).sp
                                    ),
                                    color = Color(0xFFFDF8F5)
                                )

                                Text(
                                    text = chapter.subtitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                                    color = Color(0xFFE6D5D9)
                                )

                                // Minimal dark-glass feature micro-tags
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    chapter.highlights.forEach { chip ->
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = Color(0x22F8EFEA),
                                            border = BorderStroke(1.dp, AntiqueGoldLuminous.copy(alpha = 0.24f))
                                        ) {
                                            Text(
                                                text = chip,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = Color(0xFFF8EFEA),
                                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                    Spacer(modifier = Modifier.height(2.dp))

                    // Animated page indicator dots
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        onboardingChapters.indices.forEach { idx ->
                            val active = idx == currentPage
                            val width by animateDpAsState(
                                targetValue = if (active) 28.dp else 8.dp,
                                animationSpec = tween(240),
                                label = "dot_width_$idx"
                            )
                            Box(
                                modifier = Modifier
                                    .height(8.dp)
                                    .width(width)
                                    .clip(CircleShape)
                                    .background(
                                        if (active) AntiqueGoldLuminous else Color(0xFFF8EFEA).copy(alpha = 0.28f)
                                    )
                                    .clickable {
                                        scope.launch { pagerState.animateScrollToPage(idx) }
                                    }
                            )
                        }
                    }

                    // Bottom Action Row: Back (when page > 0) + Next / Get Started CTA
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AnimatedVisibility(visible = currentPage > 0) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0x33F8EFEA),
                                border = BorderStroke(1.dp, Color(0x4DF8EFEA))
                            ) {
                                IconButton(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        scope.launch { pagerState.animateScrollToPage((currentPage - 1).coerceAtLeast(0)) }
                                    },
                                    modifier = Modifier
                                        .size(52.dp)
                                        .testTag("onboarding_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Previous slide",
                                        tint = Color(0xFFFDF8F5)
                                    )
                                }
                            }
                        }

                        val primaryCtaInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (isLastPage) {
                                    onGetStarted()
                                } else {
                                    scope.launch { pagerState.animateScrollToPage(currentPage + 1) }
                                }
                            },
                            interactionSource = primaryCtaInteraction,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isLastPage) AntiqueGoldLuminous else RoyalGarnet,
                                contentColor = if (isLastPage) Color(0xFF1A0A10) else Color(0xFFFDF8F5)
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isLastPage) Color(0xFFFFE599) else AntiqueGoldLuminous.copy(alpha = 0.55f)
                            ),
                            contentPadding = PaddingValues(vertical = 15.dp, horizontal = 20.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .slickoPressScale(primaryCtaInteraction, pressedScale = 0.97f)
                                .testTag(if (isLastPage) "onboarding_get_started_button" else "onboarding_next_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (isLastPage) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = if (isLastPage) "Get Started" else "Continue",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Secondary quick sign-in prompt
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onAlreadyHaveAccount()
                            }
                            .padding(vertical = 4.dp)
                            .testTag("onboarding_existing_account_link"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Already registered on Slicko? ",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD6C2C7)
                        )
                        Text(
                            text = "Sign In",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = AntiqueGoldLuminous
                        )
                    }
                }
                }
            }
        }
    }
}
