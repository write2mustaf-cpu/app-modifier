package com.webtoapp.ui.screens

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import com.webtoapp.ui.animation.CardExpandTransition
import com.webtoapp.ui.animation.CardCollapseTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import com.webtoapp.R
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.webtoapp.core.i18n.Strings
import com.webtoapp.core.i18n.StringsF
import com.webtoapp.ui.theme.ifDescriptionsShown
import com.webtoapp.data.model.*
import com.webtoapp.ui.components.*
import com.webtoapp.ui.design.WtaTextField
import com.webtoapp.ui.design.WtaButton
import com.webtoapp.ui.design.WtaButtonSize
import com.webtoapp.ui.design.WtaButtonVariant
import com.webtoapp.ui.design.WtaIconButton
import com.webtoapp.ui.design.*

fun checkMediaExists(context: android.content.Context, uri: android.net.Uri?, savedPath: String?): Boolean {

    if (!savedPath.isNullOrEmpty()) {
        return java.io.File(savedPath).exists()
    }

    if (uri != null) {
        return try {
            context.contentResolver.openInputStream(uri)?.close()
            true
        } catch (e: Exception) {
            false
        }
    }
    return false
}

@Composable
fun SplashScreenCard(
    enabled: Boolean,
    splashConfig: SplashConfig,
    splashMediaUri: Uri?,
    savedSplashPath: String?,
    onEnabledChange: (Boolean) -> Unit,
    onSelectImage: () -> Unit,
    onSelectVideo: () -> Unit,
    onDurationChange: (Int) -> Unit,
    onClickToSkipChange: (Boolean) -> Unit,
    onShowCountdownChange: (Boolean) -> Unit,
    onOrientationChange: (SplashOrientation) -> Unit,
    onFillScreenChange: (Boolean) -> Unit,
    onEnableAudioChange: (Boolean) -> Unit,
    onVideoTrimChange: (startMs: Long, endMs: Long, totalDurationMs: Long) -> Unit,
    onClearMedia: () -> Unit,
    onBackgroundColorChange: (String?) -> Unit,
    onGradientEndColorChange: (String?) -> Unit,
    onCaptionChange: (String) -> Unit,
    onSkipTextChange: (String) -> Unit,
    onSelectLogo: () -> Unit,
    onClearLogo: () -> Unit,
    onLogoSizeChange: (Int) -> Unit,
    onLogoPositionChange: (SplashLogoPosition) -> Unit
) {
    val context = LocalContext.current

    val mediaExists = remember(splashMediaUri, savedSplashPath) {
        checkMediaExists(context, splashMediaUri, savedSplashPath)
    }

    LaunchedEffect(mediaExists, splashMediaUri) {
        if (!mediaExists && splashMediaUri != null) {
            onClearMedia()
        }
    }

    WtaSettingCard {
        Column {

            WtaToggleRow(
                icon = Icons.Outlined.Wallpaper,
                title = Strings.splashScreen,
                subtitle = null,
                checked = enabled,
                onCheckedChange = onEnabledChange
            )

            AnimatedVisibility(
                visible = wtaSettingChildrenVisible(Strings.splashScreen, enabled),
                enter = CardExpandTransition,
                exit = CardCollapseTransition
            ) {
              Column(
                  modifier = Modifier.padding(horizontal = WtaSpacing.RowHorizontal),
                  verticalArrangement = Arrangement.spacedBy(12.dp)
              ) {
                Spacer(Modifier.height(WtaSpacing.ContentGap))
                if (splashMediaUri != null && mediaExists) {
                    if (splashConfig.type == SplashType.VIDEO) {

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    Strings.videoCrop,
                                    style = MaterialTheme.typography.labelMedium
                                )
                                WtaButton(onClick = onClearMedia, variant = WtaButtonVariant.Text, size = WtaButtonSize.Small) {
                                    Icon(Icons.Default.Close, null, Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(Strings.remove)
                                }
                            }

                            VideoTrimmer(
                                videoPath = savedSplashPath ?: splashMediaUri.toString(),
                                startMs = splashConfig.videoStartMs,
                                endMs = splashConfig.videoEndMs,
                                videoDurationMs = splashConfig.videoDurationMs,
                                onTrimChange = onVideoTrimChange
                            )
                        }
                    } else {

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .border(
                                    width = 2.dp,
                                    color = MaterialTheme.colorScheme.outline,
                                    shape = MaterialTheme.shapes.medium
                                ),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(splashMediaUri)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = Strings.splashPreview,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )

                                WtaIconButton(onClick = onClearMedia,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp), icon = Icons.Default.Close, contentDescription = Strings.remove, colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.error))
                            }
                        }
                    }
                } else {

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .border(
                                width = 2.dp,
                                color = MaterialTheme.colorScheme.outline,
                                shape = MaterialTheme.shapes.medium
                            ),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Outlined.AddPhotoAlternate,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = Strings.clickToSelectImageOrVideo,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Small)
                ) {
                    WtaButton(
                        onClick = onSelectImage,
                        variant = WtaButtonVariant.Outlined,
                        modifier = Modifier.weight(weight = 1f, fill = true)
                    ) {
                        Icon(Icons.Outlined.Image, null, modifier = Modifier.size(WtaSize.IconSmall))
                        Spacer(modifier = Modifier.width(WtaSpacing.Tiny))
                        Text(Strings.selectImage, modifier = Modifier.wtaSettingAnchor(Strings.selectImage))
                    }
                    WtaButton(
                        onClick = onSelectVideo,
                        variant = WtaButtonVariant.Outlined,
                        modifier = Modifier.weight(weight = 1f, fill = true)
                    ) {
                        Icon(Icons.Outlined.VideoFile, null, modifier = Modifier.size(WtaSize.IconSmall))
                        Spacer(modifier = Modifier.width(WtaSpacing.Tiny))
                        Text(Strings.selectVideo, modifier = Modifier.wtaSettingAnchor(Strings.selectVideo))
                    }
                }

                AnimatedVisibility(
                    visible = splashMediaUri != null && mediaExists,
                    enter = CardExpandTransition,
                    exit = CardCollapseTransition
                ) {
                    Column {
                        AnimatedVisibility(
                            visible = splashConfig.type == SplashType.IMAGE,
                            enter = CardExpandTransition,
                            exit = CardCollapseTransition
                        ) {
                            Column {
                                WtaSliderRow(
                                    title = Strings.displayDuration,
                                    subtitle = Strings.displayDurationSeconds.replace("%d", splashConfig.duration.toString()),
                                    value = splashConfig.duration.toFloat(),
                                    onValueChange = { onDurationChange(it.toInt()) },
                                    valueLabel = "${splashConfig.duration}s",
                                    valueRange = 1f..5f
                                )
                            }
                        }

                        WtaToggleRow(
                            title = Strings.allowSkip,
                            subtitle = Strings.allowSkipHint.ifDescriptionsShown(),
                            icon = Icons.Outlined.TouchApp,
                            checked = splashConfig.clickToSkip,
                            onCheckedChange = onClickToSkipChange
                        )

                        WtaToggleRow(
                            title = Strings.splashShowCountdownLabel,
                            subtitle = Strings.splashShowCountdownHint.ifDescriptionsShown(),
                            icon = Icons.Outlined.Timer,
                            checked = splashConfig.showCountdown,
                            onCheckedChange = onShowCountdownChange
                        )

                        WtaToggleRow(
                            title = Strings.landscapeDisplay,
                            subtitle = Strings.landscapeDisplayHint.ifDescriptionsShown(),
                            icon = Icons.Outlined.ScreenRotation,
                            checked = splashConfig.orientation == SplashOrientation.LANDSCAPE,
                            onCheckedChange = { isLandscape ->
                                onOrientationChange(
                                    if (isLandscape) SplashOrientation.LANDSCAPE
                                    else SplashOrientation.PORTRAIT
                                )
                            }
                        )

                        WtaToggleRow(
                            title = Strings.fillScreen,
                            subtitle = Strings.fillScreenHint.ifDescriptionsShown(),
                            icon = Icons.Outlined.AspectRatio,
                            checked = splashConfig.fillScreen,
                            onCheckedChange = onFillScreenChange
                        )

                        SplashStyleSection(
                            config = splashConfig,
                            onBackgroundColorChange = onBackgroundColorChange,
                            onGradientEndColorChange = onGradientEndColorChange,
                            onCaptionChange = onCaptionChange,
                            onSkipTextChange = onSkipTextChange,
                            onSelectLogo = onSelectLogo,
                            onClearLogo = onClearLogo,
                            onLogoSizeChange = onLogoSizeChange,
                            onLogoPositionChange = onLogoPositionChange
                        )

                        AnimatedVisibility(
                            visible = splashConfig.type == SplashType.VIDEO,
                            enter = CardExpandTransition,
                            exit = CardCollapseTransition
                        ) {
                            Column {
                                WtaToggleRow(
                                    title = Strings.enableAudio,
                                    subtitle = Strings.enableAudioHint.ifDescriptionsShown(),
                                    icon = Icons.AutoMirrored.Outlined.VolumeUp,
                                    checked = splashConfig.enableAudio,
                                    onCheckedChange = onEnableAudioChange
                                )
                            }
                        }
                    }
                }
              }
            }
        }
    }
}

