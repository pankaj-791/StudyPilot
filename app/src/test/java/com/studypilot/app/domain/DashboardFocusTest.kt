package com.studypilot.app.domain

import com.studypilot.app.data.FocusSession
import com.studypilot.app.data.SessionStatus
import com.studypilot.app.data.StudySession
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Test

class DashboardFocusTest {
    private val today = 100L

    private fun focus(day: Long, seconds: Int) = FocusSession(
        subjectId = null,
        startedAt = day * 86_400_000L + 3_600_000L,
        plannedSeconds = 1500,
        actualSeconds = seconds,
        completed = seconds >= 1500
    )

    private fun calc(focus: List<FocusSession>, sessions: List<StudySession> = emptyList()) =
        DashboardCalculator.calculate(sessions, emptyList(), emptyList(), emptyList(), emptyList(), today, focus, ZoneOffset.UTC)

    @Test
    fun focusMinutesForTodayAndTotal() {
        val d = calc(listOf(focus(100, 1500), focus(100, 600), focus(99, 900)))
        assertEquals(35, d.focusTodayMinutes)
        assertEquals(50, d.focusTotalMinutes)
    }

    @Test
    fun focusDaysBuildAStreak() {
        val d = calc(listOf(focus(98, 1500), focus(99, 1500), focus(100, 1500)))
        assertEquals(3, d.streakDays)
    }

    @Test
    fun veryShortFocusDoesNotCountForTheStreak() {
        assertEquals(0, calc(listOf(focus(100, 300))).streakDays)
    }

    @Test
    fun plannerDaysAndFocusDaysCombine() {
        val planner = listOf(StudySession(subjectId = 1, dateEpochDay = 99, durationMinutes = 60, status = SessionStatus.DONE))
        val d = calc(listOf(focus(100, 1500)), planner)
        assertEquals(2, d.streakDays)
    }

    @Test
    fun plannerTotalsAreNotAffectedByFocus() {
        val planner = listOf(StudySession(subjectId = 1, dateEpochDay = 100, durationMinutes = 60, status = SessionStatus.DONE))
        val d = calc(listOf(focus(100, 1500)), planner)
        assertEquals(60, d.totalDoneMinutes)
        assertEquals(60, d.todayDoneMinutes)
    }
}
