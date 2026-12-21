package com.deventra.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens

/**
 * Input teks formulir reusable sesuai Design System Deventra (tinggi 48dp, radius 10dp, border 1dp).
 */
@Composable
fun DeventraTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    leadingIcon: ImageVector? = null,
    isPassword: Boolean = false,
    errorMessage: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: () -> Unit = {},
    helperText: String? = null,
    isValid: Boolean = false,
    onFocusLost: () -> Unit = {},
    containerColor: Color = DeventraColors.SurfaceContainerLowest,
    unfocusedBorderColor: Color = DeventraColors.OutlineVariant,
    leadingIconTint: Color = DeventraColors.OnSurfaceVariant,
    leadingIconSize: Dp = 20.dp,
    trailingIconTint: Color = DeventraColors.OnSurfaceVariant,
    trailingIconSize: Dp = 20.dp,
    passwordVisibleIcon: ImageVector = Icons.Rounded.VisibilityOff,
    passwordHiddenIcon: ImageVector = Icons.Rounded.Visibility
) {
    var isFocused by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    val borderColor = when {
        !errorMessage.isNullOrBlank() -> DeventraColors.Error
        isFocused -> DeventraColors.NavyDeep
        else -> unfocusedBorderColor
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(DeventraThemeTokens.spacing.spaceXs)
    ) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = DeventraThemeTokens.typography.labelMd,
                color = DeventraColors.OnSurface
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = DeventraThemeTokens.dimensions.inputHeight)
                .clip(DeventraShapes.Control)
                .background(containerColor)
                .border(
                    width = DeventraThemeTokens.dimensions.borderWidth,
                    color = borderColor,
                    shape = DeventraShapes.Control
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = leadingIconTint,
                    modifier = Modifier.size(leadingIconSize)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = DeventraThemeTokens.typography.bodyMd,
                        color = DeventraColors.OnSurfaceVariant,
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = DeventraThemeTokens.typography.bodyMd.copy(
                        color = DeventraColors.OnSurface
                    ),
                    cursorBrush = SolidColor(DeventraColors.NavyDeep),
                    visualTransformation = if (isPassword && !passwordVisible) {
                        PasswordVisualTransformation()
                    } else {
                        VisualTransformation.None
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = keyboardType,
                        imeAction = imeAction
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            focusManager.moveFocus(FocusDirection.Down)
                            onImeAction()
                        },
                        onDone = {
                            focusManager.clearFocus()
                            onImeAction()
                        },
                        onSearch = {
                            focusManager.clearFocus()
                            onImeAction()
                        },
                        onGo = { onImeAction() },
                        onSend = { onImeAction() }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics {
                            val semanticLabel = label?.takeIf { it.isNotBlank() } ?: placeholder
                            contentDescription = semanticLabel
                            if (!errorMessage.isNullOrBlank()) {
                                error(errorMessage)
                            }
                        }
                        .onFocusChanged { state ->
                            if (isFocused && !state.isFocused) onFocusLost()
                            isFocused = state.isFocused
                        }
                )
            }

            if (isValid && errorMessage.isNullOrBlank() && !isPassword) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Format sudah benar",
                    tint = DeventraColors.Success,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (isPassword) {
                IconButton(
                    onClick = { passwordVisible = !passwordVisible },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (passwordVisible) {
                            passwordVisibleIcon
                        } else {
                            passwordHiddenIcon
                        },
                        contentDescription = if (passwordVisible) "Sembunyikan sandi" else "Tampilkan sandi",
                        tint = trailingIconTint,
                        modifier = Modifier.size(trailingIconSize)
                    )
                }
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.Error,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        } else if (!helperText.isNullOrBlank()) {
            Text(
                text = helperText,
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )
        }
    }
}

/**
 * Kolom pencarian standar Deventra (tinggi minimal 48dp, radius 12dp, border 1dp).
 */
@Composable
fun DeventraSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onSearchAction: () -> Unit = {},
    focusRequester: FocusRequester? = null
) {
    var isFocused by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val borderColor = if (isFocused) DeventraColors.NavyDeep else DeventraColors.OutlineVariant

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = DeventraThemeTokens.dimensions.inputHeight)
            .clip(DeventraShapes.Card)
            .background(DeventraColors.SurfaceContainerLowest)
            .border(
                width = DeventraThemeTokens.dimensions.borderWidth,
                color = borderColor,
                shape = DeventraShapes.Card
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = DeventraColors.OnSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = DeventraColors.OnSurfaceVariant,
                    maxLines = 1
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = DeventraThemeTokens.typography.bodyMd.copy(
                    color = DeventraColors.OnSurface
                ),
                cursorBrush = SolidColor(DeventraColors.NavyDeep),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        focusManager.clearFocus()
                        onSearchAction()
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (focusRequester != null) {
                            Modifier.focusRequester(focusRequester)
                        } else {
                            Modifier
                        }
                    )
                    .semantics { contentDescription = placeholder }
                    .onFocusChanged { isFocused = it.isFocused }
            )
        }
        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Hapus pencarian",
                    tint = DeventraColors.OnSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
