package com.studypilot.app.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {
    @Test fun missingKeyFallsBackToSystem() = assertEquals(ThemeMode.SYSTEM, ThemeMode.fromKey(null))
    @Test fun unknownKeyFallsBackToSystem() = assertEquals(ThemeMode.SYSTEM, ThemeMode.fromKey("purple"))
    @Test fun lightKey() = assertEquals(ThemeMode.LIGHT, ThemeMode.fromKey("light"))
    @Test fun darkKey() = assertEquals(ThemeMode.DARK, ThemeMode.fromKey("dark"))
    @Test fun keysRoundTrip() = ThemeMode.entries.forEach { assertEquals(it, ThemeMode.fromKey(it.key)) }
}
