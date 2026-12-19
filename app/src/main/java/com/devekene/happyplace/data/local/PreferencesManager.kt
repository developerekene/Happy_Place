package com.devekene.happyplace.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.happyPlaceDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "happy_place_prefs"
)

data class AppGateState(
    val agreementSigned: Boolean = false,
    val agreementSignatureHash: String = "",
    val agreementInitials: String = "",
    val agreementSignedAt: Long = 0L,
    val agreementPdfPath: String = "",
    val onboardingCompleted: Boolean = false,
    val identityVerified: Boolean = false,
    val kycStatus: String = "",
    val idDocumentType: String = "",
    val idVerificationDigest: String = "",
    val verifiedAt: Long = 0L,
    val termsAccepted: Boolean = false,
    val termsAcceptedAt: Long = 0L,
    val locationConsentGranted: Boolean = false,
    val accountCreated: Boolean = false,
    val registeredEmail: String = "",
    val registeredHandle: String = "",
    val registeredPasswordHash: String = "",
    val isLoggedIn: Boolean = false,
    val isMasterAdmin: Boolean = false,
    val localAccountStatus: String = MemberAccountStatus.ACTIVE.name,
    val biometricEnrolled: Boolean = false,
    val biometricEnrolledAt: Long = 0L,
    val privateModeEnabled: Boolean = true,
    val screenshotProtectionEnabled: Boolean = true,
    val hideDistanceEnabled: Boolean = false,
    val autoLockMinutes: Int = 1,
    val currentMood: String = "Playful",
    val devotionPoints: Int = 45,
    val bratLevel: Int = 25,
    val safewordLevel: String = SafewordLevel.GREEN.name,
    val discreetModeEnabled: Boolean = false,
    val discreetCoverTitle: String = "Daily Notes",
    val launcherDisguised: Boolean = false,
    val shakeToHideEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val pinEnabled: Boolean = false,
    val pinHash: String = "",
    val sceneAgreementSignedAt: Long = 0L,
    val sceneAgreementNotes: String = "",
    val subDropReminderAt: Long = 0L,
    val subDropCareNote: String = "",
    val safetyTimerEndAt: Long = 0L,
    val safetyTrustedContact: String = "",
    val safetyLocationNote: String = ""
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val AGREEMENT_SIGNED = booleanPreferencesKey("agreement_signed")
        val AGREEMENT_SIG_HASH = stringPreferencesKey("agreement_sig_hash")
        val AGREEMENT_INITIALS = stringPreferencesKey("agreement_initials")
        val AGREEMENT_SIGNED_AT = longPreferencesKey("agreement_signed_at")
        val AGREEMENT_PDF_PATH = stringPreferencesKey("agreement_pdf_path")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val IDENTITY_VERIFIED = booleanPreferencesKey("identity_verified")
        val KYC_STATUS = stringPreferencesKey("kyc_status")
        val ID_DOCUMENT_TYPE = stringPreferencesKey("id_document_type")
        val ID_VERIFICATION_DIGEST = stringPreferencesKey("id_verification_digest")
        val VERIFIED_AT = longPreferencesKey("verified_at")
        val TERMS_ACCEPTED = booleanPreferencesKey("terms_accepted")
        val TERMS_ACCEPTED_AT = longPreferencesKey("terms_accepted_at")
        val LOCATION_CONSENT = booleanPreferencesKey("location_consent_granted")
        val ACCOUNT_CREATED = booleanPreferencesKey("account_created")
        val REGISTERED_EMAIL = stringPreferencesKey("registered_email")
        val REGISTERED_HANDLE = stringPreferencesKey("registered_handle")
        val REGISTERED_PASSWORD_HASH = stringPreferencesKey("registered_password_hash")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val IS_MASTER_ADMIN = booleanPreferencesKey("is_master_admin")
        val LOCAL_ACCOUNT_STATUS = stringPreferencesKey("local_account_status")
        val BIOMETRIC_ENROLLED = booleanPreferencesKey("biometric_enrolled")
        val BIOMETRIC_ENROLLED_AT = longPreferencesKey("biometric_enrolled_at")
        val PRIVATE_MODE = booleanPreferencesKey("private_mode_enabled")
        val SCREENSHOT_PROTECTION = booleanPreferencesKey("screenshot_protection_enabled")
        val HIDE_DISTANCE = booleanPreferencesKey("hide_distance_enabled")
        val AUTO_LOCK_MINUTES = intPreferencesKey("auto_lock_minutes")
        val CURRENT_MOOD = stringPreferencesKey("current_mood")
        val DEVOTION_POINTS = intPreferencesKey("devotion_points")
        val BRAT_LEVEL = intPreferencesKey("brat_level")
        val SAFEWORD_LEVEL = stringPreferencesKey("safeword_level")
        val DISCREET_MODE = booleanPreferencesKey("discreet_mode_enabled")
        val DISCREET_COVER_TITLE = stringPreferencesKey("discreet_cover_title")
        val LAUNCHER_DISGUISED = booleanPreferencesKey("launcher_disguised")
        val SHAKE_TO_HIDE = booleanPreferencesKey("shake_to_hide_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val PIN_ENABLED = booleanPreferencesKey("pin_enabled")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val SCENE_AGREEMENT_AT = longPreferencesKey("scene_agreement_at")
        val SCENE_AGREEMENT_NOTES = stringPreferencesKey("scene_agreement_notes")
        val SUBDROP_REMINDER_AT = longPreferencesKey("subdrop_reminder_at")
        val SUBDROP_CARE_NOTE = stringPreferencesKey("subdrop_care_note")
        val SAFETY_TIMER_END_AT = longPreferencesKey("safety_timer_end_at")
        val SAFETY_TRUSTED_CONTACT = stringPreferencesKey("safety_trusted_contact")
        val SAFETY_LOCATION_NOTE = stringPreferencesKey("safety_location_note")
    }

    val gateState: Flow<AppGateState> = context.happyPlaceDataStore.data.map { prefs ->
        AppGateState(
            agreementSigned = prefs[Keys.AGREEMENT_SIGNED] ?: false,
            agreementSignatureHash = prefs[Keys.AGREEMENT_SIG_HASH] ?: "",
            agreementInitials = prefs[Keys.AGREEMENT_INITIALS] ?: "",
            agreementSignedAt = prefs[Keys.AGREEMENT_SIGNED_AT] ?: 0L,
            agreementPdfPath = prefs[Keys.AGREEMENT_PDF_PATH] ?: "",
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            identityVerified = prefs[Keys.IDENTITY_VERIFIED] ?: false,
            kycStatus = prefs[Keys.KYC_STATUS] ?: "",
            idDocumentType = prefs[Keys.ID_DOCUMENT_TYPE] ?: "",
            idVerificationDigest = prefs[Keys.ID_VERIFICATION_DIGEST] ?: "",
            verifiedAt = prefs[Keys.VERIFIED_AT] ?: 0L,
            termsAccepted = prefs[Keys.TERMS_ACCEPTED] ?: false,
            termsAcceptedAt = prefs[Keys.TERMS_ACCEPTED_AT] ?: 0L,
            locationConsentGranted = prefs[Keys.LOCATION_CONSENT] ?: false,
            accountCreated = prefs[Keys.ACCOUNT_CREATED] ?: false,
            registeredEmail = prefs[Keys.REGISTERED_EMAIL] ?: "",
            registeredHandle = prefs[Keys.REGISTERED_HANDLE] ?: "",
            registeredPasswordHash = prefs[Keys.REGISTERED_PASSWORD_HASH] ?: "",
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
            isMasterAdmin = prefs[Keys.IS_MASTER_ADMIN] ?: false,
            localAccountStatus = prefs[Keys.LOCAL_ACCOUNT_STATUS] ?: MemberAccountStatus.ACTIVE.name,
            biometricEnrolled = prefs[Keys.BIOMETRIC_ENROLLED] ?: false,
            biometricEnrolledAt = prefs[Keys.BIOMETRIC_ENROLLED_AT] ?: 0L,
            privateModeEnabled = prefs[Keys.PRIVATE_MODE] ?: true,
            screenshotProtectionEnabled = prefs[Keys.SCREENSHOT_PROTECTION] ?: true,
            hideDistanceEnabled = prefs[Keys.HIDE_DISTANCE] ?: false,
            autoLockMinutes = prefs[Keys.AUTO_LOCK_MINUTES] ?: 1,
            currentMood = prefs[Keys.CURRENT_MOOD] ?: "Playful",
            devotionPoints = prefs[Keys.DEVOTION_POINTS] ?: 45,
            bratLevel = prefs[Keys.BRAT_LEVEL] ?: 25,
            safewordLevel = prefs[Keys.SAFEWORD_LEVEL] ?: SafewordLevel.GREEN.name,
            discreetModeEnabled = prefs[Keys.DISCREET_MODE] ?: false,
            discreetCoverTitle = prefs[Keys.DISCREET_COVER_TITLE] ?: "Daily Notes",
            launcherDisguised = prefs[Keys.LAUNCHER_DISGUISED] ?: false,
            shakeToHideEnabled = prefs[Keys.SHAKE_TO_HIDE] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            pinEnabled = prefs[Keys.PIN_ENABLED] ?: false,
            pinHash = prefs[Keys.PIN_HASH] ?: "",
            sceneAgreementSignedAt = prefs[Keys.SCENE_AGREEMENT_AT] ?: 0L,
            sceneAgreementNotes = prefs[Keys.SCENE_AGREEMENT_NOTES] ?: "",
            subDropReminderAt = prefs[Keys.SUBDROP_REMINDER_AT] ?: 0L,
            subDropCareNote = prefs[Keys.SUBDROP_CARE_NOTE] ?: "",
            safetyTimerEndAt = prefs[Keys.SAFETY_TIMER_END_AT] ?: 0L,
            safetyTrustedContact = prefs[Keys.SAFETY_TRUSTED_CONTACT] ?: "",
            safetyLocationNote = prefs[Keys.SAFETY_LOCATION_NOTE] ?: ""
        )
    }

    suspend fun saveAgreementSigned(
        initials: String,
        signatureHash: String,
        timestamp: Long,
        pdfPath: String = ""
    ) {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.AGREEMENT_SIGNED] = true
            prefs[Keys.AGREEMENT_INITIALS] = initials
            prefs[Keys.AGREEMENT_SIG_HASH] = signatureHash
            prefs[Keys.AGREEMENT_SIGNED_AT] = timestamp
            if (pdfPath.isNotBlank()) prefs[Keys.AGREEMENT_PDF_PATH] = pdfPath
            prefs[Keys.TERMS_ACCEPTED] = true
            prefs[Keys.TERMS_ACCEPTED_AT] = timestamp
        }
    }

    suspend fun saveOnboardingCompleted() {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun saveIdentityVerified(
        docType: String,
        digest: String,
        timestamp: Long,
        approved: Boolean = true
    ) {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.IDENTITY_VERIFIED] = approved
            prefs[Keys.KYC_STATUS] = if (approved) KycReviewStatus.APPROVED.name else KycReviewStatus.PENDING.name
            prefs[Keys.ID_DOCUMENT_TYPE] = docType
            prefs[Keys.ID_VERIFICATION_DIGEST] = digest
            prefs[Keys.VERIFIED_AT] = timestamp
        }
    }

    suspend fun setLocalKycStatus(status: KycReviewStatus) {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.KYC_STATUS] = status.name
            prefs[Keys.IDENTITY_VERIFIED] = status == KycReviewStatus.APPROVED
        }
    }

    suspend fun setLocalAccountStatus(status: MemberAccountStatus) {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.LOCAL_ACCOUNT_STATUS] = status.name
        }
    }

    suspend fun saveRegisteredAccount(
        email: String,
        handle: String,
        passwordHash: String,
        isLoggedIn: Boolean,
        isMasterAdmin: Boolean = false
    ) {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.ACCOUNT_CREATED] = true
            prefs[Keys.REGISTERED_EMAIL] = email.trim().lowercase()
            prefs[Keys.REGISTERED_HANDLE] = handle.trim().lowercase()
            prefs[Keys.REGISTERED_PASSWORD_HASH] = passwordHash
            prefs[Keys.IS_LOGGED_IN] = isLoggedIn
            prefs[Keys.IS_MASTER_ADMIN] = isMasterAdmin
        }
    }

    suspend fun setMasterAdminSession(active: Boolean) {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.IS_MASTER_ADMIN] = active
            prefs[Keys.IS_LOGGED_IN] = active
        }
    }

    suspend fun updatePasswordHash(passwordHash: String) {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.REGISTERED_PASSWORD_HASH] = passwordHash
        }
    }

    suspend fun setLoggedIn(loggedIn: Boolean, isMasterAdmin: Boolean = false) {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = loggedIn
            prefs[Keys.IS_MASTER_ADMIN] = if (loggedIn) isMasterAdmin else false
        }
    }

    suspend fun saveBiometricEnrolled(timestamp: Long) {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.BIOMETRIC_ENROLLED] = true
            prefs[Keys.BIOMETRIC_ENROLLED_AT] = timestamp
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.BIOMETRIC_ENROLLED] = enabled
            if (enabled) prefs[Keys.BIOMETRIC_ENROLLED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun updateRegisteredHandle(handle: String) {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.REGISTERED_HANDLE] = handle.trim().lowercase()
        }
    }

    suspend fun updatePrivacySettings(
        privateMode: Boolean? = null,
        screenshotProtection: Boolean? = null,
        hideDistance: Boolean? = null,
        locationConsent: Boolean? = null
    ) {
        context.happyPlaceDataStore.edit { prefs ->
            privateMode?.let { prefs[Keys.PRIVATE_MODE] = it }
            screenshotProtection?.let { prefs[Keys.SCREENSHOT_PROTECTION] = it }
            hideDistance?.let { prefs[Keys.HIDE_DISTANCE] = it }
            locationConsent?.let { prefs[Keys.LOCATION_CONSENT] = it }
        }
    }

    suspend fun setCurrentMood(mood: String) {
        context.happyPlaceDataStore.edit { prefs -> prefs[Keys.CURRENT_MOOD] = mood }
    }

    suspend fun adjustDevotionPoints(delta: Int): Int {
        var updated = 45
        context.happyPlaceDataStore.edit { prefs ->
            val current = prefs[Keys.DEVOTION_POINTS] ?: 45
            updated = (current + delta).coerceAtLeast(0)
            prefs[Keys.DEVOTION_POINTS] = updated
        }
        return updated
    }

    suspend fun setBratLevel(level: Int) {
        context.happyPlaceDataStore.edit { prefs -> prefs[Keys.BRAT_LEVEL] = level.coerceIn(0, 100) }
    }

    suspend fun setSafewordLevel(level: SafewordLevel) {
        context.happyPlaceDataStore.edit { prefs -> prefs[Keys.SAFEWORD_LEVEL] = level.name }
    }

    suspend fun updateDiscreetMode(enabled: Boolean, coverTitle: String? = null) {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.DISCREET_MODE] = enabled
            if (!coverTitle.isNullOrBlank()) prefs[Keys.DISCREET_COVER_TITLE] = coverTitle.trim()
        }
    }

    suspend fun setLauncherDisguised(disguised: Boolean) {
        context.happyPlaceDataStore.edit { prefs -> prefs[Keys.LAUNCHER_DISGUISED] = disguised }
    }

    suspend fun setShakeToHideEnabled(enabled: Boolean) {
        context.happyPlaceDataStore.edit { prefs -> prefs[Keys.SHAKE_TO_HIDE] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.happyPlaceDataStore.edit { prefs -> prefs[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun updateAutoLockMinutes(minutes: Int) {
        context.happyPlaceDataStore.edit { prefs -> prefs[Keys.AUTO_LOCK_MINUTES] = minutes.coerceAtLeast(0) }
    }

    suspend fun setPrivacyPin(pinHash: String?) {
        context.happyPlaceDataStore.edit { prefs ->
            if (pinHash.isNullOrBlank()) {
                prefs[Keys.PIN_ENABLED] = false
                prefs[Keys.PIN_HASH] = ""
            } else {
                prefs[Keys.PIN_ENABLED] = true
                prefs[Keys.PIN_HASH] = pinHash
            }
        }
    }

    suspend fun signSceneAgreement(notes: String, timestamp: Long) {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.SCENE_AGREEMENT_AT] = timestamp
            prefs[Keys.SCENE_AGREEMENT_NOTES] = notes.trim()
        }
    }

    suspend fun scheduleSubDropReminder(reminderAt: Long, note: String = "") {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.SUBDROP_REMINDER_AT] = reminderAt
            if (note.isNotBlank()) prefs[Keys.SUBDROP_CARE_NOTE] = note.trim()
        }
    }

    suspend fun clearSubDropReminder(note: String = "") {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.SUBDROP_REMINDER_AT] = 0L
            if (note.isNotBlank()) prefs[Keys.SUBDROP_CARE_NOTE] = note.trim()
        }
    }

    suspend fun startSafetyTimer(endAt: Long, contact: String, locationNote: String) {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.SAFETY_TIMER_END_AT] = endAt
            prefs[Keys.SAFETY_TRUSTED_CONTACT] = contact.trim()
            prefs[Keys.SAFETY_LOCATION_NOTE] = locationNote.trim()
        }
    }

    suspend fun clearSafetyTimer() {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.SAFETY_TIMER_END_AT] = 0L
        }
    }

    suspend fun clearAll() {
        context.happyPlaceDataStore.edit { it.clear() }
    }
}
