package com.webtoapp.core.appmodifier.inject

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityFilterTest {

    private val activities = listOf(
        TargetActivity("com.example.MainActivity", "com.example.MainActivity", launcher = true),
        TargetActivity("com.example.SettingsActivity", "com.example.SettingsActivity"),
        TargetActivity("com.google.android.gms.PayActivity", "com.google.android.gms.PayActivity", libraryOwned = true),
        TargetActivity("com.example.HomeActivity", "com.example.HomeAlias", aliasOf = "com.example.HomeActivity")
    )

    @Test
    fun anEmptyQueryKeepsEverythingThatPassesTheLibrarySwitch() {
        assertEquals(4, ActivityFilter.filter(activities, "", hideLibrary = false).size)
        assertEquals(3, ActivityFilter.filter(activities, "", hideLibrary = true).size)
    }

    @Test
    fun searchMatchesShortNameAndFullClassName() {
        assertEquals(
            listOf("com.example.SettingsActivity"),
            ActivityFilter.filter(activities, "settings", hideLibrary = true).map { it.className }
        )
        assertEquals(
            listOf("com.example.SettingsActivity"),
            ActivityFilter.filter(activities, "example.settings", hideLibrary = true).map { it.className }
        )
    }

    @Test
    fun searchIsCaseInsensitiveAndIgnoresSurroundingSpaces() {
        assertEquals(
            listOf("com.example.MainActivity"),
            ActivityFilter.filter(activities, "  MAIN ", hideLibrary = true).map { it.className }
        )
    }

    @Test
    fun theLibrarySwitchHidesForeignActivities() {
        val all = ActivityFilter.filter(activities, "Activity", hideLibrary = false)
        assertTrue(all.any { it.libraryOwned })
        assertTrue(ActivityFilter.filter(activities, "Activity", hideLibrary = true).none { it.libraryOwned })
    }

    @Test
    fun togglingAddsAndRemovesTheSameClass() {
        val once = ActivityFilter.toggle(emptySet(), "com.example.MainActivity")
        assertEquals(setOf("com.example.MainActivity"), once)
        assertTrue(ActivityFilter.toggle(once, "com.example.MainActivity").isEmpty())
    }

    @Test
    fun defaultsPreselectTheLauncherScreenOnly() {
        assertEquals(listOf("com.example.MainActivity"), ActivityFilter.defaults(activities))
    }

    @Test
    fun selectableReturnsTheVisibleClassesInOrder() {
        assertEquals(
            listOf("com.example.MainActivity", "com.example.SettingsActivity"),
            ActivityFilter.selectable(activities.take(2))
        )
    }
}
