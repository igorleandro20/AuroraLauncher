package com.aurora.launcher.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import com.aurora.launcher.domain.AppEntry
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class InstalledAppsRepository(private val context: Context) {
    val apps: Flow<List<AppEntry>> = callbackFlow {
        fun refresh() { trySend(loadApps()) }

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) = refresh()
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            context.registerReceiver(receiver, filter)
        }
        refresh()
        awaitClose { context.unregisterReceiver(receiver) }
    }

    private fun loadApps(): List<AppEntry> {
        val packageManager = context.packageManager
        val leanback = query(packageManager, Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER))
        val regular = query(packageManager, Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER))
        val leanbackPackages = leanback.mapNotNull { it.activityInfo?.packageName }.toSet()
        val merged = (leanback + regular).distinctBy { it.activityInfo?.packageName }

        return merged.mapNotNull { result ->
            val activity = result.activityInfo ?: return@mapNotNull null
            val packageName = activity.packageName
            val launchIntent = packageManager.getLeanbackLaunchIntentForPackage(packageName)
                ?: packageManager.getLaunchIntentForPackage(packageName)
                ?: Intent(Intent.ACTION_MAIN).setClassName(packageName, activity.name)
            AppEntry(
                packageName = packageName,
                label = result.loadLabel(packageManager).toString(),
                icon = result.loadIcon(packageManager),
                launchIntent = launchIntent,
                hasLeanbackActivity = packageName in leanbackPackages
            )
        }.sortedBy { it.label.lowercase() }
    }

    @Suppress("DEPRECATION")
    private fun query(packageManager: PackageManager, intent: Intent) =
        packageManager.queryIntentActivities(intent, 0)
}
