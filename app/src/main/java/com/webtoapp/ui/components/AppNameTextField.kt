package com.webtoapp.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import com.webtoapp.core.i18n.RandomAppNameGenerator
import com.webtoapp.core.i18n.Strings
import com.webtoapp.ui.design.WtaTextField
import com.webtoapp.ui.design.WtaIconButton

/**
 * App-name input styled as an outlined field so it matches the website-URL field
 * on the same screen (floating label on the stroke, same corner radius).
 */
@Composable
fun AppNameTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    imeAction: ImeAction = ImeAction.Next
) {
    WtaTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(Strings.labelAppName) },
        placeholder = { Text(placeholder ?: Strings.inputAppName) },
        leadingIcon = { Icon(Icons.Outlined.Badge, null) },
        trailingIcon = {
            WtaIconButton(onClick = { onValueChange(RandomAppNameGenerator.generate()) }, icon = Icons.Outlined.Casino, contentDescription = Strings.randomNameTooltip, colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant))
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = imeAction)
    )
}

@Composable
fun AppNameTextFieldSimple(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null
) {
    WtaTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(Strings.labelAppName) },
        placeholder = { Text(placeholder ?: Strings.inputAppName) },
        leadingIcon = { Icon(Icons.Outlined.Badge, null) },
        trailingIcon = {
            WtaIconButton(onClick = { onValueChange(RandomAppNameGenerator.generate()) }, icon = Icons.Outlined.Casino, contentDescription = Strings.randomNameTooltip, colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant))
        },
        singleLine = true
    )
}
