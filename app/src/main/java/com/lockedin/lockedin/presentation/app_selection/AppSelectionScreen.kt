package com.lockedin.lockedin.presentation.app_selection

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lockedin.lockedin.ui.theme.LockedInTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSelectionScreen(
    viewModel: AppSelectionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    // Load installed apps when the screen is first displayed
    val context = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(Unit) {
        val packageManager = context.packageManager
        viewModel.loadInstalledApps(packageManager)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Select Apps to Lock",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Search bar
        var searchQuery by remember { mutableStateOf("") }
        
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search apps...") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        // Loading indicator
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            // Apps list
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filteredApps = uiState.installedApps.filter { 
                    it.appName.contains(searchQuery, ignoreCase = true) 
                }
                
                items(filteredApps) { app ->
                    AppItem(
                        installedApp = app,
                        onToggleLock = { viewModel.toggleAppLock(it) }
                    )
                }
            }
        }

        // Error message
        uiState.error?.let { error ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.onError,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppItem(
    installedApp: InstalledApp,
    onToggleLock: (InstalledApp) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = if (installedApp.isLocked) {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        } else {
            CardDefaults.cardColors()
        },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        ListItem(
            headlineContent = {
                Text(
                    text = installedApp.appName,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            supportingContent = {
                Text(
                    text = installedApp.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingContent = {
                IconButton(
                    onClick = { onToggleLock(installedApp) },
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = if (installedApp.isLocked) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                ) {
                    Icon(
                        imageVector = if (installedApp.isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                        contentDescription = if (installedApp.isLocked) "Locked" else "Unlocked"
                    )
                }
            }
        )
    }
}