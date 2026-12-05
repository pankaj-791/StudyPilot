package com.studypilot.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockDecisionTest {
    private val marks = MarkSets(block = setOf("insta", "yt"), allow = setOf("dict"))
    private val exempt = setOf("launcher", "keyboard")

    @Test
    fun blockListBlocksOnlyListedApps() {
        assertTrue(BlockDecision.shouldBlock("insta", GuardMode.BLOCK_LIST, marks, exempt))
        assertFalse(BlockDecision.shouldBlock("chrome", GuardMode.BLOCK_LIST, marks, exempt))
    }

    @Test
    fun exemptAppsAreNeverBlockedEvenIfListed() {
        val m = MarkSets(block = setOf("launcher"), allow = emptySet())
        assertFalse(BlockDecision.shouldBlock("launcher", GuardMode.BLOCK_LIST, m, exempt))
    }

    @Test
    fun systemAppsAreAlwaysExempt() {
        val m = MarkSets(block = setOf("com.android.systemui", "com.android.settings"), allow = emptySet())
        assertFalse(BlockDecision.shouldBlock("com.android.systemui", GuardMode.BLOCK_LIST, m, emptySet()))
        assertFalse(BlockDecision.shouldBlock("com.android.settings", GuardMode.ALLOW_LIST, m, emptySet()))
    }

    @Test
    fun allowListBlocksEverythingNotAllowed() {
        assertTrue(BlockDecision.shouldBlock("chrome", GuardMode.ALLOW_LIST, marks, exempt))
        assertFalse(BlockDecision.shouldBlock("dict", GuardMode.ALLOW_LIST, marks, exempt))
    }

    @Test
    fun allowListStillSparesExemptApps() {
        assertFalse(BlockDecision.shouldBlock("keyboard", GuardMode.ALLOW_LIST, marks, exempt))
    }

    @Test
    fun nullOrEmptyPackageIsNeverBlocked() {
        assertFalse(BlockDecision.shouldBlock(null, GuardMode.ALLOW_LIST, marks, exempt))
        assertFalse(BlockDecision.shouldBlock("", GuardMode.ALLOW_LIST, marks, exempt))
    }

    @Test
    fun modeNamesParseWithSafeDefault() {
        assertEquals(GuardMode.ALLOW_LIST, GuardMode.fromName("ALLOW_LIST"))
        assertEquals(GuardMode.BLOCK_LIST, GuardMode.fromName("nonsense"))
        assertEquals(GuardMode.BLOCK_LIST, GuardMode.fromName(null))
    }

    @Test
    fun debounceIgnoresRepeatsInsideTheWindow() {
        val d = BlockDebounce(1000)
        assertTrue(d.allow("a", 5000))
        assertFalse(d.allow("a", 5500))
        assertTrue(d.allow("a", 6001))
    }

    @Test
    fun debounceTreatsDifferentAppsSeparately() {
        val d = BlockDebounce(1000)
        assertTrue(d.allow("a", 5000))
        assertTrue(d.allow("b", 5100))
    }
}
