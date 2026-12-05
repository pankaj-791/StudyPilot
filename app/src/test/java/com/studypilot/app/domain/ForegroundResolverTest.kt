package com.studypilot.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ForegroundResolverTest {
    private fun ev(pkg: String, type: Int, t: Long) = UsageEvent(pkg, type, t)

    @Test
    fun startsWithNoApp() {
        assertNull(ForegroundResolver().current)
    }

    @Test
    fun latestResumedAppIsInFront() {
        val r = ForegroundResolver()
        r.feed(ev("a", ForegroundResolver.RESUMED, 1))
        assertEquals("a", r.current)
        r.feed(ev("b", ForegroundResolver.RESUMED, 2))
        assertEquals("b", r.current)
    }

    @Test
    fun pausingAnOlderAppDoesNotHideTheNewOne() {
        val r = ForegroundResolver()
        r.feed(ev("a", ForegroundResolver.RESUMED, 1))
        r.feed(ev("b", ForegroundResolver.RESUMED, 2))
        r.feed(ev("a", ForegroundResolver.PAUSED, 2))
        assertEquals("b", r.current)
    }

    @Test
    fun pausingTheFrontAppClearsIt() {
        val r = ForegroundResolver()
        r.feed(ev("a", ForegroundResolver.RESUMED, 1))
        r.feed(ev("a", ForegroundResolver.PAUSED, 2))
        assertNull(r.current)
    }

    @Test
    fun unknownEventTypesAreIgnored() {
        val r = ForegroundResolver()
        r.feed(ev("a", ForegroundResolver.RESUMED, 1))
        r.feed(ev("b", 15, 2))
        assertEquals("a", r.current)
    }

    @Test
    fun replayingRecentEventsGivesTheSameResult() {
        val r = ForegroundResolver()
        val events = listOf(
            ev("a", ForegroundResolver.RESUMED, 1),
            ev("a", ForegroundResolver.PAUSED, 2),
            ev("b", ForegroundResolver.RESUMED, 2)
        )
        events.forEach { r.feed(it) }
        events.drop(1).forEach { r.feed(it) }
        assertEquals("b", r.current)
    }
}
