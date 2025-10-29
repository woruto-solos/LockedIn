package com.lockedin.lockedin.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import com.lockedin.lockedin.R
import com.lockedin.lockedin.data.local.database.AppDatabase
import com.lockedin.lockedin.data.repository.LockedAppRepositoryImpl
import com.lockedin.lockedin.domain.repository.LockedAppRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.cancel
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import com.lockedin.lockedin.presentation.lockscreen.LockScreenActivity
import com.lockedin.lockedin.MainActivity

@AndroidEntryPoint
class AppMonitorService : Service() {

    @Inject
    lateinit var lockedAppRepository: LockedAppRepository

    private val scope = CoroutineScope(Dispatchers.IO)
    private var monitorJob: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null

    companion object {
        const val NOTIFICATION_CHANNEL_ID = "AppMonitorServiceChannel"
        const val NOTIFICATION_ID = 1
        private const val TAG = "AppMonitorService"
    }

    override fun onCreate() {
        super.onCreate()
        
        createNotificationChannel()
        acquireWakeLock()
        startForeground(NOTIFICATION_ID, createNotification().build())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startMonitoring()
        return START_STICKY // Restart service if killed
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startMonitoring() {
        monitorJob = scope.launch {
            while (true) {
                checkForegroundApp()
                delay(TimeUnit.SECONDS.toMillis(2)) // Check every 2 seconds
            }
        }
    }

    private fun checkForegroundApp() {
        try {
            val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val currentTime = System.currentTimeMillis()
            val stats = usageStatsManager.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                currentTime - TimeUnit.MINUTES.toMillis(1), // Last minute
                currentTime
            )

            if (stats.isNotEmpty()) {
                val recentStats = stats.maxByOrNull { it.lastTimeUsed }
                val currentPackage = recentStats?.packageName

                currentPackage?.let { packageName ->
                    // Check if app is locked
                    scope.launch {
                        val isLocked = try {
                            isAppLocked(packageName)
                        } catch (e: Exception) {
                            Log.e(TAG, "Error checking if app is locked", e)
                            false
                        }
                        
                        if (isLocked) {
                            Log.d(TAG, "Locked app detected: $packageName")
                            showLockScreen(packageName)
                        }
                    }
                }
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "Usage stats permission not granted", e)
        } catch (e: Exception) {
            Log.e(TAG, "Error checking foreground app", e)
        }
    }

    private suspend fun isAppLocked(packageName: String): Boolean {
        return try {
            lockedAppRepository.getLockedAppByPackageName(packageName) != null
        } catch (e: Exception) {
            Log.e(TAG, "Error checking if app is locked", e)
            false
        }
    }

    private fun showLockScreen(packageName: String) {
        val intent = Intent(this, LockScreenActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        intent.putExtra("locked_package_name", packageName)
        startActivity(intent)
    }

    private fun createNotification(): NotificationCompat.Builder {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }
        )

        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("Locked In Service")
            .setContentText("Monitoring apps to keep you focused")
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Use existing launcher icon or create proper notification icon
            .setContentIntent(pendingIntent)
            .setOngoing(true)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "App Monitor Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps track of apps to lock for focus"
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun acquireWakeLock() {
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "LockedIn::AppMonitorService"
        )
        wakeLock?.acquire(TimeUnit.MINUTES.toMillis(30)) // Acquire for 30 minutes, will be renewed
    }

    override fun onDestroy() {
        super.onDestroy()
        monitorJob?.cancel()
        wakeLock?.let { 
            if (it.isHeld) it.release() 
        }
    }
}