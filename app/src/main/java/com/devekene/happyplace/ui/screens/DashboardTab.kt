package com.devekene.happyplace.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.rememberAsyncImagePainter
import com.devekene.happyplace.R
import com.devekene.happyplace.data.local.AnonymousSubProgressEntity
import com.devekene.happyplace.data.local.ChatThreadSummary
import com.devekene.happyplace.data.local.MasterDirectiveEntity
import com.devekene.happyplace.data.local.MemoryTagEntity
import com.devekene.happyplace.data.local.SelfFocusCategory
import com.devekene.happyplace.data.local.SelfFocusEntryEntity
import com.devekene.happyplace.data.local.UserProfileEntity
import com.devekene.happyplace.store.MasterChatReadiness
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.VisibilityOff
import com.devekene.happyplace.data.local.AppGateState
import com.devekene.happyplace.data.local.PlayCatalog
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
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardTab(
    gateState: AppGateState,
    userProfile: UserProfileEntity?,
    masterReadiness: MasterChatReadiness,
    selfFocusEntries: List<SelfFocusEntryEntity>,
    anonymousSubProgress: List<AnonymousSubProgressEntity>,
    masterDirectives: List<MasterDirectiveEntity>,
    chatThreads: List<ChatThreadSummary>,
    memories: List<MemoryTagEntity>,
    onOpenMasterChat: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToPlay: () -> Unit,
    onOpenAftercare: () -> Unit,
    onQuickHide: () -> Unit,
    onSetCurrentMood: (String) -> Unit,
    onAddSelfFocusEntry: (
        category: SelfFocusCategory,
        title: String,
        reflectionNote: String,
        focusLevel: String
    ) -> Unit,
    onToggleSelfFocusCompleted: (SelfFocusEntryEntity) -> Unit,
    onDeleteSelfFocusEntry: (Long) -> Unit,
    onToggleMasterDirectiveCompleted: (MasterDirectiveEntity) -> Unit,
    onAddMemoryTag: (
        title: String,
        note: String,
        placeLabel: String,
        latitude: Double?,
        longitude: Double?,
        moodTag: String,
        privacyLevel: String,
        photoUri: String?
    ) -> Unit,
    onDeleteMemory: (Long) -> Unit
) {
    var selectedFocusFilter by remember { mutableStateOf<SelfFocusCategory?>(null) }
    var dialogInitialCategory by remember { mutableStateOf<SelfFocusCategory?>(null) }
    var showMemoryDialog by remember { mutableStateOf(false) }

    val filteredFocusEntries = remember(selfFocusEntries, selectedFocusFilter) {
        if (selectedFocusFilter == null) selfFocusEntries
        else selfFocusEntries.filter { it.category == selectedFocusFilter?.name }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("dashboard_tab"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Clean Submissive Sanctuary Header + Devotion Points + Quick-Hide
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
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Welcome, ${userProfile?.displayName?.ifBlank { "Submissive" } ?: "Submissive"}",
                            style = MaterialTheme.typography.headlineLarge,
                            color = InkCharcoal,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Your private space for submission, personal desires, and Master.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted
                        )
                    }
                    IconButton(
                        onClick = onQuickHide,
                        modifier = Modifier.testTag("home_quick_hide_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VisibilityOff,
                            contentDescription = "Quick hide screen",
                            tint = BloodRedPrimary
                        )
                    }
                }

                // Headspace & Mood Check-In Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                    border = BorderStroke(1.dp, HairlineOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("headspace_mood_card")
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
                            Text(
                                text = "Current Headspace: ${gateState.currentMood}",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkCharcoal,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BloodRedContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Stars,
                                        contentDescription = null,
                                        tint = BloodRedPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${gateState.devotionPoints} pts",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BloodRedPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(PlayCatalog.moodOptions) { mood ->
                                FilterChip(
                                    selected = gateState.currentMood == mood,
                                    onClick = {
                                        onSetCurrentMood(mood)
                                        if (mood == "Need Aftercare") {
                                            onOpenAftercare()
                                        }
                                    },
                                    label = { Text(mood) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BloodRedPrimary,
                                        selectedLabelColor = PureWhite
                                    ),
                                    modifier = Modifier.testTag("mood_chip_${mood.lowercase().replace(" ", "_")}")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SanctuaryOutlinedButton(
                                text = "Play Studio",
                                icon = Icons.Filled.Casino,
                                testTag = "home_open_play_button",
                                modifier = Modifier.weight(1f),
                                onClick = onNavigateToPlay
                            )
                            SanctuaryOutlinedButton(
                                text = "Aftercare",
                                icon = Icons.Filled.SelfImprovement,
                                testTag = "home_open_aftercare_button",
                                modifier = Modifier.weight(1f),
                                onClick = onOpenAftercare
                            )
                        }
                    }
                }
            }
        }

        // 2. Step 1: Connect with Master (Gated on KYC, Profile, Kinks, Protocols, Sexual Fantasies)
        item {
            MasterConnectionCard(
                readiness = masterReadiness,
                lastPreview = chatThreads.firstOrNull()?.lastPreview,
                onOpenMasterChat = onOpenMasterChat,
                onGoToProfile = onNavigateToProfile,
                onOpenAddCategory = { cat -> dialogInitialCategory = cat }
            )
        }

        // 3. Step 2: My Kinks, Protocols & Sexual Fantasies
        item {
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "My Kinks, Protocols & Fantasies",
                            style = MaterialTheme.typography.titleLarge,
                            color = InkCharcoal,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Explore your submission openly—record your kinks, rules, and sexual fantasies.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                    TextButton(
                        onClick = { dialogInitialCategory = SelfFocusCategory.KINK },
                        modifier = Modifier.testTag("self_focus_add_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Add entry",
                            tint = BloodRedPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(" Add", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedFocusFilter == null,
                            onClick = { selectedFocusFilter = null },
                            label = { Text("All (${selfFocusEntries.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BloodRedPrimary,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                    items(SelfFocusCategory.entries) { cat ->
                        val count = selfFocusEntries.count { it.category == cat.name }
                        FilterChip(
                            selected = selectedFocusFilter == cat,
                            onClick = { selectedFocusFilter = cat },
                            label = { Text("${cat.label} ($count)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BloodRedPrimary,
                                selectedLabelColor = PureWhite
                            ),
                            modifier = Modifier.testTag("focus_filter_${cat.name.lowercase()}")
                        )
                    }
                }
            }
        }

        if (filteredFocusEntries.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                    border = BorderStroke(1.dp, HairlineOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Start building your submissive journal",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkCharcoal,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Add at least one kink, one protocol, and one sexual fantasy so Master understands your desires and limits.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuickAddPill(
                                label = "+ Add a Kink",
                                testTag = "quick_add_kink_button",
                                onClick = { dialogInitialCategory = SelfFocusCategory.KINK }
                            )
                            QuickAddPill(
                                label = "+ Add a Protocol",
                                testTag = "quick_add_protocol_button",
                                onClick = { dialogInitialCategory = SelfFocusCategory.PROTOCOL }
                            )
                            QuickAddPill(
                                label = "+ Add a Fantasy",
                                testTag = "quick_add_fantasy_button",
                                onClick = { dialogInitialCategory = SelfFocusCategory.FANTASY }
                            )
                        }
                    }
                }
            }
        } else {
            items(filteredFocusEntries, key = { it.id }) { entry ->
                SelfFocusItemCard(
                    entry = entry,
                    onToggle = { onToggleSelfFocusCompleted(entry) },
                    onDelete = { onDeleteSelfFocusEntry(entry.id) }
                )
            }
        }

        // 4. Step 3: Today's Guidance from Master
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Today's Guidance from Master",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkCharcoal,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Daily practices to stay grounded, obedient, and mindful of your needs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
        }

        if (masterDirectives.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                    border = BorderStroke(1.dp, HairlineOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    Text(
                        text = "No guidance from Master yet. When Master assigns daily guidance or protocols, they will appear here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(masterDirectives, key = { it.id }) { directive ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (directive.isCompleted) VerifiedEmeraldContainer else SoftBlushSurface
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (directive.isCompleted) VerifiedEmerald.copy(alpha = 0.45f) else HairlineOutline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .clickable { onToggleMasterDirectiveCompleted(directive) }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = if (directive.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                            contentDescription = if (directive.isCompleted) "Completed" else "Mark complete",
                            tint = if (directive.isCompleted) VerifiedEmerald else BloodRedPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = directive.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = BloodRedPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = directive.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = InkCharcoal,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = directive.guidance,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                        }
                    }
                }
            }
        }

        // 5. Step 4: Fellow Submissives' Progress (Anonymous Only)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Fellow Submissives' Progress",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkCharcoal,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Only anonymous progress is shown—never names, photos, or profiles.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                }

                if (anonymousSubProgress.isEmpty()) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                        border = BorderStroke(1.dp, HairlineOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No anonymous progress has been shared yet. Turn on anonymous progress sharing in Profile to appear here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("anon_progress_carousel")
                    ) {
                        items(anonymousSubProgress, key = { it.id }) { peer ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                                border = BorderStroke(1.dp, HairlineOutline),
                                modifier = Modifier.width(250.dp)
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
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.TrendingUp,
                                                contentDescription = null,
                                                tint = BloodRedPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = peer.anonymousCode,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = InkCharcoal,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = BloodRedContainer
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.LocalFireDepartment,
                                                    contentDescription = null,
                                                    tint = BloodRedPrimary,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = "${peer.streakDays}d",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = BloodRedPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = peer.milestoneTitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkCharcoal,
                                        maxLines = 2
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = peer.updatedLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkMuted
                                        )
                                        Text(
                                            text = "${peer.completionPercent}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = BloodRedPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { peer.completionPercent / 100f },
                                        color = BloodRedPrimary,
                                        trackColor = SoftBlushElevated,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Step 5: Private Location-Tagged Memories
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "My Private Memories",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkCharcoal,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Save meaningful moments and aftercare reflections with a location tag.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                }
                TextButton(
                    onClick = { showMemoryDialog = true },
                    modifier = Modifier.testTag("memories_add_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddLocationAlt,
                        contentDescription = "Add memory",
                        tint = BloodRedPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(" Add", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (memories.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                    border = BorderStroke(1.dp, HairlineOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = BloodRedPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "No memories saved yet. Tap Add above to keep a private moment with its location.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                }
            }
        } else {
            items(memories, key = { it.id }) { memory ->
                MemoryCard(memory = memory, onDelete = { onDeleteMemory(memory.id) })
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    dialogInitialCategory?.let { initialCat ->
        AddSelfFocusDialog(
            initialCategory = initialCat,
            onDismiss = { dialogInitialCategory = null },
            onSave = { category, title, note, focusLevel ->
                onAddSelfFocusEntry(category, title, note, focusLevel)
                dialogInitialCategory = null
            }
        )
    }

    if (showMemoryDialog) {
        MemoryTagDialog(
            onDismiss = { showMemoryDialog = false },
            onSave = { title, note, place, lat, lon, mood, privacy, photoUri ->
                onAddMemoryTag(title, note, place, lat, lon, mood, privacy, photoUri)
                showMemoryDialog = false
            }
        )
    }
}

@Composable
private fun MasterConnectionCard(
    readiness: MasterChatReadiness,
    lastPreview: String?,
    onOpenMasterChat: () -> Unit,
    onGoToProfile: () -> Unit,
    onOpenAddCategory: (SelfFocusCategory) -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (readiness.isReady) BloodRedPrimary else BloodRedPrimary.copy(alpha = 0.35f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .testTag("master_connection_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = BloodRedPrimary,
                    modifier = Modifier.size(60.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_happy_place_emblem),
                        contentDescription = "Master emblem",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(18.dp))
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (readiness.isReady) "Connect with Master" else "Prepare to Meet Master",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkCharcoal,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (readiness.isReady) {
                            "All 5 steps complete • Direct chat unlocked"
                        } else {
                            "${readiness.completedSteps} of ${readiness.totalSteps} steps completed"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (readiness.isReady) VerifiedEmerald else BloodRedPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (readiness.isReady) {
                Text(
                    text = lastPreview
                        ?: "Your private conversation with Master is ready. Check in, share your thoughts, or ask for guidance.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted,
                    maxLines = 3
                )
                SanctuaryPrimaryButton(
                    text = "Start Conversation with Master",
                    icon = Icons.AutoMirrored.Filled.Chat,
                    testTag = "home_message_master_button",
                    onClick = onOpenMasterChat
                )
            } else {
                LinearProgressIndicator(
                    progress = { readiness.completedSteps.toFloat() / readiness.totalSteps.toFloat() },
                    color = BloodRedPrimary,
                    trackColor = PureWhite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape)
                )

                Text(
                    text = "Complete these 5 steps to unlock your private conversation with Master:",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ReadinessStepRow(
                        label = "18+ Identity Verification (KYC)",
                        done = readiness.kycCompleted,
                        testTag = "readiness_step_kyc",
                        onClick = onGoToProfile
                    )
                    ReadinessStepRow(
                        label = "Complete All Profile Information",
                        done = readiness.profileCompleted,
                        testTag = "readiness_step_profile",
                        onClick = onGoToProfile
                    )
                    ReadinessStepRow(
                        label = "Add Your Kinks",
                        done = readiness.kinksAdded,
                        testTag = "readiness_step_kinks",
                        onClick = { onOpenAddCategory(SelfFocusCategory.KINK) }
                    )
                    ReadinessStepRow(
                        label = "Add Your Protocols",
                        done = readiness.protocolsAdded,
                        testTag = "readiness_step_protocols",
                        onClick = { onOpenAddCategory(SelfFocusCategory.PROTOCOL) }
                    )
                    ReadinessStepRow(
                        label = "Add Your Sexual Fantasies",
                        done = readiness.fantasiesAdded,
                        testTag = "readiness_step_fantasies",
                        onClick = { onOpenAddCategory(SelfFocusCategory.FANTASY) }
                    )
                }

                SanctuaryOutlinedButton(
                    text = "Message Master (${readiness.completedSteps}/${readiness.totalSteps} Ready)",
                    icon = Icons.Filled.Lock,
                    testTag = "home_message_master_button",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onOpenMasterChat
                )
            }
        }
    }
}

@Composable
private fun ReadinessStepRow(
    label: String,
    done: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (done) VerifiedEmeraldContainer else PureWhite,
        border = BorderStroke(
            1.dp,
            if (done) VerifiedEmerald.copy(alpha = 0.35f) else HairlineOutline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !done, onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (done) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = if (done) "Completed" else "Pending",
                tint = if (done) VerifiedEmerald else BloodRedPrimary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (done) VerifiedEmerald else InkCharcoal,
                fontWeight = if (done) FontWeight.SemiBold else FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            if (!done) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Complete step",
                    tint = BloodRedPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickAddPill(
    label: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, BloodRedPrimary.copy(alpha = 0.45f)),
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = BloodRedPrimary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun SelfFocusItemCard(
    entry: SelfFocusEntryEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val categoryLabel = SelfFocusCategory.entries
        .firstOrNull { it.name == entry.category }?.label ?: entry.category
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (entry.isCompleted) VerifiedEmeraldContainer else SoftBlushSurface
        ),
        border = BorderStroke(
            1.dp,
            if (entry.isCompleted) VerifiedEmerald.copy(alpha = 0.4f) else HairlineOutline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BloodRedContainer
                    ) {
                        Text(
                            text = categoryLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SoftBlushElevated
                    ) {
                        Text(
                            text = entry.focusLevel,
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Row {
                    IconButton(onClick = onToggle) {
                        Icon(
                            imageVector = if (entry.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                            contentDescription = "Mark complete",
                            tint = if (entry.isCompleted) VerifiedEmerald else BloodRedPrimary
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete item",
                            tint = InkMuted
                        )
                    }
                }
            }

            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleMedium,
                color = InkCharcoal,
                fontWeight = FontWeight.SemiBold
            )
            if (entry.reflectionNote.isNotBlank()) {
                Text(
                    text = entry.reflectionNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddSelfFocusDialog(
    initialCategory: SelfFocusCategory,
    onDismiss: () -> Unit,
    onSave: (
        category: SelfFocusCategory,
        title: String,
        note: String,
        focusLevel: String
    ) -> Unit
) {
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val levels = listOf("Curious", "Exploring", "Deepening", "Committed")
    var selectedLevel by remember { mutableStateOf("Exploring") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Text(
                text = "Add to Your Submission Space",
                color = BloodRedPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Choose a category", style = MaterialTheme.typography.labelLarge, color = InkCharcoal)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SelfFocusCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BloodRedPrimary,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    placeholder = { Text("Write your own ${selectedCategory.label.lowercase()} entry") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BloodRedPrimary,
                        unfocusedBorderColor = HairlineOutline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_focus_title_input")
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Describe it for yourself & Master") },
                    minLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BloodRedPrimary,
                        unfocusedBorderColor = HairlineOutline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_focus_note_input")
                )

                HorizontalDivider(color = HairlineOutline)

                Text("How ready do you feel?", style = MaterialTheme.typography.labelLarge, color = InkCharcoal)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    levels.forEach { level ->
                        FilterChip(
                            selected = selectedLevel == level,
                            onClick = { selectedLevel = level },
                            label = { Text(level) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BloodRedPrimary,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = {
                    onSave(
                        selectedCategory,
                        title,
                        note.ifBlank { "Added to my ${selectedCategory.label.lowercase()}." },
                        selectedLevel
                    )
                },
                modifier = Modifier.testTag("add_focus_save_button")
            ) {
                Text("Save", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = InkMuted)
            }
        }
    )
}

@Composable
private fun MemoryCard(
    memory: MemoryTagEntity,
    onDelete: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault()) }
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
        border = BorderStroke(1.dp, HairlineOutline),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = memory.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = BloodRedPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${memory.placeLabel} • ${memory.privacyLevel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkMuted
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Filled.DeleteOutline,
                        contentDescription = "Delete memory",
                        tint = InkMuted
                    )
                }
            }

            if (!memory.photoUri.isNullOrBlank()) {
                Image(
                    painter = rememberAsyncImagePainter(model = Uri.parse(memory.photoUri)),
                    contentDescription = memory.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }

            Text(
                text = memory.note,
                style = MaterialTheme.typography.bodyMedium,
                color = InkCharcoal
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val coordText = if (memory.latitude != null && memory.longitude != null) {
                    String.format(Locale.US, "%.4f, %.4f", memory.latitude, memory.longitude)
                } else {
                    "Saved location"
                }
                Text(
                    text = coordText,
                    style = MaterialTheme.typography.labelSmall,
                    color = VerifiedEmerald
                )
                Text(
                    text = formatter.format(Date(memory.createdAt)),
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
            }
        }
    }
}

@Composable
private fun MemoryTagDialog(
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        note: String,
        placeLabel: String,
        latitude: Double?,
        longitude: Double?,
        moodTag: String,
        privacyLevel: String,
        photoUri: String?
    ) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var placeLabel by remember { mutableStateOf("") }
    val moodTag by remember { mutableStateOf("Aftercare") }
    var privacyLevel by remember { mutableStateOf("Private") }
    var latitude by remember { mutableStateOf<Double?>(null) }
    var longitude by remember { mutableStateOf<Double?>(null) }
    var locationStatus by remember { mutableStateOf("Tap Location to pin your current place") }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        selectedPhotoUri = uri
    }

    val fetchLocation = {
        try {
            val client = LocationServices.getFusedLocationProviderClient(context)
            client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, CancellationTokenSource().token)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        latitude = loc.latitude
                        longitude = loc.longitude
                        locationStatus = String.format(Locale.US, "Location pinned: %.4f, %.4f", loc.latitude, loc.longitude)
                        if (placeLabel.isBlank()) placeLabel = "Pinned Location"
                    } else {
                        locationStatus = "Location not available right now. You can type a place name instead."
                    }
                }
                .addOnFailureListener {
                    locationStatus = "Could not get location. You can type a place name instead."
                }
        } catch (_: SecurityException) {
            locationStatus = "Location permission needed to pin your place."
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchLocation()
        } else {
            locationStatus = "Location permission denied. You can still type a place name."
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text("Save a Memory", color = BloodRedPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Memory Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = placeLabel,
                    onValueChange = { placeLabel = it },
                    label = { Text("Place Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("How did it feel?") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SanctuaryOutlinedButton(
                        text = "Pin Place",
                        icon = Icons.Filled.MyLocation,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                fetchLocation()
                            } else {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_COARSE_LOCATION,
                                        Manifest.permission.ACCESS_FINE_LOCATION
                                    )
                                )
                            }
                        }
                    )
                    SanctuaryOutlinedButton(
                        text = if (selectedPhotoUri != null) "Photo ✓" else "Photo",
                        icon = Icons.Filled.PhotoLibrary,
                        modifier = Modifier.weight(0.8f),
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                }
                Text(
                    text = locationStatus,
                    style = MaterialTheme.typography.labelMedium,
                    color = BloodRedPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Private", "Share with Master").forEach { priv ->
                        FilterChip(
                            selected = privacyLevel == priv,
                            onClick = { privacyLevel = priv },
                            label = { Text(priv) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BloodRedPrimary,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && placeLabel.isNotBlank(),
                onClick = {
                    onSave(
                        title,
                        note.ifBlank { "Saved in my memories." },
                        placeLabel,
                        latitude,
                        longitude,
                        moodTag,
                        privacyLevel,
                        selectedPhotoUri?.toString()
                    )
                }
            ) {
                Text("Save", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = InkMuted)
            }
        }
    )
}
