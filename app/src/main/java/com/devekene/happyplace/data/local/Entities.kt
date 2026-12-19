package com.devekene.happyplace.data.local

enum class ProfileVisibility(val label: String, val description: String) {
    PRIVATE("Master Only", "Only you and your Master can see your details and progress."),
    VERIFIED_CIRCLE("Share Anonymous Progress", "Your profile stays private. Only your progress score is shared anonymously."),
    LOCAL_DISCOVERY("Share Anonymous Streaks", "Your profile stays private. Only your streak count is shared anonymously.")
}

enum class SelfFocusCategory(val label: String) {
    KINK("Kinks"),
    PROTOCOL("Protocols"),
    FANTASY("Sexual Fantasies"),
    WANT("Wants & Desires"),
    DEVELOPMENT("Growth")
}

enum class KinkConsentStatus(val label: String) {
    YES("Yes"),
    MAYBE("Maybe"),
    HARD_LIMIT("Hard Limit")
}

enum class ChatMediaType {
    TEXT,
    VOICE,
    PHOTO
}

enum class SafewordLevel(val label: String, val summary: String) {
    GREEN("Green", "Feeling great, safe, and ready to play"),
    YELLOW("Yellow", "Slow down, check in, or ease intensity"),
    RED("Red", "Stop everything immediately & begin aftercare")
}

enum class KycReviewStatus(val label: String) {
    PENDING("Pending Review"),
    APPROVED("Approved"),
    REJECTED("Rejected")
}

enum class MemberAccountStatus(val label: String) {
    ACTIVE("Active"),
    SUSPENDED("Suspended"),
    BLOCKED("Blocked")
}

enum class ObedienceRank(val title: String, val minPoints: Int, val nextPoints: Int) {
    INITIATE("Initiate", 0, 75),
    DEVOTED("Devoted", 75, 150),
    TRUSTED("Trusted", 150, 250),
    COLLARED("Collared", 250, 400);

    companion object {
        fun fromPoints(points: Int): ObedienceRank = when {
            points >= COLLARED.minPoints -> COLLARED
            points >= TRUSTED.minPoints -> TRUSTED
            points >= DEVOTED.minPoints -> DEVOTED
            else -> INITIATE
        }
    }
}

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

data class UserProfileEntity(
    val uid: String,
    val handle: String,
    val displayName: String,
    val email: String,
    val city: String,
    val roleFocus: String,
    val bio: String,
    val interestsCsv: String,
    val boundariesNote: String,
    val visibilityMode: String = ProfileVisibility.PRIVATE.name,
    val ageVerified18Plus: Boolean = false,
    val humanVerified: Boolean = false,
    val biometricLocked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class ManagedMemberEntity(
    val memberId: String,
    val email: String,
    val handle: String,
    val displayName: String,
    val city: String,
    val roleFocus: String,
    val kycStatus: String = "NONE",
    val kycFullName: String = "",
    val kycIdType: String = "",
    val kycPhotoUri: String = "",
    val accountStatus: String = MemberAccountStatus.ACTIVE.name,
    val currentMood: String = "Not set",
    val safewordLevel: String = SafewordLevel.GREEN.name,
    val devotionPoints: Int = 0,
    val obedienceStreakDays: Int = 0,
    val bratLevel: Int = 0,
    val threadId: String,
    val lastActiveLabel: String = "",
    val isLocalUser: Boolean = false
)

data class SelfFocusEntryEntity(
    val id: Long = 0,
    val category: String,
    val title: String,
    val reflectionNote: String,
    val focusLevel: String = "Exploring",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class AnonymousSubProgressEntity(
    val id: String,
    val anonymousCode: String,
    val milestoneTitle: String,
    val focusArea: String,
    val streakDays: Int,
    val completionPercent: Int,
    val updatedLabel: String
)

data class MasterDirectiveEntity(
    val id: String,
    val title: String,
    val guidance: String,
    val category: String,
    val isAcknowledged: Boolean = false,
    val isCompleted: Boolean = false,
    val proofUri: String? = null,
    val proofNote: String? = null,
    val proofApprovedByMaster: Boolean = false
)

data class MemoryTagEntity(
    val id: Long = 0,
    val title: String,
    val note: String,
    val placeLabel: String,
    val latitude: Double?,
    val longitude: Double?,
    val moodTag: String,
    val privacyLevel: String,
    val photoUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

data class AppNotificationEntity(
    val id: Long = 0,
    val title: String,
    val body: String,
    val category: String,
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

data class VaultMediaEntity(
    val id: Long = 0,
    val title: String,
    val caption: String,
    val category: String,
    val folder: String = "Boudoir",
    val imageUri: String? = null,
    val bundledResName: String? = null,
    val isBlurredByDefault: Boolean = true,
    val isMasterOutfitPick: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class KinkChecklistEntity(
    val id: Long = 0,
    val name: String,
    val category: String,
    val status: String = KinkConsentStatus.MAYBE.name
)

data class TimedChallengeEntity(
    val id: String,
    val title: String,
    val instructions: String,
    val durationSeconds: Int,
    val pointsReward: Int,
    val isCompleted: Boolean = false,
    val completedAt: Long = 0L,
    val proofUri: String? = null,
    val proofNote: String? = null,
    val proofApprovedByMaster: Boolean = false,
    val assignedByMaster: Boolean = false
)

data class DevotionRewardEntity(
    val id: String,
    val title: String,
    val description: String,
    val pointsCost: Int,
    val isUnlocked: Boolean = false,
    val redeemedAt: Long = 0L
)

data class RitualEventEntity(
    val id: Long = 0,
    val title: String,
    val dayLabel: String,
    val timeLabel: String,
    val category: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class CustomPlayItemEntity(
    val id: Long = 0,
    val itemType: String, // "DARE" or "CONSEQUENCE"
    val title: String,
    val instructions: String,
    val linkedKinkName: String = "Custom",
    val pointsReward: Int = 20,
    val createdByMaster: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class MoodLogEntity(
    val id: Long = 0,
    val mood: String,
    val devotionPointsSnapshot: Int,
    val dayLabel: String,
    val timestamp: Long = System.currentTimeMillis()
)
