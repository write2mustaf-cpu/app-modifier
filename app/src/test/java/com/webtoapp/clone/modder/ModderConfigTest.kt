package com.webtoapp.clone.modder

import com.webtoapp.clone.CloneConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ModderConfigTest {

    private val json = """
        {
          "version": 1,
          "enabled": true,
          "allActivities": false,
          "targetPackage": "com.orig",
          "activities": ["com.orig.MainActivity"],
          "behavior": {
            "mode": "FIXED",
            "fixedX": 0.25,
            "fixedY": 1.7,
            "sizeDp": 200,
            "opacity": 10,
            "autoHideSeconds": 500,
            "snapToEdge": false,
            "rememberPosition": false,
            "gestureToggle": false,
            "reappearOnResume": false
          },
          "button": {"shape": "SQUARE", "text": "AI", "iconAsset": "clone_button_icon.png"},
          "events": {
            "tap": [{"type": "menu"}],
            "longPress": [{"type": "screenshot"}, {"type": "openUrl", "value": "https://example.com", "delayMs": 1200}],
            "swipeUp": [{"type": "unknownAction"}, {"type": "volume", "value": "+10"}]
          },
          "menu": [
            {"label": "Shot", "action": {"type": "screenshot"}},
            {"label": "", "action": {"type": "volume"}},
            {"label": "Noop", "action": {"type": "none"}}
          ]
        }
    """.trimIndent()

    @Test
    fun valuesAreParsedAndClamped() {
        val config = ModderConfig.parse(json)

        assertTrue(config.enabled)
        assertEquals("FIXED", config.mode)
        assertFalse(config.isDraggable())
        assertEquals(0.25f, config.fixedX, 0.001f)
        assertEquals(1f, config.fixedY, 0.001f)
        assertEquals(96, config.sizeDp)
        assertEquals(20, config.opacity)
        assertEquals(120, config.autoHideSeconds)
        assertFalse(config.snapToEdge)
        assertFalse(config.rememberPosition)
        assertFalse(config.gestureToggle)
        assertFalse(config.reappearOnResume)
        assertEquals("SQUARE", config.shape)
        assertEquals("clone_button_icon.png", config.iconAsset)
        assertEquals("com.orig", config.targetPackage)
    }

    @Test
    fun actionChainsKeepTheirOrderAndDelay() {
        val config = ModderConfig.parse(json)
        val chain = config.actionsFor(ModderGestures.LONG_PRESS)

        assertEquals(2, chain.size)
        assertEquals("screenshot", chain[0].type)
        assertEquals("openUrl", chain[1].type)
        assertEquals("https://example.com", chain[1].value)
        assertEquals(1200, chain[1].delayMs)
    }

    @Test
    fun unknownActionsAreDroppedInsteadOfCrashingTheRuntime() {
        val config = ModderConfig.parse(json)
        val swipe = config.actionsFor(ModderGestures.SWIPE_UP)

        assertEquals(1, swipe.size)
        assertEquals("volume", swipe[0].type)
    }

    @Test
    fun menuItemsNeedALabelAndAnAction() {
        val config = ModderConfig.parse(json)

        assertEquals(1, config.menu.size)
        assertEquals("Shot", config.menu[0].label)
        assertEquals("screenshot", config.menu[0].action.type)
    }

    @Test
    fun targetMatchingCoversExactNamesAndInnerClasses() {
        val config = ModderConfig.parse(json)

        assertTrue(config.injectsInto("com.orig.MainActivity"))
        assertTrue(config.injectsInto("com.orig.MainActivity\$Tab"))
        assertFalse(config.injectsInto("com.orig.Other"))
    }

    @Test
    fun allActivitiesMatchesEverything() {
        val config = ModderConfig.parse("""{"enabled": true, "allActivities": true}""")

        assertTrue(config.injectsInto("com.anything.Anywhere"))
    }

    @Test
    fun anEmptyDocumentStillProducesUsableDefaults() {
        val config = ModderConfig.parse("{}")

        assertFalse(config.enabled)
        assertTrue(config.isDraggable())
        assertEquals(52, config.sizeDp)
        assertTrue(config.actionsFor(ModderGestures.TAP).isEmpty())
        assertFalse(config.hasActions())
    }

    @Test
    fun theLegacyConfigMapsToATapMenuButton() {
        val legacy = CloneConfig().apply {
            floatingEnabled = true
            announcementEnabled = true
            injectAllActivities = true
            floatingSizeDp = 60
            buttonText = "AI"
        }

        val config = ModderConfig.fromCloneConfig(legacy)

        assertTrue(config.enabled)
        assertTrue(config.allActivities)
        assertEquals(60, config.sizeDp)
        assertEquals("AI", config.text)
        assertEquals("menu", config.actionsFor(ModderGestures.TAP).single().type)
    }
}
