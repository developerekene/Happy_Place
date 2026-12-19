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
import com.devekene.happyplace.data.local.AppGateState
import com.devekene.happyplace.data.local.CustomPlayItemEntity
import com.devekene.happyplace.data.local.KinkChecklistEntity
import com.devekene.happyplace.data.local.KinkConsentStatus
import com.devekene.happyplace.data.local.ObedienceRank
import com.devekene.happyplace.data.local.PlayCatalog
import com.devekene.happyplace.data.local.PreferencesManager
import com.devekene.happyplace.data.local.SelfFocusCategory
import com.devekene.happyplace.data.local.SelfFocusEntryEntity
import com.devekene.happyplace.data.local.UserProfileEntity
import com.devekene.happyplace.security.CryptoManager
import com.devekene.happyplace.security.GoogleAuthHelper
import com.devekene.happyplace.store.AppState
import com.devekene.happyplace.ui.theme.BloodRedPrimary
import com.devekene.happyplace.ui.theme.PureWhite
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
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
    fun `app branding firebase database config and theme match specification`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Happy Place", context.getString(R.string.app_name))
        assertEquals("A Submissive Sanctuary", context.getString(R.string.app_tagline))
        assertEquals("(default)", context.getString(R.string.firestore_database_id))
        assertEquals("domdaddye@gmail.com", GoogleAuthHelper.MASTER_ADMIN_EMAIL)
        assertTrue(context.getString(R.string.default_web_client_id).isNotBlank())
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
    fun `master chat readiness requires approved kyc complete profile kinks protocols and fantasies`() {
        val incompleteState = AppState(
            gateState = AppGateState(identityVerified = false),
            userProfile = UserProfileEntity(
                uid = "sub_1",
                handle = "@aria",
                displayName = "Aria",
                email = "aria@gmail.com",
                city = "",
                roleFocus = "Submissive",
                bio = "",
                interestsCsv = "",
                boundariesNote = ""
            )
        )
        assertFalse(incompleteState.masterReadiness.isReady)
        assertEquals(0, incompleteState.masterReadiness.completedSteps)

        val readyState = AppState(
            gateState = AppGateState(identityVerified = true),
            userProfile = UserProfileEntity(
                uid = "sub_1",
                handle = "@aria",
                displayName = "Aria",
                email = "aria@gmail.com",
                city = "Austin",
                roleFocus = "Devoted Submissive",
                bio = "Committed to daily submission.",
                interestsCsv = "Sensory Play",
                boundariesNote = "Hard limits respected always."
            ),
            selfFocusEntries = listOf(
                SelfFocusEntryEntity(id = 1, category = SelfFocusCategory.KINK.name, title = "Sensory Play", reflectionNote = ""),
                SelfFocusEntryEntity(id = 2, category = SelfFocusCategory.PROTOCOL.name, title = "Evening Kneel", reflectionNote = ""),
                SelfFocusEntryEntity(id = 3, category = SelfFocusCategory.FANTASY.name, title = "Candlelit Surrender", reflectionNote = "")
            )
        )
        assertTrue(readyState.masterReadiness.isReady)
        assertEquals(5, readyState.masterReadiness.completedSteps)
    }

    @Test
    fun `play catalog filters hard limits and computes obedience ranks`() {
        val checklist = listOf(
            KinkChecklistEntity(id = 1, name = "Silk & Soft Bondage", category = "Restraint", status = KinkConsentStatus.HARD_LIMIT.name),
            KinkChecklistEntity(id = 2, name = "Praise & Degradation", category = "Verbal", status = KinkConsentStatus.YES.name)
        )
        assertTrue(PlayCatalog.filterSafeDares(checklist, emptyList()).isEmpty())
        assertTrue(PlayCatalog.filterSafeConsequences(checklist, emptyList()).isEmpty())

        val customItems = listOf(
            CustomPlayItemEntity(
                id = 10,
                itemType = "DARE",
                title = "Silk Ribbon Blindfold",
                instructions = "Soft ribbon tease.",
                linkedKinkName = "Silk & Soft Bondage",
                pointsReward = 35
            ),
            CustomPlayItemEntity(
                id = 11,
                itemType = "DARE",
                title = "Affirmation Check-In",
                instructions = "Share a praise note.",
                linkedKinkName = "Praise & Degradation",
                pointsReward = 25
            )
        )
        val filtered = PlayCatalog.filterSafeDares(checklist, customItems)
        assertFalse(filtered.any { it.linkedKinkName == "Silk & Soft Bondage" })
        assertTrue(filtered.any { it.linkedKinkName == "Praise & Degradation" })

        assertEquals(ObedienceRank.INITIATE, ObedienceRank.fromPoints(45))
        assertEquals(ObedienceRank.DEVOTED, ObedienceRank.fromPoints(100))
        assertEquals(ObedienceRank.TRUSTED, ObedienceRank.fromPoints(180))
        assertEquals(ObedienceRank.COLLARED, ObedienceRank.fromPoints(260))
    }

    @Test
    fun `device privacy preferences persist pin discreet cover and agreement state`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = PreferencesManager(context)
        try {
            prefs.saveOnboardingCompleted()
            prefs.saveAgreementSigned("A.V.", "sig_hash_123", 123456789L, "Downloads/HappyPlace.pdf")
            prefs.updateDiscreetMode(true, "Wellness Log")
            prefs.updateAutoLockMinutes(3)
            prefs.setPrivacyPin("hash_2468")

            val gate = prefs.gateState.first()
            assertTrue(gate.onboardingCompleted)
            assertTrue(gate.agreementSigned)
            assertTrue(gate.discreetModeEnabled)
            assertEquals("Wellness Log", gate.discreetCoverTitle)
            assertEquals(3, gate.autoLockMinutes)
            assertTrue(gate.pinEnabled)
        } finally {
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
