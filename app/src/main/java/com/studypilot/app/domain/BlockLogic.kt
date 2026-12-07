package com.studypilot.app.domain

import java.time.Instant
import java.time.ZoneId

data class BlockEvent(val timeMs: Long, val packageName: String)

data class AppCount(val packageName: String, val count: Int)

data class DayCount(val epochDay: Long, val count: Int)

data class BlockSummary(val total: Int, val perApp: List<AppCount>, val perDay: List<DayCount>)

enum class ReportRange { TODAY, WEEK, ALL }

object BlockLogic {
    fun format(event: BlockEvent): String = "${event.timeMs}|${event.packageName}"

    fun parse(line: String): BlockEvent? {
        val i = line.indexOf('|')
        if (i <= 0 || i == line.length - 1) return null
        val time = line.substring(0, i).toLongOrNull() ?: return null
        val pkg = line.substring(i + 1).trim()
        if (pkg.isEmpty()) return null
        return BlockEvent(time, pkg)
    }

    fun trim(events: List<BlockEvent>, max: Int): List<BlockEvent> =
        if (events.size <= max) events else events.takeLast(max)

    fun rangeStart(range: ReportRange, nowMs: Long, zone: ZoneId): Long {
        val today = Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDate()
        return when (range) {
            ReportRange.TODAY -> today.atStartOfDay(zone).toInstant().toEpochMilli()
            ReportRange.WEEK -> today.minusDays(6).atStartOfDay(zone).toInstant().toEpochMilli()
            ReportRange.ALL -> 0L
        }
    }

    fun summarize(events: List<BlockEvent>, fromMs: Long, toMs: Long, zone: ZoneId): BlockSummary {
        val inRange = events.filter { it.timeMs in fromMs..toMs }
        val perApp = inRange.groupingBy { it.packageName }.eachCount()
            .map { AppCount(it.key, it.value) }
            .sortedWith(compareByDescending<AppCount> { it.count }.thenBy { it.packageName })
        val perDay = inRange
            .groupingBy { Instant.ofEpochMilli(it.timeMs).atZone(zone).toLocalDate().toEpochDay() }
            .eachCount()
            .map { DayCount(it.key, it.value) }
            .sortedBy { it.epochDay }
        return BlockSummary(inRange.size, perApp, perDay)
    }
}
