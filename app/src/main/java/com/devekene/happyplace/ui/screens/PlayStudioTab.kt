package com.devekene.happyplace.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.devekene.happyplace.data.local.AppGateState
import com.devekene.happyplace.data.local.DareWheelItem
import com.devekene.happyplace.data.local.DevotionRewardEntity
import com.devekene.happyplace.data.local.KinkChecklistEntity
import com.devekene.happyplace.data.local.KinkConsentStatus
import com.devekene.happyplace.data.local.PlayCatalog
import com.devekene.happyplace.data.local.RitualEventEntity
import com.devekene.happyplace.data.local.SafewordLevel
import com.devekene.happyplace.data.local.SelfFocusCategory
import com.devekene.happyplace.data.local.TimedChallengeEntity
import com.devekene.happyplace.data.local.VaultMediaEntity
import com.devekene.happyplace.ui.components.SanctuaryOutlinedButton
import com.devekene.happyplace.ui.components.SanctuaryPrimaryButton
import com.devekene.happyplace.ui.theme.BloodRedContainer
import com.devekene.happyplace.ui.theme.BloodRedDark
import com.devekene.happyplace.ui.theme.BloodRedPrimary
import com.devekene.happyplace.ui.theme.CrimsonRose
import com.devekene.happyplace.ui.theme.HairlineOutline
import com.devekene.happyplace.ui.theme.InkCharcoal
import com.devekene.happyplace.ui.theme.InkMuted
import com.devekene.happyplace.ui.theme.PureWhite
import com.devekene.happyplace.ui.theme.SoftBlushElevated
import com.devekene.happyplace.ui.theme.SoftBlushSurface
import com.devekene.happyplace.ui.theme.VerifiedEmerald
import com.devekene.happyplace.ui.theme.VerifiedEmeraldContainer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private enum class PlaySection(val label: String) {
    GAMES("Games & Prompts"),
    VAULT("Sensual Vault"),
    CHECKLIST("Yes / Maybe / No"),
    REWARDS("Rewards & Brat"),
    RITUALS("Rituals")
}

