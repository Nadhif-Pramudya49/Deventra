package com.deventra.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens

@Composable
fun SettingsGroupCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val spacing = DeventraThemeTokens.spacing
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.spaceSm)
    ) {
        Text(
            text = title,
            style = DeventraThemeTokens.typography.labelMd,
            color = DeventraColors.OnSurfaceVariant,
            modifier = Modifier.padding(horizontal = spacing.spaceXs)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(DeventraShapes.Card)
                .background(DeventraColors.SurfaceContainerLowest)
                .border(
                    width = DeventraThemeTokens.dimensions.borderWidth,
                    color = DeventraColors.OutlineVariant,
                    shape = DeventraShapes.Card
                ),
            content = content
        )
    }
}

@Composable
fun SettingsMenuRow(
    icon: ImageVector,
    title: String,
    /** `null` menjadikan baris informasi saja: tidak bisa diketuk dan tanpa chevron. */
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailingBadge: (@Composable () -> Unit)? = null,
    showDivider: Boolean = true
) {
    val spacing = DeventraThemeTokens.spacing
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(horizontal = spacing.spaceMd, vertical = spacing.spaceMd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = DeventraColors.Primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = DeventraThemeTokens.typography.bodyLg,
                        color = DeventraColors.OnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = DeventraThemeTokens.typography.caption,
                            color = DeventraColors.OnSurfaceVariant
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (trailingBadge != null) {
                    trailingBadge()
                }
                if (onClick != null) {
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = DeventraColors.OnSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        if (showDivider) {
            HorizontalDivider(
                thickness = DeventraThemeTokens.dimensions.borderWidth,
                color = DeventraColors.OutlineVariant
            )
        }
    }
}

@Composable
fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true
) {
    val spacing = DeventraThemeTokens.spacing
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!checked) }
                .padding(horizontal = spacing.spaceMd, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = DeventraColors.Primary,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = DeventraThemeTokens.typography.labelLg,
                        color = DeventraColors.OnSurface
                    )
                    Text(
                        text = subtitle,
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant
                    )
                }
            }

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = DeventraColors.OnPrimary,
                    checkedTrackColor = DeventraColors.DeepNavy,
                    uncheckedThumbColor = DeventraColors.Outline,
                    uncheckedTrackColor = DeventraColors.SurfaceContainerLow,
                    uncheckedBorderColor = DeventraColors.OutlineVariant
                )
            )
        }
        if (showDivider) {
            HorizontalDivider(
                thickness = DeventraThemeTokens.dimensions.borderWidth,
                color = DeventraColors.OutlineVariant
            )
        }
    }
}

@Composable
fun DeventraMultilineTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    minLines: Int = 3,
    errorMessage: String? = null
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColor = when {
        !errorMessage.isNullOrBlank() -> DeventraColors.Error
        isFocused -> DeventraColors.DeepNavy
        else -> DeventraColors.OutlineVariant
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(DeventraShapes.Control)
                .background(DeventraColors.SurfaceContainerLowest)
                .border(
                    width = DeventraThemeTokens.dimensions.borderWidth,
                    color = borderColor,
                    shape = DeventraShapes.Control
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = DeventraColors.OnSurfaceVariant
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                minLines = minLines,
                textStyle = DeventraThemeTokens.typography.bodyMd.copy(
                    color = DeventraColors.OnSurface
                ),
                cursorBrush = SolidColor(DeventraColors.DeepNavy),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { isFocused = it.isFocused }
            )
        }
        if (!errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.Error
            )
        }
    }
}
