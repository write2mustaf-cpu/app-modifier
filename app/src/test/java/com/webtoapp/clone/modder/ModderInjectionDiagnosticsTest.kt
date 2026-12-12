package com.webtoapp.clone.modder

import android.app.Activity
import android.view.ViewGroup
import com.webtoapp.clone.CloneDiagnostics
import com.webtoapp.clone.CloneInjectedButton
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ModderInjectionDiagnosticsTest {

    private fun config() = ModderConfig().apply {
        enabled = true
        allActivities = true
    }

    private fun attach(): Pair<Activity, FloatingButtonController> {
        val activity = Robolectric.buildActivity(Activity::class.java).create().get()
        val controller = FloatingButtonController(activity, config())
        controller.attach()
        return activity to controller
    }

    @Test
    fun theDiagnosticsActionIsRegisteredLikeEveryOtherAction() {
        assertTrue(ActionRegistry.supports("diagnose"))
        assertEquals("تشخيص الحقن", ModderLabels.of("diagnose"))
    }

    @Test
    fun theMenuAlwaysEndsWithTheDiagnosticsEntry() {
        val (_, controller) = attach()

        assertEquals("diagnose", controller.menuItems().last().action.type)
    }

    @Test
    fun aConfiguredMenuKeepsItsItemsAndStillOffersDiagnostics() {
        val withMenu = config().apply {
            menu.add(ModderConfig.MenuItem("Shot", ModderConfig.ActionSpec("screenshot", "", 0)))
        }
        val activity = Robolectric.buildActivity(Activity::class.java).create().get()
        val controller = FloatingButtonController(activity, withMenu)
        controller.attach()

        val items = controller.menuItems()

        assertEquals(2, items.size)
        assertEquals("screenshot", items.first().action.type)
        assertEquals("diagnose", items.last().action.type)
    }

    @Test
    fun theButtonLandsInTheContentFrameWithAHighZ() {
        val (activity, controller) = attach()
        val content = activity.findViewById<ViewGroup>(android.R.id.content)
        val button = content.getChildAt(content.childCount - 1)

        assertTrue(button is CloneInjectedButton)
        assertEquals("the button must be the last child so nothing paints over it",
            content.childCount - 1, content.indexOfChild(button))
        assertTrue("z must lift the button above the page content",
            button.translationZ > 10f)
        assertTrue(controller.isAttached())
    }

    @Test
    fun everyInjectionStepLeavesATrace() {
        attach()

        val log = CloneDiagnostics.recent()

        assertTrue("attach must be logged: $log", log.contains("button attached to"))
        assertTrue("the first attach must be confirmed: $log", log.contains("badge: first attach"))
    }

    @Test
    fun theBadgeFiresOnlyOncePerProcess() {
        attach()
        val first = CloneDiagnostics.recent().split("badge: first attach").size - 1

        attach()

        val second = CloneDiagnostics.recent().split("badge: first attach").size - 1
        assertEquals("the badge is a first-run confirmation, not a repeated nag", first, second)
        ModderBadge.resetForTest()
    }

    @Test
    fun theReportCoversEveryDiagnosisPoint() {
        val (activity, _) = attach()

        val report = ModderDiagnostics.report(activity)

        (1..11).forEach { point ->
            assertTrue("point $point missing from the report", report.contains("[$point]"))
        }
        assertTrue(report.contains("CloneProcessProvider"))
        assertTrue(report.contains("modder_config.json"))
        assertFalse(report.isBlank())
    }
}
