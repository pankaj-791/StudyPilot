package com.studypilot.app.domain

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import org.junit.Assert.assertEquals
import org.junit.Test

class NoteFormatterTest {
    @Test
    fun wrapSurroundsTheSelection() {
        val result = NoteFormatter.wrap(TextFieldValue("hello world", TextRange(0, 5)), "**")
        assertEquals("**hello** world", result.text)
        assertEquals(9, result.selection.start)
    }

    @Test
    fun wrapWithoutSelectionPutsCursorBetweenMarkers() {
        val result = NoteFormatter.wrap(TextFieldValue("ab", TextRange(1)), "*")
        assertEquals("a**b", result.text)
        assertEquals(2, result.selection.start)
    }

    @Test
    fun linePrefixIsAddedAndRemoved() {
        val added = NoteFormatter.toggleLinePrefix(TextFieldValue("one\ntwo", TextRange(5)), "- ")
        assertEquals("one\n- two", added.text)
        val removed = NoteFormatter.toggleLinePrefix(added, "- ")
        assertEquals("one\ntwo", removed.text)
    }

    @Test
    fun renderRemovesBoldAndItalicMarkers() {
        assertEquals("a b c", NoteFormatter.render("**a** *b* c").text)
    }

    @Test
    fun renderTurnsDashesIntoBullets() {
        assertEquals("•  item", NoteFormatter.render("- item").text)
    }

    @Test
    fun renderKeepsUnmatchedMarkersAsText() {
        assertEquals("**oops", NoteFormatter.render("**oops").text)
    }
}
