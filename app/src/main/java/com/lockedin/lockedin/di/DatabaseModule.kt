package com.lockedin.lockedin.di

import android.content.Context
import androidx.room.Room
import com.lockedin.lockedin.data.local.dao.QuestionDao
import com.lockedin.lockedin.data.local.dao.LockedAppDao
import com.lockedin.lockedin.data.local.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "lockedin_database"
        )
        .build()
    }

    @Provides
    fun provideQuestionDao(database: AppDatabase): QuestionDao {
        return database.questionDao()
    }

    @Provides
    fun provideLockedAppDao(database: AppDatabase): LockedAppDao {
        return database.lockedAppDao()
    }
}