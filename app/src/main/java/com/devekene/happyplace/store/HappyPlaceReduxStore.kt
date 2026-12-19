package com.devekene.happyplace.store

import com.devekene.happyplace.data.local.AgreementPdfHelper
import com.devekene.happyplace.data.local.DecryptedMessage
import com.devekene.happyplace.data.local.HappyPlaceRepository
import com.devekene.happyplace.ui.navigation.AppScreen
import com.devekene.happyplace.ui.navigation.MainTab
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Pure Redux reducer mutations applied to immutable AppState.
 */
internal sealed interface StoreMutation {
    data class SetScreen(val screen: AppScreen, val actionLabel: String) : StoreMutation
    data class SetTab(val tab: MainTab) : StoreMutation
    data class UpdateAuth(val transform: (AuthUiState) -> AuthUiState, val actionLabel: String) : StoreMutation
    data class UpdatePdf(val transform: (AgreementPdfUiState) -> AgreementPdfUiState) : StoreMutation
    data class SetActiveChat(val target: ActiveChatTarget?, val screen: AppScreen) : StoreMutation
    data class SetStatusBanner(val message: String?) : StoreMutation
    data class Hydrate(val transform: (AppState) -> AppState) : StoreMutation
}

internal fun appReducer(state: AppState, mutation: StoreMutation): AppState = when (mutation) {
    is StoreMutation.SetScreen -> state.copy(
        currentScreen = mutation.screen,
        lastSyncedAction = mutation.actionLabel
    )
    is StoreMutation.SetTab -> state.copy(
        selectedTab = mutation.tab,
        lastSyncedAction = "SELECT_TAB_${mutation.tab.name}"
    )
    is StoreMutation.UpdateAuth -> state.copy(
        authUiState = mutation.transform(state.authUiState),
        lastSyncedAction = mutation.actionLabel
    )
    is StoreMutation.UpdatePdf -> state.copy(
        pdfUiState = mutation.transform(state.pdfUiState),
        lastSyncedAction = "AGREEMENT_PDF_UPDATE"
    )
    is StoreMutation.SetActiveChat -> state.copy(
        activeChatTarget = mutation.target,
        currentScreen = mutation.screen,
        lastSyncedAction = if (mutation.target != null) "OPEN_CHAT" else "CLOSE_CHAT"
    )
    is StoreMutation.SetStatusBanner -> state.copy(statusBanner = mutation.message)
    is StoreMutation.Hydrate -> mutation.transform(state)
}

/**
 * Redux Store + Simulated Persistent Backend Middleware.
 * All UI events flow through dispatch(AppAction) -> middleware (Room + DataStore persistence) -> pure appReducer -> StateFlow<AppState>.
 */
