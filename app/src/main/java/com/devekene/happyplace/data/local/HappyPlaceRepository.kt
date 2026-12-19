package com.devekene.happyplace.data.local

import com.devekene.happyplace.security.CryptoManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

data class DecryptedMessage(
    val id: Long,
    val threadId: String,
    val threadTitle: String,
    val senderHandle: String,
    val isFromMe: Boolean,
    val plainText: String,
    val cipherPreview: String,
    val timestamp: Long,
    val isGroupMessage: Boolean,
    val mediaType: ChatMediaType = ChatMediaType.TEXT,
    val mediaUri: String? = null,
    val isViewOnce: Boolean = false,
    val isViewed: Boolean = false,
    val watermarkText: String? = null,
    val audioDurationSec: Int = 0
)

data class ChatThreadSummary(
    val threadId: String,
    val title: String,
    val lastSender: String,
    val lastPreview: String,
    val lastTimestamp: Long,
    val isGroup: Boolean
)

class HappyPlaceRepository(
    private val db: HappyPlaceDatabase,
    private val prefs: PreferencesManager,
    val crypto: CryptoManager
) {
    val gateState: Flow<AppGateState> = prefs.gateState
    val userProfile: Flow<UserProfileEntity?> = db.userProfileDao().observeProfile()
    val selfFocusEntries: Flow<List<SelfFocusEntryEntity>> = db.selfFocusDao().observeEntries()
    val anonymousSubProgress: Flow<List<AnonymousSubProgressEntity>> = db.anonymousSubProgressDao().observeProgress()
    val masterDirectives: Flow<List<MasterDirectiveEntity>> = db.masterDirectiveDao().observeDirectives()
    val memories: Flow<List<MemoryTagEntity>> = db.memoryTagDao().observeMemories()
    val notifications: Flow<List<AppNotificationEntity>> = db.notificationDao().observeNotifications()
    val vaultMedia: Flow<List<VaultMediaEntity>> = db.vaultMediaDao().observeVaultMedia()
    val kinkChecklist: Flow<List<KinkChecklistEntity>> = db.kinkChecklistDao().observeChecklist()
    val timedChallenges: Flow<List<TimedChallengeEntity>> = db.timedChallengeDao().observeChallenges()
    val devotionRewards: Flow<List<DevotionRewardEntity>> = db.devotionRewardDao().observeRewards()
    val ritualEvents: Flow<List<RitualEventEntity>> = db.ritualEventDao().observeRituals()

    val chatThreads: Flow<List<ChatThreadSummary>> = db.encryptedMessageDao()
        .observeAllMessages()
        .map { messages ->
            messages.groupBy { it.threadId }.map { (threadId, threadMsgs) ->
                val latest = threadMsgs.maxByOrNull { it.timestamp } ?: threadMsgs.first()
                ChatThreadSummary(
                    threadId = threadId,
                    title = latest.threadTitle,
                    lastSender = latest.senderHandle,
                    lastPreview = when (latest.mediaType) {
                        ChatMediaType.VOICE.name -> "Voice whisper (${latest.audioDurationSec}s)"
                        ChatMediaType.PHOTO.name -> if (latest.isViewOnce) "View-once photo" else "Private photo"
                        else -> crypto.decrypt(latest.cipherTextBase64, latest.ivBase64)
                    },
                    lastTimestamp = latest.timestamp,
                    isGroup = latest.isGroupMessage
                )
            }.sortedByDescending { it.lastTimestamp }
        }

    fun observeThreadMessages(threadId: String): Flow<List<DecryptedMessage>> {
        return db.encryptedMessageDao().observeThread(threadId).map { list ->
            list.map { entity ->
                val resolvedType = runCatching { ChatMediaType.valueOf(entity.mediaType) }
                    .getOrDefault(ChatMediaType.TEXT)
                DecryptedMessage(
                    id = entity.id,
                    threadId = entity.threadId,
                    threadTitle = entity.threadTitle,
                    senderHandle = entity.senderHandle,
                    isFromMe = entity.isFromMe,
                    plainText = crypto.decrypt(entity.cipherTextBase64, entity.ivBase64),
                    cipherPreview = entity.cipherTextBase64.take(28) + "…",
                    timestamp = entity.timestamp,
                    isGroupMessage = entity.isGroupMessage,
                    mediaType = resolvedType,
                    mediaUri = entity.mediaUri,
                    isViewOnce = entity.isViewOnce,
                    isViewed = entity.isViewed,
                    watermarkText = entity.watermarkText,
                    audioDurationSec = entity.audioDurationSec
                )
            }
        }
    }

    suspend fun ensureSeedData() {
        if (db.masterDirectiveDao().count() == 0) {
            db.masterDirectiveDao().insertAll(
                listOf(
                    MasterDirectiveEntity(
                        id = "dir_checkin",
                        title = "Evening Kneeling & Headspace Check-In",
                        guidance = "Spend 5 quiet minutes centering your mind, checking in with your body, and setting your intention for your submission.",
                        category = "Daily Ritual",
                        isAcknowledged = true,
                        isCompleted = false
                    ),
                    MasterDirectiveEntity(
                        id = "dir_wants_list",
                        title = "Write Down Your Kinks, Protocols & Fantasies",
                        guidance = "Be completely honest with yourself. Add at least one kink, one protocol, and one sexual fantasy so Master truly understands you.",
                        category = "Self-Discovery",
                        isAcknowledged = false,
                        isCompleted = false
                    ),
                    MasterDirectiveEntity(
                        id = "dir_boundaries",
                        title = "Confirm Your Hard Limits & Aftercare Needs",
                        guidance = "Write your firm boundaries and what helps you feel cared for afterward in your Profile.",
                        category = "Consent & Care",
                        isAcknowledged = false,
                        isCompleted = false
                    )
                )
            )
        }

        if (db.anonymousSubProgressDao().count() == 0) {
            db.anonymousSubProgressDao().insertAll(
                listOf(
                    AnonymousSubProgressEntity(
                        id = "anon_04",
                        anonymousCode = "Submissive #04",
                        milestoneTitle = "Completed a 14-day daily protocol streak",
                        focusArea = "Daily Protocols & Devotion",
                        streakDays = 14,
                        completionPercent = 92,
                        updatedLabel = "Active today"
                    ),
                    AnonymousSubProgressEntity(
                        id = "anon_11",
                        anonymousCode = "Submissive #11",
                        milestoneTitle = "Shared kinks, fantasies & aftercare plan",
                        focusArea = "Kinks & Fantasies",
                        streakDays = 9,
                        completionPercent = 81,
                        updatedLabel = "Updated 2h ago"
                    ),
                    AnonymousSubProgressEntity(
                        id = "anon_19",
                        anonymousCode = "Submissive #19",
                        milestoneTitle = "21 days of honest headspace check-ins",
                        focusArea = "Mindful Submission",
                        streakDays = 21,
                        completionPercent = 96,
                        updatedLabel = "Updated 4h ago"
                    ),
                    AnonymousSubProgressEntity(
                        id = "anon_27",
                        anonymousCode = "Submissive #27",
                        milestoneTitle = "Completed first 5 guidance tasks",
                        focusArea = "Trust & Foundations",
                        streakDays = 6,
                        completionPercent = 68,
                        updatedLabel = "Updated yesterday"
                    )
                )
            )
        }

        if (db.encryptedMessageDao().count() == 0) {
            val now = System.currentTimeMillis()
            val welcomeMsg = crypto.encrypt(
                "Welcome to Happy Place. You have completed your preparation and this private chat directly with Master is now open. Share your thoughts, check-ins, voice whispers, and desires whenever you are ready."
            )
            db.encryptedMessageDao().insertMessage(
                EncryptedMessageEntity(
                    threadId = MASTER_THREAD_ID,
                    threadTitle = MASTER_THREAD_TITLE,
                    senderHandle = "Master",
                    isFromMe = false,
                    cipherTextBase64 = welcomeMsg.cipherTextBase64,
                    ivBase64 = welcomeMsg.ivBase64,
                    timestamp = now - 1800_000L,
                    isGroupMessage = false
                )
            )
        }

        if (db.vaultMediaDao().count() == 0) {
            val now = System.currentTimeMillis()
            db.vaultMediaDao().insertAll(
                listOf(
                    VaultMediaEntity(
                        title = "Crimson Silk Surrender",
                        caption = "Soft crimson satin draped across crisp sheets—tap to unveil.",
                        category = "Boudoir Inspiration",
                        bundledResName = "img_sensual_silk",
                        isBlurredByDefault = true,
                        createdAt = now - 4000L
                    ),
                    VaultMediaEntity(
                        title = "Velvet Blindfold & Lace",
                        caption = "Heighten every touch when sight fades away.",
                        category = "Sensory Mood",
                        bundledResName = "img_sensual_blindfold",
                        isBlurredByDefault = true,
                        createdAt = now - 3000L
                    ),
                    VaultMediaEntity(
                        title = "Satin Collar by Candlelight",
                        caption = "An intimate evening symbol of trust and devotion.",
                        category = "Devotion",
                        bundledResName = "img_sensual_boudoir",
                        isBlurredByDefault = true,
                        createdAt = now - 2000L
                    ),
                    VaultMediaEntity(
                        title = "Candlelit Anticipation",
                        caption = "Warm wax, velvet petals, and slow unhurried tension.",
                        category = "Scene Mood",
                        bundledResName = "img_sensual_candlelight",
                        isBlurredByDefault = true,
                        createdAt = now - 1000L
                    )
                )
            )
        }

        if (db.kinkChecklistDao().count() == 0) {
            db.kinkChecklistDao().insertAll(
                listOf(
                    KinkChecklistEntity(name = "Praise & Degradation", category = "Mind & Emotion", status = KinkConsentStatus.YES.name),
                    KinkChecklistEntity(name = "Sensory Deprivation", category = "Sensory", status = KinkConsentStatus.YES.name),
                    KinkChecklistEntity(name = "Silk & Soft Bondage", category = "Bondage", status = KinkConsentStatus.YES.name),
                    KinkChecklistEntity(name = "Obedience Rituals", category = "Protocol", status = KinkConsentStatus.YES.name),
                    KinkChecklistEntity(name = "Tease & Denial", category = "Anticipation", status = KinkConsentStatus.MAYBE.name),
                    KinkChecklistEntity(name = "Dirty Talk & Whispers", category = "Intimacy", status = KinkConsentStatus.YES.name),
                    KinkChecklistEntity(name = "Collaring & Ownership", category = "Protocol", status = KinkConsentStatus.YES.name),
                    KinkChecklistEntity(name = "Intimate Roleplay", category = "Fantasy", status = KinkConsentStatus.MAYBE.name),
                    KinkChecklistEntity(name = "Light Spanking & Impact", category = "Sensory", status = KinkConsentStatus.MAYBE.name),
                    KinkChecklistEntity(name = "Temperature Play (Ice/Wax)", category = "Sensory", status = KinkConsentStatus.MAYBE.name),
                    KinkChecklistEntity(name = "Public Subtle Teasing", category = "Anticipation", status = KinkConsentStatus.HARD_LIMIT.name),
                    KinkChecklistEntity(name = "Breath Play", category = "Safety", status = KinkConsentStatus.HARD_LIMIT.name)
                )
            )
        }

        if (db.timedChallengeDao().count() == 0) {
            db.timedChallengeDao().insertAll(
                listOf(
                    TimedChallengeEntity(
                        id = "tc_breath",
                        title = "2-Minute Kneeling Stillness",
                        instructions = "Kneel comfortably, rest your palms open on your thighs, and stay completely still until the chime.",
                        durationSeconds = 120,
                        pointsReward = 20
                    ),
                    TimedChallengeEntity(
                        id = "tc_hands_off",
                        title = "3-Minute Hands-Off Tease",
                        instructions = "Keep your hands behind your back while imagining Master's voice guiding your next move.",
                        durationSeconds = 180,
                        pointsReward = 25
                    ),
                    TimedChallengeEntity(
                        id = "tc_sensory",
                        title = "5-Minute Blindfold Focus",
                        instructions = "Close your eyes or wear a soft blindfold and notice every breath, heartbeat, and sensation.",
                        durationSeconds = 300,
                        pointsReward = 35
                    ),
                    TimedChallengeEntity(
                        id = "tc_fantasy_write",
                        title = "4-Minute Naughty Confession",
                        instructions = "Before time runs out, write your boldest fantasy without holding back or overthinking.",
                        durationSeconds = 240,
                        pointsReward = 30
                    )
                )
            )
        }

        if (db.devotionRewardDao().count() == 0) {
            db.devotionRewardDao().insertAll(
                listOf(
                    DevotionRewardEntity(
                        id = "rew_praise",
                        title = "Personal Praise Note from Master",
                        description = "Redeem for a sweet, lingering praise message celebrating your obedience.",
                        pointsCost = 30
                    ),
                    DevotionRewardEntity(
                        id = "rew_outfit",
                        title = "Pick Tonight's Scene Theme",
                        description = "Choose the mood—candlelit silk, playful brat-taming, or slow sensory tease.",
                        pointsCost = 50
                    ),
                    DevotionRewardEntity(
                        id = "rew_voice",
                        title = "Private Evening Voice Whisper",
                        description = "Unlock a dedicated late-night voice whisper check-in with Master.",
                        pointsCost = 75
                    ),
                    DevotionRewardEntity(
                        id = "rew_fantasy",
                        title = "Master's Custom Fantasy Scene",
                        description = "Request a tailored roleplay or guided pleasure scene built around your #1 fantasy.",
                        pointsCost = 100
                    ),
                    DevotionRewardEntity(
                        id = "rew_aftercare",
                        title = "VIP Spoil & Aftercare Night",
                        description = "A slow, tender evening focused purely on praise, pampering, and soft devotion.",
                        pointsCost = 120
                    )
                )
            )
        }

        if (db.ritualEventDao().count() == 0) {
            db.ritualEventDao().insertAll(
                listOf(
                    RitualEventEntity(
                        title = "Evening Kneeling & Mood Check-In",
                        dayLabel = "Tonight",
                        timeLabel = "9:30 PM",
                        category = "Daily Ritual"
                    ),
                    RitualEventEntity(
                        title = "Crimson Lace & Silk Outfit Night",
                        dayLabel = "Friday",
                        timeLabel = "10:00 PM",
                        category = "Scene Night"
                    ),
                    RitualEventEntity(
                        title = "Kink & Limit Review with Master",
                        dayLabel = "Sunday",
                        timeLabel = "8:00 PM",
                        category = "Check-In"
                    )
                )
            )
        }
    }

    suspend fun signAgreement(
        initials: String,
        strokeSignatureData: String,
        pdfPath: String = ""
    ): String {
        val now = System.currentTimeMillis()
        val digest = crypto.sha256Hex("$initials|$strokeSignatureData|$now")
        prefs.saveAgreementSigned(initials.trim().uppercase(), digest, now, pdfPath)
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Agreement Signed & Saved",
                body = "Your signed agreement (${initials.trim().uppercase()}) was downloaded to your phone.",
                category = "SECURITY",
                timestamp = now
            )
        )
        return digest
    }

    suspend fun completeOnboarding() {
        prefs.saveOnboardingCompleted()
    }

    suspend fun completeKycVerification(
        fullName: String,
        idType: String,
        idPhotoUri: String
    ): Result<Unit> {
        if (fullName.trim().length < 2) {
            return Result.failure(IllegalArgumentException("Please enter your full legal name."))
        }
        if (idType.isBlank()) {
            return Result.failure(IllegalArgumentException("Please select an ID document type."))
        }
        val now = System.currentTimeMillis()
        val digest = crypto.sha256Hex("${fullName.trim()}|$idType|$idPhotoUri|$now")
        prefs.saveIdentityVerified(idType, digest, now)
        val current = db.userProfileDao().observeProfile().first()
        if (current != null) {
            db.userProfileDao().upsertProfile(
                current.copy(
                    ageVerified18Plus = true,
                    humanVerified = true
                )
            )
        }
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Identity Check Approved (18+)",
                body = "Your $idType verification is complete.",
                category = "SECURITY",
                timestamp = now
            )
        )
        return Result.success(Unit)
    }

    suspend fun registerWithEmail(
        email: String,
        password: String
    ): Result<UserProfileEntity> {
        val normalizedEmail = email.trim().lowercase()
        if (!normalizedEmail.contains("@") || !normalizedEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        val localPart = normalizedEmail.substringBefore("@").replace(Regex("[^a-z0-9_]"), "")
            .ifBlank { "submissive" }
        val cleanHandle = "@$localPart"
        val defaultDisplayName = localPart.replaceFirstChar { it.uppercase() }
        val now = System.currentTimeMillis()
        val passwordHash = crypto.sha256Hex("$normalizedEmail:$password")

        val profile = UserProfileEntity(
            uid = "local_member",
            handle = cleanHandle,
            displayName = defaultDisplayName,
            email = normalizedEmail,
            city = "",
            roleFocus = "Devoted Submissive",
            bio = "",
            interestsCsv = "",
            boundariesNote = "",
            visibilityMode = ProfileVisibility.PRIVATE.name,
            ageVerified18Plus = false,
            humanVerified = false,
            biometricLocked = false,
            createdAt = now
        )
        db.userProfileDao().upsertProfile(profile)
        prefs.saveRegisteredAccount(
            email = normalizedEmail,
            handle = cleanHandle,
            passwordHash = passwordHash,
            isLoggedIn = true
        )
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Welcome to Happy Place, $defaultDisplayName",
                body = "Complete your 18+ identity check, profile, kinks, protocols, and fantasies to start talking with Master.",
                category = "COMMUNITY",
                timestamp = now
            )
        )
        return Result.success(profile)
    }

    suspend fun authenticateWithGoogle(
        googleEmail: String,
        googleDisplayName: String
    ): Result<UserProfileEntity> {
        val normalizedEmail = googleEmail.trim().lowercase()
        if (!normalizedEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Please select or enter a valid Google email."))
        }
        val existingProfile = db.userProfileDao().observeProfile().first()
        val state = prefs.gateState.first()
        val now = System.currentTimeMillis()

        if (existingProfile != null && state.registeredEmail == normalizedEmail) {
            prefs.setLoggedIn(true)
            return Result.success(existingProfile)
        }

        val localPart = normalizedEmail.substringBefore("@").replace(Regex("[^a-z0-9_]"), "")
            .ifBlank { "submissive" }
        val cleanHandle = "@$localPart"
        val cleanDisplayName = googleDisplayName.trim().ifBlank { localPart.replaceFirstChar { it.uppercase() } }
        val googleAuthHash = crypto.sha256Hex("google_oauth:$normalizedEmail")

        val profile = UserProfileEntity(
            uid = "local_member",
            handle = cleanHandle,
            displayName = cleanDisplayName,
            email = normalizedEmail,
            city = "",
            roleFocus = "Devoted Submissive",
            bio = "",
            interestsCsv = "",
            boundariesNote = "",
            visibilityMode = ProfileVisibility.PRIVATE.name,
            ageVerified18Plus = false,
            humanVerified = false,
            biometricLocked = false,
            createdAt = now
        )
        db.userProfileDao().upsertProfile(profile)
        prefs.saveRegisteredAccount(
            email = normalizedEmail,
            handle = cleanHandle,
            passwordHash = googleAuthHash,
            isLoggedIn = true
        )
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Welcome, $cleanDisplayName",
                body = "Signed in with Google. Complete your identity check, profile, kinks, protocols, and fantasies to unlock Master chat.",
                category = "COMMUNITY",
                timestamp = now
            )
        )
        return Result.success(profile)
    }

    suspend fun loginWithCredentials(emailOrHandle: String, password: String): Result<UserProfileEntity> {
        val state = prefs.gateState.first()
        val identifier = emailOrHandle.trim().lowercase()
        if (identifier.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter both your email or handle and password."))
        }
        if (!state.accountCreated || state.registeredEmail.isBlank()) {
            return Result.failure(IllegalStateException("No account found yet. Tap Sign Up to create yours."))
        }
        val normalizedHandle = if (identifier.startsWith("@")) identifier else "@$identifier"
        val matchesUser = identifier == state.registeredEmail || normalizedHandle == state.registeredHandle
        if (!matchesUser) {
            return Result.failure(IllegalArgumentException("We couldn't find an account for '$emailOrHandle'."))
        }
        val candidateHash = crypto.sha256Hex("${state.registeredEmail}:$password")
        if (candidateHash != state.registeredPasswordHash) {
            return Result.failure(IllegalArgumentException("Incorrect password. Tap Forgot Password to reset it."))
        }

        prefs.setLoggedIn(true)
        val profile = db.userProfileDao().observeProfile().first()
            ?: UserProfileEntity(
                uid = "local_member",
                handle = state.registeredHandle,
                displayName = state.registeredHandle.removePrefix("@").replaceFirstChar { it.uppercase() },
                email = state.registeredEmail,
                city = "",
                roleFocus = "Devoted Submissive",
                bio = "",
                interestsCsv = "",
                boundariesNote = "",
                ageVerified18Plus = state.identityVerified,
                humanVerified = state.identityVerified,
                biometricLocked = state.biometricEnrolled
            ).also { db.userProfileDao().upsertProfile(it) }

        return Result.success(profile)
    }

    suspend fun verifyAccountForReset(emailOrHandle: String): Result<String> {
        val state = prefs.gateState.first()
        val identifier = emailOrHandle.trim().lowercase()
        if (!state.accountCreated || state.registeredEmail.isBlank()) {
            return Result.failure(IllegalStateException("No account exists yet. Create one on the Sign Up screen first."))
        }
        val normalizedHandle = if (identifier.startsWith("@")) identifier else "@$identifier"
        val matches = identifier == state.registeredEmail || normalizedHandle == state.registeredHandle
        if (!matches) {
            return Result.failure(IllegalArgumentException("No account matches '$emailOrHandle'."))
        }
        return Result.success(state.registeredEmail)
    }

    suspend fun resetPassword(newPassword: String): Result<Unit> {
        val state = prefs.gateState.first()
        if (state.registeredEmail.isBlank()) {
            return Result.failure(IllegalStateException("No account found."))
        }
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("New password must be at least 6 characters."))
        }
        val newHash = crypto.sha256Hex("${state.registeredEmail}:$newPassword")
        prefs.updatePasswordHash(newHash)
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Password Updated",
                body = "Your password for ${state.registeredEmail} was changed.",
                category = "SECURITY"
            )
        )
        return Result.success(Unit)
    }

    suspend fun logoutSession() {
        prefs.setLoggedIn(false)
    }

    suspend fun markBiometricEnrolled() {
        val now = System.currentTimeMillis()
        prefs.saveBiometricEnrolled(now)
        prefs.setLoggedIn(true)
        val current = db.userProfileDao().observeProfile().first()
        if (current != null) {
            db.userProfileDao().upsertProfile(current.copy(biometricLocked = true))
        }
    }

    suspend fun requireVerifiedAccess(): Result<AppGateState> {
        val state = prefs.gateState.first()
        return if (!state.agreementSigned || !state.accountCreated || !state.isLoggedIn) {
            Result.failure(SecurityException("Please sign the agreement and sign in first."))
        } else {
            Result.success(state)
        }
    }

    suspend fun requireMasterChatReady(): Result<Unit> {
        val state = requireVerifiedAccess().getOrElse { return Result.failure(it) }
        val profile = db.userProfileDao().observeProfile().first()
        val entries = db.selfFocusDao().observeEntries().first()

        val missing = buildList {
            if (!state.identityVerified) add("18+ identity verification")
            val profileComplete = profile != null &&
                profile.displayName.isNotBlank() &&
                profile.handle.removePrefix("@").isNotBlank() &&
                profile.city.isNotBlank() &&
                profile.roleFocus.isNotBlank() &&
                profile.bio.isNotBlank() &&
                profile.boundariesNote.isNotBlank()
            if (!profileComplete) add("all profile details")
            if (entries.none { it.category == SelfFocusCategory.KINK.name }) add("your kinks")
            if (entries.none { it.category == SelfFocusCategory.PROTOCOL.name }) add("your protocols")
            if (entries.none { it.category == SelfFocusCategory.FANTASY.name }) add("your sexual fantasies")
        }

        return if (missing.isEmpty()) {
            Result.success(Unit)
        } else {
            Result.failure(
                IllegalStateException("Finish ${missing.joinToString(", ")} to start a conversation with Master.")
            )
        }
    }

    suspend fun addSelfFocusEntry(
        category: SelfFocusCategory,
        title: String,
        reflectionNote: String,
        focusLevel: String
    ): Result<Unit> {
        requireVerifiedAccess().getOrElse { return Result.failure(it) }
        val now = System.currentTimeMillis()
        db.selfFocusDao().insertEntry(
            SelfFocusEntryEntity(
                category = category.name,
                title = title.trim(),
                reflectionNote = reflectionNote.trim(),
                focusLevel = focusLevel,
                isCompleted = false,
                createdAt = now
            )
        )
        prefs.adjustDevotionPoints(5)
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Added to ${category.label} (+5 pts)",
                body = "Saved '${title.trim()}' to your submission space.",
                category = "COMMUNITY",
                timestamp = now
            )
        )
        return Result.success(Unit)
    }

    suspend fun toggleSelfFocusCompleted(entry: SelfFocusEntryEntity): Result<Unit> {
        requireVerifiedAccess().getOrElse { return Result.failure(it) }
        val next = !entry.isCompleted
        db.selfFocusDao().setCompleted(entry.id, next)
        if (next) prefs.adjustDevotionPoints(10)
        return Result.success(Unit)
    }

    suspend fun deleteSelfFocusEntry(id: Long) {
        db.selfFocusDao().deleteEntry(id)
    }

    suspend fun toggleMasterDirectiveCompleted(directive: MasterDirectiveEntity): Result<Unit> {
        requireVerifiedAccess().getOrElse { return Result.failure(it) }
        val next = !directive.isCompleted
        db.masterDirectiveDao().setCompleted(directive.id, next)
        if (next) {
            prefs.adjustDevotionPoints(15)
            db.notificationDao().insertNotification(
                AppNotificationEntity(
                    title = "Guidance Task Completed (+15 pts)",
                    body = "You completed '${directive.title}'.",
                    category = "COMMUNITY"
                )
            )
        }
        return Result.success(Unit)
    }

    suspend fun sendEncryptedMessage(
        threadId: String,
        threadTitle: String,
        plainText: String,
        isGroupMessage: Boolean
    ): Result<Unit> {
        requireMasterChatReady().getOrElse { return Result.failure(it) }
        if (plainText.isBlank()) return Result.failure(IllegalArgumentException("Message cannot be empty"))

        val profile = db.userProfileDao().observeProfile().first()
        val handle = profile?.handle ?: "@submissive"
        val encrypted = crypto.encrypt(plainText.trim())
        val now = System.currentTimeMillis()

        db.encryptedMessageDao().insertMessage(
            EncryptedMessageEntity(
                threadId = threadId,
                threadTitle = threadTitle,
                senderHandle = handle,
                isFromMe = true,
                cipherTextBase64 = encrypted.cipherTextBase64,
                ivBase64 = encrypted.ivBase64,
                timestamp = now,
                isGroupMessage = isGroupMessage,
                mediaType = ChatMediaType.TEXT.name
            )
        )

        if (threadId == MASTER_THREAD_ID) {
            val existingCount = db.encryptedMessageDao().observeThread(threadId).first().size
            if (existingCount <= 3) {
                val replyText = "Thank you for checking in. I have reviewed your kinks, protocols, and fantasies—stay grounded and keep sharing honestly with Master."
                val replyEnc = crypto.encrypt(replyText)
                db.encryptedMessageDao().insertMessage(
                    EncryptedMessageEntity(
                        threadId = threadId,
                        threadTitle = threadTitle,
                        senderHandle = "Master",
                        isFromMe = false,
                        cipherTextBase64 = replyEnc.cipherTextBase64,
                        ivBase64 = replyEnc.ivBase64,
                        timestamp = now + 800L,
                        isGroupMessage = false
                    )
                )
            }
        }
        return Result.success(Unit)
    }

    suspend fun sendVoiceMessage(
        threadId: String,
        threadTitle: String,
        audioPath: String,
        durationSeconds: Int
    ): Result<Unit> {
        requireMasterChatReady().getOrElse { return Result.failure(it) }
        val profile = db.userProfileDao().observeProfile().first()
        val handle = profile?.handle ?: "@submissive"
        val label = "Private voice whisper (${durationSeconds.coerceAtLeast(1)}s)"
        val encrypted = crypto.encrypt(label)
        val now = System.currentTimeMillis()

        db.encryptedMessageDao().insertMessage(
            EncryptedMessageEntity(
                threadId = threadId,
                threadTitle = threadTitle,
                senderHandle = handle,
                isFromMe = true,
                cipherTextBase64 = encrypted.cipherTextBase64,
                ivBase64 = encrypted.ivBase64,
                timestamp = now,
                isGroupMessage = false,
                mediaType = ChatMediaType.VOICE.name,
                mediaUri = audioPath,
                audioDurationSec = durationSeconds.coerceAtLeast(1)
            )
        )
        prefs.adjustDevotionPoints(10)
        return Result.success(Unit)
    }

    suspend fun sendPhotoMessage(
        threadId: String,
        threadTitle: String,
        photoUri: String,
        caption: String,
        isViewOnce: Boolean,
        includeWatermark: Boolean
    ): Result<Unit> {
        requireMasterChatReady().getOrElse { return Result.failure(it) }
        val profile = db.userProfileDao().observeProfile().first()
        val handle = profile?.handle ?: "@submissive"
        val messageText = caption.trim().ifBlank {
            if (isViewOnce) "Tap to reveal disappearing naughty photo" else "Private sensual photo"
        }
        val encrypted = crypto.encrypt(messageText)
        val now = System.currentTimeMillis()

        db.encryptedMessageDao().insertMessage(
            EncryptedMessageEntity(
                threadId = threadId,
                threadTitle = threadTitle,
                senderHandle = handle,
                isFromMe = true,
                cipherTextBase64 = encrypted.cipherTextBase64,
                ivBase64 = encrypted.ivBase64,
                timestamp = now,
                isGroupMessage = false,
                mediaType = ChatMediaType.PHOTO.name,
                mediaUri = photoUri,
                isViewOnce = isViewOnce,
                isViewed = false,
                watermarkText = if (includeWatermark) "Private • $handle" else null
            )
        )
        prefs.adjustDevotionPoints(10)
        return Result.success(Unit)
    }

    suspend fun markMessageViewed(messageId: Long) {
        db.encryptedMessageDao().markMessageViewed(messageId)
    }

    // --- 15 New Features Repository Methods ---

    suspend fun addVaultMedia(
        title: String,
        caption: String,
        category: String,
        imageUri: String
    ): Result<Unit> {
        requireVerifiedAccess().getOrElse { return Result.failure(it) }
        db.vaultMediaDao().insert(
            VaultMediaEntity(
                title = title.trim().ifBlank { "Private Sensual Photo" },
                caption = caption.trim().ifBlank { "Blurred by default • Tap to unveil" },
                category = category.ifBlank { "My Private Photos" },
                imageUri = imageUri,
                isBlurredByDefault = true
            )
        )
        prefs.adjustDevotionPoints(10)
        return Result.success(Unit)
    }

    suspend fun deleteVaultMedia(id: Long) {
        db.vaultMediaDao().deleteById(id)
    }

    suspend fun updateKinkChecklistStatus(id: Long, status: KinkConsentStatus) {
        db.kinkChecklistDao().updateStatus(id, status.name)
    }

    suspend fun addCustomKinkChecklistItem(
        name: String,
        category: String,
        status: KinkConsentStatus
    ): Result<Unit> {
        if (name.isBlank()) return Result.failure(IllegalArgumentException("Please enter a kink or scene name."))
        db.kinkChecklistDao().insert(
            KinkChecklistEntity(
                name = name.trim(),
                category = category.trim().ifBlank { "Custom" },
                status = status.name
            )
        )
        return Result.success(Unit)
    }

    suspend fun completeDareWheel(dareTitle: String, pointsReward: Int): Int {
        val total = prefs.adjustDevotionPoints(pointsReward)
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Dare Completed (+$pointsReward pts)",
                body = "You completed '$dareTitle'. Total Devotion Points: $total.",
                category = "COMMUNITY"
            )
        )
        return total
    }

    suspend fun completeTimedChallenge(challenge: TimedChallengeEntity): Int {
        db.timedChallengeDao().markCompleted(challenge.id, true, System.currentTimeMillis())
        val total = prefs.adjustDevotionPoints(challenge.pointsReward)
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Timed Tease Complete (+${challenge.pointsReward} pts)",
                body = "You finished '${challenge.title}' without breaking focus.",
                category = "COMMUNITY"
            )
        )
        return total
    }

    suspend fun redeemDevotionReward(reward: DevotionRewardEntity): Result<Int> {
        val state = prefs.gateState.first()
        if (reward.isUnlocked) {
            return Result.failure(IllegalStateException("You already unlocked '${reward.title}'."))
        }
        if (state.devotionPoints < reward.pointsCost) {
            val needed = reward.pointsCost - state.devotionPoints
            return Result.failure(IllegalStateException("You need $needed more Devotion Points to unlock this treat."))
        }
        val remaining = prefs.adjustDevotionPoints(-reward.pointsCost)
        db.devotionRewardDao().unlockReward(reward.id, System.currentTimeMillis())
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Reward Unlocked!",
                body = "You redeemed '${reward.title}'. Let Master know when you'd like to claim it.",
                category = "COMMUNITY"
            )
        )
        return Result.success(remaining)
    }

    suspend fun setCurrentMood(mood: String) {
        prefs.setCurrentMood(mood)
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Headspace Updated: $mood",
                body = "Your current headspace is now set to '$mood'.",
                category = "COMMUNITY"
            )
        )
    }

    suspend fun setBratLevel(level: Int) {
        prefs.setBratLevel(level)
    }

    suspend fun recordBratConsequenceDrawn(title: String) {
        prefs.adjustDevotionPoints(5)
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Consequence Jar Drawn",
                body = "Playful task drawn: $title (+5 pts)",
                category = "COMMUNITY"
            )
        )
    }

    suspend fun setSafewordLevel(level: SafewordLevel) {
        prefs.setSafewordLevel(level)
        val now = System.currentTimeMillis()
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Safeword Set: ${level.label}",
                body = level.summary,
                category = "SECURITY",
                timestamp = now
            )
        )
        // Also leave a timestamped safeword notice in Master's thread if logged in
        val state = prefs.gateState.first()
        if (state.isLoggedIn) {
            val profile = db.userProfileDao().observeProfile().first()
            val handle = profile?.handle ?: "@submissive"
            val enc = crypto.encrypt("[SAFEWORD ${level.label.uppercase()}] ${level.summary}")
            db.encryptedMessageDao().insertMessage(
                EncryptedMessageEntity(
                    threadId = MASTER_THREAD_ID,
                    threadTitle = MASTER_THREAD_TITLE,
                    senderHandle = handle,
                    isFromMe = true,
                    cipherTextBase64 = enc.cipherTextBase64,
                    ivBase64 = enc.ivBase64,
                    timestamp = now,
                    isGroupMessage = false
                )
            )
            if (level == SafewordLevel.RED) {
                val reply = crypto.encrypt("Everything stops right now. You are safe, cared for, and I am right here with you. Take slow breaths and follow your aftercare checklist.")
                db.encryptedMessageDao().insertMessage(
                    EncryptedMessageEntity(
                        threadId = MASTER_THREAD_ID,
                        threadTitle = MASTER_THREAD_TITLE,
                        senderHandle = "Master",
                        isFromMe = false,
                        cipherTextBase64 = reply.cipherTextBase64,
                        ivBase64 = reply.ivBase64,
                        timestamp = now + 500L,
                        isGroupMessage = false
                    )
                )
            }
        }
    }

    suspend fun signalNeedAftercare() {
        prefs.setCurrentMood("Need Aftercare")
        val now = System.currentTimeMillis()
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Aftercare Alert Sent to Master",
                body = "Master has been notified that you need gentle aftercare and grounding right now.",
                category = "SECURITY",
                timestamp = now
            )
        )
        val profile = db.userProfileDao().observeProfile().first()
        val handle = profile?.handle ?: "@submissive"
        val enc = crypto.encrypt("[AFTERCARE REQUEST] I need gentle aftercare, reassurance, and grounding right now, Master.")
        db.encryptedMessageDao().insertMessage(
            EncryptedMessageEntity(
                threadId = MASTER_THREAD_ID,
                threadTitle = MASTER_THREAD_TITLE,
                senderHandle = handle,
                isFromMe = true,
                cipherTextBase64 = enc.cipherTextBase64,
                ivBase64 = enc.ivBase64,
                timestamp = now,
                isGroupMessage = false
            )
        )
    }

    suspend fun addRitualEvent(
        title: String,
        dayLabel: String,
        timeLabel: String,
        category: String
    ): Result<Unit> {
        if (title.isBlank()) return Result.failure(IllegalArgumentException("Enter a ritual or scene title."))
        db.ritualEventDao().insert(
            RitualEventEntity(
                title = title.trim(),
                dayLabel = dayLabel.trim().ifBlank { "This Week" },
                timeLabel = timeLabel.trim().ifBlank { "9:00 PM" },
                category = category.trim().ifBlank { "Ritual" }
            )
        )
        return Result.success(Unit)
    }

    suspend fun toggleRitualEvent(event: RitualEventEntity) {
        val next = !event.isCompleted
        db.ritualEventDao().setCompleted(event.id, next)
        if (next) prefs.adjustDevotionPoints(10)
    }

    suspend fun deleteRitualEvent(id: Long) {
        db.ritualEventDao().deleteById(id)
    }

    suspend fun updateDiscreetMode(enabled: Boolean, coverTitle: String?) {
        prefs.updateDiscreetMode(enabled, coverTitle)
    }

    suspend fun updateAutoLockMinutes(minutes: Int) {
        prefs.updateAutoLockMinutes(minutes)
    }

    suspend fun setPrivacyPin(pin: String?): Result<Unit> {
        if (pin == null) {
            prefs.setPrivacyPin(null)
            return Result.success(Unit)
        }
        val clean = pin.trim()
        if (clean.length != 4 || !clean.all { it.isDigit() }) {
            return Result.failure(IllegalArgumentException("PIN must be exactly 4 digits."))
        }
        val hash = crypto.sha256Hex("happy_place_pin:$clean")
        prefs.setPrivacyPin(hash)
        return Result.success(Unit)
    }

    suspend fun verifyPrivacyPin(enteredPin: String): Boolean {
        val state = prefs.gateState.first()
        if (!state.pinEnabled || state.pinHash.isBlank()) return true
        val candidateHash = crypto.sha256Hex("happy_place_pin:${enteredPin.trim()}")
        return candidateHash == state.pinHash
    }

    suspend fun addMemoryTag(
        title: String,
        note: String,
        placeLabel: String,
        latitude: Double?,
        longitude: Double?,
        moodTag: String,
        privacyLevel: String,
        photoUri: String?
    ): Result<Unit> {
        requireVerifiedAccess().getOrElse { return Result.failure(it) }
        val now = System.currentTimeMillis()
        db.memoryTagDao().insertMemory(
            MemoryTagEntity(
                title = title.trim(),
                note = note.trim(),
                placeLabel = placeLabel.trim(),
                latitude = latitude,
                longitude = longitude,
                moodTag = moodTag,
                privacyLevel = privacyLevel,
                photoUri = photoUri,
                createdAt = now
            )
        )
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Memory Saved",
                body = "Saved '$title' at $placeLabel.",
                category = "MEMORY",
                timestamp = now
            )
        )
        return Result.success(Unit)
    }

    suspend fun deleteMemory(id: Long) {
        db.memoryTagDao().deleteMemory(id)
    }

    suspend fun updateVisibility(visibility: ProfileVisibility) {
        db.userProfileDao().updateVisibility(visibility.name)
    }

    suspend fun updateFullProfile(
        handle: String,
        displayName: String,
        bio: String,
        interestsCsv: String,
        boundariesNote: String,
        city: String,
        roleFocus: String,
        visibility: ProfileVisibility,
        biometricLocked: Boolean
    ) {
        val cleanHandle = handle.trim().lowercase().let {
            if (it.isBlank()) "@submissive" else if (it.startsWith("@")) it else "@$it"
        }
        val cleanName = displayName.trim().ifBlank { cleanHandle.removePrefix("@").replaceFirstChar { it.uppercase() } }
        db.userProfileDao().updateFullProfile(
            handle = cleanHandle,
            displayName = cleanName,
            bio = bio.trim(),
            interestsCsv = interestsCsv.trim(),
            boundariesNote = boundariesNote.trim(),
            city = city.trim(),
            roleFocus = roleFocus.trim(),
            visibilityMode = visibility.name,
            biometricLocked = biometricLocked
        )
        prefs.updateRegisteredHandle(cleanHandle)
        prefs.setBiometricEnabled(biometricLocked)
    }

    suspend fun updatePrivacySettings(
        privateMode: Boolean? = null,
        screenshotProtection: Boolean? = null,
        hideDistance: Boolean? = null,
        locationConsent: Boolean? = null
    ) {
        prefs.updatePrivacySettings(privateMode, screenshotProtection, hideDistance, locationConsent)
    }

    suspend fun markNotificationRead(id: Long) {
        db.notificationDao().markRead(id)
    }

    suspend fun markAllNotificationsRead() {
        db.notificationDao().markAllRead()
    }

    companion object {
        const val MASTER_THREAD_ID = "dm_master_dom"
        const val MASTER_THREAD_TITLE = "Master"
    }
}
