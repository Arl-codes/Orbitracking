package com.aether.tracker

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import java.util.Calendar

data class AppUsage(
    val packageName: String,
    val appName: String,
    val timeInForeground: Long
)

fun getTodayUsageStats(context: Context): Pair<Long, List<AppUsage>> {
    val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    val pm = context.packageManager
    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
    }
    
    val stats = usageStatsManager.queryUsageStats(
        UsageStatsManager.INTERVAL_DAILY,
        calendar.timeInMillis,
        System.currentTimeMillis()
    )

    var totalTime = 0L
    val appList = mutableListOf<AppUsage>()

    if (stats != null) {
        for (usageStats in stats) {
            if (usageStats.totalTimeInForeground > 0) {
                totalTime += usageStats.totalTimeInForeground
                val appName = try {
                    val appInfo = pm.getApplicationInfo(usageStats.packageName, 0)
                    pm.getApplicationLabel(appInfo).toString()
                } catch (e: PackageManager.NameNotFoundException) {
                    usageStats.packageName
                }
                appList.add(AppUsage(usageStats.packageName, appName, usageStats.totalTimeInForeground))
            }
        }
    }
    
    // Sort by most used
    return Pair(totalTime, appList.sortedByDescending { it.timeInForeground }.take(5))
}

fun formatTime(millis: Long): String {
    val hours = (millis / (1000 * 60 * 60)) % 24
    val minutes = (millis / (1000 * 60)) % 60
    return String.format("%02d:%02d", hours, minutes)
}
