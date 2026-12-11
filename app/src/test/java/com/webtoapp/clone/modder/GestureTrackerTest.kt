package com.webtoapp.clone.modder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GestureTrackerTest {

    private fun tracker() = GestureTracker(10f, 40f)

    @Test
    fun aReleaseWithoutMovementIsATap() {
        val tracker = tracker()
        tracker.down(100f, 100f, 0L)
        assertEquals(ModderGestures.TAP, tracker.release(103f, 98f))
    }

    @Test
    fun movementBelowTheSlopIsStillATap() {
        val tracker = tracker()
        tracker.down(100f, 100f, 0L)
        tracker.move(106f, 100f)
        assertFalse(tracker.isMoved())
        assertEquals(ModderGestures.TAP, tracker.release(106f, 100f))
    }

    @Test
    fun movementBeyondTheSlopStartsADrag() {
        val tracker = tracker()
        tracker.down(100f, 100f, 0L)
        tracker.move(100f, 130f)
        assertTrue(tracker.isMoved())
    }

    @Test
    fun everySwipeDirectionIsReported() {
        val cases = mapOf(
            Pair(10f, -100f) to ModderGestures.SWIPE_UP,
            Pair(-10f, 100f) to ModderGestures.SWIPE_DOWN,
            Pair(-100f, 10f) to ModderGestures.SWIPE_LEFT,
            Pair(100f, -10f) to ModderGestures.SWIPE_RIGHT
        )
        cases.forEach { (delta, expected) ->
            val tracker = tracker()
            tracker.down(200f, 200f, 0L)
            tracker.move(200f + delta.first, 200f + delta.second)
            assertEquals("dx=${delta.first} dy=${delta.second}", expected, tracker.release(200f + delta.first, 200f + delta.second))
        }
    }

    @Test
    fun aShortDragThatDoesNotPassTheSwipeThresholdReportsNothing() {
        val tracker = tracker()
        tracker.down(100f, 100f, 0L)
        tracker.move(120f, 100f)
        assertNull(tracker.release(120f, 100f))
    }

    @Test
    fun longPressFiresOnceAndSuppressesTheTap() {
        val tracker = tracker()
        tracker.down(50f, 50f, 1000L)
        assertFalse(tracker.shouldLongPress(1200L, 500L))
        assertTrue(tracker.shouldLongPress(1600L, 500L))
        tracker.markLongPress()
        assertTrue(tracker.longPressFired())
        assertFalse(tracker.shouldLongPress(2000L, 500L))
        assertNull(tracker.release(50f, 50f))
    }

    @Test
    fun movingCancelsTheLongPress() {
        val tracker = tracker()
        tracker.down(50f, 50f, 1000L)
        tracker.move(50f, 200f)
        assertFalse(tracker.shouldLongPress(3000L, 500L))
    }
}
