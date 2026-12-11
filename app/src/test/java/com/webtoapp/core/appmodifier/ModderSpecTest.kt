package com.webtoapp.core.appmodifier

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModderSpecTest {

    @Test
    fun withEventReplacesOnlyThatGesture() {
        val spec = ModderSpec()
            .withEvent(GestureEvent.TAP, listOf(ActionSpec(ActionType.MENU)))
            .withEvent(GestureEvent.LONG_PRESS, listOf(ActionSpec(ActionType.TIMER)))
            .withEvent(GestureEvent.LONG_PRESS, listOf(ActionSpec(ActionType.SCREENSHOT)))

        assertEquals(1, spec.actionsFor(GestureEvent.TAP).size)
        assertEquals(ActionType.MENU, spec.actionsFor(GestureEvent.TAP).single().type)
        assertEquals(ActionType.SCREENSHOT, spec.actionsFor(GestureEvent.LONG_PRESS).single().type)
        assertEquals(2, spec.configuredCount())
    }

    @Test
    fun anEmptyChainRemovesTheGesture() {
        val spec = ModderSpec()
            .withEvent(GestureEvent.TAP, listOf(ActionSpec(ActionType.MENU)))
            .withEvent(GestureEvent.TAP, emptyList())

        assertTrue(spec.actionsFor(GestureEvent.TAP).isEmpty())
        assertEquals(0, spec.configuredCount())
        assertFalse(spec.events.containsKey(GestureEvent.TAP))
    }

    @Test
    fun theCountCountsEveryConfiguredGestureAction() {
        val spec = ModderSpec(
            events = mapOf(
                GestureEvent.TAP to listOf(ActionSpec(ActionType.MENU)),
                GestureEvent.SWIPE_UP to listOf(
                    ActionSpec(ActionType.VOLUME, "+10"),
                    ActionSpec(ActionType.BRIGHTNESS, "50", 200)
                )
            ),
            menu = listOf(MenuItemSpec("Shot", ActionSpec(ActionType.SCREENSHOT)))
        )

        assertEquals(3, spec.configuredCount())
    }

    @Test
    fun actionsThatNeedAValueDeclareOne() {
        assertTrue(ActionType.OPEN_URL.needsValue)
        assertTrue(ActionType.TAP_AT.needsValue)
        assertTrue(ActionType.SWIPE.needsValue)
        assertFalse(ActionType.SCREENSHOT.needsValue)
        assertFalse(ActionType.MENU.needsValue)
    }

    @Test
    fun everyActionHasAUniqueRuntimeId() {
        ActionType.entries.forEach { type ->
            assertTrue("${type.name} has no runtime id", type.id.isNotBlank())
        }
        assertEquals(ActionType.entries.size, ActionType.entries.map { it.id }.toSet().size)
    }

    @Test
    fun theMenuStopsAtTheLimitInsteadOfDroppingItemsLater() {
        var spec = ModderSpec()
        repeat(ModderSpec.MAX_MENU_ITEMS + 3) { index ->
            spec = spec.withMenuItem(
                MenuItemSpec("item$index", ActionSpec(ActionType.SCREENSHOT))
            )
        }

        assertEquals(ModderSpec.MAX_MENU_ITEMS, spec.menu.size)
        assertFalse(spec.canAddMenuItem)
        assertEquals(spec.menu, spec.normalized().menu)
    }

    @Test
    fun theBehaviourClampsToTheSafeRange() {
        val behavior = ButtonBehavior(
            fixedX = 1.4f,
            fixedY = -0.3f,
            autoHideSeconds = 500
        ).normalized()

        assertEquals(1f, behavior.fixedX, 0.001f)
        assertEquals(0f, behavior.fixedY, 0.001f)
        assertEquals(120, behavior.autoHideSeconds)
    }
}
