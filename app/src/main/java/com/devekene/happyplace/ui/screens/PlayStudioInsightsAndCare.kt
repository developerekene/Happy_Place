package com.devekene.happyplace.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.devekene.happyplace.data.local.AppGateState
import com.devekene.happyplace.data.local.KinkChecklistEntity
import com.devekene.happyplace.data.local.KinkConsentStatus
import com.devekene.happyplace.data.local.MoodLogEntity
import com.devekene.happyplace.data.local.ObedienceRank
import com.devekene.happyplace.data.local.UserProfileEntity
import com.devekene.happyplace.ui.components.SanctuaryOutlinedButton
import com.devekene.happyplace.ui.components.SanctuaryPrimaryButton
import com.devekene.happyplace.ui.theme.BloodRedContainer
import com.devekene.happyplace.ui.theme.BloodRedPrimary
import com.devekene.happyplace.ui.theme.HairlineOutline
import com.devekene.happyplace.ui.theme.InkCharcoal
import com.devekene.happyplace.ui.theme.InkMuted
import com.devekene.happyplace.ui.theme.PureWhite
import com.devekene.happyplace.ui.theme.SoftBlushElevated
import com.devekene.happyplace.ui.theme.SoftBlushSurface
import com.devekene.happyplace.ui.theme.VerifiedEmerald
import com.devekene.happyplace.ui.theme.VerifiedEmeraldContainer
import com.devekene.happyplace.ui.theme.WarningAmber
import com.devekene.happyplace.ui.theme.WarningAmberContainer
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Interactive Pre-Scene Agreement Card combining Yes/Maybe/Hard Limits, Safeword, and Aftercare.
 */
