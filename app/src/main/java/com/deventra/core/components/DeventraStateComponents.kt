package com.deventra.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens

@Composable
fun DeventraLoadingCard(
    modifier: Modifier = Modifier,
    message: String = "Memuat data Deventra..."
) {
    val spacing = DeventraThemeTokens.spacing
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(DeventraShapes.Card)
            .background(DeventraColors.SurfaceContainerLowest)
            .border(
                width = DeventraThemeTokens.dimensions.borderWidth,
                color = DeventraColors.OutlineVariant,
                shape = DeventraShapes.Card
            )
            .padding(spacing.spaceLg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CircularProgressIndicator(
            color = DeventraColors.DeepNavy,
            strokeWidth = 3.dp,
            modifier = Modifier.size(32.dp)
        )
        Text(
            text = message,
            style = DeventraThemeTokens.typography.bodyMd,
            color = DeventraColors.OnSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun DeventraErrorBanner(
    message: String,
    modifier: Modifier = Modifier,
    onRetryClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(DeventraShapes.Card)
            .background(DeventraColors.ErrorContainer)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = "Pesan kesalahan",
            tint = DeventraColors.OnErrorContainer,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = message,
            style = DeventraThemeTokens.typography.caption,
            color = DeventraColors.OnErrorContainer,
            modifier = Modifier.weight(1f)
        )
        if (onRetryClick != null) {
            TextButton(onClick = onRetryClick) {
                Text(
                    text = "Coba Lagi",
                    style = DeventraThemeTokens.typography.labelMd,
                    color = DeventraColors.OnErrorContainer
                )
            }
        }
    }
}

@Composable
fun DeventraSuccessBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(DeventraShapes.Card)
            .background(DeventraColors.SuccessContainer)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.CheckCircle,
            contentDescription = "Berhasil",
            tint = DeventraColors.Success,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = message,
            style = DeventraThemeTokens.typography.caption,
            color = DeventraColors.Success,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun DeventraEmptyStateCard(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.Inbox,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val spacing = DeventraThemeTokens.spacing
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(DeventraShapes.Card)
            .background(DeventraColors.SurfaceContainerLowest)
            .border(
                width = DeventraThemeTokens.dimensions.borderWidth,
                color = DeventraColors.OutlineVariant,
                shape = DeventraShapes.Card
            )
            .padding(spacing.spaceLg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(DeventraShapes.Pill)
                .background(DeventraColors.PrimaryFixed),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DeventraColors.DeepNavy,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = title,
            style = DeventraThemeTokens.typography.h3,
            color = DeventraColors.DeepNavy,
            textAlign = TextAlign.Center
        )
        Text(
            text = description,
            style = DeventraThemeTokens.typography.bodyMd,
            color = DeventraColors.OnSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (!actionLabel.isNullOrBlank() && onActionClick != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.width(220.dp)) {
                DeventraPrimaryButton(
                    text = actionLabel,
                    onClick = onActionClick
                )
            }
        }
    }
}
