package com.studypilot.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StrictLogicTest {
    @Test
    fun lockedOnlyWhenStrictAndGuardRunningAndNotUnlocked() {
        assertTrue(StrictLogic.isLocked(true, true, false))
        assertFalse(StrictLogic.isLocked(false, true, false))
        assertFalse(StrictLogic.isLocked(true, false, false))
        assertFalse(StrictLogic.isLocked(true, true, true))
    }

    @Test
    fun settingsAndInstallerAreExtraBlocked() {
        assertTrue(StrictLogic.extraBlocked("com.android.settings"))
        assertTrue(StrictLogic.extraBlocked("com.google.android.packageinstaller"))
        assertFalse(StrictLogic.extraBlocked("com.android.chrome"))
    }

    @Test
    fun phraseIgnoresCaseAndSpaces() {
        assertTrue(StrictLogic.phraseMatches("UNLOCK"))
        assertTrue(StrictLogic.phraseMatches("  unlock "))
        assertFalse(StrictLogic.phraseMatches("unlock now"))
        assertFalse(StrictLogic.phraseMatches(""))
    }

    @Test
    fun cooldownRoundsUpAndNeverGoesNegative() {
        assertEquals(30, StrictLogic.cooldownLeftSeconds(1000, 31000 - 500))
        assertEquals(0, StrictLogic.cooldownLeftSeconds(5000, 5000))
        assertEquals(0, StrictLogic.cooldownLeftSeconds(9000, 5000))
    }

    @Test
    fun cannotConfirmBeforeCooldownStarted() {
        assertFalse(StrictLogic.canConfirm("UNLOCK", 100000, 0))
    }

    @Test
    fun cannotConfirmDuringCooldown() {
        assertFalse(StrictLogic.canConfirm("UNLOCK", 50000, 60000))
    }

    @Test
    fun cannotConfirmWithWrongPhraseAfterCooldown() {
        assertFalse(StrictLogic.canConfirm("let me out", 70000, 60000))
    }

    @Test
    fun confirmsWithPhraseAfterCooldown() {
        assertTrue(StrictLogic.canConfirm("unlock", 60000, 60000))
    }
}
