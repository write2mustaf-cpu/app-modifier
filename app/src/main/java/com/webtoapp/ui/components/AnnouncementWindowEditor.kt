package com.webtoapp.ui.components

import android.app.Activity
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.webtoapp.clone.CloneWindow
import com.webtoapp.clone.CloneWindowView
import com.webtoapp.clone.WindowSpec
import com.webtoapp.core.i18n.Strings
import com.webtoapp.core.i18n.StringsF
import com.webtoapp.ui.theme.ifDescriptionsShown
import com.webtoapp.core.appmodifier.AiEndpointProbe
import com.webtoapp.data.model.AnnouncementWindow
import com.webtoapp.data.model.ShowFrequency
import com.webtoapp.data.model.ShowSchedule
import com.webtoapp.data.model.WindowActionType
import com.webtoapp.data.model.WindowAnimationStyle
import com.webtoapp.data.model.WindowButtonSpec
import com.webtoapp.data.model.WindowButtonStyle
import com.webtoapp.data.model.WindowIconPosition
import com.webtoapp.data.model.WindowTheme
import com.webtoapp.ui.design.WtaLabeledTextField
import com.webtoapp.ui.design.WtaButton
import com.webtoapp.ui.design.WtaButtonSize
import com.webtoapp.ui.design.WtaButtonVariant
import com.webtoapp.ui.design.WtaSegmentedRow
import com.webtoapp.ui.design.WtaSelectableRow
import com.webtoapp.ui.design.WtaSpacing
import com.webtoapp.ui.design.WtaToggleRow
import com.webtoapp.ui.theme.LocalShowDescriptions
import java.util.Calendar

fun AnnouncementWindow.toWindowSpec(): WindowSpec {
    val spec = WindowSpec()
    spec.theme = theme.name
    spec.background = parseColor(background)
    spec.textColor = parseColor(textColor)
    spec.accent = parseColor(accent)
    spec.cornerRadiusDp = cornerRadius
    spec.widthPercent = widthPercent
    spec.heightPercent = heightPercent
    spec.draggable = draggable
    spec.animation = animation.name
    spec.autoCloseSeconds = autoCloseSeconds
    spec.countdownVisible = countdownVisible
    spec.closable = closable
    spec.showIcon = showIcon && iconPath != null
    spec.title = title
    spec.content = content
    spec.contentIsHtml = contentIsHtml
    spec.inputHint = inputHint
    spec.inputSecret = inputSecret
    spec.buttons = buttons.map { button ->
        WindowSpec.Button().apply {
            id = button.id
            text = button.text
            style = button.style.name
            action = button.action.name
            value = button.value
        }
    }
    return spec
}

private fun parseColor(value: String?): Int {
    if (value.isNullOrBlank()) return 0
    return WindowSpec.parseColor(value)
}

