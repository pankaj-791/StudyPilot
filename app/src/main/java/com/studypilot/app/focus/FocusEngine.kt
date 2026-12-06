package com.studypilot.app.focus

import android.content.Context
import android.os.SystemClock
import com.studypilot.app.data.FocusSession
import com.studypilot.app.data.StudyPilotDatabase
import com.studypilot.app.domain.Phase
import com.studypilot.app.domain.PomodoroLogic
import com.studypilot.app.domain.PomodoroPlan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import com.studypilot.app.guard.StrictMode
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class FocusState(
    val phase: Phase = Phase.FOCUS,
    val running: Boolean = false,
    val remainingSeconds: Int = 1500,
    val totalSeconds: Int = 1500,
    val completedFocus: Int = 0,
    val subjectId: Long? = null,
    val plan: PomodoroPlan = PomodoroPlan(),
    val message: String? = null
)

object FocusPrefs {
    private const val FILE = "studypilot_prefs"

    fun load(context: Context): PomodoroPlan {
        val p = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        val d = PomodoroPlan()
        return PomodoroLogic.clamp(
            PomodoroPlan(
                focusMinutes = p.getInt("focus_min", d.focusMinutes),
                shortBreakMinutes = p.getInt("short_min", d.shortBreakMinutes),
                longBreakMinutes = p.getInt("long_min", d.longBreakMinutes),
                sessionsBeforeLong = p.getInt("focus_cycles", d.sessionsBeforeLong)
            )
        )
    }

    fun save(context: Context, plan: PomodoroPlan) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
            .putInt("focus_min", plan.focusMinutes)
            .putInt("short_min", plan.shortBreakMinutes)
            .putInt("long_min", plan.longBreakMinutes)
            .putInt("focus_cycles", plan.sessionsBeforeLong)
            .apply()
    }
}

object FocusEngine {
    private val _state = MutableStateFlow(FocusState())
    val state: StateFlow<FocusState> = _state.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var ticker: Job? = null
    private var deadline = 0L
    private var focusStartedAt = 0L
    private var appContext: Context? = null

    fun attach(context: Context) {
        if (appContext != null) return
        val app = context.applicationContext
        appContext = app
        _state.value = idle(FocusPrefs.load(app), null)
    }

    private fun idle(plan: PomodoroPlan, subjectId: Long?): FocusState {
        val total = PomodoroLogic.seconds(Phase.FOCUS, plan)
        return FocusState(remainingSeconds = total, totalSeconds = total, plan = plan, subjectId = subjectId)
    }

    private fun remainingNow(): Int =
        ((deadline - SystemClock.elapsedRealtime() + 999) / 1000).toInt().coerceAtLeast(0)

    fun setSubject(id: Long?) {
        _state.update { it.copy(subjectId = id) }
    }

    fun updatePlan(newPlan: PomodoroPlan) {
        val s = _state.value
        if (s.running || s.remainingSeconds != s.totalSeconds) return
        val plan = PomodoroLogic.clamp(newPlan)
        val total = PomodoroLogic.seconds(s.phase, plan)
        _state.value = s.copy(plan = plan, totalSeconds = total, remainingSeconds = total)
        appContext?.let { FocusPrefs.save(it, plan) }
    }

    fun start() {
        val s = _state.value
        if (s.running || s.remainingSeconds <= 0) return
        deadline = SystemClock.elapsedRealtime() + s.remainingSeconds * 1000L
        if (s.phase == Phase.FOCUS && s.remainingSeconds == s.totalSeconds) {
            focusStartedAt = System.currentTimeMillis()
        }
        _state.value = s.copy(running = true, message = null)
        appContext?.let { ctx -> FocusService.begin(ctx)?.let { err -> _state.update { it.copy(message = err) } } }
        ticker?.cancel()
        ticker = scope.launch {
            while (isActive) {
                delay(250)
                tick()
            }
        }
    }

    fun pause() {
        if (StrictMode.isLocked()) {
            _state.value = _state.value.copy(message = StrictMode.LOCK_MESSAGE)
            return
        }
        val s = _state.value
        if (!s.running) return
        val left = remainingNow()
        if (left <= 0) {
            completePhase()
            return
        }
        ticker?.cancel()
        _state.value = s.copy(running = false, remainingSeconds = left)
    }

    private fun tick() {
        val s = _state.value
        if (!s.running) return
        val left = remainingNow()
        if (left <= 0) completePhase() else if (left != s.remainingSeconds) _state.value = s.copy(remainingSeconds = left)
    }

    private fun completePhase() {
        ticker?.cancel()
        val s = _state.value
        if (s.phase == Phase.FOCUS) {
            saveSession(s, s.totalSeconds, true)
            val done = s.completedFocus + 1
            val next = PomodoroLogic.nextPhase(Phase.FOCUS, done, s.plan)
            val total = PomodoroLogic.seconds(next, s.plan)
            val text = if (next == Phase.LONG_BREAK) "Focus session complete! You earned a long break." else "Focus session complete! Time for a short break."
            _state.value = s.copy(phase = next, running = false, remainingSeconds = total, totalSeconds = total, completedFocus = done, message = text)
            appContext?.let { FocusNotifications.alert(it, text) }
        } else {
            val total = PomodoroLogic.seconds(Phase.FOCUS, s.plan)
            _state.value = s.copy(phase = Phase.FOCUS, running = false, remainingSeconds = total, totalSeconds = total, message = "Break over. Ready for the next focus session?")
            appContext?.let { FocusNotifications.alert(it, "Break over. Ready for the next focus session?") }
        }
    }

    fun skipBreak() {
        val s = _state.value
        if (s.phase == Phase.FOCUS) return
        ticker?.cancel()
        val total = PomodoroLogic.seconds(Phase.FOCUS, s.plan)
        _state.value = s.copy(phase = Phase.FOCUS, running = false, remainingSeconds = total, totalSeconds = total, message = null)
    }

    fun reset() {
        if (StrictMode.isLocked()) {
            _state.value = _state.value.copy(message = StrictMode.LOCK_MESSAGE)
            return
        }
        ticker?.cancel()
        val s = _state.value
        if (s.phase == Phase.FOCUS) {
            val left = if (s.running) remainingNow() else s.remainingSeconds
            val elapsed = s.totalSeconds - left
            if (elapsed >= 60) saveSession(s, elapsed, false)
        }
        _state.value = idle(s.plan, s.subjectId)
    }

    fun dismissMessage() {
        _state.update { it.copy(message = null) }
    }

    private fun saveSession(s: FocusState, actualSeconds: Int, completed: Boolean) {
        val context = appContext ?: return
        val session = FocusSession(
            subjectId = s.subjectId,
            startedAt = focusStartedAt,
            plannedSeconds = s.totalSeconds,
            actualSeconds = actualSeconds,
            completed = completed
        )
        scope.launch(Dispatchers.IO) {
            try {
                StudyPilotDatabase.get(context).focusDao().insert(session)
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _state.update { it.copy(message = "Could not save this session to your history: ${e.message ?: "unknown error"}") }
                }
            }
        }
    }
}
