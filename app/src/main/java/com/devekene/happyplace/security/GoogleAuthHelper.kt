package com.devekene.happyplace.security

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialInterruptedException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.NoCredentialException
import com.devekene.happyplace.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.security.MessageDigest

object GoogleAuthHelper {

    const val MASTER_ADMIN_EMAIL = "domdaddye@gmail.com"

    fun isMasterAdminUser(user: FirebaseUser?): Boolean {
        if (user == null) return false
        return user.email.equals(MASTER_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
    }

    fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        addAuthStateListener(listener)
        awaitClose { removeAuthStateListener(listener) }
    }

    tailrec fun Context?.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

    fun getAppSigningSha1(context: Context): String? {
        return runCatching {
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.GET_SIGNING_CERTIFICATES
                )
                val signingInfo = info.signingInfo
                if (signingInfo == null) emptyArray()
                else if (signingInfo.hasMultipleSigners()) signingInfo.apkContentsSigners
                else signingInfo.signingCertificateHistory
            } else {
                @Suppress("DEPRECATION")
                val info = context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.GET_SIGNATURES
                )
                @Suppress("DEPRECATION")
                info.signatures ?: emptyArray()
            }
            val certBytes = signatures.firstOrNull()?.toByteArray() ?: return null
            val digest = MessageDigest.getInstance("SHA-1").digest(certBytes)
            digest.joinToString(":") { byte -> "%02X".format(byte) }
        }.getOrNull()
    }

    fun attemptAutoSignIn(
        context: Context,
        credentialManager: CredentialManager,
        onAuthSuccess: (FirebaseUser) -> Unit,
        onUnauthenticated: () -> Unit,
        scope: CoroutineScope
    ): Job? {
        val existingUser = Firebase.auth.currentUser
        if (existingUser != null) {
            onAuthSuccess(existingUser)
            return null
        }

        val activity = context.findActivity()
        if (activity == null) {
            onUnauthenticated()
            return null
        }

        val webClientId = context.getString(R.string.default_web_client_id)
        if (webClientId.isBlank()) {
            onUnauthenticated()
            return null
        }

        return scope.launch {
            try {
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(true)
                    .setServerClientId(webClientId)
                    .setAutoSelectEnabled(true)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(
                    request = request,
                    context = activity
                )
                val credential = result.credential
                if (credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    val firebaseCredential = GoogleAuthProvider.getCredential(
                        googleIdTokenCredential.idToken,
                        null
                    )
                    val authResult = Firebase.auth.signInWithCredential(firebaseCredential).await()
                    val firebaseUser = authResult.user ?: Firebase.auth.currentUser
                    if (firebaseUser != null) {
                        onAuthSuccess(firebaseUser)
                    } else {
                        onUnauthenticated()
                    }
                } else {
                    onUnauthenticated()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: NoCredentialException) {
                onUnauthenticated()
            } catch (_: GetCredentialCancellationException) {
                onUnauthenticated()
            } catch (e: Exception) {
                Log.w("Auth", "Silent Google auto sign-in unavailable: ${e.message}")
                onUnauthenticated()
            }
        }
    }

    fun onGoogleSignInClicked(
        context: Context,
        credentialManager: CredentialManager,
        onAuthSuccess: (FirebaseUser) -> Unit,
        onAuthError: (String) -> Unit,
        scope: CoroutineScope,
        onAuthCancelled: (String) -> Unit = {}
    ): Job? {
        val activity = context.findActivity()
        if (activity == null) {
            onAuthError("Unable to open Google Sign-In from this screen.")
            return null
        }

        val webClientId = context.getString(R.string.default_web_client_id)
        if (webClientId.isBlank()) {
            onAuthError("Google Sign-In is not configured. Check app/google-services.json.")
            return null
        }

        return scope.launch {
            try {
                val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(webClientId)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(signInWithGoogleOption)
                    .build()

                val result = credentialManager.getCredential(
                    request = request,
                    context = activity
                )
                val credential = result.credential
                if (credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    val idToken = googleIdTokenCredential.idToken
                    if (idToken.isBlank()) {
                        onAuthError("Google returned an empty ID token. Please try again.")
                        return@launch
                    }
                    val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
                    val authResult = Firebase.auth.signInWithCredential(firebaseCredential).await()
                    val firebaseUser = authResult.user ?: Firebase.auth.currentUser
                    if (firebaseUser != null) {
                        Log.i("Auth", "Firebase Google sign-in succeeded for uid=${firebaseUser.uid}")
                        onAuthSuccess(firebaseUser)
                    } else {
                        onAuthError("Google sign-in completed without a Firebase user. Please try again.")
                    }
                } else {
                    onAuthError("Unsupported credential type (${credential.type}). Please try again.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: GetCredentialCancellationException) {
                val raw = e.errorMessage?.toString().orEmpty().ifBlank { e.message.orEmpty() }
                Log.w("Auth", "Google sign-in cancelled/interrupted: $raw", e)
                val looksLikeConfigError = raw.contains("28444") ||
                    raw.contains("Developer", ignoreCase = true) ||
                    raw.contains("reauth", ignoreCase = true) ||
                    raw.contains("16:") ||
                    raw.contains("10:") ||
                    raw.contains("failed", ignoreCase = true)
                if (looksLikeConfigError) {
                    val sha1Hint = getAppSigningSha1(context)?.let { "\nThis build's SHA-1: $it" }.orEmpty()
                    onAuthError(
                        "Google Play Services rejected sign-in ($raw). Add this build's SHA-1 in Firebase Console → Project Settings → Your Apps and enable Google Sign-In.$sha1Hint"
                    )
                } else {
                    val sha1Hint = getAppSigningSha1(context)?.let { " (If you selected an account and it closed, verify SHA-1 $it is added in Firebase Console.)" }.orEmpty()
                    onAuthCancelled("Google sign-in was cancelled.$sha1Hint")
                }
            } catch (e: NoCredentialException) {
                val sha1Hint = getAppSigningSha1(context)?.let { "\nThis build's SHA-1: $it" }.orEmpty()
                Log.e("Auth", "No Google credential available: ${e.errorMessage}", e)
                onAuthError(
                    "No Google credential available (${e.errorMessage ?: "NoCredentialException"}). Make sure a Google account is signed in on this device and this build's SHA-1 is added in Firebase Console.$sha1Hint"
                )
            } catch (e: GetCredentialProviderConfigurationException) {
                Log.e("Auth", "Google Play Services Credential Provider unavailable", e)
                onAuthError("Google Play Services is outdated or unavailable on this device/emulator. Update Google Play Services and try again.")
            } catch (e: GetCredentialInterruptedException) {
                Log.w("Auth", "Google sign-in interrupted", e)
                onAuthError("Google sign-in was interrupted. Please tap Continue with Google again.")
            } catch (e: GetCredentialException) {
                val raw = e.errorMessage?.toString().orEmpty().ifBlank { e.message.orEmpty() }
                val sha1Hint = getAppSigningSha1(context)?.let { "\nThis build's SHA-1: $it" }.orEmpty()
                Log.e("Auth", "Credential Manager error [${e.type}]: $raw", e)
                onAuthError("Google sign-in error: $raw$sha1Hint")
            } catch (e: FirebaseAuthException) {
                Log.e("Auth", "FirebaseAuthException [${e.errorCode}]: ${e.message}", e)
                onAuthError("Firebase Authentication error (${e.errorCode}): ${e.localizedMessage ?: "Ensure Google provider is enabled in Firebase Console → Authentication."}")
            } catch (e: Exception) {
                Log.e("Auth", "Google sign-in failed", e)
                onAuthError(
                    e.localizedMessage ?: "Google sign-in failed. Verify SHA-1 & Google Sign-In are enabled in Firebase Console."
                )
            }
        }
    }

    fun signOutGoogle(
        credentialManager: CredentialManager,
        scope: CoroutineScope,
        onBeforeAuthSignOut: suspend () -> Unit = {},
        onSignOutComplete: () -> Unit = {}
    ) {
        scope.launch {
            withContext(NonCancellable) {
                try {
                    onBeforeAuthSignOut()
                } catch (e: Exception) {
                    Log.w("Auth", "Pre-signout cleanup warning: ${e.message}")
                }
                try {
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                } catch (e: Exception) {
                    Log.w("Auth", "Credential state clear warning: ${e.message}")
                }
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
