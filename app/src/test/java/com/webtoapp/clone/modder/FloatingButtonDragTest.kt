package com.webtoapp.clone.modder

import android.app.Activity
import android.content.ClipboardManager
import android.content.Context
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import com.webtoapp.clone.CloneInjectedButton
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class FloatingButtonDragTest {

    private lateinit var activity: Activity
    private lateinit var root: FrameLayout
    private lateinit var controller: FloatingButtonController
    private lateinit var button: CloneInjectedButton

    private fun layout(controller: FloatingButtonController) {
        this.controller = controller
        controller.attach()
        root = activity.findViewById(android.R.id.content)
        root.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY)
        )
        root.layout(0, 0, 1080, 1920)
        button = root.getChildAt(root.childCount - 1) as CloneInjectedButton
        button.layout(0, 0, button.layoutParams.width, button.layoutParams.height)
        ShadowLooper.idleMainLooper()
    }

    private fun config(json: String): ModderConfig = ModderConfig.parse(json)

    private fun touch(action: Int, x: Float, y: Float) {
        val event = MotionEvent.obtain(0L, 10L, action, x, y, 0)
        try {
            button.dispatchTouchEvent(event)
        } finally {
            event.recycle()
        }
    }

    private fun drag(fromX: Float, fromY: Float, toX: Float, toY: Float) {
        touch(MotionEvent.ACTION_DOWN, fromX, fromY)
        touch(MotionEvent.ACTION_MOVE, (fromX + toX) / 2f, (fromY + toY) / 2f)
        touch(MotionEvent.ACTION_MOVE, toX, toY)
        touch(MotionEvent.ACTION_UP, toX, toY)
    }

    @Before
    fun setUp() {
        activity = Robolectric.buildActivity(Activity::class.java).create().get()
    }

    @Test
    fun draggingMovesTheButton() {
        layout(
            FloatingButtonController(
                activity,
                config("""{"enabled": true, "allActivities": true, "behavior": {"mode": "DRAGGABLE", "fixedX": 0.1, "fixedY": 0.1}}""")
            )
        )
        val startX = button.x
        val startY = button.y

        drag(startX + 20f, startY + 20f, startX + 220f, startY + 320f)

        assertTrue("x must grow", button.x > startX)
        assertTrue("y must grow", button.y > startY)
    }

    @Test
    fun theButtonNeverLeavesTheParentBounds() {
        layout(
            FloatingButtonController(
                activity,
                config("""{"enabled": true, "allActivities": true, "behavior": {"mode": "DRAGGABLE", "fixedX": 0.1, "fixedY": 0.1}}""")
            )
        )
        val startX = button.x
        val startY = button.y

        drag(startX + 10f, startY + 10f, 5000f, 5000f)

        assertTrue(button.x + button.width <= root.width)
        assertTrue(button.y + button.height <= root.height)
        assertTrue(button.x >= 0f)
        assertTrue(button.y >= 0f)
    }

    @Test
    fun releasingNearTheRightEdgeSnapsToTheRightEdge() {
        layout(
            FloatingButtonController(
                activity,
                config("""{"enabled": true, "allActivities": true, "behavior": {"mode": "DRAGGABLE", "fixedX": 0.1, "fixedY": 0.1}}""")
            )
        )
        val startX = button.x
        val startY = button.y

        drag(startX + 10f, startY + 10f, root.width - 40f, startY + 200f)

        assertEquals(root.width - button.width.toFloat(), button.snapTargetX(), 0.5f)
    }

    @Test
    fun theSnapTargetRespectsTheLayoutDirection() {
        layout(
            FloatingButtonController(
                activity,
                config("""{"enabled": true, "allActivities": true, "behavior": {"mode": "DRAGGABLE", "fixedX": 0.1, "fixedY": 0.5}}""")
            )
        )
        val maxX = root.width - button.width.toFloat()

        button.layoutDirection = View.LAYOUT_DIRECTION_LTR
        button.x = maxX / 4f
        assertEquals("LTR keeps the left half on the left edge", 0f, button.snapTargetX(), 0.5f)

        button.layoutDirection = View.LAYOUT_DIRECTION_RTL
        assertEquals("RTL mirrors the left half to the right edge", maxX, button.snapTargetX(), 0.5f)
    }

    @Test
    fun aFixedButtonIgnoresDragging() {
        layout(
            FloatingButtonController(
                activity,
                config("""{"enabled": true, "allActivities": true, "behavior": {"mode": "FIXED", "fixedX": 0.3, "fixedY": 0.6}}""")
            )
        )
        val startX = button.x
        val startY = button.y

        drag(startX + 20f, startY + 20f, startX + 400f, startY + 400f)

        assertEquals(startX, button.x, 0.5f)
        assertEquals(startY, button.y, 0.5f)
    }

    @Test
    fun thePositionIsRememberedAcrossAttachments() {
        layout(
            FloatingButtonController(
                activity,
                config("""{"enabled": true, "allActivities": true, "behavior": {"mode": "DRAGGABLE", "fixedX": 0.1, "fixedY": 0.1, "rememberPosition": true}}""")
            )
        )
        val startX = button.x
        val startY = button.y
        drag(startX + 20f, startY + 20f, startX + 300f, startY + 260f)
        val movedX = button.x
        val movedY = button.y

        controller.detach()
        layout(
            FloatingButtonController(
                activity,
                config("""{"enabled": true, "allActivities": true, "behavior": {"mode": "DRAGGABLE", "fixedX": 0.1, "fixedY": 0.1, "rememberPosition": true}}""")
            )
        )

        assertEquals(movedX, button.x, 1f)
        assertEquals(movedY, button.y, 1f)
    }

    @Test
    fun autoHideMakesTheButtonDormantAndTheFirstTapOnlyWakesIt() {
        layout(
            FloatingButtonController(
                activity,
                config(
                    """{"enabled": true, "allActivities": true,
                       "behavior": {"mode": "FIXED", "fixedX": 0.5, "fixedY": 0.5, "autoHideSeconds": 2},
                       "events": {"tap": [{"type": "copyText", "value": "fired"}]}}"""
                )
            )
        )

        ShadowLooper.idleMainLooper(2_500L, java.util.concurrent.TimeUnit.MILLISECONDS)
        assertTrue("the button must be dormant after the timeout", button.isDormant)

        touch(MotionEvent.ACTION_DOWN, button.x + 10f, button.y + 10f)
        touch(MotionEvent.ACTION_UP, button.x + 10f, button.y + 10f)
        ShadowLooper.idleMainLooper(400L, java.util.concurrent.TimeUnit.MILLISECONDS)

        assertFalse(button.isDormant)
        val clipboard = activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        assertTrue("the waking tap must not run the action", clipboard.primaryClip == null)
    }

    @Test
    fun aTapRunsTheBoundAction() {
        layout(
            FloatingButtonController(
                activity,
                config(
                    """{"enabled": true, "allActivities": true,
                       "behavior": {"mode": "FIXED", "fixedX": 0.5, "fixedY": 0.5},
                       "events": {"tap": [{"type": "copyText", "value": "tap-ran"}]}}"""
                )
            )
        )

        touch(MotionEvent.ACTION_DOWN, button.x + 10f, button.y + 10f)
        touch(MotionEvent.ACTION_UP, button.x + 10f, button.y + 10f)
        ShadowLooper.idleMainLooper(400L, java.util.concurrent.TimeUnit.MILLISECONDS)

        val clipboard = activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        assertEquals("tap-ran", clipboard.primaryClip?.getItemAt(0)?.text.toString())
    }

    @Test
    fun aSwipeUpRunsTheSwipeAction() {
        layout(
            FloatingButtonController(
                activity,
                config(
                    """{"enabled": true, "allActivities": true,
                       "behavior": {"mode": "FIXED", "fixedX": 0.5, "fixedY": 0.5},
                       "events": {"swipeUp": [{"type": "copyText", "value": "swipe-ran"}]}}"""
                )
            )
        )
        val x = button.x + 10f
        val y = button.y + 10f

        touch(MotionEvent.ACTION_DOWN, x, y)
        touch(MotionEvent.ACTION_MOVE, x, y - 200f)
        touch(MotionEvent.ACTION_UP, x, y - 200f)
        ShadowLooper.idleMainLooper(400L, java.util.concurrent.TimeUnit.MILLISECONDS)

        val clipboard = activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        assertEquals("swipe-ran", clipboard.primaryClip?.getItemAt(0)?.text.toString())
    }

    @Test
    fun theButtonIsRemovedWhenTheControllerDetaches() {
        layout(
            FloatingButtonController(
                activity,
                config("""{"enabled": true, "allActivities": true}""")
            )
        )
        assertNotNull(button.parent)

        controller.detach()

        assertEquals(0, root.childCount)
    }
}
