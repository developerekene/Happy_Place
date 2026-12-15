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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.devekene.happyplace.data.local.AppGateState
import com.devekene.happyplace.data.local.ChatThreadSummary
import com.devekene.happyplace.data.local.MasterDirectiveEntity
import com.devekene.happyplace.data.local.MemoryTagEntity
import com.devekene.happyplace.data.local.SelfFocusCategory
import com.devekene.happyplace.data.local.SelfFocusEntryEntity
import com.devekene.happyplace.data.local.UserProfileEntity
import com.devekene.happyplace.ui.components.SanctuaryOutlinedButton
import com.devekene.happyplace.ui.components.SanctuaryPrimaryButton
import com.devekene.happyplace.ui.components.SecurityBadgeChip
import com.devekene.happyplace.ui.theme.BloodRedContainer
import com.devekene.happyplace.ui.theme.BloodRedDeep
import com.devekene.happyplace.ui.theme.BloodRedPrimary
import com.devekene.happyplace.ui.theme.CrimsonAlert
import com.devekene.happyplace.ui.theme.CrimsonAlertContainer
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

private enum class DashboardSection(val label: String) {
    MASTER("My Master"),
    SELF_FOCUS("My Growth"),
    ANON_PROGRESS("Sub Progress"),
    MEMORIES("Memories")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardTab(
    gateState: AppGateState,
    userProfile: UserProfileEntity?,
    selfFocusEntries: List<SelfFocusEntryEntity>,
    anonymousSubProgress: List<AnonymousSubProgressEntity>,
    masterDirectives: List<MasterDirectiveEntity>,
    chatThreads: List<ChatThreadSummary>,
    memories: List<MemoryTagEntity>,
    onOpenMasterChat: () -> Unit,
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
    var selectedSectionIndex by remember { mutableIntStateOf(0) }
    val activeSection = DashboardSection.entries[selectedSectionIndex]
    var selectedFocusFilter by remember { mutableStateOf<SelfFocusCategory?>(null) }
    var showSelfFocusDialog by remember { mutableStateOf(false) }
    var showMemoryDialog by remember { mutableStateOf(false) }

    val isFullyVerified = gateState.agreementSigned && gateState.accountCreated
    val totalFocusItems = selfFocusEntries.size + masterDirectives.size
    val completedFocusItems = selfFocusEntries.count { it.isCompleted } + masterDirectives.count { it.isCompleted }
    val personalCompletionPercent = if (totalFocusItems == 0) 0 else (completedFocusItems * 100) / totalFocusItems

    val filteredFocusEntries = remember(selfFocusEntries, selectedFocusFilter) {
        if (selectedFocusFilter == null) selfFocusEntries
        else selfFocusEntries.filter { it.category == selectedFocusFilter?.name }
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            if (isFullyVerified) {
                when (activeSection) {
                    DashboardSection.SELF_FOCUS -> {
                        FloatingActionButton(
                            onClick = { showSelfFocusDialog = true },
                            containerColor = BloodRedPrimary,
                            contentColor = PureWhite,
                            modifier = Modifier.testTag("fab_add_self_focus")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Add want, desire, kink, or development goal")
                        }
                    }
                    DashboardSection.MEMORIES -> {
                        FloatingActionButton(
                            onClick = { showMemoryDialog = true },
                            containerColor = BloodRedPrimary,
                            contentColor = PureWhite,
                            modifier = Modifier.testTag("fab_tag_memory")
                        ) {
                            Icon(Icons.Filled.AddLocationAlt, contentDescription = "Tag a location memory")
                        }
                    }
                    else -> Unit
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding)
                .testTag("dashboard_tab"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Happy Place Sanctuary",
                        style = MaterialTheme.typography.headlineLarge,
                        color = InkCharcoal
                    )
                    Text(
                        text = "Welcome, ${userProfile?.displayName ?: "Submissive"} • Focus on yourself & your Master dynamic",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SecurityBadgeChip(
                            label = "18+ BDSM Sanctuary",
                            icon = Icons.Filled.VerifiedUser,
                            tint = BloodRedPrimary,
                            containerColor = BloodRedContainer
                        )
                        SecurityBadgeChip(
                            label = "Profiles Hidden",
                            icon = Icons.Filled.VisibilityOff,
                            tint = VerifiedEmerald,
                            containerColor = VerifiedEmeraldContainer
                        )
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(DashboardSection.entries.size) { idx ->
                            val section = DashboardSection.entries[idx]
                            FilterChip(
                                selected = activeSection == section,
                                onClick = { selectedSectionIndex = idx },
                                label = { Text(section.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BloodRedPrimary,
                                    selectedLabelColor = PureWhite
                                ),
                                modifier = Modifier.testTag("dashboard_chip_${section.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            if (!isFullyVerified) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = CrimsonAlertContainer),
                        border = BorderStroke(1.dp, CrimsonAlert),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Sanctuary Access Locked",
                                style = MaterialTheme.typography.titleMedium,
                                color = CrimsonAlert
                            )
                            Text(
                                text = "Sign the 18+ BDSM disclosure agreement and sign in to access Master directives and your self-focus studio.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkCharcoal
                            )
                        }
                    }
                }
            } else {
                when (activeSection) {
                    DashboardSection.MASTER -> {
                        item {
                            val masterThread = chatThreads.firstOrNull()
                            Card(
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                                border = BorderStroke(1.5.dp, BloodRedPrimary.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 600.dp)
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
                                            modifier = Modifier.size(62.dp)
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
                                                text = "Master (Your Dom)",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = InkCharcoal,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Direct 1-on-1 BDSM Guidance & Protocols",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = BloodRedPrimary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    Text(
                                        text = masterThread?.lastPreview
                                            ?: "Your private AES-256 encrypted channel directly to Master. Share your check-ins, desires, kinks, and development reflections anytime.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkMuted,
                                        maxLines = 3
                                    )

                                    SanctuaryPrimaryButton(
                                        text = "Message Master (AES-256 Encrypted)",
                                        icon = Icons.Filled.Lock,
                                        testTag = "home_message_master_button",
                                        onClick = onOpenMasterChat
                                    )
                                }
                            }
                        }

                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 600.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Master's Directives & Protocols",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = InkCharcoal
                                )
                                Text(
                                    text = "Complete your protocols and update your personal growth journey.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                            }
                        }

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
                                        modifier = Modifier.size(26.dp)
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = directive.category.uppercase(),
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
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = InkMuted
                                        )
                                    }
                                }
                            }
                        }
                    }

                    DashboardSection.SELF_FOCUS -> {
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                                border = BorderStroke(1.dp, HairlineOutline),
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
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = BloodRedPrimary)
                                            Text(
                                                text = "Your Self-Focus Studio",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = InkCharcoal,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(
                                            text = "$personalCompletionPercent% Progress",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = BloodRedPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { personalCompletionPercent / 100f },
                                        color = BloodRedPrimary,
                                        trackColor = SoftBlushElevated,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(CircleShape)
                                    )
                                    Text(
                                        text = "Center on yourself—map your wants, desires, kinks, boundaries, and personal development goals privately.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted
                                    )
                                    SanctuaryPrimaryButton(
                                        text = "Add Want, Desire, Kink or Goal",
                                        icon = Icons.Filled.Add,
                                        testTag = "self_focus_add_button",
                                        onClick = { showSelfFocusDialog = true }
                                    )
                                }
                            }
                        }

                        item {
                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 600.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                item {
                                    FilterChip(
                                        selected = selectedFocusFilter == null,
                                        onClick = { selectedFocusFilter = null },
                                        label = { Text("All") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = BloodRedPrimary,
                                            selectedLabelColor = PureWhite
                                        )
                                    )
                                }
                                items(SelfFocusCategory.entries) { cat ->
                                    FilterChip(
                                        selected = selectedFocusFilter == cat,
                                        onClick = { selectedFocusFilter = cat },
                                        label = { Text(cat.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = BloodRedPrimary,
                                            selectedLabelColor = PureWhite
                                        ),
                                        modifier = Modifier.testTag("focus_filter_${cat.name.lowercase()}")
                                    )
                                }
                            }
                        }

                        items(filteredFocusEntries, key = { it.id }) { entry ->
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
                                            IconButton(onClick = { onToggleSelfFocusCompleted(entry) }) {
                                                Icon(
                                                    imageVector = if (entry.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                                    contentDescription = "Toggle milestone complete",
                                                    tint = if (entry.isCompleted) VerifiedEmerald else BloodRedPrimary
                                                )
                                            }
                                            IconButton(onClick = { onDeleteSelfFocusEntry(entry.id) }) {
                                                Icon(
                                                    imageVector = Icons.Filled.DeleteOutline,
                                                    contentDescription = "Delete self-focus entry",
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
                                    Text(
                                        text = entry.reflectionNote,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkMuted
                                    )
                                }
                            }
                        }
                    }

                    DashboardSection.ANON_PROGRESS -> {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = BloodRedContainer),
                                border = BorderStroke(1.dp, BloodRedPrimary.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 600.dp)
                                    .testTag("anon_progress_privacy_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Shield,
                                        contentDescription = "Anonymous progress rule",
                                        tint = BloodRedPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "Progress Only — Zero Peer Profiles",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = BloodRedDeep,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "To keep every submissive focused on themselves and safe, no profiles, names, photos, or handles of other submissives are ever shown—only anonymized development progress.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkCharcoal
                                        )
                                    }
                                }
                            }
                        }

                        // User's own anonymized standing
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = VerifiedEmeraldContainer),
                                border = BorderStroke(1.dp, VerifiedEmerald.copy(alpha = 0.40f)),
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
                                        Text(
                                            text = "Your Anonymous Progress",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = VerifiedEmerald,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "$personalCompletionPercent%",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = VerifiedEmerald,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { personalCompletionPercent / 100f },
                                        color = VerifiedEmerald,
                                        trackColor = PureWhite,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(CircleShape)
                                    )
                                    Text(
                                        text = "$completedFocusItems of $totalFocusItems wants, desires, kinks & protocols completed",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkCharcoal
                                    )
                                }
                            }
                        }

                        items(anonymousSubProgress, key = { it.id }) { peer ->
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
                                                imageVector = Icons.Filled.TrendingUp,
                                                contentDescription = null,
                                                tint = BloodRedPrimary
                                            )
                                            Column {
                                                Text(
                                                    text = peer.anonymousCode,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = InkCharcoal,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "Profile Hidden • ${peer.updatedLabel}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = InkMuted
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = BloodRedContainer
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.LocalFireDepartment,
                                                    contentDescription = null,
                                                    tint = BloodRedPrimary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "${peer.streakDays}d streak",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = BloodRedPrimary,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = peer.milestoneTitle,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = InkCharcoal,
                                        fontWeight = FontWeight.Medium
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = peer.focusArea,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = InkMuted
                                        )
                                        Text(
                                            text = "${peer.completionPercent}%",
                                            style = MaterialTheme.typography.labelLarge,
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

                    DashboardSection.MEMORIES -> {
                        item {
                            SanctuaryPrimaryButton(
                                text = "Tag New Memory with Location",
                                icon = Icons.Filled.AddLocationAlt,
                                testTag = "memories_add_button",
                                modifier = Modifier.widthIn(max = 600.dp),
                                onClick = { showMemoryDialog = true }
                            )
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
                                    Column(
                                        modifier = Modifier.padding(22.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.LocationOn,
                                            contentDescription = null,
                                            tint = BloodRedPrimary,
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Text(
                                            text = "No Location-Tagged Memories Yet",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = InkCharcoal
                                        )
                                        Text(
                                            text = "Tag personal memories, aftercare reflections, or meaningful milestones with location coordinates.",
                                            style = MaterialTheme.typography.bodyMedium,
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
                    }
                }
            }
        }
    }

    if (showSelfFocusDialog) {
        AddSelfFocusDialog(
            onDismiss = { showSelfFocusDialog = false },
            onSave = { category, title, note, focusLevel ->
                onAddSelfFocusEntry(category, title, note, focusLevel)
                showSelfFocusDialog = false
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddSelfFocusDialog(
    onDismiss: () -> Unit,
    onSave: (
        category: SelfFocusCategory,
        title: String,
        note: String,
        focusLevel: String
    ) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(SelfFocusCategory.WANT) }
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val levels = listOf("Curious", "Exploring", "Deepening", "Committed")
    var selectedLevel by remember { mutableStateOf("Exploring") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text("Add to Self-Focus Studio", color = BloodRedPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Category", style = MaterialTheme.typography.labelLarge, color = InkCharcoal)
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
                    label = { Text("Title (Want, Desire, Kink, or Goal)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Personal Reflection / Notes for Yourself & Master") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Focus Stage", style = MaterialTheme.typography.labelLarge, color = InkCharcoal)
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
                        note.ifBlank { "Logged privately in my Happy Place self-focus studio." },
                        selectedLevel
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
                    "Manual place tag"
                }
                Text(
                    text = "📍 $coordText",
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
    var privacyLevel by remember { mutableStateOf("Private Vault") }
    var latitude by remember { mutableStateOf<Double?>(null) }
    var longitude by remember { mutableStateOf<Double?>(null) }
    var locationStatus by remember { mutableStateOf("Tap GPS button to tag coordinates") }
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
                        locationStatus = String.format(Locale.US, "Tagged GPS: %.4f, %.4f", loc.latitude, loc.longitude)
                        if (placeLabel.isBlank()) placeLabel = "Pinned Sanctuary Location"
                    } else {
                        locationStatus = "Location unavailable on emulator; enter place label manually."
                    }
                }
                .addOnFailureListener {
                    locationStatus = "Could not acquire GPS fix; enter place label manually."
                }
        } catch (_: SecurityException) {
            locationStatus = "Location permission needed for GPS coordinates."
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
            locationStatus = "Location permission denied. You can still enter a place label."
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text("Tag a Memory", color = BloodRedPrimary, fontWeight = FontWeight.Bold) },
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
                    label = { Text("Location / Place Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Reflection / Aftercare Note") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SanctuaryOutlinedButton(
                        text = "Tag GPS",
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
                    listOf("Private Vault", "Shared with Master").forEach { priv ->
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
                        note.ifBlank { "Captured safely inside Happy Place." },
                        placeLabel,
                        latitude,
                        longitude,
                        moodTag,
                        privacyLevel,
                        selectedPhotoUri?.toString()
                    )
                }
            ) {
                Text("Save Memory", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = InkMuted)
            }
        }
    )
}
