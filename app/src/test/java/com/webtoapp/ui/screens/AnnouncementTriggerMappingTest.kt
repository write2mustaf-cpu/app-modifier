package com.webtoapp.ui.screens

import com.webtoapp.data.model.Announcement
import com.webtoapp.data.model.AnnouncementTemplateType
import com.webtoapp.data.model.AnnouncementWindow
import com.webtoapp.data.model.ShowFrequency
import com.webtoapp.data.model.ShowSchedule
import com.webtoapp.data.model.WindowTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnnouncementTriggerMappingTest {

    @Test
    fun everyTriggerControlLandsInTheExportedSchedule() {
        val announcement = Announcement()
            .withTriggers(onLaunch = false, onNoNetwork = true, intervalMinutes = 15, includeLaunch = true)

        assertEquals(ShowFrequency.INTERVAL, announcement.schedule.mode)
        assertEquals(15, announcement.schedule.intervalMinutes)
        assertFalse(announcement.schedule.showOnLaunch)
        assertTrue(announcement.schedule.showOnNoNetwork)
        assertTrue(announcement.schedule.bypassIntervalOnLaunch)
    }

    @Test
    fun onceChipSwitchesTheScheduleToOnce() {
        val announcement = Announcement().withTriggers(once = true, intervalMinutes = 0)

        assertEquals(ShowFrequency.ONCE, announcement.schedule.mode)
        assertEquals(0, announcement.schedule.intervalMinutes)
    }

    @Test
    fun everyLaunchChipRestoresTheDefaultMode() {
        val announcement = Announcement().withTriggers(once = false, intervalMinutes = 0)

        assertEquals(ShowFrequency.EVERY_LAUNCH, announcement.schedule.mode)
    }

    @Test
    fun advancedEditorChangesAreMirroredIntoTheTriggerControls() {
        val schedule = ShowSchedule(
            mode = ShowFrequency.INTERVAL,
            intervalMinutes = 30,
            showOnLaunch = false,
            showOnNoNetwork = true,
            bypassIntervalOnLaunch = true,
            delaySeconds = 4,
            maxShows = 6
        )

        val announcement = Announcement().withSchedule(schedule)

        assertEquals(30, announcement.triggerIntervalMinutes)
        assertFalse(announcement.triggerOnLaunch)
        assertTrue(announcement.triggerOnNoNetwork)
        assertTrue(announcement.triggerIntervalIncludeLaunch)
        assertEquals(4, announcement.schedule.delaySeconds)
        assertEquals(6, announcement.schedule.maxShows)
    }

    @Test
    fun leavingIntervalModeClearsTheIntervalMirror() {
        val schedule = ShowSchedule(mode = ShowFrequency.ONCE, intervalMinutes = 30)

        val announcement = Announcement().withSchedule(schedule)

        assertEquals(0, announcement.triggerIntervalMinutes)
        assertEquals(ShowFrequency.ONCE, announcement.schedule.mode)
    }

    @Test
    fun darkTemplateSwitchesTheWindowThemeAndDropsCustomColors() {
        val announcement = Announcement(
            window = AnnouncementWindow(background = "#FFFFFF", textColor = "#000000")
        ).withTemplate(AnnouncementTemplateType.DARK)

        assertEquals(WindowTheme.DARK, announcement.window.theme)
        assertEquals(null, announcement.window.background)
        assertEquals(null, announcement.window.textColor)
        assertEquals(AnnouncementTemplateType.DARK, announcement.template)
    }

    @Test
    fun minimalTemplateSwitchesBackToTheLightTheme() {
        val announcement = Announcement(
            template = AnnouncementTemplateType.DARK,
            window = AnnouncementWindow(theme = WindowTheme.DARK)
        ).withTemplate(AnnouncementTemplateType.MINIMAL)

        assertEquals(WindowTheme.LIGHT, announcement.window.theme)
    }

    @Test
    fun triggerRoundTripIsStable() {
        val once = Announcement().withTriggers(once = true)
        val again = once.withTriggers()

        assertEquals(once, again)
    }
}
