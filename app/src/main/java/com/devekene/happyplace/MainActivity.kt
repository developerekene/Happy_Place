package com.devekene.happyplace

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.devekene.happyplace.store.AppAction
import com.devekene.happyplace.ui.navigation.AppScreen
import com.devekene.happyplace.ui.navigation.HappyPlaceViewModel
import com.devekene.happyplace.ui.screens.AgreementScreen
import com.devekene.happyplace.ui.screens.EncryptedChatScreen
import com.devekene.happyplace.ui.screens.ForgotPasswordScreen
import com.devekene.happyplace.ui.screens.LoginScreen
import com.devekene.happyplace.ui.screens.MainTabsScreen
import com.devekene.happyplace.ui.screens.OnboardingScreen
import com.devekene.happyplace.ui.screens.SignUpScreen
import com.devekene.happyplace.ui.screens.SplashScreen
import com.devekene.happyplace.ui.theme.BloodRedPrimary
import com.devekene.happyplace.ui.theme.HappyPlaceTheme
import com.devekene.happyplace.ui.theme.PureWhite

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            HappyPlaceTheme {
                val context = LocalContext.current
                val viewModel: HappyPlaceViewModel = viewModel(
                    factory = HappyPlaceViewModel.Factory(context)
                )
                val appState by viewModel.state.collectAsStateWithLifecycle()
                val lifecycleOwner = LocalLifecycleOwner.current
                var isAppBackgrounded by remember { mutableStateOf(false) }

                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_PAUSE,
                            Lifecycle.Event.ON_STOP -> isAppBackgrounded = true
                            Lifecycle.Event.ON_RESUME -> isAppBackgrounded = false
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    HappyPlaceApp(viewModel = viewModel)

                    if (appState.gateState.screenshotProtectionEnabled && isAppBackgrounded) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(PureWhite),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Happy Place privacy cover",
                                    tint = BloodRedPrimary,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = "Happy Place Sanctuary Shielded",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BloodRedPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HappyPlaceApp(viewModel: HappyPlaceViewModel) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()

    when (state.currentScreen) {
        AppScreen.SPLASH -> {
            SplashScreen(
                onFinished = { viewModel.dispatch(AppAction.ResolveInitialDestination) }
            )
        }

        AppScreen.ONBOARDING -> {
            OnboardingScreen(
                onComplete = { viewModel.dispatch(AppAction.CompleteOnboarding) }
            )
        }

        AppScreen.AGREEMENT -> {
            AgreementScreen(
                pdfUiState = state.pdfUiState,
                onDownloadPdf = { initials, strokes, padW, padH ->
                    viewModel.dispatch(
                        AppAction.DownloadAgreementPdf(
                            context = context,
                            initials = initials,
                            strokes = strokes,
                            padWidth = padW,
                            padHeight = padH
                        )
                    )
                },
                onAgreementSigned = { initials, sigPayload ->
                    viewModel.dispatch(AppAction.SubmitAgreement(initials, sigPayload))
                }
            )
        }

        AppScreen.LOGIN -> {
            LoginScreen(
                gateState = state.gateState,
                userProfile = state.userProfile,
                authUiState = state.authUiState,
                keyFingerprint = state.keyFingerprint,
                onLoginSubmit = { emailOrHandle, password ->
                    viewModel.dispatch(AppAction.LoginWithEmail(emailOrHandle, password))
                },
                onGoogleAuth = { googleEmail, displayName ->
                    viewModel.dispatch(AppAction.ContinueWithGoogle(googleEmail, displayName))
                },
                onBiometricUnlock = {
                    viewModel.dispatch(AppAction.BiometricUnlockSuccess)
                },
                onNavigateToSignUp = {
                    viewModel.dispatch(AppAction.NavigateTo(AppScreen.SIGN_UP))
                },
                onNavigateToForgotPassword = {
                    viewModel.dispatch(AppAction.NavigateTo(AppScreen.FORGOT_PASSWORD))
                }
            )
        }

        AppScreen.SIGN_UP -> {
            SignUpScreen(
                authUiState = state.authUiState,
                onEmailSignUp = { email, password ->
                    viewModel.dispatch(AppAction.SignUpWithEmail(email, password))
                },
                onGoogleAuth = { googleEmail, displayName ->
                    viewModel.dispatch(AppAction.ContinueWithGoogle(googleEmail, displayName))
                },
                onNavigateToLogin = {
                    viewModel.dispatch(AppAction.NavigateTo(AppScreen.LOGIN))
                }
            )
        }

        AppScreen.FORGOT_PASSWORD -> {
            ForgotPasswordScreen(
                authUiState = state.authUiState,
                onRequestResetCode = { identifier ->
                    viewModel.dispatch(AppAction.RequestPasswordReset(identifier))
                },
                onCompletePasswordReset = { code, newPassword ->
                    viewModel.dispatch(AppAction.CompletePasswordReset(code, newPassword))
                },
                onNavigateToLogin = {
                    viewModel.dispatch(AppAction.NavigateTo(AppScreen.LOGIN))
                }
            )
        }

        AppScreen.MAIN_TABS -> {
            MainTabsScreen(
                selectedTab = state.selectedTab,
                onSelectTab = { tab -> viewModel.dispatch(AppAction.SelectTab(tab)) },
                gateState = state.gateState,
                userProfile = state.userProfile,
                selfFocusEntries = state.selfFocusEntries,
                anonymousSubProgress = state.anonymousSubProgress,
                masterDirectives = state.masterDirectives,
                chatThreads = state.chatThreads,
                memories = state.memories,
                notifications = state.notifications,
                keyFingerprint = state.keyFingerprint,
                lastSyncedAction = state.lastSyncedAction,
                statusBanner = state.statusBanner,
                onClearStatusBanner = { viewModel.dispatch(AppAction.ClearStatusBanner) },
                onOpenMasterChat = { viewModel.dispatch(AppAction.OpenMasterChat) },
                onAddSelfFocusEntry = { category, title, note, focusLevel ->
                    viewModel.dispatch(AppAction.AddSelfFocusEntry(category, title, note, focusLevel))
                },
                onToggleSelfFocusCompleted = { entry ->
                    viewModel.dispatch(AppAction.ToggleSelfFocusCompleted(entry))
                },
                onDeleteSelfFocusEntry = { id ->
                    viewModel.dispatch(AppAction.DeleteSelfFocusEntry(id))
                },
                onToggleMasterDirectiveCompleted = { directive ->
                    viewModel.dispatch(AppAction.ToggleMasterDirective(directive))
                },
                onAddMemoryTag = { title, note, placeLabel, lat, lng, moodTag, privacyLevel, photoUri ->
                    viewModel.dispatch(
                        AppAction.AddMemoryTag(
                            title = title,
                            note = note,
                            placeLabel = placeLabel,
                            latitude = lat,
                            longitude = lng,
                            moodTag = moodTag,
                            privacyLevel = privacyLevel,
                            photoUri = photoUri
                        )
                    )
                },
                onDeleteMemory = { id -> viewModel.dispatch(AppAction.DeleteMemory(id)) },
                onUpdateVisibility = { visibility ->
                    viewModel.dispatch(AppAction.UpdateVisibility(visibility))
                },
                onUpdateFullProfile = { handle, displayName, bio, interestsCsv, boundariesNote, city, roleFocus, visibility, biometricLocked ->
                    viewModel.dispatch(
                        AppAction.UpdateFullProfile(
                            handle = handle,
                            displayName = displayName,
                            bio = bio,
                            interestsCsv = interestsCsv,
                            boundariesNote = boundariesNote,
                            city = city,
                            roleFocus = roleFocus,
                            visibility = visibility,
                            biometricLocked = biometricLocked
                        )
                    )
                },
                onUpdatePrivacySettings = { privateMode, screenshotProtection, hideDistance, locationConsent ->
                    viewModel.dispatch(
                        AppAction.UpdatePrivacySettings(
                            privateMode = privateMode,
                            screenshotProtection = screenshotProtection,
                            hideDistance = hideDistance,
                            locationConsent = locationConsent
                        )
                    )
                },
                onMarkNotificationRead = { id ->
                    viewModel.dispatch(AppAction.MarkNotificationRead(id))
                },
                onMarkAllNotificationsRead = {
                    viewModel.dispatch(AppAction.MarkAllNotificationsRead)
                },
                onLockSanctuary = { viewModel.dispatch(AppAction.Logout) }
            )
        }

        AppScreen.ENCRYPTED_CHAT_THREAD -> {
            val target = state.activeChatTarget
            if (target == null) {
                viewModel.dispatch(AppAction.CloseEncryptedChat)
            } else {
                val messages by viewModel.observeThreadMessages(target.threadId)
                    .collectAsStateWithLifecycle(initialValue = emptyList())
                EncryptedChatScreen(
                    threadTitle = target.title,
                    isGroup = target.isGroup,
                    messages = messages,
                    onSendMessage = { text ->
                        viewModel.dispatch(
                            AppAction.SendEncryptedMessage(
                                threadId = target.threadId,
                                threadTitle = target.title,
                                text = text,
                                isGroup = target.isGroup
                            )
                        )
                    },
                    onBack = { viewModel.dispatch(AppAction.CloseEncryptedChat) }
                )
            }
        }
    }
}
