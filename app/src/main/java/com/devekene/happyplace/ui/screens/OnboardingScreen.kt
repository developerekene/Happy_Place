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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devekene.happyplace.R
import com.devekene.happyplace.ui.components.SanctuaryOutlinedButton
import com.devekene.happyplace.ui.components.SanctuaryPrimaryButton
import com.devekene.happyplace.ui.components.VelvetAtmosphericBackground
import com.devekene.happyplace.ui.theme.BloodRedDeep
import com.devekene.happyplace.ui.theme.BloodRedPrimary
import com.devekene.happyplace.ui.theme.CrimsonAccent
import com.devekene.happyplace.ui.theme.HairlineOutline
import com.devekene.happyplace.ui.theme.InkCharcoal
import com.devekene.happyplace.ui.theme.SoftBlushSurface
import kotlinx.coroutines.launch

private data class OnboardingSlide(
    val description: String,
    val contentDescription: String,
    val drawableRes: Int? = null,
    val customArtMode: Int = 0
)

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit
) {
    val slides = listOf(
        OnboardingSlide(
            description = "Happy Place is an adult-only (18+) BDSM space created for consenting submissives. You deserve complete honesty from the very first screen.",
            contentDescription = "Happy Place sanctuary illustration",
            drawableRes = R.drawable.img_onboarding_sanctuary
        ),
        OnboardingSlide(
            description = "Connect directly with your Dom and Master for personal guidance, daily protocols, and private one-on-one conversations.",
            contentDescription = "Direct connection with Master illustration",
            drawableRes = R.drawable.img_onboarding_verified
        ),
        OnboardingSlide(
            description = "Focus fully on yourself. Explore and record your kinks, protocols, sexual fantasies, wants, and personal boundaries at your own pace.",
            contentDescription = "Self-focus and desires illustration",
            customArtMode = 1
        ),
        OnboardingSlide(
            description = "Your profile stays completely private. Other submissives can only see anonymous progress and streaks—never your name, photos, or details.",
            contentDescription = "Anonymous progress illustration",
            customArtMode = 2
        ),
        OnboardingSlide(
            description = "Build consistency through daily submissive rituals, honest reflections, and aftercare check-ins tailored to your personal growth.",
            contentDescription = "Personal growth illustration",
            drawableRes = R.drawable.img_onboarding_encrypted
        ),
        OnboardingSlide(
            description = "Keep your private messages with Master and your meaningful location-tagged memories safe in one quiet place.",
            contentDescription = "Private memories illustration",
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
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                horizontalArrangement = Arrangement.End
            ) {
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
                                contentDescription = slide.contentDescription,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            OnboardingVectorArt(mode = slide.customArtMode)
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Text(
                        text = slide.description,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkCharcoal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .testTag("onboarding_slide_description_$page")
                    )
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
                        icon = if (isLast) Icons.Filled.Check else Icons.AutoMirrored.Filled.ArrowForward,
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
