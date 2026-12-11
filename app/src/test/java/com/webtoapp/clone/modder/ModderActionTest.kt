package com.webtoapp.clone.modder

import android.app.Activity
import android.content.ClipboardManager
import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ModderActionTest {

    private lateinit var activity: Activity
    private lateinit var controller: FloatingButtonController
    private lateinit var context: ModderContext

    @Before
    fun setUp() {
        activity = Robolectric.buildActivity(Activity::class.java).create().get()
        val config = ModderConfig.parse(
            """{"enabled": true, "allActivities": true, "events": {"tap": [{"type": "menu"}]}}"""
        )
        controller = FloatingButtonController(activity, config)
        context = controller.context()
    }

    private fun spec(type: String, value: String = ""): ModderConfig.ActionSpec =
        ModderConfig.ActionSpec(type, value, 0)

    @Test
    fun theRegistryKnowsEveryActionTheEditorCanEmit() {
        listOf(
            "menu", "toggleActivation", "toggleAnnouncement", "toggleFullscreen", "timer",
            "screenshot", "screenRecord", "copyText", "brightness", "volume", "nightMode",
            "openActivity", "openUrl", "openApp", "tapAt", "swipe", "runMacro", "recordMacro",
            "infoPanel", "closeApp", "restartApp", "clearCache", "hideButton"
        ).forEach { id ->
            assertTrue("action $id must be registered", ActionRegistry.supports(id))
        }
    }

    @Test
    fun copyTextPutsTheValueOnTheClipboard() {
        ActionRegistry.executeOne(context, spec("copyText", "hello modder"))

        val clipboard = activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        assertEquals("hello modder", clipboard.primaryClip?.getItemAt(0)?.text.toString())
    }

    @Test
    fun fullscreenTogglesTheSystemUiFlags() {
        val decor: View = activity.window.decorView

        ActionRegistry.executeOne(context, spec("toggleFullscreen", "on"))
        assertTrue(decor.systemUiVisibility and View.SYSTEM_UI_FLAG_FULLSCREEN != 0)

        ActionRegistry.executeOne(context, spec("toggleFullscreen", "off"))
        assertEquals(View.SYSTEM_UI_FLAG_VISIBLE, decor.systemUiVisibility)
    }

    @Test
    fun brightnessIsAppliedToTheWindow() {
        ActionRegistry.executeOne(context, spec("brightness", "80"))

        assertEquals(0.8f, activity.window.attributes.screenBrightness, 0.001f)
    }

    @Test
    fun clearCacheRemovesTheCachedFiles() {
        val cached = java.io.File(activity.cacheDir, "payload.bin")
        cached.writeBytes(ByteArray(2048))
        assertTrue(cached.exists())

        ActionRegistry.executeOne(context, spec("clearCache"))

        assertTrue(!cached.exists())
    }

    @Test
    fun theInfoPanelIsAddedAndRemoved() {
        ActionRegistry.executeOne(context, spec("infoPanel"))
        assertTrue(InfoPanelView.isShowing())

        ActionRegistry.executeOne(context, spec("infoPanel"))
        assertTrue(!InfoPanelView.isShowing())
    }

    @Test
    fun theTimerOverlayDoesNotCloseTheApp() {
        ActionRegistry.executeOne(context, spec("timer", "5"))

        assertTrue(TimerOverlay.isShowing())
        assertTrue("the activity must stay alive", !activity.isFinishing)
        TimerOverlay.dismiss()
    }

    @Test
    fun openUrlStartsAViewIntent() {
        ActionRegistry.executeOne(context, spec("openUrl", "https://example.com"))

        val intent = shadowOf(activity).nextStartedActivity
        assertNotNull(intent)
        assertEquals("https://example.com", intent.data.toString())
    }

    @Test
    fun openActivityRewritesTheOriginalPackageToTheClone() {
        val renamed = ModderConfig.parse(
            """{"enabled": true, "allActivities": true, "targetPackage": "com.orig"}"""
        )
        val renamedContext = FloatingButtonController(activity, renamed).context()

        assertEquals(
            activity.packageName + ".SettingsActivity",
            renamedContext.qualify("com.orig.SettingsActivity")
        )
        assertEquals(activity.packageName + ".Relative", renamedContext.qualify(".Relative"))
        assertEquals("com.other.Main", renamedContext.qualify("com.other.Main"))
    }

    @Test
    fun aFailingActionNeverEscapesTheRegistry() {
        ActionRegistry.executeOne(context, spec("brightness", "not-a-number"))
        ActionRegistry.executeOne(context, spec("actionThatDoesNotExist"))

        assertEquals(1f, activity.window.attributes.screenBrightness.let { if (it < 0f) 1f else it }, 1f)
    }

    @Test
    fun aChainRunsEveryActionInOrder() {
        ActionRegistry.execute(
            context,
            listOf(spec("copyText", "one"), spec("brightness", "40"))
        )
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()

        val clipboard = activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        assertEquals("one", clipboard.primaryClip?.getItemAt(0)?.text.toString())
        assertEquals(0.4f, activity.window.attributes.screenBrightness, 0.001f)
    }

    @Test
    fun hideButtonDetachesTheInjectedView() {
        controller.attach()
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(root.childCount > 0)

        ActionRegistry.executeOne(context, spec("hideButton"))

        assertEquals(0, root.childCount)
    }

    @Test
    fun theActivationTogglePersistsAndFlipsBack() {
        assertTrue(!FeatureFlags.isDisabled(activity, FeatureFlags.ACTIVATION))

        ActionRegistry.executeOne(context, spec("toggleActivation"))
        assertTrue(FeatureFlags.isDisabled(activity, FeatureFlags.ACTIVATION))

        ActionRegistry.executeOne(context, spec("toggleActivation"))
        assertTrue(!FeatureFlags.isDisabled(activity, FeatureFlags.ACTIVATION))
    }

    @Test
    fun theAnnouncementTogglePersists() {
        ActionRegistry.executeOne(context, spec("toggleAnnouncement"))

        assertTrue(FeatureFlags.isDisabled(activity, FeatureFlags.ANNOUNCEMENT))
    }

    @Test
    fun theMenuShowsTheConfiguredItems() {
        val config = ModderConfig.parse(
            """
            {"enabled": true, "allActivities": true,
             "menu": [{"label": "Shot", "action": {"type": "screenshot"}}]}
            """.trimIndent()
        )
        val local = FloatingButtonController(activity, config)
        local.showMenu()

        assertTrue(ModderMenuView.isShowing())
        ModderMenuView.dismissAll()
        assertTrue(!ModderMenuView.isShowing())
        assertNotNull(FrameLayout.LayoutParams(1, 1))
    }
}
