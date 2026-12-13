package com.webtoapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import com.webtoapp.ui.animation.CardExpandTransition
import com.webtoapp.ui.animation.CardCollapseTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.webtoapp.core.i18n.Strings
import com.webtoapp.ui.theme.ifDescriptionsShown
import com.webtoapp.data.model.*
import com.webtoapp.ui.components.*
import com.webtoapp.ui.components.announcement.AnnouncementDialog
import com.webtoapp.ui.components.announcement.AnnouncementConfig
import com.webtoapp.ui.components.announcement.AnnouncementTemplateSelector
import com.webtoapp.ui.components.announcement.AnnouncementTemplate
import com.webtoapp.ui.components.announcement.toStoredTemplate
import com.webtoapp.ui.components.announcement.toUiTemplate
import com.webtoapp.ui.design.WtaTextField
import com.webtoapp.ui.design.WtaButton
import com.webtoapp.ui.design.WtaButtonSize
import com.webtoapp.ui.design.WtaButtonVariant
import com.webtoapp.ui.design.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnnouncementCard(
    enabled: Boolean,
    announcement: Announcement,
    onEnabledChange: (Boolean) -> Unit,
    onAnnouncementChange: (Announcement) -> Unit
) {
    var showPreview by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current

    val iconPickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        uri?.let {
            try {
                val savedPath = com.webtoapp.util.IconStorage.saveIconFromUri(context, it)
                if (savedPath != null) {
                    onAnnouncementChange(announcement.copy(customIconPath = savedPath))
                }
            } catch (_: Exception) {}
        }
    }

    var pendingHtmlIndex by remember { mutableStateOf<Int?>(null) }
    val htmlPickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        val index = pendingHtmlIndex
        pendingHtmlIndex = null
        if (uri == null || index == null) return@rememberLauncherForActivityResult
        val path = com.webtoapp.util.PayloadStorage.saveFromUri(context, uri, "html") ?: return@rememberLauncherForActivityResult
        val buttons = announcement.window.buttons.toMutableList()
        if (index !in buttons.indices) return@rememberLauncherForActivityResult
        buttons[index] = buttons[index].copy(htmlFile = path)
        onAnnouncementChange(announcement.copy(window = announcement.window.copy(buttons = buttons)))
    }

    val previewBitmap = remember(announcement.customIconPath) {
        announcement.customIconPath?.let { p ->
            try { com.webtoapp.util.BoundedBitmaps.decodeBoundedBitmapFile(p) } catch (e: Exception) { null }
        }
    }

    if (showPreview && (announcement.title.isNotBlank() || announcement.content.isNotBlank())) {
        AnnouncementDialog(
            config = AnnouncementConfig(
                announcement = announcement,
                template = announcement.template.toUiTemplate(),
                customIconBitmap = previewBitmap
            ),
            onDismiss = { showPreview = false },
            onLinkClick = {  }
        )
    }

    WtaSettingCard {
        WtaToggleRow(
            icon = Icons.Outlined.Campaign,
            title = Strings.popupAnnouncement,
            checked = enabled,
            onCheckedChange = onEnabledChange
        )

        AnimatedVisibility(
            visible = wtaSettingChildrenVisible(Strings.popupAnnouncement, enabled),
            enter = CardExpandTransition,
            exit = CardCollapseTransition
        ) {
            Column {
                WtaSectionDivider()

                Column(
                    modifier = Modifier.padding(horizontal = WtaSpacing.RowHorizontal),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Spacer(modifier = Modifier.height(WtaSpacing.ContentGap))

                    AnnouncementTemplateSelector(
                        selectedTemplate = announcement.template.toUiTemplate(),
                        onTemplateSelected = { template ->
                            onAnnouncementChange(announcement.withTemplate(template.toStoredTemplate()))
                        }
                    )
                }

                WtaToggleRow(
                    icon = Icons.Outlined.Image,
                    title = Strings.announcementShowIcon,
                    subtitle = Strings.announcementShowIconHint.ifDescriptionsShown(),
                    checked = announcement.showIcon,
                    onCheckedChange = {
                        onAnnouncementChange(announcement.copy(showIcon = it))
                    }
                )

                AnimatedVisibility(visible = announcement.showIcon) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = WtaSpacing.RowHorizontal),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            val bitmap = previewBitmap
                            if (bitmap != null) {
                                androidx.compose.foundation.Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                            } else {
                                Icon(
                                    Icons.Outlined.Campaign,
                                    null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        if (announcement.customIconPath != null) {
                            androidx.compose.material3.OutlinedButton(
                                onClick = { iconPickerLauncher.launch("image/*") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(Strings.announcementCustomIcon, modifier = Modifier.wtaSettingAnchor(Strings.announcementCustomIcon))
                            }
                            androidx.compose.material3.TextButton(
                                onClick = {
                                    onAnnouncementChange(announcement.copy(customIconPath = null))
                                }
                            ) {
                                Text(
                                    Strings.announcementRemoveCustomIcon,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        } else {
                            androidx.compose.material3.OutlinedButton(
                                onClick = { iconPickerLauncher.launch("image/*") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.AddPhotoAlternate, null, Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(Strings.announcementCustomIcon, modifier = Modifier.wtaSettingAnchor(Strings.announcementCustomIcon))
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(horizontal = WtaSpacing.RowHorizontal),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    WtaTextField(
                        value = announcement.title,
                        onValueChange = {
                            onAnnouncementChange(announcement.copy(title = it))
                        },
                        label = { Text(Strings.announcementTitle, modifier = Modifier.wtaSettingAnchor(Strings.announcementTitle)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    WtaTextField(
                        value = announcement.content,
                        onValueChange = {
                            onAnnouncementChange(announcement.copy(content = it))
                        },
                        label = { Text(Strings.announcementContent, modifier = Modifier.wtaSettingAnchor(Strings.announcementContent)) },
                        supportingText = {
                            if (!announcement.contentIsHtml) {
                                Text(
                                    "${announcement.content.length}/500",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (announcement.content.length > 500)
                                        MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        minLines = 3,
                        maxLines = if (announcement.contentIsHtml) 10 else 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                WtaToggleRow(
                    icon = Icons.Outlined.Code,
                    title = Strings.announcementContentHtml,
                    subtitle = Strings.announcementContentHtmlDesc.ifDescriptionsShown(),
                    checked = announcement.contentIsHtml,
                    onCheckedChange = {
                        onAnnouncementChange(announcement.copy(contentIsHtml = it))
                    }
                )

                Column(
                    modifier = Modifier.padding(horizontal = WtaSpacing.RowHorizontal),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WtaTextField(
                        value = announcement.linkUrl ?: "",
                        onValueChange = {
                            onAnnouncementChange(announcement.copy(linkUrl = it.ifBlank { null }))
                        },
                        label = { Text(Strings.linkUrl, modifier = Modifier.wtaSettingAnchor(Strings.linkUrl)) },
                        placeholder = { Text("https://...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    AnimatedVisibility(
                        visible = !announcement.linkUrl.isNullOrBlank()
                    ) {
                        WtaTextField(
                            value = announcement.linkText ?: "",
                            onValueChange = {
                                onAnnouncementChange(announcement.copy(linkText = it.ifBlank { null }))
                            },
                            label = { Text(Strings.linkButtonText, modifier = Modifier.wtaSettingAnchor(Strings.linkButtonText)) },
                            placeholder = { Text(Strings.viewDetails) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    PremiumOutlinedButton(
                        onClick = { showPreview = true },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = announcement.title.isNotBlank() || announcement.content.isNotBlank()
                    ) {
                        Icon(Icons.Outlined.Preview, null, Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(Strings.previewAnnouncementEffect, modifier = Modifier.wtaSettingAnchor(Strings.previewAnnouncementEffect))
                    }

                    Spacer(modifier = Modifier.height(WtaSpacing.ContentGap))
                }

                WtaSectionDivider()

                AnnouncementTriggerSection(
                    announcement = announcement,
                    onAnnouncementChange = onAnnouncementChange
                )

                WtaSectionDivider()

                AnnouncementRunScheduleSection(
                    announcement = announcement,
                    onAnnouncementChange = onAnnouncementChange
                )

                WtaSectionDivider()

                AnnouncementWindowSection(
                    announcement = announcement,
                    onAnnouncementChange = onAnnouncementChange,
                    onPickIcon = { iconPickerLauncher.launch("image/*") },
                    onPickHtmlFile = { index ->
                        pendingHtmlIndex = index
                        htmlPickerLauncher.launch("*/*")
                    }
                )

                WtaSectionDivider()

                AnnouncementAdvancedSection(
                    announcement = announcement,
                    onAnnouncementChange = onAnnouncementChange
                )

                Spacer(modifier = Modifier.height(WtaSpacing.ContentGap))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AnnouncementRunScheduleSection(
    announcement: Announcement,
    onAnnouncementChange: (Announcement) -> Unit
) {
    var expanded by rememberWtaSettingExpansion(Strings.appModifierRunSchedule)

    WtaChoiceRow(
        title = Strings.appModifierRunSchedule,
        icon = Icons.Outlined.Schedule,
        value = "",
        isExpanded = expanded,
        onClick = { expanded = !expanded }
    )

    AnimatedVisibility(
        visible = expanded,
        enter = CardExpandTransition,
        exit = CardCollapseTransition
    ) {
        AnnouncementRunSettingsGroup(
            schedule = announcement.schedule,
            enabled = announcement.enabled,
            onChange = { onAnnouncementChange(announcement.withSchedule(it)) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AnnouncementWindowSection(
    announcement: Announcement,
    onAnnouncementChange: (Announcement) -> Unit,
    onPickIcon: () -> Unit,
    onPickHtmlFile: (Int) -> Unit
) {
    var expanded by rememberWtaSettingExpansion(Strings.appModifierWindowDesign)

    WtaChoiceRow(
        title = Strings.appModifierWindowDesign,
        icon = Icons.Outlined.Window,
        value = "",
        isExpanded = expanded,
        onClick = { expanded = !expanded }
    )

    AnimatedVisibility(
        visible = expanded,
        enter = CardExpandTransition,
        exit = CardCollapseTransition
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(WtaSpacing.ContentGap)) {
            AnnouncementWindowDesignGroup(
                window = announcement.window,
                enabled = announcement.enabled,
                onWindowChange = { window ->
                    onAnnouncementChange(announcement.copy(window = window))
                },
                onPickIcon = onPickIcon
            )
            WtaSectionDivider()
            AnnouncementWindowButtonsEditor(
                window = announcement.window,
                enabled = announcement.enabled,
                onWindowChange = { window ->
                    onAnnouncementChange(announcement.copy(window = window))
                },
                onPickHtmlFile = onPickHtmlFile
            )
            WtaSectionDivider()
            AnnouncementWindowPreview(window = announcement.resolvedWindow())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AnnouncementTriggerSection(
    announcement: Announcement,
    onAnnouncementChange: (Announcement) -> Unit
) {
    var expanded by rememberWtaSettingExpansion(Strings.announcementTriggerSettings)

    WtaChoiceRow(
        title = Strings.announcementTriggerSettings,
        icon = Icons.Outlined.AccessTime,
        value = "",
        isExpanded = expanded,
        onClick = { expanded = !expanded }
    )

    AnimatedVisibility(
        visible = expanded,
        enter = CardExpandTransition,
        exit = CardCollapseTransition
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            WtaToggleRow(
                title = Strings.announcementTriggerOnLaunch,
                subtitle = Strings.announcementTriggerOnLaunchHint.ifDescriptionsShown(),
                icon = Icons.Outlined.RocketLaunch,
                checked = announcement.triggerOnLaunch,
                onCheckedChange = {
                    onAnnouncementChange(announcement.withTriggers(onLaunch = it))
                }
            )

            WtaToggleRow(
                title = Strings.announcementTriggerOnNoNetwork,
                subtitle = Strings.announcementTriggerOnNoNetworkHint.ifDescriptionsShown(),
                icon = Icons.Outlined.CloudOff,
                checked = announcement.triggerOnNoNetwork,
                onCheckedChange = {
                    onAnnouncementChange(announcement.withTriggers(onNoNetwork = it))
                }
            )

            var intervalExpanded by remember { mutableStateOf(false) }
            val intervalOptions = listOf(0, 1, 3, 5, 10, 15, 30, 60)

            WtaSettingRow(
                title = Strings.announcementTriggerInterval,
                subtitle = Strings.announcementTriggerIntervalHint.ifDescriptionsShown(),
                icon = Icons.Outlined.Timer
            ) {
                ExposedDropdownMenuBox(
                    expanded = intervalExpanded,
                    onExpandedChange = { intervalExpanded = it },
                    modifier = Modifier.width(110.dp)
                ) {
                    WtaButton(onClick = { intervalExpanded = true },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(WtaRadius.Button), variant = WtaButtonVariant.Tonal, size = WtaButtonSize.Medium) {
                        Text(
                            if (announcement.triggerIntervalMinutes == 0)
                                Strings.announcementIntervalDisabled
                            else
                                "${announcement.triggerIntervalMinutes} ${Strings.minutesShort}",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = intervalExpanded)
                    }
                    ExposedDropdownMenu(
                        expanded = intervalExpanded,
                        onDismissRequest = { intervalExpanded = false }
                    ) {
                        intervalOptions.forEach { interval ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (interval == announcement.triggerIntervalMinutes) {
                                            Icon(
                                                Icons.Filled.Check, null,
                                                modifier = Modifier.size(16.dp),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                        }
                                        Text(
                                            if (interval == 0) Strings.announcementIntervalDisabled
                                            else "$interval ${Strings.minutesShort}"
                                        )
                                    }
                                },
                                onClick = {
                                    onAnnouncementChange(announcement.withTriggers(intervalMinutes = interval))
                                    intervalExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = announcement.triggerIntervalMinutes > 0
            ) {
                WtaToggleRow(
                    title = Strings.announcementTriggerIntervalIncludeLaunch,
                    icon = Icons.Outlined.PlayCircle,
                    checked = announcement.triggerIntervalIncludeLaunch,
                    onCheckedChange = {
                        onAnnouncementChange(announcement.withTriggers(includeLaunch = it))
                    }
                )
            }

            WtaSectionDivider()

            Text(
                Strings.displayFrequency,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(
                    start = WtaSpacing.RowHorizontal,
                    top = WtaSpacing.ContentGap,
                    bottom = WtaSpacing.ContentGap
                )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = WtaSpacing.RowHorizontal),
                horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Small)
            ) {
                WtaChip(
                    selected = announcement.showOnce,
                    onClick = { onAnnouncementChange(announcement.withTriggers(once = true)) },
                    label = Strings.showOnce,
                    showSelectedCheck = false
                )
                WtaChip(
                    selected = !announcement.showOnce,
                    onClick = { onAnnouncementChange(announcement.withTriggers(once = false)) },
                    label = Strings.everyLaunch,
                    showSelectedCheck = false
                )
            }
        }
    }
}

internal fun Announcement.withTemplate(
    type: com.webtoapp.data.model.AnnouncementTemplateType
): Announcement {
    val dark = type.toUiTemplate() == AnnouncementTemplate.DARK
    return copy(
        template = type,
        window = window.copy(
            theme = if (dark) com.webtoapp.data.model.WindowTheme.DARK
            else com.webtoapp.data.model.WindowTheme.LIGHT,
            background = null,
            textColor = null,
            accent = null
        )
    )
}

internal fun Announcement.withSchedule(schedule: com.webtoapp.data.model.ShowSchedule): Announcement =
    copy(
        schedule = schedule,
        showOnce = schedule.mode == com.webtoapp.data.model.ShowFrequency.ONCE,
        triggerOnLaunch = schedule.showOnLaunch,
        triggerOnNoNetwork = schedule.showOnNoNetwork,
        triggerIntervalMinutes = if (schedule.mode == com.webtoapp.data.model.ShowFrequency.INTERVAL) {
            schedule.intervalMinutes
        } else {
            0
        },
        triggerIntervalIncludeLaunch = schedule.bypassIntervalOnLaunch
    )


internal fun Announcement.withTriggers(
    onLaunch: Boolean = triggerOnLaunch,
    onNoNetwork: Boolean = triggerOnNoNetwork,
    intervalMinutes: Int = triggerIntervalMinutes,
    includeLaunch: Boolean = triggerIntervalIncludeLaunch,
    once: Boolean = showOnce
): Announcement = copy(
    triggerOnLaunch = onLaunch,
    triggerOnNoNetwork = onNoNetwork,
    triggerIntervalMinutes = intervalMinutes,
    triggerIntervalIncludeLaunch = includeLaunch,
    showOnce = once,
    schedule = schedule.copy(
        mode = when {
            intervalMinutes > 0 -> com.webtoapp.data.model.ShowFrequency.INTERVAL
            once -> com.webtoapp.data.model.ShowFrequency.ONCE
            else -> com.webtoapp.data.model.ShowFrequency.EVERY_LAUNCH
        },
        intervalMinutes = intervalMinutes,
        showOnLaunch = onLaunch,
        showOnNoNetwork = onNoNetwork,
        bypassIntervalOnLaunch = includeLaunch
    )
)

internal fun Announcement.resolvedWindow(): com.webtoapp.data.model.AnnouncementWindow {
    val base = window
    val buttons = if (base.buttons.size == 1 && base.buttons.first().text == "OK" &&
        !linkUrl.isNullOrBlank()
    ) {
        listOf(
            base.buttons.first(),
            com.webtoapp.data.model.WindowButtonSpec(
                id = "link",
                text = linkText.orEmpty().ifBlank { Strings.appModifierActionUrl },
                style = com.webtoapp.data.model.WindowButtonStyle.TONAL,
                action = com.webtoapp.data.model.WindowActionType.OPEN_URL,
                value = linkUrl.orEmpty()
            )
        )
    } else {
        base.buttons
    }
    return base.copy(
        title = base.title.ifBlank { title },
        content = base.content.ifBlank { content },
        contentIsHtml = base.contentIsHtml || contentIsHtml,
        iconPath = base.iconPath ?: customIconPath,
        buttons = buttons
    )
}

@Composable
private fun AnnouncementAdvancedSection(
    announcement: Announcement,
    onAnnouncementChange: (Announcement) -> Unit
) {
    var expanded by rememberWtaSettingExpansion(Strings.announcementAdvancedOptions)

    WtaChoiceRow(
        title = Strings.announcementAdvancedOptions,
        icon = Icons.Outlined.Tune,
        value = "",
        isExpanded = expanded,
        onClick = { expanded = !expanded }
    )

    AnimatedVisibility(
        visible = expanded,
        enter = CardExpandTransition,
        exit = CardCollapseTransition
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            WtaToggleRow(
                title = Strings.announcementRequireConfirmLabel,
                subtitle = Strings.announcementRequireConfirmHint.ifDescriptionsShown(),
                icon = Icons.Outlined.TaskAlt,
                checked = announcement.requireConfirmation,
                onCheckedChange = {
                    onAnnouncementChange(announcement.copy(requireConfirmation = it))
                }
            )

            WtaToggleRow(
                title = Strings.announcementAllowNeverShowLabel,
                subtitle = Strings.announcementAllowNeverShowHint.ifDescriptionsShown(),
                icon = Icons.Outlined.VisibilityOff,
                checked = announcement.allowNeverShow,
                onCheckedChange = {
                    onAnnouncementChange(announcement.copy(allowNeverShow = it))
                }
            )
        }
    }
}
