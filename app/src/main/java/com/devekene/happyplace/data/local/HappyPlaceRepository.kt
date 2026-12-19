package com.devekene.happyplace.data.local

import com.devekene.happyplace.security.CryptoManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
    val managedMembers: Flow<List<ManagedMemberEntity>> = db.managedMemberDao().observeMembers()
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
    val customPlayItems: Flow<List<CustomPlayItemEntity>> = db.customPlayItemDao().observeItems()
    val moodLogs: Flow<List<MoodLogEntity>> = db.moodLogDao().observeLogs()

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
        if (db.managedMemberDao().count() == 0) {
            db.managedMemberDao().upsertAll(
                listOf(
                    ManagedMemberEntity(
                        memberId = "sub_elena",
                        email = "elena.rose@sub.local",
                        handle = "@velvet_elena",
                        displayName = "Elena",
                        city = "London",
                        roleFocus = "Devoted Submissive",
                        kycStatus = KycReviewStatus.PENDING.name,
                        kycFullName = "Elena Rose Vance",
                        kycIdType = "Passport",
                        accountStatus = MemberAccountStatus.ACTIVE.name,
                        currentMood = "Eager",
                        safewordLevel = SafewordLevel.GREEN.name,
                        devotionPoints = 115,
                        obedienceStreakDays = 14,
                        bratLevel = 20,
                        threadId = "dm_sub_elena",
                        lastActiveLabel = "Submitted KYC 12m ago",
                        isLocalUser = false
                    ),
                    ManagedMemberEntity(
                        memberId = "sub_chloe",
                        email = "chloe.v@sub.local",
                        handle = "@silk_chloe",
                        displayName = "Chloe",
                        city = "New York",
                        roleFocus = "Playful Brat",
                        kycStatus = KycReviewStatus.APPROVED.name,
                        kycFullName = "Chloe Sterling",
                        kycIdType = "Driver's License",
                        accountStatus = MemberAccountStatus.ACTIVE.name,
                        currentMood = "Bratty",
                        safewordLevel = SafewordLevel.GREEN.name,
                        devotionPoints = 185,
                        obedienceStreakDays = 21,
                        bratLevel = 72,
                        threadId = "dm_sub_chloe",
                        lastActiveLabel = "Active 5m ago",
                        isLocalUser = false
                    ),
                    ManagedMemberEntity(
                        memberId = "sub_maya",
                        email = "maya.k@sub.local",
                        handle = "@crimson_maya",
                        displayName = "Maya",
                        city = "Austin",
                        roleFocus = "Sensory Submissive",
                        kycStatus = KycReviewStatus.PENDING.name,
                        kycFullName = "Maya Klein",
                        kycIdType = "National ID",
                        accountStatus = MemberAccountStatus.ACTIVE.name,
                        currentMood = "Craving Praise",
                        safewordLevel = SafewordLevel.YELLOW.name,
                        devotionPoints = 65,
                        obedienceStreakDays = 6,
                        bratLevel = 15,
                        threadId = "dm_sub_maya",
                        lastActiveLabel = "Updated mood 22m ago",
                        isLocalUser = false
                    )
                )
            )
            // Seed starter messages for Master's chats with roster members
            val now = System.currentTimeMillis()
            val m1 = crypto.encrypt("Good evening Master, I uploaded my Passport for 18+ KYC approval and I'm eager for my first assignment.")
            db.encryptedMessageDao().insertMessage(
                EncryptedMessageEntity(
                    threadId = "dm_sub_elena",
                    threadTitle = "Elena (@velvet_elena)",
                    senderHandle = "@velvet_elena",
                    isFromMe = false,
                    cipherTextBase64 = m1.cipherTextBase64,
                    ivBase64 = m1.ivBase64,
                    timestamp = now - 720_000L
                )
            )
            val m2 = crypto.encrypt("Master, I finished my 5-minute blindfold challenge and I'm feeling a little bratty tonight.")
            db.encryptedMessageDao().insertMessage(
                EncryptedMessageEntity(
                    threadId = "dm_sub_chloe",
                    threadTitle = "Chloe (@silk_chloe)",
                    senderHandle = "@silk_chloe",
                    isFromMe = false,
                    cipherTextBase64 = m2.cipherTextBase64,
                    ivBase64 = m2.ivBase64,
                    timestamp = now - 300_000L
                )
            )
        }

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

        if (db.encryptedMessageDao().observeThread(MASTER_THREAD_ID).first().isEmpty()) {
            val now = System.currentTimeMillis()
            val welcomeMsg = crypto.encrypt(
                "Welcome to Happy Place. Once Master approves your 18+ KYC and you complete your profile, kinks, protocols, and fantasies, this private chat with Master is fully open."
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
                        folder = "Boudoir",
                        bundledResName = "img_sensual_silk",
                        isBlurredByDefault = true,
                        createdAt = now - 4000L
                    ),
                    VaultMediaEntity(
                        title = "Velvet Blindfold & Lace",
                        caption = "Heighten every touch when sight fades away.",
                        category = "Lingerie & Lace",
                        folder = "Lingerie",
                        bundledResName = "img_sensual_blindfold",
                        isBlurredByDefault = true,
                        createdAt = now - 3000L
                    ),
                    VaultMediaEntity(
                        title = "Satin Collar Evening Look",
                        caption = "An intimate crimson satin collar set—ready for Master's outfit pick.",
                        category = "Scene Outfit",
                        folder = "Outfits",
                        bundledResName = "img_sensual_boudoir",
                        isBlurredByDefault = true,
                        isMasterOutfitPick = true,
                        createdAt = now - 2000L
                    ),
                    VaultMediaEntity(
                        title = "Candlelit Anticipation",
                        caption = "Warm wax, velvet petals, and slow unhurried tension.",
                        category = "For Master",
                        folder = "For Master",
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

        if (db.moodLogDao().count() == 0) {
            val now = System.currentTimeMillis()
            val dayMs = 86_400_000L
            db.moodLogDao().insertAll(
                listOf(
                    MoodLogEntity(mood = "Playful", devotionPointsSnapshot = 15, dayLabel = "Mon", timestamp = now - 5 * dayMs),
                    MoodLogEntity(mood = "Eager", devotionPointsSnapshot = 25, dayLabel = "Tue", timestamp = now - 4 * dayMs),
                    MoodLogEntity(mood = "Craving Praise", devotionPointsSnapshot = 30, dayLabel = "Wed", timestamp = now - 3 * dayMs),
                    MoodLogEntity(mood = "Bratty", devotionPointsSnapshot = 35, dayLabel = "Thu", timestamp = now - 2 * dayMs),
                    MoodLogEntity(mood = "Subspace", devotionPointsSnapshot = 45, dayLabel = "Fri", timestamp = now - dayMs)
                )
            )
        }
    }

    // --- Auth + Master Super Admin (domdaddye@gmail.com) ---

    fun isMasterAdminEmail(email: String): Boolean =
        email.trim().equals(MASTER_ADMIN_EMAIL, ignoreCase = true)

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
        // Submits KYC to Master Super Admin (domdaddye@gmail.com) for approval
        prefs.saveIdentityVerified(idType, digest, now, approved = false)
        val profile = db.userProfileDao().observeProfile().first()
        val existingMember = db.managedMemberDao().getLocalMember()
        db.managedMemberDao().upsert(
            (existingMember ?: ManagedMemberEntity(
                memberId = LOCAL_MEMBER_ID,
                email = profile?.email ?: prefs.gateState.first().registeredEmail.ifBlank { "member@happyplace.app" },
                handle = profile?.handle ?: "@submissive",
                displayName = profile?.displayName ?: fullName.trim(),
                city = profile?.city ?: "",
                roleFocus = profile?.roleFocus ?: "Devoted Submissive",
                threadId = MASTER_THREAD_ID,
                isLocalUser = true
            )).copy(
                kycStatus = KycReviewStatus.PENDING.name,
                kycFullName = fullName.trim(),
                kycIdType = idType,
                kycPhotoUri = idPhotoUri,
                lastActiveLabel = "Submitted KYC just now"
            )
        )
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "18+ KYC Sent to Master for Review",
                body = "Your $idType submission is in Master's approval queue. You will be notified as soon as Master approves it.",
                category = "SECURITY",
                timestamp = now
            )
        )
        return Result.success(Unit)
    }

    suspend fun registerWithEmail(
        email: String,
        password: String
    ): Result<Boolean> {
        val normalizedEmail = email.trim().lowercase()
        if (!normalizedEmail.contains("@") || !normalizedEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        if (isMasterAdminEmail(normalizedEmail)) {
            prefs.setMasterAdminSession(true)
            return Result.success(true)
        }

        val localPart = normalizedEmail.substringBefore("@").replace(Regex("[^a-z0-9_]"), "")
            .ifBlank { "submissive" }
        val cleanHandle = "@$localPart"
        val defaultDisplayName = localPart.replaceFirstChar { it.uppercase() }
        val now = System.currentTimeMillis()
        val passwordHash = crypto.sha256Hex("$normalizedEmail:$password")

        val profile = UserProfileEntity(
            uid = LOCAL_MEMBER_ID,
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
        db.managedMemberDao().upsert(
            ManagedMemberEntity(
                memberId = LOCAL_MEMBER_ID,
                email = normalizedEmail,
                handle = cleanHandle,
                displayName = defaultDisplayName,
                city = "",
                roleFocus = "Devoted Submissive",
                kycStatus = KycReviewStatus.PENDING.name,
                accountStatus = MemberAccountStatus.ACTIVE.name,
                currentMood = prefs.gateState.first().currentMood,
                devotionPoints = prefs.gateState.first().devotionPoints,
                threadId = MASTER_THREAD_ID,
                lastActiveLabel = "Joined just now",
                isLocalUser = true
            )
        )
        prefs.saveRegisteredAccount(
            email = normalizedEmail,
            handle = cleanHandle,
            passwordHash = passwordHash,
            isLoggedIn = true,
            isMasterAdmin = false
        )
        prefs.setLocalAccountStatus(MemberAccountStatus.ACTIVE)
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Welcome to Happy Place, $defaultDisplayName",
                body = "Submit your 18+ KYC for Master's approval, finish your profile, and add your kinks, protocols, and fantasies.",
                category = "COMMUNITY",
                timestamp = now
            )
        )
        return Result.success(false)
    }

    suspend fun authenticateWithGoogle(
        googleEmail: String,
        googleDisplayName: String
    ): Result<Boolean> {
        val normalizedEmail = googleEmail.trim().lowercase()
        if (!normalizedEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Please select or enter a valid Google email."))
        }
        if (isMasterAdminEmail(normalizedEmail)) {
            prefs.setMasterAdminSession(true)
            return Result.success(true)
        }

        val state = prefs.gateState.first()
        if (state.registeredEmail == normalizedEmail && state.localAccountStatus != MemberAccountStatus.ACTIVE.name) {
            return Result.failure(
                SecurityException("Your account is currently ${state.localAccountStatus.lowercase()} by Master.")
            )
        }

        val existingProfile = db.userProfileDao().observeProfile().first()
        val now = System.currentTimeMillis()
        if (existingProfile != null && state.registeredEmail == normalizedEmail) {
            prefs.setLoggedIn(true, isMasterAdmin = false)
            return Result.success(false)
        }

        val localPart = normalizedEmail.substringBefore("@").replace(Regex("[^a-z0-9_]"), "")
            .ifBlank { "submissive" }
        val cleanHandle = "@$localPart"
        val cleanDisplayName = googleDisplayName.trim().ifBlank { localPart.replaceFirstChar { it.uppercase() } }
        val googleAuthHash = crypto.sha256Hex("google_oauth:$normalizedEmail")

        val profile = UserProfileEntity(
            uid = LOCAL_MEMBER_ID,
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
        db.managedMemberDao().upsert(
            ManagedMemberEntity(
                memberId = LOCAL_MEMBER_ID,
                email = normalizedEmail,
                handle = cleanHandle,
                displayName = cleanDisplayName,
                city = "",
                roleFocus = "Devoted Submissive",
                kycStatus = KycReviewStatus.PENDING.name,
                accountStatus = MemberAccountStatus.ACTIVE.name,
                currentMood = state.currentMood,
                devotionPoints = state.devotionPoints,
                threadId = MASTER_THREAD_ID,
                lastActiveLabel = "Signed in with Google",
                isLocalUser = true
            )
        )
        prefs.saveRegisteredAccount(
            email = normalizedEmail,
            handle = cleanHandle,
            passwordHash = googleAuthHash,
            isLoggedIn = true,
            isMasterAdmin = false
        )
        return Result.success(false)
    }

    suspend fun loginWithCredentials(emailOrHandle: String, password: String): Result<Boolean> {
        val state = prefs.gateState.first()
        val identifier = emailOrHandle.trim().lowercase()
        if (identifier.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter both your email or handle and password."))
        }

        // Super Admin Master Login (domdaddye@gmail.com)
        if (isMasterAdminEmail(identifier)) {
            if (password.length < 6) {
                return Result.failure(IllegalArgumentException("Master password must be at least 6 characters."))
            }
            prefs.setMasterAdminSession(true)
            return Result.success(true)
        }

        if (!state.accountCreated || state.registeredEmail.isBlank()) {
            return Result.failure(IllegalStateException("No account found yet. Tap Sign Up to create yours."))
        }
        val normalizedHandle = if (identifier.startsWith("@")) identifier else "@$identifier"
        val matchesUser = identifier == state.registeredEmail || normalizedHandle == state.registeredHandle
        if (!matchesUser) {
            return Result.failure(IllegalArgumentException("We couldn't find an account for '$emailOrHandle'."))
        }

        if (state.localAccountStatus != MemberAccountStatus.ACTIVE.name) {
            return Result.failure(
                SecurityException("This account has been ${state.localAccountStatus.lowercase()} by Master.")
            )
        }

        val candidateHash = crypto.sha256Hex("${state.registeredEmail}:$password")
        if (candidateHash != state.registeredPasswordHash) {
            return Result.failure(IllegalArgumentException("Incorrect password. Tap Forgot Password to reset it."))
        }

        prefs.setLoggedIn(true, isMasterAdmin = false)
        return Result.success(false)
    }

    // --- Master Super Admin Management Methods ---

    suspend fun adminApproveKyc(memberId: String) {
        db.managedMemberDao().updateKycStatus(memberId, KycReviewStatus.APPROVED.name)
        val member = db.managedMemberDao().getById(memberId)
        if (member?.isLocalUser == true) {
            prefs.setLocalKycStatus(KycReviewStatus.APPROVED)
            val profile = db.userProfileDao().observeProfile().first()
            if (profile != null) {
                db.userProfileDao().upsertProfile(profile.copy(ageVerified18Plus = true, humanVerified = true))
            }
        }
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Master Approved 18+ KYC",
                body = "${member?.displayName ?: "Member"}'s 18+ identity verification has been approved by Master.",
                category = "SECURITY"
            )
        )
    }

    suspend fun adminRejectKyc(memberId: String, reason: String) {
        db.managedMemberDao().updateKycStatus(memberId, KycReviewStatus.REJECTED.name)
        val member = db.managedMemberDao().getById(memberId)
        if (member?.isLocalUser == true) {
            prefs.setLocalKycStatus(KycReviewStatus.REJECTED)
            val profile = db.userProfileDao().observeProfile().first()
            if (profile != null) {
                db.userProfileDao().upsertProfile(profile.copy(ageVerified18Plus = false, humanVerified = false))
            }
        }
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "KYC Needs Attention",
                body = "Master asked ${member?.displayName ?: "member"} to resubmit ID: ${reason.ifBlank { "Please upload a clearer photo." }}",
                category = "SECURITY"
            )
        )
    }

    suspend fun adminSetMemberStatus(memberId: String, status: MemberAccountStatus) {
        db.managedMemberDao().updateAccountStatus(memberId, status.name)
        val member = db.managedMemberDao().getById(memberId)
        if (member?.isLocalUser == true) {
            prefs.setLocalAccountStatus(status)
        }
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Account Status Updated: ${status.label}",
                body = "${member?.displayName ?: "Member"} is now marked as ${status.label} by Master.",
                category = "SECURITY"
            )
        )
    }

    suspend fun adminAdjustMemberPoints(memberId: String, delta: Int, note: String) {
        val member = db.managedMemberDao().getById(memberId) ?: return
        val updated = (member.devotionPoints + delta).coerceAtLeast(0)
        db.managedMemberDao().updateDevotionPoints(memberId, updated)
        if (member.isLocalUser) {
            prefs.adjustDevotionPoints(delta)
        }
        val sign = if (delta >= 0) "+$delta" else "$delta"
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Master Points Update ($sign pts)",
                body = "${member.displayName}: ${note.ifBlank { "Devotion points updated by Master." }} (Now $updated pts)",
                category = "COMMUNITY"
            )
        )
    }

    suspend fun adminAssignTask(
        memberId: String,
        title: String,
        instructions: String,
        durationSeconds: Int,
        pointsReward: Int
    ): Result<Unit> {
        if (title.isBlank()) return Result.failure(IllegalArgumentException("Enter a task title."))
        val member = db.managedMemberDao().getById(memberId)
        val taskId = "master_task_${System.currentTimeMillis()}"
        db.timedChallengeDao().insert(
            TimedChallengeEntity(
                id = taskId,
                title = title.trim(),
                instructions = instructions.trim().ifBlank { "Assigned directly by Master." },
                durationSeconds = durationSeconds.coerceAtLeast(30),
                pointsReward = pointsReward.coerceAtLeast(10),
                assignedByMaster = true
            )
        )
        db.masterDirectiveDao().insert(
            MasterDirectiveEntity(
                id = "dir_$taskId",
                title = title.trim(),
                guidance = instructions.trim().ifBlank { "Assigned directly by Master." },
                category = "Master Assignment"
            )
        )
        val threadId = member?.threadId ?: MASTER_THREAD_ID
        val enc = crypto.encrypt("New assignment from Master: '${title.trim()}' (${durationSeconds / 60}m, +$pointsReward pts). ${instructions.trim()}")
        db.encryptedMessageDao().insertMessage(
            EncryptedMessageEntity(
                threadId = threadId,
                threadTitle = member?.displayName ?: MASTER_THREAD_TITLE,
                senderHandle = "Master",
                isFromMe = false,
                cipherTextBase64 = enc.cipherTextBase64,
                ivBase64 = enc.ivBase64
            )
        )
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "New Assignment from Master",
                body = "'${title.trim()}' assigned to ${member?.displayName ?: "Submissive"} (+$pointsReward pts).",
                category = "COMMUNITY"
            )
        )
        return Result.success(Unit)
    }

    suspend fun adminApproveTaskProof(challengeId: String) {
        db.timedChallengeDao().approveProof(challengeId)
        val updated = prefs.adjustDevotionPoints(15)
        db.managedMemberDao().getLocalMember()?.let {
            db.managedMemberDao().updateDevotionPoints(it.memberId, updated)
        }
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Proof Approved by Master (+15 Bonus pts)",
                body = "Master loved your proof submission and awarded +15 bonus Devotion Points!",
                category = "COMMUNITY"
            )
        )
    }

    suspend fun adminApproveDirectiveProof(directiveId: String) {
        db.masterDirectiveDao().approveProof(directiveId)
        val updated = prefs.adjustDevotionPoints(15)
        db.managedMemberDao().getLocalMember()?.let {
            db.managedMemberDao().updateDevotionPoints(it.memberId, updated)
        }
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Protocol Proof Approved (+15 Bonus pts)",
                body = "Master approved your protocol proof.",
                category = "COMMUNITY"
            )
        )
    }

    suspend fun adminPickOutfit(mediaId: Long) {
        db.vaultMediaDao().clearMasterOutfitPicks()
        db.vaultMediaDao().setMasterOutfitPick(mediaId)
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Master Picked Tonight's Outfit",
                body = "Open your Sensual Vault -> Outfits to see Master's pick for you tonight.",
                category = "COMMUNITY"
            )
        )
    }

    // --- Standard Account, Verification, Messaging & Play Methods ---

    suspend fun verifyAccountForReset(emailOrHandle: String): Result<String> {
        val state = prefs.gateState.first()
        val identifier = emailOrHandle.trim().lowercase()
        if (!state.accountCreated || state.registeredEmail.isBlank()) {
            return Result.failure(IllegalStateException("No account exists yet. Create one on the Sign Up screen first."))
        }
        val normalizedHandle = if (identifier.startsWith("@")) identifier else "@$identifier"
        val matches = identifier == state.registeredEmail || normalizedHandle == state.registeredHandle
        if (!matches) return Result.failure(IllegalArgumentException("No account matches '$emailOrHandle'."))
        return Result.success(state.registeredEmail)
    }

    suspend fun resetPassword(newPassword: String): Result<Unit> {
        val state = prefs.gateState.first()
        if (state.registeredEmail.isBlank()) return Result.failure(IllegalStateException("No account found."))
        if (newPassword.length < 6) return Result.failure(IllegalArgumentException("New password must be at least 6 characters."))
        val newHash = crypto.sha256Hex("${state.registeredEmail}:$newPassword")
        prefs.updatePasswordHash(newHash)
        return Result.success(Unit)
    }

    suspend fun logoutSession() {
        prefs.setLoggedIn(false, isMasterAdmin = false)
    }

    suspend fun markBiometricEnrolled() {
        val now = System.currentTimeMillis()
        prefs.saveBiometricEnrolled(now)
        prefs.setLoggedIn(true, isMasterAdmin = false)
        val current = db.userProfileDao().observeProfile().first()
        if (current != null) {
            db.userProfileDao().upsertProfile(current.copy(biometricLocked = true))
        }
    }

    suspend fun requireVerifiedAccess(): Result<AppGateState> {
        val state = prefs.gateState.first()
        if (state.isMasterAdmin) return Result.success(state)
        if (state.localAccountStatus != MemberAccountStatus.ACTIVE.name) {
            return Result.failure(SecurityException("Your account is ${state.localAccountStatus.lowercase()} by Master."))
        }
        return if (!state.agreementSigned || !state.accountCreated || !state.isLoggedIn) {
            Result.failure(SecurityException("Please sign the agreement and sign in first."))
        } else {
            Result.success(state)
        }
    }

    suspend fun requireMasterChatReady(): Result<Unit> {
        val state = requireVerifiedAccess().getOrElse { return Result.failure(it) }
        if (state.isMasterAdmin) return Result.success(Unit)
        val profile = db.userProfileDao().observeProfile().first()
        val entries = db.selfFocusDao().observeEntries().first()

        val missing = buildList {
            if (!state.identityVerified) add("Master-approved 18+ identity verification")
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

        return if (missing.isEmpty()) Result.success(Unit)
        else Result.failure(IllegalStateException("Finish ${missing.joinToString(", ")} to start a conversation with Master."))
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
        val pts = prefs.adjustDevotionPoints(5)
        syncLocalMemberPoints(pts)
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
        if (next) syncLocalMemberPoints(prefs.adjustDevotionPoints(10))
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
            syncLocalMemberPoints(prefs.adjustDevotionPoints(15))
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

    suspend fun submitDirectiveProof(directiveId: String, proofUri: String?, proofNote: String): Result<Unit> {
        requireVerifiedAccess().getOrElse { return Result.failure(it) }
        db.masterDirectiveDao().submitProof(directiveId, proofUri, proofNote.trim().ifBlank { "Proof submitted for Master." })
        syncLocalMemberPoints(prefs.adjustDevotionPoints(15))
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Protocol Proof Submitted (+15 pts)",
                body = "Your proof is ready for Master's review.",
                category = "COMMUNITY"
            )
        )
        return Result.success(Unit)
    }

    suspend fun sendEncryptedMessage(
        threadId: String,
        threadTitle: String,
        plainText: String,
        isGroupMessage: Boolean,
        asMaster: Boolean = false
    ): Result<Unit> {
        if (!asMaster) {
            requireMasterChatReady().getOrElse { return Result.failure(it) }
        }
        if (plainText.isBlank()) return Result.failure(IllegalArgumentException("Message cannot be empty"))

        val profile = db.userProfileDao().observeProfile().first()
        val sender = if (asMaster) "Master" else (profile?.handle ?: "@submissive")
        val encrypted = crypto.encrypt(plainText.trim())
        val now = System.currentTimeMillis()

        db.encryptedMessageDao().insertMessage(
            EncryptedMessageEntity(
                threadId = threadId,
                threadTitle = threadTitle,
                senderHandle = sender,
                isFromMe = !asMaster,
                cipherTextBase64 = encrypted.cipherTextBase64,
                ivBase64 = encrypted.ivBase64,
                timestamp = now,
                isGroupMessage = isGroupMessage,
                mediaType = ChatMediaType.TEXT.name
            )
        )
        return Result.success(Unit)
    }

    suspend fun sendVoiceMessage(
        threadId: String,
        threadTitle: String,
        audioPath: String,
        durationSeconds: Int,
        asMaster: Boolean = false
    ): Result<Unit> {
        if (!asMaster) requireMasterChatReady().getOrElse { return Result.failure(it) }
        val profile = db.userProfileDao().observeProfile().first()
        val sender = if (asMaster) "Master" else (profile?.handle ?: "@submissive")
        val label = "Private voice whisper (${durationSeconds.coerceAtLeast(1)}s)"
        val encrypted = crypto.encrypt(label)

        db.encryptedMessageDao().insertMessage(
            EncryptedMessageEntity(
                threadId = threadId,
                threadTitle = threadTitle,
                senderHandle = sender,
                isFromMe = !asMaster,
                cipherTextBase64 = encrypted.cipherTextBase64,
                ivBase64 = encrypted.ivBase64,
                mediaType = ChatMediaType.VOICE.name,
                mediaUri = audioPath,
                audioDurationSec = durationSeconds.coerceAtLeast(1)
            )
        )
        if (!asMaster) syncLocalMemberPoints(prefs.adjustDevotionPoints(10))
        return Result.success(Unit)
    }

    suspend fun sendPhotoMessage(
        threadId: String,
        threadTitle: String,
        photoUri: String,
        caption: String,
        isViewOnce: Boolean,
        includeWatermark: Boolean,
        asMaster: Boolean = false
    ): Result<Unit> {
        if (!asMaster) requireMasterChatReady().getOrElse { return Result.failure(it) }
        val profile = db.userProfileDao().observeProfile().first()
        val sender = if (asMaster) "Master" else (profile?.handle ?: "@submissive")
        val messageText = caption.trim().ifBlank {
            if (isViewOnce) "Tap to reveal disappearing naughty photo" else "Private sensual photo"
        }
        val encrypted = crypto.encrypt(messageText)

        db.encryptedMessageDao().insertMessage(
            EncryptedMessageEntity(
                threadId = threadId,
                threadTitle = threadTitle,
                senderHandle = sender,
                isFromMe = !asMaster,
                cipherTextBase64 = encrypted.cipherTextBase64,
                ivBase64 = encrypted.ivBase64,
                mediaType = ChatMediaType.PHOTO.name,
                mediaUri = photoUri,
                isViewOnce = isViewOnce,
                isViewed = false,
                watermarkText = if (includeWatermark) "Private • $sender" else null
            )
        )
        if (!asMaster) syncLocalMemberPoints(prefs.adjustDevotionPoints(10))
        return Result.success(Unit)
    }

    suspend fun markMessageViewed(messageId: Long) {
        db.encryptedMessageDao().markMessageViewed(messageId)
    }

    // --- Play, Sensual Vault Folders, Custom Dares, Scene Agreement & Safety ---

    suspend fun addVaultMedia(
        title: String,
        caption: String,
        folder: String,
        imageUri: String
    ): Result<Unit> {
        requireVerifiedAccess().getOrElse { return Result.failure(it) }
        val cleanFolder = folder.ifBlank { "Boudoir" }
        db.vaultMediaDao().insert(
            VaultMediaEntity(
                title = title.trim().ifBlank { "Private Sensual Photo" },
                caption = caption.trim().ifBlank { "Blurred by default • Tap to unveil" },
                category = cleanFolder,
                folder = cleanFolder,
                imageUri = imageUri,
                isBlurredByDefault = true
            )
        )
        syncLocalMemberPoints(prefs.adjustDevotionPoints(10))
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

    suspend fun addCustomPlayItem(
        itemType: String,
        title: String,
        instructions: String,
        linkedKinkName: String,
        pointsReward: Int,
        createdByMaster: Boolean
    ): Result<Unit> {
        if (title.isBlank()) return Result.failure(IllegalArgumentException("Enter a title first."))
        db.customPlayItemDao().insert(
            CustomPlayItemEntity(
                itemType = itemType,
                title = title.trim(),
                instructions = instructions.trim().ifBlank { title.trim() },
                linkedKinkName = linkedKinkName.trim().ifBlank { "Custom" },
                pointsReward = pointsReward.coerceIn(5, 100),
                createdByMaster = createdByMaster
            )
        )
        return Result.success(Unit)
    }

    suspend fun deleteCustomPlayItem(id: Long) {
        db.customPlayItemDao().deleteById(id)
    }

    suspend fun completeDareWheel(dareTitle: String, pointsReward: Int): Int {
        val total = prefs.adjustDevotionPoints(pointsReward)
        syncLocalMemberPoints(total)
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Dare Completed (+$pointsReward pts)",
                body = "You completed '$dareTitle'. Total Devotion Points: $total.",
                category = "COMMUNITY"
            )
        )
        return total
    }

    suspend fun completeTimedChallenge(
        challenge: TimedChallengeEntity,
        proofUri: String?,
        proofNote: String?
    ): Int {
        db.timedChallengeDao().markCompleted(
            id = challenge.id,
            completed = true,
            completedAt = System.currentTimeMillis(),
            proofUri = proofUri,
            proofNote = proofNote?.trim()
        )
        val total = prefs.adjustDevotionPoints(challenge.pointsReward)
        syncLocalMemberPoints(total)
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Timed Tease Complete (+${challenge.pointsReward} pts)",
                body = if (!proofUri.isNullOrBlank() || !proofNote.isNullOrBlank()) {
                    "Finished '${challenge.title}' with proof sent to Master."
                } else {
                    "You finished '${challenge.title}' without breaking focus."
                },
                category = "COMMUNITY"
            )
        )
        return total
    }

    suspend fun redeemDevotionReward(reward: DevotionRewardEntity): Result<Int> {
        val state = prefs.gateState.first()
        if (reward.isUnlocked) return Result.failure(IllegalStateException("You already unlocked '${reward.title}'."))
        if (state.devotionPoints < reward.pointsCost) {
            return Result.failure(IllegalStateException("You need ${reward.pointsCost - state.devotionPoints} more Devotion Points."))
        }
        val remaining = prefs.adjustDevotionPoints(-reward.pointsCost)
        syncLocalMemberPoints(remaining)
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
        db.managedMemberDao().updateLocalMood(mood)
        val pts = prefs.gateState.first().devotionPoints
        val dayLabel = SimpleDateFormat("EEE", Locale.getDefault()).format(Date())
        db.moodLogDao().insert(MoodLogEntity(mood = mood, devotionPointsSnapshot = pts, dayLabel = dayLabel))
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
        db.managedMemberDao().updateLocalBrat(level)
    }

    suspend fun recordBratConsequenceDrawn(title: String) {
        syncLocalMemberPoints(prefs.adjustDevotionPoints(5))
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
        db.managedMemberDao().updateLocalSafeword(level.name)
        val now = System.currentTimeMillis()
        if (level == SafewordLevel.RED) {
            // Schedule 24-hour sub-drop care check-in automatically
            prefs.scheduleSubDropReminder(now + 24 * 60 * 60 * 1000L, "Gentle 24-hour sub-drop care check-in after Red safeword.")
        }
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Safeword Set: ${level.label}",
                body = level.summary,
                category = "SECURITY",
                timestamp = now
            )
        )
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
                    timestamp = now
                )
            )
            if (level == SafewordLevel.RED) {
                val reply = crypto.encrypt("Everything stops right now. You are safe, cared for, and I am right here with you. A 24-hour sub-drop care reminder has also been scheduled for you.")
                db.encryptedMessageDao().insertMessage(
                    EncryptedMessageEntity(
                        threadId = MASTER_THREAD_ID,
                        threadTitle = MASTER_THREAD_TITLE,
                        senderHandle = "Master",
                        isFromMe = false,
                        cipherTextBase64 = reply.cipherTextBase64,
                        ivBase64 = reply.ivBase64,
                        timestamp = now + 500L
                    )
                )
            }
        }
    }

    suspend fun signalNeedAftercare() {
        prefs.setCurrentMood("Need Aftercare")
        db.managedMemberDao().updateLocalMood("Need Aftercare")
        val now = System.currentTimeMillis()
        prefs.scheduleSubDropReminder(now + 24 * 60 * 60 * 1000L, "24-hour aftercare & emotional check-in scheduled.")
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Aftercare Alert Sent to Master",
                body = "Master has been notified and a 24-hour sub-drop care check-in was scheduled.",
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
                timestamp = now
            )
        )
    }

    suspend fun signSceneAgreement(customNotes: String, shareToMaster: Boolean) {
        val now = System.currentTimeMillis()
        prefs.signSceneAgreement(customNotes, now)
        val yesList = db.kinkChecklistDao().observeChecklist().first()
            .filter { it.status == KinkConsentStatus.YES.name }.joinToString { it.name }
        val hardList = db.kinkChecklistDao().observeChecklist().first()
            .filter { it.status == KinkConsentStatus.HARD_LIMIT.name }.joinToString { it.name }
        syncLocalMemberPoints(prefs.adjustDevotionPoints(10))
        if (shareToMaster) {
            val profile = db.userProfileDao().observeProfile().first()
            val summary = "[SCENE AGREEMENT SIGNED] Yes: ${yesList.ifBlank { "Standard" }} | Hard Limits: ${hardList.ifBlank { "None listed" }} | Notes: ${customNotes.ifBlank { "Ready & consenting" }}"
            val enc = crypto.encrypt(summary)
            db.encryptedMessageDao().insertMessage(
                EncryptedMessageEntity(
                    threadId = MASTER_THREAD_ID,
                    threadTitle = MASTER_THREAD_TITLE,
                    senderHandle = profile?.handle ?: "@submissive",
                    isFromMe = true,
                    cipherTextBase64 = enc.cipherTextBase64,
                    ivBase64 = enc.ivBase64,
                    timestamp = now
                )
            )
        }
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Pre-Scene Agreement Confirmed (+10 pts)",
                body = "Your limits, safeword, and aftercare plan are confirmed for your next scene.",
                category = "SECURITY",
                timestamp = now
            )
        )
    }

    suspend fun completeSubDropCheckIn(feelingNote: String) {
        prefs.clearSubDropReminder(feelingNote)
        syncLocalMemberPoints(prefs.adjustDevotionPoints(10))
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Sub-Drop Care Check-In Complete (+10 pts)",
                body = "Thank you for checking in on your well-being: ${feelingNote.ifBlank { "Feeling grounded" }}",
                category = "COMMUNITY"
            )
        )
    }

    suspend fun startSafetyTimer(durationMinutes: Int, trustedContact: String, locationNote: String) {
        val endAt = System.currentTimeMillis() + durationMinutes.coerceAtLeast(1) * 60_000L
        prefs.startSafetyTimer(endAt, trustedContact, locationNote)
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Meet-Up Safety Timer Active (${durationMinutes}m)",
                body = "Trusted contact: ${trustedContact.ifBlank { "Saved contact" }} • Check in when safe.",
                category = "SECURITY"
            )
        )
    }

    suspend fun confirmSafetyTimerSafe() {
        prefs.clearSafetyTimer()
        db.notificationDao().insertNotification(
            AppNotificationEntity(
                title = "Safe Check-In Confirmed",
                body = "Your meet-up safety timer has been safely cleared.",
                category = "SECURITY"
            )
        )
    }

    suspend fun addRitualEvent(title: String, dayLabel: String, timeLabel: String, category: String): Result<Unit> {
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
        if (next) syncLocalMemberPoints(prefs.adjustDevotionPoints(10))
    }

    suspend fun deleteRitualEvent(id: Long) {
        db.ritualEventDao().deleteById(id)
    }

    suspend fun updateDiscreetMode(enabled: Boolean, coverTitle: String?) {
        prefs.updateDiscreetMode(enabled, coverTitle)
    }

    suspend fun setLauncherDisguised(disguised: Boolean) {
        prefs.setLauncherDisguised(disguised)
    }

    suspend fun setShakeToHideEnabled(enabled: Boolean) {
        prefs.setShakeToHideEnabled(enabled)
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        prefs.setHapticsEnabled(enabled)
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
        prefs.setPrivacyPin(crypto.sha256Hex("happy_place_pin:$clean"))
        return Result.success(Unit)
    }

    suspend fun verifyPrivacyPin(enteredPin: String): Boolean {
        val state = prefs.gateState.first()
        if (!state.pinEnabled || state.pinHash.isBlank()) return true
        return crypto.sha256Hex("happy_place_pin:${enteredPin.trim()}") == state.pinHash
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
        db.managedMemberDao().getLocalMember()?.let {
            db.managedMemberDao().upsert(
                it.copy(
                    handle = cleanHandle,
                    displayName = cleanName,
                    city = city.trim(),
                    roleFocus = roleFocus.trim()
                )
            )
        }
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

    private suspend fun syncLocalMemberPoints(points: Int) {
        db.managedMemberDao().getLocalMember()?.let {
            db.managedMemberDao().updateDevotionPoints(it.memberId, points)
        }
    }

    companion object {
        const val MASTER_ADMIN_EMAIL = "domdaddye@gmail.com"
        const val LOCAL_MEMBER_ID = "local_member"
        const val MASTER_THREAD_ID = "dm_master_dom"
        const val MASTER_THREAD_TITLE = "Master"
    }
}
