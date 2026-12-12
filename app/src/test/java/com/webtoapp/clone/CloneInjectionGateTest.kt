package com.webtoapp.clone

import android.app.Activity
import android.app.Application
import android.view.ViewGroup
import androidx.test.core.app.ApplicationProvider
import com.webtoapp.clone.modder.ModderConfig
import com.webtoapp.core.appmodifier.ActionSpec
import com.webtoapp.core.appmodifier.ActionType
import com.webtoapp.core.appmodifier.AppModifyConfig
import com.webtoapp.core.appmodifier.ButtonDesign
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class CloneInjectionGateTest {

    private val application: Application = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        CloneActivityRouter.resetForTest()
    }

    @After
    fun tearDown() {
        CloneActivityRouter.resetForTest()
    }

    private fun model(targets: List<String> = listOf(Activity::class.java.name)) = AppModifyConfig(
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
        announcementEnabled = false,
        targetActivities = targets,
        buttonDesign = ButtonDesign(text = "AI"),
        modder = ModderSpec(
            events = mapOf(GestureEvent.TAP to listOf(ActionSpec(ActionType.MENU)))
        )
    )

    private fun installFromModel(config: AppModifyConfig) {
        val cloneConfig = CloneConfig.parse(CloneConfigBuilder.buildJson(config))!!
        val modder = ModderConfig.parse(CloneConfigBuilder.modderJson(config))!!
        CloneActivityRouter.installWith(application, cloneConfig, modder)
    }

    @Test
    fun theButtonSwitchAndTheAnnouncementOverlayAreSeparateFlags() {
        val config = model()
        val cloneConfig = CloneConfig.parse(CloneConfigBuilder.buildJson(config))!!
        val modder = ModderConfig.parse(CloneConfigBuilder.modderJson(config))!!

        assertFalse(
            "the announcement overlay stays off, it is a different feature",
            cloneConfig.overlayEnabled
        )
        assertTrue("the button itself must stay enabled", modder.enabled)
        assertTrue(cloneConfig.hasInjectionTargets())
    }

    @Test
    fun theButtonReachesAnActivityWhenTheAnnouncementIsOff() {
        installFromModel(model())

        val activity = Robolectric.buildActivity(Activity::class.java).create().get()
        val content = activity.findViewById<ViewGroup>(android.R.id.content)

        assertTrue(
            "a clone with the button on and the announcement off must still show the button",
            content.childCount > 0
        )
    }

    @Test
    fun aButtonWithoutChosenTargetsFallsBackToEveryActivity() {
        val config = model(targets = emptyList())
        val cloneConfig = CloneConfig.parse(CloneConfigBuilder.buildJson(config))!!
        val modder = ModderConfig.parse(CloneConfigBuilder.modderJson(config))!!

        assertTrue("an empty target list must not silently disable the button", modder.allActivities)
        assertTrue(cloneConfig.hasInjectionTargets())
    }

    private fun assertButtonIn(activity: Activity) {
        val content = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(
            "no button in " + activity.javaClass.name,
            content.childCount > 0 && content.getChildAt(content.childCount - 1) is com.webtoapp.clone.CloneInjectedButton
        )
    }

    @Test
    fun theButtonAppearsInTwoDifferentActivities() {
        val packageManager = application.packageManager
        listOf(
            com.example.target.FirstScreen::class.java,
            com.example.target.SecondScreen::class.java
        ).forEach { type ->
            org.robolectric.Shadows.shadowOf(packageManager)
                .addActivityIfNotPresent(android.content.ComponentName(application.packageName, type.name))
        }
        installFromModel(
            model(
                targets = listOf(
                    com.example.target.FirstScreen::class.java.name,
                    com.example.target.SecondScreen::class.java.name
                )
            )
        )

        assertButtonIn(Robolectric.buildActivity(com.example.target.FirstScreen::class.java).create().get())
        assertButtonIn(Robolectric.buildActivity(com.example.target.SecondScreen::class.java).create().get())
    }

    @Test
    fun aButtonRemovedByTheHostActivityComesBackOnResume() {
        installFromModel(model())

        val controller = Robolectric.buildActivity(Activity::class.java).create()
        val activity = controller.get()
        val content = activity.findViewById<ViewGroup>(android.R.id.content)
        content.removeView(content.getChildAt(content.childCount - 1))

        controller.resume()

        assertTrue("the router must restore the button on resume", content.childCount > 0)
    }
}
