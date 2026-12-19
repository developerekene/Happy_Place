package com.devekene.happyplace.store

import android.content.Context
import com.devekene.happyplace.data.local.DevotionRewardEntity
import com.devekene.happyplace.data.local.KinkConsentStatus
import com.devekene.happyplace.data.local.ManagedMemberEntity
import com.devekene.happyplace.data.local.MasterDirectiveEntity
import com.devekene.happyplace.data.local.MemberAccountStatus
import com.devekene.happyplace.data.local.ProfileVisibility
import com.devekene.happyplace.data.local.RitualEventEntity
import com.devekene.happyplace.data.local.SafewordLevel
import com.devekene.happyplace.data.local.SelfFocusCategory
import com.devekene.happyplace.data.local.SelfFocusEntryEntity
import com.devekene.happyplace.data.local.TimedChallengeEntity
import com.devekene.happyplace.ui.navigation.AppScreen
import com.devekene.happyplace.ui.navigation.MainTab

sealed interface AppAction {
    // Navigation & Flow
    data object ResolveInitialDestination : AppAction
    data object CompleteOnboarding : AppAction
    data class NavigateTo(val screen: AppScreen) : AppAction
    data class SelectTab(val tab: MainTab) : AppAction
    data object OpenAftercareMode : AppAction
    data object CloseAftercareMode : AppAction

    // Disclosure Agreement
    data class SubmitAndDownloadAgreement(
        val context: Context,
        val initials: String,
        val strokes: List<List<Pair<Float, Float>>>,
        val padWidth: Float,
        val padHeight: Float
    ) : AppAction

    // Auth (Submissive + Master Super Admin domdaddye@gmail.com)
    data class SignUpWithEmail(val email: String, val password: String) : AppAction
    data class ContinueWithGoogle(val googleEmail: String, val displayName: String) : AppAction
    data class LoginWithEmail(val emailOrHandle: String, val password: String) : AppAction
    data class RequestPasswordReset(val emailOrHandle: String) : AppAction
    data class CompletePasswordReset(val enteredCode: String, val newPassword: String) : AppAction
    data object BiometricUnlockSuccess : AppAction
    data object Logout : AppAction
    data object ClearAuthMessages : AppAction

    // Master Super Admin Actions (domdaddye@gmail.com)
    data class AdminApproveKyc(val memberId: String) : AppAction
    data class AdminRejectKyc(val memberId: String, val reason: String) : AppAction
    data class AdminSetMemberStatus(val memberId: String, val status: MemberAccountStatus) : AppAction
    data class AdminAdjustMemberPoints(val memberId: String, val delta: Int, val note: String) : AppAction
    data class AdminAssignTask(
        val memberId: String,
        val title: String,
        val instructions: String,
        val durationSeconds: Int,
        val pointsReward: Int
    ) : AppAction
    data class AdminOpenMemberChat(val member: ManagedMemberEntity) : AppAction
    data class AdminApproveTaskProof(val challengeId: String) : AppAction
    data class AdminApproveDirectiveProof(val directiveId: String) : AppAction
    data class AdminPickOutfit(val mediaId: Long) : AppAction

    // Identity Check (18+ KYC)
    data class CompleteKycVerification(
        val fullName: String,
        val idType: String,
        val idPhotoUri: String
    ) : AppAction

    // Profile Update
    data class UpdateFullProfile(
        val handle: String,
        val displayName: String,
        val bio: String,
        val interestsCsv: String,
        val boundariesNote: String,
        val city: String,
        val roleFocus: String,
        val visibility: ProfileVisibility,
        val biometricLocked: Boolean
    ) : AppAction

    data class UpdateVisibility(val visibility: ProfileVisibility) : AppAction

    // Master Access, Self-Focus Studio & Private Chat
    data object OpenMasterChat : AppAction
    data object CloseEncryptedChat : AppAction
    data class SendEncryptedMessage(
        val threadId: String,
        val threadTitle: String,
        val text: String,
        val isGroup: Boolean,
        val asMaster: Boolean = false
    ) : AppAction

    data class SendVoiceMessage(
        val threadId: String,
        val threadTitle: String,
        val audioPath: String,
        val durationSeconds: Int,
        val asMaster: Boolean = false
    ) : AppAction

    data class SendPhotoMessage(
        val threadId: String,
        val threadTitle: String,
        val photoUri: String,
        val caption: String,
        val isViewOnce: Boolean,
        val includeWatermark: Boolean,
        val asMaster: Boolean = false
    ) : AppAction

