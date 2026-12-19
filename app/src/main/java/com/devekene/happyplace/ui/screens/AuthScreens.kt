package com.devekene.happyplace.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.devekene.happyplace.R
import com.devekene.happyplace.data.local.MemberAccountStatus
import com.devekene.happyplace.security.GoogleAuthHelper
import com.devekene.happyplace.ui.components.SanctuaryPrimaryButton
import com.devekene.happyplace.ui.components.VelvetAtmosphericBackground
import com.devekene.happyplace.ui.theme.BloodRedContainer
import com.devekene.happyplace.ui.theme.BloodRedDeep
import com.devekene.happyplace.ui.theme.BloodRedPrimary
import com.devekene.happyplace.ui.theme.CrimsonAlert
import com.devekene.happyplace.ui.theme.CrimsonAlertContainer
import com.devekene.happyplace.ui.theme.HairlineOutline
import com.devekene.happyplace.ui.theme.InkCharcoal
import com.devekene.happyplace.ui.theme.InkMuted
import com.devekene.happyplace.ui.theme.PureWhite
import com.devekene.happyplace.ui.theme.SoftBlushSurface
import com.devekene.happyplace.ui.theme.VerifiedEmerald
import com.devekene.happyplace.ui.theme.VerifiedEmeraldContainer
import com.google.firebase.auth.FirebaseUser

@Composable
fun GoogleAuthScreen(
    infoMessage: String? = null,
    autoSignInEnabled: Boolean = true,
    onSignedIn: (FirebaseUser) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isSigningIn by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var ageConfirmed by remember { mutableStateOf(true) }
    var autoSignInJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

    // Attempt silent auto sign-in for returning Google members (never blocks UI)
    LaunchedEffect(autoSignInEnabled) {
        if (autoSignInEnabled) {
            autoSignInJob = GoogleAuthHelper.attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { user -> onSignedIn(user) },
                onUnauthenticated = { /* Stay on Google Sign-In screen */ },
                scope = scope
            )
        }
    }

    VelvetAtmosphericBackground(
        modifier = Modifier
            .fillMaxSize()
            .testTag("google_auth_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = BloodRedPrimary,
                    border = BorderStroke(1.5.dp, BloodRedDeep.copy(alpha = 0.25f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(88.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_happy_place_emblem),
                        contentDescription = "Happy Place sanctuary emblem",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                    )
                }

                Text(
                    text = stringResource(id = R.string.login_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = InkCharcoal,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = stringResource(id = R.string.login_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted,
                    textAlign = TextAlign.Center
                )

                infoMessage?.let { info ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = VerifiedEmeraldContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = VerifiedEmerald
                            )
                            Text(
                                text = info,
                                style = MaterialTheme.typography.bodyMedium,
                                color = VerifiedEmerald
                            )
                        }
                    }
                }

                errorMessage?.let { err ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CrimsonAlertContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CrimsonAlert,
                            modifier = Modifier
                                .padding(14.dp)
                                .testTag("login_error_text")
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                    border = BorderStroke(1.dp, HairlineOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = BloodRedPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "One-tap Google access for new and returning members. Your private progress, vault, and chats stay synced safely in your sanctuary.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkCharcoal
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { ageConfirmed = !ageConfirmed },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = ageConfirmed,
                                onCheckedChange = { ageConfirmed = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = BloodRedPrimary,
                                    checkmarkColor = PureWhite
                                ),
                                modifier = Modifier.testTag("google_age_confirm_checkbox")
                            )
                            Text(
                                text = "I confirm I am 18+ and consent to adult BDSM content.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkCharcoal
                            )
                        }

                        if (isSigningIn) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    color = BloodRedPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        } else {
                            Button(
                                onClick = {
                                    autoSignInJob?.cancel()
                                    autoSignInJob = null
                                    errorMessage = null
                                    isSigningIn = true
                                    GoogleAuthHelper.onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = { user ->
                                            isSigningIn = false
                                            onSignedIn(user)
                                        },
                                        onAuthError = { msg ->
                                            isSigningIn = false
                                            errorMessage = msg
                                        },
                                        onAuthCancelled = { msg ->
                                            isSigningIn = false
                                            errorMessage = msg
                                        },
                                        scope = scope
                                    )
                                },
                                enabled = ageConfirmed,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BloodRedPrimary,
                                    contentColor = PureWhite,
                                    disabledContainerColor = BloodRedPrimary.copy(alpha = 0.4f),
                                    disabledContentColor = PureWhite.copy(alpha = 0.8f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("google_sign_in_button")
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = PureWhite,
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "G",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = BloodRedPrimary,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.size(12.dp))
                                Text(
                                    text = stringResource(id = R.string.login_google_cta),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = BloodRedContainer),
                    border = BorderStroke(1.dp, BloodRedPrimary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(id = R.string.google_only_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = InkCharcoal,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AccountRestrictedScreen(
    status: MemberAccountStatus,
    email: String,
    onSignOut: () -> Unit
) {
    VelvetAtmosphericBackground(
        modifier = Modifier
            .fillMaxSize()
            .testTag("account_restricted_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = CrimsonAlertContainer,
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Block,
                            contentDescription = "Account restricted",
                            tint = CrimsonAlert,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                Text(
                    text = if (status == MemberAccountStatus.BLOCKED) {
                        "Account Blocked"
                    } else {
                        "Account Temporarily Suspended"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkCharcoal,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (status == MemberAccountStatus.BLOCKED) {
                        "Access for $email has been blocked by Master Super Admin."
                    } else {
                        "Access for $email is currently suspended by Master Super Admin. Please check back later."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                SanctuaryPrimaryButton(
                    text = "Sign Out",
                    icon = Icons.AutoMirrored.Filled.Logout,
                    testTag = "restricted_sign_out_button",
                    onClick = onSignOut
                )
            }
        }
    }
}
