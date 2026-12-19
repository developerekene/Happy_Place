package com.devekene.happyplace.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.VerifiedUser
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.devekene.happyplace.security.GoogleAuthHelper
import com.devekene.happyplace.data.local.KycReviewStatus
import com.devekene.happyplace.data.local.ManagedMemberEntity
import com.devekene.happyplace.data.local.MasterDirectiveEntity
import com.devekene.happyplace.data.local.MemberAccountStatus
import com.devekene.happyplace.data.local.ObedienceRank
import com.devekene.happyplace.data.local.SafewordLevel
import com.devekene.happyplace.data.local.TimedChallengeEntity
import com.devekene.happyplace.data.local.VaultMediaEntity
import com.devekene.happyplace.ui.components.SanctuaryOutlinedButton
import com.devekene.happyplace.ui.components.SanctuaryPrimaryButton
import com.devekene.happyplace.ui.theme.BloodRedContainer
import com.devekene.happyplace.ui.theme.BloodRedPrimary
import com.devekene.happyplace.ui.theme.HairlineOutline
import com.devekene.happyplace.ui.theme.InkCharcoal
import com.devekene.happyplace.ui.theme.InkMuted
import com.devekene.happyplace.ui.theme.PureWhite
import com.devekene.happyplace.ui.theme.SoftBlushSurface
import com.devekene.happyplace.ui.theme.VerifiedEmerald
import com.devekene.happyplace.ui.theme.VerifiedEmeraldContainer
import com.devekene.happyplace.ui.theme.WarningAmber
import com.devekene.happyplace.ui.theme.WarningAmberContainer

private enum class AdminSection(val label: String) {
    KYC("KYC Approvals"),
    MEMBERS("Monitor Users"),
    PROOFS("Task Proofs"),
    CLOSET("Outfits & Dares")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MasterAdminDashboardScreen(
    members: List<ManagedMemberEntity>,
    timedChallenges: List<TimedChallengeEntity>,
    masterDirectives: List<MasterDirectiveEntity>,
    vaultMedia: List<VaultMediaEntity>,
    statusBanner: String?,
    onClearStatusBanner: () -> Unit,
    onApproveKyc: (String) -> Unit,
    onRejectKyc: (String, String) -> Unit,
    onSetMemberStatus: (String, MemberAccountStatus) -> Unit,
    onAdjustPoints: (String, Int, String) -> Unit,
    onAssignTask: (memberId: String, title: String, instructions: String, durationSeconds: Int, pointsReward: Int) -> Unit,
    onAssignDirective: (memberId: String, title: String, instructions: String, cadence: String) -> Unit,
    onChatWithMember: (ManagedMemberEntity) -> Unit,
    onApproveTaskProof: (String) -> Unit,
    onApproveDirectiveProof: (String) -> Unit,
    onPickOutfit: (Long) -> Unit,
    onAddMasterDare: (title: String, instructions: String, points: Int) -> Unit,
    onQuickHide: () -> Unit,
    onSignOut: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedSection by remember { mutableStateOf(AdminSection.KYC) }
    var assignTarget by remember { mutableStateOf<ManagedMemberEntity?>(null) }
    var directiveTarget by remember { mutableStateOf<ManagedMemberEntity?>(null) }
    var rejectTarget by remember { mutableStateOf<ManagedMemberEntity?>(null) }
    var showAddDareDialog by remember { mutableStateOf(false) }

    LaunchedEffect(statusBanner) {
        if (!statusBanner.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusBanner)
            onClearStatusBanner()
        }
    }

    val pendingKycs = remember(members) { members.filter { it.kycStatus == KycReviewStatus.PENDING.name } }
    val submittedTaskProofs = remember(timedChallenges) {
        timedChallenges.filter { it.isCompleted && !it.proofApprovedByMaster }
    }
    val submittedDirectiveProofs = remember(masterDirectives) {
        masterDirectives.filter { (!it.proofNote.isNullOrBlank() || !it.proofUri.isNullOrBlank()) && !it.proofApprovedByMaster }
    }

