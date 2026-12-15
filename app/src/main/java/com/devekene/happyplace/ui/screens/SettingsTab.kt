package com.devekene.happyplace.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.devekene.happyplace.data.local.AppGateState
import com.devekene.happyplace.ui.components.SanctuaryOutlinedButton
import com.devekene.happyplace.ui.components.SanctuaryPrimaryButton
import com.devekene.happyplace.ui.theme.ChampagneGold
import com.devekene.happyplace.ui.theme.ObsidianPlum
import com.devekene.happyplace.ui.theme.RoseGoldPrimary
import com.devekene.happyplace.ui.theme.VelvetOutline
import com.devekene.happyplace.ui.theme.VelvetSurface
import com.devekene.happyplace.ui.theme.VerifiedEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsTab(
    gateState: AppGateState,
    keyFingerprint: String,
    lastSyncedAction: String,
    onUpdatePrivacySettings: (
        privateMode: Boolean?,
        screenshotProtection: Boolean?,
        hideDistance: Boolean?,
        locationConsent: Boolean?
    ) -> Unit,
    onLockSanctuary: () -> Unit
) {
    val context = LocalContext.current
    val dateFormatter = remember { SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()) }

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
                    text = "Security & Settings",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                // Privacy & Screen Shield Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = VelvetSurface),
                    border = BorderStroke(1.dp, VelvetOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Privacy & Discretion Controls",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold
                        )

                        SettingToggleRow(
                            title = "Private Sanctuary Mode",
                            subtitle = "Hide profile from public regional browsing",
                            checked = gateState.privateModeEnabled,
                            onCheckedChange = { onUpdatePrivacySettings(it, null, null, null) },
                            tag = "settings_private_mode_switch"
                        )

                        SettingToggleRow(
                            title = "App-Switcher Privacy Shield",
                            subtitle = "Obscure sanctuary content automatically when switching apps",
                            checked = gateState.screenshotProtectionEnabled,
                            onCheckedChange = { onUpdatePrivacySettings(null, it, null, null) },
                            tag = "settings_screenshot_switch"
                        )

                        SettingToggleRow(
                            title = "Hide Approximate Distance",
                            subtitle = "Show neighborhood name only instead of kilometer distance",
                            checked = gateState.hideDistanceEnabled,
                            onCheckedChange = { onUpdatePrivacySettings(null, null, it, null) },
                            tag = "settings_hide_distance_switch"
                        )
                    }
                }

                // Location Permission Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = VelvetSurface),
                    border = BorderStroke(1.dp, VelvetOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = ChampagneGold)
                            Text(
                                text = "Location Permission for Memory Tagging",
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold
                            )
                        }
                        Text(
                            text = if (locationPermissionGranted) {
                                "Foreground location permission is active for tagging memories."
                            } else {
                                "Foreground location permission is currently disabled."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (locationPermissionGranted) VerifiedEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!locationPermissionGranted) {
                            SanctuaryOutlinedButton(
                                text = "Grant Foreground Location",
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

                // Hardware Keystore & Biometric Lock Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = VelvetSurface),
                    border = BorderStroke(1.dp, VelvetOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Key, contentDescription = null, tint = ChampagneGold)
                            Text(
                                text = "Biometric Lock & AES-256 Vault",
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold
                            )
                        }
                        Text(
                            text = "Key Fingerprint: $keyFingerprint",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (gateState.biometricEnrolled) {
                                "Login Method: Email/Google + Biometric Quick-Unlock"
                            } else {
                                "Login Method: Email/Password or Google (Redux Store)"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = VerifiedEmerald
                        )
                        Text(
                            text = "Simulated Backend: Redux Store (Room + DataStore) • Sync: $lastSyncedAction",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        SanctuaryPrimaryButton(
                            text = "Sign Out to Login Screen",
                            icon = Icons.Filled.Lock,
                            testTag = "settings_lock_now_button",
                            onClick = onLockSanctuary
                        )
                    }
                }

                // One-time Compliance Receipts (Agreement completed once)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = VelvetSurface),
                    border = BorderStroke(1.dp, VelvetOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Gavel, contentDescription = null, tint = ChampagneGold)
                            Text(
                                text = "Signed Disclosure Agreement",
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold
                            )
                        }
                        Text(
                            text = "Agreement Initials: ${gateState.agreementInitials.ifBlank { "Signed" }}\n" +
                                "Signed At: ${if (gateState.agreementSignedAt > 0L) dateFormatter.format(Date(gateState.agreementSignedAt)) else "Verified"}\n" +
                                "Signature Digest: ${gateState.agreementSignatureHash.take(24)}…" +
                                if (gateState.agreementPdfPath.isNotBlank()) "\nPDF Copy: ${gateState.agreementPdfPath}" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Policy, contentDescription = null, tint = VerifiedEmerald)
                            Text(
                                text = "18+ Disclosure Agreement & Terms Verified",
                                style = MaterialTheme.typography.bodyMedium,
                                color = VerifiedEmerald
                            )
                        }
                    }
                }
            }
        }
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
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianPlum,
                checkedTrackColor = RoseGoldPrimary
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}
