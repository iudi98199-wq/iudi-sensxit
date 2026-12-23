package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProfileEntity::class,
        ChatSessionEntity::class,
        ChatMessageEntity::class,
        AchievementEntity::class,
        NotificationEntity::class,
        TrainingRecordEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SensixDatabase : RoomDatabase() {
    abstract fun sensixDao(): SensixDao

    companion object {
        @Volatile
        private var INSTANCE: SensixDatabase? = null

        fun getInstance(context: Context): SensixDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SensixDatabase::class.java,
                    "iudi_sensix_ultra.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
