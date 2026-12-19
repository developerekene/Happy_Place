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
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import com.devekene.happyplace.data.local.SafewordLevel
import com.devekene.happyplace.security.BiometricAuthHelper
import com.devekene.happyplace.security.BiometricAvailability
import com.devekene.happyplace.security.DeviceEffectsHelper
import com.devekene.happyplace.store.AppAction
import com.devekene.happyplace.ui.navigation.AppScreen
import com.devekene.happyplace.ui.navigation.HappyPlaceViewModel
import com.devekene.happyplace.ui.screens.AftercareScreen
import com.devekene.happyplace.ui.screens.AgreementScreen
import com.devekene.happyplace.ui.screens.DecoyNotesOverlay
import com.devekene.happyplace.ui.screens.EncryptedChatScreen
import com.devekene.happyplace.ui.screens.ForgotPasswordScreen
import com.devekene.happyplace.ui.screens.LoginScreen
import com.devekene.happyplace.ui.screens.MainTabsScreen
import com.devekene.happyplace.ui.screens.MasterAdminDashboardScreen
import com.devekene.happyplace.ui.screens.OnboardingScreen
import com.devekene.happyplace.ui.screens.PinUnlockOverlay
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
                val activity = this@MainActivity
                val viewModel: HappyPlaceViewModel = viewModel(
                    factory = HappyPlaceViewModel.Factory(context)
                )
                val appState by viewModel.state.collectAsStateWithLifecycle()
                val lifecycleOwner = LocalLifecycleOwner.current
                var isAppBackgrounded by remember { mutableStateOf(false) }
                var backgroundedAtMillis by remember { mutableLongStateOf(0L) }

                val biometricAvailability = remember { BiometricAuthHelper.checkAvailability(context) }
                val biometricReady = biometricAvailability == BiometricAvailability.BIOMETRIC_READY ||
                    biometricAvailability == BiometricAvailability.DEVICE_CREDENTIAL_READY

                DisposableEffect(lifecycleOwner, appState.gateState.autoLockMinutes, appState.gateState.pinEnabled, appState.gateState.isLoggedIn) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_PAUSE,
                            Lifecycle.Event.ON_STOP -> {
                                isAppBackgrounded = true
                                backgroundedAtMillis = System.currentTimeMillis()
                            }
                            Lifecycle.Event.ON_RESUME -> {
                                isAppBackgrounded = false
                                val lockMins = appState.gateState.autoLockMinutes
                                if (backgroundedAtMillis > 0L &&
                                    lockMins > 0 &&
                                    appState.gateState.pinEnabled &&
                                    appState.gateState.isLoggedIn
                                ) {
                                    val elapsedMillis = System.currentTimeMillis() - backgroundedAtMillis
                                    if (elapsedMillis >= lockMins * 60_000L) {
                                        viewModel.dispatch(AppAction.LockWithPin)
                                    }
                                }
                                backgroundedAtMillis = 0L
                            }
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                // Shake-to-Hide & Flip Face-Down Instant Panic Sensor
                DisposableEffect(appState.gateState.shakeToHideEnabled, appState.gateState.isLoggedIn) {
                    val unregister = if (appState.gateState.shakeToHideEnabled && appState.gateState.isLoggedIn) {
                        DeviceEffectsHelper.registerPanicMotionListener(context) {
                            viewModel.dispatch(AppAction.SetDecoyVisible(true))
                        }
                    } else {
                        null
                    }
                    onDispose { unregister?.invoke() }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    HappyPlaceApp(viewModel = viewModel)

                    // 4-Digit Privacy PIN / Biometric Auto-Lock Overlay
                    if (appState.isPinLocked && appState.gateState.pinEnabled) {
                        PinUnlockOverlay(
                            pinError = appState.pinError,
                            biometricAvailable = biometricReady,
                            onSubmitPin = { pin -> viewModel.dispatch(AppAction.VerifyPrivacyPin(pin)) },
                            onUseBiometric = {
                                BiometricAuthHelper.authenticate(
                                    activity = activity,
                                    title = "Unlock Happy Place",
                                    subtitle = "Verify your identity to continue",
                                    description = "Use biometrics or enter your 4-digit Privacy PIN.",
                                    allowDeviceCredentialFallback = true,
                                    onSuccess = { viewModel.dispatch(AppAction.UnlockPinViaBiometric) },
                                    onError = {}
                                )
                            }
                        )
                    }

                    // Instant Quick-Hide Innocent Decoy Screen
                    if (appState.isDecoyVisible) {
                        DecoyNotesOverlay(
                            coverTitle = appState.gateState.discreetCoverTitle,
                            onExitDecoy = { viewModel.dispatch(AppAction.SetDecoyVisible(false)) }
                        )
                    }

                    // Background Privacy Cover (respects Discreet Mode label)
                    if (appState.gateState.screenshotProtectionEnabled && isAppBackgrounded) {
                        val discreet = appState.gateState.discreetModeEnabled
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
                                    imageVector = if (discreet) Icons.Filled.NoteAlt else Icons.Filled.Lock,
                                    contentDescription = "Privacy cover",
                                    tint = if (discreet) androidx.compose.ui.graphics.Color(0xFF455A64) else BloodRedPrimary,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = if (discreet) appState.gateState.discreetCoverTitle else "Happy Place",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (discreet) androidx.compose.ui.graphics.Color(0xFF455A64) else BloodRedPrimary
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
                onSignAndContinue = { initials, strokes, padW, padH ->
                    viewModel.dispatch(
                        AppAction.SubmitAndDownloadAgreement(
                            context = context,
                            initials = initials,
                            strokes = strokes,
                            padWidth = padW,
                            padHeight = padH
                        )
                    )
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

        AppScreen.MASTER_DASHBOARD -> {
            MasterAdminDashboardScreen(
                members = state.managedMembers,
                timedChallenges = state.timedChallenges,
                masterDirectives = state.masterDirectives,
                vaultMedia = state.vaultMedia,
                statusBanner = state.statusBanner,
                onClearStatusBanner = { viewModel.dispatch(AppAction.ClearStatusBanner) },
                onApproveKyc = { memberId -> viewModel.dispatch(AppAction.AdminApproveKyc(memberId)) },
                onRejectKyc = { memberId, reason -> viewModel.dispatch(AppAction.AdminRejectKyc(memberId, reason)) },
                onSetMemberStatus = { memberId, status ->
                    viewModel.dispatch(AppAction.AdminSetMemberStatus(memberId, status))
                },
                onAdjustPoints = { memberId, delta, note ->
                    viewModel.dispatch(AppAction.AdminAdjustMemberPoints(memberId, delta, note))
                },
                onAssignTask = { memberId, title, instructions, durationSeconds, pointsReward ->
                    viewModel.dispatch(
                        AppAction.AdminAssignTask(
                            memberId = memberId,
                            title = title,
                            instructions = instructions,
                            durationSeconds = durationSeconds,
                            pointsReward = pointsReward
                        )
                    )
                },
                onChatWithMember = { member ->
                    viewModel.dispatch(AppAction.AdminOpenMemberChat(member))
                },
                onApproveTaskProof = { challengeId ->
                    viewModel.dispatch(AppAction.AdminApproveTaskProof(challengeId))
                },
                onApproveDirectiveProof = { directiveId ->
                    viewModel.dispatch(AppAction.AdminApproveDirectiveProof(directiveId))
                },
                onPickOutfit = { mediaId ->
                    viewModel.dispatch(AppAction.AdminPickOutfit(mediaId))
                },
                onAddMasterDare = { title, instructions, points ->
                    viewModel.dispatch(
                        AppAction.AddCustomPlayItem(
                            itemType = "DARE",
                            title = title,
                            instructions = instructions,
                            linkedKinkName = "Daily Protocols",
                            pointsReward = points,
                            createdByMaster = true
                        )
                    )
                },
                onQuickHide = { viewModel.dispatch(AppAction.SetDecoyVisible(true)) },
                onSignOut = { viewModel.dispatch(AppAction.Logout) }
            )
        }

        AppScreen.MAIN_TABS -> {
            MainTabsScreen(
                selectedTab = state.selectedTab,
                onSelectTab = { tab -> viewModel.dispatch(AppAction.SelectTab(tab)) },
                gateState = state.gateState,
                userProfile = state.userProfile,
                masterReadiness = state.masterReadiness,
                selfFocusEntries = state.selfFocusEntries,
                anonymousSubProgress = state.anonymousSubProgress,
                masterDirectives = state.masterDirectives,
                chatThreads = state.chatThreads,
                memories = state.memories,
                notifications = state.notifications,
                vaultMedia = state.vaultMedia,
                kinkChecklist = state.kinkChecklist,
                timedChallenges = state.timedChallenges,
                devotionRewards = state.devotionRewards,
                ritualEvents = state.ritualEvents,
                customPlayItems = state.customPlayItems,
                moodLogs = state.moodLogs,
                statusBanner = state.statusBanner,
                onClearStatusBanner = { viewModel.dispatch(AppAction.ClearStatusBanner) },
                onOpenMasterChat = { viewModel.dispatch(AppAction.OpenMasterChat) },
                onOpenAftercare = { viewModel.dispatch(AppAction.OpenAftercareMode) },
                onQuickHide = { viewModel.dispatch(AppAction.SetDecoyVisible(true)) },
                onSetCurrentMood = { mood -> viewModel.dispatch(AppAction.SetCurrentMood(mood)) },
                onSetSafeword = { level -> viewModel.dispatch(AppAction.SetSafewordLevel(level)) },
                onCompleteDare = { title, pts -> viewModel.dispatch(AppAction.CompleteDareWheel(title, pts)) },
                onAddCustomPlayItem = { itemType, title, instructions, kink, pts ->
                    viewModel.dispatch(
                        AppAction.AddCustomPlayItem(
                            itemType = itemType,
                            title = title,
                            instructions = instructions,
                            linkedKinkName = kink,
                            pointsReward = pts
                        )
                    )
                },
                onCompleteTimedChallenge = { challenge, proofUri, proofNote ->
                    viewModel.dispatch(AppAction.CompleteTimedChallenge(challenge, proofUri, proofNote))
                },
                onAddVaultMedia = { title, caption, folder, uri ->
                    viewModel.dispatch(AppAction.AddVaultMedia(title, caption, folder, uri))
                },
                onDeleteVaultMedia = { id -> viewModel.dispatch(AppAction.DeleteVaultMedia(id)) },
                onUpdateKinkStatus = { id, status -> viewModel.dispatch(AppAction.UpdateKinkChecklistStatus(id, status)) },
                onAddCustomKink = { name, cat, status -> viewModel.dispatch(AppAction.AddCustomKinkChecklistItem(name, cat, status)) },
                onRedeemReward = { reward -> viewModel.dispatch(AppAction.RedeemDevotionReward(reward)) },
                onSetBratLevel = { lvl -> viewModel.dispatch(AppAction.SetBratLevel(lvl)) },
                onConsequenceDrawn = { title -> viewModel.dispatch(AppAction.RecordBratConsequenceDrawn(title)) },
                onSignSceneAgreement = { notes, shareToMaster ->
                    viewModel.dispatch(AppAction.SignSceneAgreement(notes, shareToMaster))
                },
                onCompleteSubDropCheckIn = { note ->
                    viewModel.dispatch(AppAction.CompleteSubDropCheckIn(note))
                },
                onStartSafetyTimer = { mins, contact, loc ->
                    viewModel.dispatch(AppAction.StartSafetyTimer(mins, contact, loc))
                },
                onConfirmSafetyTimerSafe = {
                    viewModel.dispatch(AppAction.ConfirmSafetyTimerSafe)
                },
                onAddRitual = { title, day, time, cat -> viewModel.dispatch(AppAction.AddRitualEvent(title, day, time, cat)) },
                onToggleRitual = { ritual -> viewModel.dispatch(AppAction.ToggleRitualEvent(ritual)) },
                onDeleteRitual = { id -> viewModel.dispatch(AppAction.DeleteRitualEvent(id)) },
                onUpdateDiscreetMode = { enabled, coverTitle ->
                    viewModel.dispatch(AppAction.UpdateDiscreetMode(enabled, coverTitle))
                },
                onToggleLauncherIconDisguise = { disguised ->
                    viewModel.dispatch(AppAction.ToggleLauncherIconDisguise(context, disguised))
                },
                onSetShakeToHide = { enabled ->
                    viewModel.dispatch(AppAction.SetShakeToHideEnabled(enabled))
                },
                onSetHaptics = { enabled ->
                    viewModel.dispatch(AppAction.SetHapticsEnabled(enabled))
                },
                onUpdateAutoLockMinutes = { mins -> viewModel.dispatch(AppAction.UpdateAutoLockMinutes(mins)) },
                onSetPrivacyPin = { pin -> viewModel.dispatch(AppAction.SetPrivacyPin(pin)) },
                onLockWithPinNow = { viewModel.dispatch(AppAction.LockWithPin) },
                onCompleteKyc = { fullName, idType, photoUri ->
                    viewModel.dispatch(AppAction.CompleteKycVerification(fullName, idType, photoUri))
                },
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
                val currentSafeword = runCatching {
                    SafewordLevel.valueOf(state.gateState.safewordLevel)
                }.getOrDefault(SafewordLevel.GREEN)

                EncryptedChatScreen(
                    threadTitle = target.title,
                    isGroup = target.isGroup,
                    isMasterSender = target.isMasterSender,
                    currentMood = state.gateState.currentMood,
                    safewordLevel = currentSafeword,
                    messages = messages,
                    onSendMessage = { text ->
                        viewModel.dispatch(
                            AppAction.SendEncryptedMessage(
                                threadId = target.threadId,
                                threadTitle = target.title,
                                text = text,
                                isGroup = target.isGroup,
                                asMaster = target.isMasterSender
                            )
                        )
                    },
                    onSendVoiceMessage = { audioPath, duration ->
                        viewModel.dispatch(
                            AppAction.SendVoiceMessage(
                                threadId = target.threadId,
                                threadTitle = target.title,
                                audioPath = audioPath,
                                durationSeconds = duration,
                                asMaster = target.isMasterSender
                            )
                        )
                    },
                    onSendPhotoMessage = { photoUri, caption, isViewOnce, watermark ->
                        viewModel.dispatch(
                            AppAction.SendPhotoMessage(
                                threadId = target.threadId,
                                threadTitle = target.title,
                                photoUri = photoUri,
                                caption = caption,
                                isViewOnce = isViewOnce,
                                includeWatermark = watermark,
                                asMaster = target.isMasterSender
                            )
                        )
                    },
                    onMarkMessageViewed = { msgId ->
                        viewModel.dispatch(AppAction.MarkMessageViewed(msgId))
                    },
                    onSetSafeword = { level ->
                        viewModel.dispatch(AppAction.SetSafewordLevel(level))
                    },
                    onQuickHide = {
                        viewModel.dispatch(AppAction.SetDecoyVisible(true))
                    },
                    onBack = { viewModel.dispatch(AppAction.CloseEncryptedChat) }
                )
            }
        }

        AppScreen.AFTERCARE -> {
            AftercareScreen(
                hapticsEnabled = state.gateState.hapticsEnabled,
                onSignalMaster = { viewModel.dispatch(AppAction.SignalNeedAftercare) },
                onBack = { viewModel.dispatch(AppAction.CloseAftercareMode) }
            )
        }
    }
}
