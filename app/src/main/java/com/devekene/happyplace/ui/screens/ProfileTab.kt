package com.devekene.happyplace.ui.screens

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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.devekene.happyplace.data.local.ProfileVisibility
import com.devekene.happyplace.data.local.UserProfileEntity
import com.devekene.happyplace.ui.components.SanctuaryOutlinedButton
import com.devekene.happyplace.ui.components.SanctuaryPrimaryButton
import com.devekene.happyplace.ui.components.SecurityBadgeChip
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
    "Trust Protocols",
    "Boundary Negotiation",
    "Peer Check-ins",
    "Sensory Play",
    "Praise & Devotion"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileTab(
    gateState: AppGateState,
    userProfile: UserProfileEntity?,
    memoryCount: Int,
    onUpdateVisibility: (ProfileVisibility) -> Unit,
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

    val currentVisibility = ProfileVisibility.entries.firstOrNull {
        it.name == userProfile?.visibilityMode
    } ?: ProfileVisibility.PRIVATE

    val isProfileIncomplete = userProfile != null &&
        (userProfile.city.isBlank() || userProfile.bio.isBlank())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("profile_tab"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Private Profile",
                    style = MaterialTheme.typography.headlineLarge,
                    color = InkCharcoal
                )

                // Complete Your Profile Nudge for Newly Signed-Up Users
                if (isProfileIncomplete) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = BloodRedContainer),
                        border = BorderStroke(1.dp, BloodRedPrimary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_complete_banner")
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
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = null,
                                    tint = BloodRedPrimary
                                )
                                Text(
                                    text = "Complete Your Sanctuary Profile",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BloodRedPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Add your display alias, handle, neighborhood, dynamic focus, wants & kinks, and hard limits for your Master.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkCharcoal
                            )
                            SanctuaryPrimaryButton(
                                text = "Update Profile Details",
                                icon = Icons.Filled.Edit,
                                testTag = "profile_complete_banner_button",
                                onClick = { showEditDialog = true }
                            )
                        }
                    }
                }

                // Identity Header Card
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
                                    text = userProfile?.displayName?.ifBlank { "New Submissive" } ?: "New Submissive",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = InkCharcoal,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${userProfile?.handle ?: "@member"} • ${userProfile?.city?.ifBlank { "Location not set" } ?: "Location not set"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BloodRedPrimary
                                )
                                if (!userProfile?.email.isNullOrBlank()) {
                                    Text(
                                        text = userProfile?.email.orEmpty(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkMuted
                                    )
                                }
                                Text(
                                    text = userProfile?.roleFocus?.ifBlank { "Devoted Submissive" } ?: "Devoted Submissive",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkCharcoal,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (gateState.agreementSigned) {
                                SecurityBadgeChip(
                                    label = "18+ BDSM Agreement Signed",
                                    icon = Icons.Filled.VerifiedUser,
                                    tint = VerifiedEmerald,
                                    containerColor = VerifiedEmeraldContainer
                                )
                            }
                            if (gateState.biometricEnrolled || userProfile?.biometricLocked == true) {
                                SecurityBadgeChip(
                                    label = "Biometric Quick-Unlock",
                                    icon = Icons.Filled.Fingerprint,
                                    tint = BloodRedPrimary,
                                    containerColor = BloodRedContainer
                                )
                            }
                            SecurityBadgeChip(
                                label = "$memoryCount Tagged Memories",
                                icon = Icons.Filled.Shield,
                                tint = InkCharcoal,
                                containerColor = SoftBlushElevated
                            )
                        }

                        Text(
                            text = userProfile?.bio?.ifBlank {
                                "No personal reflection added yet. Tap Update Profile to personalize your alias, dynamic focus, kinks, and boundaries."
                            } ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (userProfile?.bio.isNullOrBlank()) InkMuted else InkCharcoal
                        )

                        SanctuaryOutlinedButton(
                            text = "Update Profile, Kinks & Preferences",
                            icon = Icons.Filled.Edit,
                            testTag = "profile_edit_button",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { showEditDialog = true }
                        )
                    }
                }

                // Interests & Boundaries Card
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
                            text = "Wants, Desires & Kink Preferences",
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
                                text = "No preferences selected yet. Tap Update Profile to add your wants & kinks.",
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
                            text = "Hard Limits, Boundaries & Aftercare Pact",
                            style = MaterialTheme.typography.titleMedium,
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = userProfile?.boundariesNote?.ifBlank {
                                "Hard limits respected at all times. Explicit check-ins before every session."
                            } ?: "Respect explicit boundaries at all times.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted
                        )
                    }
                }

                // Private Profile Visibility Settings (Never exposed to other submissives)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                    border = BorderStroke(1.dp, HairlineOutline)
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
                                imageVector = if (currentVisibility == ProfileVisibility.PRIVATE) Icons.Filled.Lock else Icons.Filled.Visibility,
                                contentDescription = null,
                                tint = BloodRedPrimary
                            )
                            Text(
                                text = "Master & Anonymous Progress Privacy",
                                style = MaterialTheme.typography.titleMedium,
                                color = BloodRedPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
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
            if (isEmpty()) addAll(listOf("Aftercare", "Trust Protocols"))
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
                text = "Update Private Profile",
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
                    value = handle,
                    onValueChange = { handle = it.replace(" ", "").lowercase() },
                    label = { Text("Community Handle") },
                    placeholder = { Text("@velvet_rose") },
                    singleLine = true,
                    colors = textFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_edit_handle_input")
                )

                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Display Alias") },
                    placeholder = { Text("Aria V.") },
                    singleLine = true,
                    colors = textFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_edit_name_input")
                )

                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("Neighborhood / City") },
                    placeholder = { Text("Downtown District") },
                    singleLine = true,
                    colors = textFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_edit_city_input")
                )

                HorizontalDivider(color = HairlineOutline)

                Text(
                    text = "Dynamic Focus & Role",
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
                    text = "Wants, Desires & Kinks",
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
                    label = { Text("Additional Kinks / Interests (comma separated)") },
                    placeholder = { Text("Protocol, Journaling") },
                    singleLine = true,
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = HairlineOutline)

                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Bio / Personal Reflection") },
                    placeholder = { Text("Share your growth focus with your Master...") },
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
                    label = { Text("Hard Limits, Boundaries & Aftercare Note") },
                    minLines = 2,
                    maxLines = 4,
                    colors = textFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_edit_boundaries_input")
                )

                HorizontalDivider(color = HairlineOutline)

                Text(
                    text = "Profile Privacy Setting",
                    style = MaterialTheme.typography.titleSmall,
                    color = BloodRedPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                ProfileVisibility.entries.forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedVisibility = mode }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedVisibility == mode,
                            onClick = { selectedVisibility = mode },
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(
                            text = "Biometric Quick-Unlock",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkCharcoal
                        )
                        Text(
                            text = "Allow fingerprint/face unlock on Login.",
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
                Text("Save Profile", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = InkMuted)
            }
        }
    )
}
