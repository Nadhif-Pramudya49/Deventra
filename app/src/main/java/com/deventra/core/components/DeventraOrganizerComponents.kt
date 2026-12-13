package com.deventra.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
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
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens

/**
 * Kartu statistik KPI untuk panel Panitia (Ringkasan & Laporan Kehadiran).
 */
@Composable
fun OrganizerKpiStatCard(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    valueColor: Color = DeventraColors.DeepNavy,
    iconTint: Color = DeventraColors.DeepNavy,
    iconContainerColor: Color = DeventraColors.PrimaryFixed.copy(alpha = 0.7f)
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
            .padding(spacing.spaceMd),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(DeventraShapes.Control)
                .background(iconContainerColor),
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
                text = value,
                style = DeventraThemeTokens.typography.display,
                color = valueColor
            )
            Text(
                text = label,
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Baris menu pengelolaan acara pada DetailPengelolaanAcaraScreen.
 */
@Composable
fun OrganizerMenuActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(DeventraShapes.Card)
            .background(DeventraColors.SurfaceContainerLowest)
            .border(
                width = DeventraThemeTokens.dimensions.borderWidth,
                color = DeventraColors.OutlineVariant,
                shape = DeventraShapes.Card
            )
            .clickable(onClick = onClick)
            .padding(spacing.spaceMd),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(DeventraShapes.Control)
                .background(DeventraColors.PrimaryFixed.copy(alpha = 0.65f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DeventraColors.DeepNavy,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = DeventraThemeTokens.typography.labelLg,
                color = DeventraColors.OnSurface
            )
            Text(
                text = subtitle,
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = DeventraColors.OnSurfaceVariant
        )
    }
}

/**
 * Avatar inisial mahasiswa pada Daftar Peserta sesuai referensi Stitch.
 */
@Composable
fun ParticipantInitialAvatar(
    fullName: String,
    isCheckedIn: Boolean,
    modifier: Modifier = Modifier
) {
    val initials = fullName
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "UI" }

    val bg = if (isCheckedIn) DeventraColors.PrimaryFixed else DeventraColors.SurfaceContainer
    val fg = if (isCheckedIn) DeventraColors.DeepNavy else DeventraColors.OnSurfaceVariant

    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = DeventraThemeTokens.typography.labelLg.copy(fontWeight = FontWeight.Bold),
            color = fg
        )
    }
}

/**
 * Gerbang RBAC ketika akun belum terverifikasi mencoba mengakses fitur Panitia.
 */
@Composable
fun OrganizerAccessDeniedScreen(
    onRequestVerificationClick: () -> Unit,
    onBackToParticipantClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraNavyTopBar(
                title = "Akses Mode Panitia",
                onBackClick = onBackToParticipantClick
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
                        .background(DeventraColors.WarningContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = DeventraColors.Warning,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = "Izin Panitia Diperlukan",
                    style = DeventraThemeTokens.typography.h2,
                    color = DeventraColors.DeepNavy,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Fitur pengelolaan acara, pemindai QR presensi, dan penerbitan sertifikat hanya tersedia untuk akun Panitia terverifikasi UII.",
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = DeventraColors.OnSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                DeventraPrimaryButton(
                    text = "Ajukan Verifikasi Panitia",
                    onClick = onRequestVerificationClick
                )
                DeventraSecondaryButton(
                    text = "Kembali ke Mode Peserta",
                    onClick = onBackToParticipantClick
                )
            }
        }
    }
}
