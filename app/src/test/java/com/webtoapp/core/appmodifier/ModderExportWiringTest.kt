package com.webtoapp.core.appmodifier

import com.webtoapp.clone.modder.ModderConfig
import com.webtoapp.clone.modder.ModderGestures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ModderExportWiringTest {

    private val spec = ModderSpec(
        behavior = ButtonBehavior(
            mode = ButtonMode.FIXED,
            fixedX = 0.25f,
            fixedY = 0.75f,
            autoHideSeconds = 9,
            snapToEdge = false,
            rememberPosition = false,
            gestureToggle = false,
            reappearOnResume = false
        ),
        events = mapOf(
            GestureEvent.TAP to listOf(ActionSpec(ActionType.MENU)),
            GestureEvent.DOUBLE_TAP to listOf(ActionSpec(ActionType.SCREENSHOT)),
            GestureEvent.LONG_PRESS to listOf(
                ActionSpec(ActionType.COPY_TEXT, "copied"),
                ActionSpec(ActionType.OPEN_URL, "https://example.com", 900)
            ),
            GestureEvent.SWIPE_UP to listOf(ActionSpec(ActionType.VOLUME, "+10")),
            GestureEvent.SWIPE_DOWN to listOf(ActionSpec(ActionType.HIDE_BUTTON))
        ),
        menu = listOf(
            MenuItemSpec("Shot", ActionSpec(ActionType.SCREENSHOT)),
            MenuItemSpec("Timer", ActionSpec(ActionType.TIMER))
        )
    )

    private fun config(modder: ModderSpec = spec) = AppModifyConfig(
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
        floatingButtonSizeDp = 64,
        floatingButtonOpacity = 80,
        targetActivities = listOf("com.example.target.MainActivity"),
        buttonDesign = ButtonDesign(text = "AI"),
        modder = modder
    )

    @Test
    fun theExportedJsonIsReadBackByTheRuntimeWithTheSameBehaviour() {
        val json = CloneConfigBuilder.modderJson(config())
        val runtime = ModderConfig.parse(json)

        assertTrue(runtime.enabled)
        assertEquals("FIXED", runtime.mode)
        assertFalse(runtime.isDraggable())
        assertEquals(0.25f, runtime.fixedX, 0.001f)
        assertEquals(0.75f, runtime.fixedY, 0.001f)
        assertEquals(9, runtime.autoHideSeconds)
        assertFalse(runtime.snapToEdge)
        assertFalse(runtime.rememberPosition)
        assertFalse(runtime.gestureToggle)
        assertFalse(runtime.reappearOnResume)
        assertEquals(64, runtime.sizeDp)
        assertEquals(80, runtime.opacity)
        assertEquals("com.example.target", runtime.targetPackage)
        assertTrue(runtime.injectsInto("com.example.target.MainActivity"))
    }

    @Test
    fun everyGestureChainSurvivesTheRoundTrip() {
        val runtime = ModderConfig.parse(CloneConfigBuilder.modderJson(config()))

        assertEquals("menu", runtime.actionsFor(ModderGestures.TAP).single().type)
        assertEquals("screenshot", runtime.actionsFor(ModderGestures.DOUBLE_TAP).single().type)
        assertEquals("hideButton", runtime.actionsFor(ModderGestures.SWIPE_DOWN).single().type)
        assertEquals("volume", runtime.actionsFor(ModderGestures.SWIPE_UP).single().type)

        val longPress = runtime.actionsFor(ModderGestures.LONG_PRESS)
        assertEquals(2, longPress.size)
        assertEquals("copyText", longPress[0].type)
        assertEquals("copied", longPress[0].value)
        assertEquals("openUrl", longPress[1].type)
        assertEquals("https://example.com", longPress[1].value)
        assertEquals(900, longPress[1].delayMs)
    }

    @Test
    fun theMenuSurvivesTheRoundTrip() {
        val runtime = ModderConfig.parse(CloneConfigBuilder.modderJson(config()))

        assertEquals(2, runtime.menu.size)
        assertEquals("Shot", runtime.menu[0].label)
        assertEquals("screenshot", runtime.menu[0].action.type)
        assertEquals("Timer", runtime.menu[1].label)
    }

    @Test
    fun thePresetRoundTripKeepsTheModderSpec() {
        val encoded = ModifierPresetCodec.encode(config())
        val decoded = ModifierPresetCodec.decode(encoded)

        assertEquals(spec.behavior, decoded?.modder?.behavior)
        assertEquals(spec.menu, decoded?.modder?.menu)
        assertEquals(spec.actionsFor(GestureEvent.LONG_PRESS), decoded?.modder?.actionsFor(GestureEvent.LONG_PRESS))
        assertEquals(spec.actionsFor(GestureEvent.SWIPE_DOWN), decoded?.modder?.actionsFor(GestureEvent.SWIPE_DOWN))
    }

    @Test
    fun aDisabledButtonNeverShipsAnEnabledModder() {
        val json = CloneConfigBuilder.modderJson(config().copy(floatingButtonEnabled = false))

        assertFalse(ModderConfig.parse(json).enabled)
    }

    @Test
    fun anEmptySpecStillProducesAParsableDocument() {
        val json = CloneConfigBuilder.modderJson(config(ModderSpec()))
        val runtime = ModderConfig.parse(json)

        assertTrue(runtime.enabled)
        assertTrue(runtime.menu.isEmpty())
        assertFalse(runtime.hasActions())
    }

    @Test
    fun screenCaptureIsRequestedOnlyWhenAnActionRecordsTheScreen() {
        assertFalse(CloneConfigBuilder.needsScreenCapture(config()))
        assertFalse(
            "a disabled button injects nothing",
            CloneConfigBuilder.needsScreenCapture(
                config(
                    ModderSpec(
                        events = mapOf(
                            GestureEvent.TAP to listOf(ActionSpec(ActionType.SCREEN_RECORD))
                        )
                    )
                ).copy(floatingButtonEnabled = false)
            )
        )

        val recording = config(
            ModderSpec(
                events = mapOf(
                    GestureEvent.TAP to listOf(ActionSpec(ActionType.SCREEN_RECORD))
                )
            )
        )
        assertTrue(CloneConfigBuilder.needsScreenCapture(recording))
        assertTrue(CloneConfigBuilder.requiredPermissions(recording).contains("android.permission.FOREGROUND_SERVICE"))
        assertTrue(
            CloneConfigBuilder.requiredPermissions(recording)
                .contains("android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION")
        )
        assertFalse(
            "clones that never record must not gain foreground-service permissions",
            CloneConfigBuilder.requiredPermissions(config()).contains("android.permission.FOREGROUND_SERVICE")
        )
    }

    @Test
    fun theMenuCanAlsoAskForScreenCapture() {
        val spec = ModderSpec(
            menu = listOf(MenuItemSpec("Record", ActionSpec(ActionType.SCREEN_RECORD)))
        )

        assertTrue(spec.needsScreenCapture)
        assertFalse(ModderSpec().needsScreenCapture)
    }
}
