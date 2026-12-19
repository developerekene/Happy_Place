package com.devekene.happyplace.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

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

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val uid: String = "local_member",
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

@Entity(tableName = "self_focus_entries")
data class SelfFocusEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String, // SelfFocusCategory.name
    val title: String,
    val reflectionNote: String,
    val focusLevel: String = "Exploring",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "anonymous_sub_progress")
data class AnonymousSubProgressEntity(
    @PrimaryKey val id: String,
    val anonymousCode: String,
    val milestoneTitle: String,
    val focusArea: String,
    val streakDays: Int,
    val completionPercent: Int,
    val updatedLabel: String
)

@Entity(tableName = "master_directives")
data class MasterDirectiveEntity(
    @PrimaryKey val id: String,
    val title: String,
    val guidance: String,
    val category: String,
    val isAcknowledged: Boolean = false,
    val isCompleted: Boolean = false
)

@Entity(tableName = "encrypted_messages")
data class EncryptedMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val threadId: String,
    val threadTitle: String,
    val senderHandle: String,
    val isFromMe: Boolean,
    val cipherTextBase64: String,
    val ivBase64: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isGroupMessage: Boolean = false,
    val mediaType: String = ChatMediaType.TEXT.name,
    val mediaUri: String? = null,
    val isViewOnce: Boolean = false,
    val isViewed: Boolean = false,
    val watermarkText: String? = null,
    val audioDurationSec: Int = 0
)

@Entity(tableName = "memory_tags")
data class MemoryTagEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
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

@Entity(tableName = "app_notifications")
data class AppNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val category: String,
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "vault_media")
data class VaultMediaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val caption: String,
    val category: String,
    val imageUri: String? = null,
    val bundledResName: String? = null,
    val isBlurredByDefault: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "kink_checklist")
data class KinkChecklistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val status: String = KinkConsentStatus.MAYBE.name
)

@Entity(tableName = "timed_challenges")
data class TimedChallengeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val instructions: String,
    val durationSeconds: Int,
    val pointsReward: Int,
    val isCompleted: Boolean = false,
    val completedAt: Long = 0L
)

@Entity(tableName = "devotion_rewards")
data class DevotionRewardEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val pointsCost: Int,
    val isUnlocked: Boolean = false,
    val redeemedAt: Long = 0L
)

@Entity(tableName = "ritual_events")
data class RitualEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dayLabel: String,
    val timeLabel: String,
    val category: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
