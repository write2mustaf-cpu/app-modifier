package com.webtoapp.core.appmodifier

enum class ButtonMode {
    FIXED,
    DRAGGABLE
}

enum class GestureEvent(val jsonName: String) {
    TAP("tap"),
    DOUBLE_TAP("doubleTap"),
    LONG_PRESS("longPress"),
    SWIPE_UP("swipeUp"),
    SWIPE_DOWN("swipeDown"),
    SWIPE_LEFT("swipeLeft"),
    SWIPE_RIGHT("swipeRight")
}

enum class ActionType(val id: String, val needsValue: Boolean, val valueHint: String) {
    NONE("none", false, ""),
    MENU("menu", false, ""),
    TOGGLE_ACTIVATION("toggleActivation", false, ""),
    TOGGLE_ANNOUNCEMENT("toggleAnnouncement", false, ""),
    TOGGLE_FULLSCREEN("toggleFullscreen", false, ""),
    TIMER("timer", false, ""),
    SCREENSHOT("screenshot", false, ""),
    SCREEN_RECORD("screenRecord", true, "120s"),
    COPY_TEXT("copyText", true, ""),
    BRIGHTNESS("brightness", true, "+10"),
    VOLUME("volume", true, "+10"),
    NIGHT_MODE("nightMode", false, ""),
    OPEN_ACTIVITY("openActivity", true, "com.app.SettingsActivity"),
    OPEN_URL("openUrl", true, "https://"),
    OPEN_APP("openApp", true, "com.example.app"),
    TAP_AT("tapAt", true, "0.5,0.5"),
    SWIPE("swipe", true, "0.5,0.8,0.5,0.2"),
    RUN_MACRO("runMacro", false, ""),
    RECORD_MACRO("recordMacro", false, ""),
    INFO_PANEL("infoPanel", false, ""),
    CLOSE_APP("closeApp", false, ""),
    RESTART_APP("restartApp", false, ""),
    CLEAR_CACHE("clearCache", false, ""),
    HIDE_BUTTON("hideButton", false, ""),
    DIAGNOSE("diagnose", false, ""),
    AUTO_CLICK("autoClick", true, "0.5,0.5,500,10"),
    LOCK_ROTATION("lockRotation", false, "")
}

data class ActionSpec(
    val type: ActionType = ActionType.NONE,
    val value: String = "",
    val delayMs: Int = 0
) {
    val isConfigured: Boolean get() = type != ActionType.NONE
}

data class MenuItemSpec(
    val label: String = "",
    val action: ActionSpec = ActionSpec()
)

data class ButtonBehavior(
    val mode: ButtonMode = ButtonMode.DRAGGABLE,
    val fixedX: Float = 0.92f,
    val fixedY: Float = 0.55f,
    val autoHideSeconds: Int = 0,
    val snapToEdge: Boolean = true,
    val rememberPosition: Boolean = true,
    val gestureToggle: Boolean = true,
    val reappearOnResume: Boolean = true,
    val hideOnKeyboard: Boolean = false
) {
    fun normalized(): ButtonBehavior = copy(
        fixedX = fixedX.coerceIn(0f, 1f),
        fixedY = fixedY.coerceIn(0f, 1f),
        autoHideSeconds = autoHideSeconds.coerceIn(0, 120)
    )
}

enum class ButtonDayGroup(val mask: Int) {
    ALL(0),
    WEEKDAYS(0b01111100),
    WEEKEND(0b10000010)
}

data class ButtonSchedule(
    val enabled: Boolean = false,
    val startHour: Int = 8,
    val endHour: Int = 22,
    val days: ButtonDayGroup = ButtonDayGroup.ALL
) {
    fun normalized(): ButtonSchedule = copy(
        startHour = startHour.coerceIn(0, 23),
        endHour = endHour.coerceIn(0, 23)
    )

    fun allows(dayOfWeek: Int, hourOfDay: Int): Boolean {
        if (!enabled) return true
        if (days.mask != 0 && (days.mask shr dayOfWeek and 1) == 0) return false
        return if (startHour <= endHour) {
            hourOfDay in startHour until endHour
        } else {
            hourOfDay >= startHour || hourOfDay < endHour
        }
    }
}

data class ModderSpec(
    val behavior: ButtonBehavior = ButtonBehavior(),
    val events: Map<GestureEvent, List<ActionSpec>> = emptyMap(),
    val menu: List<MenuItemSpec> = emptyList(),
    val lockPassword: String = "",
    val schedule: ButtonSchedule = ButtonSchedule()
) {

    val canAddMenuItem: Boolean get() = menu.size < MAX_MENU_ITEMS

    val needsScreenCapture: Boolean
        get() = events.values.any { chain -> chain.any { it.type == ActionType.SCREEN_RECORD } } ||
            menu.any { it.action.type == ActionType.SCREEN_RECORD }

    fun withMenuItem(item: MenuItemSpec): ModderSpec =
        if (canAddMenuItem) copy(menu = menu + item) else this

    fun actionsFor(event: GestureEvent): List<ActionSpec> =
        (events[event] ?: emptyList()).filter { it.isConfigured }

    fun withEvent(event: GestureEvent, actions: List<ActionSpec>): ModderSpec {
        val configured = actions.filter { it.isConfigured }
        return copy(
            events = if (configured.isEmpty()) events - event else events + (event to configured)
        )
    }

    fun configuredCount(): Int = GestureEvent.entries.sumOf { actionsFor(it).size }

    fun normalized(): ModderSpec = copy(
        behavior = behavior.normalized(),
        events = events.mapValues { (_, actions) ->
            actions.filter { it.isConfigured }.map { it.copy(delayMs = it.delayMs.coerceIn(0, 5000)) }
        }.filterValues { it.isNotEmpty() },
        menu = menu.filter { it.label.isNotBlank() && it.action.isConfigured }.take(MAX_MENU_ITEMS),
        lockPassword = lockPassword.trim().take(MAX_LOCK_PASSWORD),
        schedule = schedule.normalized()
    )

    companion object {
        const val MAX_MENU_ITEMS = 8
        const val MAX_LOCK_PASSWORD = 32
    }
}
