package com.webtoapp.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import com.webtoapp.core.i18n.AppLanguage
import com.webtoapp.core.i18n.Strings
import com.webtoapp.ui.theme.WebToAppTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "ar-rSA-ldltr-w411dp-h891dp")
class AppModifierScreenTest {

    @get:Rule
    val compose = createComposeRule()

    @Before
    fun setUp() {
        Strings.setLanguage(AppLanguage.ARABIC)
    }

    @Test
    fun editorOffersCloneInstallOnly() {
        compose.setContent {
            WebToAppTheme { _ ->
                AppModifyFullScreen(packageName = "com.webtoapp.appmodifier", onBack = {})
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText(Strings.cloneInstall).assertIsDisplayed()
        assertEquals(0, compose.onAllNodesWithText("إنشاء اختصار").fetchSemanticsNodes().size)
        assertEquals(0, compose.onAllNodesWithText("موصى به").fetchSemanticsNodes().size)
        assertEquals(0, compose.onAllNodesWithText("وضع الإخراج").fetchSemanticsNodes().size)
    }

    @Test
    fun packageNameAndConfigSectionsAreVisible() {
        compose.setContent {
            WebToAppTheme { _ ->
                AppModifyFullScreen(packageName = "com.webtoapp.appmodifier", onBack = {})
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText(Strings.customPackageName).assertIsDisplayed()
        compose.onNodeWithText(Strings.appConfig).assertIsDisplayed()
        compose.onNodeWithText(Strings.appModifierIdentitySection).assertIsDisplayed()
    }
}
