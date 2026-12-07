package com.studypilot.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class BlockLogicTest {
    private val utc = ZoneId.of("UTC")
    private fun ms(text: String) = Instant.parse(text).toEpochMilli()

    @Test
    fun formatAndParseRoundTrip() {
        val e = BlockEvent(1234567890L, "com.example.app")
        assertEquals(e, BlockLogic.parse(BlockLogic.format(e)))
    }

    @Test
    fun parseRejectsBrokenLines() {
        assertNull(BlockLogic.parse(""))
        assertNull(BlockLogic.parse("abc"))
        assertNull(BlockLogic.parse("123|"))
        assertNull(BlockLogic.parse("|pkg"))
        assertNull(BlockLogic.parse("x|pkg"))
    }

    @Test
    fun trimKeepsTheNewestEvents() {
        val events = (1..10).map { BlockEvent(it.toLong(), "p") }
        val kept = BlockLogic.trim(events, 3)
        assertEquals(listOf(8L, 9L, 10L), kept.map { it.timeMs })
        assertEquals(events, BlockLogic.trim(events, 50))
    }

    @Test
    fun rangeStartsAtLocalMidnight() {
        val now = ms("2026-12-07T10:00:00Z")
        assertEquals(ms("2026-12-07T00:00:00Z"), BlockLogic.rangeStart(ReportRange.TODAY, now, utc))
        assertEquals(ms("2026-12-01T00:00:00Z"), BlockLogic.rangeStart(ReportRange.WEEK, now, utc))
        assertEquals(0L, BlockLogic.rangeStart(ReportRange.ALL, now, utc))
    }

    @Test
    fun summaryCountsPerAppMostBlockedFirst() {
        val events = listOf(
            BlockEvent(10, "b"), BlockEvent(11, "a"), BlockEvent(12, "b"),
            BlockEvent(13, "c"), BlockEvent(14, "a"), BlockEvent(15, "b")
        )
        val s = BlockLogic.summarize(events, 0, 100, utc)
        assertEquals(6, s.total)
        assertEquals(listOf("b", "a", "c"), s.perApp.map { it.packageName })
        assertEquals(listOf(3, 2, 1), s.perApp.map { it.count })
    }

    @Test
    fun equalCountsAreSortedByPackageName() {
        val events = listOf(BlockEvent(1, "z"), BlockEvent(2, "a"))
        val s = BlockLogic.summarize(events, 0, 100, utc)
        assertEquals(listOf("a", "z"), s.perApp.map { it.packageName })
    }

    @Test
    fun summaryRespectsTheTimeRangeEdges() {
        val events = listOf(BlockEvent(99, "a"), BlockEvent(100, "a"), BlockEvent(200, "a"), BlockEvent(201, "a"))
        val s = BlockLogic.summarize(events, 100, 200, utc)
        assertEquals(2, s.total)
    }

    @Test
    fun summaryGroupsByLocalDayAcrossMidnight() {
        val events = listOf(
            BlockEvent(ms("2026-12-06T23:59:00Z"), "a"),
            BlockEvent(ms("2026-12-07T00:01:00Z"), "a"),
            BlockEvent(ms("2026-12-07T09:00:00Z"), "b")
        )
        val s = BlockLogic.summarize(events, 0, ms("2026-12-08T00:00:00Z"), utc)
        assertEquals(2, s.perDay.size)
        assertEquals(listOf(1, 2), s.perDay.map { it.count })
        assertTrue(s.perDay[0].epochDay < s.perDay[1].epochDay)
    }

    @Test
    fun emptyLogGivesEmptySummary() {
        val s = BlockLogic.summarize(emptyList(), 0, 100, utc)
        assertEquals(0, s.total)
        assertTrue(s.perApp.isEmpty() && s.perDay.isEmpty())
    }
}
