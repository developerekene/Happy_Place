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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.LocationOn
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
import androidx.compose.ui.text.font.FontWeight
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

@Composable
fun SettingsTab(
    gateState: AppGateState,
    onUpdatePrivacySettings: (
        privateMode: Boolean?,
        screenshotProtection: Boolean?,
        hideDistance: Boolean?,
        locationConsent: Boolean?
    ) -> Unit,
    onLockSanctuary: () -> Unit
) {
    val context = LocalContext.current
    val dateFormatter = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }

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

                // Privacy & Discretion Card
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

                // Location Permission Card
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

                // Signed Agreement Summary Card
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

                // Account Sign Out Card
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
