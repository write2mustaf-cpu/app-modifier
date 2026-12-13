package com.webtoapp.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import com.webtoapp.ui.design.WtaButton
import com.webtoapp.ui.design.WtaButtonSize
import com.webtoapp.ui.design.WtaButtonVariant

@Composable
fun PremiumButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape? = null,
    contentPadding: PaddingValues? = null,
    content: @Composable RowScope.() -> Unit
) {
    WtaButton(
        onClick = onClick,
        modifier = modifier,
        variant = WtaButtonVariant.Primary,
        size = WtaButtonSize.Medium,
        enabled = enabled,
        contentPadding = contentPadding,
        shape = shape,
        content = content
    )
}

@Composable
fun PremiumOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape? = null,
    contentPadding: PaddingValues? = null,
    content: @Composable RowScope.() -> Unit
) {
    WtaButton(
        onClick = onClick,
        modifier = modifier,
        variant = WtaButtonVariant.Outlined,
        size = WtaButtonSize.Medium,
        enabled = enabled,
        contentPadding = contentPadding,
        shape = shape,
        content = content
    )
}
