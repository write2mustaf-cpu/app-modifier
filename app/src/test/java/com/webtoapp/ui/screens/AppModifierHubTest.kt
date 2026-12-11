package com.webtoapp.ui.screens

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.webtoapp.core.i18n.AppLanguage
import com.webtoapp.core.i18n.Strings
import com.webtoapp.core.i18n.StringsF
import com.webtoapp.ui.theme.WebToAppTheme
import org.junit.After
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
class AppModifierHubTest {

    @get:Rule
    val compose = createComposeRule()

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        Strings.setLanguage(AppLanguage.ARABIC)
    }

    @After
    fun tearDown() {
        Strings.setLanguage(AppLanguage.ARABIC)
    }

    @Test
    fun welcomeShowsTaglinePrimaryActionAndMenu() {
        var appsOpened = false
        compose.setContent {
            WebToAppTheme { _ ->
                AppModifierHubScreen(
                    onOpenApps = { appsOpened = true },
                    onOpenSettings = {},
                    onOpenAbout = {},
                    onBack = {}
                )
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText(Strings.appModifierWelcomeTagline).assertIsDisplayed()
        compose.onNodeWithText(Strings.appModifierManageApps).assertIsDisplayed()
        compose.onNodeWithText(Strings.appModifierManageApps).performClick()
        assertTrue(appsOpened)
        assertEquals(
            0,
            compose.onAllNodesWithText(Strings.appModifierLoading).fetchSemanticsNodes().size
        )
    }

    @Test
    fun dropdownReachesSettingsAndAbout() {
        var settings = false
        var about = false
        compose.setContent {
            WebToAppTheme { _ ->
                AppModifierHubScreen(
                    onOpenApps = {},
                    onOpenSettings = { settings = true },
                    onOpenAbout = { about = true },
                    onBack = {}
                )
            }
        }
        compose.waitForIdle()

        compose.onNodeWithContentDescription(Strings.appModifierMoreOptions).performClick()
        compose.waitForIdle()
        compose.onNodeWithText(Strings.appModifierAppSettings).performClick()
        assertTrue(settings)

        compose.onNodeWithContentDescription(Strings.appModifierMoreOptions).performClick()
        compose.waitForIdle()
        compose.onNodeWithText(Strings.appModifierAboutApp).performClick()
        assertTrue(about)
    }

    @Test
    fun homeScreenHoldsOnlyAppManagement() {
        compose.setContent {
            WebToAppTheme { _ ->
                AppModifierHubScreen(
                    onOpenApps = {},
                    onOpenSettings = {},
                    onOpenAbout = {},
                    onBack = {}
                )
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText(Strings.appModifierManageApps).assertIsDisplayed()
        listOf(
            Strings.appModifierAppSettings,
            Strings.appModifierAboutApp,
            Strings.appModifierDisplayMode,
            Strings.appModifierLanguageSection
        ).forEach {
            assertEquals(0, compose.onAllNodesWithText(it).fetchSemanticsNodes().size)
        }
    }

    @Test
    fun settingsScreenShowsAppearanceLanguageAndInteractionControls() {
        compose.setContent {
            WebToAppTheme { _ ->
                AppModifierSettingsScreen(onBack = {})
            }
        }
        compose.waitForIdle()

        listOf(
            Strings.appModifierAppearance,
            Strings.appModifierDisplayMode,
            Strings.appModifierFontSize,
            Strings.appModifierCornerStyle,
            Strings.appModifierAccentColor,
            Strings.appModifierLanguageSection,
            Strings.appModifierBehaviorSection,
            Strings.appModifierAnimations,
            Strings.appModifierHaptics,
            Strings.appModifierDescriptions
        ).forEach { compose.onNodeWithText(it).performScrollTo().assertIsDisplayed() }
    }

    @Test
    fun selectingALanguageSwitchesTheActiveStrings() {
        compose.setContent {
            WebToAppTheme { _ ->
                AppModifierSettingsScreen(onBack = {})
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText(AppLanguage.ENGLISH.nativeName).performScrollTo().performClick()
        compose.waitForIdle()

        assertEquals(AppLanguage.ENGLISH, Strings.currentLanguage.value)
    }

    @Test
    fun settingsListShowsEverySupportLink() {
        compose.setContent {
            WebToAppTheme { _ ->
                AppModifierSettingsScreen(onBack = {})
            }
        }
        compose.waitForIdle()

        listOf(
            Strings.appModifierSupportEmail,
            Strings.appModifierSupportUpdates,
            Strings.appModifierSupportTelegram,
            Strings.appModifierSupportGroup,
            Strings.appModifierSupportFacebook,
            Strings.appModifierSupportShamCash
        ).forEach { compose.onNodeWithText(it).performScrollTo().assertIsDisplayed() }
    }

    @Test
    fun shamCashTapCopiesTheIdentifier() {
        compose.setContent {
            WebToAppTheme { _ ->
                AppModifierSettingsScreen(onBack = {})
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText(Strings.appModifierSupportShamCash).performScrollTo().performClick()

        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = clipboard.primaryClip
        assertEquals(AppModifierLinks.SHAM_CASH, clip?.getItemAt(0)?.text?.toString())
    }

    @Test
    fun aboutScreenShowsVersionAndPackage() {
        compose.setContent {
            WebToAppTheme { _ ->
                AppModifierAboutScreen(onBack = {})
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText(Strings.appModifierAboutVersion).assertIsDisplayed()
        compose.onNodeWithText(Strings.appModifierAboutPackage).assertIsDisplayed()
        compose.onNodeWithText(context.packageName).assertIsDisplayed()
    }

    @Test
    fun supportLinkConstantsAreTheRequestedOnes() {
        assertEquals("mwings740@gmail.com", AppModifierLinks.EMAIL)
        assertEquals("https://t.me/SourceForging", AppModifierLinks.UPDATES)
        assertEquals("https://t.me/+SiOMr4JAU8thZDFk", AppModifierLinks.TELEGRAM_CHANNEL)
        assertEquals("https://t.me/+ZXt8aHvs5ok2ZjM0", AppModifierLinks.SUPPORT_GROUP)
        assertEquals("https://www.facebook.com/share/1DuqpyXuTa/", AppModifierLinks.FACEBOOK)
        assertEquals("963793dbb5e910b81683981b2c8fd9f6", AppModifierLinks.SHAM_CASH)
    }

    @Test
    fun apkToolButtonOpensTheUnpacker() {
        var opened = false
        compose.setContent {
            WebToAppTheme { _ ->
                AppModifierHubScreen(
                    onOpenApps = {},
                    onOpenSettings = {},
                    onOpenAbout = {},
                    onBack = {},
                    onOpenApkTool = { opened = true }
                )
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText(StringsF.apkToolTitle).assertIsDisplayed()
        compose.onNodeWithText(StringsF.apkToolTitle).performClick()
        assertTrue(opened)
    }
}
