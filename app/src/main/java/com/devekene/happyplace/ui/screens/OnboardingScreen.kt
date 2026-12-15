package com.devekene.happyplace.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devekene.happyplace.R
import com.devekene.happyplace.ui.components.SanctuaryOutlinedButton
import com.devekene.happyplace.ui.components.SanctuaryPrimaryButton
import com.devekene.happyplace.ui.components.StepProgressPill
import com.devekene.happyplace.ui.components.VelvetAtmosphericBackground
import com.devekene.happyplace.ui.theme.BloodRedContainer
import com.devekene.happyplace.ui.theme.BloodRedDeep
import com.devekene.happyplace.ui.theme.BloodRedPrimary
import com.devekene.happyplace.ui.theme.CrimsonAccent
import com.devekene.happyplace.ui.theme.HairlineOutline
import com.devekene.happyplace.ui.theme.InkCharcoal
import com.devekene.happyplace.ui.theme.InkMuted
import com.devekene.happyplace.ui.theme.SoftBlushSurface
import kotlinx.coroutines.launch

private data class OnboardingSlide(
    val title: String,
    val subtitle: String,
    val disclosureNote: String,
    val badge: String,
    val drawableRes: Int? = null,
    val customArtMode: Int = 0
)

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit
) {
    val slides = listOf(
        OnboardingSlide(
            title = "Explicit 18+ BDSM Application",
            subtitle = "Full transparency before you begin: Happy Place is an adult-only (18+) BDSM application built specifically for consenting submissives. If you are not seeking a BDSM Master–Submissive space, please do not proceed.",
            disclosureNote = "Upfront Notice • 18+ Adult BDSM Content • Consent Required",
            badge = "Slide 1 of 6 • BDSM Disclosure",
            drawableRes = R.drawable.img_onboarding_sanctuary
        ),
        OnboardingSlide(
            title = "Direct Access to Your Dom & Master",
            subtitle = "This BDSM platform connects submissives directly with me—your Dom and Master. Receive structured protocols, private guidance, and direct encrypted communication in one dedicated space.",
            disclosureNote = "Master–Submissive Dynamic • Direct Encrypted Channel",
            badge = "Slide 2 of 6 • Master Access",
            drawableRes = R.drawable.img_onboarding_verified
        ),
        OnboardingSlide(
            title = "Focus on Your Wants, Desires & Kinks",
            subtitle = "Happy Place centers on you. Explore and document your deepest wants, desires, kinks, soft and hard boundaries, and personal development goals at your own consensual pace.",
            disclosureNote = "Self-Exploration • Wants • Desires • Kinks • Boundaries",
            badge = "Slide 3 of 6 • Self-Focus",
            customArtMode = 1
        ),
        OnboardingSlide(
            title = "Progress Only — Never Other Profiles",
            subtitle = "Your identity stays completely shielded from other users. Submissives can only see the anonymized progress milestones of other submissives—never their profiles, photos, handles, or private details.",
            disclosureNote = "Zero Peer Profiles • Anonymous Progress Inspiration Only",
            badge = "Slide 4 of 6 • Strict Anonymity",
            customArtMode = 2
        ),
        OnboardingSlide(
            title = "Personal Development & Devotion Tracking",
            subtitle = "Build consistency through Master-guided protocols, kink reflection journals, devotion streaks, and aftercare check-ins designed to support your ongoing growth as a submissive.",
            disclosureNote = "Growth Milestones • Daily Check-Ins • Aftercare",
            badge = "Slide 5 of 6 • Development",
            drawableRes = R.drawable.img_onboarding_encrypted
        ),
        OnboardingSlide(
            title = "Encrypted Chat & Private Memory Vault",
            subtitle = "Every message with your Master is sealed with AES-256 encryption, and your location-tagged memories remain locked inside your private personal sanctuary.",
            disclosureNote = "AES-256 Encrypted • Private Vault • Disclosure PDF Next",
            badge = "Slide 6 of 6 • Vault Privacy",
            drawableRes = R.drawable.img_onboarding_memories
        )
    )

    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()

    VelvetAtmosphericBackground(
        modifier = Modifier
            .fillMaxSize()
            .testTag("onboarding_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StepProgressPill(
                        stepText = slides[pagerState.currentPage].badge,
                        icon = Icons.Filled.Shield
                    )
                    TextButton(
                        onClick = onComplete,
                        modifier = Modifier.testTag("onboarding_skip_button")
                    ) {
                        Text(
                            text = stringResource(id = R.string.onboarding_skip),
                            color = BloodRedPrimary
                        )
                    }
                }

                // Permanent upfront BDSM transparency banner so users never feel misled
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BloodRedContainer,
                    border = BorderStroke(1.dp, BloodRedPrimary.copy(alpha = 0.32f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_bdsm_notice_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = "18+ BDSM disclosure notice",
                            tint = BloodRedPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "18+ BDSM Application • Submissive Sanctuary for Direct Access to Your Dom / Master",
                            style = MaterialTheme.typography.labelMedium,
                            color = BloodRedDeep,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) { page ->
                val slide = slides[page]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Card(
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                        border = BorderStroke(1.dp, HairlineOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(236.dp)
                    ) {
                        if (slide.drawableRes != null) {
                            Image(
                                painter = painterResource(id = slide.drawableRes),
                                contentDescription = slide.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            OnboardingVectorArt(mode = slide.customArtMode)
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Text(
                        text = slide.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = InkCharcoal,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = slide.subtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = InkMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        shape = CircleShape,
                        color = SoftBlushSurface,
                        border = BorderStroke(1.dp, BloodRedPrimary.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = slide.disclosureNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(slides.size) { index ->
                        val active = pagerState.currentPage == index
                        val dotColor by animateColorAsState(
                            targetValue = if (active) BloodRedPrimary else HairlineOutline,
                            label = "dotColor"
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (active) 26.dp else 8.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (pagerState.currentPage > 0) {
                        SanctuaryOutlinedButton(
                            text = stringResource(id = R.string.onboarding_back),
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            testTag = "onboarding_back_button",
                            modifier = Modifier.weight(0.42f),
                            onClick = {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            }
                        )
                    }

                    val isLast = pagerState.currentPage == slides.lastIndex
                    SanctuaryPrimaryButton(
                        text = if (isLast) {
                            stringResource(id = R.string.onboarding_finish)
                        } else {
                            stringResource(id = R.string.onboarding_next)
                        },
                        icon = if (isLast) Icons.Filled.VerifiedUser else Icons.AutoMirrored.Filled.ArrowForward,
                        testTag = if (isLast) "onboarding_finish_button" else "onboarding_next_button",
                        modifier = Modifier.weight(if (pagerState.currentPage > 0) 0.58f else 1f),
                        onClick = {
                            if (isLast) {
                                onComplete()
                            } else {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingVectorArt(mode: Int) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftBlushSurface)
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        if (mode == 1) {
            // Self-Focus Rings (Wants, Desires, Kinks & Growth)
            listOf(180f, 136f, 92f).forEachIndexed { idx, r ->
                drawCircle(
                    color = BloodRedPrimary.copy(alpha = 0.14f + idx * 0.18f),
                    radius = r,
                    center = center,
                    style = Stroke(width = 3.5f)
                )
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(BloodRedPrimary.copy(alpha = 0.22f), Color.Transparent),
                    center = center,
                    radius = 125f
                ),
                radius = 125f,
                center = center
            )
            drawCircle(
                color = BloodRedPrimary,
                radius = 30f,
                center = Offset(center.x, center.y - 12f)
            )
            drawRoundRect(
                color = BloodRedDeep,
                topLeft = Offset(center.x - 16f, center.y + 10f),
                size = Size(32f, 44f),
                cornerRadius = CornerRadius(10f, 10f)
            )
        } else {
            // Anonymous Progress Bars (No Profiles Exposed)
            val barWidth = 42f
            val gap = 28f
            val heights = listOf(90f, 145f, 185f, 125f)
            val totalWidth = heights.size * barWidth + (heights.size - 1) * gap
            val startX = center.x - totalWidth / 2f
            val baselineY = center.y + 85f

            drawLine(
                color = HairlineOutline,
                start = Offset(startX - 24f, baselineY),
                end = Offset(startX + totalWidth + 24f, baselineY),
                strokeWidth = 3f
            )
            heights.forEachIndexed { idx, h ->
                val x = startX + idx * (barWidth + gap)
                val barColor = when (idx) {
                    2 -> BloodRedPrimary
                    1 -> CrimsonAccent
                    else -> BloodRedPrimary.copy(alpha = 0.45f)
                }
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(x, baselineY - h),
                    size = Size(barWidth, h),
                    cornerRadius = CornerRadius(12f, 12f)
                )
            }
        }
    }
}
