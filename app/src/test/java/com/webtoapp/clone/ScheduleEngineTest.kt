package com.webtoapp.clone

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ScheduleEngineTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    private fun day(year: Int, month: Int, dayOfMonth: Int): Long {
        val calendar = java.util.Calendar.getInstance()
        calendar.clear()
        calendar.set(year, month - 1, dayOfMonth)
        return year * 1000L + calendar.get(java.util.Calendar.DAY_OF_YEAR)
    }

    private fun millis(year: Int, month: Int, dayOfMonth: Int, hour: Int, minute: Int): Long {
        val calendar = java.util.Calendar.getInstance()
        calendar.clear()
        calendar.set(year, month - 1, dayOfMonth, hour, minute)
        return calendar.timeInMillis
    }

    @Test
    fun onceModeStopsAfterFirstShow() {
        val schedule = ShowSchedule().apply { mode = ShowSchedule.MODE_ONCE }
        val state = ShowSchedule.State()
        val now = millis(2026, 3, 10, 12, 0)

        assertTrue(schedule.allowsNow(now, state))
        state.shownCount = 1
        assertFalse(schedule.allowsNow(now, state))
    }

    @Test
    fun intervalModeHonoursGap() {
        val schedule = ShowSchedule().apply {
            mode = ShowSchedule.MODE_INTERVAL
            intervalMinutes = 60
        }
        val state = ShowSchedule.State().apply { lastShownAt = millis(2026, 3, 10, 10, 0) }

        assertFalse(schedule.allowsNow(millis(2026, 3, 10, 10, 30), state))
        assertTrue(schedule.allowsNow(millis(2026, 3, 10, 11, 1), state))
    }

    @Test
    fun maxShowsAndPauseGateTheSchedule() {
        val schedule = ShowSchedule().apply { maxShows = 2 }
        val state = ShowSchedule.State().apply { shownCount = 2 }
        val now = millis(2026, 3, 10, 12, 0)

        assertFalse(schedule.allowsNow(now, state))
        state.shownCount = 1
        assertTrue(schedule.allowsNow(now, state))
        schedule.paused = true
        assertFalse(schedule.allowsNow(now, state))
    }

    @Test
    fun weekdayMaskAndTimeWindowGateTheSchedule() {
        val monday = millis(2026, 3, 9, 12, 0)
        val schedule = ShowSchedule().apply { weekdaysMask = 1 shl ShowSchedule.weekdayIndex(monday) }

        assertTrue(schedule.allowsNow(monday, ShowSchedule.State()))
        schedule.weekdaysMask = 1 shl ((ShowSchedule.weekdayIndex(monday) + 1) % 7)
        assertFalse(schedule.allowsNow(monday, ShowSchedule.State()))

        val windowed = ShowSchedule().apply {
            weekdaysMask = 0
            timeStartMinute = 9 * 60
            timeEndMinute = 17 * 60
        }
        assertTrue(windowed.allowsNow(millis(2026, 3, 9, 12, 0), ShowSchedule.State()))
        assertFalse(windowed.allowsNow(millis(2026, 3, 9, 20, 0), ShowSchedule.State()))

        val overnight = ShowSchedule().apply {
            timeStartMinute = 22 * 60
            timeEndMinute = 6 * 60
        }
        assertTrue(overnight.allowsNow(millis(2026, 3, 9, 23, 30), ShowSchedule.State()))
        assertTrue(overnight.allowsNow(millis(2026, 3, 9, 5, 30), ShowSchedule.State()))
        assertFalse(overnight.allowsNow(millis(2026, 3, 9, 12, 0), ShowSchedule.State()))
    }

    @Test
    fun dateRangeGatesTheSchedule() {
        val schedule = ShowSchedule().apply {
            startDay = day(2026, 3, 1)
            endDay = day(2026, 3, 31)
        }

        assertTrue(schedule.allowsNow(millis(2026, 3, 15, 12, 0), ShowSchedule.State()))
        assertFalse(schedule.allowsNow(millis(2026, 2, 15, 12, 0), ShowSchedule.State()))
        assertFalse(schedule.allowsNow(millis(2026, 4, 15, 12, 0), ShowSchedule.State()))
    }

    @Test
    fun networkTriggerHonoursReappearGuard() {
        val schedule = ShowSchedule().apply {
            showOnNoNetwork = true
            networkReappearMinutes = 30
        }
        val now = millis(2026, 3, 10, 12, 0)
        val state = ShowSchedule.State()

        assertTrue(schedule.networkAllows(now, state, 0L))
        assertFalse(schedule.networkAllows(now, state, now - 5 * 60 * 1000L))
        assertTrue(schedule.networkAllows(now, state, now - 31 * 60 * 1000L))

        schedule.showOnNoNetwork = false
        assertFalse(schedule.networkAllows(now, state, 0L))
    }

    @Test
    fun storePersistsCountAndLastShown() {
        val scope = "test_" + System.nanoTime()
        ShowSchedule.Store.recordShown(context, scope, 1000L)
        ShowSchedule.Store.recordShown(context, scope, 2000L)

        val state = ShowSchedule.Store.load(context, scope)
        assertEquals(2, state.shownCount)
        assertEquals(2000L, state.lastShownAt)

        ShowSchedule.Store.recordNetworkShown(context, scope, 3000L)
        assertEquals(3000L, ShowSchedule.Store.lastNetworkShownAt(context, scope))

        ShowSchedule.Store.reset(context, scope)
        assertEquals(0, ShowSchedule.Store.load(context, scope).shownCount)
    }

    @Test
    fun parseReadsRuntimeKeys() {
        val json = org.json.JSONObject(
            """
            {"mode":"INTERVAL","delaySeconds":5,"maxShows":3,"intervalMinutes":45,
             "startDay":2026001,"endDay":2026365,"weekdaysMask":5,"timeStartMinute":480,
             "timeEndMinute":1080,"paused":true,"showOnLaunch":false,"showOnNoNetwork":true,
             "networkDelaySeconds":4,"networkReappearMinutes":20}
            """.trimIndent()
        )
        val schedule = ShowSchedule.parse(json)

        assertEquals(ShowSchedule.MODE_INTERVAL, schedule.mode)
        assertEquals(5, schedule.delaySeconds)
        assertEquals(3, schedule.maxShows)
        assertEquals(45, schedule.intervalMinutes)
        assertEquals(5, schedule.weekdaysMask)
        assertEquals(480, schedule.timeStartMinute)
        assertEquals(1080, schedule.timeEndMinute)
        assertTrue(schedule.paused)
        assertFalse(schedule.showOnLaunch)
        assertTrue(schedule.showOnNoNetwork)
        assertEquals(4, schedule.networkDelaySeconds)
        assertEquals(20, schedule.networkReappearMinutes)
    }
}
