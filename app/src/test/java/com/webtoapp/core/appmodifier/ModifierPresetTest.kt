package com.webtoapp.core.appmodifier

import com.webtoapp.core.activation.ActivationCode
import com.webtoapp.core.activation.ActivationCodeType
import com.webtoapp.data.model.Announcement
import com.webtoapp.data.model.AnnouncementTemplateType
import com.webtoapp.data.model.AnnouncementWindow
import com.webtoapp.data.model.ShowFrequency
import com.webtoapp.data.model.ShowSchedule
import com.webtoapp.data.model.SplashConfig
import com.webtoapp.data.model.SplashLogoPosition
import com.webtoapp.data.model.SplashType
import com.webtoapp.data.model.WindowButtonSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModifierPresetTest {

    private fun base(mediaPath: String? = "/data/media/splash.png", logoPath: String? = null) =
        AppModifyConfig(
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
            splashEnabled = true,
            splashConfig = SplashConfig(
                type = SplashType.IMAGE,
                mediaPath = mediaPath,
                logoPath = logoPath,
                logoSizePercent = 35,
                logoPosition = SplashLogoPosition.CENTER,
                captionText = "Hello",
                duration = 3
            ),
            activationEnabled = true,
            activationCodes = listOf(
                ActivationCode(
                    code = "CODE-1",
                    type = ActivationCodeType.COMBINED,
                    timeLimitMs = 2 * 24 * 60 * 60 * 1000L,
                    usageLimit = 3,
                    showRemainingDays = true,
                    note = "reseller"
                )
            ),
            activationRequireEveryTime = true,
            activationTrialDays = 1,
            activationValidDays = 30,
            announcementEnabled = true,
            announcement = Announcement(
                title = "News",
                content = "Body",
                template = AnnouncementTemplateType.NEON,
                customIconPath = "/data/media/icon.png",
                window = AnnouncementWindow(
                    title = "Window",
                    buttons = listOf(WindowButtonSpec(id = "ok", text = "OK")),
                    iconPath = "/data/media/window-icon.png"
                ),
                schedule = ShowSchedule(mode = ShowFrequency.INTERVAL, intervalMinutes = 30)
            )
        )

    @Test
    fun roundTripKeepsEveryExportedSetting() {
        val original = base()
        val decoded = ModifierPresetCodec.decode(ModifierPresetCodec.encode(original))
        assertNotNull(decoded)
        val applied = decoded!!.applyTo(original)

        assertEquals(original.splashEnabled, applied.splashEnabled)
        assertEquals(original.splashConfig.type, applied.splashConfig.type)
        assertEquals("Hello", applied.splashConfig.captionText)
        assertEquals(original.activationRequireEveryTime, applied.activationRequireEveryTime)
        assertEquals(1, applied.activationTrialDays)
        assertEquals(30, applied.activationValidDays)
        assertEquals(1, applied.activationCodes.size)
        assertEquals("CODE-1", applied.activationCodes.first().code)
        assertEquals(ActivationCodeType.COMBINED, applied.activationCodes.first().type)
        assertEquals(3, applied.activationCodes.first().usageLimit)
        assertEquals("reseller", applied.activationCodes.first().note)
        assertTrue(applied.activationCodes.first().showRemainingDays)
        assertEquals("News", applied.announcement.title)
        assertEquals(AnnouncementTemplateType.NEON, applied.announcement.template)
        assertEquals(ShowFrequency.INTERVAL, applied.announcement.schedule.mode)
        assertEquals(30, applied.announcement.schedule.intervalMinutes)
        assertEquals("OK", applied.announcement.window.buttons.first().text)
    }

    @Test
    fun deviceFilesAreNeitherExportedNorCleared() {
        val original = base()
        val encoded = ModifierPresetCodec.encode(original)
        assertFalse(encoded.contains("/data/media/icon.png"))
        assertFalse(encoded.contains("/data/media/window-icon.png"))
        assertFalse(encoded.contains("/data/media/splash.png"))

        val applied = ModifierPresetCodec.decode(encoded)!!.applyTo(original)
        assertEquals("/data/media/splash.png", applied.splashConfig.mediaPath)
        assertEquals("/data/media/icon.png", applied.announcement.customIconPath)
        assertEquals("/data/media/window-icon.png", applied.announcement.window.iconPath)
    }

    @Test
    fun importingAMediaTypeChangeDropsTheStaleMediaPath() {
        val original = base()
        val video = ModifierPresetCodec.decode(
            ModifierPresetCodec.encode(
                original.copy(
                    splashConfig = original.splashConfig.copy(type = SplashType.VIDEO)
                )
            )
        )!!.applyTo(original)

        assertEquals(SplashType.VIDEO, video.splashConfig.type)
        assertNull(video.splashConfig.mediaPath)
    }

    @Test
    fun draftKeepsDeviceFilesAndAppIdentity() {
        val original = base().copy(newPackageName = "com.example.clone", newIconPath = "/data/media/app.png")
        val draft = ModifierPresetCodec.decodeDraft(ModifierPresetCodec.encodeDraft(original))
        assertNotNull(draft)
        assertEquals("com.example.target", draft!!.sourcePackage)
        assertEquals("Clone", draft.newAppName)
        assertEquals("com.example.clone", draft.newPackageName)
        assertEquals("/data/media/app.png", draft.newIconPath)
        assertEquals("/data/media/splash.png", draft.splashMediaPath)
        assertEquals("/data/media/icon.png", draft.announcementIconPath)
        assertEquals("/data/media/window-icon.png", draft.windowIconPath)
        assertEquals("CODE-1", draft.preset.activationCodes.first().code)
    }

    @Test
    fun aPlainPresetHasNoDraftPayload() {
        assertNull(ModifierPresetCodec.decodeDraft(ModifierPresetCodec.encode(base())))
    }

    @Test
    fun foreignJsonIsRejected() {
        assertNull(ModifierPresetCodec.decode("""{"hello":"world"}"""))
        assertNull(ModifierPresetCodec.decode("not json"))
    }

    @Test
    fun missingFieldsFallBackToDefaults() {
        val decoded = ModifierPresetCodec.decode(
            """{"format":"webtoapp.appmodifier.preset","version":1}"""
        )
        assertNotNull(decoded)
        assertFalse(decoded!!.splashEnabled)
        assertEquals(SplashType.IMAGE, decoded.splash.type)
        assertEquals(35, decoded.splash.logoSizePercent)
        assertTrue(decoded.activationCodes.isEmpty())
        assertEquals(ShowFrequency.EVERY_LAUNCH, decoded.announcement.schedule.mode)
    }
}
