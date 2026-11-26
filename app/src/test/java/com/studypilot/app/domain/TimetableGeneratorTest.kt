package com.studypilot.app.domain

import com.studypilot.app.data.Exam
import com.studypilot.app.data.Subject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TimetableGeneratorTest {
    private val physics = Subject(id = 1, name = "Physics", colorArgb = 0, difficulty = 2)
    private val art = Subject(id = 2, name = "Art", colorArgb = 0, difficulty = 0)

    @Test
    fun noSubjectsGivesEmptyPlan() {
        val plan = TimetableGenerator.generate(emptyList(), emptyList(), emptyList(), 100, 7, 180)
        assertTrue(plan.isEmpty())
    }

    @Test
    fun everyDayUsesTheFullDailyTime() {
        val plan = TimetableGenerator.generate(listOf(physics, art), emptyList(), emptyList(), 100, 7, 180)
        for (day in 100L until 107L) {
            assertEquals(180, plan.filter { it.dateEpochDay == day }.sumOf { it.durationMinutes })
        }
    }

    @Test
    fun hardSubjectWithNearExamGetsMoreTime() {
        val exam = Exam(id = 1, subjectId = 1, name = "Final", dateEpochDay = 105)
        val plan = TimetableGenerator.generate(listOf(physics, art), emptyList(), listOf(exam), 100, 7, 180)
        val physicsMinutes = plan.filter { it.subjectId == 1L }.sumOf { it.durationMinutes }
        val artMinutes = plan.filter { it.subjectId == 2L }.sumOf { it.durationMinutes }
        assertTrue(physicsMinutes > artMinutes)
    }

    @Test
    fun revisionUsesCompletedTopicsAndStudyUsesPendingOnes() {
        val topics = listOf(
            PlanTopic(id = 10, subjectId = 1, isCompleted = true),
            PlanTopic(id = 11, subjectId = 1, isCompleted = false)
        )
        val plan = TimetableGenerator.generate(listOf(physics), topics, emptyList(), 100, 3, 180)
        assertTrue(plan.any { it.isRevision })
        assertTrue(plan.filter { it.isRevision }.all { it.topicId == 10L })
        assertTrue(plan.filter { !it.isRevision }.all { it.topicId == 11L })
    }

    @Test
    fun sessionsStayInsideThePlanningWindow() {
        val plan = TimetableGenerator.generate(listOf(physics, art), emptyList(), emptyList(), 100, 5, 120)
        assertTrue(plan.all { it.dateEpochDay in 100L..104L })
    }
}
