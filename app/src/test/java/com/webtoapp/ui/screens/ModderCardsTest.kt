package com.webtoapp.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.webtoapp.core.appmodifier.ButtonBehavior
import com.webtoapp.core.appmodifier.ButtonDesign
import com.webtoapp.core.appmodifier.ButtonMode
import com.webtoapp.core.appmodifier.GestureEvent
import com.webtoapp.core.appmodifier.ModderSpec
import com.webtoapp.core.i18n.AppLanguage
import com.webtoapp.core.i18n.Strings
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
class ModderCardsTest {

    @get:Rule
    val compose = createComposeRule()

    @Before
    fun setUp() {
        Strings.setLanguage(AppLanguage.ARABIC)
    }

    @Test
    fun theFixedModeShowsThePositionFields() {
        compose.setContent {
            WebToAppTheme { _ ->
                ButtonBehaviorCard(
                    behavior = ButtonBehavior(mode = ButtonMode.FIXED),
                    enabled = true,
                    onChange = { }
                )
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText(Strings.appModderBehaviorTitle).assertIsDisplayed()
        compose.onNodeWithText(Strings.appModderModeLabel).assertIsDisplayed()
        compose.onNodeWithText(Strings.appModderFixedX).assertIsDisplayed()
        compose.onNodeWithText(Strings.appModderFixedY).assertIsDisplayed()
    }

    @Test
    fun theDraggableModeHidesThePositionFields() {
        compose.setContent {
            WebToAppTheme { _ ->
                ButtonBehaviorCard(
                    behavior = ButtonBehavior(mode = ButtonMode.DRAGGABLE),
                    enabled = true,
                    onChange = { }
                )
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText(Strings.appModderFixedX).assertIsNotDisplayed()
        compose.onNodeWithText(Strings.appModderAutoHide).assertIsDisplayed()
        compose.onNodeWithText(Strings.appModderSnapEdge).assertIsDisplayed()
    }

    @Test
    fun aDisabledCardHidesItsControls() {
        compose.setContent {
            WebToAppTheme { _ ->
                ButtonBehaviorCard(
                    behavior = ButtonBehavior(),
                    enabled = false,
                    onChange = { }
                )
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText(Strings.appModderBehaviorTitle).assertIsDisplayed()
        compose.onNodeWithText(Strings.appModderAutoHide).assertIsNotDisplayed()
    }

    @Test
    fun everyGestureIsListedInTheActionsCard() {
        compose.setContent {
            WebToAppTheme { _ ->
                var spec by remember { mutableStateOf(ModderSpec()) }
                ButtonActionsCard(spec = spec, enabled = true, onChange = { spec = it })
            }
        }
        compose.waitForIdle()

        listOf(
            GestureEvent.TAP,
            GestureEvent.LONG_PRESS,
            GestureEvent.SWIPE_UP
        ).forEach { event ->
            compose.onNodeWithText(eventLabel(event)).assertIsDisplayed()
        }
        compose.onNodeWithText(Strings.appModderMenuAdd).assertIsDisplayed()
    }

    @Test
    fun thePreviewRendersTheButtonAndReportsTheGesture() {
        var seen: GestureEvent? = null
        compose.setContent {
            WebToAppTheme { _ ->
                ModderPreviewCard(
                    design = ButtonDesign(text = "AI"),
                    behavior = ButtonBehavior(),
                    spec = ModderSpec(),
                    onGesture = { seen = it }
                )
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText(Strings.appModderPreviewTitle).assertIsDisplayed()
        compose.onNodeWithText("AI").performClick()
        compose.mainClock.advanceTimeBy(500)
        compose.waitForIdle()

        assertTrue("a tap on the preview button must be reported", seen == GestureEvent.TAP)
    }

    @Test
    fun theTryOutDialogOpensAFullScreenPreview() {
        compose.setContent {
            WebToAppTheme { _ ->
                ModderPreviewCard(
                    design = ButtonDesign(text = "AI"),
                    behavior = ButtonBehavior(),
                    spec = ModderSpec(),
                    onGesture = { }
                )
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText(Strings.appModderPreviewTry).performClick()
        compose.waitForIdle()

        assertTrue(
            compose.onAllNodesWithText(Strings.appModderPreviewHint).fetchSemanticsNodes().size >= 2
        )
        compose.onNodeWithText(Strings.btnCancel).assertIsDisplayed()
    }
}
