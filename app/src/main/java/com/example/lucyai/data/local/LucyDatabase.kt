package com.example.lucyai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        JournalEntity::class,
        ReferenceEntity::class,
        JournalUpdateEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class LucyDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun journalDao(): JournalDao
    abstract fun referenceDao(): ReferenceDao
    abstract fun journalUpdateDao(): JournalUpdateDao

    companion object {
        @Volatile
        private var INSTANCE: LucyDatabase? = null

        fun getDatabase(context: Context): LucyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LucyDatabase::class.java,
                    "lucy_ai_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
