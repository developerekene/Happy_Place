package com.devekene.happyplace.store

import com.devekene.happyplace.data.local.AnonymousSubProgressEntity
import com.devekene.happyplace.data.local.AppGateState
import com.devekene.happyplace.data.local.AppNotificationEntity
import com.devekene.happyplace.data.local.ChatThreadSummary
import com.devekene.happyplace.data.local.CustomPlayItemEntity
import com.devekene.happyplace.data.local.DevotionRewardEntity
import com.devekene.happyplace.data.local.KinkChecklistEntity
import com.devekene.happyplace.data.local.ManagedMemberEntity
import com.devekene.happyplace.data.local.MasterDirectiveEntity
import com.devekene.happyplace.data.local.MemoryTagEntity
import com.devekene.happyplace.data.local.MoodLogEntity
import com.devekene.happyplace.data.local.ObedienceRank
import com.devekene.happyplace.data.local.PdfDownloadResult
import com.devekene.happyplace.data.local.RitualEventEntity
import com.devekene.happyplace.data.local.SelfFocusCategory
import com.devekene.happyplace.data.local.SelfFocusEntryEntity
import com.devekene.happyplace.data.local.TimedChallengeEntity
import com.devekene.happyplace.data.local.UserProfileEntity
import com.devekene.happyplace.data.local.VaultMediaEntity
import com.devekene.happyplace.ui.navigation.AppScreen
import com.devekene.happyplace.ui.navigation.MainTab

data class ActiveChatTarget(
    val threadId: String,
    val title: String,
    val isGroup: Boolean,
    val isMasterSender: Boolean = false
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

data class MasterChatReadiness(
    val kycCompleted: Boolean = false,
    val profileCompleted: Boolean = false,
    val kinksAdded: Boolean = false,
    val protocolsAdded: Boolean = false,
    val fantasiesAdded: Boolean = false
) {
    val completedSteps: Int
        get() = listOf(
            kycCompleted,
            profileCompleted,
            kinksAdded,
            protocolsAdded,
            fantasiesAdded
        ).count { it }

    val totalSteps: Int = 5

    val isReady: Boolean
        get() = completedSteps == totalSteps

    fun missingSummary(): String {
        val missing = buildList {
            if (!kycCompleted) add("Master-approved 18+ identity verification (KYC)")
            if (!profileCompleted) add("all profile details")
            if (!kinksAdded) add("your kinks")
            if (!protocolsAdded) add("your protocols")
            if (!fantasiesAdded) add("your sexual fantasies")
        }
        return if (missing.isEmpty()) ""
        else "Complete ${missing.joinToString(", ")} before messaging Master."
    }
}

data class AppState(
    val currentScreen: AppScreen = AppScreen.SPLASH,
    val selectedTab: MainTab = MainTab.DASHBOARD,
    val gateState: AppGateState = AppGateState(),
    val userProfile: UserProfileEntity? = null,
    val managedMembers: List<ManagedMemberEntity> = emptyList(),
    val selfFocusEntries: List<SelfFocusEntryEntity> = emptyList(),
    val anonymousSubProgress: List<AnonymousSubProgressEntity> = emptyList(),
    val masterDirectives: List<MasterDirectiveEntity> = emptyList(),
    val chatThreads: List<ChatThreadSummary> = emptyList(),
    val memories: List<MemoryTagEntity> = emptyList(),
    val notifications: List<AppNotificationEntity> = emptyList(),
    val vaultMedia: List<VaultMediaEntity> = emptyList(),
    val kinkChecklist: List<KinkChecklistEntity> = emptyList(),
    val timedChallenges: List<TimedChallengeEntity> = emptyList(),
    val devotionRewards: List<DevotionRewardEntity> = emptyList(),
    val ritualEvents: List<RitualEventEntity> = emptyList(),
    val customPlayItems: List<CustomPlayItemEntity> = emptyList(),
    val moodLogs: List<MoodLogEntity> = emptyList(),
    val isDecoyVisible: Boolean = false,
    val isPinLocked: Boolean = false,
    val pinError: String? = null,
    val authUiState: AuthUiState = AuthUiState(),
    val pdfUiState: AgreementPdfUiState = AgreementPdfUiState(),
    val activeChatTarget: ActiveChatTarget? = null,
    val statusBanner: String? = null,
    val keyFingerprint: String = "",
    val lastSyncedAction: String = "STORE_INIT"
) {
    val obedienceRank: ObedienceRank
        get() = ObedienceRank.fromPoints(gateState.devotionPoints)

    val masterReadiness: MasterChatReadiness
        get() {
            val profile = userProfile
            val profileDone = profile != null &&
                profile.displayName.isNotBlank() &&
                profile.handle.removePrefix("@").isNotBlank() &&
                profile.city.isNotBlank() &&
                profile.roleFocus.isNotBlank() &&
                profile.bio.isNotBlank() &&
                profile.boundariesNote.isNotBlank()

            return MasterChatReadiness(
                kycCompleted = gateState.identityVerified,
                profileCompleted = profileDone,
                kinksAdded = selfFocusEntries.any { it.category == SelfFocusCategory.KINK.name },
                protocolsAdded = selfFocusEntries.any { it.category == SelfFocusCategory.PROTOCOL.name },
                fantasiesAdded = selfFocusEntries.any { it.category == SelfFocusCategory.FANTASY.name }
            )
        }
}
