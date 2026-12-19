package com.devekene.happyplace.store

import android.content.Context
import com.devekene.happyplace.data.local.DevotionRewardEntity
import com.devekene.happyplace.data.local.KinkConsentStatus
import com.devekene.happyplace.data.local.MasterDirectiveEntity
import com.devekene.happyplace.data.local.ProfileVisibility
import com.devekene.happyplace.data.local.RitualEventEntity
import com.devekene.happyplace.data.local.SafewordLevel
import com.devekene.happyplace.data.local.SelfFocusCategory
import com.devekene.happyplace.data.local.SelfFocusEntryEntity
import com.devekene.happyplace.data.local.TimedChallengeEntity
import com.devekene.happyplace.ui.navigation.AppScreen
import com.devekene.happyplace.ui.navigation.MainTab

/**
 * Unidirectional Redux Actions representing every user intent and persistent backend command.
 */
sealed interface AppAction {
    // Navigation & Flow
    data object ResolveInitialDestination : AppAction
    data object CompleteOnboarding : AppAction
    data class NavigateTo(val screen: AppScreen) : AppAction
    data class SelectTab(val tab: MainTab) : AppAction
    data object OpenAftercareMode : AppAction
    data object CloseAftercareMode : AppAction

    // Disclosure Agreement (Sign, automatically download PDF, and proceed once)
    data class SubmitAndDownloadAgreement(
        val context: Context,
        val initials: String,
        val strokes: List<List<Pair<Float, Float>>>,
        val padWidth: Float,
        val padHeight: Float
    ) : AppAction

    // Auth (Email/Password + Google + Forgot Password + Biometric)
    data class SignUpWithEmail(val email: String, val password: String) : AppAction
    data class ContinueWithGoogle(val googleEmail: String, val displayName: String) : AppAction
    data class LoginWithEmail(val emailOrHandle: String, val password: String) : AppAction
    data class RequestPasswordReset(val emailOrHandle: String) : AppAction
    data class CompletePasswordReset(val enteredCode: String, val newPassword: String) : AppAction
    data object BiometricUnlockSuccess : AppAction
    data object Logout : AppAction
    data object ClearAuthMessages : AppAction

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
        val isGroup: Boolean
    ) : AppAction

    data class SendVoiceMessage(
        val threadId: String,
        val threadTitle: String,
        val audioPath: String,
        val durationSeconds: Int
    ) : AppAction

    data class SendPhotoMessage(
        val threadId: String,
        val threadTitle: String,
        val photoUri: String,
        val caption: String,
        val isViewOnce: Boolean,
        val includeWatermark: Boolean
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

    // 15 New Play, Sensual, Safety & Discretion Features
    data class AddVaultMedia(
        val title: String,
        val caption: String,
        val category: String,
        val imageUri: String
    ) : AppAction

    data class DeleteVaultMedia(val id: Long) : AppAction
    data class UpdateKinkChecklistStatus(val id: Long, val status: KinkConsentStatus) : AppAction
    data class AddCustomKinkChecklistItem(
        val name: String,
        val category: String,
        val status: KinkConsentStatus
    ) : AppAction

    data class CompleteDareWheel(val dareTitle: String, val pointsReward: Int) : AppAction
    data class CompleteTimedChallenge(val challenge: TimedChallengeEntity) : AppAction
    data class RedeemDevotionReward(val reward: DevotionRewardEntity) : AppAction
    data class SetCurrentMood(val mood: String) : AppAction
    data class SetBratLevel(val level: Int) : AppAction
    data class RecordBratConsequenceDrawn(val title: String) : AppAction
    data class SetSafewordLevel(val level: SafewordLevel) : AppAction
    data object SignalNeedAftercare : AppAction

    data class AddRitualEvent(
        val title: String,
        val dayLabel: String,
        val timeLabel: String,
        val category: String
    ) : AppAction

    data class ToggleRitualEvent(val event: RitualEventEntity) : AppAction
    data class DeleteRitualEvent(val id: Long) : AppAction

    // Discreet Decoy Screen & Auto-Lock PIN
    data class SetDecoyVisible(val visible: Boolean) : AppAction
    data class UpdateDiscreetMode(val enabled: Boolean, val coverTitle: String? = null) : AppAction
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