@Composable
fun InteractiveSceneAgreementCard(
    gateState: AppGateState,
    userProfile: UserProfileEntity?,
    kinkChecklist: List<KinkChecklistEntity>,
    onSignSceneAgreement: (notes: String, shareToMaster: Boolean) -> Unit
) {
    var notes by remember(gateState.sceneAgreementNotes) { mutableStateOf(gateState.sceneAgreementNotes) }
    var shareToMaster by remember { mutableStateOf(true) }
    val dateFmt = remember { SimpleDateFormat("MMM dd, h:mm a", Locale.getDefault()) }

    val yesItems = remember(kinkChecklist) {
        kinkChecklist.filter { it.status == KinkConsentStatus.YES.name }.map { it.name }
    }
    val hardLimits = remember(kinkChecklist) {
        kinkChecklist.filter { it.status == KinkConsentStatus.HARD_LIMIT.name }.map { it.name }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
        border = BorderStroke(1.2.dp, BloodRedPrimary.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .testTag("scene_agreement_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.Description, contentDescription = null, tint = BloodRedPrimary)
                Text(
                    text = "Pre-Scene Agreement Card",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkCharcoal,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "Auto-built from your Yes/No checklist, Safeword, and Aftercare wishes before any scene.",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, HairlineOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Approved (Yes): ${yesItems.take(5).joinToString(", ").ifBlank { "Update your checklist" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = VerifiedEmerald,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Hard Limits (Never): ${hardLimits.joinToString(", ").ifBlank { "None marked" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = BloodRedPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Active Safeword System: Green / Yellow / Red (Current: ${gateState.safewordLevel})",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkCharcoal
                    )
                    Text(
                        text = "Aftercare Wishes: ${userProfile?.boundariesNote?.ifBlank { "Not set yet — add your aftercare wishes in Profile" } ?: "Not set yet — add your aftercare wishes in Profile"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Special desires or boundaries for tonight") },
                placeholder = { Text("e.g. Extra praise, slow warm-up, cozy blanket after") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Share signed summary to Master Chat", style = MaterialTheme.typography.bodySmall, color = InkCharcoal)
                Switch(
                    checked = shareToMaster,
                    onCheckedChange = { shareToMaster = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = BloodRedPrimary)
                )
            }

            if (gateState.sceneAgreementSignedAt > 0L) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = VerifiedEmerald, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Last confirmed ${dateFmt.format(Date(gateState.sceneAgreementSignedAt))}",
                        style = MaterialTheme.typography.labelSmall,
                        color = VerifiedEmerald,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            SanctuaryPrimaryButton(
                text = "Confirm Pre-Scene Agreement (+10 pts)",
                icon = Icons.Filled.CheckCircle,
                testTag = "sign_scene_agreement_button",
                onClick = { onSignSceneAgreement(notes, shareToMaster) }
            )
        }
    }
}

/**
 * 24-Hour Sub-Drop Care Reminder Card.
 */
@Composable
fun SubDropCareReminderCard(
    gateState: AppGateState,
    onCompleteSubDropCheckIn: (String) -> Unit
) {
    var feelingNote by remember { mutableStateOf("") }
    val hasActiveReminder = gateState.subDropReminderAt > 0L
    val dateFmt = remember { SimpleDateFormat("EEE, h:mm a", Locale.getDefault()) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (hasActiveReminder) WarningAmberContainer else VerifiedEmeraldContainer
        ),
        border = BorderStroke(
            1.dp,
            if (hasActiveReminder) WarningAmber.copy(alpha = 0.55f) else VerifiedEmerald.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .testTag("subdrop_care_card")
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
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = if (hasActiveReminder) WarningAmber else VerifiedEmerald
                )
                Text(
                    text = "24-Hour Sub-Drop Care Check-In",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkCharcoal,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = if (hasActiveReminder) {
                    "Scheduled follow-up for ${dateFmt.format(Date(gateState.subDropReminderAt))}. Drink water, rest, and check in on your emotional headspace."
                } else {
                    "Automatically activates after intense scenes or a Red safeword to check on your emotional well-being the next day."
                },
                style = MaterialTheme.typography.bodySmall,
                color = InkCharcoal
            )

            OutlinedTextField(
                value = feelingNote,
                onValueChange = { feelingNote = it },
                label = { Text("How is your heart & body feeling today?") },
                placeholder = { Text("e.g. Feeling warm, rested, and grounded") },
                modifier = Modifier.fillMaxWidth()
            )

            SanctuaryOutlinedButton(
                text = "Log Emotional Check-In (+10 pts)",
                icon = Icons.Filled.CheckCircle,
                testTag = "subdrop_checkin_button",
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    onCompleteSubDropCheckIn(feelingNote.ifBlank { "Feeling grounded and cared for" })
                    feelingNote = ""
                }
            )
        }
    }
}

/**
 * In-Person Meet-Up Safety Timer with Trusted Contact & PIN/Tap Safe Check-In.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MeetUpSafetyTimerCard(
    gateState: AppGateState,
    onStartTimer: (minutes: Int, trustedContact: String, locationNote: String) -> Unit,
    onConfirmSafe: () -> Unit
) {
    var selectedMins by remember { mutableIntStateOf(60) }
    var contactName by remember(gateState.safetyTrustedContact) { mutableStateOf(gateState.safetyTrustedContact) }
    var locationNote by remember(gateState.safetyLocationNote) { mutableStateOf(gateState.safetyLocationNote) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val isActive = gateState.safetyTimerEndAt > 0L

    LaunchedEffect(isActive) {
        while (isActive) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val remainingMs = (gateState.safetyTimerEndAt - nowMillis).coerceAtLeast(0L)
    val isOverdue = isActive && remainingMs == 0L
    val remMins = (remainingMs / 60_000L).toInt()
    val remSecs = ((remainingMs % 60_000L) / 1000L).toInt()

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isOverdue) BloodRedContainer else SoftBlushSurface
        ),
        border = BorderStroke(
            1.2.dp,
            if (isOverdue) BloodRedPrimary else HairlineOutline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .testTag("meetup_safety_timer_card")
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
                    imageVector = if (isOverdue) Icons.Filled.Warning else Icons.Filled.Shield,
                    contentDescription = null,
                    tint = BloodRedPrimary
                )
                Text(
                    text = "In-Person Meet-Up Safety Timer",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkCharcoal,
                    fontWeight = FontWeight.Bold
                )
            }

            if (isActive) {
                Text(
                    text = if (isOverdue) {
                        "SAFETY CHECK-IN OVERDUE! Please confirm you are safe or contact ${gateState.safetyTrustedContact.ifBlank { "your trusted friend" }}."
                    } else {
                        "Active check-in countdown: ${String.format("%02d:%02d", remMins, remSecs)} remaining"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isOverdue) BloodRedPrimary else VerifiedEmerald,
                    fontWeight = FontWeight.Bold
                )
                if (gateState.safetyTrustedContact.isNotBlank() || gateState.safetyLocationNote.isNotBlank()) {
                    Text(
                        text = "Contact: ${gateState.safetyTrustedContact.ifBlank { "Trusted Friend" }} • Place: ${gateState.safetyLocationNote.ifBlank { "Private Meet-Up" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                }
                SanctuaryPrimaryButton(
                    text = "I Am Safe — Clear Safety Timer",
                    icon = Icons.Filled.CheckCircle,
                    testTag = "safety_timer_confirm_safe_button",
                    onClick = onConfirmSafe
                )
            } else {
                Text(
                    text = "Going to an in-person date or scene? Set a discreet timer so you remember to check in safely.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(30 to "30 min", 60 to "1 hour", 120 to "2 hours").forEach { (mins, label) ->
                        FilterChip(
                            selected = selectedMins == mins,
                            onClick = { selectedMins = mins },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BloodRedPrimary,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = contactName,
                    onValueChange = { contactName = it },
                    label = { Text("Trusted friend's name / number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = locationNote,
                    onValueChange = { locationNote = it },
                    label = { Text("Meet-up location note") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                SanctuaryOutlinedButton(
                    text = "Start ${selectedMins}m Safety Timer",
                    icon = Icons.Filled.Timer,
                    testTag = "safety_timer_start_button",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onStartTimer(selectedMins, contactName, locationNote) }
                )
            }
        }
    }
}

/**
 * Obedience Rank & Weekly Mood/Devotion Insights with native Compose Canvas bar chart.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DevotionInsightsSection(
    devotionPoints: Int,
    moodLogs: List<MoodLogEntity>,
    completedTasksCount: Int
) {
    val rank = ObedienceRank.fromPoints(devotionPoints)
    val rankProgress = ((devotionPoints - rank.minPoints).toFloat() /
        (rank.nextPoints - rank.minPoints).coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    val chartLogs = remember(moodLogs) { moodLogs.takeLast(7) }
    val moodCounts = remember(moodLogs) {
        moodLogs.groupingBy { it.mood }.eachCount().entries.sortedByDescending { it.value }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .testTag("devotion_insights_section"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Obedience Rank Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = BloodRedContainer),
            border = BorderStroke(1.2.dp, BloodRedPrimary.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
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
                        Icon(Icons.Filled.MilitaryTech, contentDescription = null, tint = BloodRedPrimary)
                        Text(
                            text = "Obedience Rank: ${rank.title}",
                            style = MaterialTheme.typography.titleMedium,
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "$devotionPoints pts",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkCharcoal,
                        fontWeight = FontWeight.Bold
                    )
                }
                LinearProgressIndicator(
                    progress = { rankProgress },
                    color = BloodRedPrimary,
                    trackColor = PureWhite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                )
                Text(
                    text = if (rank == ObedienceRank.COLLARED) {
                        "Highest devotion tier achieved • $completedTasksCount challenges completed"
                    } else {
                        "${(rank.nextPoints - devotionPoints).coerceAtLeast(0)} more points to reach next tier • $completedTasksCount challenges completed"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
            }
        }

        // Weekly Devotion Chart
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
            border = BorderStroke(1.dp, HairlineOutline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Insights, contentDescription = null, tint = BloodRedPrimary)
                    Text(
                        text = "Weekly Devotion & Mood Insights",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkCharcoal,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (chartLogs.isEmpty()) {
                    Text(
                        text = "No headspace or devotion logs yet. Select your headspace on Home to start tracking insights.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                } else {
                    val maxVal = (chartLogs.maxOfOrNull { it.devotionPointsSnapshot } ?: 20).coerceAtLeast(20)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                    ) {
                        val count = chartLogs.size.coerceAtLeast(1)
                        val slotW = size.width / count
                        val barW = (slotW * 0.48f).coerceAtMost(36.dp.toPx())
                        chartLogs.forEachIndexed { idx, log ->
                            val ratio = (log.devotionPointsSnapshot.toFloat() / maxVal.toFloat()).coerceIn(0.12f, 1f)
                            val barH = size.height * ratio
                            val left = idx * slotW + (slotW - barW) / 2f
                            drawRoundRect(
                                color = SoftBlushElevated,
                                topLeft = Offset(left, 0f),
                                size = Size(barW, size.height),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                            drawRoundRect(
                                color = BloodRedPrimary,
                                topLeft = Offset(left, size.height - barH),
                                size = Size(barW, barH),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        chartLogs.forEach { log ->
                            Text(
                                text = log.dayLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted
                            )
                        }
                    }

                    if (moodCounts.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Top Headspaces Logged:", style = MaterialTheme.typography.labelMedium, color = InkCharcoal, fontWeight = FontWeight.SemiBold)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            moodCounts.forEach { (mood, count) ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = PureWhite,
                                    border = BorderStroke(1.dp, HairlineOutline)
                                ) {
                                    Text(
                                        text = "$mood ($count)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BloodRedPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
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
