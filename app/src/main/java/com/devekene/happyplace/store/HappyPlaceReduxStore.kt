package com.devekene.happyplace.store

import com.devekene.happyplace.data.local.AgreementPdfHelper
import com.devekene.happyplace.data.local.DecryptedMessage
import com.devekene.happyplace.data.local.HappyPlaceRepository
import com.devekene.happyplace.data.local.SafewordLevel
import com.devekene.happyplace.security.DeviceEffectsHelper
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

internal sealed interface StoreMutation {
    data class SetScreen(val screen: AppScreen, val actionLabel: String) : StoreMutation
    data class SetTab(val tab: MainTab) : StoreMutation
    data class UpdateAuth(val transform: (AuthUiState) -> AuthUiState, val actionLabel: String) : StoreMutation
    data class UpdatePdf(val transform: (AgreementPdfUiState) -> AgreementPdfUiState) : StoreMutation
    data class SetActiveChat(val target: ActiveChatTarget?, val screen: AppScreen) : StoreMutation
    data class SetStatusBanner(val message: String?) : StoreMutation
    data class SetDecoyVisible(val visible: Boolean) : StoreMutation
    data class SetPinLock(val locked: Boolean, val error: String? = null) : StoreMutation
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
    is StoreMutation.SetDecoyVisible -> state.copy(
        isDecoyVisible = mutation.visible,
        lastSyncedAction = if (mutation.visible) "SHOW_DECOY" else "HIDE_DECOY"
    )
    is StoreMutation.SetPinLock -> state.copy(
        isPinLocked = mutation.locked,
        pinError = mutation.error,
        lastSyncedAction = if (mutation.locked) "PIN_LOCKED" else "PIN_UNLOCKED"
    )
    is StoreMutation.Hydrate -> mutation.transform(state)
}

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
        scope.launch { repository.gateState.collect { gate -> commit(StoreMutation.Hydrate { it.copy(gateState = gate) }) } }
        scope.launch { repository.userProfile.collect { profile -> commit(StoreMutation.Hydrate { it.copy(userProfile = profile) }) } }
        scope.launch { repository.managedMembers.collect { members -> commit(StoreMutation.Hydrate { it.copy(managedMembers = members) }) } }
        scope.launch { repository.selfFocusEntries.collect { entries -> commit(StoreMutation.Hydrate { it.copy(selfFocusEntries = entries) }) } }
        scope.launch { repository.anonymousSubProgress.collect { progress -> commit(StoreMutation.Hydrate { it.copy(anonymousSubProgress = progress) }) } }
        scope.launch { repository.masterDirectives.collect { directives -> commit(StoreMutation.Hydrate { it.copy(masterDirectives = directives) }) } }
        scope.launch { repository.chatThreads.collect { threads -> commit(StoreMutation.Hydrate { it.copy(chatThreads = threads) }) } }
        scope.launch { repository.memories.collect { memories -> commit(StoreMutation.Hydrate { it.copy(memories = memories) }) } }
        scope.launch { repository.notifications.collect { alerts -> commit(StoreMutation.Hydrate { it.copy(notifications = alerts) }) } }
        scope.launch { repository.vaultMedia.collect { media -> commit(StoreMutation.Hydrate { it.copy(vaultMedia = media) }) } }
        scope.launch { repository.kinkChecklist.collect { checklist -> commit(StoreMutation.Hydrate { it.copy(kinkChecklist = checklist) }) } }
        scope.launch { repository.timedChallenges.collect { challenges -> commit(StoreMutation.Hydrate { it.copy(timedChallenges = challenges) }) } }
        scope.launch { repository.devotionRewards.collect { rewards -> commit(StoreMutation.Hydrate { it.copy(devotionRewards = rewards) }) } }
        scope.launch { repository.ritualEvents.collect { rituals -> commit(StoreMutation.Hydrate { it.copy(ritualEvents = rituals) }) } }
        scope.launch { repository.customPlayItems.collect { custom -> commit(StoreMutation.Hydrate { it.copy(customPlayItems = custom) }) } }
        scope.launch { repository.moodLogs.collect { logs -> commit(StoreMutation.Hydrate { it.copy(moodLogs = logs) }) } }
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
                    gate.isMasterAdmin -> AppScreen.MASTER_DASHBOARD
                    else -> AppScreen.MAIN_TABS
                }
                commit(StoreMutation.SetScreen(nextScreen, "RESOLVE_DESTINATION"))
                if ((nextScreen == AppScreen.MAIN_TABS || nextScreen == AppScreen.MASTER_DASHBOARD) && gate.pinEnabled) {
                    commit(StoreMutation.SetPinLock(true))
                }
            }

            AppAction.CompleteOnboarding -> scope.launch {
                repository.completeOnboarding()
                val gate = repository.gateState.first()
                val nextScreen = when {
                    !gate.agreementSigned -> AppScreen.AGREEMENT
                    !gate.isLoggedIn -> AppScreen.LOGIN
                    gate.isMasterAdmin -> AppScreen.MASTER_DASHBOARD
                    else -> AppScreen.MAIN_TABS
                }
                commit(StoreMutation.SetScreen(nextScreen, "COMPLETE_ONBOARDING"))
            }

            is AppAction.NavigateTo -> {
                commit(StoreMutation.UpdateAuth({ AuthUiState() }, "CLEAR_AUTH_ON_NAV"))
                commit(StoreMutation.SetScreen(action.screen, "NAVIGATE_${action.screen.name}"))
            }

            is AppAction.SelectTab -> commit(StoreMutation.SetTab(action.tab))
            AppAction.OpenAftercareMode -> commit(StoreMutation.SetScreen(AppScreen.AFTERCARE, "OPEN_AFTERCARE"))
            AppAction.CloseAftercareMode -> commit(StoreMutation.SetScreen(AppScreen.MAIN_TABS, "CLOSE_AFTERCARE"))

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

                commit(StoreMutation.UpdatePdf { it.copy(isGenerating = false, downloadedPdf = savedPdf, errorMessage = null) })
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
                delay(280)
                repository.registerWithEmail(action.email, action.password)
                    .onSuccess { isMaster ->
                        commit(StoreMutation.UpdateAuth({ AuthUiState() }, "SIGNUP_EMAIL_SUCCESS"))
                        if (isMaster) {
                            commit(StoreMutation.SetScreen(AppScreen.MASTER_DASHBOARD, "ENTER_MASTER_ADMIN"))
                            commit(StoreMutation.SetStatusBanner("Welcome back, Master Super Admin."))
                        } else {
                            commit(StoreMutation.SetTab(MainTab.DASHBOARD))
                            commit(StoreMutation.SetScreen(AppScreen.MAIN_TABS, "ENTER_SANCTUARY"))
                            commit(StoreMutation.SetStatusBanner("Welcome! Submit your 18+ KYC for Master's approval on Profile."))
                        }
                    }
                    .onFailure { err ->
                        commit(StoreMutation.UpdateAuth({ it.copy(isSubmitting = false, errorMessage = err.message ?: "Sign up failed.") }, "SIGNUP_EMAIL_ERROR"))
                    }
            }

            is AppAction.ContinueWithGoogle -> scope.launch {
                commit(StoreMutation.UpdateAuth({ it.copy(isSubmitting = true, errorMessage = null, infoMessage = null) }, "GOOGLE_AUTH_PENDING"))
                delay(280)
                repository.authenticateWithGoogle(action.googleEmail, action.displayName)
                    .onSuccess { isMaster ->
                        commit(StoreMutation.UpdateAuth({ AuthUiState() }, "GOOGLE_AUTH_SUCCESS"))
                        if (isMaster) {
                            commit(StoreMutation.SetScreen(AppScreen.MASTER_DASHBOARD, "ENTER_MASTER_ADMIN_GOOGLE"))
                            commit(StoreMutation.SetStatusBanner("Signed in as Master Super Admin."))
                        } else {
                            commit(StoreMutation.SetTab(MainTab.DASHBOARD))
                            commit(StoreMutation.SetScreen(AppScreen.MAIN_TABS, "ENTER_SANCTUARY_GOOGLE"))
                            commit(StoreMutation.SetStatusBanner("Welcome, ${action.displayName}!"))
                        }
                    }
                    .onFailure { err ->
                        commit(StoreMutation.UpdateAuth({ it.copy(isSubmitting = false, errorMessage = err.message ?: "Google sign-in failed.") }, "GOOGLE_AUTH_ERROR"))
                    }
            }

            is AppAction.LoginWithEmail -> scope.launch {
                commit(StoreMutation.UpdateAuth({ it.copy(isSubmitting = true, errorMessage = null, infoMessage = null) }, "LOGIN_PENDING"))
                delay(260)
                repository.loginWithCredentials(action.emailOrHandle, action.password)
                    .onSuccess { isMaster ->
                        commit(StoreMutation.UpdateAuth({ AuthUiState() }, "LOGIN_SUCCESS"))
                        commit(StoreMutation.SetPinLock(false))
                        if (isMaster) {
                            commit(StoreMutation.SetScreen(AppScreen.MASTER_DASHBOARD, "LOGIN_MASTER_ADMIN"))
                            commit(StoreMutation.SetStatusBanner("Welcome, Master Super Admin (${HappyPlaceRepository.MASTER_ADMIN_EMAIL})."))
                        } else {
                            commit(StoreMutation.SetTab(MainTab.DASHBOARD))
                            commit(StoreMutation.SetScreen(AppScreen.MAIN_TABS, "LOGIN_TO_HOME"))
                        }
                    }
                    .onFailure { err ->
                        commit(StoreMutation.UpdateAuth({ it.copy(isSubmitting = false, errorMessage = err.message ?: "Sign in failed.") }, "LOGIN_ERROR"))
                    }
            }

            is AppAction.RequestPasswordReset -> scope.launch {
                commit(StoreMutation.UpdateAuth({ it.copy(isSubmitting = true, errorMessage = null, infoMessage = null) }, "RESET_CODE_PENDING"))
                delay(250)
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
                        commit(StoreMutation.UpdateAuth({ it.copy(isSubmitting = false, errorMessage = err.message ?: "Account lookup failed.") }, "RESET_CODE_ERROR"))
                    }
            }

            is AppAction.CompletePasswordReset -> scope.launch {
                val expectedCode = _state.value.authUiState.simulatedResetCode
                if (expectedCode == null || action.enteredCode.trim() != expectedCode) {
                    commit(StoreMutation.UpdateAuth({ it.copy(errorMessage = "That code doesn't match. Please check the code shown above.") }, "RESET_CODE_MISMATCH"))
                    return@launch
                }
                commit(StoreMutation.UpdateAuth({ it.copy(isSubmitting = true, errorMessage = null) }, "RESET_SUBMIT"))
                delay(250)
                repository.resetPassword(action.newPassword)
                    .onSuccess {
                        commit(StoreMutation.UpdateAuth({ AuthUiState(infoMessage = "Password updated! You can sign in now.") }, "RESET_SUCCESS"))
                        commit(StoreMutation.SetScreen(AppScreen.LOGIN, "RESET_TO_LOGIN"))
                    }
                    .onFailure { err ->
                        commit(StoreMutation.UpdateAuth({ it.copy(isSubmitting = false, errorMessage = err.message ?: "Failed to reset password.") }, "RESET_ERROR"))
                    }
            }

            AppAction.BiometricUnlockSuccess -> scope.launch {
                repository.markBiometricEnrolled()
                commit(StoreMutation.UpdateAuth({ AuthUiState() }, "BIOMETRIC_UNLOCK"))
                commit(StoreMutation.SetPinLock(false))
                commit(StoreMutation.SetTab(MainTab.DASHBOARD))
                commit(StoreMutation.SetScreen(AppScreen.MAIN_TABS, "BIOMETRIC_TO_HOME"))
            }

            AppAction.Logout -> scope.launch {
                repository.logoutSession()
                commit(StoreMutation.SetDecoyVisible(false))
                commit(StoreMutation.SetPinLock(false))
                commit(StoreMutation.SetActiveChat(null, AppScreen.LOGIN))
                commit(StoreMutation.UpdateAuth({ AuthUiState(infoMessage = "You have been signed out.") }, "LOGOUT"))
            }

            AppAction.ClearAuthMessages -> commit(StoreMutation.UpdateAuth({ it.copy(errorMessage = null, infoMessage = null) }, "CLEAR_AUTH_MSG"))

            // --- Master Super Admin Handlers ---
            is AppAction.AdminApproveKyc -> scope.launch {
                repository.adminApproveKyc(action.memberId)
                commit(StoreMutation.SetStatusBanner("18+ KYC approved."))
            }

            is AppAction.AdminRejectKyc -> scope.launch {
                repository.adminRejectKyc(action.memberId, action.reason)
                commit(StoreMutation.SetStatusBanner("KYC rejected and member notified."))
            }

            is AppAction.AdminSetMemberStatus -> scope.launch {
                repository.adminSetMemberStatus(action.memberId, action.status)
                commit(StoreMutation.SetStatusBanner("Member status updated to ${action.status.label}."))
            }

            is AppAction.AdminAdjustMemberPoints -> scope.launch {
                repository.adminAdjustMemberPoints(action.memberId, action.delta, action.note)
                val sign = if (action.delta >= 0) "+${action.delta}" else "${action.delta}"
                commit(StoreMutation.SetStatusBanner("Updated member Devotion Points ($sign pts)."))
            }

            is AppAction.AdminAssignTask -> scope.launch {
                repository.adminAssignTask(action.memberId, action.title, action.instructions, action.durationSeconds, action.pointsReward)
                    .onSuccess { commit(StoreMutation.SetStatusBanner("Assignment sent to submissive.")) }
                    .onFailure { commit(StoreMutation.SetStatusBanner(it.message)) }
            }

            is AppAction.AdminOpenMemberChat -> {
                commit(
                    StoreMutation.SetActiveChat(
                        target = ActiveChatTarget(
                            threadId = action.member.threadId,
                            title = "${action.member.displayName} (${action.member.handle})",
                            isGroup = false,
                            isMasterSender = true
                        ),
                        screen = AppScreen.ENCRYPTED_CHAT_THREAD
                    )
                )
            }

            is AppAction.AdminApproveTaskProof -> scope.launch {
                repository.adminApproveTaskProof(action.challengeId)
                commit(StoreMutation.SetStatusBanner("Task proof approved (+15 bonus pts awarded)."))
            }

            is AppAction.AdminApproveDirectiveProof -> scope.launch {
                repository.adminApproveDirectiveProof(action.directiveId)
                commit(StoreMutation.SetStatusBanner("Protocol proof approved (+15 bonus pts awarded)."))
            }

            is AppAction.AdminPickOutfit -> scope.launch {
                repository.adminPickOutfit(action.mediaId)
                commit(StoreMutation.SetStatusBanner("Marked as Master's Outfit Pick for Tonight!"))
            }

            // --- Submissive KYC & Profile ---
            is AppAction.CompleteKycVerification -> scope.launch {
                repository.completeKycVerification(action.fullName, action.idType, action.idPhotoUri)
                    .onSuccess { commit(StoreMutation.SetStatusBanner("18+ ID submitted! Waiting for Master's KYC approval.")) }
                    .onFailure { err -> commit(StoreMutation.SetStatusBanner(err.message ?: "Unable to submit verification.")) }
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
                                isGroup = false,
                                isMasterSender = false
                            ),
                            screen = AppScreen.ENCRYPTED_CHAT_THREAD
                        )
                    )
                } else {
                    commit(StoreMutation.SetStatusBanner(check.exceptionOrNull()?.message ?: "Complete your checklist first."))
                }
            }

            AppAction.CloseEncryptedChat -> {
                val returnScreen = if (_state.value.gateState.isMasterAdmin) AppScreen.MASTER_DASHBOARD else AppScreen.MAIN_TABS
                commit(StoreMutation.SetActiveChat(null, returnScreen))
            }

            is AppAction.SendEncryptedMessage -> scope.launch {
                repository.sendEncryptedMessage(action.threadId, action.threadTitle, action.text, action.isGroup, action.asMaster)
                    .onFailure { commit(StoreMutation.SetStatusBanner(it.message)) }
            }

            is AppAction.SendVoiceMessage -> scope.launch {
                repository.sendVoiceMessage(action.threadId, action.threadTitle, action.audioPath, action.durationSeconds, action.asMaster)
                    .onSuccess { commit(StoreMutation.SetStatusBanner("Voice whisper sent.")) }
                    .onFailure { commit(StoreMutation.SetStatusBanner(it.message)) }
            }

            is AppAction.SendPhotoMessage -> scope.launch {
                repository.sendPhotoMessage(
                    threadId = action.threadId,
                    threadTitle = action.threadTitle,
                    photoUri = action.photoUri,
                    caption = action.caption,
                    isViewOnce = action.isViewOnce,
                    includeWatermark = action.includeWatermark,
                    asMaster = action.asMaster
                ).onSuccess {
                    commit(StoreMutation.SetStatusBanner(if (action.isViewOnce) "View-once photo sent." else "Private photo sent."))
                }.onFailure { commit(StoreMutation.SetStatusBanner(it.message)) }
            }

            is AppAction.MarkMessageViewed -> scope.launch { repository.markMessageViewed(action.messageId) }

            is AppAction.AddSelfFocusEntry -> scope.launch {
                repository.addSelfFocusEntry(action.category, action.title, action.reflectionNote, action.focusLevel)
                    .onSuccess { commit(StoreMutation.SetStatusBanner("Added to ${action.category.label} (+5 pts).")) }
                    .onFailure { commit(StoreMutation.SetStatusBanner(it.message)) }
            }

            is AppAction.ToggleSelfFocusCompleted -> scope.launch {
                repository.toggleSelfFocusCompleted(action.entry).onFailure { commit(StoreMutation.SetStatusBanner(it.message)) }
            }

            is AppAction.DeleteSelfFocusEntry -> scope.launch { repository.deleteSelfFocusEntry(action.id) }

            is AppAction.ToggleMasterDirective -> scope.launch {
                repository.toggleMasterDirectiveCompleted(action.directive).onFailure { commit(StoreMutation.SetStatusBanner(it.message)) }
            }

            is AppAction.SubmitDirectiveProof -> scope.launch {
                repository.submitDirectiveProof(action.directiveId, action.proofUri, action.proofNote)
                    .onSuccess { commit(StoreMutation.SetStatusBanner("Proof sent to Master (+15 pts).")) }
                    .onFailure { commit(StoreMutation.SetStatusBanner(it.message)) }
            }

            // --- Play Studio, Custom Items, Scene Agreement, Sub-Drop & Safety Timer ---
            is AppAction.AddVaultMedia -> scope.launch {
                repository.addVaultMedia(action.title, action.caption, action.folder, action.imageUri)
                    .onSuccess { commit(StoreMutation.SetStatusBanner("Saved blurred in '${action.folder}' (+10 pts).")) }
                    .onFailure { commit(StoreMutation.SetStatusBanner(it.message)) }
            }

            is AppAction.DeleteVaultMedia -> scope.launch {
                repository.deleteVaultMedia(action.id)
                commit(StoreMutation.SetStatusBanner("Removed from Sensual Vault."))
            }

            is AppAction.UpdateKinkChecklistStatus -> scope.launch { repository.updateKinkChecklistStatus(action.id, action.status) }

            is AppAction.AddCustomKinkChecklistItem -> scope.launch {
                repository.addCustomKinkChecklistItem(action.name, action.category, action.status)
                    .onSuccess { commit(StoreMutation.SetStatusBanner("Added '${action.name}' to your checklist.")) }
                    .onFailure { commit(StoreMutation.SetStatusBanner(it.message)) }
            }

            is AppAction.AddCustomPlayItem -> scope.launch {
                repository.addCustomPlayItem(
                    itemType = action.itemType,
                    title = action.title,
                    instructions = action.instructions,
                    linkedKinkName = action.linkedKinkName,
                    pointsReward = action.pointsReward,
                    createdByMaster = action.createdByMaster
                ).onSuccess {
                    val kind = if (action.itemType == "DARE") "Dare Wheel" else "Consequence Jar"
                    commit(StoreMutation.SetStatusBanner("Added '${action.title}' to $kind."))
                }.onFailure { commit(StoreMutation.SetStatusBanner(it.message)) }
            }

            is AppAction.DeleteCustomPlayItem -> scope.launch {
                repository.deleteCustomPlayItem(action.id)
            }

            is AppAction.CompleteDareWheel -> scope.launch {
                val total = repository.completeDareWheel(action.dareTitle, action.pointsReward)
                commit(StoreMutation.SetStatusBanner("Dare complete! +${action.pointsReward} pts (Total: $total pts)"))
            }

            is AppAction.CompleteTimedChallenge -> scope.launch {
                val total = repository.completeTimedChallenge(action.challenge, action.proofUri, action.proofNote)
                commit(StoreMutation.SetStatusBanner("Timed Tease done! +${action.challenge.pointsReward} pts (Total: $total pts)"))
            }

            is AppAction.RedeemDevotionReward -> scope.launch {
                repository.redeemDevotionReward(action.reward)
                    .onSuccess { remaining -> commit(StoreMutation.SetStatusBanner("Unlocked '${action.reward.title}'! ($remaining pts left)")) }
                    .onFailure { err -> commit(StoreMutation.SetStatusBanner(err.message ?: "Unable to redeem reward.")) }
            }

            is AppAction.SetCurrentMood -> scope.launch {
                repository.setCurrentMood(action.mood)
                commit(StoreMutation.SetStatusBanner("Headspace set to: ${action.mood}"))
            }

            is AppAction.SetBratLevel -> scope.launch { repository.setBratLevel(action.level) }

            is AppAction.RecordBratConsequenceDrawn -> scope.launch {
                repository.recordBratConsequenceDrawn(action.title)
                commit(StoreMutation.SetStatusBanner("Consequence drawn: ${action.title}"))
            }

            is AppAction.SetSafewordLevel -> scope.launch {
                repository.setSafewordLevel(action.level)
                if (action.level == SafewordLevel.RED) {
                    commit(StoreMutation.SetScreen(AppScreen.AFTERCARE, "SAFEWORD_RED_AFTERCARE"))
                    commit(StoreMutation.SetStatusBanner("RED safeword sent to Master. Calm Aftercare Mode & 24h care check-in active."))
                } else {
                    commit(StoreMutation.SetStatusBanner("Safeword updated to ${action.level.label}: ${action.level.summary}"))
                }
            }

            AppAction.SignalNeedAftercare -> scope.launch {
                repository.signalNeedAftercare()
                commit(StoreMutation.SetStatusBanner("Master notified & 24-hour sub-drop care reminder scheduled."))
            }

            is AppAction.SignSceneAgreement -> scope.launch {
                repository.signSceneAgreement(action.customNotes, action.shareToMaster)
                commit(StoreMutation.SetStatusBanner("Pre-Scene Agreement signed (+10 pts)."))
            }

            is AppAction.CompleteSubDropCheckIn -> scope.launch {
                repository.completeSubDropCheckIn(action.feelingNote)
                commit(StoreMutation.SetStatusBanner("Sub-drop care check-in saved (+10 pts)."))
            }

            is AppAction.StartSafetyTimer -> scope.launch {
                repository.startSafetyTimer(action.durationMinutes, action.trustedContact, action.locationNote)
                commit(StoreMutation.SetStatusBanner("Meet-up safety timer started for ${action.durationMinutes} min."))
            }

            AppAction.ConfirmSafetyTimerSafe -> scope.launch {
                repository.confirmSafetyTimerSafe()
                commit(StoreMutation.SetStatusBanner("Safe check-in confirmed. Safety timer cleared."))
            }

            is AppAction.AddRitualEvent -> scope.launch {
                repository.addRitualEvent(action.title, action.dayLabel, action.timeLabel, action.category)
                    .onSuccess { commit(StoreMutation.SetStatusBanner("Ritual added to your calendar.")) }
                    .onFailure { commit(StoreMutation.SetStatusBanner(it.message)) }
            }

            is AppAction.ToggleRitualEvent -> scope.launch { repository.toggleRitualEvent(action.event) }
            is AppAction.DeleteRitualEvent -> scope.launch { repository.deleteRitualEvent(action.id) }

            is AppAction.SetDecoyVisible -> commit(StoreMutation.SetDecoyVisible(action.visible))
            is AppAction.UpdateDiscreetMode -> scope.launch {
                repository.updateDiscreetMode(action.enabled, action.coverTitle)
                commit(StoreMutation.SetStatusBanner(if (action.enabled) "Discreet cover turned on." else "Discreet cover turned off."))
            }

            is AppAction.ToggleLauncherIconDisguise -> scope.launch {
                DeviceEffectsHelper.setDisguisedLauncherIcon(action.context, action.disguised)
                repository.setLauncherDisguised(action.disguised)
                commit(
                    StoreMutation.SetStatusBanner(
                        if (action.disguised) "Home-screen icon disguised as 'Daily Notes'."
                        else "Home-screen icon restored to 'Happy Place'."
                    )
                )
            }

            is AppAction.SetShakeToHideEnabled -> scope.launch {
                repository.setShakeToHideEnabled(action.enabled)
                commit(StoreMutation.SetStatusBanner(if (action.enabled) "Shake & flip-down Quick-Hide turned on." else "Shake Quick-Hide turned off."))
            }

            is AppAction.SetHapticsEnabled -> scope.launch {
                repository.setHapticsEnabled(action.enabled)
                commit(StoreMutation.SetStatusBanner(if (action.enabled) "Sensual timer haptics turned on." else "Haptics turned off."))
            }

            is AppAction.UpdateAutoLockMinutes -> scope.launch {
                repository.updateAutoLockMinutes(action.minutes)
                val label = if (action.minutes == 0) "Off" else "${action.minutes} min"
                commit(StoreMutation.SetStatusBanner("Auto-lock timer set to $label."))
            }

            is AppAction.SetPrivacyPin -> scope.launch {
                repository.setPrivacyPin(action.pin)
                    .onSuccess { commit(StoreMutation.SetStatusBanner(if (action.pin == null) "Privacy PIN removed." else "4-digit Privacy PIN saved.")) }
                    .onFailure { commit(StoreMutation.SetStatusBanner(it.message)) }
            }

            AppAction.LockWithPin -> {
                if (_state.value.gateState.pinEnabled) commit(StoreMutation.SetPinLock(true, null))
            }

            is AppAction.VerifyPrivacyPin -> scope.launch {
                val ok = repository.verifyPrivacyPin(action.enteredPin)
                if (ok) commit(StoreMutation.SetPinLock(false, null))
                else commit(StoreMutation.SetPinLock(true, "Incorrect PIN. Please try again."))
            }

            AppAction.UnlockPinViaBiometric -> commit(StoreMutation.SetPinLock(false, null))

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
                ).onSuccess { commit(StoreMutation.SetStatusBanner("Memory saved privately.")) }
                    .onFailure { commit(StoreMutation.SetStatusBanner(it.message)) }
            }

            is AppAction.DeleteMemory -> scope.launch { repository.deleteMemory(action.id) }

            is AppAction.UpdatePrivacySettings -> scope.launch {
                repository.updatePrivacySettings(action.privateMode, action.screenshotProtection, action.hideDistance, action.locationConsent)
            }

            is AppAction.MarkNotificationRead -> scope.launch { repository.markNotificationRead(action.id) }
            AppAction.MarkAllNotificationsRead -> scope.launch { repository.markAllNotificationsRead() }
            AppAction.ClearStatusBanner -> commit(StoreMutation.SetStatusBanner(null))
        }
    }
}
