package com.studypilot.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class PomodoroLogicTest {
    private val plan = PomodoroPlan()

    @Test
    fun shortBreaksThenLongBreakAfterFourFocusSessions() {
        assertEquals(Phase.SHORT_BREAK, PomodoroLogic.nextPhase(Phase.FOCUS, 1, plan))
        assertEquals(Phase.SHORT_BREAK, PomodoroLogic.nextPhase(Phase.FOCUS, 3, plan))
        assertEquals(Phase.LONG_BREAK, PomodoroLogic.nextPhase(Phase.FOCUS, 4, plan))
        assertEquals(Phase.SHORT_BREAK, PomodoroLogic.nextPhase(Phase.FOCUS, 5, plan))
        assertEquals(Phase.LONG_BREAK, PomodoroLogic.nextPhase(Phase.FOCUS, 8, plan))
    }

    @Test
    fun breaksAlwaysLeadBackToFocus() {
        assertEquals(Phase.FOCUS, PomodoroLogic.nextPhase(Phase.SHORT_BREAK, 2, plan))
        assertEquals(Phase.FOCUS, PomodoroLogic.nextPhase(Phase.LONG_BREAK, 4, plan))
    }

    @Test
    fun secondsPerPhase() {
        assertEquals(1500, PomodoroLogic.seconds(Phase.FOCUS, plan))
        assertEquals(300, PomodoroLogic.seconds(Phase.SHORT_BREAK, plan))
        assertEquals(900, PomodoroLogic.seconds(Phase.LONG_BREAK, plan))
    }

    @Test
    fun clampKeepsValuesInRange() {
        val c = PomodoroLogic.clamp(PomodoroPlan(1, 0, 500, 99))
        assertEquals(5, c.focusMinutes)
        assertEquals(1, c.shortBreakMinutes)
        assertEquals(60, c.longBreakMinutes)
        assertEquals(8, c.sessionsBeforeLong)
    }

    @Test
    fun clockFormatting() {
        assertEquals("25:00", PomodoroLogic.formatClock(1500))
        assertEquals("01:05", PomodoroLogic.formatClock(65))
        assertEquals("00:00", PomodoroLogic.formatClock(-5))
    }

    @Test
    fun progressFraction() {
        assertEquals(0f, PomodoroLogic.progress(100, 100), 0.001f)
        assertEquals(0.5f, PomodoroLogic.progress(50, 100), 0.001f)
        assertEquals(1f, PomodoroLogic.progress(0, 100), 0.001f)
        assertEquals(0f, PomodoroLogic.progress(0, 0), 0.001f)
    }

    @Test
    fun cycleDots() {
        assertEquals(1, PomodoroLogic.dotsFilled(1, 4, Phase.FOCUS))
        assertEquals(4, PomodoroLogic.dotsFilled(4, 4, Phase.LONG_BREAK))
        assertEquals(0, PomodoroLogic.dotsFilled(4, 4, Phase.FOCUS))
        assertEquals(1, PomodoroLogic.dotsFilled(5, 4, Phase.SHORT_BREAK))
    }
}