@Composable
fun PlayStudioTab(
    gateState: AppGateState,
    vaultMedia: List<VaultMediaEntity>,
    kinkChecklist: List<KinkChecklistEntity>,
    timedChallenges: List<TimedChallengeEntity>,
    devotionRewards: List<DevotionRewardEntity>,
    ritualEvents: List<RitualEventEntity>,
    onQuickHide: () -> Unit,
    onSetSafeword: (SafewordLevel) -> Unit,
    onOpenAftercare: () -> Unit,
    onCompleteDare: (String, Int) -> Unit,
    onSavePromptToFantasies: (SelfFocusCategory, String, String, String) -> Unit,
    onOpenMasterChat: () -> Unit,
    onCompleteTimedChallenge: (TimedChallengeEntity) -> Unit,
    onAddVaultMedia: (title: String, caption: String, category: String, uri: String) -> Unit,
    onDeleteVaultMedia: (Long) -> Unit,
    onUpdateKinkStatus: (Long, KinkConsentStatus) -> Unit,
    onAddCustomKink: (String, String, KinkConsentStatus) -> Unit,
    onRedeemReward: (DevotionRewardEntity) -> Unit,
    onSetBratLevel: (Int) -> Unit,
    onConsequenceDrawn: (String) -> Unit,
    onAddRitual: (title: String, day: String, time: String, category: String) -> Unit,
    onToggleRitual: (RitualEventEntity) -> Unit,
    onDeleteRitual: (Long) -> Unit
) {
    var selectedSection by remember { mutableStateOf(PlaySection.GAMES) }
    val currentSafeword = remember(gateState.safewordLevel) {
        runCatching { SafewordLevel.valueOf(gateState.safewordLevel) }.getOrDefault(SafewordLevel.GREEN)
    }
    val safeDares = remember(kinkChecklist) { PlayCatalog.filterSafeDares(kinkChecklist) }
    val safeConsequences = remember(kinkChecklist) { PlayCatalog.filterSafeConsequences(kinkChecklist) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("play_studio_tab"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header with Devotion Points & Quick-Hide
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Play Studio",
                            style = MaterialTheme.typography.headlineLarge,
                            color = InkCharcoal,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Naughty games, blurred sensual vault, limits, and care.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BloodRedContainer,
                            border = BorderStroke(1.dp, BloodRedPrimary.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Stars,
                                    contentDescription = "Devotion Points",
                                    tint = BloodRedPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${gateState.devotionPoints} pts",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BloodRedPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        IconButton(
                            onClick = onQuickHide,
                            modifier = Modifier.testTag("play_quick_hide_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VisibilityOff,
                                contentDescription = "Quick hide screen",
                                tint = BloodRedPrimary
                            )
                        }
                    }
                }

                // Persistent Safeword Control Bar
                SafewordControlBar(
                    currentLevel = currentSafeword,
                    onSelectLevel = onSetSafeword
                )

                // Section selector chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PlaySection.entries) { section ->
                        FilterChip(
                            selected = selectedSection == section,
                            onClick = { selectedSection = section },
                            label = { Text(section.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BloodRedPrimary,
                                selectedLabelColor = PureWhite
                            ),
                            modifier = Modifier.testTag("play_section_${section.name.lowercase()}")
                        )
                    }
                }
            }
        }

        when (selectedSection) {
            PlaySection.GAMES -> {
                item {
                    DareWheelCard(
                        safeDares = safeDares,
                        hardLimitCount = kinkChecklist.count { it.status == KinkConsentStatus.HARD_LIMIT.name },
                        onCompleteDare = onCompleteDare
                    )
                }
                item {
                    TruthTeaseFantasyDeckCard(
                        onSaveToFantasies = { prompt ->
                            onSavePromptToFantasies(
                                SelfFocusCategory.FANTASY,
                                "${prompt.type}: ${prompt.prompt.take(36)}",
                                prompt.prompt,
                                "Exploring"
                            )
                        },
                        onMessageMaster = onOpenMasterChat
                    )
                }
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Timed Tease Challenges",
                            style = MaterialTheme.typography.titleLarge,
                            color = InkCharcoal,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Start a countdown from Master and earn Devotion Points when you finish.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                }
                items(timedChallenges, key = { it.id }) { challenge ->
                    TimedChallengeCard(
                        challenge = challenge,
                        onComplete = { onCompleteTimedChallenge(challenge) }
                    )
                }
            }

            PlaySection.VAULT -> {
                item {
                    SensualMediaVaultSection(
                        vaultMedia = vaultMedia,
                        onAddVaultMedia = onAddVaultMedia,
                        onDeleteVaultMedia = onDeleteVaultMedia
                    )
                }
            }

            PlaySection.CHECKLIST -> {
                item {
                    KinkChecklistSection(
                        items = kinkChecklist,
                        onUpdateStatus = onUpdateKinkStatus,
                        onAddCustomKink = onAddCustomKink
                    )
                }
            }

            PlaySection.REWARDS -> {
                item {
                    BratMeterAndJarSection(
                        bratLevel = gateState.bratLevel,
                        safeConsequences = safeConsequences,
                        onSetBratLevel = onSetBratLevel,
                        onConsequenceDrawn = onConsequenceDrawn
                    )
                }
                item {
                    DevotionRewardsSection(
                        devotionPoints = gateState.devotionPoints,
                        rewards = devotionRewards,
                        onRedeemReward = onRedeemReward
                    )
                }
            }

            PlaySection.RITUALS -> {
                item {
                    RitualCalendarSection(
                        rituals = ritualEvents,
                        onAddRitual = onAddRitual,
                        onToggleRitual = onToggleRitual,
                        onDeleteRitual = onDeleteRitual
                    )
                }
            }
        }

        // Calm Aftercare quick launcher always accessible at bottom of Play Studio
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = VerifiedEmeraldContainer),
                border = BorderStroke(1.dp, VerifiedEmerald.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SelfImprovement,
                            contentDescription = null,
                            tint = VerifiedEmerald
                        )
                        Text(
                            text = "Need to Wind Down?",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkCharcoal,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Open Guided Aftercare for slow breathing, grounding care, or a gentle alert to Master.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                    SanctuaryOutlinedButton(
                        text = "Open Guided Aftercare Mode",
                        icon = Icons.Filled.Favorite,
                        testTag = "play_open_aftercare_button",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onOpenAftercare
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun DareWheelCard(
    safeDares: List<DareWheelItem>,
    hardLimitCount: Int,
    onCompleteDare: (String, Int) -> Unit
) {
    val scope = rememberCoroutineScope()
    val rotation = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var selectedDare by remember(safeDares) { mutableStateOf<DareWheelItem?>(null) }

    val sliceColors = listOf(
        BloodRedPrimary,
        CrimsonRose,
        BloodRedDark,
        Color(0xFFC2185B),
        Color(0xFF9A1C24),
        Color(0xFF7B1113),
        Color(0xFFB71C1C),
        Color(0xFF6B0F1A)
    )

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
        border = BorderStroke(1.2.dp, BloodRedPrimary.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .testTag("dare_wheel_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Consent-Safe Dare & Tease Wheel",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkCharcoal,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${safeDares.size} safe dares active • $hardLimitCount hard limit(s) excluded automatically",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                }
            }

            // Pointer + Spinning Wheel Canvas
            Box(
                modifier = Modifier.size(196.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val count = safeDares.size.coerceAtLeast(1)
                    val sweep = 360f / count
                    val radius = size.minDimension / 2f - 10.dp.toPx()
                    val topLeft = Offset(center.x - radius, center.y - radius)
                    val arcSize = Size(radius * 2f, radius * 2f)

                    rotate(degrees = rotation.value, pivot = center) {
                        for (i in 0 until count) {
                            drawArc(
                                color = sliceColors[i % sliceColors.size],
                                startAngle = i * sweep - 90f,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = topLeft,
                                size = arcSize
                            )
                        }
                        drawCircle(
                            color = PureWhite,
                            radius = 22.dp.toPx(),
                            center = center
                        )
                        drawCircle(
                            color = BloodRedPrimary,
                            radius = 12.dp.toPx(),
                            center = center
                        )
                    }

                    // Top pointer triangle
                    val pointerPath = Path().apply {
                        moveTo(center.x, 16.dp.toPx())
                        lineTo(center.x - 10.dp.toPx(), 0f)
                        lineTo(center.x + 10.dp.toPx(), 0f)
                        close()
                    }
                    drawPath(pointerPath, color = InkCharcoal)
                }
            }

            SanctuaryPrimaryButton(
                text = if (isSpinning) "Spinning..." else "Spin the Tease Wheel",
                icon = Icons.Filled.Casino,
                enabled = !isSpinning && safeDares.isNotEmpty(),
                testTag = "dare_wheel_spin_button",
                onClick = {
                    if (isSpinning || safeDares.isEmpty()) return@SanctuaryPrimaryButton
                    isSpinning = true
                    val pickedIndex = Random.nextInt(safeDares.size)
                    val extraSpins = 1080f + (pickedIndex * (360f / safeDares.size))
                    scope.launch {
                        rotation.animateTo(
                            targetValue = rotation.value + extraSpins,
                            animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
                        )
                        selectedDare = safeDares[pickedIndex]
                        isSpinning = false
                    }
                }
            )

            selectedDare?.let { dare ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, BloodRedPrimary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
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
                            Text(
                                text = dare.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = BloodRedPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "+${dare.pointsReward} pts",
                                style = MaterialTheme.typography.labelLarge,
                                color = VerifiedEmerald,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = dare.instructions,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkCharcoal
                        )
                        SanctuaryOutlinedButton(
                            text = "I Did It! Claim +${dare.pointsReward} Devotion Points",
                            icon = Icons.Filled.CheckCircle,
                            testTag = "dare_complete_button",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                onCompleteDare(dare.title, dare.pointsReward)
                                selectedDare = null
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TruthTeaseFantasyDeckCard(
    onSaveToFantasies: (com.devekene.happyplace.data.local.PromptCardItem) -> Unit,
    onMessageMaster: () -> Unit
) {
    var index by remember { mutableIntStateOf(0) }
    val deck = PlayCatalog.promptDeck
    val current = deck[index % deck.size]

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.2.dp, HairlineOutline),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .testTag("prompt_deck_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BloodRedPrimary
                ) {
                    Text(
                        text = current.type.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Card ${(index % deck.size) + 1} of ${deck.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
            }

            Text(
                text = current.prompt,
                style = MaterialTheme.typography.titleMedium,
                color = InkCharcoal,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = current.followUp,
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SanctuaryOutlinedButton(
                    text = "Save Fantasy",
                    icon = Icons.Filled.BookmarkAdd,
                    testTag = "prompt_save_button",
                    modifier = Modifier.weight(1f),
                    onClick = { onSaveToFantasies(current) }
                )
                SanctuaryPrimaryButton(
                    text = "Next Card",
                    icon = Icons.Filled.Refresh,
                    testTag = "prompt_next_button",
                    modifier = Modifier.weight(1f),
                    onClick = { index = (index + 1) % deck.size }
                )
            }

            TextButton(
                onClick = onMessageMaster,
                modifier = Modifier.align(Alignment.End)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    tint = BloodRedPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(" Share answer with Master", color = BloodRedPrimary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun TimedChallengeCard(
    challenge: TimedChallengeEntity,
    onComplete: () -> Unit
) {
    var remainingSec by remember(challenge.id) { mutableIntStateOf(challenge.durationSeconds) }
    var isRunning by remember(challenge.id) { mutableStateOf(false) }

    LaunchedEffect(isRunning, remainingSec) {
        if (isRunning && remainingSec > 0) {
            delay(1000L)
            remainingSec -= 1
            if (remainingSec == 0) {
                isRunning = false
                if (!challenge.isCompleted) {
                    onComplete()
                }
            }
        }
    }

    val mins = remainingSec / 60
    val secs = remainingSec % 60
    val formatted = String.format("%02d:%02d", mins, secs)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (challenge.isCompleted) VerifiedEmeraldContainer else SoftBlushSurface
        ),
        border = BorderStroke(
            1.dp,
            if (challenge.isCompleted) VerifiedEmerald.copy(alpha = 0.45f) else HairlineOutline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (challenge.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.Timer,
                        contentDescription = null,
                        tint = if (challenge.isCompleted) VerifiedEmerald else BloodRedPrimary
                    )
                    Text(
                        text = challenge.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkCharcoal,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = if (isRunning) BloodRedPrimary else SoftBlushElevated
                ) {
                    Text(
                        text = formatted,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isRunning) PureWhite else BloodRedPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Text(
                text = challenge.instructions,
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SanctuaryOutlinedButton(
                    text = if (isRunning) "Pause" else "Start",
                    icon = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    modifier = Modifier.weight(1f),
                    onClick = { isRunning = !isRunning }
                )
                IconButton(
                    onClick = {
                        isRunning = false
                        remainingSec = challenge.durationSeconds
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Reset timer",
                        tint = InkMuted
                    )
                }
                if (!challenge.isCompleted) {
                    SanctuaryPrimaryButton(
                        text = "Done (+${challenge.pointsReward})",
                        testTag = "complete_challenge_${challenge.id}",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            isRunning = false
                            onComplete()
                        }
                    )
                } else {
                    Text(
                        text = "Completed",
                        style = MaterialTheme.typography.labelLarge,
                        color = VerifiedEmerald,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
        }
    }
}
