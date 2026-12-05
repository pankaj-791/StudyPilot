package com.studypilot.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppPickerLogicTest {
    private val apps = listOf(
        AppEntry("com.google.android.youtube", "YouTube"),
        AppEntry("com.android.chrome", "Chrome"),
        AppEntry("com.instagram.android", "Instagram"),
        AppEntry("com.example.dict", "dictionary")
    )
    private val none = MarkSets(emptySet(), emptySet())

    @Test
    fun emptyQueryReturnsEverything() {
        assertEquals(apps, AppPickerLogic.filter(apps, "  "))
    }

    @Test
    fun searchIgnoresCaseAndMatchesLabel() {
        assertEquals(listOf("YouTube"), AppPickerLogic.filter(apps, "youtu").map { it.label })
    }

    @Test
    fun searchAlsoMatchesPackageName() {
        assertEquals(listOf("Chrome"), AppPickerLogic.filter(apps, "android.chrome").map { it.label })
    }

    @Test
    fun noMatchGivesEmptyList() {
        assertTrue(AppPickerLogic.filter(apps, "zzz").isEmpty())
    }

    @Test
    fun blockMarksTheApp() {
        val m = AppPickerLogic.setMark(none, "a", AppMark.BLOCK)
        assertEquals(AppMark.BLOCK, m.markOf("a"))
    }

    @Test
    fun switchingToAllowRemovesFromBlock() {
        val m = AppPickerLogic.setMark(AppPickerLogic.setMark(none, "a", AppMark.BLOCK), "a", AppMark.ALLOW)
        assertEquals(AppMark.ALLOW, m.markOf("a"))
        assertTrue(m.block.isEmpty())
    }

    @Test
    fun neutralClearsBothLists() {
        val m = AppPickerLogic.setMark(AppPickerLogic.setMark(none, "a", AppMark.ALLOW), "a", AppMark.NONE)
        assertEquals(AppMark.NONE, m.markOf("a"))
        assertTrue(m.allow.isEmpty() && m.block.isEmpty())
    }

    @Test
    fun suggestionsOnlyAddInstalledApps() {
        val m = AppPickerLogic.addSuggested(none, apps)
        assertEquals(setOf("com.google.android.youtube", "com.instagram.android"), m.block)
    }

    @Test
    fun suggestionsNeverOverrideAnAllowedApp() {
        val start = AppPickerLogic.setMark(none, "com.google.android.youtube", AppMark.ALLOW)
        val m = AppPickerLogic.addSuggested(start, apps)
        assertEquals(AppMark.ALLOW, m.markOf("com.google.android.youtube"))
        assertEquals(setOf("com.instagram.android"), m.block)
    }

    @Test
    fun filterByMarkShowsOnlyThatList() {
        val m = AppPickerLogic.setMark(none, "com.android.chrome", AppMark.BLOCK)
        assertEquals(listOf("Chrome"), AppPickerLogic.filterByMark(apps, m, AppMark.BLOCK).map { it.label })
        assertEquals(apps, AppPickerLogic.filterByMark(apps, m, null))
    }

    @Test
    fun sortingIgnoresCase() {
        val sorted = AppPickerLogic.sortedAlphabetically(apps).map { it.label }
        assertEquals(listOf("Chrome", "dictionary", "Instagram", "YouTube"), sorted)
    }
}
