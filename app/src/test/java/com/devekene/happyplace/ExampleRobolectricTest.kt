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
    fun `app branding uses A Submissive Sanctuary and white plus blood red theme`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Happy Place", context.getString(R.string.app_name))
        assertEquals("A Submissive Sanctuary", context.getString(R.string.app_tagline))
        assertEquals(Color(0xFFFFFFFF), PureWhite)
        assertEquals(Color(0xFF8B0000), BloodRedPrimary)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `splash screen lasts at least 6 seconds then shows simplified onboarding`() {
        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithTag("splash_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("splash_tagline").assertIsDisplayed()

        composeRule.mainClock.advanceTimeBy(5000L)
        composeRule.onNodeWithTag("splash_screen").assertIsDisplayed()

        composeRule.mainClock.advanceTimeBy(2000L)
        composeRule.mainClock.autoAdvance = true
        composeRule.waitUntilAtLeastOneExists(hasTestTag("onboarding_screen"), timeoutMillis = 5000L)
        composeRule.onNodeWithTag("onboarding_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_slide_description_0").assertIsDisplayed()
    }

    @Test
    fun `crypto manager encrypts and decrypts message payload`() {
        val crypto = CryptoManager()
        val secret = "Private message to Master"
        val encrypted = crypto.encrypt(secret)
        assertNotEquals(secret, encrypted.cipherTextBase64)
        val decrypted = crypto.decrypt(encrypted.cipherTextBase64, encrypted.ivBase64)
        assertEquals(secret, decrypted)
    }

    @Test
    fun `agreement auto-downloads once and master chat requires KYC profile kinks protocols and fantasies`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = HappyPlaceDatabase.getInstance(context)
        val prefs = PreferencesManager(context)
        val repo = HappyPlaceRepository(db, prefs, CryptoManager())
        val storeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val store = HappyPlaceReduxStore(repo, storeScope)
        try {
            repo.ensureSeedData()
            repo.completeOnboarding()

            // 1. Agreement Submit automatically downloads PDF and navigates to Login once
            store.dispatch(
                AppAction.SubmitAndDownloadAgreement(
                    context = context,
                    initials = "A.V.",
                    strokes = listOf(listOf(10f to 20f, 80f to 50f, 140f to 30f)),
                    padWidth = 300f,
                    padHeight = 150f
                )
            )
            val afterAgreement = withTimeout(5000L) {
                store.state.first { it.currentScreen == AppScreen.LOGIN && it.gateState.agreementSigned }
            }
            assertTrue(afterAgreement.gateState.agreementSigned)
            assertTrue(afterAgreement.gateState.agreementPdfPath.isNotBlank())

            // Re-resolving initial destination skips Agreement permanently
            store.dispatch(AppAction.ResolveInitialDestination)
            val skippedAgreement = withTimeout(5000L) {
                store.state.first { it.currentScreen == AppScreen.LOGIN }
            }
            assertEquals(AppScreen.LOGIN, skippedAgreement.currentScreen)

            // 2. Minimal Email Sign Up — Master chat must still be locked (0/5 ready)
            store.dispatch(AppAction.SignUpWithEmail("aria@happyplace.test", "secret123"))
            val signedUp = withTimeout(5000L) {
                store.state.first { it.currentScreen == AppScreen.MAIN_TABS && it.userProfile?.email == "aria@happyplace.test" }
            }
            assertFalse(signedUp.masterReadiness.isReady)
            assertTrue(repo.requireMasterChatReady().isFailure)

            // 3. Complete KYC (18+)
            store.dispatch(AppAction.CompleteKycVerification("Aria Vance", "Passport", "photo_id_uri"))
            withTimeout(5000L) {
                store.state.first { it.masterReadiness.kycCompleted }
            }
            assertTrue(repo.requireMasterChatReady().isFailure)

            // 4. Complete full Profile info
            store.dispatch(
                AppAction.UpdateFullProfile(
                    handle = "velvet_test",
                    displayName = "Aria",
                    bio = "Focused on submission and honest growth.",
                    interestsCsv = "Aftercare,Sensory Play",
                    boundariesNote = "Hard limits respected at all times.",
                    city = "Austin",
                    roleFocus = "Devoted Submissive",
                    visibility = ProfileVisibility.PRIVATE,
                    biometricLocked = false
                )
            )
            withTimeout(5000L) {
                store.state.first { it.masterReadiness.profileCompleted }
            }
            assertTrue(repo.requireMasterChatReady().isFailure)

            // 5. Add Kink, Protocol, and Sexual Fantasy
            store.dispatch(AppAction.AddSelfFocusEntry(SelfFocusCategory.KINK, "Sensory Play", "Blindfold focus.", "Exploring"))
            store.dispatch(AppAction.AddSelfFocusEntry(SelfFocusCategory.PROTOCOL, "Evening Check-In", "Daily kneeling ritual.", "Committed"))
            store.dispatch(AppAction.AddSelfFocusEntry(SelfFocusCategory.FANTASY, "Blindfolded Surrender", "Guided pleasure scene.", "Curious"))

            val readyState = withTimeout(5000L) {
                store.state.first { it.masterReadiness.isReady }
            }
            assertEquals(5, readyState.masterReadiness.completedSteps)
            assertTrue(repo.requireMasterChatReady().isSuccess)

            // 6. Opening Master chat now succeeds!
            store.dispatch(AppAction.OpenMasterChat)
            val chatState = withTimeout(5000L) {
                store.state.first { it.currentScreen == AppScreen.ENCRYPTED_CHAT_THREAD }
            }
            assertEquals("Master", chatState.activeChatTarget?.title)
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
        assertTrue(result.isSuccess)
        val pdf = result.getOrThrow()
        assertTrue(pdf.fileName.startsWith("HappyPlace_Disclosure_"))
        val savedLocal = File(context.filesDir, "downloads/${pdf.fileName}")
        assertTrue(savedLocal.exists() && savedLocal.length() > 0L)
    }
}
