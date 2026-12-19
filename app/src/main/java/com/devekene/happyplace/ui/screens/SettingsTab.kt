package com.devekene.happyplace.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.devekene.happyplace.data.local.AppGateState
import com.devekene.happyplace.ui.components.SanctuaryOutlinedButton
import com.devekene.happyplace.ui.components.SanctuaryPrimaryButton
import com.devekene.happyplace.ui.theme.BloodRedPrimary
import com.devekene.happyplace.ui.theme.HairlineOutline
import com.devekene.happyplace.ui.theme.InkCharcoal
import com.devekene.happyplace.ui.theme.InkMuted
import com.devekene.happyplace.ui.theme.PureWhite
import com.devekene.happyplace.ui.theme.SoftBlushSurface
import com.devekene.happyplace.ui.theme.VerifiedEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsTab(
    gateState: AppGateState,
    onUpdatePrivacySettings: (
        privateMode: Boolean?,
        screenshotProtection: Boolean?,
        hideDistance: Boolean?,
        locationConsent: Boolean?
    ) -> Unit,
    onUpdateDiscreetMode: (enabled: Boolean, coverTitle: String?) -> Unit,
    onToggleLauncherIconDisguise: (Boolean) -> Unit,
    onSetShakeToHide: (Boolean) -> Unit,
    onSetHaptics: (Boolean) -> Unit,
    onTriggerQuickHide: () -> Unit,
    onUpdateAutoLockMinutes: (Int) -> Unit,
    onSetPrivacyPin: (String?) -> Unit,
    onLockWithPinNow: () -> Unit,
    onLockSanctuary: () -> Unit
) {
    val context = LocalContext.current
    val dateFormatter = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }

    var showPinDialog by remember { mutableStateOf(false) }

    var locationPermissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        locationPermissionGranted = granted
        onUpdatePrivacySettings(null, null, null, granted)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .testTag("settings_tab"),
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
                    text = "Settings",
                    style = MaterialTheme.typography.headlineLarge,
                    color = InkCharcoal,
                    fontWeight = FontWeight.Bold
                )

                // 1. Discreet Cover & Quick-Hide Decoy Screen Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                    border = BorderStroke(1.dp, HairlineOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.VisibilityOff, contentDescription = null, tint = BloodRedPrimary)
                            Text(
                                text = "Discreet Cover & Quick-Hide",
                                style = MaterialTheme.typography.titleMedium,
                                color = BloodRedPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        SettingToggleRow(
                            title = "Discreet Privacy Cover",
                            subtitle = "Show an innocent '${gateState.discreetCoverTitle}' cover when switching apps",
                            checked = gateState.discreetModeEnabled,
                            onCheckedChange = { onUpdateDiscreetMode(it, gateState.discreetCoverTitle) },
                            tag = "settings_discreet_mode_switch"
                        )

                        Text(
                            text = "Choose decoy screen title:",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkMuted
                        )
                        val coverOptions = listOf("Daily Notes", "Wellness Log", "Grocery List")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            coverOptions.forEach { title ->
                                FilterChip(
                                    selected = gateState.discreetCoverTitle == title,
                                    onClick = { onUpdateDiscreetMode(true, title) },
                                    label = { Text(title) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BloodRedPrimary,
                                        selectedLabelColor = PureWhite
                                    )
                                )
                            }
                        }

                        SettingToggleRow(
                            title = "Disguise Home-Screen App Icon",
                            subtitle = "Switch your launcher icon and name to 'Daily Notes'",
                            checked = gateState.launcherDisguised,
                            onCheckedChange = onToggleLauncherIconDisguise,
                            tag = "settings_launcher_disguise_switch"
                        )

                        SettingToggleRow(
                            title = "Shake or Flip Phone to Hide",
                            subtitle = "Shake or place phone face-down to jump straight to '${gateState.discreetCoverTitle}'",
                            checked = gateState.shakeToHideEnabled,
                            onCheckedChange = onSetShakeToHide,
                            tag = "settings_shake_hide_switch"
                        )

                        SettingToggleRow(
                            title = "Sensual Timer & Breathing Haptics",
                            subtitle = "Subtle vibration cues during tease timers and guided aftercare",
                            checked = gateState.hapticsEnabled,
                            onCheckedChange = onSetHaptics,
                            tag = "settings_haptics_switch"
                        )

                        SanctuaryOutlinedButton(
                            text = "Test Quick-Hide Decoy Screen",
                            icon = Icons.Filled.VisibilityOff,
                            testTag = "settings_test_decoy_button",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onTriggerQuickHide
                        )
                    }
                }

                // 2. Auto-Lock Timer & 4-Digit Privacy PIN Fallback Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                    border = BorderStroke(1.dp, HairlineOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Timer, contentDescription = null, tint = BloodRedPrimary)
                            Text(
                                text = "Auto-Lock & Privacy PIN",
                                style = MaterialTheme.typography.titleMedium,
                                color = BloodRedPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Text(
                            text = "Lock automatically after leaving the app:",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )

                        val timerOptions = listOf(0 to "Off", 1 to "1 min", 3 to "3 min", 5 to "5 min")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            timerOptions.forEach { (mins, label) ->
                                FilterChip(
                                    selected = gateState.autoLockMinutes == mins,
                                    onClick = { onUpdateAutoLockMinutes(mins) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BloodRedPrimary,
                                        selectedLabelColor = PureWhite
                                    ),
                                    modifier = Modifier.testTag("autolock_chip_$mins")
                                )
                            }
                        }

                        Text(
                            text = if (gateState.pinEnabled) {
                                "4-digit Privacy PIN is active as a quick backup to biometrics."
                            } else {
                                "Set a 4-digit Privacy PIN to lock your sanctuary when you step away."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (gateState.pinEnabled) VerifiedEmerald else InkMuted
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SanctuaryOutlinedButton(
                                text = if (gateState.pinEnabled) "Change PIN" else "Set 4-Digit PIN",
                                icon = Icons.Filled.Pin,
                                testTag = "settings_set_pin_button",
                                modifier = Modifier.weight(1f),
                                onClick = { showPinDialog = true }
                            )
                            if (gateState.pinEnabled) {
                                SanctuaryOutlinedButton(
                                    text = "Lock Now",
                                    icon = Icons.Filled.Lock,
                                    testTag = "settings_pin_lock_now_button",
                                    modifier = Modifier.weight(1f),
                                    onClick = onLockWithPinNow
                                )
                            }
                        }
                    }
                }

                // 3. Privacy & Discretion Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                    border = BorderStroke(1.dp, HairlineOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Privacy",
                            style = MaterialTheme.typography.titleMedium,
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.SemiBold
                        )

                        SettingToggleRow(
                            title = "Private Mode",
                            subtitle = "Keep your details visible only to you and Master",
                            checked = gateState.privateModeEnabled,
                            onCheckedChange = { onUpdatePrivacySettings(it, null, null, null) },
                            tag = "settings_private_mode_switch"
                        )

                        SettingToggleRow(
                            title = "Hide Screen When Switching Apps",
                            subtitle = "Cover the app automatically when you leave it",
                            checked = gateState.screenshotProtectionEnabled,
                            onCheckedChange = { onUpdatePrivacySettings(null, it, null, null) },
                            tag = "settings_screenshot_switch"
                        )

                        SettingToggleRow(
                            title = "Hide Distance",
                            subtitle = "Show only your city instead of exact distance",
                            checked = gateState.hideDistanceEnabled,
                            onCheckedChange = { onUpdatePrivacySettings(null, null, it, null) },
                            tag = "settings_hide_distance_switch"
                        )
                    }
                }

                // 4. Location Permission Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                    border = BorderStroke(1.dp, HairlineOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = BloodRedPrimary)
                            Text(
                                text = "Location for Memories",
                                style = MaterialTheme.typography.titleMedium,
                                color = BloodRedPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = if (locationPermissionGranted) {
                                "Location access is turned on for tagging your private memories."
                            } else {
                                "Turn on location if you want to pin places on your memories."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (locationPermissionGranted) VerifiedEmerald else InkMuted
                        )
                        if (!locationPermissionGranted) {
                            SanctuaryOutlinedButton(
                                text = "Allow Location",
                                icon = Icons.Filled.LocationOn,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    locationLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_COARSE_LOCATION,
                                            Manifest.permission.ACCESS_FINE_LOCATION
                                        )
                                    )
                                }
                            )
                        }
                    }
                }

                // 5. Signed Agreement Summary Card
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
                            Icon(Icons.Filled.Gavel, contentDescription = null, tint = BloodRedPrimary)
                            Text(
                                text = "Your Signed Agreement",
                                style = MaterialTheme.typography.titleMedium,
                                color = BloodRedPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = VerifiedEmerald)
                            Text(
                                text = "Signed by ${gateState.agreementInitials.ifBlank { "You" }}" +
                                    if (gateState.agreementSignedAt > 0L) " on ${dateFormatter.format(Date(gateState.agreementSignedAt))}" else "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = VerifiedEmerald
                            )
                        }
                        if (gateState.agreementPdfPath.isNotBlank()) {
                            Text(
                                text = "PDF copy saved to ${gateState.agreementPdfPath}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                        }
                    }
                }

                // 6. Account Sign Out Card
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
                            text = "Account",
                            style = MaterialTheme.typography.titleMedium,
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (gateState.registeredEmail.isNotBlank()) {
                            Text(
                                text = "Signed in as ${gateState.registeredEmail}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkMuted
                            )
                        }
                        SanctuaryPrimaryButton(
                            text = "Sign Out",
                            icon = Icons.AutoMirrored.Filled.Logout,
                            testTag = "settings_lock_now_button",
                            onClick = onLockSanctuary
                        )
                    }
                }
            }
        }
    }

    if (showPinDialog) {
        var newPin by remember { mutableStateOf("") }
        var confirmPin by remember { mutableStateOf("") }
        var pinValidationError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            containerColor = PureWhite,
            title = {
                Text(
                    text = if (gateState.pinEnabled) "Update Privacy PIN" else "Set 4-Digit Privacy PIN",
                    color = BloodRedPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) newPin = it },
                        label = { Text("Enter 4-digit PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmPin,
                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) confirmPin = it },
                        label = { Text("Confirm 4-digit PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pinValidationError != null) {
                        Text(pinValidationError!!, style = MaterialTheme.typography.bodySmall, color = BloodRedPrimary)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        when {
                            newPin.length != 4 -> pinValidationError = "PIN must be 4 digits."
                            newPin != confirmPin -> pinValidationError = "PIN entries do not match."
                            else -> {
                                onSetPrivacyPin(newPin)
                                showPinDialog = false
                            }
                        }
                    }
                ) {
                    Text("Save PIN", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                Row {
                    if (gateState.pinEnabled) {
                        TextButton(
                            onClick = {
                                onSetPrivacyPin(null)
                                showPinDialog = false
                            }
                        ) {
                            Text("Remove PIN", color = InkMuted)
                        }
                    }
                    TextButton(onClick = { showPinDialog = false }) {
                        Text("Cancel", color = InkMuted)
                    }
                }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = InkCharcoal,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureWhite,
                checkedTrackColor = BloodRedPrimary
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}
