package com.webtoapp.clone

import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.google.gson.JsonParser
import com.webtoapp.core.activation.ActivationCode
import com.webtoapp.core.appmodifier.AppModifyConfig
import com.webtoapp.core.appmodifier.CloneConfigBuilder
import com.webtoapp.core.appmodifier.InstalledAppInfo
import com.webtoapp.data.model.Announcement
import com.webtoapp.data.model.ActivationDialogConfig
import com.webtoapp.data.model.ShowFrequency
import com.webtoapp.data.model.ShowSchedule
import com.webtoapp.data.model.SplashConfig
import com.webtoapp.data.model.SplashType
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class CloneRuntimeTest {

    private val target = "com.example.target.MainActivity"

    private val installed = InstalledAppInfo(
        packageName = "com.example.target",
        appName = "Target",
        versionName = "1.0",
        versionCode = 1L,
        icon = null,
        apkPath = "/data/app/target/base.apk",
        isSystemApp = false,
        installedTime = 0L,
        updatedTime = 0L,
        apkSize = 1024L
    )

    private fun config(
        splash: SplashConfig = SplashConfig(),
        splashEnabled: Boolean = false,
        codes: List<ActivationCode> = emptyList(),
        dialog: ActivationDialogConfig = ActivationDialogConfig(),
        announcement: Announcement = Announcement(),
        announcementEnabled: Boolean = false,
        schedule: ShowSchedule = ShowSchedule()
    ) = AppModifyConfig(
        originalApp = installed,
        newAppName = "Cloned",
        splashEnabled = splashEnabled,
        splashConfig = splash,
        activationEnabled = codes.isNotEmpty(),
        activationCodes = codes,
        activationDialogConfig = dialog,
        announcementEnabled = announcementEnabled,
        announcement = announcement.copy(schedule = schedule)
    )

    private fun jsonOf(config: AppModifyConfig, launcher: String? = target): String {
        val root = JsonParser.parseString(CloneConfigBuilder.buildJson(config)).asJsonObject
        if (launcher != null) root.addProperty("originalLauncherActivity", launcher)
        return root.toString()
    }

    @Before
    fun resetOverride() {
        CloneLauncherActivity.configOverride = null
        val diagnostics = CloneDiagnostics::class.java
        diagnostics.getDeclaredField("lastStage").apply { isAccessible = true }.set(null, "")
        diagnostics.getDeclaredField("lastTrace").apply { isAccessible = true }.set(null, "")
        val window = CloneWindow::class.java
        (window.getDeclaredField("active").apply { isAccessible = true }.get(null) as CloneWindow?)
            ?.dismiss()
        window.getDeclaredField("active").apply { isAccessible = true }.set(null, null)
        window.getDeclaredField("activePriority").apply { isAccessible = true }.set(null, 0)
    }

    @After
    fun clearOverride() {
        CloneLauncherActivity.configOverride = null
        val window = CloneWindow::class.java
        (window.getDeclaredField("active").apply { isAccessible = true }.get(null) as CloneWindow?)
            ?.dismiss()
        window.getDeclaredField("active").apply { isAccessible = true }.set(null, null)
        window.getDeclaredField("activePriority").apply { isAccessible = true }.set(null, 0)
    }

    private fun start(json: String?): CloneLauncherActivity {
        CloneLauncherActivity.configOverride = json
        val controller = Robolectric.buildActivity(CloneLauncherActivity::class.java).create()
        shadowOf(android.os.Looper.getMainLooper()).idle()
        return controller.get()
    }

    private fun startedTargets(activity: CloneLauncherActivity): List<String> {
        val shadow = shadowOf(activity)
        val components = mutableListOf<String>()
        while (true) {
            val intent = shadow.nextStartedActivity ?: break
            intent.component?.className?.let { components.add(it) }
        }
        return components
    }

    @Test
    fun launchWithoutAnyFeatureGoesStraightToTheOriginalActivity() {
        val activity = start(jsonOf(config()))

        val targets = startedTargets(activity)
        assertTrue("expected $target in $targets", targets.contains(target))
        assertTrue(activity.isFinishing)
        assertTrue("no stage may fail", CloneDiagnostics.lastTrace.isEmpty())
    }

    @Test
    fun splashImageWithoutMediaStillReachesTheOriginalActivity() {
        val activity = start(
            jsonOf(
                config(
                    splash = SplashConfig(type = SplashType.IMAGE, mediaPath = "/tmp/missing.png", duration = 4),
                    splashEnabled = true
                )
            )
        )

        assertTrue(startedTargets(activity).contains(target))
        assertTrue(CloneDiagnostics.lastTrace.isEmpty())
    }

    @Test
    fun splashStyleFieldsSurviveParsing() {
        val payload = """
            {"targetPackage":"$target","splash":{"enabled":true,"type":"IMAGE",
            "backgroundColor":"#101820","gradientEndColor":"#334455",
            "captionText":"Welcome","skipText":"Skip"}}
        """.trimIndent()

        val parsed = CloneConfig.parse(payload)!!

        assertEquals("#101820", parsed.splashBackgroundColor)
        assertEquals("#334455", parsed.splashGradientEndColor)
        assertEquals("Welcome", parsed.splashCaptionText)
        assertEquals("Skip", parsed.splashSkipText)
    }

    @Test
    fun activationPolicyFieldsSurviveParsing() {
        val payload = """
            {"targetPackage":"$target","activation":{"enabled":true,"trialDays":3,
            "validDays":30,"codes":[{"code":"A1"}]}}
        """.trimIndent()

        val parsed = CloneConfig.parse(payload)!!

        assertEquals(3, parsed.activationTrialDays)
        assertEquals(30, parsed.activationValidDays)
    }

    @Test
    fun codeTimeLimitSurvivesParsing() {
        val payload = """
            {"targetPackage":"$target","activation":{"enabled":true,
            "remainingFormat":"days hours left",
            "codes":[{"code":"T1","timeLimitMs":604800000,"showRemainingDays":true}]}}
        """.trimIndent()

        val parsed = CloneConfig.parse(payload)!!

        assertEquals(604800000L, parsed.codeEntries[0].timeLimitMs)
        assertTrue(parsed.codeEntries[0].showRemainingDays)
        assertTrue(parsed.activationRemainingFormat.contains("days"))
    }

    @Test
    fun splashLogoSettingsSurviveParsing() {
        val payload = """
            {"targetPackage":"$target","splash":{"enabled":true,"type":"IMAGE",
            "logoAsset":"clone_splash_logo.png","logoSizePercent":60,"logoPosition":"TOP"}}
        """.trimIndent()

        val parsed = CloneConfig.parse(payload)!!

        assertEquals("clone_splash_logo.png", parsed.splashLogoAsset)
        assertEquals(60, parsed.splashLogoSizePercent)
        assertEquals("TOP", parsed.splashLogoPosition)
    }

    @Test
    fun scheduleOptionsSurviveParsing() {
        val payload = """
            {"targetPackage":"$target","schedule":{"oncePerDay":true,"minLaunches":4}}
        """.trimIndent()

        val parsed = CloneConfig.parse(payload)!!

        assertTrue(parsed.schedule.oncePerDay)
        assertEquals(4, parsed.schedule.minLaunches)
    }

    @Test
    fun trialActivationOpensTheTargetWithoutAPrompt() {
        val payload = """
            {"targetPackage":"$target","activation":{"enabled":true,"trialDays":7,
            "codes":[{"code":"A1"}]}}
        """.trimIndent()

        val activity = start(payload)
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertTrue(startedTargets(activity).isNotEmpty())
        assertTrue(activity.isFinishing)
        assertTrue("trial must not fail", CloneDiagnostics.lastTrace.isEmpty())
    }

    @Test
    fun activationFeatureShowsItsWindowWithoutCrashing() {
        val activity = start(
            jsonOf(
                config(
                    codes = listOf(ActivationCode(code = "ABCD-1234")),
                    dialog = ActivationDialogConfig(title = "Activate", buttonText = "Go")
                )
            )
        )

        assertTrue("activation window must be showing", CloneWindow.isShowing())
        assertTrue("target must not open before activation", startedTargets(activity).isEmpty())
        assertTrue(CloneDiagnostics.lastTrace.isEmpty())
        activity.finish()
    }

    @Test
    fun announcementFeatureShowsItsWindowWithoutCrashing() {
        val activity = start(
            jsonOf(
                config(
                    announcement = Announcement(title = "News", content = "Hello"),
                    announcementEnabled = true,
                    schedule = ShowSchedule(showOnLaunch = true, delaySeconds = 0)
                )
            )
        )

        assertTrue("announcement window must be showing", CloneWindow.isShowing())
        assertTrue(CloneDiagnostics.lastTrace.isEmpty())
        activity.finish()
    }

    @Test
    fun everyFeatureTogetherStillReachesTheOriginalActivity() {
        val activity = start(
            jsonOf(
                config(
                    splash = SplashConfig(type = SplashType.IMAGE, mediaPath = "/tmp/missing.png", duration = 2),
                    splashEnabled = true,
                    codes = listOf(ActivationCode(code = "ZZZZ-9999")),
                    dialog = ActivationDialogConfig(title = "Activate", buttonText = "Go"),
                    announcement = Announcement(title = "News", content = "Hello"),
                    announcementEnabled = true,
                    schedule = ShowSchedule(showOnLaunch = true, delaySeconds = 0)
                )
            )
        )

        assertTrue(CloneWindow.isShowing())
        assertTrue(CloneDiagnostics.lastTrace.isEmpty())
        activity.finish()
    }

    @Test
    fun brokenConfigNeverCrashesAndNeverRelaunchesTheClone() {
        val activity = start("{ this is not json")

        val targets = startedTargets(activity)
        assertTrue(
            "clone launcher must never relaunch itself: $targets",
            targets.none { it == CloneLauncherActivity::class.java.name }
        )
        assertTrue(activity.isFinishing)
        assertTrue(
            "the parse failure must be recorded",
            CloneDiagnostics.read(ApplicationProvider.getApplicationContext())
                .contains("clone_config.json is missing or unreadable")
        )
    }

    @Test
    fun missingTargetNeverRelaunchesTheCloneLauncherItself() {
        val activity = start(jsonOf(config(), launcher = null))

        val targets = startedTargets(activity)
        assertTrue(
            "clone launcher must never relaunch itself: $targets",
            targets.none { it == CloneLauncherActivity::class.java.name }
        )
        assertTrue(activity.isFinishing)
    }

    private fun announcementConfig(schedule: ShowSchedule): String = jsonOf(
        config(
            announcement = Announcement(title = "News", content = "Hello"),
            announcementEnabled = true,
            schedule = schedule
        )
    )

    private fun dismissActiveWindow() {
        val field = CloneWindow::class.java.getDeclaredField("active").apply { isAccessible = true }
        (field.get(null) as CloneWindow?)?.dismiss()
        shadowOf(android.os.Looper.getMainLooper()).idle()
    }

    @Test
    fun disabledLaunchTriggerNeverShowsTheWindow() {
        start(announcementConfig(ShowSchedule(showOnLaunch = false)))

        assertTrue("the launch trigger is off", !CloneWindow.isShowing())
    }

    @Test
    fun intervalModeSuppressesTheNextLaunchInsideTheInterval() {
        start(announcementConfig(ShowSchedule(mode = ShowFrequency.INTERVAL, intervalMinutes = 60)))
        assertTrue("first launch must show the window", CloneWindow.isShowing())
        dismissActiveWindow()

        val second = start(announcementConfig(ShowSchedule(mode = ShowFrequency.INTERVAL, intervalMinutes = 60)))

        assertTrue("interval must suppress the repeat window", !CloneWindow.isShowing())
        assertTrue(startedTargets(second).contains(target))
    }

    @Test
    fun includeLaunchBypassesTheInterval() {
        start(
            announcementConfig(
                ShowSchedule(
                    mode = ShowFrequency.INTERVAL,
                    intervalMinutes = 60,
                    bypassIntervalOnLaunch = true
                )
            )
        )
        assertTrue(CloneWindow.isShowing())
        dismissActiveWindow()

        start(
            announcementConfig(
                ShowSchedule(
                    mode = ShowFrequency.INTERVAL,
                    intervalMinutes = 60,
                    bypassIntervalOnLaunch = true
                )
            )
        )

        assertTrue("bypass must show the window again", CloneWindow.isShowing())
    }

    @Test
    fun onceModeShowsTheWindowOnlyOnce() {
        start(announcementConfig(ShowSchedule(mode = ShowFrequency.ONCE)))
        assertTrue(CloneWindow.isShowing())
        dismissActiveWindow()

        start(announcementConfig(ShowSchedule(mode = ShowFrequency.ONCE)))

        assertTrue("once mode must not repeat", !CloneWindow.isShowing())
    }

    @Test
    fun networkTriggerStaysOffUnlessEnabled() {
        start(announcementConfig(ShowSchedule(showOnNoNetwork = false)))
        dismissActiveWindow()

        assertTrue("no network window without the trigger", !CloneWindow.isShowing())
    }

    @Test
    fun diagnosticsPersistTheFailureTrace() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        CloneDiagnostics.record(context, "unit-test", IllegalStateException("boom"))

        val log = CloneDiagnostics.read(context)
        assertTrue(log.contains("stage=unit-test"))
        assertTrue(log.contains("java.lang.IllegalStateException: boom"))
    }

    @Test
    fun scheduleDefaultsKeepTheAnnouncementEligibleOnLaunch() {
        val schedule = ShowSchedule()
        assertTrue(schedule.showOnLaunch)
        assertEquals(0, schedule.delaySeconds)
    }

    @Test
    fun noIntentIsSentWhenTheTargetIsAlreadyTheCloneLauncher() {
        val activity = start(jsonOf(config(), launcher = CloneLauncherActivity::class.java.name))

        assertTrue(startedTargets(activity).none { it == CloneLauncherActivity::class.java.name })
        assertNull(shadowOf(activity).nextStartedActivity)
    }

    @Test
    fun floatingBubbleWithoutOverlayPermissionNeverBreaksTheLaunch() {
        val activity = start(jsonOf(config().copy(floatingButtonEnabled = true)))

        assertTrue(
            "a missing overlay permission must not stop the target from opening",
            activity.isFinishing
        )
        assertTrue(
            "the bubble must fail soft: ${CloneDiagnostics.lastTrace}",
            CloneDiagnostics.lastTrace.isEmpty()
        )
    }
}
