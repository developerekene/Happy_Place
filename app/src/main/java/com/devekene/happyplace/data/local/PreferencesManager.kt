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
    val biometricEnrolled: Boolean = false,
    val biometricEnrolledAt: Long = 0L,
    val privateModeEnabled: Boolean = true,
    val screenshotProtectionEnabled: Boolean = true,
    val hideDistanceEnabled: Boolean = false,
    val autoLockMinutes: Int = 5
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
        val BIOMETRIC_ENROLLED = booleanPreferencesKey("biometric_enrolled")
        val BIOMETRIC_ENROLLED_AT = longPreferencesKey("biometric_enrolled_at")
        val PRIVATE_MODE = booleanPreferencesKey("private_mode_enabled")
        val SCREENSHOT_PROTECTION = booleanPreferencesKey("screenshot_protection_enabled")
        val HIDE_DISTANCE = booleanPreferencesKey("hide_distance_enabled")
        val AUTO_LOCK_MINUTES = intPreferencesKey("auto_lock_minutes")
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
            biometricEnrolled = prefs[Keys.BIOMETRIC_ENROLLED] ?: false,
            biometricEnrolledAt = prefs[Keys.BIOMETRIC_ENROLLED_AT] ?: 0L,
            privateModeEnabled = prefs[Keys.PRIVATE_MODE] ?: true,
            screenshotProtectionEnabled = prefs[Keys.SCREENSHOT_PROTECTION] ?: true,
            hideDistanceEnabled = prefs[Keys.HIDE_DISTANCE] ?: false,
            autoLockMinutes = prefs[Keys.AUTO_LOCK_MINUTES] ?: 5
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
            if (pdfPath.isNotBlank()) {
                prefs[Keys.AGREEMENT_PDF_PATH] = pdfPath
            }
            prefs[Keys.TERMS_ACCEPTED] = true
            prefs[Keys.TERMS_ACCEPTED_AT] = timestamp
        }
    }

    suspend fun saveAgreementPdfPath(pdfPath: String) {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.AGREEMENT_PDF_PATH] = pdfPath
        }
    }

    suspend fun saveOnboardingCompleted() {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun saveIdentityVerified(docType: String, digest: String, timestamp: Long) {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.IDENTITY_VERIFIED] = true
            prefs[Keys.ID_DOCUMENT_TYPE] = docType
            prefs[Keys.ID_VERIFICATION_DIGEST] = digest
            prefs[Keys.VERIFIED_AT] = timestamp
        }
    }

    suspend fun saveTermsAccepted(locationConsent: Boolean, timestamp: Long) {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.TERMS_ACCEPTED] = true
            prefs[Keys.TERMS_ACCEPTED_AT] = timestamp
            prefs[Keys.LOCATION_CONSENT] = locationConsent
        }
    }

    suspend fun saveRegisteredAccount(
        email: String,
        handle: String,
        passwordHash: String,
        isLoggedIn: Boolean,
        ageVerified: Boolean
    ) {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.ACCOUNT_CREATED] = true
            prefs[Keys.REGISTERED_EMAIL] = email.trim().lowercase()
            prefs[Keys.REGISTERED_HANDLE] = handle.trim().lowercase()
            prefs[Keys.REGISTERED_PASSWORD_HASH] = passwordHash
            prefs[Keys.IS_LOGGED_IN] = isLoggedIn
            if (ageVerified) {
                prefs[Keys.IDENTITY_VERIFIED] = true
                if (prefs[Keys.ID_DOCUMENT_TYPE].isNullOrBlank()) {
                    prefs[Keys.ID_DOCUMENT_TYPE] = "18+ Self-Attested"
                }
                prefs[Keys.VERIFIED_AT] = System.currentTimeMillis()
            }
        }
    }

    suspend fun updatePasswordHash(passwordHash: String) {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.REGISTERED_PASSWORD_HASH] = passwordHash
        }
    }

    suspend fun setLoggedIn(loggedIn: Boolean) {
        context.happyPlaceDataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = loggedIn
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
            if (enabled) {
                prefs[Keys.BIOMETRIC_ENROLLED_AT] = System.currentTimeMillis()
            }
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

    suspend fun clearAll() {
        context.happyPlaceDataStore.edit { it.clear() }
    }
}
