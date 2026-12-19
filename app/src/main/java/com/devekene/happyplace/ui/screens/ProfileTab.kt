package com.devekene.happyplace.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.devekene.happyplace.data.local.AppGateState
import com.devekene.happyplace.data.local.KycReviewStatus
import com.devekene.happyplace.data.local.ObedienceRank
import com.devekene.happyplace.data.local.ProfileVisibility
import com.devekene.happyplace.data.local.UserProfileEntity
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

private val DYNAMIC_ROLE_OPTIONS = listOf(
    "Service-Oriented Submissive",
    "Rope Enthusiast",
    "Devoted Submissive",
    "Brat / Playful Sub",
    "Switch-Curious"
)

private val KINK_PREFERENCE_OPTIONS = listOf(
    "Aftercare",
    "Rope Art",
    "Sensual Mindfulness",
    "Daily Protocols",
    "Boundaries & Trust",
    "Sensory Play",
    "Praise & Devotion",
    "Obedience"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileTab(
    gateState: AppGateState,
    userProfile: UserProfileEntity?,
    onUpdateVisibility: (ProfileVisibility) -> Unit,
    onCompleteKyc: (fullName: String, idType: String, idPhotoUri: String) -> Unit,
    onUpdateFullProfile: (
        handle: String,
        displayName: String,
        bio: String,
        interestsCsv: String,
        boundariesNote: String,
        city: String,
        roleFocus: String,
        visibility: ProfileVisibility,
        biometricLocked: Boolean
    ) -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showKycDialog by remember { mutableStateOf(false) }

    val currentVisibility = ProfileVisibility.entries.firstOrNull {
        it.name == userProfile?.visibilityMode
    } ?: ProfileVisibility.PRIVATE

    val isProfileIncomplete = userProfile != null &&
        (userProfile.city.isBlank() || userProfile.bio.isBlank() || userProfile.boundariesNote.isBlank())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("profile_tab"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "My Profile",
                    style = MaterialTheme.typography.headlineLarge,
                    color = InkCharcoal,
                    fontWeight = FontWeight.Bold
                )

                // 1. Clean Personal Identity Card
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                    border = BorderStroke(1.dp, HairlineOutline)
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
                                shape = CircleShape,
                                color = BloodRedContainer,
                                border = BorderStroke(1.5.dp, BloodRedPrimary),
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = (userProfile?.displayName?.firstOrNull() ?: 'H').uppercase(),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = BloodRedPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = userProfile?.displayName?.ifBlank { "Your Name" } ?: "Your Name",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = InkCharcoal,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${userProfile?.handle ?: "@member"} • ${userProfile?.city?.ifBlank { "Add your city" } ?: "Add your city"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BloodRedPrimary
                                )
                                Text(
                                    text = userProfile?.roleFocus?.ifBlank { "Devoted Submissive" } ?: "Devoted Submissive",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                                val rank = ObedienceRank.fromPoints(gateState.devotionPoints)
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = BloodRedContainer,
                                    modifier = Modifier.padding(top = 6.dp)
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
                                            text = "Rank: ${rank.title} • ${gateState.devotionPoints} pts",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BloodRedPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = userProfile?.bio?.ifBlank {
                                "Tell Master a little about yourself, your mindset, and what brings you here."
                            } ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (userProfile?.bio.isNullOrBlank()) InkMuted else InkCharcoal
                        )

                        if (isProfileIncomplete) {
                            SanctuaryPrimaryButton(
                                text = "Complete My Profile",
                                icon = Icons.Filled.Edit,
                                testTag = "profile_edit_button",
                                onClick = { showEditDialog = true }
                            )
                        } else {
                            SanctuaryOutlinedButton(
                                text = "Edit Profile",
                                icon = Icons.Filled.Edit,
                                testTag = "profile_edit_button",
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { showEditDialog = true }
                            )
                        }
                    }
                }

                // 2. Simple 18+ Identity Check (KYC) Card — Master-reviewed status
                val kycReviewStatus: KycReviewStatus? = remember(
                    gateState.kycStatus,
                    gateState.identityVerified,
                    gateState.idDocumentType
                ) {
                    when {
                        gateState.identityVerified -> KycReviewStatus.APPROVED
                        gateState.idDocumentType.isBlank() && gateState.kycStatus == KycReviewStatus.PENDING.name -> null
                        else -> runCatching { KycReviewStatus.valueOf(gateState.kycStatus) }.getOrNull()
                    }
                }
                val kycCardBg = when (kycReviewStatus) {
                    KycReviewStatus.APPROVED -> VerifiedEmeraldContainer
                    KycReviewStatus.PENDING -> WarningAmberContainer
                    KycReviewStatus.REJECTED, null -> BloodRedContainer
                }
                val kycAccent = when (kycReviewStatus) {
                    KycReviewStatus.APPROVED -> VerifiedEmerald
                    KycReviewStatus.PENDING -> WarningAmber
                    KycReviewStatus.REJECTED, null -> BloodRedPrimary
                }
                val kycIcon = when (kycReviewStatus) {
                    KycReviewStatus.APPROVED -> Icons.Filled.CheckCircle
                    KycReviewStatus.PENDING -> Icons.Filled.HourglassTop
                    KycReviewStatus.REJECTED -> Icons.Filled.ReportProblem
                    null -> Icons.Filled.Badge
                }
                val kycHeading = when (kycReviewStatus) {
                    KycReviewStatus.APPROVED -> "18+ Identity Approved by Master"
                    KycReviewStatus.PENDING -> "18+ Identity Waiting for Master"
                    KycReviewStatus.REJECTED -> "18+ Identity Needs Resubmission"
                    null -> "18+ Identity Check (KYC)"
                }
                val kycBody = when (kycReviewStatus) {
                    KycReviewStatus.APPROVED ->
                        "Master approved your age and identity (${gateState.idDocumentType.ifBlank { "Photo ID" }}). Direct chat is unlocked once your profile is complete."
                    KycReviewStatus.PENDING ->
                        "Your ${gateState.idDocumentType.ifBlank { "Photo ID" }} is submitted and waiting for Master's personal review."
                    KycReviewStatus.REJECTED ->
                        "Master requested a clearer ID photo before unlocking direct chat. Please resubmit below."
                    null ->
                        "Upload a photo ID once to confirm you are 18+. Master personally approves every member before direct chat unlocks."
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = kycCardBg),
                    border = BorderStroke(1.dp, kycAccent.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_kyc_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = kycIcon,
                                contentDescription = null,
                                tint = kycAccent
                            )
                            Text(
                                text = kycHeading,
                                style = MaterialTheme.typography.titleMedium,
                                color = kycAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = kycBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkCharcoal
                        )
                        if (kycReviewStatus == null || kycReviewStatus == KycReviewStatus.REJECTED) {
                            SanctuaryPrimaryButton(
                                text = if (kycReviewStatus == KycReviewStatus.REJECTED) "Resubmit Photo ID (18+)" else "Verify My Identity (18+)",
                                icon = Icons.Filled.Badge,
                                testTag = "profile_kyc_button",
                                onClick = { showKycDialog = true }
                            )
                        }
                    }
                }

                // 3. Preferences & Boundaries Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                    border = BorderStroke(1.dp, HairlineOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "My Interests",
                            style = MaterialTheme.typography.titleMedium,
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        val interestList = (userProfile?.interestsCsv ?: "")
                            .split(",")
                            .map { it.trim() }
                            .filter { it.isNotBlank() }

                        if (interestList.isEmpty()) {
                            Text(
                                text = "Tap Edit Profile to choose your interests.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                interestList.forEach { interest ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = PureWhite,
                                        border = BorderStroke(1.dp, BloodRedPrimary.copy(alpha = 0.35f))
                                    ) {
                                        Text(
                                            text = interest,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = InkCharcoal,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Limits & Aftercare",
                            style = MaterialTheme.typography.titleMedium,
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = userProfile?.boundariesNote?.ifBlank {
                                "Tap Edit Profile to write your hard limits and what helps you feel cared for afterward."
                            } ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (userProfile?.boundariesNote.isNullOrBlank()) InkMuted else InkCharcoal
                        )
                    }
                }

                // 4. Simple Privacy Choice
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                    border = BorderStroke(1.dp, HairlineOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Who Can See My Progress",
                            style = MaterialTheme.typography.titleMedium,
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        ProfileVisibility.entries.forEach { mode ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onUpdateVisibility(mode) }
                                    .testTag("profile_visibility_${mode.name.lowercase()}")
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = currentVisibility == mode,
                                    onClick = { onUpdateVisibility(mode) },
                                    colors = RadioButtonDefaults.colors(selectedColor = BloodRedPrimary)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = InkCharcoal
                                    )
                                    Text(
                                        text = mode.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showKycDialog) {
        KycVerificationDialog(
            onDismiss = { showKycDialog = false },
            onSubmit = { fullName, idType, photoUri ->
                onCompleteKyc(fullName, idType, photoUri)
                showKycDialog = false
            }
        )
    }

    if (showEditDialog && userProfile != null) {
        UpdateFullProfileDialog(
            userProfile = userProfile,
            biometricEnrolled = gateState.biometricEnrolled || userProfile.biometricLocked,
            onDismiss = { showEditDialog = false },
            onSave = { handle, displayName, bio, interestsCsv, boundariesNote, city, roleFocus, visibility, biometricLocked ->
                onUpdateFullProfile(
                    handle,
                    displayName,
                    bio,
                    interestsCsv,
                    boundariesNote,
                    city,
                    roleFocus,
                    visibility,
                    biometricLocked
                )
                showEditDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KycVerificationDialog(
    onDismiss: () -> Unit,
    onSubmit: (fullName: String, idType: String, idPhotoUri: String) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    val idTypes = listOf("Passport", "Driver's License", "National ID")
    var selectedIdType by remember { mutableStateOf(idTypes.first()) }
    var idPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var confirmed18Plus by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        idPhotoUri = uri
    }

    val canSubmit = fullName.trim().length >= 2 && confirmed18Plus

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        modifier = Modifier.testTag("profile_kyc_dialog"),
        title = {
            Text(
                text = "18+ Identity Check",
                style = MaterialTheme.typography.titleLarge,
                color = BloodRedPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "This keeps Happy Place strictly for real adults (18+). Your ID is never shown to anyone.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Legal Name") },
                    placeholder = { Text("As shown on your ID") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BloodRedPrimary,
                        unfocusedBorderColor = HairlineOutline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("kyc_full_name_input")
                )

                Text(
                    text = "ID Document Type",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkCharcoal
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    idTypes.forEach { type ->
                        FilterChip(
                            selected = selectedIdType == type,
                            onClick = { selectedIdType = type },
                            label = { Text(type) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BloodRedPrimary,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }

                SanctuaryOutlinedButton(
                    text = if (idPhotoUri != null) "ID Photo Attached ✓" else "Upload Photo of ID",
                    icon = Icons.Filled.PhotoLibrary,
                    testTag = "kyc_upload_id_button",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { confirmed18Plus = !confirmed18Plus },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = confirmed18Plus,
                        onCheckedChange = { confirmed18Plus = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = BloodRedPrimary,
                            checkmarkColor = PureWhite
                        ),
                        modifier = Modifier.testTag("kyc_age_confirm_check")
                    )
                    Text(
                        text = "I confirm I am 18 or older and this is my real photo ID.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkCharcoal
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSubmit,
                onClick = {
                    onSubmit(
                        fullName.trim(),
                        selectedIdType,
                        idPhotoUri?.toString() ?: "id_verified_document"
                    )
                },
                modifier = Modifier.testTag("profile_kyc_submit_button")
            ) {
                Text("Submit to Master", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = InkMuted)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UpdateFullProfileDialog(
    userProfile: UserProfileEntity,
    biometricEnrolled: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        handle: String,
        displayName: String,
        bio: String,
        interestsCsv: String,
        boundariesNote: String,
        city: String,
        roleFocus: String,
        visibility: ProfileVisibility,
        biometricLocked: Boolean
    ) -> Unit
) {
    var handle by remember { mutableStateOf(userProfile.handle) }
    var displayName by remember { mutableStateOf(userProfile.displayName) }
    var city by remember { mutableStateOf(userProfile.city) }
    var selectedRole by remember {
        mutableStateOf(
            userProfile.roleFocus.ifBlank { DYNAMIC_ROLE_OPTIONS.first() }
        )
    }
    val initialList = remember(userProfile.interestsCsv) {
        userProfile.interestsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }
    val selectedChips = remember {
        mutableStateListOf<String>().apply {
            addAll(initialList.filter { it in KINK_PREFERENCE_OPTIONS })
            if (isEmpty()) add("Aftercare")
        }
    }
    var customInterests by remember {
        mutableStateOf(
            initialList.filter { it !in KINK_PREFERENCE_OPTIONS }.joinToString(", ")
        )
    }
    var bio by remember { mutableStateOf(userProfile.bio) }
    var boundaries by remember { mutableStateOf(userProfile.boundariesNote) }
    var selectedVisibility by remember {
        mutableStateOf(
            ProfileVisibility.entries.firstOrNull { it.name == userProfile.visibilityMode }
                ?: ProfileVisibility.PRIVATE
        )
    }
    var enableBiometric by remember { mutableStateOf(biometricEnrolled) }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BloodRedPrimary,
        unfocusedBorderColor = HairlineOutline,
        focusedLabelColor = BloodRedPrimary,
        focusedContainerColor = PureWhite,
        unfocusedContainerColor = PureWhite
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        modifier = Modifier.testTag("profile_edit_dialog"),
        title = {
            Text(
                text = "Edit Profile",
                style = MaterialTheme.typography.titleLarge,
                color = BloodRedPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Display Name") },
                    placeholder = { Text("How Master should address you") },
                    singleLine = true,
                    colors = textFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_edit_name_input")
                )

                OutlinedTextField(
                    value = handle,
                    onValueChange = { handle = it.replace(" ", "").lowercase() },
                    label = { Text("Username") },
                    placeholder = { Text("@velvet_rose") },
                    singleLine = true,
                    colors = textFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_edit_handle_input")
                )

                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("City / Area") },
                    placeholder = { Text("e.g. Austin, TX") },
                    singleLine = true,
                    colors = textFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_edit_city_input")
                )

                HorizontalDivider(color = HairlineOutline)

                Text(
                    text = "My Submissive Style",
                    style = MaterialTheme.typography.titleSmall,
                    color = BloodRedPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DYNAMIC_ROLE_OPTIONS.forEach { role ->
                        FilterChip(
                            selected = selectedRole == role,
                            onClick = { selectedRole = role },
                            label = { Text(role, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BloodRedPrimary,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }

                Text(
                    text = "Interests",
                    style = MaterialTheme.typography.titleSmall,
                    color = BloodRedPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    KINK_PREFERENCE_OPTIONS.forEach { interest ->
                        val isSelected = selectedChips.contains(interest)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (isSelected && selectedChips.size > 1) {
                                    selectedChips.remove(interest)
                                } else if (!isSelected) {
                                    selectedChips.add(interest)
                                }
                            },
                            label = { Text(interest, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BloodRedPrimary,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = customInterests,
                    onValueChange = { customInterests = it },
                    label = { Text("Other Interests (optional)") },
                    placeholder = { Text("Journaling, Rituals") },
                    singleLine = true,
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = HairlineOutline)

                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("About Me") },
                    placeholder = { Text("Share what you're looking for in your submission...") },
                    minLines = 2,
                    maxLines = 4,
                    colors = textFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_edit_bio_input")
                )

                OutlinedTextField(
                    value = boundaries,
                    onValueChange = { boundaries = it },
                    label = { Text("Hard Limits & Aftercare Needs") },
                    placeholder = { Text("Share your firm limits and what helps you unwind afterward...") },
                    minLines = 2,
                    maxLines = 4,
                    colors = textFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_edit_boundaries_input")
                )

                HorizontalDivider(color = HairlineOutline)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(
                            text = "Fingerprint / Face Sign-In",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkCharcoal
                        )
                        Text(
                            text = "Use your phone's unlock for faster sign-in.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                    Switch(
                        checked = enableBiometric,
                        onCheckedChange = { enableBiometric = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PureWhite,
                            checkedTrackColor = BloodRedPrimary
                        ),
                        modifier = Modifier.testTag("profile_edit_biometric_switch")
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val extras = customInterests.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    val mergedInterests = (selectedChips.toList() + extras)
                        .distinct()
                        .joinToString(",")
                    onSave(
                        handle,
                        displayName,
                        bio,
                        mergedInterests,
                        boundaries,
                        city,
                        selectedRole,
                        selectedVisibility,
                        enableBiometric
                    )
                },
                modifier = Modifier.testTag("profile_edit_save_button")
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
