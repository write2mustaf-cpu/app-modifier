package com.webtoapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.webtoapp.core.appmodifier.ActionSpec
import com.webtoapp.core.appmodifier.ActionType
import com.webtoapp.core.appmodifier.ButtonBehavior
import com.webtoapp.core.appmodifier.ButtonDayGroup
import com.webtoapp.core.appmodifier.ButtonDesign
import com.webtoapp.core.appmodifier.ButtonMode
import com.webtoapp.core.appmodifier.ButtonShape
import com.webtoapp.core.appmodifier.GestureEvent
import com.webtoapp.core.appmodifier.MenuItemSpec
import com.webtoapp.core.appmodifier.ModderSpec
import com.webtoapp.core.i18n.Strings
import com.webtoapp.ui.animation.CardCollapseTransition
import com.webtoapp.ui.animation.CardExpandTransition
import com.webtoapp.ui.components.NumericField
import com.webtoapp.ui.components.PremiumTextField
import com.webtoapp.ui.design.WtaButton
import com.webtoapp.ui.design.WtaDialogActions
import com.webtoapp.ui.design.WtaButtonSize
import com.webtoapp.ui.design.WtaButtonVariant
import com.webtoapp.ui.design.WtaCard
import com.webtoapp.ui.design.WtaChoiceRow
import com.webtoapp.ui.design.WtaSegmentedRow
import com.webtoapp.ui.design.WtaSelectableRow
import com.webtoapp.ui.design.WtaSettingCard
import com.webtoapp.ui.design.WtaSpacing
import com.webtoapp.ui.design.WtaToggleRow
import com.webtoapp.ui.theme.ifDescriptionsShown
import kotlin.math.roundToInt
import com.webtoapp.ui.theme.LocalShowDescriptions

