package com.devekene.happyplace.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.devekene.happyplace.R
import com.devekene.happyplace.data.local.AppGateState
import com.devekene.happyplace.data.local.UserProfileEntity
import com.devekene.happyplace.security.BiometricAuthHelper
import com.devekene.happyplace.security.BiometricAvailability
import com.devekene.happyplace.store.AuthUiState
import com.devekene.happyplace.ui.components.SanctuaryOutlinedButton
import com.devekene.happyplace.ui.components.SanctuaryPrimaryButton
import com.devekene.happyplace.ui.components.StepProgressPill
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

@Composable
fun LoginScreen(
    gateState: AppGateState,
    userProfile: UserProfileEntity?,
    authUiState: AuthUiState,
    keyFingerprint: String,
    onLoginSubmit: (emailOrHandle: String, password: String) -> Unit,
    onGoogleAuth: (googleEmail: String, displayName: String) -> Unit,
    onBiometricUnlock: () -> Unit,
    onNavigateToSignUp: () -> Unit,
    onNavigateToForgotPassword: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val availability = remember { BiometricAuthHelper.checkAvailability(context) }

    var emailOrHandle by remember(gateState.registeredEmail) {
        mutableStateOf(gateState.registeredEmail)
    }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var biometricError by remember { mutableStateOf<String?>(null) }
    var showGooglePicker by remember { mutableStateOf(false) }

    val canSubmit = emailOrHandle.trim().isNotEmpty() && password.isNotEmpty() && !authUiState.isSubmitting
    val canShowBiometric = gateState.accountCreated &&
        gateState.biometricEnrolled &&
        (availability == BiometricAvailability.BIOMETRIC_READY ||
            availability == BiometricAvailability.DEVICE_CREDENTIAL_READY)

    VelvetAtmosphericBackground(
        modifier = Modifier
            .fillMaxSize()
            .testTag("login_screen")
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
                    modifier = Modifier.size(84.dp)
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

                if (!gateState.accountCreated) {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = BloodRedContainer),
                        border = BorderStroke(1.dp, BloodRedPrimary.copy(alpha = 0.30f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "First time here?",
                                style = MaterialTheme.typography.titleSmall,
                                color = BloodRedPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Sign up in seconds with Email & Password or Google. All state is saved in the local Redux store.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkCharcoal
                            )
                        }
                    }
                } else if (userProfile != null) {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                        border = BorderStroke(1.dp, HairlineOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Saved Account: ${userProfile.displayName} (${userProfile.handle})",
                                style = MaterialTheme.typography.labelLarge,
                                color = InkCharcoal
                            )
                            Text(
                                text = "Vault Key: ${keyFingerprint.take(19)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted
                            )
                        }
                    }
                }

                authUiState.infoMessage?.let { info ->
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
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = VerifiedEmerald)
                            Text(
                                text = info,
                                style = MaterialTheme.typography.bodyMedium,
                                color = VerifiedEmerald
                            )
                        }
                    }
                }

                val combinedError = authUiState.errorMessage ?: biometricError
                combinedError?.let { err ->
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
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                    border = BorderStroke(1.dp, HairlineOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = emailOrHandle,
                            onValueChange = { emailOrHandle = it },
                            label = { Text("Email or Handle") },
                            placeholder = { Text("alias@domain.com or @handle") },
                            leadingIcon = {
                                Icon(Icons.Filled.Email, contentDescription = null, tint = BloodRedPrimary)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BloodRedPrimary,
                                unfocusedBorderColor = HairlineOutline,
                                focusedLabelColor = BloodRedPrimary,
                                focusedContainerColor = PureWhite,
                                unfocusedContainerColor = PureWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_identifier_input")
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            leadingIcon = {
                                Icon(Icons.Filled.Lock, contentDescription = null, tint = BloodRedPrimary)
                            },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (showPassword) "Hide password" else "Show password",
                                        tint = InkMuted
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BloodRedPrimary,
                                unfocusedBorderColor = HairlineOutline,
                                focusedLabelColor = BloodRedPrimary,
                                focusedContainerColor = PureWhite,
                                unfocusedContainerColor = PureWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_password_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = onNavigateToForgotPassword,
                                modifier = Modifier.testTag("login_forgot_password_link")
                            ) {
                                Text(
                                    text = "Forgot Password?",
                                    color = BloodRedPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        if (authUiState.isSubmitting) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    color = BloodRedPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        } else {
                            SanctuaryPrimaryButton(
                                text = stringResource(id = R.string.login_unlock_cta),
                                enabled = canSubmit,
                                icon = Icons.AutoMirrored.Filled.Login,
                                testTag = "login_submit_button",
                                onClick = {
                                    biometricError = null
                                    onLoginSubmit(emailOrHandle, password)
                                }
                            )

                            OrDividerRow()

                            GoogleAuthButton(
                                label = "Continue with Google",
                                enabled = !authUiState.isSubmitting,
                                testTag = "login_google_button",
                                onClick = { showGooglePicker = true }
                            )
                        }

                        if (canShowBiometric) {
                            SanctuaryOutlinedButton(
                                text = "Unlock with Biometrics",
                                icon = Icons.Filled.Fingerprint,
                                testTag = "login_biometric_button",
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    if (activity != null) {
                                        BiometricAuthHelper.authenticate(
                                            activity = activity,
                                            title = "Unlock Happy Place",
                                            subtitle = "Biometric Sanctuary Access",
                                            description = "Authenticate with your device biometric to sign in.",
                                            allowDeviceCredentialFallback = availability == BiometricAvailability.DEVICE_CREDENTIAL_READY,
                                            onSuccess = {
                                                biometricError = null
                                                onBiometricUnlock()
                                            },
                                            onError = { msg -> biometricError = msg },
                                            onCancelled = { biometricError = "Biometric authentication cancelled." }
                                        )
                                    }
                                }
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Don't have an account?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted
                    )
                    TextButton(
                        onClick = onNavigateToSignUp,
                        modifier = Modifier.testTag("login_signup_link")
                    ) {
                        Text(
                            text = "Sign Up",
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showGooglePicker) {
        GoogleAccountPickerDialog(
            title = "Sign In with Google",
            subtitle = "Choose a Google account to sign in via the simulated backend store.",
            savedEmail = gateState.registeredEmail.takeIf { it.contains("@") },
            onDismiss = { showGooglePicker = false },
            onAccountSelected = { gEmail, gName ->
                showGooglePicker = false
                onGoogleAuth(gEmail, gName)
            }
        )
    }
}

@Composable
fun SignUpScreen(
    authUiState: AuthUiState,
    onEmailSignUp: (email: String, password: String) -> Unit,
    onGoogleAuth: (googleEmail: String, displayName: String) -> Unit,
    onNavigateToLogin: () -> Unit
) {
    BackHandler(onBack = onNavigateToLogin)

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var age18PlusConfirmed by remember { mutableStateOf(false) }
    var showGooglePicker by remember { mutableStateOf(false) }

    val passwordsMatch = password.length >= 6 && password == confirmPassword
    val canSubmitEmail = email.trim().contains("@") &&
        passwordsMatch &&
        age18PlusConfirmed &&
        !authUiState.isSubmitting

    VelvetAtmosphericBackground(
        modifier = Modifier
            .fillMaxSize()
            .testTag("signup_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StepProgressPill(
                        stepText = "Quick Sign Up • 18+ BDSM",
                        icon = Icons.Filled.PersonAdd
                    )
                    TextButton(
                        onClick = onNavigateToLogin,
                        modifier = Modifier.testTag("signup_back_to_login_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Login",
                            tint = BloodRedPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(" Login", color = BloodRedPrimary)
                    }
                }

                Text(
                    text = stringResource(id = R.string.signup_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = InkCharcoal
                )

                Text(
                    text = stringResource(id = R.string.signup_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted
                )

                authUiState.errorMessage?.let { err ->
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
                                .testTag("signup_error_text")
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                    border = BorderStroke(1.dp, HairlineOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address") },
                            placeholder = { Text("you@domain.com") },
                            leadingIcon = {
                                Icon(Icons.Filled.Email, contentDescription = null, tint = BloodRedPrimary)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BloodRedPrimary,
                                unfocusedBorderColor = HairlineOutline,
                                focusedLabelColor = BloodRedPrimary,
                                focusedContainerColor = PureWhite,
                                unfocusedContainerColor = PureWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("signup_email_input")
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password (min 6 characters)") },
                            leadingIcon = {
                                Icon(Icons.Filled.Lock, contentDescription = null, tint = BloodRedPrimary)
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = "Toggle password visibility",
                                        tint = InkMuted
                                    )
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BloodRedPrimary,
                                unfocusedBorderColor = HairlineOutline,
                                focusedLabelColor = BloodRedPrimary,
                                focusedContainerColor = PureWhite,
                                unfocusedContainerColor = PureWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("signup_password_input")
                        )

                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = { Text("Confirm Password") },
                            leadingIcon = {
                                Icon(Icons.Filled.Lock, contentDescription = null, tint = BloodRedPrimary)
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            isError = confirmPassword.isNotEmpty() && password != confirmPassword,
                            supportingText = if (confirmPassword.isNotEmpty() && password != confirmPassword) {
                                { Text("Passwords do not match", color = CrimsonAlert) }
                            } else null,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BloodRedPrimary,
                                unfocusedBorderColor = HairlineOutline,
                                focusedLabelColor = BloodRedPrimary,
                                focusedContainerColor = PureWhite,
                                unfocusedContainerColor = PureWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("signup_confirm_password_input")
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { age18PlusConfirmed = !age18PlusConfirmed },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = age18PlusConfirmed,
                                onCheckedChange = { age18PlusConfirmed = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = BloodRedPrimary,
                                    checkmarkColor = PureWhite
                                ),
                                modifier = Modifier.testTag("signup_age_confirm_check")
                            )
                            Text(
                                text = "I confirm I am 18+ and consent to adult BDSM content.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkCharcoal
                            )
                        }

                        if (authUiState.isSubmitting) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(
                                    color = BloodRedPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        } else {
                            SanctuaryPrimaryButton(
                                text = "Sign Up with Email",
                                enabled = canSubmitEmail,
                                icon = Icons.Filled.PersonAdd,
                                testTag = "signup_submit_button",
                                onClick = { onEmailSignUp(email, password) }
                            )

                            OrDividerRow()

                            GoogleAuthButton(
                                label = "Sign Up with Google",
                                enabled = age18PlusConfirmed && !authUiState.isSubmitting,
                                testTag = "signup_google_button",
                                onClick = { showGooglePicker = true }
                            )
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
                        text = "You can complete your alias, dynamic focus, kinks, boundaries, and privacy settings anytime inside Profile once signed in.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkCharcoal,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Already have an account?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted
                    )
                    TextButton(
                        onClick = onNavigateToLogin,
                        modifier = Modifier.testTag("signup_login_link")
                    ) {
                        Text(
                            text = "Sign In",
                            color = BloodRedPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    if (showGooglePicker) {
        GoogleAccountPickerDialog(
            title = "Sign Up with Google",
            subtitle = "Select a Google account to create your Happy Place account instantly.",
            savedEmail = null,
            onDismiss = { showGooglePicker = false },
            onAccountSelected = { gEmail, gName ->
                showGooglePicker = false
                onGoogleAuth(gEmail, gName)
            }
        )
    }
}

@Composable
private fun OrDividerRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = HairlineOutline)
        Text(
            text = "OR",
            style = MaterialTheme.typography.labelMedium,
            color = InkMuted,
            fontWeight = FontWeight.SemiBold
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = HairlineOutline)
    }
}

@Composable
private fun GoogleAuthButton(
    label: String,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = 1.2.dp,
            color = if (enabled) HairlineOutline else HairlineOutline.copy(alpha = 0.5f)
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = PureWhite,
            contentColor = InkCharcoal,
            disabledContainerColor = PureWhite.copy(alpha = 0.6f),
            disabledContentColor = InkMuted
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag(testTag)
    ) {
        Surface(
            shape = CircleShape,
            color = BloodRedContainer,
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
        Spacer(modifier = Modifier.size(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun GoogleAccountPickerDialog(
    title: String,
    subtitle: String,
    savedEmail: String?,
    onDismiss: () -> Unit,
    onAccountSelected: (email: String, displayName: String) -> Unit
) {
    var customEmail by remember { mutableStateOf("") }
    var customName by remember { mutableStateOf("") }

    val presetAccounts = remember(savedEmail) {
        buildList {
            if (!savedEmail.isNullOrBlank()) {
                val inferred = savedEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
                add(savedEmail to "$inferred (Saved)")
            }
            add("aria.devoted@gmail.com" to "Aria V.")
            add("submissive.sanctuary@gmail.com" to "Morgan L.")
        }.distinctBy { it.first.lowercase() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = BloodRedPrimary,
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "G",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = InkCharcoal
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )

                presetAccounts.forEachIndexed { idx, (acctEmail, acctName) ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                        border = BorderStroke(1.dp, HairlineOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onAccountSelected(acctEmail, acctName.removeSuffix(" (Saved)"))
                            }
                            .testTag("google_account_option_$idx")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccountCircle,
                                contentDescription = null,
                                tint = BloodRedPrimary,
                                modifier = Modifier.size(34.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = acctName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkCharcoal,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = acctEmail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = HairlineOutline)

                Text(
                    text = "Or use another Google email",
                    style = MaterialTheme.typography.labelLarge,
                    color = BloodRedPrimary
                )

                OutlinedTextField(
                    value = customEmail,
                    onValueChange = { customEmail = it },
                    label = { Text("Google Email") },
                    placeholder = { Text("name@gmail.com") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BloodRedPrimary,
                        unfocusedBorderColor = HairlineOutline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("google_custom_email_input")
                )

                OutlinedTextField(
                    value = customName,
                    onValueChange = { customName = it },
                    label = { Text("Display Name (optional)") },
                    placeholder = { Text("Your Alias") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BloodRedPrimary,
                        unfocusedBorderColor = HairlineOutline
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = customEmail.trim().contains("@"),
                onClick = {
                    val trimmed = customEmail.trim()
                    val name = customName.trim().ifBlank {
                        trimmed.substringBefore("@").replaceFirstChar { it.uppercase() }
                    }
                    onAccountSelected(trimmed, name)
                },
                modifier = Modifier.testTag("google_custom_confirm_button")
            ) {
                Text("Use Email", color = BloodRedPrimary, fontWeight = FontWeight.Bold)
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
fun ForgotPasswordScreen(
    authUiState: AuthUiState,
    onRequestResetCode: (emailOrHandle: String) -> Unit,
    onCompletePasswordReset: (enteredCode: String, newPassword: String) -> Unit,
    onNavigateToLogin: () -> Unit
) {
    BackHandler(onBack = onNavigateToLogin)

    var emailOrHandle by remember { mutableStateOf("") }
    var resetCode by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    val codeSent = authUiState.pendingResetEmail != null
    val canReset = codeSent &&
        resetCode.trim().length == 6 &&
        newPassword.length >= 6 &&
        newPassword == confirmNewPassword &&
        !authUiState.isSubmitting

    VelvetAtmosphericBackground(
        modifier = Modifier
            .fillMaxSize()
            .testTag("forgot_password_screen")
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
                StepProgressPill(
                    stepText = "Account Recovery",
                    icon = Icons.Filled.LockReset
                )

                Text(
                    text = "Reset Your Password",
                    style = MaterialTheme.typography.headlineLarge,
                    color = InkCharcoal,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (!codeSent) {
                        "Enter the email or handle linked to your Happy Place account to receive a simulated 6-digit recovery code."
                    } else {
                        "Enter the 6-digit verification code and choose a new password for ${authUiState.pendingResetEmail}."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted,
                    textAlign = TextAlign.Center
                )

                authUiState.infoMessage?.let { info ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = VerifiedEmeraldContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = info,
                            style = MaterialTheme.typography.bodyMedium,
                            color = VerifiedEmerald,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .padding(14.dp)
                                .testTag("forgot_info_text")
                        )
                    }
                }

                authUiState.errorMessage?.let { err ->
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
                                .testTag("forgot_error_text")
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftBlushSurface),
                    border = BorderStroke(1.dp, HairlineOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (!codeSent) {
                            OutlinedTextField(
                                value = emailOrHandle,
                                onValueChange = { emailOrHandle = it },
                                label = { Text("Registered Email or Handle") },
                                placeholder = { Text("alias@domain.com or @handle") },
                                leadingIcon = {
                                    Icon(Icons.Filled.Email, contentDescription = null, tint = BloodRedPrimary)
                                },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BloodRedPrimary,
                                    unfocusedBorderColor = HairlineOutline,
                                    focusedContainerColor = PureWhite,
                                    unfocusedContainerColor = PureWhite
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("forgot_identifier_input")
                            )

                            SanctuaryPrimaryButton(
                                text = "Send Reset Code",
                                enabled = emailOrHandle.trim().isNotEmpty() && !authUiState.isSubmitting,
                                icon = Icons.Filled.LockReset,
                                testTag = "forgot_send_code_button",
                                onClick = { onRequestResetCode(emailOrHandle) }
                            )
                        } else {
                            OutlinedTextField(
                                value = resetCode,
                                onValueChange = { if (it.length <= 6) resetCode = it.filter { c -> c.isDigit() } },
                                label = { Text("6-Digit Verification Code") },
                                placeholder = { Text("123456") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BloodRedPrimary,
                                    unfocusedBorderColor = HairlineOutline,
                                    focusedContainerColor = PureWhite,
                                    unfocusedContainerColor = PureWhite
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("forgot_code_input")
                            )

                            OutlinedTextField(
                                value = newPassword,
                                onValueChange = { newPassword = it },
                                label = { Text("New Password (min 6 characters)") },
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showPassword = !showPassword }) {
                                        Icon(
                                            imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = "Toggle password visibility",
                                            tint = InkMuted
                                        )
                                    }
                                },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BloodRedPrimary,
                                    unfocusedBorderColor = HairlineOutline,
                                    focusedContainerColor = PureWhite,
                                    unfocusedContainerColor = PureWhite
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("forgot_new_password_input")
                            )

                            OutlinedTextField(
                                value = confirmNewPassword,
                                onValueChange = { confirmNewPassword = it },
                                label = { Text("Confirm New Password") },
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                isError = confirmNewPassword.isNotEmpty() && newPassword != confirmNewPassword,
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BloodRedPrimary,
                                    unfocusedBorderColor = HairlineOutline,
                                    focusedContainerColor = PureWhite,
                                    unfocusedContainerColor = PureWhite
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("forgot_confirm_password_input")
                            )

                            SanctuaryPrimaryButton(
                                text = "Reset Password",
                                enabled = canReset,
                                icon = Icons.Filled.CheckCircle,
                                testTag = "forgot_reset_submit_button",
                                onClick = { onCompletePasswordReset(resetCode, newPassword) }
                            )
                        }
                    }
                }

                TextButton(
                    onClick = onNavigateToLogin,
                    modifier = Modifier.testTag("forgot_back_to_login_link")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = BloodRedPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = " Back to Sign In",
                        color = BloodRedPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
