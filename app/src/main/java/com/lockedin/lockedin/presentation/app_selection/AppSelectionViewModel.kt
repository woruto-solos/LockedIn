package com.lockedin.lockedin.presentation.app_selection

import android.content.pm.PackageManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lockedin.lockedin.domain.model.LockedApp
import com.lockedin.lockedin.domain.repository.LockedAppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AppSelectionUiState(
    val installedApps: List<InstalledApp> = emptyList(),
    val lockedApps: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class InstalledApp(
    val packageName: String,
    val appName: String,
    val isLocked: Boolean,
    val isSystemApp: Boolean
)

@HiltViewModel
class AppSelectionViewModel @Inject constructor(
    private val lockedAppRepository: LockedAppRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppSelectionUiState())
    val uiState: StateFlow<AppSelectionUiState> = _uiState.asStateFlow()

    fun loadInstalledApps(packageManager: PackageManager) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                // Get all installed packages
                val packages = packageManager.getInstalledPackages(0)
                
                // Get currently locked apps from database
                val lockedApps = lockedAppRepository.getLockedApps().first()
                
                // Create list of installed apps
                val installedApps = packages.mapNotNull { packageInfo ->
                    // Filter to only show user-installed apps (not system apps)
                    val isSystemApp = (packageInfo.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
                    val isUpdatedSystemApp = (packageInfo.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
                    
                    // Skip the current app, system apps (unless they're updated user apps), and other system components
                    if (packageInfo.packageName == "com.lockedin.lockedin" || 
                        (isSystemApp && !isUpdatedSystemApp) ||
                        packageInfo.packageName.startsWith("com.android.systemui") ||
                        packageInfo.packageName.startsWith("com.android.phone") ||
                        packageInfo.packageName.startsWith("com.android.settings") ||
                        packageInfo.packageName.startsWith("com.android.chrome") || // Common system web browser
                        packageInfo.packageName.startsWith("com.google.android.gms") || // Google Play Services
                        packageInfo.packageName.startsWith("com.google.android.gsf") || // Google Services Framework
                        packageInfo.packageName.startsWith("com.google.android.apps.nexuslauncher") || // System launcher might vary
                        packageInfo.packageName.startsWith("com.android.launcher") || // Various launcher packages
                        packageInfo.packageName.startsWith("com.sec.android.app.launcher") || // Samsung launcher
                        packageInfo.packageName.startsWith("com.lge.android.launcher") || // LG launcher
                        packageInfo.packageName.startsWith("com.htc.launcher") || // HTC launcher
                        packageInfo.packageName.startsWith("com.sonyericsson.home") || // Sony launcher
                        packageInfo.packageName.startsWith("com.anddoes.launcher") || // Nova launcher
                        packageInfo.packageName.startsWith("com.huawei.android.launcher") || // Huawei launcher
                        packageInfo.packageName.startsWith("android") // Core system package
                    ) {
                        null
                    } else {
                        // Try to get the app name, skip if it's not a proper user app
                        val appName = try {
                            packageInfo.applicationInfo.loadLabel(packageManager).toString()
                        } catch (e: Exception) {
                            // If we can't load the app name, skip this package
                            null
                        }
                        
                        if (appName != null && appName.isNotBlank()) {
                            InstalledApp(
                                packageName = packageInfo.packageName,
                                appName = appName,
                                isLocked = lockedApps.any { it.packageName == packageInfo.packageName },
                                isSystemApp = isSystemApp
                            )
                        } else {
                            null
                        }
                    }
                }

                _uiState.value = AppSelectionUiState(
                    installedApps = installedApps,
                    lockedApps = lockedApps.map { it.packageName },
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    fun toggleAppLock(installedApp: InstalledApp) {
        viewModelScope.launch {
            val updatedApp = LockedApp(
                packageName = installedApp.packageName,
                appName = installedApp.appName,
                isLocked = !installedApp.isLocked
            )
            
            if (updatedApp.isLocked) {
                lockedAppRepository.insertLockedApp(updatedApp)
            } else {
                lockedAppRepository.deleteLockedAppByPackageName(updatedApp.packageName)
            }
            
            // Update UI state locally
            val currentState = _uiState.value
            val updatedInstalledApps = currentState.installedApps.map { app ->
                if (app.packageName == installedApp.packageName) {
                    app.copy(isLocked = !app.isLocked)
                } else {
                    app
                }
            }
            
            _uiState.value = currentState.copy(
                installedApps = updatedInstalledApps,
                lockedApps = if (updatedApp.isLocked) {
                    currentState.lockedApps + updatedApp.packageName
                } else {
                    currentState.lockedApps - updatedApp.packageName
                }
            )
        }
    }
}