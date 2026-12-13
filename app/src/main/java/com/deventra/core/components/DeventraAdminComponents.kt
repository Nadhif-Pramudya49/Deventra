package com.deventra.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deventra.R
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.AdminAuditActionType
import com.deventra.data.model.AdminAuditLog

/**
 * Top bar Deep Navy berlogo untuk halaman utama Administrator sesuai dashboard_admin.
 */
@Composable
fun DeventraAdminBrandTopBar(
    avatarUrl: String?,
    hasUnreadNotifications: Boolean,
    onNotificationClick: () -> Unit,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DeventraColors.DeepNavy,
        shadowElevation = DeventraThemeTokens.elevation.topBar
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(DeventraThemeTokens.dimensions.navyTopBarHeight)
                .padding(horizontal = DeventraThemeTokens.spacing.margin),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DeventraCrestLogo(size = 28.dp)
                Text(
                    text = "Deventra",
                    style = DeventraThemeTokens.typography.h2.copy(fontWeight = FontWeight.Bold),
                    color = DeventraColors.OnPrimary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(onClick = onNotificationClick) {
                    Box {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notifikasi",
                            tint = DeventraColors.OnPrimary
                        )
                        if (hasUnreadNotifications) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-1).dp, y = 1.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(DeventraColors.MutedGoldAccent)
                            )
                        }
                    }
                }

                DeventraEventImage(
                    posterUrl = avatarUrl,
                    localImageRes = R.drawable.avatar_ahmad_fauzan,
                    contentDescription = "Profil Admin",
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, DeventraColors.MutedGoldAccent, CircleShape)
                        .clickable(onClick = onAvatarClick)
                )
            }
        }
    }
}

/**
 * Layar penolakan RBAC ketika akun non-Admin mencoba mengakses rute Administrator.
 */
@Composable
fun AdminAccessDeniedScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraNavyTopBar(
                title = "Akses Administrator",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(spacing.margin),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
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
                verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(DeventraColors.ErrorContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = DeventraColors.Error,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = "Akses Administrator Ditolak",
                    style = DeventraThemeTokens.typography.h2,
                    color = DeventraColors.DeepNavy,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Panel ini hanya tersedia untuk akun dengan hak Administrator resmi UII. Pengguna biasa tidak dapat mengaktifkan peran Admin secara mandiri.",
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = DeventraColors.OnSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                DeventraPrimaryButton(
                    text = "Kembali",
                    onClick = onBackClick
                )
            }
        }
    }
}

/**
 * Tab segmen 2 pilihan antara Verifikasi Panitia dan Moderasi Acara sesuai Stitch.
 */
@Composable
fun AdminSegmentedReviewTabs(
    selectedIndex: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf("Verifikasi Panitia", "Moderasi Acara")
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(DeventraShapes.Control)
            .background(DeventraColors.SurfaceContainer)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        tabs.forEachIndexed { index, title ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(DeventraShapes.Small)
                    .background(
                        if (selected) DeventraColors.SurfaceContainerLowest else Color.Transparent
                    )
                    .clickable { onSelectTab(index) }
                    .padding(vertical = 10.dp, horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    style = DeventraThemeTokens.typography.labelMd.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) DeventraColors.DeepNavy else DeventraColors.OnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Kartu navigasi cepat 2-kolom untuk Dashboard Admin.
 */
@Composable
fun AdminQuickNavCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color = DeventraColors.DeepNavy,
    iconBg: Color = DeventraColors.PrimaryFixed
) {
    val spacing = DeventraThemeTokens.spacing
    Column(
        modifier = modifier
            .clip(DeventraShapes.Card)
            .background(DeventraColors.SurfaceContainerLowest)
            .border(
                width = DeventraThemeTokens.dimensions.borderWidth,
                color = DeventraColors.OutlineVariant,
                shape = DeventraShapes.Card
            )
            .clickable(onClick = onClick)
            .padding(spacing.spaceMd),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(DeventraShapes.Control)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = DeventraThemeTokens.typography.labelLg,
                color = DeventraColors.OnSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Kartu baris riwayat audit administrator dengan waktu dan identitas pelaku.
 */
@Composable
fun AdminAuditLogRowCard(
    log: AdminAuditLog,
    modifier: Modifier = Modifier
) {
    val tone = when (log.actionType) {
        AdminAuditActionType.VERIFIKASI_PANITIA -> SemanticTone.INFO
        AdminAuditActionType.MODERASI_ACARA -> SemanticTone.SUCCESS
        AdminAuditActionType.MANAJEMEN_PENGGUNA -> SemanticTone.WARNING
        AdminAuditActionType.MANAJEMEN_KATEGORI -> SemanticTone.INFO
    }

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
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DeventraSemanticBadge(
                text = log.actionType.label,
                tone = tone
            )
            Text(
                text = log.timestamp,
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )
        }
        Text(
            text = log.title,
            style = DeventraThemeTokens.typography.labelLg,
            color = DeventraColors.DeepNavy
        )
        Text(
            text = log.details,
            style = DeventraThemeTokens.typography.caption,
            color = DeventraColors.OnSurfaceVariant
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.AdminPanelSettings,
                contentDescription = null,
                tint = DeventraColors.Secondary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "Oleh: ${log.adminName} (${log.adminEmail})",
                style = DeventraThemeTokens.typography.caption.copy(fontWeight = FontWeight.Medium),
                color = DeventraColors.Secondary
            )
        }
    }
}