@Composable
fun ButtonBehaviorCard(
    behavior: ButtonBehavior,
    enabled: Boolean,
    onChange: (ButtonBehavior) -> Unit
) {
    WtaSettingCard {
        WtaChoiceRow(
            title = Strings.appModderBehaviorTitle,
            value = if (behavior.mode == ButtonMode.FIXED) Strings.appModderModeFixed else Strings.appModderModeDraggable,
            icon = Icons.Outlined.TouchApp,
            enabled = enabled,
            subtitle = Strings.appModderPreviewHint.ifDescriptionsShown(),
            onClick = { }
        )

        AnimatedVisibility(visible = enabled) {
            Column(
                modifier = Modifier.padding(
                    horizontal = WtaSpacing.RowHorizontal,
                    vertical = WtaSpacing.ContentGap
                ),
                verticalArrangement = Arrangement.spacedBy(WtaSpacing.ContentGap)
            ) {
                Text(
                    text = Strings.appModderModeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                WtaSegmentedRow(
                    options = listOf(Strings.appModderModeFixed, Strings.appModderModeDraggable),
                    selectedIndex = if (behavior.mode == ButtonMode.FIXED) 0 else 1,
                    onSelect = { index ->
                        onChange(behavior.copy(mode = if (index == 0) ButtonMode.FIXED else ButtonMode.DRAGGABLE))
                    }
                )

                if (behavior.mode == ButtonMode.FIXED) {
                    NumericField(
                        label = Strings.appModderFixedX,
                        value = (behavior.fixedX * 100).roundToInt(),
                        enabled = true,
                        onChange = { onChange(behavior.copy(fixedX = it.coerceIn(0, 100) / 100f)) }
                    )
                    NumericField(
                        label = Strings.appModderFixedY,
                        value = (behavior.fixedY * 100).roundToInt(),
                        enabled = true,
                        onChange = { onChange(behavior.copy(fixedY = it.coerceIn(0, 100) / 100f)) }
                    )
                }

                NumericField(
                    label = Strings.appModderAutoHide,
                    value = behavior.autoHideSeconds,
                    enabled = true,
                    onChange = { onChange(behavior.copy(autoHideSeconds = it.coerceIn(0, 120))) }
                )

                WtaToggleRow(
                    title = Strings.appModderSnapEdge,
                    checked = behavior.snapToEdge,
                    onCheckedChange = { onChange(behavior.copy(snapToEdge = it)) }
                )
                WtaToggleRow(
                    title = Strings.appModderRemember,
                    checked = behavior.rememberPosition,
                    onCheckedChange = { onChange(behavior.copy(rememberPosition = it)) }
                )
                WtaToggleRow(
                    title = Strings.appModderGestureToggle,
                    checked = behavior.gestureToggle,
                    onCheckedChange = { onChange(behavior.copy(gestureToggle = it)) }
                )
                WtaToggleRow(
                    title = Strings.appModderReappear,
                    checked = behavior.reappearOnResume,
                    onCheckedChange = { onChange(behavior.copy(reappearOnResume = it)) }
                )
                WtaToggleRow(
                    title = Strings.appModderHideOnKeyboard,
                    checked = behavior.hideOnKeyboard,
                    subtitle = Strings.appModderHideOnKeyboardHint.ifDescriptionsShown(),
                    onCheckedChange = { onChange(behavior.copy(hideOnKeyboard = it)) }
                )
            }
        }
    }
}

@Composable
fun ButtonScheduleCard(
    spec: ModderSpec,
    enabled: Boolean,
    onChange: (ModderSpec) -> Unit
) {
    val schedule = spec.schedule
    WtaSettingCard {
        Column(
            modifier = Modifier.padding(
                horizontal = WtaSpacing.RowHorizontal,
                vertical = WtaSpacing.ContentGap
            ),
            verticalArrangement = Arrangement.spacedBy(WtaSpacing.ContentGap)
        ) {
            WtaToggleRow(
                title = Strings.appModderScheduleTitle,
                checked = schedule.enabled,
                enabled = enabled,
                subtitle = Strings.appModderScheduleHint.ifDescriptionsShown(),
                onCheckedChange = { onChange(spec.copy(schedule = schedule.copy(enabled = it))) }
            )
            AnimatedVisibility(
                visible = schedule.enabled,
                enter = CardExpandTransition,
                exit = CardCollapseTransition
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = WtaSpacing.RowHorizontal,
                        vertical = WtaSpacing.ContentGap
                    ),
                    verticalArrangement = Arrangement.spacedBy(WtaSpacing.ContentGap)
                ) {
                    NumericField(
                        label = Strings.appModderScheduleStart,
                        value = schedule.startHour,
                        enabled = enabled,
                        onChange = { onChange(spec.copy(schedule = schedule.copy(startHour = it.coerceIn(0, 23)))) }
                    )
                    NumericField(
                        label = Strings.appModderScheduleEnd,
                        value = schedule.endHour,
                        enabled = enabled,
                        onChange = { onChange(spec.copy(schedule = schedule.copy(endHour = it.coerceIn(0, 23)))) }
                    )
                    Text(
                        text = Strings.appModderScheduleDays,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    WtaSegmentedRow(
                        options = listOf(
                            Strings.appModderDaysAll,
                            Strings.appModderDaysWeek,
                            Strings.appModderDaysWeekend
                        ),
                        selectedIndex = ButtonDayGroup.entries.indexOf(schedule.days).coerceAtLeast(0),
                        onSelect = { index ->
                            val group = ButtonDayGroup.entries.getOrElse(index) { ButtonDayGroup.ALL }
                            onChange(spec.copy(schedule = schedule.copy(days = group)))
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ButtonLockCard(
    spec: ModderSpec,
    enabled: Boolean,
    onChange: (ModderSpec) -> Unit
) {
    WtaSettingCard {
        Column(
            modifier = Modifier.padding(
                horizontal = WtaSpacing.RowHorizontal,
                vertical = WtaSpacing.ContentGap
            ),
            verticalArrangement = Arrangement.spacedBy(WtaSpacing.ContentGap)
        ) {
            Text(
                text = Strings.appModderLockTitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            if (LocalShowDescriptions.current) {
                Text(
                    text = Strings.appModderLockHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            PremiumTextField(
                value = spec.lockPassword,
                onValueChange = {
                    onChange(spec.copy(lockPassword = it.take(ModderSpec.MAX_LOCK_PASSWORD)))
                },
                label = { Text(Strings.appModderLockPassword) },
                enabled = enabled,
                singleLine = true
            )
        }
    }
}

@Composable
fun ButtonActionsCard(
    spec: ModderSpec,
    enabled: Boolean,
    onChange: (ModderSpec) -> Unit
) {
    var editingEvent by remember { mutableStateOf<GestureEvent?>(null) }
    var addingMenu by remember { mutableStateOf(false) }

    WtaSettingCard {
        WtaChoiceRow(
            title = Strings.appModderActionsTitle,
            value = "${spec.configuredCount()}",
            icon = Icons.Outlined.Bolt,
            enabled = enabled,
            subtitle = Strings.appModderPreviewHint.ifDescriptionsShown(),
            onClick = { }
        )

        AnimatedVisibility(visible = enabled) {
            Column(
                modifier = Modifier.padding(
                    horizontal = WtaSpacing.RowHorizontal,
                    vertical = WtaSpacing.ContentGap
                ),
                verticalArrangement = Arrangement.spacedBy(WtaSpacing.ContentGap)
            ) {
                GestureEvent.entries.forEach { event ->
                    val actions = spec.actionsFor(event)
                    WtaSelectableRow(
                        title = eventLabel(event),
                        selected = actions.isNotEmpty(),
                        subtitle = if (actions.isEmpty()) {
                            Strings.appModderNoAction
                        } else {
                            actions.joinToString(" → ") { actionLabel(it.type) }
                        },
                        onClick = { editingEvent = event }
                    )
                }

                Text(
                    text = Strings.appModderMenuTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                spec.menu.forEachIndexed { index, item ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${item.label} · ${actionLabel(item.action.type)}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        WtaButton(onClick = {
                            onChange(spec.copy(menu = spec.menu.filterIndexed { i, _ -> i != index }))
                        }, text = Strings.appModderActionRemove, variant = WtaButtonVariant.Text, size = WtaButtonSize.Small)
                    }
                }
                WtaButton(onClick = { addingMenu = true }, text = Strings.appModderMenuAdd, variant = WtaButtonVariant.Text, size = WtaButtonSize.Small, enabled = spec.canAddMenuItem)
            }
        }
    }

    editingEvent?.let { event ->
        ActionChainDialog(
            event = event,
            current = spec.actionsFor(event),
            onDismiss = { editingEvent = null },
            onConfirm = { actions ->
                onChange(spec.withEvent(event, actions))
                editingEvent = null
            }
        )
    }

    if (addingMenu) {
        ActionPickerDialog(
            askLabel = true,
            onDismiss = { addingMenu = false },
            onConfirm = { action, label ->
                onChange(
                    spec.withMenuItem(
                        MenuItemSpec(
                            label = label.ifBlank { actionLabel(action.type) },
                            action = action
                        )
                    )
                )
                addingMenu = false
            }
        )
    }
}

@Composable
private fun ActionChainDialog(
    event: GestureEvent,
    current: List<ActionSpec>,
    onDismiss: () -> Unit,
    onConfirm: (List<ActionSpec>) -> Unit
) {
    var actions by remember { mutableStateOf(current) }
    var picking by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        WtaCard {
            Column(
                modifier = Modifier
                    .padding(WtaSpacing.RowHorizontal)
                    .heightIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(WtaSpacing.ContentGap)
            ) {
                if (picking) {
                    Text(Strings.appModderPickAction, style = MaterialTheme.typography.titleMedium)
                    ActionPickerBody(
                        askLabel = false,
                        onCancel = { picking = false },
                        onConfirm = { action, _ ->
                            actions = actions + action
                            picking = false
                        }
                    )
                } else {
                    Text(eventLabel(event), style = MaterialTheme.typography.titleMedium)

                    if (actions.isEmpty()) {
                        Text(
                            text = Strings.appModderNoAction,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    actions.forEachIndexed { index, action ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(actionLabel(action.type), style = MaterialTheme.typography.bodyMedium)
                                if (action.value.isNotBlank()) {
                                    Text(
                                        text = action.value,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (action.delayMs > 0) {
                                    Text(
                                        text = "${Strings.appModderActionDelay}: ${action.delayMs}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = Strings.appModderActionRemove,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .clickable { actions = actions.filterIndexed { i, _ -> i != index } }
                                    .padding(3.dp)
                            )
                        }
                    }

                    WtaButton(onClick = { picking = true }, text = Strings.appModderPickAction, variant = WtaButtonVariant.Text, size = WtaButtonSize.Small)

                    WtaDialogActions(
                        onDismiss = onDismiss,
                        dismissText = Strings.btnCancel,
                        onConfirm = { onConfirm(actions) },
                        confirmText = Strings.btnConfirm
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionPickerBody(
    askLabel: Boolean,
    onCancel: () -> Unit,
    onConfirm: (ActionSpec, String) -> Unit
) {
    var type by remember { mutableStateOf(ActionType.NONE) }
    var value by remember { mutableStateOf("") }
    var delay by remember { mutableStateOf("0") }
    var label by remember { mutableStateOf("") }
    var listOpen by remember { mutableStateOf(true) }

    Column(verticalArrangement = Arrangement.spacedBy(WtaSpacing.ContentGap)) {
        Text(
            text = actionLabel(type),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )

        if (listOpen) {
            LazyColumn(modifier = Modifier.height(300.dp)) {
                items(ActionType.entries) { candidate ->
                    WtaSelectableRow(
                        title = actionLabel(candidate),
                        selected = candidate == type,
                        onClick = {
                            type = candidate
                            listOpen = false
                        }
                    )
                }
            }
        } else {
            WtaButton(onClick = { listOpen = true }, text = Strings.appModderPickAction, variant = WtaButtonVariant.Text, size = WtaButtonSize.Small)
        }

        if (type.needsValue) {
            PremiumTextField(
                value = value,
                onValueChange = { value = it },
                label = { Text(Strings.appModderActionValue) },
                placeholder = type.valueHint.takeIf { it.isNotBlank() }?.let { hint ->
                    { Text(hint) }
                },
                singleLine = true
            )
        }
        if (askLabel) {
            PremiumTextField(
                value = label,
                onValueChange = { label = it.take(24) },
                label = { Text(Strings.appModderMenuLabel) },
                singleLine = true
            )
        }
        PremiumTextField(
            value = delay,
            onValueChange = { delay = it.filter { char -> char.isDigit() }.take(4) },
            label = { Text(Strings.appModderActionDelay) },
            singleLine = true
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WtaButton(onClick = onCancel, text = Strings.btnCancel, variant = WtaButtonVariant.Text, size = WtaButtonSize.Small)
            WtaButton(onClick = {
                    onConfirm(
                        ActionSpec(
                            type = type,
                            value = value.trim(),
                            delayMs = delay.toIntOrNull()?.coerceIn(0, 5000) ?: 0
                        ),
                        label.trim()
                    )
                }, text = Strings.appModderActionAdd, variant = WtaButtonVariant.Text, size = WtaButtonSize.Small, enabled = type != ActionType.NONE)
        }
    }
}

@Composable
fun ActionPickerDialog(
    askLabel: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (ActionSpec, String) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        WtaCard {
            Column(
                modifier = Modifier
                    .padding(WtaSpacing.RowHorizontal)
                    .heightIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(WtaSpacing.ContentGap)
            ) {
                Text(Strings.appModderPickAction, style = MaterialTheme.typography.titleMedium)
                ActionPickerBody(askLabel = askLabel, onCancel = onDismiss, onConfirm = onConfirm)
            }
        }
    }
}

@Composable
fun ModderPreviewCard(
    design: ButtonDesign,
    behavior: ButtonBehavior,
    spec: ModderSpec,
    onGesture: (GestureEvent) -> Unit
) {
    var testing by remember { mutableStateOf(false) }

    WtaSettingCard {
        WtaChoiceRow(
            title = Strings.appModderPreviewTitle,
            value = if (behavior.mode == ButtonMode.FIXED) Strings.appModderModeFixed else Strings.appModderModeDraggable,
            icon = Icons.Outlined.TouchApp,
            enabled = true,
            subtitle = Strings.appModderPreviewHint.ifDescriptionsShown(),
            onClick = { }
        )
        Column(
            modifier = Modifier.padding(
                horizontal = WtaSpacing.RowHorizontal,
                vertical = WtaSpacing.ContentGap
            )
        ) {
            InteractiveButtonPreview(
                design = design,
                behavior = behavior,
                spec = spec,
                onGesture = onGesture
            )
            WtaButton(onClick = { testing = true }, text = Strings.appModderPreviewTry, variant = WtaButtonVariant.Text, size = WtaButtonSize.Small)
        }
    }

    if (testing) {
        Dialog(onDismissRequest = { testing = false }) {
            WtaCard {
                Column(
                    modifier = Modifier.padding(WtaSpacing.RowHorizontal),
                    verticalArrangement = Arrangement.spacedBy(WtaSpacing.ContentGap)
                ) {
                    Text(Strings.appModderPreviewTitle, style = MaterialTheme.typography.titleMedium)
                    InteractiveButtonPreview(
                        design = design,
                        behavior = behavior,
                        spec = spec,
                        onGesture = onGesture,
                        height = 420.dp
                    )
                    WtaButton(onClick = { testing = false }, text = Strings.btnCancel, variant = WtaButtonVariant.Text, size = WtaButtonSize.Small)
                }
            }
        }
    }
}

@Composable
fun InteractiveButtonPreview(
    design: ButtonDesign,
    behavior: ButtonBehavior,
    spec: ModderSpec,
    onGesture: (GestureEvent) -> Unit,
    height: Dp = 240.dp
) {
    var offsetX by remember(behavior.fixedX) { mutableStateOf<Float?>(null) }
    var offsetY by remember(behavior.fixedY) { mutableStateOf<Float?>(null) }
    var dragging by remember { mutableStateOf(false) }
    var openMenu by remember { mutableStateOf(false) }

    val buttonSize = 64.dp
    val shape = when (design.shape) {
        ButtonShape.CIRCLE -> CircleShape
        ButtonShape.SQUARE -> RoundedCornerShape(16.dp)
        ButtonShape.CAPSULE -> RoundedCornerShape(22.dp)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF111827))
    ) {
        val maxX = (maxWidth - buttonSize).value.coerceAtLeast(1f)
        val maxY = (maxHeight - buttonSize).value.coerceAtLeast(1f)
        val start = parsePreviewColor(design.colorStart)
        val end = parsePreviewColor(design.colorEnd)

        Box(
            modifier = Modifier
                .size(buttonSize)
                .offset {
                    IntOffset(
                        ((offsetX ?: (behavior.fixedX * maxX)).coerceIn(0f, maxX) * density).roundToInt(),
                        ((offsetY ?: (behavior.fixedY * maxY)).coerceIn(0f, maxY) * density).roundToInt()
                    )
                }
                .clip(shape)
                .background(Brush.linearGradient(listOf(start, end)))
                .border(design.borderWidthDp.dp, parsePreviewColor(design.borderColor), shape)
                .pointerInput(behavior.mode, maxX, maxY) {
                    detectDragGestures(
                        onDragStart = { dragging = true },
                        onDragEnd = {
                            dragging = false
                            if (behavior.snapToEdge) {
                                offsetX = if ((offsetX ?: 0f) + 32f < maxX / 2f) 0f else maxX
                            }
                        },
                        onDrag = { change, delta ->
                            change.consume()
                            offsetX = ((offsetX ?: (behavior.fixedX * maxX)) + delta.x / density)
                                .coerceIn(0f, maxX)
                            offsetY = ((offsetY ?: (behavior.fixedY * maxY)) + delta.y / density)
                                .coerceIn(0f, maxY)
                        }
                    )
                }
                .pointerInput(spec) {
                    detectTapGestures(
                        onTap = {
                            onGesture(GestureEvent.TAP)
                            if (spec.actionsFor(GestureEvent.TAP).any { it.type == ActionType.MENU }) {
                                openMenu = true
                            }
                        },
                        onDoubleTap = { onGesture(GestureEvent.DOUBLE_TAP) },
                        onLongPress = { onGesture(GestureEvent.LONG_PRESS) }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = design.text.ifBlank { "+" },
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        if (openMenu) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .width(200.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xF21F2937))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = Strings.appModderMenuTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF9CA3AF)
                )
                val items = spec.menu.ifEmpty {
                    spec.events.values.flatten()
                        .filter { it.type != ActionType.MENU && it.type != ActionType.NONE }
                        .map { MenuItemSpec(actionLabel(it.type), it) }
                }
                items.forEach { item ->
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
                WtaButton(onClick = { openMenu = false }, text = Strings.btnCancel, variant = WtaButtonVariant.Text, size = WtaButtonSize.Small)
            }
        }

        if (!dragging) {
            Text(
                text = Strings.appModderPreviewHint,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF6B7280),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(8.dp)
            )
        }
    }
}

fun eventLabel(event: GestureEvent): String = when (event) {
    GestureEvent.TAP -> Strings.appModderEventTap
    GestureEvent.DOUBLE_TAP -> Strings.appModderEventDoubleTap
    GestureEvent.LONG_PRESS -> Strings.appModderEventLongPress
    GestureEvent.SWIPE_UP -> Strings.appModderEventSwipeUp
    GestureEvent.SWIPE_DOWN -> Strings.appModderEventSwipeDown
    GestureEvent.SWIPE_LEFT -> Strings.appModderEventSwipeLeft
    GestureEvent.SWIPE_RIGHT -> Strings.appModderEventSwipeRight
}

fun actionLabel(type: ActionType): String = when (type) {
    ActionType.NONE -> Strings.appModderNoAction
    ActionType.MENU -> Strings.appModderActMenu
    ActionType.TOGGLE_ACTIVATION -> Strings.appModderActToggleActivation
    ActionType.TOGGLE_ANNOUNCEMENT -> Strings.appModderActToggleAnnouncement
    ActionType.TOGGLE_FULLSCREEN -> Strings.appModderActFullscreen
    ActionType.TIMER -> Strings.appModderActTimer
    ActionType.SCREENSHOT -> Strings.appModderActScreenshot
    ActionType.SCREEN_RECORD -> Strings.appModderActScreenRecord
    ActionType.COPY_TEXT -> Strings.appModderActCopyText
    ActionType.BRIGHTNESS -> Strings.appModderActBrightness
    ActionType.VOLUME -> Strings.appModderActVolume
    ActionType.NIGHT_MODE -> Strings.appModderActNightMode
    ActionType.OPEN_ACTIVITY -> Strings.appModderActOpenActivity
    ActionType.OPEN_URL -> Strings.appModderActOpenUrl
    ActionType.OPEN_APP -> Strings.appModderActOpenApp
    ActionType.TAP_AT -> Strings.appModderActTapAt
    ActionType.SWIPE -> Strings.appModderActSwipe
    ActionType.RUN_MACRO -> Strings.appModderActRunMacro
    ActionType.RECORD_MACRO -> Strings.appModderActRecordMacro
    ActionType.INFO_PANEL -> Strings.appModderActInfoPanel
    ActionType.CLOSE_APP -> Strings.appModderActCloseApp
    ActionType.RESTART_APP -> Strings.appModderActRestartApp
    ActionType.CLEAR_CACHE -> Strings.appModderActClearCache
    ActionType.HIDE_BUTTON -> Strings.appModderActHideButton
    ActionType.DIAGNOSE -> Strings.appModderActDiagnose
    ActionType.AUTO_CLICK -> Strings.appModderActAutoClick
    ActionType.LOCK_ROTATION -> Strings.appModderActLockRotation
}

private fun parsePreviewColor(value: String): Color = try {
    val hex = value.trim().removePrefix("#")
    when (hex.length) {
        6 -> Color(0xFF000000 or hex.toLong(16))
        8 -> Color(hex.toLong(16))
        else -> Color(0xFF5B3FD1)
    }
} catch (error: Exception) {
    Color(0xFF5B3FD1)
}
