package com.lockedin.lockedin

import android.app.Application
import com.lockedin.lockedin.data.local.database.AppDatabase
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class LockedInApplication : Application() {
    
    companion object {
        private var instance: LockedInApplication? = null
        
        fun getInstance(): LockedInApplication? {
            return instance
        }
        
        fun getDatabase(): AppDatabase? {
            return instance?.let { 
                AppDatabase.getDatabase(it.applicationContext)
            }
        }
    }
    
    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}