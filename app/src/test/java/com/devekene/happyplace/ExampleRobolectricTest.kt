package com.devekene.happyplace

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.devekene.happyplace.data.local.AgreementPdfHelper
import com.devekene.happyplace.data.local.HappyPlaceDatabase
import com.devekene.happyplace.data.local.HappyPlaceRepository
import com.devekene.happyplace.data.local.PreferencesManager
import com.devekene.happyplace.data.local.ProfileVisibility
import com.devekene.happyplace.data.local.SelfFocusCategory
import com.devekene.happyplace.security.CryptoManager
import com.devekene.happyplace.store.AppAction
import com.devekene.happyplace.store.HappyPlaceReduxStore
import com.devekene.happyplace.ui.navigation.AppScreen
import com.devekene.happyplace.ui.navigation.MainTab
import com.devekene.happyplace.ui.theme.BloodRedPrimary
import com.devekene.happyplace.ui.theme.PureWhite
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app name matches Happy Place and theme uses white and blood red`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Happy Place", appName)
        assertEquals(Color(0xFFFFFFFF), PureWhite)
        assertEquals(Color(0xFF8B0000), BloodRedPrimary)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `splash screen lasts at least 6 seconds then shows explicit BDSM onboarding`() {
        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithTag("splash_screen").assertIsDisplayed()

        composeRule.mainClock.advanceTimeBy(5000L)
        composeRule.onNodeWithTag("splash_screen").assertIsDisplayed()

        composeRule.mainClock.advanceTimeBy(2000L)
        composeRule.mainClock.autoAdvance = true
        composeRule.waitUntilAtLeastOneExists(hasTestTag("onboarding_screen"), timeoutMillis = 5000L)
        composeRule.onNodeWithTag("onboarding_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_bdsm_notice_banner").assertIsDisplayed()
    }

    @Test
    fun `crypto manager encrypts and decrypts message payload`() {
        val crypto = CryptoManager()
        val secret = "Consent-first BDSM sanctuary message"
        val encrypted = crypto.encrypt(secret)
        assertNotEquals(secret, encrypted.cipherTextBase64)
        val decrypted = crypto.decrypt(encrypted.cipherTextBase64, encrypted.ivBase64)
        assertEquals(secret, decrypted)
    }

    @Test
    fun `redux store handles minimal email and google sign up plus profile updates and persistence`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = HappyPlaceDatabase.getInstance(context)
        val prefs = PreferencesManager(context)
        val repo = HappyPlaceRepository(db, prefs, CryptoManager())
        val storeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val store = HappyPlaceReduxStore(repo, storeScope)
        try {
            repo.ensureSeedData()
            repo.completeOnboarding()
            repo.signAgreement("A.V.", "pts=12;strokes=2")

            // 1. Minimal Email + Password Sign Up via Redux action
            store.dispatch(AppAction.SignUpWithEmail("aria@happyplace.test", "secret123"))
            val afterSignUp = withTimeout(5000L) {
                store.state.first { it.currentScreen == AppScreen.MAIN_TABS && it.userProfile?.email == "aria@happyplace.test" }
            }
            assertEquals("aria@happyplace.test", afterSignUp.userProfile?.email)
            assertTrue(afterSignUp.userProfile?.city.isNullOrBlank())

            // 2. Move profile details into Update Profile via Redux action
            store.dispatch(
                AppAction.UpdateFullProfile(
                    handle = "velvet_test",
                    displayName = "Aria Test",
                    bio = "Focused on devotion and personal growth.",
                    interestsCsv = "Aftercare,Sensory Play",
                    boundariesNote = "Explicit consent always.",
                    city = "Downtown",
                    roleFocus = "Devoted Submissive",
                    visibility = ProfileVisibility.PRIVATE,
                    biometricLocked = true
                )
            )
            val updated = withTimeout(5000L) {
                store.state.first { it.userProfile?.handle == "@velvet_test" && it.userProfile?.city == "Downtown" }
            }
            assertEquals("Aria Test", updated.userProfile?.displayName)
            assertEquals("Devoted Submissive", updated.userProfile?.roleFocus)
            assertTrue(updated.userProfile?.biometricLocked == true)

            // 3. Verify anonymous peer progress contains anonymized codes only (no handles)
            val anonProgress = repo.anonymousSubProgress.first()
            assertTrue(anonProgress.isNotEmpty())
            assertTrue(anonProgress.all { it.anonymousCode.startsWith("Submissive #") })
            assertFalse(anonProgress.any { it.anonymousCode.contains("@") })

            // 4. Verify self-focus wants/desires/kinks/development creation
            val addRes = repo.addSelfFocusEntry(
                category = SelfFocusCategory.KINK,
                title = "Structured Protocol Rituals",
                reflectionNote = "Exploring daily mindfulness rituals with Master.",
                focusLevel = "Exploring"
            )
            assertTrue(addRes.isSuccess)
            val entries = repo.selfFocusEntries.first()
            assertTrue(entries.any { it.title == "Structured Protocol Rituals" })

            // 5. Verify tab selection, logout, login, password reset, and Google sign-in
            store.dispatch(AppAction.SelectTab(MainTab.PROFILE))
            assertEquals(MainTab.PROFILE, store.state.value.selectedTab)

            repo.logoutSession()
            assertTrue(repo.loginWithCredentials("aria@happyplace.test", "wrongpass").isFailure)
            assertTrue(repo.loginWithCredentials("aria@happyplace.test", "secret123").isSuccess)

            val resetLookup = repo.verifyAccountForReset("@velvet_test")
            assertTrue(resetLookup.isSuccess)
            assertTrue(repo.resetPassword("newpass456").isSuccess)
            assertTrue(repo.loginWithCredentials("@velvet_test", "newpass456").isSuccess)

            // 6. Simulated Google Sign-Up / Sign-In via Redux action
            store.dispatch(AppAction.ContinueWithGoogle("aria.devoted@gmail.com", "Aria V."))
            val googleState = withTimeout(5000L) {
                store.state.first { it.userProfile?.email == "aria.devoted@gmail.com" && it.currentScreen == AppScreen.MAIN_TABS }
            }
            assertEquals("Aria V.", googleState.userProfile?.displayName)
        } finally {
            storeScope.cancel()
            prefs.clearAll()
        }
    }

    @Test
    fun `agreement pdf helper generates downloadable pdf file`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val result = AgreementPdfHelper.generateAndSaveSignedAgreementPdf(
            context = context,
            initials = "A.V.",
            signatureHash = "abcdef1234567890",
            signedAtMillis = System.currentTimeMillis(),
            strokes = listOf(listOf(10f to 20f, 80f to 60f, 140f to 30f)),
            padWidth = 300f,
            padHeight = 150f
        )
        assertTrue(
            "PDF generation failed: ${result.exceptionOrNull()?.stackTraceToString()}",
            result.isSuccess
        )
        val pdf = result.getOrThrow()
        assertTrue(pdf.fileName.startsWith("HappyPlace_Disclosure_"))
        assertTrue(pdf.fileName.endsWith(".pdf"))
        assertTrue(pdf.uri.toString().contains("fileprovider"))
        val savedLocal = File(context.filesDir, "downloads/${pdf.fileName}")
        assertTrue(savedLocal.exists() && savedLocal.length() > 0L)
    }
}
