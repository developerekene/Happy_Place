package com.devekene.happyplace.store

import com.devekene.happyplace.data.local.AnonymousSubProgressEntity
import com.devekene.happyplace.data.local.AppGateState
import com.devekene.happyplace.data.local.AppNotificationEntity
import com.devekene.happyplace.data.local.ChatThreadSummary
import com.devekene.happyplace.data.local.MasterDirectiveEntity
import com.devekene.happyplace.data.local.MemoryTagEntity
import com.devekene.happyplace.data.local.PdfDownloadResult
import com.devekene.happyplace.data.local.SelfFocusEntryEntity
import com.devekene.happyplace.data.local.UserProfileEntity
import com.devekene.happyplace.ui.navigation.AppScreen
import com.devekene.happyplace.ui.navigation.MainTab

data class ActiveChatTarget(
    val threadId: String,
    val title: String,
    val isGroup: Boolean
)

data class AuthUiState(
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val pendingResetEmail: String? = null,
    val simulatedResetCode: String? = null
)

data class AgreementPdfUiState(
    val isGenerating: Boolean = false,
    val downloadedPdf: PdfDownloadResult? = null,
    val errorMessage: String? = null
)

/**
 * Single immutable Redux state tree for the entire Happy Place application.
 * Hydrated continuously from Room + DataStore to simulate a persistent backend.
 */
data class AppState(
    val currentScreen: AppScreen = AppScreen.SPLASH,
    val selectedTab: MainTab = MainTab.DASHBOARD,
    val gateState: AppGateState = AppGateState(),
    val userProfile: UserProfileEntity? = null,
    val selfFocusEntries: List<SelfFocusEntryEntity> = emptyList(),
    val anonymousSubProgress: List<AnonymousSubProgressEntity> = emptyList(),
    val masterDirectives: List<MasterDirectiveEntity> = emptyList(),
    val chatThreads: List<ChatThreadSummary> = emptyList(),
    val memories: List<MemoryTagEntity> = emptyList(),
    val notifications: List<AppNotificationEntity> = emptyList(),
    val authUiState: AuthUiState = AuthUiState(),
    val pdfUiState: AgreementPdfUiState = AgreementPdfUiState(),
    val activeChatTarget: ActiveChatTarget? = null,
    val statusBanner: String? = null,
    val keyFingerprint: String = "",
    val lastSyncedAction: String = "STORE_INIT"
)
