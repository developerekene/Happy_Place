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
    val focusLevel: String = "Exploring", // Curious, Exploring, Deepening, Committed
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "anonymous_sub_progress")
data class AnonymousSubProgressEntity(
    @PrimaryKey val id: String,
    val anonymousCode: String, // e.g., "Submissive #04" — never real name or profile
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
    val isGroupMessage: Boolean = false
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
