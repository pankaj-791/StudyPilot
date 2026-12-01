package com.studypilot.app.domain

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormulaSymbolsTest {
    @Test
    fun insertsAtCursor() {
        val r = FormulaSymbols.insert(TextFieldValue("ab", TextRange(1)), "²", 50)
        assertEquals("a²b", r.text)
        assertEquals(2, r.selection.start)
    }

    @Test
    fun replacesSelectedText() {
        val r = FormulaSymbols.insert(TextFieldValue("a+b", TextRange(1, 2)), "×", 50)
        assertEquals("a×b", r.text)
    }

    @Test
    fun respectsMaximumLength() {
        val before = TextFieldValue("abc", TextRange(3))
        val r = FormulaSymbols.insert(before, "π", 3)
        assertEquals("abc", r.text)
    }

    @Test
    fun symbolListsAreCleanAndUnique() {
        val all = FormulaSymbols.operators + FormulaSymbols.powers + FormulaSymbols.greek
        assertTrue(all.all { it.isNotBlank() })
        assertEquals(all.size, all.toSet().size)
    }
}
