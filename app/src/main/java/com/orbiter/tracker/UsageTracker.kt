package com.aether.tracker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import androidx.core.app.NotificationCompat
import java.util.Calendar

data class AppUsage(
    val packageName: String,
    val appName: String,
    val timeInForeground: Long,
    val icon: Bitmap?
)

fun getTodayUsageStats(context: Context): Pair<Long, List<AppUsage>> {
    val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    val pm = context.packageManager
    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
    }
    
    // Use INTERVAL_BEST or queryEvents for better accuracy
    val stats = usageStatsManager.queryUsageStats(
        UsageStatsManager.INTERVAL_DAILY,
        calendar.timeInMillis,
        System.currentTimeMillis()
    )

    var totalTime = 0L
    val appList = mutableListOf<AppUsage>()
    val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

    if (stats != null) {
        for (usageStats in stats) {
            if (usageStats.totalTimeInForeground > 0) {
                try {
                    // FIX: Only include apps that have a launcher icon (user apps like WhatsApp, Photos)
                    val appInfo = pm.getApplicationInfo(usageStats.packageName, 0)
                    
                    // Check if it's a launchable app (ignores system OS/background services)
                    val launchIntent = pm.getLaunchIntentForPackage(usageStats.packageName)
                    if (launchIntent != null || (appInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) == 0) {
                        val appName = pm.getApplicationLabel(appInfo).toString()
                        
                        val iconDrawable = pm.getApplicationIcon(usageStats.packageName)
                        val iconBitmap = (iconDrawable as? BitmapDrawable)?.bitmap

                        // Exclude our own app
                        if (usageStats.packageName != context.packageName) {
                            appList.add(AppUsage(usageStats.packageName, appName, usageStats.totalTimeInForeground, iconBitmap))
                            totalTime += usageStats.totalTimeInForeground
                        }
                    }
                } catch (e: PackageManager.NameNotFoundException) {
                    // Skip
                }
            }
        }
    }
    return Pair(totalTime, appList.sortedByDescending { it.timeInForeground }.take(6))
}

fun formatTime(millis: Long): String {
    val hours = (millis / (1000 * 60 * 60)) % 24
    val minutes = (millis / (1000 * 60)) % 60
    return String.format("%02d:%02d", hours, minutes)
}

// New Function: Send Notification
fun sendGoalNotification(context: Context, totalTime: String) {
    val channelId = "aether_goal_channel"
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(channelId, "Screen Time Goals", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Notifies when you exceed your daily screen time goal"
        }
        notificationManager.createNotificationChannel(channel)
    }

    val intent = Intent(context, MainActivity::class.java)
    val pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)

    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(android.R.drawable.ic_dialog_alert)
        .setContentTitle("Aether Goal Exceeded")
        .setContentText("You've spent $totalTime on your phone today. Time to focus!")
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .build()

    notificationManager.notify(1, notification)
}
