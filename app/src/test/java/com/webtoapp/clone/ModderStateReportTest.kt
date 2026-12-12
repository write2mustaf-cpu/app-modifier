package com.webtoapp.clone

import android.app.Activity
import android.app.Application
import android.view.ViewGroup
import androidx.test.core.app.ApplicationProvider
import com.webtoapp.clone.modder.ModderConfig
import com.webtoapp.clone.modder.ModderDiagnostics
import com.webtoapp.clone.modder.ModderLock
import com.webtoapp.clone.modder.ModderOverlayHost
import com.webtoapp.clone.modder.ModderSchedule
import com.webtoapp.core.appmodifier.ActionSpec
import com.webtoapp.core.appmodifier.ActionType
import com.webtoapp.core.appmodifier.AppModifyConfig
import com.webtoapp.core.appmodifier.ButtonDesign
import com.webtoapp.core.appmodifier.ButtonSchedule
import com.webtoapp.core.appmodifier.CloneConfigBuilder
import com.webtoapp.core.appmodifier.GestureEvent
import com.webtoapp.core.appmodifier.InstalledAppInfo
import com.webtoapp.core.appmodifier.ModderSpec
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSettings
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ModderStateReportTest {

    private val application: Application = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        CloneActivityRouter.resetForTest()
        ModderOverlayHost.hide()
        ModderLock.resetForTest()
    }

    @After
    fun tearDown() {
        ModderOverlayHost.hide()
        CloneActivityRouter.resetForTest()
    }

    private fun model(schedule: ButtonSchedule = ButtonSchedule()) = AppModifyConfig(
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
        targetActivities = listOf(Activity::class.java.name),
        buttonDesign = ButtonDesign(text = "AI"),
        modder = ModderSpec(
            events = mapOf(GestureEvent.TAP to listOf(ActionSpec(ActionType.MENU))),
            schedule = schedule
        )
    )

    private fun install(config: AppModifyConfig) {
        val cloneConfig = CloneConfig.parse(CloneConfigBuilder.buildJson(config))!!
        val modder = ModderConfig.parse(CloneConfigBuilder.modderJson(config))!!
        CloneActivityRouter.installWith(application, cloneConfig, modder)
    }

    private fun calendar(dayOfWeek: Int, hour: Int): Calendar = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_WEEK, dayOfWeek)
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, 0)
    }

    @Test
    fun theDescriptionSaysWhetherTheWindowIsOpenNow() {
        val config = ModderConfig().apply {
            scheduleEnabled = true
            scheduleStartHour = 8
            scheduleEndHour = 22
        }

        assertTrue(ModderSchedule.describe(config, calendar(Calendar.MONDAY, 12)).contains("داخل النافذة"))
        assertTrue(ModderSchedule.describe(config, calendar(Calendar.MONDAY, 3)).contains("خارج النافذة"))
        assertTrue(
            ModderSchedule.describe(ModderConfig(), calendar(Calendar.MONDAY, 3))
                .contains("غير مجدول")
        )
    }

    @Test
    fun theReportCarriesTheLiveButtonState() {
        install(model())

        val report = ModderDiagnostics.report(application)

        assertTrue("the report must explain the button state", report.contains("حالة الزر الآن"))
        assertTrue(report.contains("الجدول:"))
        assertTrue(report.contains("نافذة عائمة="))
        assertTrue(report.contains("قفل="))
    }

    @Test
    fun theReportBlamesTheScheduleWhenItIsOutsideTheWindow() {
        val now = Calendar.getInstance()
        val closedHour = (now.get(Calendar.HOUR_OF_DAY) + 2) % 24
        install(
            model(
                ButtonSchedule(
                    enabled = true,
                    startHour = closedHour,
                    endHour = (closedHour + 1) % 24
                )
            )
        )

        val report = ModderDiagnostics.report(application)

        assertTrue(report.contains("خارج النافذة"))
        assertTrue(report.contains("خارج نافذة الجدول الزمني"))
    }

    @Test
    fun anOutOfWindowResumeTearsTheOverlayDown() {
        ShadowSettings.setCanDrawOverlays(true)
        val config = ModderConfig().apply {
            enabled = true
            allActivities = true
            scheduleEnabled = true
            scheduleStartHour = 0
            scheduleEndHour = 0
        }
        val activity = Robolectric.buildActivity(Activity::class.java).create().get()
        assertTrue(ModderOverlayHost.show(activity, config))
        assertTrue(ModderOverlayHost.isShowing())

        install(
            model(ButtonSchedule(enabled = true, startHour = 0, endHour = 0))
        )
        val second = Robolectric.buildActivity(Activity::class.java).create().get()
        val content = second.findViewById<ViewGroup>(android.R.id.content)

        assertFalse("the window must not outlive its schedule", ModderOverlayHost.isShowing())
        assertTrue("nothing may be injected outside the window", content.childCount == 0)
    }
}
