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
        "floatingButtonOpacity",
        "targetActivities",
        "injectAllActivities",
        "buttonDesign",
        "modder"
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
    fun theInjectionScopeAndButtonDesignSurviveAPresetRoundTrip() {
        val original = config()
        val tuned = original.copy(
            targetActivities = listOf("com.example.target.MainActivity", "com.example.target.SettingsActivity"),
            injectAllActivities = false,
            buttonDesign = ButtonDesign(
                shape = ButtonShape.CAPSULE,
                text = "Menu",
                colorStart = "#FF112233",
                colorEnd = "#FF445566",
                borderColor = "#33FFFFFF",
                borderWidthDp = 3,
                elevationDp = 12,
                pressAnimation = false,
                idleFade = true
            )
        )

        val applied = ModifierPresetCodec.decode(ModifierPresetCodec.encode(tuned))!!.applyTo(original)

        assertEquals(tuned.targetActivities, applied.targetActivities)
        assertEquals(false, applied.injectAllActivities)
        assertEquals(ButtonShape.CAPSULE, applied.buttonDesign.shape)
        assertEquals("Menu", applied.buttonDesign.text)
        assertEquals("#FF112233", applied.buttonDesign.colorStart)
        assertEquals("#FF445566", applied.buttonDesign.colorEnd)
        assertEquals(3, applied.buttonDesign.borderWidthDp)
        assertEquals(12, applied.buttonDesign.elevationDp)
        assertEquals(false, applied.buttonDesign.pressAnimation)
    }

    @Test
    fun anOlderPresetWithoutInjectionFallsBackToTheLauncherOnly() {
        val legacy = """{"format":"webtoapp.appmodifier.preset","version":1}"""
        val decoded = ModifierPresetCodec.decode(legacy)!!

        assertTrue(decoded.targetActivities.isEmpty())
        assertEquals(false, decoded.injectAllActivities)
        assertEquals(ButtonShape.CIRCLE, decoded.buttonDesign.shape)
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
