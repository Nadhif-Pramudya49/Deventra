package com.deventra.feature.organizer.checkin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraSecondaryButton
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBadge
import com.deventra.core.components.SemanticTone
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.CheckInResultType
import com.deventra.data.model.CheckInValidationResult

@Composable
fun HasilCheckInScreen(
    result: CheckInValidationResult?,
    onScanNextClick: () -> Unit,
    onBackToManageEventClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraNavyTopBar(
                title = "Hasil Presensi",
                onBackClick = onBackClick,
                trailingIcon = Icons.Outlined.Notifications,
                trailingContentDescription = "Notifikasi",
                onTrailingClick = onNotificationClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(spacing.margin),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            if (result == null) {
                Text(
                    text = "Belum ada data pemindaian.",
                    style = DeventraThemeTokens.typography.bodyLg,
                    color = DeventraColors.OnSurfaceVariant
                )
            } else {
                val (icon, iconBg, iconTint, tone, badgeText) = when (result.type) {
                    CheckInResultType.BERHASIL -> Quintuple(
                        Icons.Outlined.CheckCircle,
                        DeventraColors.PrimaryFixed,
                        DeventraColors.DeepNavy,
                        SemanticTone.INFO,
                        "Sudah Check-in"
                    )
                    CheckInResultType.SUDAH_CHECK_IN -> Quintuple(
                        Icons.Outlined.WarningAmber,
                        DeventraColors.TertiaryFixed,
                        DeventraColors.OnTertiaryFixedVariant,
                        SemanticTone.WARNING,
                        "Duplikat"
                    )
                    CheckInResultType.ACARA_TIDAK_COCOK,
                    CheckInResultType.TIKET_DIBATALKAN,
                    CheckInResultType.TIDAK_VALID -> Quintuple(
                        Icons.Outlined.Cancel,
                        DeventraColors.ErrorContainer,
                        DeventraColors.OnErrorContainer,
                        SemanticTone.ERROR,
                        "Ditolak"
                    )
                }

                // Kartu Hasil Presensi Utama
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(iconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Text(
                        text = result.title,
                        style = DeventraThemeTokens.typography.h1,
                        color = DeventraColors.DeepNavy,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = result.message,
                        style = DeventraThemeTokens.typography.bodyMd,
                        color = DeventraColors.OnSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    HorizontalDivider(color = DeventraColors.OutlineVariant.copy(alpha = 0.6f))

                    val ticket = result.ticket
                    if (ticket != null) {
                        CheckInKvRow("Nama", ticket.participantName)
                        CheckInKvRow("NIM", ticket.participantNim)
                        CheckInKvRow("Acara", ticket.eventTitle)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ID Tiket",
                                style = DeventraThemeTokens.typography.bodyMd,
                                color = DeventraColors.OnSurfaceVariant
                            )
                            DeventraStatusBadge(
                                text = "#${ticket.ticketCode}",
                                containerColor = DeventraColors.SurfaceContainerLow,
                                contentColor = DeventraColors.DeepNavy
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Status",
                                style = DeventraThemeTokens.typography.bodyMd,
                                color = DeventraColors.OnSurfaceVariant
                            )
                            DeventraSemanticBadge(text = badgeText, tone = tone)
                        }
                        if (!result.checkInTime.isNullOrBlank()) {
                            CheckInKvRow("Waktu Presensi", result.checkInTime)
                        }
                    } else {
                        CheckInKvRow("Kode Dipindai", result.scannedInput.ifBlank { "-" })
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Status",
                                style = DeventraThemeTokens.typography.bodyMd,
                                color = DeventraColors.OnSurfaceVariant
                            )
                            DeventraSemanticBadge(text = badgeText, tone = tone)
                        }
                    }
                }
            }

            DeventraPrimaryButton(
                text = "Pindai Tiket Berikutnya",
                leadingIcon = Icons.Outlined.QrCodeScanner,
                onClick = onScanNextClick
            )

            DeventraSecondaryButton(
                text = "Kembali ke Kelola Acara",
                onClick = onBackToManageEventClick
            )

            Text(
                text = "Panduan Status Validasi",
                style = DeventraThemeTokens.typography.labelMd,
                color = DeventraColors.OnSurfaceVariant
            )

            StatusReferenceCard(
                icon = Icons.Outlined.Cancel,
                iconBg = DeventraColors.ErrorContainer,
                iconTint = DeventraColors.OnErrorContainer,
                title = "Tiket Tidak Valid",
                subtitle = "Kode QR tidak dikenali atau tidak terdaftar pada acara ini.",
                badgeText = "Ditolak",
                tone = SemanticTone.ERROR
            )

            StatusReferenceCard(
                icon = Icons.Outlined.WarningAmber,
                iconBg = DeventraColors.TertiaryFixed,
                iconTint = DeventraColors.OnTertiaryFixedVariant,
                title = "Tiket Sudah Digunakan",
                subtitle = "Peserta sudah tercatat hadir sebelumnya (cegah check-in ganda).",
                badgeText = "Duplikat",
                tone = SemanticTone.WARNING
            )

            Spacer(modifier = Modifier.height(spacing.spaceSm))
        }
    }
}

@Composable
private fun CheckInKvRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = DeventraThemeTokens.typography.bodyMd,
            color = DeventraColors.OnSurfaceVariant
        )
        Text(
            text = value,
            style = DeventraThemeTokens.typography.labelLg.copy(fontWeight = FontWeight.SemiBold),
            color = DeventraColors.OnSurface,
            textAlign = TextAlign.End,
            modifier = Modifier
                .padding(start = 16.dp)
                .weight(1f)
        )
    }
}

@Composable
private fun StatusReferenceCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBg: androidx.compose.ui.graphics.Color,
    iconTint: androidx.compose.ui.graphics.Color,
    title: String,
    subtitle: String,
    badgeText: String,
    tone: SemanticTone
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DeventraShapes.Card)
            .background(DeventraColors.SurfaceContainerLowest)
            .border(
                width = DeventraThemeTokens.dimensions.borderWidth,
                color = DeventraColors.OutlineVariant,
                shape = DeventraShapes.Card
            )
            .padding(DeventraThemeTokens.spacing.spaceMd),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = DeventraThemeTokens.typography.labelLg,
                    color = DeventraColors.OnSurface
                )
                DeventraSemanticBadge(text = badgeText, tone = tone)
            }
            Text(
                text = subtitle,
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )
        }
    }
}

private data class Quintuple<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)
