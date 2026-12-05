package com.studypilot.app.domain

import java.util.Locale

enum class Phase { FOCUS, SHORT_BREAK, LONG_BREAK }

data class PomodoroPlan(
    val focusMinutes: Int = 25,
    val shortBreakMinutes: Int = 5,
    val longBreakMinutes: Int = 15,
    val sessionsBeforeLong: Int = 4
)

object PomodoroLogic {
    fun clamp(plan: PomodoroPlan): PomodoroPlan = PomodoroPlan(
        focusMinutes = plan.focusMinutes.coerceIn(5, 120),
        shortBreakMinutes = plan.shortBreakMinutes.coerceIn(1, 30),
        longBreakMinutes = plan.longBreakMinutes.coerceIn(5, 60),
        sessionsBeforeLong = plan.sessionsBeforeLong.coerceIn(2, 8)
    )

    fun seconds(phase: Phase, plan: PomodoroPlan): Int = 60 * when (phase) {
        Phase.FOCUS -> plan.focusMinutes
        Phase.SHORT_BREAK -> plan.shortBreakMinutes
        Phase.LONG_BREAK -> plan.longBreakMinutes
    }

    fun nextPhase(finished: Phase, completedFocus: Int, plan: PomodoroPlan): Phase = when (finished) {
        Phase.FOCUS ->
            if (completedFocus > 0 && completedFocus % plan.sessionsBeforeLong == 0) Phase.LONG_BREAK else Phase.SHORT_BREAK
        else -> Phase.FOCUS
    }

    fun formatClock(totalSeconds: Int): String {
        val s = totalSeconds.coerceAtLeast(0)
        return String.format(Locale.US, "%02d:%02d", s / 60, s % 60)
    }

    fun progress(remaining: Int, total: Int): Float =
        if (total <= 0) 0f else (1f - remaining.toFloat() / total).coerceIn(0f, 1f)

    fun dotsFilled(completedFocus: Int, sessionsBeforeLong: Int, phase: Phase): Int {
        val rest = completedFocus % sessionsBeforeLong
        return if (completedFocus > 0 && rest == 0 && phase != Phase.FOCUS) sessionsBeforeLong else rest
    }

    fun phaseLabel(phase: Phase): String = when (phase) {
        Phase.FOCUS -> "Focus"
        Phase.SHORT_BREAK -> "Short break"
        Phase.LONG_BREAK -> "Long break"
    }
}