@Composable
fun AnnouncementRunSettingsGroup(
    schedule: ShowSchedule,
    enabled: Boolean,
    onChange: (ShowSchedule) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = WtaSpacing.RowHorizontal, vertical = WtaSpacing.ContentGap),
        verticalArrangement = Arrangement.spacedBy(WtaSpacing.ContentGap)
    ) {
        Text(
            text = Strings.appModifierScheduleMode,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        WtaSegmentedRow(
            options = listOf(
                Strings.appModifierScheduleOnce,
                Strings.appModifierScheduleEvery,
                Strings.appModifierScheduleInterval
            ),
            selectedIndex = when (schedule.mode) {
                ShowFrequency.ONCE -> 0
                ShowFrequency.EVERY_LAUNCH -> 1
                ShowFrequency.INTERVAL -> 2
            },
            enabled = enabled,
            onSelect = { index ->
                onChange(
                    schedule.copy(
                        mode = when (index) {
                            0 -> ShowFrequency.ONCE
                            2 -> ShowFrequency.INTERVAL
                            else -> ShowFrequency.EVERY_LAUNCH
                        }
                    )
                )
            }
        )

        NumericField(
            label = Strings.appModifierScheduleDelay,
            value = schedule.delaySeconds,
            enabled = enabled
        ) { onChange(schedule.copy(delaySeconds = it)) }

        NumericField(
            label = Strings.appModifierScheduleMax,
            value = schedule.maxShows,
            enabled = enabled
        ) { onChange(schedule.copy(maxShows = it)) }

        if (schedule.mode == ShowFrequency.INTERVAL) {
            NumericField(
                label = Strings.appModifierScheduleIntervalMinutes,
                value = schedule.intervalMinutes,
                enabled = enabled
            ) { onChange(schedule.copy(intervalMinutes = it)) }
        }

        WtaToggleRow(
            title = Strings.appModifierSchedulePaused,
            checked = schedule.paused,
            enabled = enabled,
            onCheckedChange = { onChange(schedule.copy(paused = it)) }
        )

        WtaToggleRow(
            title = StringsF.popupOncePerDay,
            subtitle = StringsF.popupOncePerDayHint.ifDescriptionsShown(),
            icon = Icons.Outlined.Today,
            checked = schedule.oncePerDay,
            enabled = enabled,
            onCheckedChange = { onChange(schedule.copy(oncePerDay = it)) }
        )

        NumericField(
            label = StringsF.popupMinLaunches,
            value = schedule.minLaunches,
            enabled = enabled
        ) { onChange(schedule.copy(minLaunches = it)) }

        Text(
            text = Strings.appModifierScheduleWeekdays,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            weekdayLabels.forEachIndexed { index, _ ->
                val selected = schedule.weekdaysMask == 0 || schedule.weekdaysMask and (1 shl index) != 0
                WtaButton(
                    modifier = Modifier.weight(1f),
                    text = weekdayLabels[index],
                    size = WtaButtonSize.Small,
                    variant = if (selected) WtaButtonVariant.Tonal else WtaButtonVariant.Text,
                    enabled = enabled,
                    onClick = {
                        val mask = if (schedule.weekdaysMask == 0) 0x7F else schedule.weekdaysMask
                        val next = mask xor (1 shl index)
                        onChange(schedule.copy(weekdaysMask = if (next == 0x7F) 0 else next))
                    }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Small)) {
            WtaLabeledTextField(
                value = minuteToText(schedule.timeStartMinute),
                onValueChange = {
                    onChange(schedule.copy(timeStartMinute = textToMinute(it)))
                },
                label = Strings.appModifierScheduleTimeWindow,
                placeholder = "08:00",
                modifier = Modifier.weight(1f),
                singleLine = true,
                enabled = enabled
            )
            WtaLabeledTextField(
                value = minuteToText(schedule.timeEndMinute),
                onValueChange = {
                    onChange(schedule.copy(timeEndMinute = textToMinute(it)))
                },
                label = "—",
                placeholder = "22:00",
                modifier = Modifier.weight(1f),
                singleLine = true,
                enabled = enabled
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Small)) {
            WtaLabeledTextField(
                value = dayToText(schedule.startDay),
                onValueChange = { onChange(schedule.copy(startDay = textToDay(it))) },
                label = Strings.appModifierScheduleDateRange,
                placeholder = "2026-01-01",
                modifier = Modifier.weight(1f),
                singleLine = true,
                enabled = enabled
            )
            WtaLabeledTextField(
                value = dayToText(schedule.endDay),
                onValueChange = { onChange(schedule.copy(endDay = textToDay(it))) },
                label = "—",
                placeholder = "2026-12-31",
                modifier = Modifier.weight(1f),
                singleLine = true,
                enabled = enabled
            )
        }

        if (schedule.showOnNoNetwork) {
            NumericField(
                label = Strings.appModifierScheduleNetworkDelay,
                value = schedule.networkDelaySeconds,
                enabled = enabled
            ) { onChange(schedule.copy(networkDelaySeconds = it)) }
            NumericField(
                label = Strings.appModifierScheduleNetworkReappear,
                value = schedule.networkReappearMinutes,
                enabled = enabled
            ) { onChange(schedule.copy(networkReappearMinutes = it)) }
        }
    }
}

@Composable
fun AnnouncementWindowDesignGroup(
    window: AnnouncementWindow,
    enabled: Boolean,
    onWindowChange: (AnnouncementWindow) -> Unit,
    onPickIcon: () -> Unit
) {
    var colorTarget by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = WtaSpacing.RowHorizontal, vertical = WtaSpacing.ContentGap),
        verticalArrangement = Arrangement.spacedBy(WtaSpacing.ContentGap)
    ) {
        Text(
            text = Strings.appModifierWindowTheme,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        WtaSegmentedRow(
            options = listOf(Strings.appModifierThemeLight, Strings.appModifierThemeDark),
            selectedIndex = if (window.theme == WindowTheme.DARK) 1 else 0,
            enabled = enabled,
            onSelect = {
                onWindowChange(window.copy(theme = if (it == 1) WindowTheme.DARK else WindowTheme.LIGHT))
            }
        )

        Text(
            text = Strings.appModifierWindowAnimation,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        WtaSegmentedRow(
            options = listOf(
                Strings.appModifierAnimationNone,
                Strings.appModifierAnimationScale,
                Strings.appModifierAnimationFade
            ),
            selectedIndex = when (window.animation) {
                WindowAnimationStyle.NONE -> 0
                WindowAnimationStyle.SCALE -> 1
                WindowAnimationStyle.FADE -> 2
            },
            enabled = enabled,
            onSelect = {
                onWindowChange(
                    window.copy(
                        animation = when (it) {
                            0 -> WindowAnimationStyle.NONE
                            2 -> WindowAnimationStyle.FADE
                            else -> WindowAnimationStyle.SCALE
                        }
                    )
                )
            }
        )

        NumericField(
            label = Strings.appModifierWindowCorner,
            value = window.cornerRadius,
            enabled = enabled
        ) { onWindowChange(window.copy(cornerRadius = it.coerceIn(0, 40))) }

        NumericField(
            label = Strings.appModifierWindowWidth,
            value = window.widthPercent,
            enabled = enabled
        ) { onWindowChange(window.copy(widthPercent = it.coerceIn(40, 100))) }

        NumericField(
            label = Strings.appModifierWindowHeight,
            value = window.heightPercent,
            enabled = enabled
        ) { onWindowChange(window.copy(heightPercent = it.coerceIn(0, 100))) }

        NumericField(
            label = Strings.appModifierWindowAutoClose,
            value = window.autoCloseSeconds,
            enabled = enabled
        ) { onWindowChange(window.copy(autoCloseSeconds = it)) }

        WtaToggleRow(
            title = Strings.appModifierWindowCountdown,
            checked = window.countdownVisible,
            enabled = enabled && window.autoCloseSeconds > 0,
            onCheckedChange = { onWindowChange(window.copy(countdownVisible = it)) }
        )
        WtaToggleRow(
            title = Strings.appModifierWindowClosable,
            checked = window.closable,
            enabled = enabled,
            onCheckedChange = { onWindowChange(window.copy(closable = it)) }
        )
        WtaToggleRow(
            title = Strings.appModifierWindowDraggable,
            checked = window.draggable,
            enabled = enabled,
            onCheckedChange = { onWindowChange(window.copy(draggable = it)) }
        )

        Text(
            text = Strings.appModifierWindowColors,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        ColorRow(Strings.appModifierWindowBackground, window.background, enabled) { colorTarget = 0 }
        ColorRow(Strings.appModifierWindowText, window.textColor, enabled) { colorTarget = 1 }
        ColorRow(Strings.appModifierWindowAccent, window.accent, enabled) { colorTarget = 2 }

        WtaButton(
            text = Strings.appModifierWindowResetColors,
            variant = WtaButtonVariant.Text,
            size = WtaButtonSize.Small,
            enabled = enabled,
            onClick = {
                onWindowChange(window.copy(background = null, textColor = null, accent = null))
            }
        )

        WtaSelectableRow(
            title = Strings.appModifierWindowIcon,
            subtitle = window.iconPath ?: Strings.appModifierWindowResetColors,
            selected = window.iconPath != null,
            enabled = enabled,
            onClick = onPickIcon
        )

        if (window.iconPath != null) {
            Text(
                text = Strings.appModifierIconPosition,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            WtaSegmentedRow(
                options = listOf(Strings.appModifierIconTop, Strings.appModifierIconLeft),
                selectedIndex = if (window.iconPosition == WindowIconPosition.LEFT) 1 else 0,
                enabled = enabled,
                onSelect = { selected ->
                    onWindowChange(
                        window.copy(
                            iconPosition = if (selected == 1) {
                                WindowIconPosition.LEFT
                            } else {
                                WindowIconPosition.TOP
                            }
                        )
                    )
                }
            )
            NumericField(
                label = Strings.appModifierIconSize,
                value = window.iconSizeDp,
                enabled = enabled,
                onChange = { onWindowChange(window.copy(iconSizeDp = it.coerceIn(24, 160))) }
            )
        }
    }

    colorTarget?.let { target ->
        val current = when (target) {
            0 -> window.background
            1 -> window.textColor
            else -> window.accent
        }
        ColorPickerDialog(
            currentColor = current,
            onColorSelected = { color ->
                onWindowChange(
                    when (target) {
                        0 -> window.copy(background = color)
                        1 -> window.copy(textColor = color)
                        else -> window.copy(accent = color)
                    }
                )
                colorTarget = null
            },
            onDismiss = { colorTarget = null }
        )
    }
}

@Composable
fun AnnouncementWindowButtonsEditor(
    window: AnnouncementWindow,
    enabled: Boolean,
    onWindowChange: (AnnouncementWindow) -> Unit,
    onPickHtmlFile: (Int) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = WtaSpacing.RowHorizontal, vertical = WtaSpacing.ContentGap),
        verticalArrangement = Arrangement.spacedBy(WtaSpacing.ContentGap)
    ) {
        Text(
            text = Strings.appModifierButtons,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )

        window.buttons.forEachIndexed { index, button ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                WtaLabeledTextField(
                    value = button.text,
                    onValueChange = { text ->
                        onWindowChange(
                            window.copy(
                                buttons = window.buttons.toMutableList().also {
                                    it[index] = button.copy(text = text)
                                }
                            )
                        )
                    },
                    label = Strings.appModifierButtonText,
                    singleLine = true,
                    enabled = enabled
                )
                WtaSegmentedRow(
                    options = actionLabels,
                    selectedIndex = actionOrder.indexOf(button.action).coerceAtLeast(0),
                    enabled = enabled,
                    onSelect = { selected ->
                        val action = actionOrder[selected]
                        onWindowChange(
                            window.copy(
                                buttons = window.buttons.toMutableList().also {
                                    it[index] = button.copy(
                                        action = action,
                                        style = if (action == WindowActionType.CLOSE) {
                                            WindowButtonStyle.OUTLINE
                                        } else {
                                            button.style
                                        }
                                    )
                                }
                            )
                        )
                    }
                )
                if (button.action == WindowActionType.OPEN_URL ||
                    button.action == WindowActionType.COPY ||
                    button.action == WindowActionType.SHARE ||
                    button.action == WindowActionType.OPEN_PACKAGE
                ) {
                    WtaLabeledTextField(
                        value = button.value,
                        onValueChange = { value ->
                            onWindowChange(
                                window.copy(
                                    buttons = window.buttons.toMutableList().also {
                                        it[index] = button.copy(value = value)
                                    }
                                )
                            )
                        },
                        label = if (button.action == WindowActionType.OPEN_PACKAGE) {
                            Strings.appModifierButtonPackage
                        } else {
                            Strings.appModifierButtonValue
                        },
                        singleLine = true,
                        enabled = enabled
                    )
                }
                if (button.action == WindowActionType.SHOW_HTML) {
                    WtaSelectableRow(
                        title = Strings.appModifierButtonHtmlFile,
                        subtitle = button.htmlFile?.substringAfterLast('/')
                            ?: Strings.appModifierButtonHtmlPick,
                        selected = button.htmlFile != null,
                        enabled = enabled,
                        onClick = { onPickHtmlFile(index) }
                    )
                }
                if (button.action == WindowActionType.AI_CHAT) {
                    WtaLabeledTextField(
                        value = button.aiEndpoint.orEmpty(),
                        onValueChange = { value ->
                            onWindowChange(
                                window.copy(
                                    buttons = window.buttons.toMutableList().also {
                                        it[index] = button.copy(aiEndpoint = value)
                                    }
                                )
                            )
                        },
                        label = Strings.appModifierAiEndpoint,
                        singleLine = true,
                        enabled = enabled
                    )
                    WtaLabeledTextField(
                        value = button.aiModel.orEmpty(),
                        onValueChange = { value ->
                            onWindowChange(
                                window.copy(
                                    buttons = window.buttons.toMutableList().also {
                                        it[index] = button.copy(aiModel = value)
                                    }
                                )
                            )
                        },
                        label = Strings.appModifierAiModel,
                        singleLine = true,
                        enabled = enabled
                    )
                    WtaLabeledTextField(
                        value = button.aiKey.orEmpty(),
                        onValueChange = { value ->
                            onWindowChange(
                                window.copy(
                                    buttons = window.buttons.toMutableList().also {
                                        it[index] = button.copy(aiKey = value)
                                    }
                                )
                            )
                        },
                        label = Strings.appModifierAiKey,
                        singleLine = true,
                        enabled = enabled
                    )
                    WtaLabeledTextField(
                        value = button.aiPrompt.orEmpty(),
                        onValueChange = { value ->
                            onWindowChange(
                                window.copy(
                                    buttons = window.buttons.toMutableList().also {
                                        it[index] = button.copy(aiPrompt = value)
                                    }
                                )
                            )
                        },
                        label = Strings.appModifierAiPrompt,
                        enabled = enabled,
                        singleLine = false
                    )
                    Text(
                        text = Strings.appModifierAiKeyWarning,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val scope = rememberCoroutineScope()
                    var probeState by remember(button.id) {
                        mutableStateOf<AiEndpointProbe.Outcome?>(null)
                    }
                    var probing by remember(button.id) { mutableStateOf(false) }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Small)
                    ) {
                        WtaButton(
                            text = Strings.appModifierAiTest,
                            variant = WtaButtonVariant.Outlined,
                            size = WtaButtonSize.Small,
                            enabled = enabled && !probing,
                            onClick = {
                                probing = true
                                probeState = null
                                scope.launch {
                                    probeState = AiEndpointProbe.probe(
                                        button.aiEndpoint.orEmpty(),
                                        button.aiKey.orEmpty(),
                                        button.aiModel.orEmpty()
                                    )
                                    probing = false
                                }
                            }
                        )
                        when {
                            probing -> Text(
                                text = Strings.appModifierAiTesting,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            probeState is AiEndpointProbe.Outcome.Success -> Text(
                                text = Strings.appModifierAiOk,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            probeState is AiEndpointProbe.Outcome.Failure -> Text(
                                text = (probeState as AiEndpointProbe.Outcome.Failure).message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                maxLines = 3
                            )
                        }
                    }
                }
                if (window.buttons.size > 1) {
                    WtaButton(
                        text = Strings.appModifierDeleteButton,
                        variant = WtaButtonVariant.Text,
                        size = WtaButtonSize.Small,
                        enabled = enabled,
                        onClick = {
                            onWindowChange(
                                window.copy(
                                    buttons = window.buttons.filterIndexed { i, _ -> i != index }
                                )
                            )
                        }
                    )
                }
            }
        }

        WtaButton(
            text = Strings.appModifierAddButton,
            variant = WtaButtonVariant.Tonal,
            size = WtaButtonSize.Small,
            enabled = enabled && window.buttons.size < 4,
            onClick = {
                onWindowChange(
                    window.copy(
                        buttons = window.buttons + WindowButtonSpec(
                            id = "btn${window.buttons.size}",
                            text = Strings.appModifierActionClose,
                            style = WindowButtonStyle.TONAL,
                            action = WindowActionType.CLOSE
                        )
                    )
                )
            }
        )
    }
}

@Composable
fun AnnouncementWindowPreview(
    window: AnnouncementWindow,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val spec = remember(window) { window.toWindowSpec() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = WtaSpacing.RowHorizontal, vertical = WtaSpacing.ContentGap),
        verticalArrangement = Arrangement.spacedBy(WtaSpacing.Small)
    ) {
        Text(
            text = Strings.appModifierPreviewLive,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 220.dp, max = 380.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (spec.isDark()) Color(0xFF121014) else Color(0xFFEDE8F2))
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            key(spec) {
                AndroidView(
                    modifier = Modifier.fillMaxWidth(),
                    factory = { ctx -> CloneWindowView.create(ctx, spec, null) }
                )
            }
        }
        WtaButton(
            text = Strings.appModifierPreviewOpen,
            variant = WtaButtonVariant.Outlined,
            size = WtaButtonSize.Small,
            onClick = {
                val activity = context as? Activity
                if (activity != null) {
                    CloneWindow.show(
                        activity,
                        spec,
                        0,
                        Handler(Looper.getMainLooper()),
                        object : CloneWindow.ActionHandler {
                            override fun onLaunchTarget() = Unit

                            override fun onNextWindow(next: WindowSpec?) = Unit

                            override fun onSubmit(
                                window: CloneWindow?,
                                spec: WindowSpec?,
                                input: String?
                            ): Boolean = false
                        }
                    )
                }
            }
        )
        if (LocalShowDescriptions.current) {
            Text(
                text = Strings.appModifierPreviewHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
internal fun NumericField(
    label: String,
    value: Int,
    enabled: Boolean,
    onChange: (Int) -> Unit
) {
    WtaLabeledTextField(
        value = value.toString(),
        onValueChange = { text -> onChange(text.filter { it.isDigit() }.toIntOrNull() ?: 0) },
        label = label,
        singleLine = true,
        enabled = enabled
    )
}

@Composable
private fun ColorRow(
    label: String,
    value: String?,
    enabled: Boolean,
    onClick: () -> Unit
) {
    WtaSelectableRow(
        title = label,
        subtitle = value ?: "—",
        selected = value != null,
        enabled = enabled,
        onClick = onClick
    )
}

private val weekdayLabels = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")

private val actionOrder = listOf(
    WindowActionType.CLOSE,
    WindowActionType.OPEN_URL,
    WindowActionType.COPY,
    WindowActionType.SHARE,
    WindowActionType.LAUNCH,
    WindowActionType.OPEN_PACKAGE,
    WindowActionType.SHOW_HTML,
    WindowActionType.AI_CHAT
)

private val actionLabels: List<String>
    @Composable get() = listOf(
        Strings.appModifierActionClose,
        Strings.appModifierActionUrl,
        Strings.appModifierActionCopy,
        Strings.appModifierActionShare,
        Strings.appModifierActionLaunch,
        Strings.appModifierActionPackage,
        Strings.appModifierActionHtml,
        Strings.appModifierActionAi
    )

private fun minuteToText(minute: Int): String {
    if (minute < 0) return ""
    return String.format(java.util.Locale.ROOT, "%02d:%02d", minute / 60, minute % 60)
}

private fun textToMinute(text: String): Int {
    val parts = text.split(":")
    if (parts.size != 2) return -1
    val hour = parts[0].toIntOrNull() ?: return -1
    val minute = parts[1].toIntOrNull() ?: return -1
    if (hour !in 0..23 || minute !in 0..59) return -1
    return hour * 60 + minute
}

private fun dayToText(day: Long): String {
    if (day <= 0) return ""
    val year = (day / 1000).toInt()
    val dayOfYear = (day % 1000).toInt()
    if (year < 1970) return ""
    val calendar = Calendar.getInstance()
    calendar.clear()
    calendar.set(year, Calendar.JANUARY, 1)
    calendar.add(Calendar.DAY_OF_YEAR, dayOfYear - 1)
    return String.format(
        java.util.Locale.ROOT,
        "%04d-%02d-%02d",
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH) + 1,
        calendar.get(Calendar.DAY_OF_MONTH)
    )
}

private fun textToDay(text: String): Long {
    val parts = text.split("-")
    if (parts.size != 3) return 0L
    val year = parts[0].toIntOrNull() ?: return 0L
    val month = parts[1].toIntOrNull() ?: return 0L
    val day = parts[2].toIntOrNull() ?: return 0L
    if (year < 1970 || month !in 1..12 || day !in 1..31) return 0L
    val calendar = Calendar.getInstance()
    calendar.clear()
    calendar.set(year, month - 1, day)
    return year * 1000L + calendar.get(Calendar.DAY_OF_YEAR)
}
