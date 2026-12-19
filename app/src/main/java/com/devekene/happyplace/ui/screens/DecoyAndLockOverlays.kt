package com.devekene.happyplace.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devekene.happyplace.data.local.SafewordLevel
import com.devekene.happyplace.ui.components.SanctuaryOutlinedButton
import com.devekene.happyplace.ui.theme.BloodRedPrimary
import com.devekene.happyplace.ui.theme.HairlineOutline
import com.devekene.happyplace.ui.theme.InkCharcoal
import com.devekene.happyplace.ui.theme.InkMuted
import com.devekene.happyplace.ui.theme.PureWhite
import com.devekene.happyplace.ui.theme.SoftBlushSurface
import com.devekene.happyplace.ui.theme.VerifiedEmerald
import com.devekene.happyplace.ui.theme.WarningAmber

/**
 * Reusable Green / Yellow / Red one-tap safeword bar for Master Chat and Play Studio.
 */
@Composable
fun SafewordControlBar(
    currentLevel: SafewordLevel,
    onSelectLevel: (SafewordLevel) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, HairlineOutline),
        modifier = modifier
            .fillMaxWidth()
            .testTag("safeword_control_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Safeword:",
                style = MaterialTheme.typography.labelMedium,
                color = InkMuted,
                fontWeight = FontWeight.SemiBold
            )
            SafewordLevel.entries.forEach { level ->
                val isSelected = currentLevel == level
                val activeColor = when (level) {
                    SafewordLevel.GREEN -> VerifiedEmerald
                    SafewordLevel.YELLOW -> WarningAmber
                    SafewordLevel.RED -> BloodRedPrimary
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) activeColor else SoftBlushSurface,
                    border = BorderStroke(1.dp, if (isSelected) activeColor else HairlineOutline),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelectLevel(level) }
                        .testTag("safeword_btn_${level.name.lowercase()}")
                ) {
                    Text(
                        text = level.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) PureWhite else InkCharcoal,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                }
            }
        }
    }
}

/**
 * Innocent "Daily Notes" decoy screen triggered instantaneously by Quick-Hide.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DecoyNotesOverlay(
    coverTitle: String,
    onExitDecoy: () -> Unit
) {
    var noteBody by remember {
        mutableStateOf(
            "• Pick up oat milk, coffee beans, and fresh spinach\n" +
                "• Call dentist to confirm Thursday 2:00 PM\n" +
                "• Water indoor plants & clean desk\n" +
                "• Finish reading chapter 6 tonight"
        )
    }

    Scaffold(
        containerColor = Color(0xFFFAFAFA),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NoteAlt,
                            contentDescription = null,
                            tint = Color(0xFF455A64)
                        )
                        Text(
                            text = coverTitle.ifBlank { "Daily Notes" },
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFF263238),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onExitDecoy,
                        modifier = Modifier.testTag("decoy_exit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LockOpen,
                            contentDescription = "Return to app",
                            tint = Color(0xFF90A4AE)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .testTag("decoy_notes_overlay"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Today's Errands & Reminders",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF37474F),
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = noteBody,
                onValueChange = { noteBody = it },
                minLines = 8,
                modifier = Modifier.fillMaxWidth()
            )
            HorizontalDivider(color = HairlineOutline)
            Text(
                text = "Last edited just now • Saved on device",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF78909C)
            )
        }
    }
}

/**
 * 4-digit Privacy PIN lock screen with optional biometric unlock fallback.
 */
@Composable
fun PinUnlockOverlay(
    pinError: String?,
    biometricAvailable: Boolean,
    onSubmitPin: (String) -> Unit,
    onUseBiometric: () -> Unit
) {
    var entered by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
            .testTag("pin_unlock_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = SoftBlushSurface,
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Locked",
                        tint = BloodRedPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Text(
                text = "Enter Privacy PIN",
                style = MaterialTheme.typography.headlineSmall,
                color = InkCharcoal,
                fontWeight = FontWeight.Bold
            )

            // 4 PIN Dots
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                repeat(4) { idx ->
                    val filled = idx < entered.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(
                                color = if (filled) BloodRedPrimary else HairlineOutline,
                                shape = CircleShape
                            )
                    )
                }
            }

            if (!pinError.isNullOrBlank()) {
                Text(
                    text = pinError,
                    style = MaterialTheme.typography.bodySmall,
                    color = BloodRedPrimary,
                    textAlign = TextAlign.Center
                )
            }

            // Keypad 1-9, 0, backspace
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("", "0", "DEL")
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        row.forEach { key ->
                            if (key.isEmpty()) {
                                Spacer(modifier = Modifier.size(68.dp))
                            } else {
                                Card(
                                    shape = CircleShape,
                                    colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                                    border = BorderStroke(1.dp, HairlineOutline),
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clickable {
                                            if (key == "DEL") {
                                                if (entered.isNotEmpty()) entered = entered.dropLast(1)
                                            } else if (entered.length < 4) {
                                                val next = entered + key
                                                entered = next
                                                if (next.length == 4) {
                                                    onSubmitPin(next)
                                                    entered = ""
                                                }
                                            }
                                        }
                                        .testTag("pin_key_$key")
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (key == "DEL") {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                                contentDescription = "Delete digit",
                                                tint = InkCharcoal
                                            )
                                        } else {
                                            Text(
                                                text = key,
                                                style = MaterialTheme.typography.titleLarge,
                                                color = InkCharcoal,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (biometricAvailable) {
                Spacer(modifier = Modifier.height(4.dp))
                SanctuaryOutlinedButton(
                    text = "Unlock with Biometrics",
                    icon = Icons.Filled.Fingerprint,
                    testTag = "pin_biometric_button",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onUseBiometric
                )
            }
        }
    }
}
