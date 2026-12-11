package com.webtoapp.clone

import org.json.JSONObject
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ScheduleOptionsTest {

    private fun millis(year: Int, month: Int, dayOfMonth: Int, hour: Int): Long {
        val calendar = java.util.Calendar.getInstance()
        calendar.clear()
        calendar.set(year, month - 1, dayOfMonth, hour, 0)
        return calendar.timeInMillis
    }

    @Test
    fun parsesOncePerDayAndMinLaunches() {
        val json = JSONObject()
            .put("oncePerDay", true)
            .put("minLaunches", 3)
        val schedule = ShowSchedule.parse(json)

        assertTrue(schedule.oncePerDay)
        assertTrue(schedule.minLaunches == 3)
    }

    @Test
    fun minLaunchesBlocksEarlyLaunches() {
        val schedule = ShowSchedule().apply { minLaunches = 3 }
        val state = ShowSchedule.State().apply { launches = 2 }
        val now = millis(2026, 5, 10, 12)

        assertFalse(schedule.allowsNow(now, state))

        state.launches = 3
        assertTrue(schedule.allowsNow(now, state))
    }

    @Test
    fun oncePerDayBlocksSecondShowSameDay() {
        val schedule = ShowSchedule().apply { oncePerDay = true }
        val state = ShowSchedule.State().apply {
            lastShownDay = ShowSchedule.epochDay(millis(2026, 5, 10, 9))
        }

        assertFalse(schedule.allowsNow(millis(2026, 5, 10, 20), state))
        assertTrue(schedule.allowsNow(millis(2026, 5, 11, 9), state))
    }
}
