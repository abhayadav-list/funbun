package com.example.uilauncher.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.example.uilauncher.model.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    suspend fun getInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val packageManager = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolvedInfos = packageManager.queryIntentActivities(mainIntent, 0)
        resolvedInfos.map { resolveInfo ->
            AppInfo(
                label = resolveInfo.loadLabel(packageManager),
                packageName = resolveInfo.activityInfo.packageName,
                icon = resolveInfo.loadIcon(packageManager)
            )
        }.sortedBy { it.label.toString().lowercase() }
    }

    suspend fun getRunningApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val packageManager = context.packageManager
        
        // Note: Modern Android limits this to the caller's process and some others.
        // For a more complete list, one would need UsageStatsManager or AccessibilityService.
        // We'll use getRunningAppProcesses() as a baseline for this demo.
        val runningProcesses = activityManager.runningAppProcesses ?: emptyList()
        
        runningProcesses.mapNotNull { process ->
            try {
                val appInfo = packageManager.getApplicationInfo(process.processName, 0)
                AppInfo(
                    label = packageManager.getApplicationLabel(appInfo),
                    packageName = process.processName,
                    icon = packageManager.getApplicationIcon(appInfo)
                )
            } catch (e: PackageManager.NameNotFoundException) {
                null
            }
        }.distinctBy { it.packageName }.sortedBy { it.label.toString().lowercase() }
    }
}
