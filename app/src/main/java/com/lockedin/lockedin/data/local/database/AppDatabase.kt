package com.lockedin.lockedin.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.lockedin.lockedin.data.local.dao.QuestionDao
import com.lockedin.lockedin.data.local.dao.LockedAppDao
import com.lockedin.lockedin.data.local.entities.QuestionEntity
import com.lockedin.lockedin.data.local.entities.LockedAppEntity
import com.lockedin.lockedin.data.local.converters.Converters

@Database(
    entities = [QuestionEntity::class, LockedAppEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun questionDao(): QuestionDao
    abstract fun lockedAppDao(): LockedAppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lockedin_database"
                )
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}