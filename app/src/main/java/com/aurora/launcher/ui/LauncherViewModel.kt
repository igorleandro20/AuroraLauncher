package com.aurora.launcher.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aurora.launcher.data.InstalledAppsRepository
import com.aurora.launcher.data.LauncherPreferences
import com.aurora.launcher.data.RecommendationsRepository
import com.aurora.launcher.data.UserPreferencesRepository
import com.aurora.launcher.domain.AppEntry
import com.aurora.launcher.domain.MediaItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LauncherUiState(
    val apps: List<AppEntry> = emptyList(),
    val preferences: LauncherPreferences = LauncherPreferences(),
    val media: List<MediaItem> = emptyList()
) {
    val favorites: List<AppEntry>
        get() {
            val order = preferences.favoritePackages.withIndex().associate { it.value to it.index }
            return apps.filter { it.packageName in order }.sortedBy { order[it.packageName] }
        }
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {
    private val preferencesRepository = UserPreferencesRepository(application)
    private val appsRepository = InstalledAppsRepository(application)
    private val recommendationsRepository = RecommendationsRepository(application)

    val state: StateFlow<LauncherUiState> = combine(
        appsRepository.apps,
        preferencesRepository.preferences
    ) { apps, preferences ->
        LauncherUiState(apps, preferences, recommendationsRepository.load())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LauncherUiState())

    fun toggleFavorite(packageName: String) = viewModelScope.launch {
        val current = state.value.preferences.favoritePackages
        preferencesRepository.setFavorites(
            if (packageName in current) current - packageName else current + packageName
        )
    }

    fun moveFavorite(packageName: String, offset: Int) = viewModelScope.launch {
        val items = state.value.preferences.favoritePackages.toMutableList()
        val from = items.indexOf(packageName)
        if (from >= 0) {
            val to = (from + offset).coerceIn(0, items.lastIndex)
            if (to != from) {
                items.add(to, items.removeAt(from))
                preferencesRepository.setFavorites(items)
            }
        }
    }

    fun restoreFavorites(packages: List<String>) = viewModelScope.launch {
        val installed = state.value.apps.mapTo(mutableSetOf()) { it.packageName }
        preferencesRepository.setFavorites(packages.filter { it in installed })
    }

    fun setHeroEnabled(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.setHeroEnabled(enabled)
    }

    fun setShowMobileApps(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.setShowMobileApps(enabled)
    }

    fun setVisibleRails(rails: Set<String>) = viewModelScope.launch {
        preferencesRepository.setVisibleRails(rails)
    }

    fun setWallpaperUri(uri: String?) = viewModelScope.launch {
        preferencesRepository.setWallpaperUri(uri)
    }
}
