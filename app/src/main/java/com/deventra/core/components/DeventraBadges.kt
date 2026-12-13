package com.deventra.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens

enum class SemanticTone {
    SUCCESS,
    WARNING,
    ERROR,
    INFO
}

/**
 * Lencana aksen Muted Gold untuk acara unggulan.
 */
@Composable
fun DeventraFeaturedBadge(
    text: String = "Unggulan",
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(DeventraShapes.Medium)
            .background(DeventraColors.TertiaryFixed)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.WorkspacePremium,
            contentDescription = null,
            tint = DeventraColors.OnTertiaryFixedVariant,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = DeventraThemeTokens.typography.labelMd,
            color = DeventraColors.OnTertiaryFixedVariant
        )
    }
}

/**
 * Lencana status standar (mis. "Tersedia", "Terverifikasi", "Draf").
 */
@Composable
fun DeventraStatusBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = DeventraColors.PrimaryFixed,
    contentColor: Color = DeventraColors.Primary
) {
    Text(
        text = text,
        style = DeventraThemeTokens.typography.labelMd,
        color = contentColor,
        modifier = modifier
            .clip(DeventraShapes.Medium)
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

/**
 * Lencana semantik untuk status Sukses, Peringatan, Error, atau Informasi.
 */
@Composable
fun DeventraSemanticBadge(
    text: String,
    tone: SemanticTone,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (tone) {
        SemanticTone.SUCCESS -> DeventraColors.SuccessContainer to DeventraColors.Success
        SemanticTone.WARNING -> DeventraColors.WarningContainer to DeventraColors.Warning
        SemanticTone.ERROR -> DeventraColors.ErrorContainer to DeventraColors.OnErrorContainer
        SemanticTone.INFO -> DeventraColors.InfoContainer to DeventraColors.Info
    }

    Text(
        text = text,
        style = DeventraThemeTokens.typography.labelMd,
        color = fg,
        modifier = modifier
            .clip(DeventraShapes.Pill)
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    )
}

/**
 * Chip filter kategori berbentuk pill penuh sesuai referensi Stitch.
 */
@Composable
fun DeventraCategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (selected) DeventraColors.PrimaryFixed else DeventraColors.SurfaceContainerLow
    val borderColor = if (selected) DeventraColors.Primary else Color.Transparent
    val textColor = if (selected) DeventraColors.Primary else DeventraColors.OnSurfaceVariant

    Text(
        text = label,
        style = DeventraThemeTokens.typography.labelMd,
        color = textColor,
        modifier = modifier
            .clip(DeventraShapes.Pill)
            .background(backgroundColor)
            .border(
                width = DeventraThemeTokens.dimensions.borderWidth,
                color = borderColor,
                shape = DeventraShapes.Pill
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}
