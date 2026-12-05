package com.aether.tracker

import android.app.usage.UsageStatsManager
import android.content.Context
import java.util.Calendar

fun getTodayUsageTime(context: Context): Long {
    val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    val calendar = Calendar.getInstance()
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    val startTime = calendar.timeInMillis
    val endTime = System.currentTimeMillis()

    val stats = usageStatsManager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startTime, endTime)
    var totalTime = 0L
    if (stats != null) {
        for (usageStats in stats) {
            totalTime += usageStats.totalTimeInForeground
        }
    }
    return totalTime
}

fun formatTime(millis: Long): String {
    val hours = (millis / (1000 * 60 * 60)) % 24
    val minutes = (millis / (1000 * 60)) % 60
    return String.format("%02d:%02d", hours, minutes)
}