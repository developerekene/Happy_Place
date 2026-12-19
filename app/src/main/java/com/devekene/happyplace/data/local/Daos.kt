package com.devekene.happyplace.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile LIMIT 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("UPDATE user_profile SET visibilityMode = :visibilityMode WHERE uid = 'local_member'")
    suspend fun updateVisibility(visibilityMode: String)

    @Query("UPDATE user_profile SET handle = :handle, displayName = :displayName, bio = :bio, interestsCsv = :interestsCsv, boundariesNote = :boundariesNote, city = :city, roleFocus = :roleFocus, visibilityMode = :visibilityMode, biometricLocked = :biometricLocked WHERE uid = 'local_member'")
    suspend fun updateFullProfile(
        handle: String,
        displayName: String,
        bio: String,
        interestsCsv: String,
        boundariesNote: String,
        city: String,
        roleFocus: String,
        visibilityMode: String,
        biometricLocked: Boolean
    )
}

@Dao
interface SelfFocusDao {
    @Query("SELECT * FROM self_focus_entries ORDER BY isCompleted ASC, createdAt DESC")
    fun observeEntries(): Flow<List<SelfFocusEntryEntity>>

    @Query("SELECT COUNT(*) FROM self_focus_entries")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<SelfFocusEntryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: SelfFocusEntryEntity)

    @Query("UPDATE self_focus_entries SET isCompleted = :completed WHERE id = :id")
    suspend fun setCompleted(id: Long, completed: Boolean)

    @Query("DELETE FROM self_focus_entries WHERE id = :id")
    suspend fun deleteEntry(id: Long)
}

@Dao
interface AnonymousSubProgressDao {
    @Query("SELECT * FROM anonymous_sub_progress ORDER BY completionPercent DESC")
    fun observeProgress(): Flow<List<AnonymousSubProgressEntity>>

    @Query("SELECT COUNT(*) FROM anonymous_sub_progress")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<AnonymousSubProgressEntity>)
}

@Dao
interface MasterDirectiveDao {
    @Query("SELECT * FROM master_directives ORDER BY isCompleted ASC")
    fun observeDirectives(): Flow<List<MasterDirectiveEntity>>

    @Query("SELECT COUNT(*) FROM master_directives")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(directives: List<MasterDirectiveEntity>)

    @Query("UPDATE master_directives SET isCompleted = :completed, isAcknowledged = 1 WHERE id = :id")
    suspend fun setCompleted(id: String, completed: Boolean)
}

@Dao
interface EncryptedMessageDao {
    @Query("SELECT * FROM encrypted_messages ORDER BY timestamp DESC")
    fun observeAllMessages(): Flow<List<EncryptedMessageEntity>>

    @Query("SELECT * FROM encrypted_messages WHERE threadId = :threadId ORDER BY timestamp ASC")
    fun observeThread(threadId: String): Flow<List<EncryptedMessageEntity>>

    @Query("SELECT COUNT(*) FROM encrypted_messages")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: EncryptedMessageEntity)

    @Query("UPDATE encrypted_messages SET isViewed = 1 WHERE id = :id")
    suspend fun markMessageViewed(id: Long)
}

@Dao
interface MemoryTagDao {
    @Query("SELECT * FROM memory_tags ORDER BY createdAt DESC")
    fun observeMemories(): Flow<List<MemoryTagEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemory(memory: MemoryTagEntity)

    @Query("DELETE FROM memory_tags WHERE id = :id")
    suspend fun deleteMemory(id: Long)
}

@Dao
interface AppNotificationDao {
    @Query("SELECT * FROM app_notifications ORDER BY timestamp DESC")
    fun observeNotifications(): Flow<List<AppNotificationEntity>>

    @Query("SELECT COUNT(*) FROM app_notifications")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: AppNotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notifications: List<AppNotificationEntity>)

    @Query("UPDATE app_notifications SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: Long)

    @Query("UPDATE app_notifications SET isRead = 1")
    suspend fun markAllRead()
}

@Dao
interface VaultMediaDao {
    @Query("SELECT * FROM vault_media ORDER BY createdAt DESC")
    fun observeVaultMedia(): Flow<List<VaultMediaEntity>>

    @Query("SELECT COUNT(*) FROM vault_media")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<VaultMediaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: VaultMediaEntity)

    @Query("DELETE FROM vault_media WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface KinkChecklistDao {
    @Query("SELECT * FROM kink_checklist ORDER BY category ASC, name ASC")
    fun observeChecklist(): Flow<List<KinkChecklistEntity>>

    @Query("SELECT COUNT(*) FROM kink_checklist")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<KinkChecklistEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: KinkChecklistEntity)

    @Query("UPDATE kink_checklist SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)
}

@Dao
interface TimedChallengeDao {
    @Query("SELECT * FROM timed_challenges ORDER BY isCompleted ASC, durationSeconds ASC")
    fun observeChallenges(): Flow<List<TimedChallengeEntity>>

    @Query("SELECT COUNT(*) FROM timed_challenges")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<TimedChallengeEntity>)

    @Query("UPDATE timed_challenges SET isCompleted = :completed, completedAt = :completedAt WHERE id = :id")
    suspend fun markCompleted(id: String, completed: Boolean, completedAt: Long)
}

@Dao
interface DevotionRewardDao {
    @Query("SELECT * FROM devotion_rewards ORDER BY pointsCost ASC")
    fun observeRewards(): Flow<List<DevotionRewardEntity>>

    @Query("SELECT COUNT(*) FROM devotion_rewards")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<DevotionRewardEntity>)

    @Query("UPDATE devotion_rewards SET isUnlocked = 1, redeemedAt = :redeemedAt WHERE id = :id")
    suspend fun unlockReward(id: String, redeemedAt: Long)
}

@Dao
interface RitualEventDao {
    @Query("SELECT * FROM ritual_events ORDER BY isCompleted ASC, createdAt DESC")
    fun observeRituals(): Flow<List<RitualEventEntity>>

    @Query("SELECT COUNT(*) FROM ritual_events")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<RitualEventEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: RitualEventEntity)

    @Query("UPDATE ritual_events SET isCompleted = :completed WHERE id = :id")
    suspend fun setCompleted(id: Long, completed: Boolean)

    @Query("DELETE FROM ritual_events WHERE id = :id")
    suspend fun deleteById(id: Long)
}
