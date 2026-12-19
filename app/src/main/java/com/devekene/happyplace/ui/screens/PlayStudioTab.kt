package com.devekene.happyplace.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.devekene.happyplace.data.local.AppGateState
import com.devekene.happyplace.data.local.CustomPlayItemEntity
import com.devekene.happyplace.data.local.DareWheelItem
import com.devekene.happyplace.data.local.DevotionRewardEntity
import com.devekene.happyplace.data.local.KinkChecklistEntity
import com.devekene.happyplace.data.local.KinkConsentStatus
import com.devekene.happyplace.data.local.MoodLogEntity
import com.devekene.happyplace.data.local.PlayCatalog
import com.devekene.happyplace.data.local.RitualEventEntity
import com.devekene.happyplace.data.local.SafewordLevel
import com.devekene.happyplace.data.local.SelfFocusCategory
import com.devekene.happyplace.data.local.SelfFocusEntryEntity
import com.devekene.happyplace.data.local.TimedChallengeEntity
import com.devekene.happyplace.data.local.UserProfileEntity
import com.devekene.happyplace.data.local.VaultMediaEntity
import com.devekene.happyplace.security.DeviceEffectsHelper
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
    SCENE_CARE("Scene & Safety"),
    INSIGHTS("Insights"),
    RITUALS("Rituals")
}

