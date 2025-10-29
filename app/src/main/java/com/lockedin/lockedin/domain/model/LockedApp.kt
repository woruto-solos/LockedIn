package com.lockedin.lockedin.domain.model

data class LockedApp(
    val packageName: String,
    val appName: String,
    val isLocked: Boolean,
    val schedule: String? = null // JSON string for schedule configuration
)