package com.lockedin.lockedin

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.lockedin.lockedin.navigation.LockedInNavigation
import com.lockedin.lockedin.service.AppMonitorService
import com.lockedin.lockedin.ui.theme.LockedInTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            LockedInTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    LockedInNavigation()
                }
            }
        }
        
        // Start the app monitoring service after UI is set
        startAppMonitorService()
    }
    
    private fun startAppMonitorService() {
        // Check if we have necessary permissions
        if (hasUsageStatsPermission() && hasOverlayPermission()) {
            val serviceIntent = Intent(this, AppMonitorService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }
        } else {
            // If permissions are not granted, we should guide the user to grant them
            // In a production app, you'd want to show a dialog explaining why these permissions are needed
            // and direct the user to the settings page
            requestPermissions()
        }
    }
    
    private fun requestPermissions() {
        if (!hasUsageStatsPermission()) {
            // Direct user to usage access settings
            val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        }
        
        if (!hasOverlayPermission()) {
            // Direct user to overlay permission settings
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.data = android.net.Uri.parse("package:$packageName")
            startActivity(intent)
        }
    }
    
    private fun hasUsageStatsPermission(): Boolean {
        val usageStatsManager = getSystemService(USAGE_STATS_SERVICE) as android.app.usage.UsageStatsManager
        val currentTime = System.currentTimeMillis()
        return try {
            usageStatsManager.queryUsageStats(
                android.app.usage.UsageStatsManager.INTERVAL_DAILY,
                currentTime - 1000,
                currentTime
            ).isNotEmpty()
        } catch (e: SecurityException) {
            false
        }
    }
    
    private fun hasOverlayPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(this)
        } else {
            true
        }
    }
}