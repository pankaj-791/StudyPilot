package com.studypilot.app.domain

import com.studypilot.app.data.Chapter
import com.studypilot.app.data.Exam
import com.studypilot.app.data.SessionStatus
import com.studypilot.app.data.StudySession
import com.studypilot.app.data.Subject
import com.studypilot.app.data.Topic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DashboardCalculatorTest {
    private val today = 100L
    private val physics = Subject(id = 1, name = "Physics", colorArgb = 0)

    private fun session(day: Long, minutes: Int = 60, status: Int = SessionStatus.PLANNED, id: Long = 0) =
        StudySession(id = id, subjectId = 1, dateEpochDay = day, durationMinutes = minutes, status = status)

    private fun calc(sessions: List<StudySession>, topics: List<Topic> = emptyList(), exams: List<Exam> = emptyList()) =
        DashboardCalculator.calculate(sessions, listOf(physics), listOf(Chapter(id = 1, subjectId = 1, name = "C")), topics, exams, today)

    @Test
    fun emptyDataGivesZeros() {
        val d = calc(emptyList())
        assertEquals(0, d.totalDoneMinutes)
        assertEquals(0, d.streakDays)
        assertNull(d.nextSession)
        assertNull(d.nextExam)
    }

    @Test
    fun streakCountsConsecutiveDaysEndingToday() {
        val sessions = listOf(98L, 99L, 100L).map { session(it, status = SessionStatus.DONE) }
        assertEquals(3, calc(sessions).streakDays)
    }

    @Test
    fun streakSurvivesUntilTodayEndsIfYesterdayWasDone() {
        val sessions = listOf(98L, 99L).map { session(it, status = SessionStatus.DONE) }
        assertEquals(2, calc(sessions).streakDays)
    }

    @Test
    fun streakBreaksAfterAMissedDay() {
        val sessions = listOf(97L, 99L, 100L).map { session(it, status = SessionStatus.DONE) }
        assertEquals(2, calc(sessions).streakDays)
    }

    @Test
    fun todayGoalAndCountsAreCalculated() {
        val sessions = listOf(
            session(100, 60, SessionStatus.DONE),
            session(100, 90),
            session(101, 30),
            session(99, 30)
        )
        val d = calc(sessions)
        assertEquals(150, d.todayPlannedMinutes)
        assertEquals(60, d.todayDoneMinutes)
        assertEquals(1, d.doneCount)
        assertEquals(2, d.pendingCount)
        assertEquals(1, d.missedCount)
    }

    @Test
    fun nextSessionIsTheEarliestUpcomingPlannedOne() {
        val sessions = listOf(session(102, id = 1), session(101, id = 2), session(99, id = 3))
        assertEquals(2L, calc(sessions).nextSession?.id)
    }

    @Test
    fun subjectProgressCountsCompletedTopics() {
        val topics = listOf(
            Topic(id = 1, chapterId = 1, name = "A", isCompleted = true),
            Topic(id = 2, chapterId = 1, name = "B")
        )
        val p = calc(emptyList(), topics).subjectProgress.single()
        assertEquals(1, p.completedTopics)
        assertEquals(2, p.totalTopics)
    }

    @Test
    fun nextExamIgnoresPastExams() {
        val exams = listOf(
            Exam(id = 1, subjectId = 1, name = "Old", dateEpochDay = 90),
            Exam(id = 2, subjectId = 1, name = "Soon", dateEpochDay = 105)
        )
        assertEquals("Soon", calc(emptyList(), exams = exams).nextExam?.name)
    }
}
