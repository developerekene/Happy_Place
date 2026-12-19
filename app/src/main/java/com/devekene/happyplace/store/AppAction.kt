package com.devekene.happyplace.store

import android.content.Context
import com.devekene.happyplace.data.local.MasterDirectiveEntity
import com.devekene.happyplace.data.local.ProfileVisibility
import com.devekene.happyplace.data.local.SelfFocusCategory
import com.devekene.happyplace.data.local.SelfFocusEntryEntity
import com.devekene.happyplace.ui.navigation.AppScreen
import com.devekene.happyplace.ui.navigation.MainTab

/**
 * Unidirectional Redux Actions representing every user intent and simulated backend command.
 */
sealed interface AppAction {
    // Navigation & Flow
    data object ResolveInitialDestination : AppAction
    data object CompleteOnboarding : AppAction
    data class NavigateTo(val screen: AppScreen) : AppAction
    data class SelectTab(val tab: MainTab) : AppAction

    // Disclosure Agreement (Sign, automatically download PDF, and proceed once)
    data class SubmitAndDownloadAgreement(
        val context: Context,
        val initials: String,
        val strokes: List<List<Pair<Float, Float>>>,
        val padWidth: Float,
        val padHeight: Float
    ) : AppAction

    // Simulated Backend Auth (Email/Password + Google + Forgot Password + Biometric)
    data class SignUpWithEmail(
        val email: String,
        val password: String
    ) : AppAction

    data class ContinueWithGoogle(
        val googleEmail: String,
        val displayName: String
    ) : AppAction

    data class LoginWithEmail(
        val emailOrHandle: String,
        val password: String
    ) : AppAction

    data class RequestPasswordReset(val emailOrHandle: String) : AppAction

    data class CompletePasswordReset(
        val enteredCode: String,
        val newPassword: String
    ) : AppAction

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

    data class AddSelfFocusEntry(
        val category: SelfFocusCategory,
        val title: String,
        val reflectionNote: String,
        val focusLevel: String
    ) : AppAction

    data class ToggleSelfFocusCompleted(val entry: SelfFocusEntryEntity) : AppAction
    data class DeleteSelfFocusEntry(val id: Long) : AppAction
    data class ToggleMasterDirective(val directive: MasterDirectiveEntity) : AppAction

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
