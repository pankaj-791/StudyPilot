package com.studypilot.app.domain

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.sp

object NoteFormatter {
    fun wrap(value: TextFieldValue, marker: String): TextFieldValue {
        val start = minOf(value.selection.start, value.selection.end)
        val end = maxOf(value.selection.start, value.selection.end)
        val text = value.text
        val newText = text.substring(0, start) + marker + text.substring(start, end) + marker + text.substring(end)
        val cursor = if (start == end) start + marker.length else end + 2 * marker.length
        return TextFieldValue(newText, TextRange(cursor))
    }

    fun toggleLinePrefix(value: TextFieldValue, prefix: String): TextFieldValue {
        val text = value.text
        val pos = minOf(value.selection.start, value.selection.end)
        val lineStart = text.lastIndexOf('\n', pos - 1) + 1
        return if (text.startsWith(prefix, lineStart)) {
            TextFieldValue(text.removeRange(lineStart, lineStart + prefix.length), TextRange(maxOf(lineStart, pos - prefix.length)))
        } else {
            TextFieldValue(text.substring(0, lineStart) + prefix + text.substring(lineStart), TextRange(pos + prefix.length))
        }
    }

    fun render(text: String): AnnotatedString = buildAnnotatedString {
        text.lines().forEachIndexed { index, line ->
            if (index > 0) append("\n")
            when {
                line.startsWith("# ") -> {
                    pushStyle(SpanStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold))
                    appendInline(line.removePrefix("# "))
                    pop()
                }
                line.startsWith("- ") -> {
                    append("•  ")
                    appendInline(line.removePrefix("- "))
                }
                else -> appendInline(line)
            }
        }
    }

    private fun AnnotatedString.Builder.appendInline(line: String) {
        var i = 0
        while (i < line.length) {
            val bold = line.startsWith("**", i)
            val marker = if (bold) "**" else if (line[i] == '*') "*" else null
            if (marker != null) {
                val end = line.indexOf(marker, i + marker.length)
                if (end > i + marker.length) {
                    val style = if (bold) SpanStyle(fontWeight = FontWeight.Bold) else SpanStyle(fontStyle = FontStyle.Italic)
                    pushStyle(style)
                    append(line.substring(i + marker.length, end))
                    pop()
                    i = end + marker.length
                    continue
                }
            }
            append(line[i])
            i++
        }
    }
}
