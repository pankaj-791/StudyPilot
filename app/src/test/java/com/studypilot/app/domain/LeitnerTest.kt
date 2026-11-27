package com.studypilot.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LeitnerTest {
    @Test
    fun knowingMovesUpOneBox() {
        val r = Leitner.next(0, true, 100)
        assertEquals(1, r.box)
        assertEquals(102L, r.dueEpochDay)
    }

    @Test
    fun knowingTopBoxStaysAtTop() {
        val r = Leitner.next(Leitner.MAX_BOX, true, 100)
        assertEquals(Leitner.MAX_BOX, r.box)
        assertEquals(116L, r.dueEpochDay)
    }

    @Test
    fun missingResetsToFirstBoxAndComesBackTomorrow() {
        val r = Leitner.next(3, false, 100)
        assertEquals(0, r.box)
        assertEquals(101L, r.dueEpochDay)
    }

    @Test
    fun dueRules() {
        assertTrue(Leitner.isDue(100, 100))
        assertTrue(Leitner.isDue(99, 100))
        assertFalse(Leitner.isDue(101, 100))
    }
}
