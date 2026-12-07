package com.studypilot.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RewardLogicTest {
    private fun stats(
        focusMinutes: Int = 0, sessions: Int = 0, clean: Int = 0,
        planner: Int = 0, streak: Int = 0, marked: Int = 0
    ) = RewardStats(focusMinutes, sessions, clean, planner, streak, marked)

    @Test
    fun xpAddsUpAllSources() {
        assertEquals(165, RewardLogic.xp(stats(focusMinutes = 100, sessions = 2, clean = 1, planner = 3)))
    }

    @Test
    fun noActivityGivesZeroXpAndLevelOne() {
        assertEquals(0, RewardLogic.xp(stats()))
        assertEquals(1, RewardLogic.level(0).level)
    }

    @Test
    fun levelsChangeAtSquareThresholds() {
        assertEquals(1, RewardLogic.level(99).level)
        assertEquals(2, RewardLogic.level(100).level)
        assertEquals(2, RewardLogic.level(399).level)
        assertEquals(3, RewardLogic.level(400).level)
        assertEquals(4, RewardLogic.level(900).level)
    }

    @Test
    fun levelProgressIsMeasuredInsideTheLevel() {
        val info = RewardLogic.level(250)
        assertEquals(2, info.level)
        assertEquals(150, info.xpIntoLevel)
        assertEquals(300, info.xpForNext)
        assertEquals(0.5f, info.fraction, 0.0001f)
    }

    @Test
    fun negativeXpIsTreatedAsZero() {
        assertEquals(1, RewardLogic.level(-50).level)
    }

    @Test
    fun achievementUnlocksExactlyAtTarget() {
        val before = RewardLogic.achievements(stats(sessions = 0)).first { it.id == "first_focus" }
        val after = RewardLogic.achievements(stats(sessions = 1)).first { it.id == "first_focus" }
        assertFalse(before.unlocked)
        assertTrue(after.unlocked)
    }

    @Test
    fun progressIsCappedAtTheTarget() {
        val a = RewardLogic.achievements(stats(sessions = 99)).first { it.id == "sessions_10" }
        assertTrue(a.unlocked)
        assertEquals(10, a.shownCurrent)
        assertEquals(1f, a.fraction, 0.0001f)
    }

    @Test
    fun partialProgressGivesAFraction() {
        val a = RewardLogic.achievements(stats(focusMinutes = 300)).first { it.id == "hours_10" }
        assertFalse(a.unlocked)
        assertEquals(0.5f, a.fraction, 0.0001f)
    }

    @Test
    fun buildCountsUnlockedAchievements() {
        val state = RewardLogic.build(stats(focusMinutes = 700, sessions = 12, marked = 3))
        val ids = state.achievements.filter { it.unlocked }.map { it.id }.toSet()
        assertEquals(setOf("first_focus", "sessions_10", "hours_10", "guard_rails"), ids)
        assertEquals(4, state.unlockedCount)
    }

    @Test
    fun cleanSessionHasNoBlockInsideItsWindow() {
        val windows = listOf(FocusWindow(1000, 2000, true))
        assertEquals(1, RewardLogic.cleanSessions(windows, listOf(BlockEvent(500, "a"), BlockEvent(2500, "a"))))
        assertEquals(0, RewardLogic.cleanSessions(windows, listOf(BlockEvent(1500, "a"))))
    }

    @Test
    fun blocksOnTheWindowEdgesCount() {
        val windows = listOf(FocusWindow(1000, 2000, true))
        assertEquals(0, RewardLogic.cleanSessions(windows, listOf(BlockEvent(1000, "a"))))
        assertEquals(0, RewardLogic.cleanSessions(windows, listOf(BlockEvent(2000, "a"))))
    }

    @Test
    fun unfinishedSessionsAreNeverClean() {
        val windows = listOf(FocusWindow(1000, 2000, false))
        assertEquals(0, RewardLogic.cleanSessions(windows, emptyList()))
    }
}
