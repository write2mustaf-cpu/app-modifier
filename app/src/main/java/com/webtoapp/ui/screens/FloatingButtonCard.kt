package com.webtoapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdsClick
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.webtoapp.core.i18n.Strings
import com.webtoapp.ui.components.NumericField
import com.webtoapp.ui.animation.CardCollapseTransition
import com.webtoapp.ui.animation.CardExpandTransition
import com.webtoapp.ui.design.WtaSettingCard
import com.webtoapp.ui.design.WtaSpacing
import com.webtoapp.ui.design.WtaToggleRow
import com.webtoapp.ui.theme.LocalShowDescriptions

@Composable
fun FloatingButtonCard(
    enabled: Boolean,
    sizeDp: Int,
    opacity: Int,
    onEnabledChange: (Boolean) -> Unit,
    onSizeChange: (Int) -> Unit,
    onOpacityChange: (Int) -> Unit
) {
    WtaSettingCard {
        WtaToggleRow(
            icon = Icons.Outlined.AdsClick,
            title = Strings.appModifierFloating,
            checked = enabled,
            onCheckedChange = onEnabledChange
        )

        AnimatedVisibility(
            visible = enabled,
            enter = CardExpandTransition,
            exit = CardCollapseTransition
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = WtaSpacing.RowHorizontal,
                    vertical = WtaSpacing.ContentGap
                )
            ) {
                if (LocalShowDescriptions.current) {
                    Text(
                        text = Strings.appModifierFloatingHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                NumericField(
                    label = Strings.appModifierFloatingSize,
                    value = sizeDp,
                    enabled = enabled,
                    onChange = { onSizeChange(it.coerceIn(36, 96)) }
                )
                NumericField(
                    label = Strings.appModifierFloatingOpacity,
                    value = opacity,
                    enabled = enabled,
                    onChange = { onOpacityChange(it.coerceIn(20, 100)) }
                )
            }
        }
    }
}