    data class MarkMessageViewed(val messageId: Long) : AppAction

    data class AddSelfFocusEntry(
        val category: SelfFocusCategory,
        val title: String,
        val reflectionNote: String,
        val focusLevel: String
    ) : AppAction

    data class ToggleSelfFocusCompleted(val entry: SelfFocusEntryEntity) : AppAction
    data class DeleteSelfFocusEntry(val id: Long) : AppAction
    data class ToggleMasterDirective(val directive: MasterDirectiveEntity) : AppAction
    data class SubmitDirectiveProof(val directiveId: String, val proofUri: String?, val proofNote: String) : AppAction

    // Play, Sensual Vault Folders, Custom Dares/Consequences, Scene Agreement, Safety & Care
    data class AddVaultMedia(
        val title: String,
        val caption: String,
        val folder: String,
        val imageUri: String
    ) : AppAction

    data class DeleteVaultMedia(val id: Long) : AppAction
    data class UpdateKinkChecklistStatus(val id: Long, val status: KinkConsentStatus) : AppAction
    data class AddCustomKinkChecklistItem(
        val name: String,
        val category: String,
        val status: KinkConsentStatus
    ) : AppAction

    data class AddCustomPlayItem(
        val itemType: String, // "DARE" or "CONSEQUENCE"
        val title: String,
        val instructions: String,
        val linkedKinkName: String,
        val pointsReward: Int,
        val createdByMaster: Boolean = false
    ) : AppAction

    data class DeleteCustomPlayItem(val id: Long) : AppAction

    data class CompleteDareWheel(val dareTitle: String, val pointsReward: Int) : AppAction
    data class CompleteTimedChallenge(
        val challenge: TimedChallengeEntity,
        val proofUri: String? = null,
        val proofNote: String? = null
    ) : AppAction
    data class RedeemDevotionReward(val reward: DevotionRewardEntity) : AppAction
    data class SetCurrentMood(val mood: String) : AppAction
    data class SetBratLevel(val level: Int) : AppAction
    data class RecordBratConsequenceDrawn(val title: String) : AppAction
    data class SetSafewordLevel(val level: SafewordLevel) : AppAction
    data object SignalNeedAftercare : AppAction

    data class SignSceneAgreement(val customNotes: String, val shareToMaster: Boolean) : AppAction
    data class CompleteSubDropCheckIn(val feelingNote: String) : AppAction
    data class StartSafetyTimer(val durationMinutes: Int, val trustedContact: String, val locationNote: String) : AppAction
    data object ConfirmSafetyTimerSafe : AppAction

    data class AddRitualEvent(
        val title: String,
        val dayLabel: String,
        val timeLabel: String,
        val category: String
    ) : AppAction

    data class ToggleRitualEvent(val event: RitualEventEntity) : AppAction
    data class DeleteRitualEvent(val id: Long) : AppAction

    // Discreet Decoy Screen, Launcher Icon Disguise, Shake-to-Hide, Haptics & PIN
    data class SetDecoyVisible(val visible: Boolean) : AppAction
    data class UpdateDiscreetMode(val enabled: Boolean, val coverTitle: String? = null) : AppAction
    data class ToggleLauncherIconDisguise(val context: Context, val disguised: Boolean) : AppAction
    data class SetShakeToHideEnabled(val enabled: Boolean) : AppAction
    data class SetHapticsEnabled(val enabled: Boolean) : AppAction
    data class UpdateAutoLockMinutes(val minutes: Int) : AppAction
    data class SetPrivacyPin(val pin: String?) : AppAction
    data object LockWithPin : AppAction
    data class VerifyPrivacyPin(val enteredPin: String) : AppAction
    data object UnlockPinViaBiometric : AppAction

    // Memories, Alerts & Privacy Settings
    data class AddMemoryTag(
        val title: String,
        val note: String,
        val placeLabel: String,
        val latitude: Double?,
        val longitude: Double?,
        val moodTag: String,
        val privacyLevel: String,
        val photoUri: String?
    ) : AppAction

    data class DeleteMemory(val id: Long) : AppAction
    data class UpdatePrivacySettings(
        val privateMode: Boolean? = null,
        val screenshotProtection: Boolean? = null,
        val hideDistance: Boolean? = null,
        val locationConsent: Boolean? = null
    ) : AppAction

    data class MarkNotificationRead(val id: Long) : AppAction
    data object MarkAllNotificationsRead : AppAction
    data object ClearStatusBanner : AppAction
}
