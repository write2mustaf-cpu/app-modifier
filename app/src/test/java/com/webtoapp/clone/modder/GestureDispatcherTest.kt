package com.webtoapp.clone.modder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class GestureDispatcherTest {

    private val seen = mutableListOf<String>()
    private val dispatcher = GestureDispatcher({ gesture -> seen.add(gesture) })

    @Test
    fun aSingleTapIsDeliveredAfterTheDoubleTapWindow() {
        dispatcher.tap()
        assertTrue(seen.isEmpty())
        ShadowLooper.idleMainLooper(300L, java.util.concurrent.TimeUnit.MILLISECONDS)
        assertEquals(listOf(ModderGestures.TAP), seen)
    }

    @Test
    fun twoQuickTapsBecomeADoubleTapAndSuppressTheSingleTap() {
        dispatcher.tap()
        dispatcher.tap()
        ShadowLooper.idleMainLooper(400L, java.util.concurrent.TimeUnit.MILLISECONDS)
        assertEquals(listOf(ModderGestures.DOUBLE_TAP), seen)
    }

    @Test
    fun aLongPressCancelsThePendingTap() {
        dispatcher.tap()
        dispatcher.longPress()
        ShadowLooper.idleMainLooper(400L, java.util.concurrent.TimeUnit.MILLISECONDS)
        assertEquals(listOf(ModderGestures.LONG_PRESS), seen)
    }

    @Test
    fun aSwipeCancelsThePendingTap() {
        dispatcher.tap()
        dispatcher.swipe(ModderGestures.SWIPE_UP)
        ShadowLooper.idleMainLooper(400L, java.util.concurrent.TimeUnit.MILLISECONDS)
        assertEquals(listOf(ModderGestures.SWIPE_UP), seen)
    }

    @Test
    fun aTapAfterTheWindowStartsANewCycle() {
        dispatcher.tap()
        ShadowLooper.idleMainLooper(300L, java.util.concurrent.TimeUnit.MILLISECONDS)
        dispatcher.tap()
        ShadowLooper.idleMainLooper(300L, java.util.concurrent.TimeUnit.MILLISECONDS)
        assertEquals(listOf(ModderGestures.TAP, ModderGestures.TAP), seen)
    }
}
