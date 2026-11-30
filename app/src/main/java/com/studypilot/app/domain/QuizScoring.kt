package com.studypilot.app.domain

import kotlin.math.roundToInt

object QuizScoring {
    fun percent(score: Int, total: Int): Int =
        if (total <= 0) 0 else (score * 100.0 / total).roundToInt()

    fun isValid(options: List<String>, correctIndex: Int): Boolean {
        if (options.size != 4) return false
        if (correctIndex !in 0..3) return false
        val cleaned = options.map { it.trim() }
        if (cleaned.any { it.isEmpty() }) return false
        return cleaned.map { it.lowercase() }.toSet().size == 4
    }
}
