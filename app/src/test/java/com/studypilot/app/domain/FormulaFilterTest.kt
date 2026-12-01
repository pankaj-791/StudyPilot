package com.studypilot.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FormulaFilterTest {
    @Test
    fun blankQueryMatchesEverything() {
        assertTrue(FormulaFilter.matches("Ohm's law", "V = IR", "", "  "))
    }

    @Test
    fun matchesNameExpressionOrNotesIgnoringCase() {
        assertTrue(FormulaFilter.matches("Ohm's law", "V = IR", "", "OHM"))
        assertTrue(FormulaFilter.matches("Ohm's law", "V = IR", "", "ir"))
        assertTrue(FormulaFilter.matches("Ohm's law", "V = IR", "current times resistance", "RESISTANCE"))
    }

    @Test
    fun nonMatchingQueryFails() {
        assertFalse(FormulaFilter.matches("Ohm's law", "V = IR", "", "gas"))
    }

    @Test
    fun starterSetIsCompleteAndUnique() {
        val all = StarterFormulas.all
        assertTrue(all.isNotEmpty())
        assertTrue(all.all { it.name.isNotBlank() && it.expression.isNotBlank() })
        assertEquals(all.size, all.map { it.name }.toSet().size)
    }
}
