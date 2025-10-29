package com.lockedin.lockedin.domain.repository

import com.lockedin.lockedin.domain.model.LockedApp
import kotlinx.coroutines.flow.Flow

interface LockedAppRepository {
    fun getAllLockedApps(): Flow<List<LockedApp>>
    fun getLockedApps(): Flow<List<LockedApp>>
    suspend fun getLockedAppByPackageName(packageName: String): LockedApp?
    suspend fun insertLockedApp(lockedApp: LockedApp)
    suspend fun insertLockedApps(lockedApps: List<LockedApp>)
    suspend fun updateLockedApp(lockedApp: LockedApp)
    suspend fun deleteLockedApp(lockedApp: LockedApp)
    suspend fun deleteLockedAppByPackageName(packageName: String)
    suspend fun deleteAllLockedApps()
}