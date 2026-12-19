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
import com.devekene.happyplace.data.local.ChatMediaType
import com.devekene.happyplace.data.local.HappyPlaceDatabase
import com.devekene.happyplace.data.local.HappyPlaceRepository
import com.devekene.happyplace.data.local.KinkConsentStatus
import com.devekene.happyplace.data.local.PlayCatalog
import com.devekene.happyplace.data.local.PreferencesManager
import com.devekene.happyplace.data.local.ProfileVisibility
import com.devekene.happyplace.data.local.SafewordLevel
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

            store.dispatch(AppAction.SignUpWithEmail("aria@happyplace.test", "secret123"))
            val signedUp = withTimeout(5000L) {
                store.state.first { it.currentScreen == AppScreen.MAIN_TABS && it.userProfile?.email == "aria@happyplace.test" }
            }
            assertFalse(signedUp.masterReadiness.isReady)

            store.dispatch(AppAction.CompleteKycVerification("Aria Vance", "Passport", "photo_id_uri"))
            withTimeout(5000L) { store.state.first { it.masterReadiness.kycCompleted } }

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
            withTimeout(5000L) { store.state.first { it.masterReadiness.profileCompleted } }

            store.dispatch(AppAction.AddSelfFocusEntry(SelfFocusCategory.KINK, "Sensory Play", "Blindfold focus.", "Exploring"))
            store.dispatch(AppAction.AddSelfFocusEntry(SelfFocusCategory.PROTOCOL, "Evening Check-In", "Daily kneeling ritual.", "Committed"))
            store.dispatch(AppAction.AddSelfFocusEntry(SelfFocusCategory.FANTASY, "Blindfolded Surrender", "Guided pleasure scene.", "Curious"))

            val readyState = withTimeout(5000L) { store.state.first { it.masterReadiness.isReady } }
            assertEquals(5, readyState.masterReadiness.completedSteps)

            store.dispatch(AppAction.OpenMasterChat)
            val chatState = withTimeout(5000L) { store.state.first { it.currentScreen == AppScreen.ENCRYPTED_CHAT_THREAD } }
            assertEquals("Master", chatState.activeChatTarget?.title)

            // Verify View-Once photo & Voice whisper persistence in Master Chat
            store.dispatch(
                AppAction.SendPhotoMessage(
                    threadId = HappyPlaceRepository.MASTER_THREAD_ID,
                    threadTitle = HappyPlaceRepository.MASTER_THREAD_TITLE,
                    photoUri = "content://mock/boudoir_1",
                    caption = "Just for Master",
                    isViewOnce = true,
                    includeWatermark = true
                )
            )
            store.dispatch(
                AppAction.SendVoiceMessage(
                    threadId = HappyPlaceRepository.MASTER_THREAD_ID,
                    threadTitle = HappyPlaceRepository.MASTER_THREAD_TITLE,
                    audioPath = "/tmp/whisper.m4a",
                    durationSeconds = 12
                )
            )
            val threadMsgs = withTimeout(5000L) {
                repo.observeThreadMessages(HappyPlaceRepository.MASTER_THREAD_ID)
                    .first { list ->
                        list.any { it.mediaType == ChatMediaType.PHOTO && it.isViewOnce } &&
                            list.any { it.mediaType == ChatMediaType.VOICE && it.audioDurationSec == 12 }
                    }
            }
            val viewOnceMsg = threadMsgs.first { it.mediaType == ChatMediaType.PHOTO && it.isViewOnce }
            assertFalse(viewOnceMsg.isViewed)
            assertTrue(viewOnceMsg.watermarkText?.contains("@velvet_test") == true)

            store.dispatch(AppAction.MarkMessageViewed(viewOnceMsg.id))
            val expiredMsg = withTimeout(5000L) {
                repo.observeThreadMessages(HappyPlaceRepository.MASTER_THREAD_ID)
                    .first { list -> list.first { it.id == viewOnceMsg.id }.isViewed }
                    .first { it.id == viewOnceMsg.id }
            }
            assertTrue(expiredMsg.isViewed)
        } finally {
            storeScope.cancel()
            prefs.clearAll()
        }
    }

    @Test
    fun `all 15 play sensual safety decoy and pin features work end to end`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = HappyPlaceDatabase.getInstance(context)
        val prefs = PreferencesManager(context)
        val repo = HappyPlaceRepository(db, prefs, CryptoManager())
        val storeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val store = HappyPlaceReduxStore(repo, storeScope)
        try {
            repo.ensureSeedData()

            // Wait for seeded Vault Media (4 sensual images), Kink Checklist, Timed Challenges, Rewards, Rituals
            val seeded = withTimeout(5000L) {
                store.state.first {
                    it.vaultMedia.size >= 4 &&
                        it.kinkChecklist.size >= 10 &&
                        it.timedChallenges.size >= 4 &&
                        it.devotionRewards.size >= 5 &&
                        it.ritualEvents.size >= 3
                }
            }
            assertTrue(seeded.vaultMedia.all { it.isBlurredByDefault })

            // Hard-Limit filtering automatically excludes matching dares from Dare Wheel
            val bondageItem = seeded.kinkChecklist.first { it.name == "Silk & Soft Bondage" }
            store.dispatch(AppAction.UpdateKinkChecklistStatus(bondageItem.id, KinkConsentStatus.HARD_LIMIT))
            val updatedChecklist = withTimeout(5000L) {
                store.state.first { s ->
                    s.kinkChecklist.first { it.id == bondageItem.id }.status == KinkConsentStatus.HARD_LIMIT.name
                }.kinkChecklist
            }
            val filteredDares = PlayCatalog.filterSafeDares(updatedChecklist)
            assertFalse(filteredDares.any { it.linkedKinkName == "Silk & Soft Bondage" })

            // Headspace Mood, Brat Meter, Devotion Points & Reward Redemption
            store.dispatch(AppAction.SetCurrentMood("Bratty"))
            store.dispatch(AppAction.SetBratLevel(80))
            store.dispatch(AppAction.CompleteDareWheel("Test Dare", 25))
            val afterPoints = withTimeout(5000L) {
                store.state.first {
                    it.gateState.currentMood == "Bratty" &&
                        it.gateState.bratLevel == 80 &&
                        it.gateState.devotionPoints >= 70
                }
            }
            val praiseReward = afterPoints.devotionRewards.first { it.id == "rew_praise" }
            store.dispatch(AppAction.RedeemDevotionReward(praiseReward))
            withTimeout(5000L) {
                store.state.first { s -> s.devotionRewards.first { it.id == "rew_praise" }.isUnlocked }
            }

            // Safeword RED immediately opens Guided Aftercare Mode
            store.dispatch(AppAction.SetSafewordLevel(SafewordLevel.RED))
            val afterRed = withTimeout(5000L) {
                store.state.first {
                    it.currentScreen == AppScreen.AFTERCARE &&
                        it.gateState.safewordLevel == SafewordLevel.RED.name
                }
            }
            assertEquals(AppScreen.AFTERCARE, afterRed.currentScreen)

            // Discreet Mode, Quick-Hide Decoy, Auto-Lock Timer, and 4-Digit Privacy PIN
            store.dispatch(AppAction.UpdateDiscreetMode(true, "Wellness Log"))
            store.dispatch(AppAction.SetDecoyVisible(true))
            store.dispatch(AppAction.UpdateAutoLockMinutes(3))
            store.dispatch(AppAction.SetPrivacyPin("2468"))
            val secured = withTimeout(5000L) {
                store.state.first {
                    it.isDecoyVisible &&
                        it.gateState.discreetModeEnabled &&
                        it.gateState.discreetCoverTitle == "Wellness Log" &&
                        it.gateState.autoLockMinutes == 3 &&
                        it.gateState.pinEnabled
                }
            }
            assertTrue(secured.gateState.pinEnabled)

            store.dispatch(AppAction.LockWithPin)
            withTimeout(5000L) { store.state.first { it.isPinLocked } }
            store.dispatch(AppAction.VerifyPrivacyPin("0000"))
            val wrongPin = withTimeout(5000L) { store.state.first { it.pinError != null } }
            assertTrue(wrongPin.isPinLocked)

            store.dispatch(AppAction.VerifyPrivacyPin("2468"))
            val unlocked = withTimeout(5000L) { store.state.first { !it.isPinLocked } }
            assertFalse(unlocked.isPinLocked)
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
