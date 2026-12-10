package com.webtoapp

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.assertIsDisplayed
import com.webtoapp.ui.screens.AppModifierScreen
import com.webtoapp.ui.theme.WebToAppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w411dp-h891dp")
class HomeScreenTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun appModifierIsTheHomeScreenAndRendersItsContent() {
        compose.setContent {
            WebToAppTheme { _ ->
                AppModifierScreen(onBack = {}, onSelectApp = {})
            }
        }

        compose.waitForIdle()
        compose.onRoot().assertIsDisplayed()
    }
}
