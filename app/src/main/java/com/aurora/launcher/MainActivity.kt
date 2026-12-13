package com.aurora.launcher

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.aurora.launcher.domain.AppEntry
import com.aurora.launcher.ui.LauncherScreen
import com.aurora.launcher.ui.LauncherViewModel
import com.aurora.launcher.ui.theme.AuroraTheme

class MainActivity : ComponentActivity() {
    private val viewModel: LauncherViewModel by viewModels()

    private val exportOrder = registerForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        uri?.let { writeBackup(it) }
    }
    private val importOrder = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { readBackup(it) }
    }
    private val selectWallpaper = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            runCatching { contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            viewModel.setWallpaperUri(it.toString())
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AuroraTheme {
                LauncherScreen(
                    viewModel = viewModel,
                    onLaunchApp = ::launchApp,
                    onAppSettings = ::openAppSettings,
                    onUninstall = ::uninstallApp,
                    onSystemSettings = { openSettings(Settings.ACTION_SETTINGS) },
                    onNetworkSettings = { openSettings(Settings.ACTION_WIFI_SETTINGS) },
                    onBluetoothSettings = { openSettings(Settings.ACTION_BLUETOOTH_SETTINGS) },
                    onDisplaySettings = { openSettings(Settings.ACTION_DISPLAY_SETTINGS) },
                    onAppsSettings = { openSettings(Settings.ACTION_APPLICATION_SETTINGS) },
                    onExportOrder = { exportOrder.launch("aurora-favorites.txt") },
                    onImportOrder = { importOrder.launch(arrayOf("text/plain")) },
                    onChooseWallpaper = { selectWallpaper.launch(arrayOf("image/*")) },
                    onUseAuroraGradient = { viewModel.setWallpaperUri(null) }
                )
            }
        }
    }

    private fun launchApp(app: AppEntry) {
        runCatching { startActivity(app.launchIntent) }
    }

    private fun openAppSettings(app: AppEntry) {
        runCatching {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${app.packageName}")))
        }
    }

    private fun uninstallApp(app: AppEntry) {
        runCatching { startActivity(Intent(Intent.ACTION_DELETE, Uri.parse("package:${app.packageName}"))) }
    }

    private fun openSettings(action: String) {
        runCatching { startActivity(Intent(action)) }
    }

    private fun writeBackup(uri: Uri) {
        runCatching {
            contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { writer ->
                writer.write(viewModel.state.value.preferences.favoritePackages.joinToString("\n"))
            }
        }
    }

    private fun readBackup(uri: Uri) {
        runCatching {
            val packages = contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
                reader.readLines().filter(String::isNotBlank)
            } ?: return
            viewModel.restoreFavorites(packages)
        }
    }
}
