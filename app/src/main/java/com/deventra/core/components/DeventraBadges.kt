package com.deventra.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.LaptopMac
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.EventCategory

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
    modifier: Modifier = Modifier,
    text: String = "Unggulan"
) {
    Row(
        modifier = modifier
            .clip(DeventraShapes.Medium)
            .background(DeventraColors.GoldCream)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.WorkspacePremium,
            contentDescription = null,
            tint = DeventraColors.NavyDeep,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.SemiBold),
            color = DeventraColors.NavyDeep
        )
    }
}

/**
 * Lencana sorotan Cream Gold dengan teks Deep Navy (misalnya jumlah acara aktif / peran).
 */
@Composable
fun DeventraGoldHighlightBadge(
    text: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    containerColor: Color = DeventraColors.GoldCream,
    contentColor: Color = DeventraColors.NavyDeep
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = text,
            style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.SemiBold),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Tajuk seksi dengan badge opsional di kanan.
 */
@Composable
fun DeventraGoldAccentSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    badgeIcon: ImageVector? = null,
    badgeContainerColor: Color = DeventraColors.GoldCream,
    badgeContentColor: Color = DeventraColors.NavyDeep
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = DeventraThemeTokens.typography.h2.copy(fontWeight = FontWeight.Bold),
            color = DeventraColors.NavyDeep,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (!badgeText.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            DeventraGoldHighlightBadge(
                text = badgeText,
                leadingIcon = badgeIcon,
                containerColor = badgeContainerColor,
                contentColor = badgeContentColor
            )
        }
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
    contentColor: Color = DeventraColors.NavyDeep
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
        SemanticTone.WARNING -> DeventraColors.WarningContainer to Color(0xFF7A4B00)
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
 * Chip filter kategori berbentuk pill sesuai referensi Beranda & Jelajahi:
 * Deep Navy solid dengan teks/ikon putih saat terpilih dan latar netral lembut saat tidak terpilih.
 */
@Composable
fun DeventraCategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val backgroundColor = if (selected) DeventraColors.NavyDeep else Color(0xFFEEF2F6)
    val contentColor = if (selected) Color.White else Color(0xFF1E293B)

    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(DeventraShapes.Pill)
            .background(backgroundColor)
            .selectable(
                selected = selected,
                role = Role.Tab,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = label,
            style = DeventraThemeTokens.typography.labelMd.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = contentColor
        )
    }
}

/** Ikon kategori acara pada chip filter (Beranda dan Jelajahi memakai ikon yang sama). */
fun EventCategory.chipIcon(): ImageVector = when (this) {
    EventCategory.SEMUA -> Icons.Outlined.Layers
    EventCategory.SEMINAR -> Icons.Outlined.Mic
    EventCategory.WORKSHOP -> Icons.Outlined.LaptopMac
    EventCategory.KOMPETISI -> Icons.Outlined.EmojiEvents
    EventCategory.TALKSHOW -> Icons.Outlined.Forum
    EventCategory.FESTIVAL -> Icons.Outlined.Celebration
    EventCategory.SENI_BUDAYA -> Icons.Outlined.Palette
}
