package com.webtoapp.clone.modder

import android.app.Activity
import android.widget.TextView
import com.webtoapp.core.appmodifier.ActionSpec
import com.webtoapp.core.appmodifier.ActionType
import com.webtoapp.core.appmodifier.AppModifyConfig
import com.webtoapp.core.appmodifier.ButtonBehavior
import com.webtoapp.core.appmodifier.ButtonDesign
import com.webtoapp.core.appmodifier.CloneConfigBuilder
import com.webtoapp.core.appmodifier.GestureEvent
import com.webtoapp.core.appmodifier.InstalledAppInfo
import com.webtoapp.core.appmodifier.ModderSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ModderLockAndSectionsTest {

    private lateinit var activity: Activity

    @Before
    fun setUp() {
        activity = Robolectric.buildActivity(Activity::class.java).create().get()
        ModderLock.resetForTest()
        ModderMenuView.dismissAll()
    }

    private fun model(password: String) = AppModifyConfig(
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
        buttonDesign = ButtonDesign(text = "AI"),
        modder = ModderSpec(
            events = mapOf(GestureEvent.TAP to listOf(ActionSpec(ActionType.MENU))),
            lockPassword = password
        )
    )

    @Test
    fun theLockPasswordSurvivesTheExportPath() {
        val json = CloneConfigBuilder.modderJson(model("1234"))
        val parsed = ModderConfig.parse(json)

        assertEquals("1234", parsed!!.lockPassword)
    }

    @Test
    fun anEmptyPasswordMeansNoLock() {
        val parsed = ModderConfig.parse(CloneConfigBuilder.modderJson(model("")))!!

        assertFalse(ModderLock.isLocked(parsed))
    }

    @Test
    fun aSetPasswordLocksTheButton() {
        val parsed = ModderConfig.parse(CloneConfigBuilder.modderJson(model("1234")))!!

        assertTrue(ModderLock.isLocked(parsed))
    }

    @Test
    fun theActionRunsImmediatelyWhenThereIsNoLock() {
        var ran = false
        ModderLock.guard(ModderContext(activity, ModderConfig(), null)) { ran = true }

        assertTrue(ran)
    }

    @Test
    fun theActionWaitsForThePasswordWhenLocked() {
        val config = ModderConfig().apply { lockPassword = "1234" }
        var ran = false

        ModderLock.guard(ModderContext(activity, config, null)) { ran = true }

        assertFalse("the action must not run before the password is entered", ran)
    }

    @Test
    fun theKeyboardFadeFlagSurvivesTheExportPath() {
        val config = model("").copy(
            modder = ModderSpec(behavior = ButtonBehavior(hideOnKeyboard = true))
        )
        val parsed = ModderConfig.parse(CloneConfigBuilder.modderJson(config))!!

        assertTrue(parsed.hideOnKeyboard)
    }

    @Test
    fun theKeyboardFadeIsOffByDefault() {
        val parsed = ModderConfig.parse(CloneConfigBuilder.modderJson(model("")))!!

        assertFalse(parsed.hideOnKeyboard)
    }

    @Test
    fun sectionsGroupTheActions() {
        assertEquals(ModderSections.TOOLS, ModderSections.of("screenshot"))
        assertEquals(ModderSections.TOOLS, ModderSections.of("autoClick"))
        assertEquals(ModderSections.CONTROL, ModderSections.of("brightness"))
        assertEquals(ModderSections.CONTROL, ModderSections.of("lockRotation"))
        assertEquals(ModderSections.INFO, ModderSections.of("infoPanel"))
        assertEquals(ModderSections.INFO, ModderSections.of("diagnose"))
        assertEquals(ModderSections.TOOLS, ModderSections.of("somethingUnknown"))
    }

    @Test
    fun theMenuDrawsASectionHeaderBeforeEachGroup() {
        val config = ModderConfig().apply {
            enabled = true
            menu.add(ModderConfig.MenuItem("Shot", ModderConfig.ActionSpec("screenshot", "", 0)))
            menu.add(ModderConfig.MenuItem("Night", ModderConfig.ActionSpec("nightMode", "", 0)))
        }
        val context = ModderContext(activity, config, null)

        val menu = ModderMenuView.show(context, FloatingButtonController.menuItemsFor(config), null)

        val panel = menu!!.panel()
        val labels = (0 until panel.childCount)
            .mapNotNull { panel.getChildAt(it) as? TextView }
            .map { it.text.toString() }

        assertTrue("expected the tools header in $labels", labels.contains(ModderSections.TOOLS))
        assertTrue("expected the control header in $labels", labels.contains(ModderSections.CONTROL))
        assertTrue("expected the info header for diagnostics in $labels", labels.contains(ModderSections.INFO))
        ModderMenuView.dismissAll()
    }
}
