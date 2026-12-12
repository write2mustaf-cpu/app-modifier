package com.webtoapp.clone

import android.app.Activity
import android.app.Application
import android.view.ViewGroup
import androidx.test.core.app.ApplicationProvider
import com.webtoapp.clone.modder.ModderConfig
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class CloneActivityRouterTest {

    private val application: Application = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        CloneActivityRouter.resetForTest()
    }

    @After
    fun tearDown() {
        CloneActivityRouter.resetForTest()
    }

    private fun config(targets: List<String>) = CloneConfig().apply {
        injectAllActivities = false
        targetActivities = targets
        overlayEnabled = true
        announcementEnabled = true
        buttonText = "AI"
    }

    @Test
    fun theButtonIsAttachedToASelectedActivity() {
        CloneActivityRouter.installWith(application, config(listOf(Activity::class.java.name)))

        val activity = Robolectric.buildActivity(Activity::class.java).create().get()
        val content = activity.findViewById<ViewGroup>(android.R.id.content)

        assertTrue("the injected button must be a child of the activity content", content.childCount > 0)
        assertTrue(content.getChildAt(content.childCount - 1) is CloneInjectedButton)
    }

    @Test
    fun anActivityThatWasNotSelectedIsNeverTouched() {
        CloneActivityRouter.installWith(application, config(listOf("com.example.Other")))

        val activity = Robolectric.buildActivity(Activity::class.java).create().get()
        val content = activity.findViewById<ViewGroup>(android.R.id.content)

        assertEquals(0, content.childCount)
    }

    @Test
    fun injectionIsOffWhenTheButtonSwitchIsOff() {
        val off = config(listOf(Activity::class.java.name)).apply { overlayEnabled = false }
        CloneActivityRouter.installWith(
            application,
            off,
            ModderConfig().apply {
                enabled = false
                allActivities = true
            }
        )

        val activity = Robolectric.buildActivity(Activity::class.java).create().get()
        val content = activity.findViewById<ViewGroup>(android.R.id.content)

        assertEquals(0, content.childCount)
    }

    @Test
    fun injectAllActivitiesHooksAnyScreen() {
        val all = config(emptyList()).apply { injectAllActivities = true }
        CloneActivityRouter.installWith(application, all)

        val activity = Robolectric.buildActivity(Activity::class.java).create().get()
        val content = activity.findViewById<ViewGroup>(android.R.id.content)

        assertTrue(content.childCount > 0)
    }

    @Test
    fun theButtonIsRemovedWhenTheActivityGoesAway() {
        CloneActivityRouter.installWith(application, config(listOf(Activity::class.java.name)))

        val controller = Robolectric.buildActivity(Activity::class.java).create()
        val activity = controller.get()
        val content = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(content.childCount > 0)

        controller.destroy()
        assertEquals(0, content.childCount)
    }
}
