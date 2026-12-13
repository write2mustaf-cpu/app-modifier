package com.webtoapp.ui.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun WtaButton(
    onClick: () -> Unit,
    text: String,
    modifier: Modifier = Modifier,
    variant: WtaButtonVariant = WtaButtonVariant.Primary,
    size: WtaButtonSize = WtaButtonSize.Medium,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    contentPadding: PaddingValues? = null,
    shape: Shape? = null
) {
    WtaButton(
        onClick = onClick,
        modifier = modifier.wtaSettingAnchor(text),
        variant = variant,
        size = size,
        enabled = enabled,
        contentPadding = contentPadding,
        shape = shape
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(WtaSize.IconSmall))
            Spacer(modifier = Modifier.width(WtaSpacing.Small))
        }
        Text(text = text)
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(WtaSpacing.Small))
            Icon(trailingIcon, contentDescription = null, modifier = Modifier.size(WtaSize.IconSmall))
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WtaButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: WtaButtonVariant = WtaButtonVariant.Primary,
    size: WtaButtonSize = WtaButtonSize.Medium,
    enabled: Boolean = true,
    contentPadding: PaddingValues? = null,
    shape: Shape? = null,
    colors: ButtonColors? = null,
    content: @Composable RowScope.() -> Unit
) {
    val hapticClick = rememberHapticClick(onClick)
    val heightMin = when (size) {
        WtaButtonSize.Small -> WtaSize.ButtonHeightSmall
        WtaButtonSize.Medium -> WtaSize.ButtonHeightMedium
        WtaButtonSize.Large -> WtaSize.ButtonHeightLarge
    }
    val padding = contentPadding ?: when (size) {
        WtaButtonSize.Small -> PaddingValues(horizontal = 16.dp, vertical = 6.dp)
        WtaButtonSize.Medium -> PaddingValues(horizontal = 24.dp, vertical = 10.dp)
        WtaButtonSize.Large -> PaddingValues(horizontal = 24.dp, vertical = 14.dp)
    }
    val btnModifier = modifier.heightIn(min = heightMin)
    val scheme = MaterialTheme.colorScheme
    val buttonShapes = if (shape != null) ButtonShapes(shape, shape) else ButtonDefaults.shapes()
    val labelStyle = when (size) {
        WtaButtonSize.Small -> MaterialTheme.typography.labelMedium
        WtaButtonSize.Medium -> MaterialTheme.typography.labelLarge
        WtaButtonSize.Large -> MaterialTheme.typography.titleSmall
    }
    val styledContent: @Composable RowScope.() -> Unit = {
        ProvideTextStyle(labelStyle) { content() }
    }
    val resolvedColors: ButtonColors = colors ?: when (variant) {
        WtaButtonVariant.Primary -> ButtonDefaults.buttonColors()
        WtaButtonVariant.Tonal -> ButtonDefaults.filledTonalButtonColors()
        WtaButtonVariant.Outlined -> ButtonDefaults.outlinedButtonColors()
        WtaButtonVariant.Text -> ButtonDefaults.textButtonColors()
        WtaButtonVariant.Destructive -> ButtonDefaults.buttonColors(
            containerColor = scheme.error,
            contentColor = scheme.onError,
            disabledContainerColor = scheme.onSurface.copy(alpha = 0.12f),
            disabledContentColor = scheme.onSurface.copy(alpha = WtaAlpha.Disabled)
        )
    }

    when (variant) {
        WtaButtonVariant.Primary -> Button(
            onClick = hapticClick,
            shapes = buttonShapes,
            modifier = btnModifier,
            enabled = enabled,
            colors = resolvedColors,
            contentPadding = padding,
            content = styledContent
        )
        WtaButtonVariant.Tonal -> FilledTonalButton(
            onClick = hapticClick,
            shapes = buttonShapes,
            modifier = btnModifier,
            enabled = enabled,
            colors = resolvedColors,
            contentPadding = padding,
            content = styledContent
        )
        WtaButtonVariant.Outlined -> OutlinedButton(
            onClick = hapticClick,
            shapes = buttonShapes,
            modifier = btnModifier,
            enabled = enabled,
            colors = resolvedColors,
            contentPadding = padding,
            content = styledContent
        )
        WtaButtonVariant.Text -> TextButton(
            onClick = hapticClick,
            shapes = buttonShapes,
            modifier = btnModifier,
            enabled = enabled,
            colors = resolvedColors,
            contentPadding = padding,
            content = styledContent
        )
        WtaButtonVariant.Destructive -> Button(
            onClick = hapticClick,
            shapes = buttonShapes,
            modifier = btnModifier,
            enabled = enabled,
            contentPadding = padding,
            colors = resolvedColors,
            content = styledContent
        )
    }
}

@Composable
fun WtaDialogActions(
    onDismiss: () -> Unit,
    dismissText: String,
    onConfirm: () -> Unit,
    confirmText: String,
    modifier: Modifier = Modifier,
    confirmEnabled: Boolean = true,
    destructive: Boolean = false
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Small, Alignment.End),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WtaButton(
            onClick = onDismiss,
            text = dismissText,
            variant = WtaButtonVariant.Text,
            size = WtaButtonSize.Small
        )
        WtaButton(
            onClick = onConfirm,
            text = confirmText,
            variant = if (destructive) WtaButtonVariant.Destructive else WtaButtonVariant.Primary,
            size = WtaButtonSize.Small,
            enabled = confirmEnabled
        )
    }
}

@Composable
fun WtaInlineAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    WtaButton(
        onClick = onClick,
        text = text,
        modifier = modifier,
        variant = WtaButtonVariant.Text,
        size = WtaButtonSize.Small,
        enabled = enabled
    )
}

@Composable
fun WtaIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tonal: Boolean = false,
    colors: IconButtonColors = if (tonal) IconButtonDefaults.filledTonalIconButtonColors()
    else IconButtonDefaults.iconButtonColors()
) {
    val hapticClick = rememberHapticClick(onClick)
    IconButton(
        onClick = hapticClick,
        modifier = modifier,
        enabled = enabled,
        colors = colors
    ) {
        Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(WtaSize.Icon))
    }
}
