package com.webtoapp.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.webtoapp.core.i18n.AppLanguage
import com.webtoapp.core.i18n.Strings
import com.webtoapp.data.model.AnnouncementWindow
import com.webtoapp.data.model.ShowFrequency
import com.webtoapp.data.model.ShowSchedule
import com.webtoapp.data.model.WindowActionType
import com.webtoapp.data.model.WindowButtonSpec
import com.webtoapp.ui.theme.WebToAppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "ar-rSA-ldltr-w411dp-h891dp")
class AnnouncementWindowEditorTest {

    @get:Rule
    val compose = createComposeRule()

    @Before
    fun setUp() {
        Strings.setLanguage(AppLanguage.ARABIC)
    }

    @Test
    fun runSettingsExposeScheduleControls() {
        compose.setContent {
            WebToAppTheme { _ ->
                AnnouncementRunSettingsGroup(
                    schedule = ShowSchedule(mode = ShowFrequency.INTERVAL, intervalMinutes = 30),
                    enabled = true,
                    onChange = {}
                )
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText(Strings.appModifierScheduleMode).assertIsDisplayed()
        compose.onNodeWithText(Strings.appModifierScheduleDelay).assertIsDisplayed()
        compose.onNodeWithText(Strings.appModifierScheduleIntervalMinutes).assertIsDisplayed()
        compose.onNodeWithText(Strings.appModifierSchedulePaused).assertIsDisplayed()
        compose.onNodeWithText(Strings.appModifierScheduleWeekdays).assertIsDisplayed()
    }

    @Test
    fun previewRendersLiveEngineSurface() {
        val window = AnnouncementWindow(
            title = "عنوان",
            content = "محتوى",
            buttons = listOf(
                WindowButtonSpec(text = "إغلاق", action = WindowActionType.CLOSE)
            )
        )
        compose.setContent {
            WebToAppTheme { _ ->
                AnnouncementWindowPreview(window = window)
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText(Strings.appModifierPreviewLive).assertIsDisplayed()
        compose.onNodeWithText(Strings.appModifierPreviewOpen).assertIsDisplayed()
    }

    @Test
    fun windowMapsToEngineSpecWithoutLoss() {
        val window = AnnouncementWindow(
            title = "T",
            content = "<b>C</b>",
            contentIsHtml = true,
            cornerRadius = 14,
            widthPercent = 70,
            autoCloseSeconds = 5,
            buttons = listOf(
                WindowButtonSpec(
                    id = "open",
                    text = "Open",
                    action = WindowActionType.OPEN_URL,
                    value = "https://example.com"
                )
            )
        )
        val spec = window.toWindowSpec()

        assertEquals("T", spec.title)
        assertEquals("<b>C</b>", spec.content)
        assertTrue(spec.contentIsHtml)
        assertEquals(14, spec.cornerRadiusDp)
        assertEquals(70, spec.widthPercent)
        assertEquals(5, spec.autoCloseSeconds)
        assertEquals(1, spec.buttons.size)
        assertEquals("OPEN_URL", spec.buttons[0].action)
        assertEquals("https://example.com", spec.buttons[0].value)
    }
}
