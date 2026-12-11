package com.webtoapp.core.appmodifier

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Modifier

class ModifierPresetCoverageTest {

    private val wired = setOf(
        "originalApp",
        "newAppName",
        "newPackageName",
        "newIconPath",
        "splashEnabled",
        "splashConfig",
        "activationEnabled",
        "activationCodes",
        "activationRequireEveryTime",
        "activationTrialDays",
        "activationValidDays",
        "activationDialogConfig",
        "activationRemoteConfig",
        "announcementEnabled",
        "announcement",
        "floatingButtonEnabled",
        "floatingButtonSizeDp",
        "floatingButtonOpacity"
    )

    private fun config() = AppModifyConfig(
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
        newAppName = "Clone"
    )

    @Test
    fun everyAppModifyConfigFieldIsWiredIntoThePresetCodec() {
        val declared = AppModifyConfig::class.java.declaredFields
            .filterNot { it.isSynthetic || Modifier.isStatic(it.modifiers) }
            .map { it.name }
            .toSet()

        assertEquals(
            "a new AppModifyConfig field must reach ModifierPreset capture/applyTo and its encode/decode pair",
            wired,
            declared
        )
    }

    @Test
    fun theFloatingBubbleSettingsSurviveAPresetRoundTrip() {
        val original = config()
        val tuned = original.copy(
            floatingButtonEnabled = true,
            floatingButtonSizeDp = 84,
            floatingButtonOpacity = 40
        )

        val applied = ModifierPresetCodec.decode(ModifierPresetCodec.encode(tuned))!!.applyTo(original)

        assertTrue(applied.floatingButtonEnabled)
        assertEquals(84, applied.floatingButtonSizeDp)
        assertEquals(40, applied.floatingButtonOpacity)
    }

    @Test
    fun theFloatingBubbleSettingsSurviveADraftRoundTrip() {
        val original = config()
        val tuned = original.copy(
            floatingButtonEnabled = true,
            floatingButtonSizeDp = 96,
            floatingButtonOpacity = 20
        )

        val draft = ModifierPresetCodec.decodeDraft(ModifierPresetCodec.encodeDraft(tuned))
        assertNotNull(draft)
        val applied = draft!!.preset.applyTo(original)

        assertTrue(applied.floatingButtonEnabled)
        assertEquals(96, applied.floatingButtonSizeDp)
        assertEquals(20, applied.floatingButtonOpacity)
    }

    @Test
    fun aPresetSavedBeforeTheBubbleExistedStillLoads() {
        val legacy = """
            {"format":"webtoapp.appmodifier.preset","version":1,
             "splash":{"enabled":false},
             "activation":{"enabled":false,"codes":[]},
             "announcement":{"enabled":false}}
        """.trimIndent()

        val decoded = ModifierPresetCodec.decode(legacy)
        assertNotNull(decoded)
        assertFalse(decoded!!.floatingButtonEnabled)
        assertEquals(52, decoded.floatingButtonSizeDp)
        assertEquals(90, decoded.floatingButtonOpacity)
    }
}
