package com.webtoapp.core.appmodifier

import com.webtoapp.clone.CloneConfig
import com.webtoapp.core.activation.ActivationCode
import com.webtoapp.data.model.ActivationDialogConfig
import com.webtoapp.data.model.Announcement
import com.webtoapp.data.model.RemoteActivationConfig
import com.webtoapp.data.model.RemoteActivationOfflinePolicy
import com.webtoapp.data.model.SplashConfig
import com.webtoapp.data.model.SplashOrientation
import com.webtoapp.data.model.SplashType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class CloneFeatureWiringTest {

    private val sourceApp = InstalledAppInfo(
        packageName = "com.example.target",
        appName = "Target",
        versionName = "1.0",
        versionCode = 1L,
        icon = null,
        apkPath = "/tmp/target.apk",
        isSystemApp = false,
        installedTime = 0L,
        updatedTime = 0L,
        apkSize = 0L
    )

    private fun fullConfig(): AppModifyConfig = AppModifyConfig(
        originalApp = sourceApp,
        newAppName = "My Copy",
        newPackageName = "com.example.target.copy",
        newIconPath = "/tmp/icon.png",
        splashEnabled = true,
        splashConfig = SplashConfig(
            type = SplashType.VIDEO,
            mediaPath = "/tmp/splash.mp4",
            duration = 7,
            clickToSkip = false,
            showCountdown = true,
            orientation = SplashOrientation.LANDSCAPE,
            fillScreen = false,
            enableAudio = true,
            videoStartMs = 1200L,
            videoEndMs = 8400L
        ),
        activationEnabled = true,
        activationCodes = listOf(ActivationCode(code = "AAA-111"), ActivationCode(code = "BBB-222")),
        activationRequireEveryTime = true,
        activationDialogConfig = ActivationDialogConfig(
            title = "Gate",
            subtitle = "Enter key",
            inputLabel = "Key",
            buttonText = "Unlock"
        ),
        activationRemoteConfig = RemoteActivationConfig(
            enabled = true,
            verifyUrl = "https://example.com/verify",
            offlinePolicy = RemoteActivationOfflinePolicy.DENY
        ),
        announcementEnabled = true,
        announcement = Announcement(
            title = "News",
            content = "<b>Hello</b>",
            contentIsHtml = true,
            linkUrl = "https://example.com/news",
            linkText = "Read"
        )
    )

    @Test
    fun everyEditorFeatureReachesTheInjectedRuntimeConfig() {
        val json = CloneConfigBuilder.buildJson(fullConfig())
        val parsed = CloneConfig.parse(json)

        assertNotNull(parsed)
        val cfg = parsed!!

        assertEquals("com.example.target", cfg.targetPackage)
        assertTrue(cfg.splashEnabled)
        assertEquals("VIDEO", cfg.splashType)
        assertEquals(7, cfg.splashDuration)
        assertEquals(false, cfg.splashClickToSkip)
        assertEquals("LANDSCAPE", cfg.splashOrientation)
        assertEquals(false, cfg.splashFillScreen)
        assertEquals(true, cfg.splashEnableAudio)
        assertEquals(1200L, cfg.splashVideoStartMs)
        assertEquals(8400L, cfg.splashVideoEndMs)

        assertTrue(cfg.activationEnabled)
        assertEquals(listOf("AAA-111", "BBB-222"), cfg.activationCodes)
        assertTrue(cfg.activationRequireEveryTime)
        assertEquals("Gate", cfg.activationDialogTitle)
        assertEquals("Enter key", cfg.activationDialogSubtitle)
        assertEquals("Key", cfg.activationDialogInputLabel)
        assertEquals("Unlock", cfg.activationDialogButtonText)

        assertTrue(cfg.remote.enabled)
        assertEquals("https://example.com/verify", cfg.remote.verifyUrl)
        assertEquals("DENY", cfg.remote.offlinePolicy)

        assertTrue(cfg.announcementEnabled)
        assertEquals("News", cfg.announcementTitle)
        assertEquals("<b>Hello</b>", cfg.announcementContent)
        assertTrue(cfg.announcementContentIsHtml)
        assertEquals("https://example.com/news", cfg.announcementLinkUrl)
        assertEquals("Read", cfg.announcementLinkText)
        assertNotNull(cfg.announcementWindow)
        assertEquals("News", cfg.announcementWindow!!.title)
        assertEquals(2, cfg.announcementWindow!!.buttons.size)
        assertEquals("OPEN_URL", cfg.announcementWindow!!.buttons[1].action)
        assertNotNull(cfg.schedule)
    }

    @Test
    fun activationCodesAcceptPlainAndHashedFormsAndIgnoreSeparators() {
        assertTrue(CloneConfig.codeMatches("aaa-111", "AAA111"))
        assertTrue(CloneConfig.codeMatches("AAA111", CloneConfig.sha256("AAA111")))
        assertTrue(CloneConfig.codeMatches("AAA111", CloneConfig.sha256("AAA111").uppercase()))
        assertTrue(!CloneConfig.codeMatches("AAA112", "AAA111"))
        assertTrue(!CloneConfig.codeMatches("AAA111", "AAA112"))
    }

    @Test
    fun offlinePolicyFollowsConfiguredRule() {
        assertTrue(CloneConfig.offlineAllowed("ALLOW", false))
        assertTrue(CloneConfig.offlineAllowed("ALLOW_CACHED", true))
        assertTrue(!CloneConfig.offlineAllowed("ALLOW_CACHED", false))
        assertTrue(!CloneConfig.offlineAllowed("DENY", true))
    }

    @Test
    fun malformedConfigIsRejectedInsteadOfCrashingTheClone() {
        assertEquals(null, CloneConfig.parse(null))
        assertEquals(null, CloneConfig.parse(""))
        assertEquals(null, CloneConfig.parse("{not json"))
    }

    @Test
    fun plainRenameDoesNotRequestCloneRuntimeInjection() {
        val renameOnly = AppModifyConfig(originalApp = sourceApp, newAppName = "Copy")
        assertTrue(!CloneConfigBuilder.hasAnyModification(renameOnly))
        assertTrue(CloneConfigBuilder.hasAnyModification(fullConfig()))
    }
}