    Scaffold(
        containerColor = PureWhite,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .testTag("master_admin_dashboard"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Super Admin Header
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = BloodRedPrimary)
                                Text(
                                    text = "Master Super Admin",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = InkCharcoal,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = GoogleAuthHelper.MASTER_ADMIN_EMAIL,
                                style = MaterialTheme.typography.bodySmall,
                                color = BloodRedPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row {
                            IconButton(onClick = onQuickHide, modifier = Modifier.testTag("admin_quick_hide_button")) {
                                Icon(Icons.Filled.VisibilityOff, contentDescription = "Quick hide", tint = BloodRedPrimary)
                            }
                            IconButton(onClick = onSignOut, modifier = Modifier.testTag("admin_logout_button")) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out", tint = InkCharcoal)
                            }
                        }
                    }

                    // Overview Metrics
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminStatCard(
                            label = "Submissives",
                            value = members.size.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatCard(
                            label = "Pending KYC",
                            value = pendingKycs.size.toString(),
                            highlight = pendingKycs.isNotEmpty(),
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatCard(
                            label = "Proofs",
                            value = (submittedTaskProofs.size + submittedDirectiveProofs.size).toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Admin Navigation Tabs
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AdminSection.entries) { section ->
                            FilterChip(
                                selected = selectedSection == section,
                                onClick = { selectedSection = section },
                                label = { Text(section.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BloodRedPrimary,
                                    selectedLabelColor = PureWhite
                                ),
                                modifier = Modifier.testTag("admin_tab_${section.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            when (selectedSection) {
                AdminSection.KYC -> {
                    if (pendingKycs.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = VerifiedEmeraldContainer),
                                border = BorderStroke(1.dp, VerifiedEmerald.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = VerifiedEmerald)
                                    Text(
                                        text = "All 18+ KYC verification requests have been reviewed.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkCharcoal
                                    )
                                }
                            }
                        }
                    } else {
                        items(pendingKycs, key = { it.memberId }) { member ->
                            KycApprovalCard(
                                member = member,
                                onApprove = { onApproveKyc(member.memberId) },
                                onReject = { rejectTarget = member }
                            )
                        }
                    }
                }

                AdminSection.MEMBERS -> {
                    if (members.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                                border = BorderStroke(1.dp, HairlineOutline),
                                modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
                            ) {
                                Text(
                                    text = "No submissive accounts have registered yet. New Google sign-ins will appear here in real time.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(members, key = { it.memberId }) { member ->
                            ManagedMemberControlCard(
                                member = member,
                                onApproveKyc = { onApproveKyc(member.memberId) },
                                onChat = { onChatWithMember(member) },
                                onAssignTask = { assignTarget = member },
                                onAssignDirective = { directiveTarget = member },
                                onAwardPoints = { onAdjustPoints(member.memberId, 20, "Master praised your devotion") },
                                onDeductPoints = { onAdjustPoints(member.memberId, -10, "Master discipline adjustment") },
                                onSetStatus = { status -> onSetMemberStatus(member.memberId, status) }
                            )
                        }
                    }
                }

                AdminSection.PROOFS -> {
                    if (submittedTaskProofs.isEmpty() && submittedDirectiveProofs.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                                border = BorderStroke(1.dp, HairlineOutline),
                                modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
                            ) {
                                Text(
                                    text = "No pending task or protocol proofs waiting for approval right now.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(submittedTaskProofs, key = { it.id }) { task ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                                border = BorderStroke(1.dp, HairlineOutline),
                                modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(task.title, style = MaterialTheme.typography.titleMedium, color = InkCharcoal, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = task.proofNote?.ifBlank { "Completed timed challenge" } ?: "Completed timed challenge",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted
                                    )
                                    SanctuaryPrimaryButton(
                                        text = "Approve Proof & Award +15 Bonus Pts",
                                        icon = Icons.Filled.CheckCircle,
                                        onClick = { onApproveTaskProof(task.id) }
                                    )
                                }
                            }
                        }
                        items(submittedDirectiveProofs, key = { it.id }) { dir ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                                border = BorderStroke(1.dp, HairlineOutline),
                                modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(dir.title, style = MaterialTheme.typography.titleMedium, color = InkCharcoal, fontWeight = FontWeight.Bold)
                                    Text(dir.proofNote ?: "Protocol proof submitted", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                                    SanctuaryPrimaryButton(
                                        text = "Approve Protocol Proof (+15 Bonus Pts)",
                                        icon = Icons.Filled.CheckCircle,
                                        onClick = { onApproveDirectiveProof(dir.id) }
                                    )
                                }
                            }
                        }
                    }
                }

                AdminSection.CLOSET -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                            border = BorderStroke(1.dp, HairlineOutline),
                            modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Push a Surprise Dare to the Wheel",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkCharcoal,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Add a custom naughty dare straight into your submissive's Dare & Tease Wheel.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                                SanctuaryPrimaryButton(
                                    text = "Add Master Dare",
                                    icon = Icons.Filled.AddTask,
                                    onClick = { showAddDareDialog = true }
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Pick Tonight's Outfit from Submissive's Closet",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkCharcoal,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
                        )
                    }

                    if (vaultMedia.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                                border = BorderStroke(1.dp, HairlineOutline),
                                modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
                            ) {
                                Text(
                                    text = "No closet photos uploaded by submissives yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(vaultMedia, key = { it.id }) { media ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (media.isMasterOutfitPick) BloodRedContainer else SoftBlushSurface
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (media.isMasterOutfitPick) BloodRedPrimary else HairlineOutline
                                ),
                                modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${media.folder} • ${media.title}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = InkCharcoal,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (media.isMasterOutfitPick) "Currently Master's Pick for Tonight" else media.caption,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (media.isMasterOutfitPick) BloodRedPrimary else InkMuted
                                        )
                                    }
                                    TextButton(onClick = { onPickOutfit(media.id) }) {
                                        Icon(Icons.Filled.Checkroom, contentDescription = null, tint = BloodRedPrimary)
                                        Text(" Pick", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }

    // Assign Custom Task Dialog
    assignTarget?.let { member ->
        var title by remember { mutableStateOf("") }
        var instructions by remember { mutableStateOf("") }
        var minutes by remember { mutableStateOf("5") }
        var points by remember { mutableStateOf("30") }

        AlertDialog(
            onDismissRequest = { assignTarget = null },
            containerColor = PureWhite,
            title = { Text("Assign Task to ${member.displayName}", color = BloodRedPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Task title") },
                        placeholder = { Text("e.g. Midnight Lace Check-In") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = instructions,
                        onValueChange = { instructions = it },
                        label = { Text("Instructions from Master") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = minutes,
                            onValueChange = { if (it.all(Char::isDigit)) minutes = it },
                            label = { Text("Minutes") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = points,
                            onValueChange = { if (it.all(Char::isDigit)) points = it },
                            label = { Text("Reward Pts") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = title.isNotBlank(),
                    onClick = {
                        val secs = (minutes.toIntOrNull() ?: 5).coerceAtLeast(1) * 60
                        val pts = (points.toIntOrNull() ?: 30).coerceAtLeast(5)
                        onAssignTask(member.memberId, title, instructions, secs, pts)
                        assignTarget = null
                    }
                ) {
                    Text("Send Assignment", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { assignTarget = null }) { Text("Cancel", color = InkMuted) }
            }
        )
    }

    // Assign Guidance / Protocol Directive Dialog
    directiveTarget?.let { member ->
        var title by remember { mutableStateOf("") }
        var instructions by remember { mutableStateOf("") }
        var cadence by remember { mutableStateOf("Daily") }

        AlertDialog(
            onDismissRequest = { directiveTarget = null },
            containerColor = PureWhite,
            title = { Text("Assign Guidance to ${member.displayName}", color = BloodRedPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Guidance title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = instructions,
                        onValueChange = { instructions = it },
                        label = { Text("Instructions") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = cadence,
                        onValueChange = { cadence = it },
                        label = { Text("Cadence (e.g. Daily, Evening, Weekly)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = title.isNotBlank(),
                    onClick = {
                        onAssignDirective(
                            member.memberId,
                            title.trim(),
                            instructions.trim(),
                            cadence.trim().ifBlank { "Daily" }
                        )
                        directiveTarget = null
                    }
                ) {
                    Text("Send Guidance", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { directiveTarget = null }) { Text("Cancel", color = InkMuted) }
            }
        )
    }

    // Reject KYC Reason Dialog
    rejectTarget?.let { member ->
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { rejectTarget = null },
            containerColor = PureWhite,
            title = { Text("Reject KYC for ${member.displayName}", color = BloodRedPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason for rejection") },
                    placeholder = { Text("Explain why a new ID photo is needed") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = reason.isNotBlank(),
                    onClick = {
                        onRejectKyc(member.memberId, reason.trim())
                        rejectTarget = null
                    }
                ) {
                    Text("Reject KYC", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectTarget = null }) { Text("Cancel", color = InkMuted) }
            }
        )
    }

    if (showAddDareDialog) {
        var title by remember { mutableStateOf("") }
        var details by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDareDialog = false },
            containerColor = PureWhite,
            title = { Text("Add Master Surprise Dare", color = BloodRedPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Dare Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it },
                        label = { Text("Dare Instructions") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = title.isNotBlank(),
                    onClick = {
                        onAddMasterDare(title, details, 25)
                        showAddDareDialog = false
                    }
                ) {
                    Text("Push to Wheel", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDareDialog = false }) { Text("Cancel", color = InkMuted) }
            }
        )
    }
}

@Composable
private fun AdminStatCard(
    label: String,
    value: String,
    highlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlight) BloodRedContainer else SoftBlushSurface
        ),
        border = BorderStroke(1.dp, if (highlight) BloodRedPrimary else HairlineOutline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = BloodRedPrimary, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = InkMuted)
        }
    }
}

@Composable
private fun KycApprovalCard(
    member: ManagedMemberEntity,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
        border = BorderStroke(1.2.dp, WarningAmber.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp)
            .testTag("admin_kyc_card_${member.memberId}")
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${member.displayName} (${member.handle})",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkCharcoal,
                        fontWeight = FontWeight.Bold
                    )
                    Text(member.email, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                }
                Surface(shape = RoundedCornerShape(8.dp), color = WarningAmberContainer) {
                    Text(
                        text = "KYC Pending",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarningAmber,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Text(
                text = "Legal Name: ${member.kycFullName.ifBlank { member.displayName }} • Document: ${member.kycIdType.ifBlank { "Government Photo ID" }}",
                style = MaterialTheme.typography.bodySmall,
                color = InkCharcoal
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SanctuaryOutlinedButton(
                    text = "Reject",
                    icon = Icons.Filled.Gavel,
                    testTag = "admin_reject_kyc_${member.memberId}",
                    modifier = Modifier.weight(1f),
                    onClick = onReject
                )
                SanctuaryPrimaryButton(
                    text = "Approve 18+ KYC",
                    icon = Icons.Filled.CheckCircle,
                    testTag = "admin_approve_kyc_${member.memberId}",
                    modifier = Modifier.weight(1f),
                    onClick = onApprove
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ManagedMemberControlCard(
    member: ManagedMemberEntity,
    onApproveKyc: () -> Unit,
    onChat: () -> Unit,
    onAssignTask: () -> Unit,
    onAssignDirective: () -> Unit,
    onAwardPoints: () -> Unit,
    onDeductPoints: () -> Unit,
    onSetStatus: (MemberAccountStatus) -> Unit
) {
    val rank = ObedienceRank.fromPoints(member.devotionPoints)
    val accountStatus = runCatching { MemberAccountStatus.valueOf(member.accountStatus) }
        .getOrDefault(MemberAccountStatus.ACTIVE)
    val safeword = runCatching { SafewordLevel.valueOf(member.safewordLevel) }
        .getOrDefault(SafewordLevel.GREEN)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
        border = BorderStroke(
            1.2.dp,
            if (accountStatus != MemberAccountStatus.ACTIVE) BloodRedPrimary else HairlineOutline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp)
            .testTag("admin_member_card_${member.memberId}")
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${member.displayName} (${member.handle})",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkCharcoal,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = buildString {
                            append(member.email)
                            if (member.lastActiveLabel.isNotBlank()) {
                                append(" • ")
                                append(member.lastActiveLabel)
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (accountStatus) {
                        MemberAccountStatus.ACTIVE -> VerifiedEmeraldContainer
                        MemberAccountStatus.SUSPENDED -> WarningAmberContainer
                        MemberAccountStatus.BLOCKED -> BloodRedContainer
                    }
                ) {
                    Text(
                        text = accountStatus.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = when (accountStatus) {
                            MemberAccountStatus.ACTIVE -> VerifiedEmerald
                            MemberAccountStatus.SUSPENDED -> WarningAmber
                            MemberAccountStatus.BLOCKED -> BloodRedPrimary
                        },
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MemberMetaChip("Rank: ${rank.title}")
                MemberMetaChip("${member.devotionPoints} pts")
                MemberMetaChip("Mood: ${member.currentMood}")
                MemberMetaChip("Safeword: ${safeword.label}")
                MemberMetaChip("KYC: ${member.kycStatus}")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SanctuaryPrimaryButton(
                    text = "Chat",
                    icon = Icons.AutoMirrored.Filled.Chat,
                    testTag = "admin_chat_${member.memberId}",
                    modifier = Modifier.weight(1f),
                    onClick = onChat
                )
                SanctuaryOutlinedButton(
                    text = "Assign Task",
                    icon = Icons.Filled.AddTask,
                    testTag = "admin_assign_${member.memberId}",
                    modifier = Modifier.weight(1f),
                    onClick = onAssignTask
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TextButton(
                    onClick = onAssignDirective,
                    modifier = Modifier.testTag("admin_assign_directive_${member.memberId}")
                ) {
                    Text("+ Guidance", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onAwardPoints) {
                    Icon(Icons.Filled.Stars, contentDescription = null, tint = VerifiedEmerald, modifier = Modifier.size(16.dp))
                    Text(" +20 Pts", color = VerifiedEmerald, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onDeductPoints) {
                    Text("-10 Pts", color = WarningAmber, fontWeight = FontWeight.Bold)
                }
                if (member.kycStatus != KycReviewStatus.APPROVED.name) {
                    TextButton(onClick = onApproveKyc) {
                        Text("Approve KYC", color = VerifiedEmerald, fontWeight = FontWeight.Bold)
                    }
                }
                if (accountStatus == MemberAccountStatus.ACTIVE) {
                    TextButton(
                        onClick = { onSetStatus(MemberAccountStatus.SUSPENDED) },
                        modifier = Modifier.testTag("admin_suspend_${member.memberId}")
                    ) {
                        Icon(Icons.Filled.PauseCircle, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(16.dp))
                        Text(" Suspend", color = WarningAmber, fontWeight = FontWeight.Bold)
                    }
                    TextButton(
                        onClick = { onSetStatus(MemberAccountStatus.BLOCKED) },
                        modifier = Modifier.testTag("admin_block_${member.memberId}")
                    ) {
                        Icon(Icons.Filled.Block, contentDescription = null, tint = BloodRedPrimary, modifier = Modifier.size(16.dp))
                        Text(" Block", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                    }
                } else {
                    TextButton(
                        onClick = { onSetStatus(MemberAccountStatus.ACTIVE) },
                        modifier = Modifier.testTag("admin_restore_${member.memberId}")
                    ) {
                        Text("Restore Active", color = VerifiedEmerald, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberMetaChip(text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, HairlineOutline)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = InkCharcoal,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
