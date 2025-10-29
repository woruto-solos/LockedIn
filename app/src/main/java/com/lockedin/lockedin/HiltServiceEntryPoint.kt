package com.lockedin.lockedin

import com.lockedin.lockedin.domain.repository.LockedAppRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface HiltServiceEntryPoint {
    fun getLockedAppRepository(): LockedAppRepository
}