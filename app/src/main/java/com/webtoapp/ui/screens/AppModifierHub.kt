package com.webtoapp.ui.screens

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Facebook
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.webtoapp.core.i18n.AppLanguage
import com.webtoapp.core.i18n.LanguageManager
import com.webtoapp.core.i18n.Strings
import com.webtoapp.ui.design.WtaButton
import com.webtoapp.ui.design.WtaButtonSize
import com.webtoapp.ui.design.WtaButtonVariant
import com.webtoapp.ui.design.WtaScreen
import com.webtoapp.ui.design.WtaSection
import com.webtoapp.ui.design.WtaSectionDivider
import com.webtoapp.ui.design.WtaSegmentedRow
import com.webtoapp.ui.design.WtaSelectableRow
import com.webtoapp.ui.design.WtaSettingCard
import com.webtoapp.ui.design.WtaSettingRow
import com.webtoapp.ui.design.WtaSpacing
import com.webtoapp.ui.design.WtaToggleRow
import com.webtoapp.ui.theme.AppAccent
import com.webtoapp.ui.theme.ThemeManager
import kotlinx.coroutines.launch

private const val ACCENTS_PER_ROW = 6

object AppModifierLinks {
    const val EMAIL = "mwings740@gmail.com"
    const val UPDATES = "https://t.me/SourceForging"
    const val TELEGRAM_CHANNEL = "https://t.me/+SiOMr4JAU8thZDFk"
    const val SUPPORT_GROUP = "https://t.me/+ZXt8aHvs5ok2ZjM0"
    const val FACEBOOK = "https://www.facebook.com/share/1DuqpyXuTa/"
    const val SHAM_CASH = "963793dbb5e910b81683981b2c8fd9f6"
}

private fun Context.startSafely(intent: Intent): Boolean {
    return try {
        startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    } catch (e: Exception) {
        false
    }
}

internal fun Context.openEmail(): Boolean {
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${AppModifierLinks.EMAIL}"))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    if (startSafely(intent)) return true
    return startSafely(
        Intent(Intent.ACTION_VIEW, Uri.parse("mailto:${AppModifierLinks.EMAIL}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
}

internal fun Context.openTelegram(url: String): Boolean {
    val handle = url.substringAfter("t.me/").substringBefore("?")
    val deepLink = if (handle.startsWith("+")) {
        "tg://join?invite=${handle.removePrefix("+")}"
    } else {
        "tg://resolve?domain=$handle"
    }
    val telegram = Intent(Intent.ACTION_VIEW, Uri.parse(deepLink))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    if (startSafely(telegram)) return true
    return openUrl(url)
}

internal fun Context.openUrl(url: String): Boolean =
    startSafely(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))

internal fun Context.copyToClipboard(label: String, value: String) {
    val clipboard = ContextCompat.getSystemService(this, ClipboardManager::class.java)
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, value))
}

