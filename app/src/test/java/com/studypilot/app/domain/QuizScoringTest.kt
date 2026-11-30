package com.studypilot.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizScoringTest {
    @Test
    fun percentRoundsAndHandlesZero() {
        assertEquals(75, QuizScoring.percent(3, 4))
        assertEquals(33, QuizScoring.percent(1, 3))
        assertEquals(100, QuizScoring.percent(5, 5))
        assertEquals(0, QuizScoring.percent(0, 0))
    }

    @Test
    fun validQuestionPasses() {
        assertTrue(QuizScoring.isValid(listOf("a", "b", "c", "d"), 2))
    }

    @Test
    fun blankOrDuplicateOptionsFail() {
        assertFalse(QuizScoring.isValid(listOf("a", "", "c", "d"), 0))
        assertFalse(QuizScoring.isValid(listOf("a", "A ", "c", "d"), 0))
    }

    @Test
    fun badCorrectIndexFails() {
        assertFalse(QuizScoring.isValid(listOf("a", "b", "c", "d"), 4))
        assertFalse(QuizScoring.isValid(listOf("a", "b", "c", "d"), -1))
    }
}
