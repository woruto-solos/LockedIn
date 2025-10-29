package com.lockedin.lockedin.di

import com.lockedin.lockedin.data.local.dao.QuestionDao
import com.lockedin.lockedin.data.local.dao.LockedAppDao
import com.lockedin.lockedin.data.repository.QuestionRepositoryImpl
import com.lockedin.lockedin.data.repository.LockedAppRepositoryImpl
import com.lockedin.lockedin.domain.repository.QuestionRepository
import com.lockedin.lockedin.domain.repository.LockedAppRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideQuestionRepository(
        questionDao: QuestionDao
    ): QuestionRepository {
        return QuestionRepositoryImpl(questionDao)
    }

    @Provides
    @Singleton
    fun provideLockedAppRepository(
        lockedAppDao: LockedAppDao
    ): LockedAppRepository {
        return LockedAppRepositoryImpl(lockedAppDao)
    }
}