@Composable
fun AppModifierHubScreen(
    onOpenApps: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var menuOpen by remember { mutableStateOf(false) }
    val icon = remember { context.applicationInfo.loadIcon(context.packageManager) }

    WtaScreen(
        title = Strings.appIconModifier,
        onBack = onBack,
        actions = {
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Outlined.MoreVert, contentDescription = Strings.appModifierMoreOptions)
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(Strings.appModifierAppSettings) },
                        leadingIcon = { Icon(Icons.Outlined.Settings, contentDescription = null) },
                        onClick = {
                            menuOpen = false
                            onOpenSettings()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(Strings.appModifierAboutApp) },
                        leadingIcon = { Icon(Icons.Outlined.Info, contentDescription = null) },
                        onClick = {
                            menuOpen = false
                            onOpenAbout()
                        }
                    )
                }
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = WtaSpacing.RowHorizontal, vertical = WtaSpacing.SectionGap),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(WtaSpacing.SectionGap))
            Image(
                bitmap = remember(icon) { icon.toBitmap(192).asImageBitmap() },
                contentDescription = null,
                modifier = Modifier.size(96.dp)
            )
            Spacer(Modifier.height(WtaSpacing.ContentGap))
            Text(
                text = Strings.appIconModifier,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(WtaSpacing.Small))
            Text(
                text = Strings.appModifierWelcomeTagline,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(WtaSpacing.SectionGap))
            WtaButton(
                onClick = onOpenApps,
                text = Strings.appModifierManageApps,
                modifier = Modifier.fillMaxWidth(),
                variant = WtaButtonVariant.Primary,
                size = WtaButtonSize.Large,
                leadingIcon = Icons.Outlined.Tune,
                trailingIcon = Icons.Outlined.MoreVert
            )
            Spacer(Modifier.height(WtaSpacing.SectionGap))
            WtaSection(title = Strings.appModifierQuickSettings) {
                WtaSettingCard {
                    Column {
                        Column(
                            modifier = Modifier.padding(
                                horizontal = WtaSpacing.RowHorizontal,
                                vertical = WtaSpacing.ContentGap
                            )
                        ) {
                            Text(
                                text = Strings.appModifierDisplayMode,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(WtaSpacing.Small))
                            DisplayModeSelector()
                        }
                        WtaSectionDivider()
                        WtaSettingRow(
                            title = Strings.appModifierLanguageSection,
                            subtitle = Strings.currentLanguage.value.nativeName,
                            icon = Icons.Outlined.Translate,
                            onClick = onOpenSettings
                        )
                        WtaSectionDivider()
                        WtaSettingRow(
                            title = Strings.appModifierAllSettings,
                            icon = Icons.Outlined.Settings,
                            onClick = onOpenSettings
                        )
                        WtaSectionDivider()
                        WtaSettingRow(
                            title = Strings.appModifierAboutApp,
                            icon = Icons.Outlined.Info,
                            onClick = onOpenAbout
                        )
                    }
                }
            }
            Spacer(Modifier.height(WtaSpacing.SectionGap))
        }
    }
}

