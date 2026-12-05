package com.studypilot.app.guard

import android.content.Context
import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DetectionState(
    val running: Boolean = false,
    val secondsLeft: Int = 0,
    val usageSeen: List<String> = emptyList(),
    val accessibilitySeen: List<String> = emptyList(),
    val finished: Boolean = false
)

object DetectionTest {
    const val DURATION_SECONDS = 15

    private val _state = MutableStateFlow(DetectionState())
    val state: StateFlow<DetectionState> = _state.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var job: Job? = null

    fun start(context: Context) {
        job?.cancel()
        val app = context.applicationContext
        _state.value = DetectionState(running = true, secondsLeft = DURATION_SECONDS)
        job = scope.launch {
            val poller = UsageForegroundPoller(app)
            val usage = LinkedHashSet<String>()
            val accessibility = LinkedHashSet<String>()
            val endAt = SystemClock.elapsedRealtime() + DURATION_SECONDS * 1000L
            while (true) {
                val left = endAt - SystemClock.elapsedRealtime()
                if (left <= 0) break
                try {
                    poller.poll()?.let { usage.add(it) }
                } catch (e: Exception) {
                    // Usage access may be missing; the result list simply stays empty.
                }
                ForegroundTracker.current.value?.let { accessibility.add(it) }
                _state.value = DetectionState(true, ((left + 999) / 1000).toInt(), usage.toList(), accessibility.toList())
                delay(500)
            }
            _state.value = DetectionState(false, 0, usage.toList(), accessibility.toList(), finished = true)
        }
    }
}
