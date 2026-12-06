package com.studypilot.app.guard

import android.content.Context
import android.os.SystemClock
import com.studypilot.app.domain.GuardGate
import com.studypilot.app.domain.StrictLogic
import com.studypilot.app.focus.FocusEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object StrictMode {
    private const val PREFS = "studypilot_prefs"
    private const val KEY_ON = "guard_strict"
    private const val KEY_COUNT = "guard_emergency_count"
    private const val KEY_LAST = "guard_emergency_last"

    const val LOCK_MESSAGE = "Strict Mode is on. Pause and Reset are locked during a focus session. Use Emergency unlock in Focus Guard if you really need to."

    @Volatile
    private var appContext: Context? = null

    private val _cooldownUntil = MutableStateFlow(0L)
    val cooldownUntil: StateFlow<Long> = _cooldownUntil.asStateFlow()

    private val _unlockedUntil = MutableStateFlow(0L)
    val unlockedUntil: StateFlow<Long> = _unlockedUntil.asStateFlow()

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun isOn(context: Context): Boolean = prefs(context).getBoolean(KEY_ON, false)

    fun setOn(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_ON, value).apply()
    }

    fun isUnlockedNow(): Boolean = SystemClock.elapsedRealtime() < _unlockedUntil.value

    fun focusGuardOn(): Boolean {
        val c = appContext ?: return false
        val s = FocusEngine.state.value
        return GuardGate.focusGuardActive(GuardSettings.readBlockDuringFocus(c), s.running, s.phase.name == "FOCUS")
    }

    fun isLocked(): Boolean {
        val c = appContext ?: return false
        if (!ForegroundTracker.connected.value) return false
        return StrictLogic.isLocked(isOn(c), focusGuardOn(), isUnlockedNow())
    }

    fun startCooldown() {
        _cooldownUntil.value = SystemClock.elapsedRealtime() + StrictLogic.COOLDOWN_SECONDS * 1000L
    }

    fun cancelCooldown() {
        _cooldownUntil.value = 0L
    }

    fun confirmUnlock(context: Context) {
        _unlockedUntil.value = SystemClock.elapsedRealtime() + StrictLogic.UNLOCK_MINUTES * 60_000L
        _cooldownUntil.value = 0L
        val p = prefs(context)
        p.edit().putInt(KEY_COUNT, p.getInt(KEY_COUNT, 0) + 1).putLong(KEY_LAST, System.currentTimeMillis()).apply()
    }

    fun emergencyCount(context: Context): Int = prefs(context).getInt(KEY_COUNT, 0)

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
