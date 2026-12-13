package com.deventra.feature.participant.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Info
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
import com.deventra.core.components.DeventraEventImage
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraSecondaryButton
import com.deventra.core.components.DeventraStatusBadge
import com.deventra.core.components.DeventraWhiteBackTopBar
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens

@Composable
fun KonfirmasiPendaftaranScreen(
    uiState: DetailAcaraUiState,
    onConfirmRegistration: () -> Unit,
    onOpenDigitalTicket: (String) -> Unit,
    onGoToTicketsTab: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    val event = uiState.event
    val participant = uiState.participant
    val confirmedTicket = uiState.confirmedTicket

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraWhiteBackTopBar(
                title = "Konfirmasi Pendaftaran",
                onBackClick = onBackClick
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
            if (confirmedTicket != null) {
                RegistrationSuccessCard(
                    eventTitle = event.title,
                    ticketCode = confirmedTicket.ticketCode,
                    onOpenDigitalTicket = { onOpenDigitalTicket(confirmedTicket.id) },
                    onGoToTicketsTab = onGoToTicketsTab
                )
            } else {
                // Banner Langkah Terakhir
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(DeventraShapes.Card)
                        .background(DeventraColors.InfoContainer)
                        .border(
                            width = DeventraThemeTokens.dimensions.borderWidth,
                            color = DeventraColors.Info.copy(alpha = 0.35f),
                            shape = DeventraShapes.Card
                        )
                        .padding(spacing.spaceMd),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = DeventraColors.Info,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Langkah Terakhir",
                            style = DeventraThemeTokens.typography.labelLg,
                            color = DeventraColors.DeepNavy
                        )
                        Text(
                            text = "Periksa ringkasan acara dan data peserta Anda sebelum menerbitkan tiket digital.",
                            style = DeventraThemeTokens.typography.caption,
                            color = DeventraColors.OnSurfaceVariant
                        )
                    }
                }

                // Ringkasan Acara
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
                        text = "Ringkasan Acara",
                        style = DeventraThemeTokens.typography.h3,
                        color = DeventraColors.DeepNavy
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DeventraEventImage(
                            posterUrl = event.posterUrl,
                            localImageRes = event.localImageRes,
                            contentDescription = event.title,
                            modifier = Modifier
                                .size(88.dp)
                                .clip(DeventraShapes.Medium)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            DeventraStatusBadge(text = event.category.label)
                            Text(
                                text = event.title,
                                style = DeventraThemeTokens.typography.labelLg,
                                color = DeventraColors.OnSurface
                            )
                            Text(
                                text = event.dateTime,
                                style = DeventraThemeTokens.typography.caption,
                                color = DeventraColors.OnSurfaceVariant
                            )
                            Text(
                                text = event.location,
                                style = DeventraThemeTokens.typography.caption,
                                color = DeventraColors.OnSurfaceVariant
                            )
                        }
                    }
                }

                // Informasi Peserta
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Informasi Peserta",
                        style = DeventraThemeTokens.typography.h3,
                        color = DeventraColors.DeepNavy
                    )
                    SummaryKeyValueRow(label = "Nama Lengkap", value = participant.name)
                    HorizontalDivider(color = DeventraColors.OutlineVariant.copy(alpha = 0.5f))
                    SummaryKeyValueRow(label = "NIM / ID UII", value = participant.nim)
                    HorizontalDivider(color = DeventraColors.OutlineVariant.copy(alpha = 0.5f))
                    SummaryKeyValueRow(label = "Email UII", value = participant.email)
                    HorizontalDivider(color = DeventraColors.OutlineVariant.copy(alpha = 0.5f))
                    SummaryKeyValueRow(label = "Fakultas / Unit", value = participant.faculty)
                }

                // Detail Pendaftaran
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Detail Pendaftaran",
                        style = DeventraThemeTokens.typography.h3,
                        color = DeventraColors.DeepNavy
                    )
                    SummaryKeyValueRow(label = "Kategori Tiket", value = "Peserta Reguler")
                    HorizontalDivider(color = DeventraColors.OutlineVariant.copy(alpha = 0.5f))
                    SummaryKeyValueRow(label = "Biaya Pendaftaran", value = event.priceLabel)
                    HorizontalDivider(color = DeventraColors.OutlineVariant.copy(alpha = 0.5f))
                    SummaryKeyValueRow(
                        label = "Ketersediaan Kuota",
                        value = if (event.isQuotaFull) "Kuota Penuh" else "Tersedia (${event.remainingQuota} kursi)"
                    )
                }

                // Error validasi kuota / pendaftaran ganda
                val errorText = uiState.registrationError ?: when {
                    uiState.existingTicket != null ->
                        "Anda sudah terdaftar pada acara ini (#${uiState.existingTicket.ticketCode})."
                    event.isQuotaFull ->
                        "Mohon maaf, kuota peserta untuk acara ini sudah penuh."
                    else -> null
                }

                if (errorText != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(DeventraShapes.Card)
                            .background(DeventraColors.ErrorContainer)
                            .padding(spacing.spaceMd),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = DeventraColors.OnErrorContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = errorText,
                                style = DeventraThemeTokens.typography.labelMd,
                                color = DeventraColors.OnErrorContainer
                            )
                        }
                        uiState.existingTicket?.let { ticket ->
                            DeventraPrimaryButton(
                                text = "Buka Tiket Digital",
                                leadingIcon = Icons.Outlined.ConfirmationNumber,
                                onClick = { onOpenDigitalTicket(ticket.id) }
                            )
                        }
                    }
                } else {
                    DeventraPrimaryButton(
                        text = "Konfirmasi Pendaftaran",
                        onClick = onConfirmRegistration
                    )
                }

                DeventraSecondaryButton(
                    text = "Kembali",
                    onClick = onBackClick
                )
            }

            Spacer(modifier = Modifier.height(spacing.spaceSm))
        }
    }
}

@Composable
private fun SummaryKeyValueRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = DeventraThemeTokens.typography.bodyMd,
            color = DeventraColors.OnSurfaceVariant,
            modifier = Modifier.width(124.dp)
        )
        Text(
            text = value,
            style = DeventraThemeTokens.typography.labelLg,
            color = DeventraColors.OnSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun RegistrationSuccessCard(
    eventTitle: String,
    ticketCode: String,
    onOpenDigitalTicket: () -> Unit,
    onGoToTicketsTab: () -> Unit
) {
    val spacing = DeventraThemeTokens.spacing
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
        Icon(
            imageVector = Icons.Outlined.CheckCircle,
            contentDescription = null,
            tint = DeventraColors.Success,
            modifier = Modifier.size(56.dp)
        )
        Text(
            text = "Pendaftaran Berhasil!",
            style = DeventraThemeTokens.typography.h1,
            color = DeventraColors.DeepNavy,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Tiket digital Anda untuk acara \"$eventTitle\" telah diterbitkan.",
            style = DeventraThemeTokens.typography.bodyMd,
            color = DeventraColors.OnSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(DeventraShapes.Control)
                .background(DeventraColors.SurfaceContainerLow)
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "KODE TIKET DIGITAL",
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )
            Text(
                text = "#$ticketCode",
                style = DeventraThemeTokens.typography.h2.copy(fontWeight = FontWeight.Bold),
                color = DeventraColors.DeepNavy
            )
        }
        DeventraPrimaryButton(
            text = "Lihat Tiket Digital",
            leadingIcon = Icons.Outlined.ConfirmationNumber,
            onClick = onOpenDigitalTicket
        )
        DeventraSecondaryButton(
            text = "Ke Tiket Saya",
            onClick = onGoToTicketsTab
        )
    }
}
