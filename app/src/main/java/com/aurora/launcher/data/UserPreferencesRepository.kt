package com.aurora.launcher.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore by preferencesDataStore(name = "aurora_preferences")

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val favorites = stringPreferencesKey("favorite_packages")
        val heroEnabled = booleanPreferencesKey("hero_enabled")
        val showMobileApps = booleanPreferencesKey("show_mobile_apps")
        val visibleRails = stringPreferencesKey("visible_rails")
        val wallpaperUri = stringPreferencesKey("wallpaper_uri")
    }

    val preferences = context.launcherDataStore.data.map { values ->
        LauncherPreferences(
            favoritePackages = values[Keys.favorites].orEmpty().split('|').filter(String::isNotBlank),
            heroEnabled = values[Keys.heroEnabled] ?: true,
            showMobileApps = values[Keys.showMobileApps] ?: false,
            visibleRails = values[Keys.visibleRails]?.split('|')?.toSet()
                ?: setOf("Continuar assistindo", "Destaques", "Entretenimento", "Jogos"),
            wallpaperUri = values[Keys.wallpaperUri]
        )
    }

    suspend fun setFavorites(packages: List<String>) {
        context.launcherDataStore.edit { it[Keys.favorites] = packages.distinct().joinToString("|") }
    }

    suspend fun setHeroEnabled(enabled: Boolean) {
        context.launcherDataStore.edit { it[Keys.heroEnabled] = enabled }
    }

    suspend fun setShowMobileApps(enabled: Boolean) {
        context.launcherDataStore.edit { it[Keys.showMobileApps] = enabled }
    }

    suspend fun setVisibleRails(rails: Set<String>) {
        context.launcherDataStore.edit { it[Keys.visibleRails] = rails.joinToString("|") }
    }

    suspend fun setWallpaperUri(uri: String?) {
        context.launcherDataStore.edit { values ->
            if (uri == null) values.remove(Keys.wallpaperUri) else values[Keys.wallpaperUri] = uri
        }
    }
}

data class LauncherPreferences(
    val favoritePackages: List<String> = emptyList(),
    val heroEnabled: Boolean = true,
    val showMobileApps: Boolean = false,
    val visibleRails: Set<String> = emptySet(),
    val wallpaperUri: String? = null
)
