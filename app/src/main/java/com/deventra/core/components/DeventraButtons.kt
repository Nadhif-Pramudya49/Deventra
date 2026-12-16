package com.deventra.core.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens

@Composable
fun DeventraPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .height(DeventraThemeTokens.dimensions.buttonHeight),
        shape = DeventraShapes.Card,
        colors = ButtonDefaults.buttonColors(
            containerColor = DeventraColors.NavyDeep,
            contentColor = DeventraColors.OnPrimary,
            disabledContainerColor = DeventraColors.SurfaceContainerHigh,
            disabledContentColor = DeventraColors.OnSurfaceVariant
        ),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = DeventraColors.OnSurfaceVariant,
                strokeWidth = 2.dp,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        } else if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = DeventraThemeTokens.typography.labelLg
        )
    }
}

/**
 * Tombol aksi aksen Muted Gold untuk permukaan Deep Navy dan CTA unggulan.
 */
@Composable
fun DeventraGoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .height(DeventraThemeTokens.dimensions.buttonHeight),
        shape = DeventraShapes.Card,
        colors = ButtonDefaults.buttonColors(
            containerColor = DeventraColors.GoldMuted,
            contentColor = DeventraColors.NavyDeep,
            disabledContainerColor = DeventraColors.SurfaceContainerHigh,
            disabledContentColor = DeventraColors.OnSurfaceVariant
        ),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = DeventraColors.NavyDeep,
                strokeWidth = 2.dp,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        } else if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = DeventraThemeTokens.typography.labelLg.copy(fontWeight = FontWeight.Bold)
        )
        if (!isLoading && trailingIcon != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun DeventraSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(DeventraThemeTokens.dimensions.buttonHeight),
        shape = DeventraShapes.Control,
        border = BorderStroke(DeventraThemeTokens.dimensions.borderWidth, DeventraColors.OutlineVariant),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = DeventraColors.SurfaceContainerLowest,
            contentColor = DeventraColors.NavyDeep
        ),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = DeventraThemeTokens.typography.labelLg
        )
    }
}

@Composable
fun DeventraDangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(DeventraThemeTokens.dimensions.buttonHeight),
        shape = DeventraShapes.Card,
        colors = ButtonDefaults.buttonColors(
            containerColor = DeventraColors.Error,
            contentColor = DeventraColors.OnError,
            disabledContainerColor = DeventraColors.SurfaceContainerHigh,
            disabledContentColor = DeventraColors.OnSurfaceVariant
        ),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = DeventraThemeTokens.typography.labelLg
        )
    }
}