@Composable
fun AppModifierSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val themeManager = remember { ThemeManager.getInstance(context) }
    val scope = rememberCoroutineScope()
    val darkMode by themeManager.darkModeFlow.collectAsStateWithLifecycle()
    val accent by themeManager.accentFlow.collectAsStateWithLifecycle()
    val fontSize by themeManager.fontSizeFlow.collectAsStateWithLifecycle()
    val cornerStyle by themeManager.cornerStyleFlow.collectAsStateWithLifecycle()
    val animations by themeManager.enableAnimationsFlow.collectAsStateWithLifecycle()
    val haptics by themeManager.enableHapticsFlow.collectAsStateWithLifecycle()
    val descriptions by themeManager.showDescriptionsFlow.collectAsStateWithLifecycle()
    val language by Strings.currentLanguage
    val clipboardLabel = Strings.appModifierSupportShamCash
    val copied = Strings.appModifierCopied
    val unavailable = Strings.appModifierLinkUnavailable

    fun notify(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    fun persist(block: suspend () -> Unit) {
        scope.launch { block() }
    }

    WtaScreen(
        title = Strings.appModifierAppSettings,
        onBack = onBack
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = WtaSpacing.RowHorizontal, vertical = WtaSpacing.SectionGap),
            verticalArrangement = Arrangement.spacedBy(WtaSpacing.ContentGap)
        ) {
            WtaSection(title = Strings.appModifierAppearance) {
                WtaSettingCard {
                    Column {
                        SettingZone(Strings.appModifierDisplayMode) {
                            val modes = ThemeManager.DarkModeSettings.entries
                            WtaSegmentedRow(
                                options = modes.map { it.getDisplayName() },
                                selectedIndex = modes.indexOf(darkMode).coerceAtLeast(0),
                                onSelect = { index -> persist { themeManager.setDarkMode(modes[index]) } }
                            )
                        }
                        WtaSectionDivider()
                        SettingZone(Strings.appModifierFontSize) {
                            val sizes = ThemeManager.FontSize.entries
                            WtaSegmentedRow(
                                options = sizes.map { it.getDisplayName() },
                                selectedIndex = sizes.indexOf(fontSize).coerceAtLeast(0),
                                onSelect = { index -> persist { themeManager.setFontSize(sizes[index]) } }
                            )
                        }
                        WtaSectionDivider()
                        SettingZone(Strings.appModifierCornerStyle) {
                            val corners = ThemeManager.CornerStyle.entries
                            WtaSegmentedRow(
                                options = corners.map { it.getDisplayName() },
                                selectedIndex = corners.indexOf(cornerStyle).coerceAtLeast(0),
                                onSelect = { index -> persist { themeManager.setCornerStyle(corners[index]) } }
                            )
                        }
                        WtaSectionDivider()
                        SettingZone(Strings.appModifierAccentColor) {
                            Column(verticalArrangement = Arrangement.spacedBy(WtaSpacing.Small)) {
                                AppAccent.entries.chunked(ACCENTS_PER_ROW).forEach { row ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Small)) {
                                        row.forEach { option ->
                                            AccentSwatch(
                                                accent = option,
                                                selected = option == accent,
                                                onClick = { persist { themeManager.setAccent(option) } }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            WtaSection(title = Strings.appModifierLanguageSection) {
                WtaSettingCard {
                    Column {
                        Column(
                            modifier = Modifier.padding(
                                horizontal = WtaSpacing.RowHorizontal,
                                vertical = WtaSpacing.ContentGap
                            ),
                            verticalArrangement = Arrangement.spacedBy(WtaSpacing.Tiny)
                        ) {
                            AppLanguage.entries.forEach { option ->
                                WtaSelectableRow(
                                    title = option.nativeName,
                                    subtitle = option.displayName.takeIf { it != option.nativeName },
                                    selected = option == language,
                                    onClick = {
                                        Strings.setLanguage(option)
                                        Strings.attachContext(context, option)
                                        persist { LanguageManager.getInstance(context).setLanguage(option) }
                                    }
                                )
                            }
                        }
                    }
                }
            }
            WtaSection(title = Strings.appModifierBehaviorSection) {
                WtaSettingCard {
                    Column {
                        WtaToggleRow(
                            title = Strings.appModifierAnimations,
                            checked = animations,
                            onCheckedChange = { value -> persist { themeManager.setEnableAnimations(value) } }
                        )
                        WtaSectionDivider()
                        WtaToggleRow(
                            title = Strings.appModifierHaptics,
                            checked = haptics,
                            onCheckedChange = { value -> persist { themeManager.setEnableHaptics(value) } }
                        )
                        WtaSectionDivider()
                        WtaToggleRow(
                            title = Strings.appModifierDescriptions,
                            checked = descriptions,
                            onCheckedChange = { value -> persist { themeManager.setShowDescriptions(value) } }
                        )
                    }
                }
            }
            WtaSection(title = Strings.appModifierSupportSection) {
                WtaSettingCard {
                    Column {
                        SupportRow(
                            title = Strings.appModifierSupportEmail,
                            subtitle = AppModifierLinks.EMAIL,
                            icon = Icons.Outlined.Email
                        ) {
                            if (!context.openEmail()) notify(unavailable)
                        }
                        SupportRow(
                            title = Strings.appModifierSupportUpdates,
                            subtitle = AppModifierLinks.UPDATES,
                            icon = Icons.Outlined.Campaign
                        ) {
                            if (!context.openTelegram(AppModifierLinks.UPDATES)) notify(unavailable)
                        }
                        SupportRow(
                            title = Strings.appModifierSupportTelegram,
                            subtitle = AppModifierLinks.TELEGRAM_CHANNEL,
                            icon = Icons.Outlined.Campaign
                        ) {
                            if (!context.openTelegram(AppModifierLinks.TELEGRAM_CHANNEL)) notify(unavailable)
                        }
                        SupportRow(
                            title = Strings.appModifierSupportGroup,
                            subtitle = AppModifierLinks.SUPPORT_GROUP,
                            icon = Icons.Outlined.SupportAgent
                        ) {
                            if (!context.openTelegram(AppModifierLinks.SUPPORT_GROUP)) notify(unavailable)
                        }
                        SupportRow(
                            title = Strings.appModifierSupportFacebook,
                            subtitle = AppModifierLinks.FACEBOOK,
                            icon = Icons.Outlined.Facebook
                        ) {
                            if (!context.openUrl(AppModifierLinks.FACEBOOK)) notify(unavailable)
                        }
                        SupportRow(
                            title = Strings.appModifierSupportShamCash,
                            subtitle = AppModifierLinks.SHAM_CASH,
                            icon = Icons.Outlined.Payments
                        ) {
                            context.copyToClipboard(clipboardLabel, AppModifierLinks.SHAM_CASH)
                            notify(copied)
                        }
                    }
                }
            }
            Spacer(Modifier.height(WtaSpacing.SectionGap))
        }
    }
}

@Composable
private fun SettingZone(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier.padding(
            horizontal = WtaSpacing.RowHorizontal,
            vertical = WtaSpacing.ContentGap
        ),
        verticalArrangement = Arrangement.spacedBy(WtaSpacing.Small)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        content()
    }
}

@Composable
private fun DisplayModeSelector(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val themeManager = remember { ThemeManager.getInstance(context) }
    val scope = rememberCoroutineScope()
    val darkMode by themeManager.darkModeFlow.collectAsStateWithLifecycle()
    val modes = ThemeManager.DarkModeSettings.entries

    WtaSegmentedRow(
        options = modes.map { it.getDisplayName() },
        selectedIndex = modes.indexOf(darkMode).coerceAtLeast(0),
        onSelect = { index -> scope.launch { themeManager.setDarkMode(modes[index]) } },
        modifier = modifier
    )
}

@Composable
private fun AccentSwatch(
    accent: AppAccent,
    selected: Boolean,
    onClick: () -> Unit
) {
    val ringColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = ringColor,
                shape = CircleShape
            )
            .padding(5.dp)
            .clip(CircleShape)
            .background(accent.swatchPrimary)
            .semantics { contentDescription = accent.getDisplayName() }
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = if (accent.swatchPrimary.luminance() > 0.5f) Color.Black else Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SupportRow(
    title: String,
    subtitle: String?,
    icon: ImageVector,
    onClick: () -> Unit
) {
    WtaSettingRow(
        title = title,
        subtitle = subtitle,
        icon = icon,
        onClick = onClick
    )
}

@Composable
fun AppModifierAboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val packageInfo = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0) }.getOrNull()
    }
    val version = packageInfo?.versionName.orEmpty()
    val icon = remember { context.applicationInfo.loadIcon(context.packageManager) }

    WtaScreen(
        title = Strings.appModifierAboutApp,
        onBack = onBack
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = WtaSpacing.RowHorizontal, vertical = WtaSpacing.SectionGap),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                bitmap = remember(icon) { icon.toBitmap(176).asImageBitmap() },
                contentDescription = null,
                modifier = Modifier.size(88.dp)
            )
            Spacer(Modifier.height(WtaSpacing.ContentGap))
            Text(
                text = Strings.appIconModifier,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(WtaSpacing.Small))
            Text(
                text = Strings.appModifierAboutDescription,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(WtaSpacing.SectionGap))
            WtaSettingCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    WtaSettingRow(
                        title = Strings.appModifierAboutVersion,
                        icon = Icons.Outlined.Info,
                        trailing = {
                            Text(
                                text = version,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )
                    WtaSettingRow(
                        title = Strings.appModifierAboutPackage,
                        icon = Icons.Outlined.Info,
                        trailing = {
                            Text(
                                text = context.packageName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )
                }
            }
            Spacer(Modifier.height(WtaSpacing.SectionGap))
        }
    }
}

private fun Drawable.toBitmap(size: Int): Bitmap {
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    setBounds(0, 0, size, size)
    draw(canvas)
    return bitmap
}