@Composable
fun PlayStudioTab(
    gateState: AppGateState,
    userProfile: UserProfileEntity?,
    selfFocusEntries: List<SelfFocusEntryEntity>,
    vaultMedia: List<VaultMediaEntity>,
    kinkChecklist: List<KinkChecklistEntity>,
    timedChallenges: List<TimedChallengeEntity>,
    devotionRewards: List<DevotionRewardEntity>,
    ritualEvents: List<RitualEventEntity>,
    customPlayItems: List<CustomPlayItemEntity>,
    moodLogs: List<MoodLogEntity>,
    onQuickHide: () -> Unit,
    onSetSafeword: (SafewordLevel) -> Unit,
    onOpenAftercare: () -> Unit,
    onCompleteDare: (String, Int) -> Unit,
    onAddCustomPlayItem: (itemType: String, title: String, instructions: String, kink: String, pts: Int) -> Unit,
    onSavePromptToFantasies: (SelfFocusCategory, String, String, String) -> Unit,
    onOpenMasterChat: () -> Unit,
    onCompleteTimedChallenge: (TimedChallengeEntity, String?, String?) -> Unit,
    onAddVaultMedia: (title: String, caption: String, folder: String, uri: String) -> Unit,
    onDeleteVaultMedia: (Long) -> Unit,
    onUpdateKinkStatus: (Long, KinkConsentStatus) -> Unit,
    onAddCustomKink: (String, String, KinkConsentStatus) -> Unit,
    onAddReward: (title: String, description: String, pointsCost: Int) -> Unit,
    onRedeemReward: (DevotionRewardEntity) -> Unit,
    onSetBratLevel: (Int) -> Unit,
    onConsequenceDrawn: (String) -> Unit,
    onSignSceneAgreement: (String, Boolean) -> Unit,
    onCompleteSubDropCheckIn: (String) -> Unit,
    onStartSafetyTimer: (Int, String, String) -> Unit,
    onConfirmSafetyTimerSafe: () -> Unit,
    onAddRitual: (title: String, day: String, time: String, category: String) -> Unit,
    onToggleRitual: (RitualEventEntity) -> Unit,
    onDeleteRitual: (Long) -> Unit
) {
    var selectedSection by remember { mutableStateOf(PlaySection.GAMES) }
    val currentSafeword = remember(gateState.safewordLevel) {
        runCatching { SafewordLevel.valueOf(gateState.safewordLevel) }.getOrDefault(SafewordLevel.GREEN)
    }
    val safeDares = remember(kinkChecklist, customPlayItems) {
        PlayCatalog.filterSafeDares(kinkChecklist, customPlayItems)
    }
    val safeConsequences = remember(kinkChecklist, customPlayItems) {
        PlayCatalog.filterSafeConsequences(kinkChecklist, customPlayItems)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("play_studio_tab"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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
                            text = "Naughty games, sensual closet, limits, safety, and insights.",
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
                                Icon(Icons.Filled.Stars, contentDescription = "Devotion Points", tint = BloodRedPrimary, modifier = Modifier.size(16.dp))
                                Text("${gateState.devotionPoints} pts", style = MaterialTheme.typography.labelLarge, color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                        IconButton(onClick = onQuickHide, modifier = Modifier.testTag("play_quick_hide_button")) {
                            Icon(Icons.Filled.VisibilityOff, contentDescription = "Quick hide screen", tint = BloodRedPrimary)
                        }
                    }
                }

                SafewordControlBar(currentLevel = currentSafeword, onSelectLevel = onSetSafeword)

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
                        hapticsEnabled = gateState.hapticsEnabled,
                        onCompleteDare = onCompleteDare,
                        onAddCustomDare = { title, instructions, pts ->
                            onAddCustomPlayItem("DARE", title, instructions, "Custom", pts)
                        }
                    )
                }
                item {
                    SavedFantasiesDeckCard(
                        fantasies = selfFocusEntries.filter { it.category == SelfFocusCategory.FANTASY.name },
                        onAddFantasy = { title, note ->
                            onSavePromptToFantasies(SelfFocusCategory.FANTASY, title, note, "Exploring")
                        },
                        onMessageMaster = onOpenMasterChat
                    )
                }
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Timed Tease Challenges", style = MaterialTheme.typography.titleLarge, color = InkCharcoal, fontWeight = FontWeight.Bold)
                        Text("Haptic countdown timers with optional proof submission for Master's bonus points.", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                    }
                }
                if (timedChallenges.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                            border = BorderStroke(1.dp, HairlineOutline),
                            modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
                        ) {
                            Text(
                                text = "No timed challenges assigned yet. Tasks assigned by Master will appear here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(timedChallenges, key = { it.id }) { challenge ->
                        TimedChallengeCard(
                            challenge = challenge,
                            hapticsEnabled = gateState.hapticsEnabled,
                            onComplete = { proofUri, proofNote ->
                                onCompleteTimedChallenge(challenge, proofUri, proofNote)
                            }
                        )
                    }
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
                        onConsequenceDrawn = onConsequenceDrawn,
                        onAddCustomConsequence = { title, detail ->
                            onAddCustomPlayItem("CONSEQUENCE", title, detail, "Custom", 10)
                        }
                    )
                }
                item {
                    DevotionRewardsSection(
                        devotionPoints = gateState.devotionPoints,
                        rewards = devotionRewards,
                        onAddReward = onAddReward,
                        onRedeemReward = onRedeemReward
                    )
                }
            }

            PlaySection.SCENE_CARE -> {
                item {
                    InteractiveSceneAgreementCard(
                        gateState = gateState,
                        userProfile = userProfile,
                        kinkChecklist = kinkChecklist,
                        onSignSceneAgreement = onSignSceneAgreement
                    )
                }
                item {
                    SubDropCareReminderCard(
                        gateState = gateState,
                        onCompleteSubDropCheckIn = onCompleteSubDropCheckIn
                    )
                }
                item {
                    MeetUpSafetyTimerCard(
                        gateState = gateState,
                        onStartTimer = onStartSafetyTimer,
                        onConfirmSafe = onConfirmSafetyTimerSafe
                    )
                }
            }

            PlaySection.INSIGHTS -> {
                item {
                    DevotionInsightsSection(
                        devotionPoints = gateState.devotionPoints,
                        moodLogs = moodLogs,
                        completedTasksCount = timedChallenges.count { it.isCompleted }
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

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = VerifiedEmeraldContainer),
                border = BorderStroke(1.dp, VerifiedEmerald.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.SelfImprovement, contentDescription = null, tint = VerifiedEmerald)
                        Text("Need to Wind Down?", style = MaterialTheme.typography.titleMedium, color = InkCharcoal, fontWeight = FontWeight.Bold)
                    }
                    Text("Open Guided Aftercare for calming haptic breathing, grounding care, or an instant alert to Master.", style = MaterialTheme.typography.bodySmall, color = InkMuted)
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
    hapticsEnabled: Boolean,
    onCompleteDare: (String, Int) -> Unit,
    onAddCustomDare: (title: String, instructions: String, points: Int) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val rotation = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var selectedDare by remember(safeDares) { mutableStateOf<DareWheelItem?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val sliceColors = listOf(
        BloodRedPrimary, CrimsonRose, BloodRedDark, Color(0xFFC2185B),
        Color(0xFF9A1C24), Color(0xFF7B1113), Color(0xFFB71C1C), Color(0xFF6B0F1A)
    )

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
        border = BorderStroke(1.2.dp, BloodRedPrimary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp).testTag("dare_wheel_card")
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
                    Text("Consent-Safe Dare & Tease Wheel", style = MaterialTheme.typography.titleLarge, color = InkCharcoal, fontWeight = FontWeight.Bold)
                    Text("${safeDares.size} safe dares • $hardLimitCount hard limit(s) excluded", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                }
                TextButton(onClick = { showAddDialog = true }, modifier = Modifier.testTag("add_custom_dare_button")) {
                    Icon(Icons.Filled.Add, contentDescription = "Add custom dare", tint = BloodRedPrimary)
                    Text(" Custom", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                }
            }

            Box(modifier = Modifier.size(190.dp), contentAlignment = Alignment.Center) {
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
                        drawCircle(color = PureWhite, radius = 22.dp.toPx(), center = center)
                        drawCircle(color = BloodRedPrimary, radius = 12.dp.toPx(), center = center)
                    }
                    val pointerPath = Path().apply {
                        moveTo(center.x, 16.dp.toPx())
                        lineTo(center.x - 10.dp.toPx(), 0f)
                        lineTo(center.x + 10.dp.toPx(), 0f)
                        close()
                    }
                    drawPath(pointerPath, color = InkCharcoal)
                }
            }

            if (safeDares.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, HairlineOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No dares on your wheel yet. Tap '+ Custom' above to add your own, or wait for Master to push a surprise dare.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        modifier = Modifier.padding(14.dp)
                    )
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
                    if (hapticsEnabled) DeviceEffectsHelper.triggerSubtlePulse(context, 45L, 90)
                    val pickedIndex = Random.nextInt(safeDares.size)
                    val extraSpins = 1080f + (pickedIndex * (360f / safeDares.size))
                    scope.launch {
                        rotation.animateTo(
                            targetValue = rotation.value + extraSpins,
                            animationSpec = tween(durationMillis = 1150, easing = FastOutSlowInEasing)
                        )
                        if (hapticsEnabled) DeviceEffectsHelper.triggerSubtlePulse(context, 70L, 140)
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
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(dare.title, style = MaterialTheme.typography.titleMedium, color = BloodRedPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("+${dare.pointsReward} pts", style = MaterialTheme.typography.labelLarge, color = VerifiedEmerald, fontWeight = FontWeight.Bold)
                        }
                        Text(dare.instructions, style = MaterialTheme.typography.bodyMedium, color = InkCharcoal)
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

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var instructions by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = PureWhite,
            title = { Text("Add Custom Dare to Wheel", color = BloodRedPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Dare Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = instructions, onValueChange = { instructions = it }, label = { Text("Naughty Dare Instructions") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(
                    enabled = title.isNotBlank(),
                    onClick = {
                        onAddCustomDare(title, instructions, 20)
                        showAddDialog = false
                    }
                ) { Text("Add to Wheel", color = BloodRedPrimary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel", color = InkMuted) } }
        )
    }
}

@Composable
private fun SavedFantasiesDeckCard(
    fantasies: List<SelfFocusEntryEntity>,
    onAddFantasy: (title: String, note: String) -> Unit,
    onMessageMaster: () -> Unit
) {
    var index by remember(fantasies.size) { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.2.dp, HairlineOutline),
        modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp).testTag("prompt_deck_card")
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("My Fantasy Deck", style = MaterialTheme.typography.titleMedium, color = InkCharcoal, fontWeight = FontWeight.Bold)
                TextButton(onClick = { showAddDialog = true }, modifier = Modifier.testTag("prompt_add_fantasy_button")) {
                    Icon(Icons.Filled.Add, contentDescription = "Add fantasy", tint = BloodRedPrimary)
                    Text(" Add", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                }
            }

            if (fantasies.isEmpty()) {
                Text(
                    text = "No fantasies saved yet. Tap '+ Add' to write your own personal fantasy cards to revisit or share with Master.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            } else {
                val safeIdx = index % fantasies.size
                val current = fantasies[safeIdx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(10.dp), color = BloodRedPrimary) {
                        Text(
                            text = current.focusLevel.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text("Card ${safeIdx + 1} of ${fantasies.size}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                }

                Text(current.title, style = MaterialTheme.typography.titleMedium, color = InkCharcoal, fontWeight = FontWeight.SemiBold)
                if (current.reflectionNote.isNotBlank()) {
                    Text(current.reflectionNote, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                }

                if (fantasies.size > 1) {
                    SanctuaryPrimaryButton(
                        text = "Next Fantasy Card",
                        icon = Icons.Filled.Refresh,
                        testTag = "prompt_next_button",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { index = (index + 1) % fantasies.size }
                    )
                }
            }

            TextButton(onClick = onMessageMaster, modifier = Modifier.align(Alignment.End)) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = BloodRedPrimary, modifier = Modifier.size(16.dp))
                Text(" Share with Master", color = BloodRedPrimary, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = PureWhite,
            title = { Text("Add Fantasy Card", color = BloodRedPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Describe your fantasy") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(
                    enabled = title.isNotBlank(),
                    onClick = {
                        onAddFantasy(title, note)
                        showAddDialog = false
                    }
                ) { Text("Save", color = BloodRedPrimary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel", color = InkMuted) } }
        )
    }
}

@Composable
private fun TimedChallengeCard(
    challenge: TimedChallengeEntity,
    hapticsEnabled: Boolean,
    onComplete: (proofUri: String?, proofNote: String?) -> Unit
) {
    val context = LocalContext.current
    var remainingSec by remember(challenge.id) { mutableIntStateOf(challenge.durationSeconds) }
    var isRunning by remember(challenge.id) { mutableStateOf(false) }
    var showProofDialog by remember { mutableStateOf(false) }
    var proofUri by remember { mutableStateOf<Uri?>(null) }
    var proofNote by remember { mutableStateOf("") }

    val proofPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) proofUri = uri }

    LaunchedEffect(isRunning, remainingSec) {
        if (isRunning && remainingSec > 0) {
            delay(1000L)
            remainingSec -= 1
            if (hapticsEnabled && remainingSec > 0 && remainingSec % 30 == 0) {
                DeviceEffectsHelper.triggerSubtlePulse(context, 40L, 70)
            }
            if (remainingSec == 0) {
                isRunning = false
                if (hapticsEnabled) DeviceEffectsHelper.triggerSubtlePulse(context, 120L, 180)
                if (!challenge.isCompleted) onComplete(null, "Completed full countdown")
            }
        }
    }

    val formatted = String.format("%02d:%02d", remainingSec / 60, remainingSec % 60)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (challenge.isCompleted) VerifiedEmeraldContainer else SoftBlushSurface
        ),
        border = BorderStroke(
            1.dp,
            if (challenge.isCompleted) VerifiedEmerald.copy(alpha = 0.45f) else HairlineOutline
        ),
        modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = if (challenge.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.Timer,
                        contentDescription = null,
                        tint = if (challenge.isCompleted) VerifiedEmerald else BloodRedPrimary
                    )
                    Column {
                        if (challenge.assignedByMaster) {
                            Text("Assigned by Master", style = MaterialTheme.typography.labelSmall, color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                        }
                        Text(challenge.title, style = MaterialTheme.typography.titleMedium, color = InkCharcoal, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(shape = CircleShape, color = if (isRunning) BloodRedPrimary else SoftBlushElevated) {
                    Text(formatted, style = MaterialTheme.typography.labelLarge, color = if (isRunning) PureWhite else BloodRedPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
            }

            Text(challenge.instructions, style = MaterialTheme.typography.bodySmall, color = InkMuted)

            if (challenge.proofApprovedByMaster) {
                Text("Master approved your proof (+15 bonus pts awarded)", style = MaterialTheme.typography.labelSmall, color = VerifiedEmerald, fontWeight = FontWeight.Bold)
            } else if (challenge.isCompleted && !challenge.proofNote.isNullOrBlank()) {
                Text("Proof submitted: ${challenge.proofNote}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                SanctuaryOutlinedButton(
                    text = if (isRunning) "Pause" else "Start",
                    icon = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        isRunning = !isRunning
                        if (isRunning && hapticsEnabled) DeviceEffectsHelper.triggerSubtlePulse(context, 40L, 80)
                    }
                )
                IconButton(onClick = { isRunning = false; remainingSec = challenge.durationSeconds }) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Reset timer", tint = InkMuted)
                }
                if (!challenge.isCompleted) {
                    SanctuaryPrimaryButton(
                        text = "Submit (+${challenge.pointsReward})",
                        testTag = "complete_challenge_${challenge.id}",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            isRunning = false
                            showProofDialog = true
                        }
                    )
                }
            }
        }
    }

    if (showProofDialog) {
        AlertDialog(
            onDismissRequest = { showProofDialog = false },
            containerColor = PureWhite,
            title = { Text("Submit Proof to Master", color = BloodRedPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Attach an optional blurred photo or short note as proof for Master's bonus points.", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                    OutlinedTextField(
                        value = proofNote,
                        onValueChange = { proofNote = it },
                        label = { Text("Proof note for Master") },
                        placeholder = { Text("e.g. Stayed completely still & focused for you") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    SanctuaryOutlinedButton(
                        text = if (proofUri != null) "Photo Proof Attached" else "Attach Photo Proof (Optional)",
                        icon = Icons.Filled.AddPhotoAlternate,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { proofPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onComplete(proofUri?.toString(), proofNote.ifBlank { "Completed for Master" })
                        showProofDialog = false
                    }
                ) { Text("Complete & Submit", color = BloodRedPrimary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showProofDialog = false }) { Text("Cancel", color = InkMuted) } }
        )
    }
}
