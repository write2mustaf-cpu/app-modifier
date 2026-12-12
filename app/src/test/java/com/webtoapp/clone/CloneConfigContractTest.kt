package com.webtoapp.clone

import com.webtoapp.core.activation.ActivationCode
import com.webtoapp.core.activation.ActivationCodeType
import com.webtoapp.core.appmodifier.AppModifyConfig
import com.webtoapp.core.appmodifier.CloneConfigBuilder
import com.webtoapp.core.appmodifier.InstalledAppInfo
import com.webtoapp.data.model.Announcement
import com.webtoapp.data.model.AnnouncementWindow
import com.webtoapp.data.model.SplashConfig
import com.webtoapp.data.model.SplashOrientation
import com.webtoapp.data.model.SplashType
import com.webtoapp.data.model.WindowButtonSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class CloneConfigContractTest {

    private fun app() = InstalledAppInfo(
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
    )

    private fun tempMedia(name: String): String =
        java.io.File.createTempFile(name, ".png").apply { deleteOnExit() }.absolutePath

    private fun config() = AppModifyConfig(
        originalApp = app(),
        newAppName = "Clone",
        newPackageName = "c.clone1",
        splashEnabled = true,
        splashConfig = SplashConfig(
            type = SplashType.IMAGE,
            mediaPath = tempMedia("splash"),
            logoPath = tempMedia("logo"),
            duration = 5,
            orientation = SplashOrientation.LANDSCAPE,
            captionText = "Loading",
            logoSizePercent = 42
        ),
        activationEnabled = true,
        activationCodes = listOf(
            ActivationCode(
                code = "CODE-1",
                type = ActivationCodeType.COMBINED,
                timeLimitMs = 86_400_000L,
                usageLimit = 5,
                note = "reseller"
            )
        ),
        activationRequireEveryTime = true,
        activationTrialDays = 2,
        activationValidDays = 45,
        announcementEnabled = true,
        announcement = Announcement(
            title = "News",
            content = "Body",
            window = AnnouncementWindow(
                title = "Window",
                buttons = listOf(WindowButtonSpec(id = "ok", text = "OK"))
            )
        ),
        floatingButtonEnabled = true,
        floatingButtonSizeDp = 68,
        floatingButtonOpacity = 55,
        targetActivities = listOf(
            "com.example.target.MainActivity",
            "com.example.target.SettingsActivity"
        ),
        buttonDesign = com.webtoapp.core.appmodifier.ButtonDesign(
            shape = com.webtoapp.core.appmodifier.ButtonShape.CAPSULE,
            text = "AI",
            colorStart = "#112233",
            colorEnd = "#445566",
            borderColor = "#80FFFFFF",
            borderWidthDp = 2,
            elevationDp = 10,
            pressAnimation = false,
            idleFade = false
        )
    )

    private fun parsed(): CloneConfig {
        val json = CloneConfigBuilder.buildJson(config())
        val clone = CloneConfig.parse(json)
        assertTrue("the runtime must be able to read what the builder wrote", clone != null)
        return clone!!
    }

    @Test
    fun everySplashSettingTheUserChoseReachesTheRuntime() {
        val clone = parsed()

        assertTrue("a splash with media must survive the export", clone.splashEnabled)
        assertEquals("IMAGE", clone.splashType)
        assertEquals(5, clone.splashDuration)
        assertEquals("LANDSCAPE", clone.splashOrientation)
        assertEquals("Loading", clone.splashCaptionText)
        assertEquals(42, clone.splashLogoSizePercent)
    }

    @Test
    fun everyActivationSettingTheUserChoseReachesTheRuntime() {
        val clone = parsed()

        assertTrue(clone.activationEnabled)
        assertTrue(clone.activationRequireEveryTime)
        assertEquals(2, clone.activationTrialDays)
        assertEquals(45, clone.activationValidDays)
        assertEquals(1, clone.codeEntries.size)
        assertEquals("CODE-1", clone.codeEntries.first().value)
        assertEquals(5, clone.codeEntries.first().usageLimit)
    }

    @Test
    fun everyAnnouncementSettingTheUserChoseReachesTheRuntime() {
        val clone = parsed()

        assertTrue(clone.announcementEnabled)
        assertEquals(
            "the runtime renders the window, so its title wins over the legacy announcement title",
            "Window",
            clone.announcementTitle
        )
        assertEquals("Window", clone.announcementWindow.title)
        assertEquals("OK", clone.announcementWindow.buttons.first().text)
    }

    @Test
    fun everyFloatingBubbleSettingTheUserChoseReachesTheRuntime() {
        val clone = parsed()

        assertTrue(clone.overlayEnabled)
        assertEquals(68, clone.floatingSizeDp)
        assertEquals(55, clone.floatingOpacity)
        assertTrue(
            "an in-app injected button must not request the overlay permission",
            CloneConfigBuilder.requiredPermissions(config())
                .none { it == "android.permission.SYSTEM_ALERT_WINDOW" }
        )
    }

    @Test
    fun theOverlayPermissionIsOnlyRequestedWithoutInjectionTargets() {
        val overlayOnly = config().copy(targetActivities = emptyList(), injectAllActivities = false)

        assertTrue(
            "the legacy floating bubble draws over the app and needs the overlay permission",
            CloneConfigBuilder.requiredPermissions(overlayOnly)
                .contains("android.permission.SYSTEM_ALERT_WINDOW")
        )
    }

    @Test
    fun theRuntimeKeepsPointingAtTheOriginalPackage() {
        assertEquals("com.example.target", parsed().targetPackage)
    }

    @Test
    fun aSplashWithoutMediaIsNeverExported() {
        val json = CloneConfigBuilder.buildJson(
            config().copy(splashConfig = SplashConfig(type = SplashType.IMAGE, mediaPath = null))
        )

        assertTrue(
            "an enabled splash with nothing to show would stall every launch",
            !CloneConfig.parse(json)!!.splashEnabled
        )
    }

    @Test
    fun theInjectionTargetsReachTheRuntimeAndGateTheHook() {
        val clone = parsed()

        assertTrue("every chosen activity must be listed", clone.hasInjectionTargets())
        assertEquals(2, clone.targetActivities.size)
        assertTrue(clone.injectsInto("com.example.target.MainActivity"))
        assertTrue(clone.injectsInto("com.example.target.SettingsActivity"))
        assertTrue(
            "an activity the user did not pick must never be hooked",
            !clone.injectsInto("com.example.target.OtherActivity")
        )
    }

    @Test
    fun injectAllActivitiesHooksEveryClass() {
        val clone = CloneConfig.parse(
            CloneConfigBuilder.buildJson(config().copy(injectAllActivities = true))
        )!!

        assertTrue(clone.injectsInto("com.anything.SomeActivity"))
        assertTrue(clone.hasInjectionTargets())
    }

    @Test
    fun anEmptyTargetListFallsBackToEveryActivityWhenTheButtonIsOn() {
        val clone = CloneConfig.parse(
            CloneConfigBuilder.buildJson(
                config().copy(targetActivities = emptyList(), injectAllActivities = false)
            )
        )!!

        assertTrue(
            "a button with no chosen targets must still reach the app it is injected into",
            clone.hasInjectionTargets()
        )
        assertTrue(clone.injectsInto("com.example.target.MainActivity"))
    }

    @Test
    fun aCloneWithoutTheButtonOrTargetsInjectsNothing() {
        val clone = CloneConfig.parse(
            CloneConfigBuilder.buildJson(
                config().copy(
                    targetActivities = emptyList(),
                    injectAllActivities = false,
                    floatingButtonEnabled = false
                )
            )
        )!!

        assertTrue(!clone.hasInjectionTargets())
        assertTrue(!clone.injectsInto("com.example.target.MainActivity"))
    }

    @Test
    fun theButtonDesignReachesTheRuntime() {
        val clone = parsed()

        assertEquals("CAPSULE", clone.buttonShape)
        assertEquals("AI", clone.buttonText)
        assertEquals("#112233", clone.buttonColorStart)
        assertEquals("#445566", clone.buttonColorEnd)
        assertEquals("#80FFFFFF", clone.buttonBorderColor)
        assertEquals(2, clone.buttonBorderWidthDp)
        assertEquals(10, clone.buttonElevationDp)
        assertTrue(!clone.buttonPressAnimation)
        assertTrue(!clone.buttonIdleFade)
    }
}