@Composable
private fun SplashStyleSection(
    config: SplashConfig,
    onBackgroundColorChange: (String?) -> Unit,
    onGradientEndColorChange: (String?) -> Unit,
    onCaptionChange: (String) -> Unit,
    onSkipTextChange: (String) -> Unit,
    onSelectLogo: () -> Unit,
    onClearLogo: () -> Unit,
    onLogoSizeChange: (Int) -> Unit,
    onLogoPositionChange: (SplashLogoPosition) -> Unit
) {
    var pickingStart by remember { mutableStateOf(false) }
    var pickingEnd by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(WtaSpacing.Small)) {
        Text(
            StringsF.splashLogoTitle,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val logoPath = config.logoPath
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (!logoPath.isNullOrBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(java.io.File(logoPath))
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().padding(4.dp)
                    )
                } else {
                    Icon(
                        Icons.Outlined.Image,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                WtaButton(onClick = onSelectLogo, variant = WtaButtonVariant.Text, size = WtaButtonSize.Small) {
                    Text(if (logoPath.isNullOrBlank()) StringsF.splashLogoPick else StringsF.splashLogoReplace)
                }
                if (!logoPath.isNullOrBlank()) {
                    WtaButton(onClick = onClearLogo, variant = WtaButtonVariant.Text, size = WtaButtonSize.Small) {
                        Text(StringsF.splashLogoRemove)
                    }
                }
            }
        }

        if (!config.logoPath.isNullOrBlank()) {
            Text(
                StringsF.splashLogoPositionTitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            WtaSegmentedRow(
                options = listOf(
                    StringsF.splashLogoPositionTop,
                    StringsF.splashLogoPositionCenter,
                    StringsF.splashLogoPositionBottom
                ),
                selectedIndex = when (config.logoPosition) {
                    SplashLogoPosition.TOP -> 0
                    SplashLogoPosition.CENTER -> 1
                    SplashLogoPosition.BOTTOM -> 2
                },
                onSelect = { index ->
                    onLogoPositionChange(
                        when (index) {
                            0 -> SplashLogoPosition.TOP
                            2 -> SplashLogoPosition.BOTTOM
                            else -> SplashLogoPosition.CENTER
                        }
                    )
                }
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    StringsF.splashLogoSize,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "${config.logoSizePercent}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(
                value = config.logoSizePercent.toFloat(),
                onValueChange = { onLogoSizeChange(it.toInt()) },
                valueRange = 10f..90f,
                steps = 15
            )
        }

        Text(
            StringsF.splashStyleTitle,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Row(horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Small)) {
            SplashColorSwatch(
                label = StringsF.splashBackgroundColor,
                color = config.backgroundColor,
                modifier = Modifier.weight(1f),
                onClick = { pickingStart = true }
            )
            SplashColorSwatch(
                label = StringsF.splashGradientEnd,
                color = config.gradientEndColor,
                modifier = Modifier.weight(1f),
                onClick = { pickingEnd = true }
            )
        }

        if (config.backgroundColor != null || config.gradientEndColor != null) {
            WtaButton(onClick = {
                onBackgroundColorChange(null)
                onGradientEndColorChange(null)
            }, variant = WtaButtonVariant.Text, size = WtaButtonSize.Small) {
                Text(StringsF.splashColorReset)
            }
        }

        WtaTextField(
            value = config.captionText,
            onValueChange = onCaptionChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(StringsF.splashCaptionLabel) },
            placeholder = { Text(StringsF.splashCaptionHint) },
            singleLine = true
        )

        if (config.clickToSkip) {
            WtaTextField(
                value = config.skipText,
                onValueChange = onSkipTextChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(StringsF.splashSkipLabel) },
                placeholder = { Text(StringsF.splashSkipHint) },
                singleLine = true
            )
        }
    }

    if (pickingStart) {
        ColorPickerDialog(
            currentColor = config.backgroundColor,
            onColorSelected = {
                pickingStart = false
                onBackgroundColorChange(it)
            },
            onDismiss = { pickingStart = false }
        )
    }

    if (pickingEnd) {
        ColorPickerDialog(
            currentColor = config.gradientEndColor,
            onColorSelected = {
                pickingEnd = false
                onGradientEndColorChange(it)
            },
            onDismiss = { pickingEnd = false }
        )
    }
}

@Composable
private fun SplashColorSwatch(
    label: String,
    color: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val parsed = remember(color) {
        try {
            if (color.isNullOrBlank()) null else android.graphics.Color.parseColor(color)
        } catch (e: Exception) {
            null
        }
    }
    Row(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
                MaterialTheme.shapes.small
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(MaterialTheme.shapes.extraSmall)
                .background(
                    if (parsed != null) Color(parsed) else MaterialTheme.colorScheme.surfaceVariant
                )
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.extraSmall)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