class HappyPlaceReduxStore(
    private val repository: HappyPlaceRepository,
    private val scope: CoroutineScope
) {
    private val _state = MutableStateFlow(
        AppState(keyFingerprint = repository.crypto.getKeyFingerprint())
    )
    val state: StateFlow<AppState> = _state.asStateFlow()

    init {
        scope.launch { repository.ensureSeedData() }
        scope.launch {
            repository.gateState.collect { gate ->
                commit(StoreMutation.Hydrate { it.copy(gateState = gate) })
            }
        }
        scope.launch {
            repository.userProfile.collect { profile ->
                commit(StoreMutation.Hydrate { it.copy(userProfile = profile) })
            }
        }
        scope.launch {
            repository.selfFocusEntries.collect { entries ->
                commit(StoreMutation.Hydrate { it.copy(selfFocusEntries = entries) })
            }
        }
        scope.launch {
            repository.anonymousSubProgress.collect { progress ->
                commit(StoreMutation.Hydrate { it.copy(anonymousSubProgress = progress) })
            }
        }
        scope.launch {
            repository.masterDirectives.collect { directives ->
                commit(StoreMutation.Hydrate { it.copy(masterDirectives = directives) })
            }
        }
        scope.launch {
            repository.chatThreads.collect { threads ->
                commit(StoreMutation.Hydrate { it.copy(chatThreads = threads) })
            }
        }
        scope.launch {
            repository.memories.collect { memories ->
                commit(StoreMutation.Hydrate { it.copy(memories = memories) })
            }
        }
        scope.launch {
            repository.notifications.collect { alerts ->
                commit(StoreMutation.Hydrate { it.copy(notifications = alerts) })
            }
        }
    }

    private fun commit(mutation: StoreMutation) {
        _state.update { current -> appReducer(current, mutation) }
    }

    fun observeThreadMessages(threadId: String): Flow<List<DecryptedMessage>> =
        repository.observeThreadMessages(threadId)

    fun dispatch(action: AppAction) {
        when (action) {
            AppAction.ResolveInitialDestination -> scope.launch {
                val gate = repository.gateState.first()
                val nextScreen = when {
                    !gate.onboardingCompleted -> AppScreen.ONBOARDING
                    !gate.agreementSigned -> AppScreen.AGREEMENT
                    !gate.isLoggedIn -> AppScreen.LOGIN
                    else -> AppScreen.MAIN_TABS
                }
                commit(StoreMutation.SetScreen(nextScreen, "RESOLVE_DESTINATION"))
            }

            AppAction.CompleteOnboarding -> scope.launch {
                repository.completeOnboarding()
                val gate = repository.gateState.first()
                val nextScreen = when {
                    !gate.agreementSigned -> AppScreen.AGREEMENT
                    !gate.isLoggedIn -> AppScreen.LOGIN
                    else -> AppScreen.MAIN_TABS
                }
                commit(StoreMutation.SetScreen(nextScreen, "COMPLETE_ONBOARDING"))
            }

            is AppAction.NavigateTo -> {
                commit(StoreMutation.UpdateAuth({ AuthUiState() }, "CLEAR_AUTH_ON_NAV"))
                commit(StoreMutation.SetScreen(action.screen, "NAVIGATE_${action.screen.name}"))
            }

            is AppAction.SelectTab -> {
                commit(StoreMutation.SetTab(action.tab))
            }

            is AppAction.SubmitAndDownloadAgreement -> scope.launch {
                commit(StoreMutation.UpdatePdf { it.copy(isGenerating = true, errorMessage = null) })
                val now = System.currentTimeMillis()
                val totalPoints = action.strokes.sumOf { it.size }
                val sigSummary = "pts=$totalPoints;strokes=${action.strokes.size}"
                val digest = repository.crypto.sha256Hex("${action.initials}|$sigSummary|$now")

                val pdfResult = AgreementPdfHelper.generateAndSaveSignedAgreementPdf(
                    context = action.context,
                    initials = action.initials,
                    signatureHash = digest,
                    signedAtMillis = now,
                    strokes = action.strokes,
                    padWidth = action.padWidth,
                    padHeight = action.padHeight
                )
                val savedPdf = pdfResult.getOrNull()
                val pdfPath = savedPdf?.displayPath ?: ""

                repository.signAgreement(action.initials, sigSummary, pdfPath)

                commit(
                    StoreMutation.UpdatePdf {
                        it.copy(isGenerating = false, downloadedPdf = savedPdf, errorMessage = null)
                    }
                )
                commit(
                    StoreMutation.UpdateAuth(
                        {
                            AuthUiState(
                                infoMessage = if (pdfPath.isNotBlank()) {
                                    "Agreement signed and saved to your phone ($pdfPath)."
                                } else {
                                    "Agreement signed. Please sign in or create your account."
                                }
                            )
                        },
                        "AGREEMENT_SIGNED_AND_DOWNLOADED"
                    )
                )
                commit(StoreMutation.SetScreen(AppScreen.LOGIN, "AGREEMENT_TO_LOGIN"))
            }

            is AppAction.SignUpWithEmail -> scope.launch {
                commit(StoreMutation.UpdateAuth({ it.copy(isSubmitting = true, errorMessage = null, infoMessage = null) }, "SIGNUP_EMAIL_PENDING"))
                delay(320)
                repository.registerWithEmail(action.email, action.password)
                    .onSuccess {
                        commit(StoreMutation.UpdateAuth({ AuthUiState() }, "SIGNUP_EMAIL_SUCCESS"))
                        commit(StoreMutation.SetTab(MainTab.DASHBOARD))
                        commit(StoreMutation.SetScreen(AppScreen.MAIN_TABS, "ENTER_SANCTUARY"))
                        commit(StoreMutation.SetStatusBanner("Welcome! Complete your checklist on Home to start messaging Master."))
                    }
                    .onFailure { err ->
                        commit(
                            StoreMutation.UpdateAuth(
                                { it.copy(isSubmitting = false, errorMessage = err.message ?: "Sign up failed.") },
                                "SIGNUP_EMAIL_ERROR"
                            )
                        )
                    }
            }

            is AppAction.ContinueWithGoogle -> scope.launch {
                commit(StoreMutation.UpdateAuth({ it.copy(isSubmitting = true, errorMessage = null, infoMessage = null) }, "GOOGLE_AUTH_PENDING"))
                delay(320)
                repository.authenticateWithGoogle(action.googleEmail, action.displayName)
                    .onSuccess {
                        commit(StoreMutation.UpdateAuth({ AuthUiState() }, "GOOGLE_AUTH_SUCCESS"))
                        commit(StoreMutation.SetTab(MainTab.DASHBOARD))
                        commit(StoreMutation.SetScreen(AppScreen.MAIN_TABS, "ENTER_SANCTUARY_GOOGLE"))
                        commit(StoreMutation.SetStatusBanner("Welcome, ${action.displayName}!"))
                    }
                    .onFailure { err ->
                        commit(
                            StoreMutation.UpdateAuth(
                                { it.copy(isSubmitting = false, errorMessage = err.message ?: "Google sign-in failed.") },
                                "GOOGLE_AUTH_ERROR"
                            )
                        )
                    }
            }

            is AppAction.LoginWithEmail -> scope.launch {
                commit(StoreMutation.UpdateAuth({ it.copy(isSubmitting = true, errorMessage = null, infoMessage = null) }, "LOGIN_PENDING"))
                delay(300)
                repository.loginWithCredentials(action.emailOrHandle, action.password)
                    .onSuccess {
                        commit(StoreMutation.UpdateAuth({ AuthUiState() }, "LOGIN_SUCCESS"))
                        commit(StoreMutation.SetTab(MainTab.DASHBOARD))
                        commit(StoreMutation.SetScreen(AppScreen.MAIN_TABS, "LOGIN_TO_HOME"))
                    }
                    .onFailure { err ->
                        commit(
                            StoreMutation.UpdateAuth(
                                { it.copy(isSubmitting = false, errorMessage = err.message ?: "Sign in failed.") },
                                "LOGIN_ERROR"
                            )
                        )
                    }
            }

            is AppAction.RequestPasswordReset -> scope.launch {
                commit(StoreMutation.UpdateAuth({ it.copy(isSubmitting = true, errorMessage = null, infoMessage = null) }, "RESET_CODE_PENDING"))
                delay(280)
                repository.verifyAccountForReset(action.emailOrHandle)
                    .onSuccess { resolvedEmail ->
                        val code = (100000..999999).random().toString()
                        commit(
                            StoreMutation.UpdateAuth(
                                {
                                    it.copy(
                                        isSubmitting = false,
                                        pendingResetEmail = resolvedEmail,
                                        simulatedResetCode = code,
                                        infoMessage = "Your recovery code for $resolvedEmail is: $code"
                                    )
                                },
                                "RESET_CODE_SENT"
                            )
                        )
                    }
                    .onFailure { err ->
                        commit(
                            StoreMutation.UpdateAuth(
                                { it.copy(isSubmitting = false, errorMessage = err.message ?: "Account lookup failed.") },
                                "RESET_CODE_ERROR"
                            )
                        )
                    }
            }

            is AppAction.CompletePasswordReset -> scope.launch {
                val expectedCode = _state.value.authUiState.simulatedResetCode
                if (expectedCode == null || action.enteredCode.trim() != expectedCode) {
                    commit(
                        StoreMutation.UpdateAuth(
                            { it.copy(errorMessage = "That code doesn't match. Please check the code shown above.") },
                            "RESET_CODE_MISMATCH"
                        )
                    )
                    return@launch
                }
                commit(StoreMutation.UpdateAuth({ it.copy(isSubmitting = true, errorMessage = null) }, "RESET_SUBMIT"))
                delay(280)
                repository.resetPassword(action.newPassword)
                    .onSuccess {
                        commit(
                            StoreMutation.UpdateAuth(
                                { AuthUiState(infoMessage = "Password updated! You can sign in now.") },
                                "RESET_SUCCESS"
                            )
                        )
                        commit(StoreMutation.SetScreen(AppScreen.LOGIN, "RESET_TO_LOGIN"))
                    }
                    .onFailure { err ->
                        commit(
                            StoreMutation.UpdateAuth(
                                { it.copy(isSubmitting = false, errorMessage = err.message ?: "Failed to reset password.") },
                                "RESET_ERROR"
                            )
                        )
                    }
            }

            AppAction.BiometricUnlockSuccess -> scope.launch {
                repository.markBiometricEnrolled()
                commit(StoreMutation.UpdateAuth({ AuthUiState() }, "BIOMETRIC_UNLOCK"))
                commit(StoreMutation.SetTab(MainTab.DASHBOARD))
                commit(StoreMutation.SetScreen(AppScreen.MAIN_TABS, "BIOMETRIC_TO_HOME"))
            }

            AppAction.Logout -> scope.launch {
                repository.logoutSession()
                commit(StoreMutation.SetActiveChat(null, AppScreen.LOGIN))
                commit(StoreMutation.UpdateAuth({ AuthUiState(infoMessage = "You have been signed out.") }, "LOGOUT"))
            }

            AppAction.ClearAuthMessages -> {
                commit(StoreMutation.UpdateAuth({ it.copy(errorMessage = null, infoMessage = null) }, "CLEAR_AUTH_MSG"))
            }

            is AppAction.CompleteKycVerification -> scope.launch {
                repository.completeKycVerification(action.fullName, action.idType, action.idPhotoUri)
                    .onSuccess {
                        commit(StoreMutation.SetStatusBanner("18+ identity verification complete!"))
                    }
                    .onFailure { err ->
                        commit(StoreMutation.SetStatusBanner(err.message ?: "Unable to verify identity."))
                    }
            }

            is AppAction.UpdateFullProfile -> scope.launch {
                repository.updateFullProfile(
                    handle = action.handle,
                    displayName = action.displayName,
                    bio = action.bio,
                    interestsCsv = action.interestsCsv,
                    boundariesNote = action.boundariesNote,
                    city = action.city,
                    roleFocus = action.roleFocus,
                    visibility = action.visibility,
                    biometricLocked = action.biometricLocked
                )
                commit(StoreMutation.SetStatusBanner("Your profile has been updated."))
            }

            is AppAction.UpdateVisibility -> scope.launch {
                repository.updateVisibility(action.visibility)
                commit(StoreMutation.SetStatusBanner("Privacy updated to ${action.visibility.label}."))
            }

            AppAction.OpenMasterChat -> scope.launch {
                val check = repository.requireMasterChatReady()
                if (check.isSuccess) {
                    commit(
                        StoreMutation.SetActiveChat(
                            target = ActiveChatTarget(
                                threadId = HappyPlaceRepository.MASTER_THREAD_ID,
                                title = HappyPlaceRepository.MASTER_THREAD_TITLE,
                                isGroup = false
                            ),
                            screen = AppScreen.ENCRYPTED_CHAT_THREAD
                        )
                    )
                } else {
                    commit(
                        StoreMutation.SetStatusBanner(
                            check.exceptionOrNull()?.message
                                ?: "Complete your checklist first to start a conversation with Master."
                        )
                    )
                }
            }

            AppAction.CloseEncryptedChat -> {
                commit(StoreMutation.SetActiveChat(null, AppScreen.MAIN_TABS))
            }

            is AppAction.SendEncryptedMessage -> scope.launch {
                repository.sendEncryptedMessage(action.threadId, action.threadTitle, action.text, action.isGroup)
                    .onFailure { commit(StoreMutation.SetStatusBanner(it.message)) }
            }

            is AppAction.AddSelfFocusEntry -> scope.launch {
                repository.addSelfFocusEntry(action.category, action.title, action.reflectionNote, action.focusLevel)
                    .onSuccess { commit(StoreMutation.SetStatusBanner("Added to ${action.category.label}.")) }
                    .onFailure { commit(StoreMutation.SetStatusBanner(it.message)) }
            }

            is AppAction.ToggleSelfFocusCompleted -> scope.launch {
                repository.toggleSelfFocusCompleted(action.entry)
                    .onFailure { commit(StoreMutation.SetStatusBanner(it.message)) }
            }

            is AppAction.DeleteSelfFocusEntry -> scope.launch {
                repository.deleteSelfFocusEntry(action.id)
            }

            is AppAction.ToggleMasterDirective -> scope.launch {
                repository.toggleMasterDirectiveCompleted(action.directive)
                    .onFailure { commit(StoreMutation.SetStatusBanner(it.message)) }
            }

            is AppAction.AddMemoryTag -> scope.launch {
                repository.addMemoryTag(
                    title = action.title,
                    note = action.note,
                    placeLabel = action.placeLabel,
                    latitude = action.latitude,
                    longitude = action.longitude,
                    moodTag = action.moodTag,
                    privacyLevel = action.privacyLevel,
                    photoUri = action.photoUri
                ).onSuccess {
                    commit(StoreMutation.SetStatusBanner("Memory saved privately."))
                }.onFailure {
                    commit(StoreMutation.SetStatusBanner(it.message))
                }
            }

            is AppAction.DeleteMemory -> scope.launch {
                repository.deleteMemory(action.id)
            }

            is AppAction.UpdatePrivacySettings -> scope.launch {
                repository.updatePrivacySettings(
                    privateMode = action.privateMode,
                    screenshotProtection = action.screenshotProtection,
                    hideDistance = action.hideDistance,
                    locationConsent = action.locationConsent
                )
            }

            is AppAction.MarkNotificationRead -> scope.launch {
                repository.markNotificationRead(action.id)
            }

            AppAction.MarkAllNotificationsRead -> scope.launch {
                repository.markAllNotificationsRead()
            }

            AppAction.ClearStatusBanner -> {
                commit(StoreMutation.SetStatusBanner(null))
            }
        }
    }
}
