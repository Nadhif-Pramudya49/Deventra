package com.deventra.feature.participant.tickets

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deventra.core.components.DeventraCrestLogo
import com.deventra.core.components.DeventraGoldHighlightBadge
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraQrCodeView
import com.deventra.core.components.DeventraSecondaryButton
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.SemanticTone
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.core.qr.EventRegistrationQrCodec
import com.deventra.core.share.DeventraShareHelper
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.TicketStatus
import kotlinx.coroutines.launch

@Composable
fun DetailTiketDigitalScreen(
    ticket: DigitalTicket?,
    feedbackMessage: String?,
    onClearFeedback: () -> Unit,
    onCancelTicket: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    var showCancelDialog by remember { mutableStateOf(false) }

    DeventraStatusBarIconEffect(lightIcons = true)

    LaunchedEffect(feedbackMessage) {
        if (!feedbackMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(feedbackMessage)
            onClearFeedback()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            DeventraNavyTopBar(
                title = "Detail Tiket Digital",
                onBackClick = onBackClick,
                onShareClick = {
                    val active = ticket ?: return@DeventraNavyTopBar
                    val shortCode = EventRegistrationQrCodec.formattedTicketCode(active.ticketCode)
                    val shareBody = buildString {
                        appendLine("Tiket Deventra • Code: $shortCode")
                        appendLine("Referensi: #${active.ticketCode}")
                        appendLine("Acara: ${active.eventTitle}")
                        appendLine("Jadwal: ${active.eventDateTime}")
                        appendLine("Lokasi: ${active.eventLocation}")
                        append("Status: ${active.status.label}")
                    }
                    val launched = DeventraShareHelper.sharePlainText(
                        context = context,
                        chooserTitle = "Bagikan Tiket",
                        subject = "Tiket ${active.eventTitle}",
                        text = shareBody
                    )
                    if (!launched) {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Tidak ditemukan aplikasi berbagi di perangkat ini.")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (ticket == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(spacing.margin),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Data tiket tidak ditemukan.",
                    style = DeventraThemeTokens.typography.bodyLg,
                    color = DeventraColors.OnSurfaceVariant
                )
            }
        } else {
            val statusTone = when (ticket.status) {
                TicketStatus.AKTIF -> SemanticTone.SUCCESS
                TicketStatus.SUDAH_CHECK_IN -> SemanticTone.INFO
                TicketStatus.DIBATALKAN -> SemanticTone.ERROR
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(spacing.margin),
                verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
            ) {
                // Kartu Tiket Perforasi
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(DeventraShapes.Large)
                        .background(DeventraColors.SurfaceContainerLowest)
                        .border(
                            width = DeventraThemeTokens.dimensions.borderWidth,
                            color = DeventraColors.OutlineVariant,
                            shape = DeventraShapes.Large
                        )
                ) {
                    // Header Navy Kartu Tiket
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(DeventraColors.NavyDeep, DeventraColors.NavyDark)
                                )
                            )
                            .padding(horizontal = spacing.spaceMd, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DeventraCrestLogo(size = 24.dp, onDarkSurface = true)
                            Text(
                                text = "DEVENTRA • E-TIKET UII",
                                style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                        DeventraGoldHighlightBadge(text = ticket.eventCategory.label)
                    }

                    // Bagian Atas Perforasi: Kode QR Unik (latar putih bersih kontras tinggi)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.spaceMd, vertical = spacing.spaceLg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DeventraQrCodeView(
                            payload = ticket.qrPayload,
                            size = 208.dp
                        )

                        val shortCode = EventRegistrationQrCodec.formattedTicketCode(ticket.ticketCode)
                        Text(
                            text = shortCode,
                            style = DeventraThemeTokens.typography.h1.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.4.sp
                            ),
                            color = DeventraColors.NavyDeep
                        )
                        Text(
                            text = "Code Presensi • Ref #${ticket.ticketCode}",
                            style = DeventraThemeTokens.typography.caption,
                            color = DeventraColors.OnSurfaceVariant
                        )

                        DeventraSemanticBadge(
                            text = ticket.status.label,
                            tone = statusTone
                        )
                    }

                    // Garis Perforasi Putus-Putus + Lekukan Setengah Lingkaran
                    TicketPerforationDivider(
                        cutoutColor = DeventraColors.Background,
                        borderColor = DeventraColors.OutlineVariant
                    )

                    // Bagian Bawah Perforasi: Info Acara & Peserta
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(spacing.spaceMd),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = ticket.eventTitle,
                            style = DeventraThemeTokens.typography.h3,
                            color = DeventraColors.NavyDeep
                        )
                        Text(
                            text = ticket.organizer,
                            style = DeventraThemeTokens.typography.labelMd,
                            color = DeventraColors.Secondary
                        )

                        HorizontalDivider(color = DeventraColors.OutlineVariant.copy(alpha = 0.6f))

                        TicketDetailRow(label = "Nama Peserta", value = ticket.participantName)
                        TicketDetailRow(label = "NIM / ID UII", value = ticket.participantNim)
                        TicketDetailRow(label = "Jadwal Acara", value = ticket.eventDateTime)
                        TicketDetailRow(label = "Lokasi", value = ticket.eventLocation)
                        TicketDetailRow(label = "Waktu Daftar", value = ticket.registeredAt)
                    }
                }

                // Panduan Presensi
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(DeventraShapes.Card)
                        .background(DeventraColors.InfoContainer)
                        .border(
                            width = DeventraThemeTokens.dimensions.borderWidth,
                            color = DeventraColors.NavyDeep.copy(alpha = 0.22f),
                            shape = DeventraShapes.Card
                        )
                        .padding(spacing.spaceMd),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = DeventraColors.NavyDeep,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Tunjukkan kode QR ini kepada panitia di meja registrasi saat hari pelaksanaan acara untuk proses presensi.",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant
                    )
                }

                if (ticket.status == TicketStatus.AKTIF && !ticket.isEventCompleted) {
                    DeventraSecondaryButton(
                        text = "Batalkan Pendaftaran",
                        onClick = { showCancelDialog = true }
                    )
                }

                Spacer(modifier = Modifier.height(spacing.spaceSm))
            }
        }
    }

    if (showCancelDialog && ticket != null) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            containerColor = DeventraColors.SurfaceContainerLowest,
            title = {
                Text(
                    text = "Batalkan Pendaftaran?",
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.DeepNavy
                )
            },
            text = {
                Text(
                    text = "Tiket #${ticket.ticketCode} akan berstatus Dibatalkan dan kursi Anda dikembalikan ke kuota acara.",
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = DeventraColors.OnSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancelDialog = false
                        onCancelTicket(ticket.id)
                    }
                ) {
                    Text(
                        text = "Ya, Batalkan",
                        color = DeventraColors.Error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text(
                        text = "Tidak",
                        color = DeventraColors.DeepNavy
                    )
                }
            }
        )
    }
}

@Composable
private fun TicketPerforationDivider(
    cutoutColor: androidx.compose.ui.graphics.Color,
    borderColor: androidx.compose.ui.graphics.Color
) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
    ) {
        val midY = size.height / 2f
        val radius = 12.dp.toPx()

        drawLine(
            color = borderColor,
            start = Offset(radius + 4.dp.toPx(), midY),
            end = Offset(size.width - radius - 4.dp.toPx(), midY),
            strokeWidth = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
        )

        drawCircle(
            color = cutoutColor,
            radius = radius,
            center = Offset(0f, midY)
        )
        drawCircle(
            color = cutoutColor,
            radius = radius,
            center = Offset(size.width, midY)
        )
    }
}

@Composable
private fun TicketDetailRow(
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
            modifier = Modifier.width(120.dp)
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
