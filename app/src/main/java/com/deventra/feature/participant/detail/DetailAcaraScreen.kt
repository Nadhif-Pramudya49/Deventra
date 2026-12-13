package com.deventra.feature.participant.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraEventImage
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraQuotaProgressBar
import com.deventra.core.components.DeventraSecondaryButton
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBadge
import com.deventra.core.components.SemanticTone
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import kotlinx.coroutines.launch

@Composable
fun DetailAcaraScreen(
    uiState: DetailAcaraUiState,
    onBackClick: () -> Unit,
    onRegisterClick: (String) -> Unit,
    onOpenTicketClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    val event = uiState.event
    val existingTicket = uiState.existingTicket
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            DeventraNavyTopBar(
                title = "Detail Acara",
                onBackClick = onBackClick,
                onShareClick = {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Tautan \"${event.title}\" berhasil disalin")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = DeventraColors.SurfaceContainerLowest,
                shadowElevation = DeventraThemeTokens.elevation.bottomBar
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    HorizontalDivider(
                        thickness = DeventraThemeTokens.dimensions.borderWidth,
                        color = DeventraColors.OutlineVariant
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.margin, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        when {
                            existingTicket != null -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Anda sudah terdaftar",
                                        style = DeventraThemeTokens.typography.labelMd,
                                        color = DeventraColors.Success
                                    )
                                    Text(
                                        text = "#${existingTicket.ticketCode}",
                                        style = DeventraThemeTokens.typography.labelMd,
                                        color = DeventraColors.DeepNavy
                                    )
                                }
                                DeventraPrimaryButton(
                                    text = "Lihat Tiket Digital",
                                    leadingIcon = Icons.Outlined.ConfirmationNumber,
                                    onClick = { onOpenTicketClick(existingTicket.id) }
                                )
                            }

                            event.isCompleted -> {
                                DeventraSecondaryButton(
                                    text = "Acara Telah Selesai",
                                    enabled = false,
                                    onClick = {}
                                )
                            }

                            event.isQuotaFull -> {
                                Text(
                                    text = "Kuota peserta untuk acara ini telah terpenuhi.",
                                    style = DeventraThemeTokens.typography.caption,
                                    color = DeventraColors.Error
                                )
                                DeventraPrimaryButton(
                                    text = "Kuota Penuh",
                                    enabled = false,
                                    onClick = {}
                                )
                            }

                            else -> {
                                DeventraPrimaryButton(
                                    text = "Daftar Sekarang",
                                    onClick = { onRegisterClick(event.id) }
                                )
                            }
                        }
                    }
                }
            }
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
            DeventraEventImage(
                posterUrl = event.posterUrl,
                localImageRes = event.localImageRes,
                contentDescription = event.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(DeventraShapes.Card)
                    .border(
                        width = DeventraThemeTokens.dimensions.borderWidth,
                        color = DeventraColors.OutlineVariant,
                        shape = DeventraShapes.Card
                    )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DeventraStatusBadge(text = event.category.label)
                DeventraStatusBadge(
                    text = event.priceLabel,
                    containerColor = DeventraColors.TertiaryFixed,
                    contentColor = DeventraColors.OnTertiaryFixedVariant
                )
                if (existingTicket != null) {
                    DeventraSemanticBadge(
                        text = "Terdaftar",
                        tone = SemanticTone.SUCCESS
                    )
                } else if (event.isQuotaFull) {
                    DeventraSemanticBadge(
                        text = "Kuota Penuh",
                        tone = SemanticTone.ERROR
                    )
                }
            }

            Text(
                text = event.title,
                style = DeventraThemeTokens.typography.h1,
                color = DeventraColors.DeepNavy
            )

            // Kartu Penyelenggara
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
                    .padding(spacing.spaceMd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(DeventraShapes.Control)
                        .background(DeventraColors.DeepNavy),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountBalance,
                        contentDescription = null,
                        tint = DeventraColors.OnPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = event.organizer,
                        style = DeventraThemeTokens.typography.labelLg,
                        color = DeventraColors.OnSurface
                    )
                    Text(
                        text = "Penyelenggara Terverifikasi UII",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant
                    )
                }
                if (event.isOrganizerVerified) {
                    Icon(
                        imageVector = Icons.Outlined.Verified,
                        contentDescription = "Terverifikasi",
                        tint = DeventraColors.MutedGold,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Kartu Metadata Jadwal, Lokasi, Batas, dan Kuota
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
                    .padding(spacing.spaceMd),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                MetadataRow(
                    icon = Icons.Outlined.CalendarToday,
                    label = "Tanggal & Waktu",
                    value = event.dateTime
                )
                HorizontalDivider(color = DeventraColors.OutlineVariant.copy(alpha = 0.6f))
                MetadataRow(
                    icon = Icons.Outlined.LocationOn,
                    label = "Lokasi Pelaksanaan",
                    value = event.location
                )
                HorizontalDivider(color = DeventraColors.OutlineVariant.copy(alpha = 0.6f))
                MetadataRow(
                    icon = Icons.Outlined.EventAvailable,
                    label = "Batas Pendaftaran",
                    value = event.registrationDeadline
                )
                HorizontalDivider(color = DeventraColors.OutlineVariant.copy(alpha = 0.6f))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetadataRow(
                        icon = Icons.Outlined.Group,
                        label = "Kuota Peserta",
                        value = if (event.isQuotaFull) {
                            "Kuota penuh (${event.registeredCount}/${event.totalQuota} peserta)"
                        } else {
                            "Sisa ${event.remainingQuota} dari ${event.totalQuota} kuota"
                        },
                        valueColor = if (event.isQuotaFull) DeventraColors.Error else DeventraColors.DeepNavy
                    )
                    DeventraQuotaProgressBar(
                        registeredCount = event.registeredCount,
                        totalQuota = event.totalQuota
                    )
                }
            }

            // Deskripsi Acara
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
                    .padding(spacing.spaceMd),
                verticalArrangement = Arrangement.spacedBy(spacing.spaceSm)
            ) {
                Text(
                    text = "Deskripsi Acara",
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.DeepNavy
                )
                Text(
                    text = event.description.ifBlank {
                        "Kegiatan akademik dan kemahasiswaan Universitas Islam Indonesia terbuka bagi sivitas akademika."
                    },
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = DeventraColors.OnSurfaceVariant
                )
                HorizontalDivider(
                    color = DeventraColors.OutlineVariant.copy(alpha = 0.6f),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                Text(
                    text = "Benefit Peserta: E-Sertifikat resmi UII & pengakuan ${event.skpPoints}.",
                    style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Medium),
                    color = DeventraColors.Primary
                )
            }

            Spacer(modifier = Modifier.height(spacing.spaceSm))
        }
    }
}

@Composable
private fun MetadataRow(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = DeventraColors.OnSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = DeventraColors.DeepNavy,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )
            Text(
                text = value,
                style = DeventraThemeTokens.typography.labelLg,
                color = valueColor
            )
        }
    }
}
