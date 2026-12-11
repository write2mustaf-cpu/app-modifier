package com.webtoapp.core.i18n

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModderStringsTest {

    @After
    fun restore() {
        Strings.setLanguage(AppLanguage.ENGLISH)
    }

    private fun values(): Map<String, String> = mapOf(
        "behaviorTitle" to Strings.appModderBehaviorTitle,
        "modeLabel" to Strings.appModderModeLabel,
        "modeFixed" to Strings.appModderModeFixed,
        "modeDraggable" to Strings.appModderModeDraggable,
        "fixedX" to Strings.appModderFixedX,
        "fixedY" to Strings.appModderFixedY,
        "autoHide" to Strings.appModderAutoHide,
        "snapEdge" to Strings.appModderSnapEdge,
        "remember" to Strings.appModderRemember,
        "gestureToggle" to Strings.appModderGestureToggle,
        "reappear" to Strings.appModderReappear,
        "actionsTitle" to Strings.appModderActionsTitle,
        "pickAction" to Strings.appModderPickAction,
        "noAction" to Strings.appModderNoAction,
        "actionValue" to Strings.appModderActionValue,
        "actionDelay" to Strings.appModderActionDelay,
        "actionAdd" to Strings.appModderActionAdd,
        "actionRemove" to Strings.appModderActionRemove,
        "menuTitle" to Strings.appModderMenuTitle,
        "menuAdd" to Strings.appModderMenuAdd,
        "menuLabel" to Strings.appModderMenuLabel,
        "previewTitle" to Strings.appModderPreviewTitle,
        "previewHint" to Strings.appModderPreviewHint,
        "previewTry" to Strings.appModderPreviewTry,
        "eventTap" to Strings.appModderEventTap,
        "eventDoubleTap" to Strings.appModderEventDoubleTap,
        "eventLongPress" to Strings.appModderEventLongPress,
        "eventSwipeUp" to Strings.appModderEventSwipeUp,
        "eventSwipeDown" to Strings.appModderEventSwipeDown,
        "eventSwipeLeft" to Strings.appModderEventSwipeLeft,
        "eventSwipeRight" to Strings.appModderEventSwipeRight,
        "actMenu" to Strings.appModderActMenu,
        "actToggleActivation" to Strings.appModderActToggleActivation,
        "actToggleAnnouncement" to Strings.appModderActToggleAnnouncement,
        "actFullscreen" to Strings.appModderActFullscreen,
        "actTimer" to Strings.appModderActTimer,
        "actScreenshot" to Strings.appModderActScreenshot,
        "actScreenRecord" to Strings.appModderActScreenRecord,
        "actCopyText" to Strings.appModderActCopyText,
        "actBrightness" to Strings.appModderActBrightness,
        "actVolume" to Strings.appModderActVolume,
        "actNightMode" to Strings.appModderActNightMode,
        "actOpenActivity" to Strings.appModderActOpenActivity,
        "actOpenUrl" to Strings.appModderActOpenUrl,
        "actOpenApp" to Strings.appModderActOpenApp,
        "actTapAt" to Strings.appModderActTapAt,
        "actSwipe" to Strings.appModderActSwipe,
        "actRunMacro" to Strings.appModderActRunMacro,
        "actRecordMacro" to Strings.appModderActRecordMacro,
        "actInfoPanel" to Strings.appModderActInfoPanel,
        "actCloseApp" to Strings.appModderActCloseApp,
        "actRestartApp" to Strings.appModderActRestartApp,
        "actClearCache" to Strings.appModderActClearCache,
        "actHideButton" to Strings.appModderActHideButton
    )

    private fun actionLabels(): List<String> = listOf(
        Strings.appModderNoAction,
        Strings.appModderActMenu,
        Strings.appModderActToggleActivation,
        Strings.appModderActToggleAnnouncement,
        Strings.appModderActFullscreen,
        Strings.appModderActTimer,
        Strings.appModderActScreenshot,
        Strings.appModderActScreenRecord,
        Strings.appModderActCopyText,
        Strings.appModderActBrightness,
        Strings.appModderActVolume,
        Strings.appModderActNightMode,
        Strings.appModderActOpenActivity,
        Strings.appModderActOpenUrl,
        Strings.appModderActOpenApp,
        Strings.appModderActTapAt,
        Strings.appModderActSwipe,
        Strings.appModderActRunMacro,
        Strings.appModderActRecordMacro,
        Strings.appModderActInfoPanel,
        Strings.appModderActCloseApp,
        Strings.appModderActRestartApp,
        Strings.appModderActClearCache,
        Strings.appModderActHideButton
    )

    @Test
    fun everyModderStringIsTranslatedInAllTenLanguages() {
        AppLanguage.entries.forEach { language ->
            Strings.setLanguage(language)
            values().forEach { (key, value) ->
                assertTrue("$key is empty for ${language.code}", value.isNotBlank())
            }
        }
    }

    @Test
    fun everyActionLabelIsDistinctWithinALanguage() {
        AppLanguage.entries.forEach { language ->
            Strings.setLanguage(language)
            val labels = actionLabels()
            assertEquals(
                "duplicate action label for ${language.code}",
                labels.size,
                labels.toSet().size
            )
        }
    }

    @Test
    fun theArabicLabelsAreTheOnesTheUserReads() {
        Strings.setLanguage(AppLanguage.ARABIC)

        assertEquals("سلوك الزر", Strings.appModderBehaviorTitle)
        assertEquals("ثابت", Strings.appModderModeFixed)
        assertEquals("متحرك", Strings.appModderModeDraggable)
        assertEquals("قائمة منبثقة", Strings.appModderActMenu)
    }
}
