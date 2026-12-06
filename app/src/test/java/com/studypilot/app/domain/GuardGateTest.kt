package com.studypilot.app.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GuardGateTest {
    @Test
    fun activeWhenEnabledRunningAndInFocusPhase() {
        assertTrue(GuardGate.focusGuardActive(true, true, true))
    }

    @Test
    fun inactiveWhenSwitchedOff() {
        assertFalse(GuardGate.focusGuardActive(false, true, true))
    }

    @Test
    fun inactiveWhenPausedOrWaiting() {
        assertFalse(GuardGate.focusGuardActive(true, false, true))
    }

    @Test
    fun inactiveDuringBreaks() {
        assertFalse(GuardGate.focusGuardActive(true, true, false))
    }
}
