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
