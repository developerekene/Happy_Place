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
import com.devekene.happyplace.data.local.KycReviewStatus
import com.devekene.happyplace.data.local.MemberAccountStatus
import com.devekene.happyplace.data.local.ObedienceRank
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
    fun `agreement auto-downloads once and master chat requires master-approved KYC profile kinks protocols and fantasies`() = runBlocking {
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

            // Submitting KYC puts it into PENDING until Master Super Admin approves
            store.dispatch(AppAction.CompleteKycVerification("Aria Vance", "Passport", "photo_id_uri"))
            val pendingKyc = withTimeout(5000L) {
                store.state.first { it.gateState.kycStatus == KycReviewStatus.PENDING.name }
            }
            assertFalse(pendingKyc.masterReadiness.kycCompleted)

            // Master Super Admin approves the member's KYC
            store.dispatch(AppAction.AdminApproveKyc("local_member"))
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
    fun `master super admin domdaddye can approve kyc suspend block assign tasks pick outfit and chat`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = HappyPlaceDatabase.getInstance(context)
        val prefs = PreferencesManager(context)
        val repo = HappyPlaceRepository(db, prefs, CryptoManager())
        val storeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val store = HappyPlaceReduxStore(repo, storeScope)
        try {
            repo.ensureSeedData()
            repo.completeOnboarding()

            // First register a submissive so local_member exists
            store.dispatch(AppAction.SignUpWithEmail("velvet@sub.test", "pass1234"))
            withTimeout(5000L) {
                store.state.first { it.currentScreen == AppScreen.MAIN_TABS && it.userProfile?.email == "velvet@sub.test" }
            }
            store.dispatch(AppAction.Logout)
            withTimeout(5000L) { store.state.first { it.currentScreen == AppScreen.LOGIN } }

            // Login as Master Super Admin using domdaddye@gmail.com
            store.dispatch(AppAction.LoginWithEmail(HappyPlaceRepository.MASTER_ADMIN_EMAIL, "masterpass"))
            val masterState = withTimeout(5000L) {
                store.state.first {
                    it.currentScreen == AppScreen.MASTER_DASHBOARD &&
                        it.gateState.isMasterAdmin &&
                        it.managedMembers.size >= 3
                }
            }
            assertTrue(masterState.gateState.isMasterAdmin)

            // Approve a pending seeded member's KYC (sub_elena)
            store.dispatch(AppAction.AdminApproveKyc("sub_elena"))
            withTimeout(5000L) {
                store.state.first { s ->
                    s.managedMembers.first { it.memberId == "sub_elena" }.kycStatus == KycReviewStatus.APPROVED.name
                }
            }

            // Assign a custom timed task & award devotion points to local_member
            store.dispatch(
                AppAction.AdminAssignTask(
                    memberId = "local_member",
                    title = "Evening Silk Pose",
                    instructions = "Hold pose quietly for 3 minutes.",
                    durationSeconds = 180,
                    pointsReward = 45
                )
            )
            withTimeout(5000L) {
                store.state.first { s -> s.timedChallenges.any { it.title == "Evening Silk Pose" && it.assignedByMaster } }
            }

            // Pick tonight's outfit from the sensual vault
            val firstMedia = withTimeout(5000L) {
                store.state.first { it.vaultMedia.isNotEmpty() }.vaultMedia.first()
            }
            store.dispatch(AppAction.AdminPickOutfit(firstMedia.id))
            withTimeout(5000L) {
                store.state.first { s -> s.vaultMedia.first { it.id == firstMedia.id }.isMasterOutfitPick }
            }

            // Open two-way chat with Elena as Master
            val elena = store.state.value.managedMembers.first { it.memberId == "sub_elena" }
            store.dispatch(AppAction.AdminOpenMemberChat(elena))
            val masterChat = withTimeout(5000L) {
                store.state.first { it.currentScreen == AppScreen.ENCRYPTED_CHAT_THREAD }
            }
            assertTrue(masterChat.activeChatTarget?.isMasterSender == true)
            store.dispatch(AppAction.CloseEncryptedChat)
            withTimeout(5000L) { store.state.first { it.currentScreen == AppScreen.MASTER_DASHBOARD } }

            // Block local_member and confirm blocked submissive cannot sign back in
            store.dispatch(AppAction.AdminSetMemberStatus("local_member", MemberAccountStatus.BLOCKED))
            withTimeout(5000L) {
                store.state.first { it.gateState.localAccountStatus == MemberAccountStatus.BLOCKED.name }
            }
            store.dispatch(AppAction.Logout)
            withTimeout(5000L) { store.state.first { it.currentScreen == AppScreen.LOGIN } }

            store.dispatch(AppAction.LoginWithEmail("velvet@sub.test", "pass1234"))
            val blockedAttempt = withTimeout(5000L) {
                store.state.first { it.authUiState.errorMessage?.contains("blocked", ignoreCase = true) == true }
            }
            assertEquals(AppScreen.LOGIN, blockedAttempt.currentScreen)
        } finally {
            storeScope.cancel()
            prefs.clearAll()
        }
    }

    @Test
    fun `play sensual custom dares scene agreement sub-drop care safety timer decoy and pin work end to end`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = HappyPlaceDatabase.getInstance(context)
        val prefs = PreferencesManager(context)
        val repo = HappyPlaceRepository(db, prefs, CryptoManager())
        val storeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val store = HappyPlaceReduxStore(repo, storeScope)
        try {
            repo.ensureSeedData()

            // Wait for seeded Vault Media (4 sensual images), Kink Checklist, Timed Challenges, Rewards, Rituals, Mood Logs
            val seeded = withTimeout(5000L) {
                store.state.first {
                    it.vaultMedia.size >= 4 &&
                        it.kinkChecklist.size >= 10 &&
                        it.timedChallenges.size >= 4 &&
                        it.devotionRewards.size >= 5 &&
                        it.ritualEvents.size >= 3 &&
                        it.moodLogs.isNotEmpty()
                }
            }
            assertTrue(seeded.vaultMedia.all { it.isBlurredByDefault })

            // Custom Dare creation + Hard-Limit filtering
            store.dispatch(
                AppAction.AddCustomPlayItem(
                    itemType = "DARE",
                    title = "Silk Ribbon Blindfold",
                    instructions = "Tie a soft ribbon and breathe slowly for 2 minutes.",
                    linkedKinkName = "Silk & Soft Bondage",
                    pointsReward = 35
                )
            )
            val withCustom = withTimeout(5000L) {
                store.state.first { s -> s.customPlayItems.any { it.title == "Silk Ribbon Blindfold" } }
            }
            assertTrue(PlayCatalog.filterSafeDares(withCustom.kinkChecklist, withCustom.customPlayItems).any { it.title == "Silk Ribbon Blindfold" })

            val bondageItem = seeded.kinkChecklist.first { it.name == "Silk & Soft Bondage" }
            store.dispatch(AppAction.UpdateKinkChecklistStatus(bondageItem.id, KinkConsentStatus.HARD_LIMIT))
            val updatedState = withTimeout(5000L) {
                store.state.first { s ->
                    s.kinkChecklist.first { it.id == bondageItem.id }.status == KinkConsentStatus.HARD_LIMIT.name
                }
            }
            val filteredDares = PlayCatalog.filterSafeDares(updatedState.kinkChecklist, updatedState.customPlayItems)
            assertFalse(filteredDares.any { it.linkedKinkName == "Silk & Soft Bondage" })

            // Headspace Mood, Brat Meter, Devotion Points, Obedience Rank & Reward Redemption
            store.dispatch(AppAction.SetCurrentMood("Bratty"))
            store.dispatch(AppAction.SetBratLevel(80))
            store.dispatch(AppAction.CompleteDareWheel("Test Dare", 120))
            val afterPoints = withTimeout(5000L) {
                store.state.first {
                    it.gateState.currentMood == "Bratty" &&
                        it.gateState.bratLevel == 80 &&
                        it.gateState.devotionPoints >= 150
                }
            }
            assertTrue(ObedienceRank.fromPoints(afterPoints.gateState.devotionPoints).ordinal >= ObedienceRank.DEVOTED.ordinal)

            val praiseReward = afterPoints.devotionRewards.first { it.id == "rew_praise" }
            store.dispatch(AppAction.RedeemDevotionReward(praiseReward))
            withTimeout(5000L) {
                store.state.first { s -> s.devotionRewards.first { it.id == "rew_praise" }.isUnlocked }
            }

            // Pre-Scene Agreement Card + Meet-Up Safety Timer
            store.dispatch(AppAction.SignSceneAgreement("Slow pace tonight with warm tea after.", shareToMaster = false))
            store.dispatch(AppAction.StartSafetyTimer(90, "Maya (555-0192)", "Downtown Loft"))
            val safetyActive = withTimeout(5000L) {
                store.state.first {
                    it.gateState.sceneAgreementSignedAt > 0L &&
                        it.gateState.safetyTimerEndAt > System.currentTimeMillis()
                }
            }
            assertEquals("Maya (555-0192)", safetyActive.gateState.safetyTrustedContact)
            store.dispatch(AppAction.ConfirmSafetyTimerSafe)
            withTimeout(5000L) { store.state.first { it.gateState.safetyTimerEndAt == 0L } }

            // Safeword RED immediately opens Guided Aftercare Mode & schedules 24h Sub-Drop Care
            store.dispatch(AppAction.SetSafewordLevel(SafewordLevel.RED))
            val afterRed = withTimeout(5000L) {
                store.state.first {
                    it.currentScreen == AppScreen.AFTERCARE &&
                        it.gateState.safewordLevel == SafewordLevel.RED.name &&
                        it.gateState.subDropReminderAt > System.currentTimeMillis()
                }
            }
            assertEquals(AppScreen.AFTERCARE, afterRed.currentScreen)

            store.dispatch(AppAction.CompleteSubDropCheckIn("Hydrated, rested, and feeling warm."))
            withTimeout(5000L) {
                store.state.first { it.gateState.subDropReminderAt == 0L && it.gateState.subDropCareNote.contains("Hydrated") }
            }

            // Discreet Mode, Quick-Hide Decoy, Shake-to-Hide, Haptics, Auto-Lock Timer, and 4-Digit Privacy PIN
            store.dispatch(AppAction.UpdateDiscreetMode(true, "Wellness Log"))
            store.dispatch(AppAction.SetShakeToHideEnabled(true))
            store.dispatch(AppAction.SetHapticsEnabled(false))
            store.dispatch(AppAction.SetDecoyVisible(true))
            store.dispatch(AppAction.UpdateAutoLockMinutes(3))
            store.dispatch(AppAction.SetPrivacyPin("2468"))
            val secured = withTimeout(5000L) {
                store.state.first {
                    it.isDecoyVisible &&
                        it.gateState.discreetModeEnabled &&
                        it.gateState.discreetCoverTitle == "Wellness Log" &&
                        it.gateState.shakeToHideEnabled &&
                        !it.gateState.hapticsEnabled &&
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
