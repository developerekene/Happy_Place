package com.devekene.happyplace.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        ManagedMemberEntity::class,
        SelfFocusEntryEntity::class,
        AnonymousSubProgressEntity::class,
        MasterDirectiveEntity::class,
        EncryptedMessageEntity::class,
        MemoryTagEntity::class,
        AppNotificationEntity::class,
        VaultMediaEntity::class,
        KinkChecklistEntity::class,
        TimedChallengeEntity::class,
        DevotionRewardEntity::class,
        RitualEventEntity::class,
        CustomPlayItemEntity::class,
        MoodLogEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class HappyPlaceDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun managedMemberDao(): ManagedMemberDao
    abstract fun selfFocusDao(): SelfFocusDao
    abstract fun anonymousSubProgressDao(): AnonymousSubProgressDao
    abstract fun masterDirectiveDao(): MasterDirectiveDao
    abstract fun encryptedMessageDao(): EncryptedMessageDao
    abstract fun memoryTagDao(): MemoryTagDao
    abstract fun notificationDao(): AppNotificationDao
    abstract fun vaultMediaDao(): VaultMediaDao
    abstract fun kinkChecklistDao(): KinkChecklistDao
    abstract fun timedChallengeDao(): TimedChallengeDao
    abstract fun devotionRewardDao(): DevotionRewardDao
    abstract fun ritualEventDao(): RitualEventDao
    abstract fun customPlayItemDao(): CustomPlayItemDao
    abstract fun moodLogDao(): MoodLogDao

    companion object {
        @Volatile
        private var INSTANCE: HappyPlaceDatabase? = null

        fun getInstance(context: Context): HappyPlaceDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HappyPlaceDatabase::class.java,
                    "happy_place_vault.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
