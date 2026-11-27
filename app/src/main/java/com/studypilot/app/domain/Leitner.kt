package com.studypilot.app.domain

object Leitner {
    const val MAX_BOX = 4
    private val intervals = intArrayOf(1, 2, 4, 8, 16)

    class Result(val box: Int, val dueEpochDay: Long)

    fun next(box: Int, knewIt: Boolean, today: Long): Result {
        val newBox = if (knewIt) minOf(box.coerceAtLeast(0) + 1, MAX_BOX) else 0
        return Result(newBox, today + intervals[newBox])
    }

    fun isDue(dueEpochDay: Long, today: Long): Boolean = dueEpochDay <= today
}
