package com.aurora.launcher.domain

import android.graphics.drawable.Drawable

data class AppEntry(
    val packageName: String,
    val label: String,
    val icon: Drawable,
    val launchIntent: android.content.Intent,
    val hasLeanbackActivity: Boolean
)

data class MediaItem(
    val title: String,
    val subtitle: String,
    val category: String,
    val progress: Float = 0f,
    val artworkUri: String? = null
)
