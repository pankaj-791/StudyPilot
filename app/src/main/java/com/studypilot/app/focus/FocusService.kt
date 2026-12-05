package com.studypilot.app.focus

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.launch

class FocusService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var job: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        FocusEngine.attach(this)
        FocusNotifications.ensureChannels(this)
        showTimer(FocusEngine.state.value)
        when (intent?.action) {
            ACTION_PAUSE -> FocusEngine.pause()
            ACTION_RESUME -> FocusEngine.start()
            ACTION_RESET -> FocusEngine.reset()
        }
        watch()
        return START_NOT_STICKY
    }

    private fun showTimer(s: FocusState) {
        ServiceCompat.startForeground(
            this,
            FocusNotifications.ID_TIMER,
            FocusNotifications.timer(this, s),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        )
    }

    private fun watch() {
        job?.cancel()
        job = scope.launch {
            FocusEngine.state
                .distinctUntilChangedBy { s ->
                    if (s.running) listOf(true, s.phase) else listOf(false, s.phase, s.remainingSeconds, s.totalSeconds)
                }
                .collect { s ->
                    val active = s.running || s.remainingSeconds != s.totalSeconds
                    if (active) {
                        showTimer(s)
                    } else {
                        ServiceCompat.stopForeground(this@FocusService, ServiceCompat.STOP_FOREGROUND_REMOVE)
                        stopSelf()
                    }
                }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_PAUSE = "com.studypilot.app.focus.PAUSE"
        const val ACTION_RESUME = "com.studypilot.app.focus.RESUME"
        const val ACTION_RESET = "com.studypilot.app.focus.RESET"

        fun begin(context: Context): String? = try {
            FocusNotifications.ensureChannels(context)
            ContextCompat.startForegroundService(context, Intent(context, FocusService::class.java))
            null
        } catch (e: Exception) {
            "Could not start the background timer (${e.message ?: "unknown error"}). The timer still works while the app is open."
        }
    }
}
