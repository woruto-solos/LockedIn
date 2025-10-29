package com.lockedin.lockedin.data.local.dao

import androidx.room.*
import com.lockedin.lockedin.data.local.entities.LockedAppEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LockedAppDao {
    @Query("SELECT * FROM locked_apps")
    fun getAllLockedApps(): Flow<List<LockedAppEntity>>

    @Query("SELECT * FROM locked_apps WHERE packageName = :packageName")
    suspend fun getLockedAppByPackageName(packageName: String): LockedAppEntity?

    @Query("SELECT * FROM locked_apps WHERE isLocked = 1")
    fun getLockedApps(): Flow<List<LockedAppEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLockedApp(lockedApp: LockedAppEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLockedApps(lockedApps: List<LockedAppEntity>)

    @Update
    suspend fun updateLockedApp(lockedApp: LockedAppEntity)

    @Delete
    suspend fun deleteLockedApp(lockedApp: LockedAppEntity)

    @Query("DELETE FROM locked_apps WHERE packageName = :packageName")
    suspend fun deleteLockedAppByPackageName(packageName: String)

    @Query("DELETE FROM locked_apps")
    suspend fun deleteAllLockedApps()
}