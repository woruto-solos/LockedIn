package com.lockedin.lockedin.data.repository

import com.lockedin.lockedin.data.local.dao.LockedAppDao
import com.lockedin.lockedin.data.local.entities.LockedAppEntity
import com.lockedin.lockedin.data.local.entities.toDomain
import com.lockedin.lockedin.data.local.entities.toEntity
import com.lockedin.lockedin.domain.model.LockedApp
import com.lockedin.lockedin.domain.repository.LockedAppRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class LockedAppRepositoryImpl @Inject constructor(
    private val lockedAppDao: LockedAppDao
) : LockedAppRepository {
    override fun getAllLockedApps(): Flow<List<LockedApp>> {
        return lockedAppDao.getAllLockedApps().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getLockedApps(): Flow<List<LockedApp>> {
        return lockedAppDao.getLockedApps().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getLockedAppByPackageName(packageName: String): LockedApp? {
        return lockedAppDao.getLockedAppByPackageName(packageName)?.toDomain()
    }

    override suspend fun insertLockedApp(lockedApp: LockedApp) {
        lockedAppDao.insertLockedApp(lockedApp.toEntity())
    }

    override suspend fun insertLockedApps(lockedApps: List<LockedApp>) {
        lockedAppDao.insertLockedApps(lockedApps.map { it.toEntity() })
    }

    override suspend fun updateLockedApp(lockedApp: LockedApp) {
        lockedAppDao.updateLockedApp(lockedApp.toEntity())
    }

    override suspend fun deleteLockedApp(lockedApp: LockedApp) {
        lockedAppDao.deleteLockedApp(lockedApp.toEntity())
    }

    override suspend fun deleteLockedAppByPackageName(packageName: String) {
        lockedAppDao.deleteLockedAppByPackageName(packageName)
    }

    override suspend fun deleteAllLockedApps() {
        lockedAppDao.deleteAllLockedApps()
    }
}