package com.webtoapp.clone.modder

import com.webtoapp.core.appmodifier.AppModifyConfig
import com.webtoapp.core.appmodifier.ButtonDayGroup
import com.webtoapp.core.appmodifier.ButtonDesign
import com.webtoapp.core.appmodifier.ButtonSchedule
import com.webtoapp.core.appmodifier.CloneConfigBuilder
import com.webtoapp.core.appmodifier.InstalledAppInfo
import com.webtoapp.core.appmodifier.ModderSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ModderScheduleTest {

    private fun model(schedule: ButtonSchedule) = AppModifyConfig(
        originalApp = InstalledAppInfo(
            packageName = "com.example.target",
            appName = "Target",
            versionName = "1.0",
            versionCode = 1L,
            icon = null,
            apkPath = "/data/app/base.apk",
            isSystemApp = false,
            installedTime = 0L,
            updatedTime = 0L,
            apkSize = 1024L
        ),
        newAppName = "Clone",
        floatingButtonEnabled = true,
        buttonDesign = ButtonDesign(text = "AI"),
        modder = ModderSpec(schedule = schedule)
    )

    private fun config(schedule: ButtonSchedule) =
        ModderConfig.parse(CloneConfigBuilder.modderJson(model(schedule)))!!

    private fun calendar(dayOfWeek: Int, hour: Int): Calendar =
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, dayOfWeek)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 0)
        }

    @Test
    fun aDisabledScheduleAlwaysAllows() {
        val schedule = ButtonSchedule(enabled = false, startHour = 0, endHour = 0)

        assertTrue(schedule.allows(Calendar.MONDAY, 3))
        assertTrue(ModderSchedule.isActive(config(schedule), calendar(Calendar.MONDAY, 3)))
    }

    @Test
    fun theWindowIsHalfOpen() {
        val schedule = ButtonSchedule(enabled = true, startHour = 8, endHour = 22)

        assertFalse(schedule.allows(Calendar.MONDAY, 7))
        assertTrue(schedule.allows(Calendar.MONDAY, 8))
        assertTrue(schedule.allows(Calendar.MONDAY, 21))
        assertFalse(schedule.allows(Calendar.MONDAY, 22))
    }

    @Test
    fun anOvernightWindowWrapsPastMidnight() {
        val schedule = ButtonSchedule(enabled = true, startHour = 22, endHour = 6)

        assertTrue(schedule.allows(Calendar.MONDAY, 23))
        assertTrue(schedule.allows(Calendar.MONDAY, 5))
        assertFalse(schedule.allows(Calendar.MONDAY, 12))
    }

    @Test
    fun weekdaysExcludeTheWeekend() {
        val schedule = ButtonSchedule(enabled = true, startHour = 0, endHour = 23, days = ButtonDayGroup.WEEKDAYS)

        assertTrue(schedule.allows(Calendar.MONDAY, 10))
        assertTrue(schedule.allows(Calendar.FRIDAY, 10))
        assertFalse(schedule.allows(Calendar.SATURDAY, 10))
        assertFalse(schedule.allows(Calendar.SUNDAY, 10))
    }

    @Test
    fun weekendExcludesTheWeekdays() {
        val schedule = ButtonSchedule(enabled = true, startHour = 0, endHour = 23, days = ButtonDayGroup.WEEKEND)

        assertTrue(schedule.allows(Calendar.SATURDAY, 10))
        assertTrue(schedule.allows(Calendar.SUNDAY, 10))
        assertFalse(schedule.allows(Calendar.TUESDAY, 10))
    }

    @Test
    fun theRuntimeAgreesWithTheModel() {
        val schedule = ButtonSchedule(enabled = true, startHour = 9, endHour = 17, days = ButtonDayGroup.WEEKDAYS)
        val parsed = config(schedule)

        assertTrue(ModderSchedule.isActive(parsed, calendar(Calendar.WEDNESDAY, 12)))
        assertFalse(ModderSchedule.isActive(parsed, calendar(Calendar.WEDNESDAY, 18)))
        assertFalse(ModderSchedule.isActive(parsed, calendar(Calendar.SATURDAY, 12)))
    }

    @Test
    fun theScheduleSurvivesTheExportPath() {
        val parsed = config(
            ButtonSchedule(enabled = true, startHour = 7, endHour = 19, days = ButtonDayGroup.WEEKEND)
        )

        assertTrue(parsed.scheduleEnabled)
        assertEquals(7, parsed.scheduleStartHour)
        assertEquals(19, parsed.scheduleEndHour)
        assertEquals(ButtonDayGroup.WEEKEND.mask, parsed.scheduleDaysMask)
    }

    @Test
    fun aMissingScheduleBlockKeepsTheButtonAlwaysVisible() {
        val parsed = ModderConfig.parse("""{"enabled":true,"allActivities":true}""")!!

        assertFalse(parsed.scheduleEnabled)
        assertTrue(ModderSchedule.isActive(parsed, calendar(Calendar.SUNDAY, 4)))
    }
}
