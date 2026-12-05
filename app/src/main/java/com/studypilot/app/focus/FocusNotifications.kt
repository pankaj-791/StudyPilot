package com.studypilot.app.focus

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.studypilot.app.MainActivity
import com.studypilot.app.R
import com.studypilot.app.domain.Phase
import com.studypilot.app.domain.PomodoroLogic

object FocusNotifications {
    const val CHANNEL_TIMER = "focus_timer"
    const val CHANNEL_ALERT = "focus_alert"
    const val ID_TIMER = 4101
    const val ID_ALERT = 4102

    fun ensureChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val timer = NotificationChannel(CHANNEL_TIMER, "Focus timer", NotificationManager.IMPORTANCE_LOW).apply {
            description = "Shows your running focus timer"
            setShowBadge(false)
        }
        val alert = NotificationChannel(CHANNEL_ALERT, "Focus alerts", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Tells you when a focus session or break ends"
            enableVibration(true)
        }
        manager.createNotificationChannel(timer)
        manager.createNotificationChannel(alert)
    }

    private fun canPost(context: Context): Boolean {
        val permitted = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        return permitted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    private fun openApp(context: Context): PendingIntent = PendingIntent.getActivity(
        context, 0,
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    private fun action(context: Context, name: String, code: Int): PendingIntent = PendingIntent.getService(
        context, code,
        Intent(context, FocusService::class.java).setAction(name),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    fun timer(context: Context, s: FocusState): Notification {
        val label = PomodoroLogic.phaseLabel(s.phase)
        val builder = NotificationCompat.Builder(context, CHANNEL_TIMER)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(if (s.running) label else "$label (paused)")
            .setContentIntent(openApp(context))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setPriority(NotificationCompat.PRIORITY_LOW)
        if (s.running) {
            builder.setContentText(if (s.phase == Phase.FOCUS) "Stay focused!" else "Enjoy your break")
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
                .setShowWhen(true)
                .setWhen(System.currentTimeMillis() + s.remainingSeconds * 1000L)
                .addAction(0, "Pause", action(context, FocusService.ACTION_PAUSE, 1))
        } else {
            builder.setContentText("${PomodoroLogic.formatClock(s.remainingSeconds)} left")
                .addAction(0, "Resume", action(context, FocusService.ACTION_RESUME, 2))
        }
        builder.addAction(0, "Reset", action(context, FocusService.ACTION_RESET, 3))
        return builder.build()
    }

    fun alert(context: Context, text: String) {
        if (!canPost(context)) return
        try {
            ensureChannels(context)
            val notification = NotificationCompat.Builder(context, CHANNEL_ALERT)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("StudyPilot Focus")
                .setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setContentIntent(openApp(context))
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .build()
            NotificationManagerCompat.from(context).notify(ID_ALERT, notification)
        } catch (e: SecurityException) {
            // Notification permission was revoked; the in-app message still shows.
        }
    }
}
