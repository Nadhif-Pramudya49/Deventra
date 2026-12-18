package com.deventra.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens

/**
 * Kolom pilihan berbentuk sama dengan [DeventraTextField] (label, ikon, galat), dengan menu dropdown.
 * Saat [enabled] false (mis. prodi sebelum fakultas dipilih) kolom tampil redup dan [disabledHint]
 * muncul di bawahnya.
 */
@Composable
fun DeventraSelectField(
    value: String,
    options: List<String>,
    onSelected: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    errorMessage: String? = null,
    enabled: Boolean = true,
    disabledHint: String? = null,
    containerColor: Color = DeventraColors.SurfaceContainerLowest,
    disabledContainerColor: Color = DeventraColors.Background,
    unfocusedBorderColor: Color = DeventraColors.OutlineVariant,
    leadingIconTint: Color = DeventraColors.OnSurfaceVariant,
    leadingIconSize: Dp = 20.dp,
    dropdownIcon: ImageVector = Icons.Rounded.KeyboardArrowDown,
    dropdownIconTint: Color = DeventraColors.OnSurfaceVariant,
    dropdownIconSize: Dp = 20.dp
) {
    var expanded by remember { mutableStateOf(false) }
    val borderColor = when {
        !errorMessage.isNullOrBlank() -> DeventraColors.Error
        expanded -> DeventraColors.NavyDeep
        else -> unfocusedBorderColor
    }
    val contentColor = if (enabled) DeventraColors.OnSurface else DeventraColors.OnSurfaceVariant

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(DeventraThemeTokens.spacing.spaceXs)
    ) {
        Text(
            text = label,
            style = DeventraThemeTokens.typography.labelMd,
            color = DeventraColors.OnSurface
        )

        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = DeventraThemeTokens.dimensions.inputHeight)
                    .clip(DeventraShapes.Control)
                    .background(
                        if (enabled) containerColor else disabledContainerColor
                    )
                    .border(
                        width = DeventraThemeTokens.dimensions.borderWidth,
                        color = borderColor,
                        shape = DeventraShapes.Control
                    )
                    .clickable(enabled = enabled, role = Role.DropdownList) { expanded = true }
                    .semantics {
                        contentDescription = if (value.isBlank()) label else "$label: $value"
                        if (!errorMessage.isNullOrBlank()) error(errorMessage)
                    }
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
                Text(
                    text = value.ifBlank { placeholder },
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = if (value.isBlank()) DeventraColors.OnSurfaceVariant else contentColor,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = dropdownIcon,
                    contentDescription = null,
                    tint = dropdownIconTint,
                    modifier = Modifier.size(dropdownIconSize)
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(DeventraColors.SurfaceContainerLowest)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option,
                                style = DeventraThemeTokens.typography.bodyMd,
                                color = if (option == value) DeventraColors.DeepNavy else DeventraColors.OnSurface,
                                fontWeight = if (option == value) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            expanded = false
                            onSelected(option)
                        }
                    )
                }
            }
        }

        when {
            !errorMessage.isNullOrBlank() -> Text(
                text = errorMessage,
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.Error,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            !enabled && !disabledHint.isNullOrBlank() -> Text(
                text = disabledHint,
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )
        }
    }
}
