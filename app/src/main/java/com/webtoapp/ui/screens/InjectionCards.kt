package com.webtoapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.webtoapp.core.appmodifier.ButtonDesign
import com.webtoapp.core.appmodifier.ButtonShape
import com.webtoapp.core.appmodifier.inject.ActivityFilter
import com.webtoapp.core.appmodifier.inject.InjectionPlanEntry
import com.webtoapp.core.appmodifier.inject.TargetActivity
import com.webtoapp.core.i18n.Strings
import com.webtoapp.ui.components.NumericField
import com.webtoapp.ui.components.PremiumTextField
import com.webtoapp.ui.design.WtaButton
import com.webtoapp.ui.design.WtaDialogActions
import com.webtoapp.ui.design.WtaButtonSize
import com.webtoapp.ui.design.WtaButtonVariant
import com.webtoapp.ui.design.WtaCard
import com.webtoapp.ui.design.WtaChoiceRow
import com.webtoapp.ui.design.WtaSegmentedRow
import com.webtoapp.ui.design.WtaSettingCard
import com.webtoapp.ui.design.WtaSpacing
import com.webtoapp.ui.design.WtaToggleRow
import com.webtoapp.ui.theme.ifDescriptionsShown

@Composable
fun InjectionScopeCard(
    activities: List<TargetActivity>,
    selected: List<String>,
    allActivities: Boolean,
    plan: List<InjectionPlanEntry>,
    buttonEnabled: Boolean,
    onPick: () -> Unit,
    onAllChange: (Boolean) -> Unit
) {
    WtaSettingCard {
        WtaChoiceRow(
            title = Strings.appModifierInjectScopeTitle,
            value = if (allActivities) {
                Strings.appModifierInjectAllActivities
            } else {
                Strings.appModifierInjectSelected(selected.size)
            },
            icon = Icons.Outlined.Bolt,
            subtitle = Strings.appModifierInjectScopeHint.ifDescriptionsShown(),
            enabled = !allActivities && activities.isNotEmpty(),
            onClick = onPick
        )

        AnimatedVisibility(visible = activities.isEmpty()) {
            Text(
                text = Strings.appModifierInjectNoActivities,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(
                    horizontal = WtaSpacing.RowHorizontal,
                    vertical = WtaSpacing.ContentGap
                )
            )
        }

        WtaToggleRow(
            title = Strings.appModifierInjectAllActivities,
            checked = allActivities,
            onCheckedChange = onAllChange
        )

        AnimatedVisibility(
            visible = !buttonEnabled && (allActivities || selected.isNotEmpty())
        ) {
            Text(
                text = Strings.appModifierInjectNeedsButton,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(
                    horizontal = WtaSpacing.RowHorizontal,
                    vertical = WtaSpacing.ContentGap
                )
            )
        }

        AnimatedVisibility(visible = plan.any { it.isFailure }) {
            Column(
                modifier = Modifier.padding(
                    horizontal = WtaSpacing.RowHorizontal,
                    vertical = WtaSpacing.ContentGap
                ),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                plan.filter { it.isFailure }.forEach { entry ->
                    Text(
                        text = "${entry.className.substringAfterLast('.')} — ${statusLabel(entry)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun ButtonDesignCard(
    design: ButtonDesign,
    enabled: Boolean,
    onDesignChange: (ButtonDesign) -> Unit,
    onPickIcon: () -> Unit,
    onClearIcon: () -> Unit
) {
    WtaSettingCard {
        WtaChoiceRow(
            title = Strings.appModifierInjectDesignTitle,
            value = shapeLabel(design.shape),
            icon = Icons.Outlined.Bolt,
            enabled = enabled,
            subtitle = Strings.appModifierInjectPreview.ifDescriptionsShown(),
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
                ButtonPreview(design)

                Text(
                    text = Strings.appModifierInjectShape,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                WtaSegmentedRow(
                    options = listOf(
                        Strings.appModifierInjectShapeCircle,
                        Strings.appModifierInjectShapeSquare,
                        Strings.appModifierInjectShapeCapsule
                    ),
                    selectedIndex = when (design.shape) {
                        ButtonShape.CIRCLE -> 0
                        ButtonShape.SQUARE -> 1
                        ButtonShape.CAPSULE -> 2
                    },
                    onSelect = { index ->
                        onDesignChange(
                            design.copy(
                                shape = when (index) {
                                    1 -> ButtonShape.SQUARE
                                    2 -> ButtonShape.CAPSULE
                                    else -> ButtonShape.CIRCLE
                                }
                            )
                        )
                    }
                )

                PremiumTextField(
                    value = design.text,
                    onValueChange = { onDesignChange(design.copy(text = it.take(24))) },
                    label = { Text(Strings.appModifierInjectButtonText) },
                    singleLine = true
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (design.iconPath != null) {
                        IconThumbnail(design.iconPath)
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(
                        text = Strings.appModifierInjectIcon,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    WtaButton(onClick = onPickIcon, text = Strings.appModifierInjectPick, variant = WtaButtonVariant.Text, size = WtaButtonSize.Small)
                    if (design.iconPath != null) {
                        WtaButton(onClick = onClearIcon, text = Strings.appModifierInjectIconClear, variant = WtaButtonVariant.Text, size = WtaButtonSize.Small)
                    }
                }

                ColorField(
                    label = Strings.appModifierInjectColorStart,
                    value = design.colorStart,
                    onChange = { onDesignChange(design.copy(colorStart = it)) }
                )
                ColorField(
                    label = Strings.appModifierInjectColorEnd,
                    value = design.colorEnd,
                    onChange = { onDesignChange(design.copy(colorEnd = it)) }
                )
                ColorField(
                    label = Strings.appModifierInjectBorderColor,
                    value = design.borderColor,
                    onChange = { onDesignChange(design.copy(borderColor = it)) }
                )

                NumericField(
                    label = Strings.appModifierInjectBorderWidth,
                    value = design.borderWidthDp,
                    enabled = true,
                    onChange = { onDesignChange(design.copy(borderWidthDp = it.coerceIn(0, 8))) }
                )
                NumericField(
                    label = Strings.appModifierInjectElevation,
                    value = design.elevationDp,
                    enabled = true,
                    onChange = { onDesignChange(design.copy(elevationDp = it.coerceIn(0, 24))) }
                )

                WtaToggleRow(
                    title = Strings.appModifierInjectPressAnimation,
                    checked = design.pressAnimation,
                    onCheckedChange = { onDesignChange(design.copy(pressAnimation = it)) }
                )
                WtaToggleRow(
                    title = Strings.appModifierInjectIdleFade,
                    checked = design.idleFade,
                    onCheckedChange = { onDesignChange(design.copy(idleFade = it)) }
                )
            }
        }
    }
}

@Composable
fun InjectionReviewCard(plan: List<InjectionPlanEntry>) {
    if (plan.isEmpty()) return
    WtaSettingCard {
        WtaChoiceRow(
            title = Strings.appModifierInjectReviewTitle,
            value = Strings.appModifierInjectSelected(plan.size),
            icon = Icons.Outlined.Bolt,
            onClick = { }
        )
        Column(
            modifier = Modifier.padding(
                horizontal = WtaSpacing.RowHorizontal,
                vertical = WtaSpacing.ContentGap
            ),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            plan.forEach { entry ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                if (entry.isFailure) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.primary
                            )
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = entry.className.substringAfterLast('.'),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${statusLabel(entry)} • ${entry.dexName ?: "—"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActivityPickerDialog(
    activities: List<TargetActivity>,
    selected: List<String>,
    plan: List<InjectionPlanEntry>,
    onDismiss: () -> Unit,
    onConfirm: (List<String>) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var hideLibrary by remember { mutableStateOf(true) }
    var working by remember { mutableStateOf(selected.toSet()) }

    if (working.isEmpty()) {
        val defaults = ActivityFilter.defaults(activities)
        if (defaults.isNotEmpty()) working = defaults.toSet()
    }

    val visible = ActivityFilter.filter(activities, query, hideLibrary)
    val failures = remember(plan) { plan.filter { it.isFailure }.associateBy { it.className } }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        WtaCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                Text(
                    text = Strings.appModifierInjectPickerTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                Text(
                    text = Strings.appModifierInjectCount(working.size, activities.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                PremiumTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    label = { Text(Strings.appModifierInjectSearch) },
                    leadingIcon = {
                        Icon(Icons.Outlined.Search, contentDescription = null)
                    },
                    singleLine = true
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WtaButton(onClick = { working = ActivityFilter.selectable(visible).toSet() }, text = Strings.appModifierInjectSelectAll, variant = WtaButtonVariant.Text, size = WtaButtonSize.Small)
                    WtaButton(onClick = { working = emptySet() }, text = Strings.appModifierInjectClear, variant = WtaButtonVariant.Text, size = WtaButtonSize.Small)
                    Spacer(Modifier.weight(1f))
                    WtaButton(onClick = { hideLibrary = !hideLibrary }, variant = WtaButtonVariant.Text, size = WtaButtonSize.Small) {
                        Text(
                            text = Strings.appModifierInjectHideLibrary,
                            color = if (hideLibrary) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }

                if (visible.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = Strings.appModifierInjectNoResults,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                        items(visible, key = { it.declaredName }) { activity ->
                            ActivityRow(
                                activity = activity,
                                checked = working.contains(activity.className),
                                failure = failures[activity.className]?.let { statusLabel(it) },
                                onToggle = {
                                    working = ActivityFilter.toggle(working, activity.className)
                                }
                            )
                        }
                    }
                }

                if (working.isEmpty()) {
                    Text(
                        text = Strings.appModifierInjectNoSelection,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    WtaDialogActions(
                        onDismiss = onDismiss,
                        dismissText = Strings.appModifierInjectCancel,
                        onConfirm = { onConfirm(working.toList()) },
                        confirmText = Strings.appModifierInjectNext,
                        confirmEnabled = working.isNotEmpty()
                    )
                }
            }
        }
    }
}

@Composable
private fun ActivityRow(
    activity: TargetActivity,
    checked: Boolean,
    failure: String?,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = { onToggle() })
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = activity.shortName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (activity.launcher) {
                    Badge(Strings.appModifierInjectBadgeLauncher)
                }
                if (activity.isAlias) {
                    Badge(Strings.appModifierInjectBadgeAlias)
                }
                if (activity.libraryOwned) {
                    Badge(Strings.appModifierInjectBadgeLibrary)
                }
            }
            Text(
                text = activity.className,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (failure != null) {
                Text(
                    text = failure,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun Badge(text: String) {
    Box(
        modifier = Modifier
            .padding(start = 6.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 5.dp, vertical = 1.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

@Composable
private fun IconThumbnail(path: String) {
    val bitmap = remember(path) {
        runCatching {
            android.graphics.BitmapFactory.decodeFile(path)?.asImageBitmap()
        }.getOrNull()
    }
    if (bitmap == null) return
    Image(
        bitmap = bitmap,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
    )
}

@Composable
private fun ColorField(label: String, value: String, onChange: (String) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(parseColorSafe(value))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
        )
        Spacer(Modifier.width(10.dp))
        PremiumTextField(
            value = value,
            onValueChange = { onChange(it.uppercase().take(9)) },
            modifier = Modifier.weight(1f),
            label = { Text(label) },
            singleLine = true
        )
    }
}

@Composable
private fun ButtonPreview(design: ButtonDesign) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp),
        contentAlignment = Alignment.Center
    ) {
        val start = parseColorSafe(design.colorStart)
        val end = parseColorSafe(design.colorEnd)
        val size = 64.dp
        val shape = when (design.shape) {
            ButtonShape.CIRCLE -> CircleShape
            ButtonShape.SQUARE -> RoundedCornerShape(16.dp)
            ButtonShape.CAPSULE -> RoundedCornerShape(22.dp)
        }
        Box(
            modifier = Modifier
                .size(size)
                .clip(shape)
                .background(Brush.linearGradient(listOf(start, end)))
                .border(
                    width = design.borderWidthDp.dp,
                    color = parseColorSafe(design.borderColor),
                    shape = shape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = design.text.ifBlank { "+" },
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun statusLabel(entry: InjectionPlanEntry): String = when (entry.status) {
    InjectionPlanEntry.Status.HOOKS_ON_CREATE -> Strings.appModifierInjectStatusOnCreate
    InjectionPlanEntry.Status.HOOKS_INHERITED_CREATE -> Strings.appModifierInjectStatusInherited
    InjectionPlanEntry.Status.MISSING -> Strings.appModifierInjectStatusMissing
    InjectionPlanEntry.Status.ABSTRACT -> Strings.appModifierInjectStatusAbstract
}

private fun shapeLabel(shape: ButtonShape): String = when (shape) {
    ButtonShape.CIRCLE -> Strings.appModifierInjectShapeCircle
    ButtonShape.SQUARE -> Strings.appModifierInjectShapeSquare
    ButtonShape.CAPSULE -> Strings.appModifierInjectShapeCapsule
}

private fun parseColorSafe(value: String): Color = try {
    val hex = value.trim().removePrefix("#")
    when (hex.length) {
        6 -> Color(0xFF000000 or hex.toLong(16))
        8 -> Color(hex.toLong(16))
        else -> Color(0xFF5B3FD1)
    }
} catch (error: Exception) {
    Color(0xFF5B3FD1)
}

