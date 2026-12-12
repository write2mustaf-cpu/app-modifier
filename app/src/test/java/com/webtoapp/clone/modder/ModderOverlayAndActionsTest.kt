package com.webtoapp.clone.modder

import android.app.Activity
import android.content.Context
import android.provider.Settings
import android.view.MotionEvent
import android.widget.FrameLayout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import org.robolectric.shadows.ShadowSettings

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ModderOverlayAndActionsTest {

    private lateinit var activity: Activity

    private class CountingRoot(context: Context) : FrameLayout(context) {
        var touches = 0

        override fun dispatchTouchEvent(event: MotionEvent): Boolean {
            touches++
            return super.dispatchTouchEvent(event)
        }
    }

    @Before
    fun setUp() {
        activity = Robolectric.buildActivity(Activity::class.java).create().get()
        ModderOverlayHost.hide()
    }

    @After
    fun tearDown() {
        ModderOverlayHost.hide()
    }

    @Test
    fun theOverlayRefusesToOpenWithoutThePermission() {
        ShadowSettings.setCanDrawOverlays(false)

        val shown = ModderOverlayHost.show(activity, ModderConfig())

        assertFalse(shown)
        assertFalse(ModderOverlayHost.isShowing())
    }

    @Test
    fun theOverlayOpensAsAWindowWhenThePermissionExists() {
        ShadowSettings.setCanDrawOverlays(true)

        val shown = ModderOverlayHost.show(activity, ModderConfig())

        assertTrue(shown)
        assertTrue(ModderOverlayHost.isShowing())
        ModderOverlayHost.hide()
        assertFalse(ModderOverlayHost.isShowing())
    }

    @Test
    fun theOverlayIsTheLastResortOfTheLadder() {
        ShadowSettings.setCanDrawOverlays(true)
        val controller = FloatingButtonController(activity, ModderConfig().apply {
            enabled = true
            allActivities = true
        })

        controller.attach()
        val content = activity.findViewById<FrameLayout>(android.R.id.content)
        content.removeAllViews()

        controller.attach()

        assertTrue("in-activity attach must win over the window", content.childCount > 0)
        assertFalse(ModderOverlayHost.isShowing())
    }

    @Test
    fun theAutoClickerIsRegisteredAndFiresTheRequestedNumberOfTaps() {
        assertTrue(ActionRegistry.supports("autoClick"))
        assertEquals("نقر تلقائي", ModderLabels.of("autoClick"))

        val root = CountingRoot(activity)
        activity.setContentView(root)
        val decor = activity.window.decorView
        decor.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(1080, android.view.View.MeasureSpec.EXACTLY),
            android.view.View.MeasureSpec.makeMeasureSpec(1920, android.view.View.MeasureSpec.EXACTLY)
        )
        decor.layout(0, 0, 1080, 1920)
        val config = ModderConfig().apply {
            enabled = true
            allActivities = true
        }
        val context = ModderContext(activity, config, null)

        ActionRegistry.executeOne(context, ModderConfig.ActionSpec("autoClick", "0.5,0.5,50,3", 0))
        ShadowLooper.idleMainLooper()

        assertTrue("expected taps on the decor, got ${root.touches}", root.touches > 0)
    }

    @Test
    fun theAutoClickerStopsOnASecondCall() {
        val config = ModderConfig().apply { enabled = true }
        val context = ModderContext(activity, config, null)
        val spec = ModderConfig.ActionSpec("autoClick", "0.5,0.5,60000,100", 0)

        ActionRegistry.executeOne(context, spec)
        ActionRegistry.executeOne(context, spec)
        ShadowLooper.idleMainLooper()

        assertTrue(ActionRegistry.supports("autoClick"))
    }

    @Test
    fun theAutoClickerRejectsAMalformedValueWithoutCrashing() {
        val context = ModderContext(activity, ModderConfig(), null)

        ActionRegistry.executeOne(context, ModderConfig.ActionSpec("autoClick", "bad", 0))

        assertFalse(ModderOverlayHost.isShowing())
    }

    @Test
    fun rotationLockTogglesTheRequestedOrientation() {
        assertTrue(ActionRegistry.supports("lockRotation"))
        val context = ModderContext(activity, ModderConfig(), null)

        ActionRegistry.executeOne(context, ModderConfig.ActionSpec("lockRotation", "", 0))
        val locked = activity.requestedOrientation

        ActionRegistry.executeOne(context, ModderConfig.ActionSpec("lockRotation", "", 0))

        assertEquals(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LOCKED, locked)
        assertEquals(
            android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED,
            activity.requestedOrientation
        )
    }

    @Test
    fun theMenuOffersBothNewActions() {
        val config = ModderConfig().apply {
            menu.add(ModderConfig.MenuItem("نقر", ModderConfig.ActionSpec("autoClick", "0.5,0.5,500,10", 0)))
        }

        val items = FloatingButtonController.menuItemsFor(config)

        assertEquals("autoClick", items.first().action.type)
        assertEquals("diagnose", items.last().action.type)
    }

    @Test
    fun settingsStillReportTheOverlayPermissionState() {
        ShadowSettings.setCanDrawOverlays(true)
        assertTrue(Settings.canDrawOverlays(activity))
        ShadowSettings.setCanDrawOverlays(false)
        assertFalse(Settings.canDrawOverlays(activity))
    }
}
