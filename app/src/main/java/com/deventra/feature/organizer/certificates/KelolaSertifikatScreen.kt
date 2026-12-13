package com.deventra.feature.organizer.certificates

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraCrestLogo
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraSecondaryButton
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBadge
import com.deventra.core.components.SavedCertificatePdfDialog
import com.deventra.core.components.SemanticTone
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.core.pdf.CertificatePdfManager
import com.deventra.data.model.CertificateItem
import com.deventra.data.model.TicketStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun KelolaSertifikatScreen(
    uiState: KelolaSertifikatUiState,
    onToggleRequireCheckIn: (Boolean) -> Unit,
    onOpenTemplatePreview: () -> Unit,
    onCloseTemplatePreview: () -> Unit,
    onIssueForTicket: (String) -> Unit,
    onIssueAllEligible: () -> Unit,
    onStartPdfExport: () -> Unit,
    onPdfSaved: (certificateId: String, savedUri: String, displayPath: String, byteSize: Long) -> Unit,
    onPdfError: (String) -> Unit,
    onOpenSavedPdfViewer: (Uri, String) -> Unit,
    onCloseSavedPdfViewer: () -> Unit,
    onClearFeedback: () -> Unit,
    onNotificationClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    fun generateRealPdf(cert: CertificateItem) {
        if (uiState.isExportingPdf) return
        onStartPdfExport()
        coroutineScope.launch {
            val res = withContext(Dispatchers.IO) {
                CertificatePdfManager.generateAndSavePdf(context, cert)
            }
            res.onSuccess { saved ->
                onPdfSaved(cert.id, saved.uri.toString(), saved.displayPath, saved.byteSize)
            }.onFailure { err ->
                onPdfError("Gagal menyimpan PDF: ${err.message ?: "kesalahan penyimpanan"}")
            }
        }
    }

    fun openSavedPdf(cert: CertificateItem) {
        val uriStr = cert.savedUri ?: return
        val uri = runCatching { Uri.parse(uriStr) }.getOrNull() ?: return
        onOpenSavedPdfViewer(uri, cert.pdfFileName)
    }

    LaunchedEffect(uiState.feedbackMessage) {
        val msg = uiState.feedbackMessage
        if (!msg.isNullOrBlank()) {
            val savedCert = uiState.lastSavedCertId?.let { id ->
                uiState.rows.mapNotNull { it.issuedCertificate }.firstOrNull { it.id == id }
            }
            val action = snackbarHostState.showSnackbar(
                message = msg,
                actionLabel = if (savedCert?.savedUri != null) "Buka" else null,
                duration = SnackbarDuration.Long
            )
            if (action == SnackbarResult.ActionPerformed && savedCert != null) {
                openSavedPdf(savedCert)
            }
            onClearFeedback()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            DeventraNavyTopBar(
                title = "Kelola Sertifikat",
                onBackClick = onBackClick,
                trailingIcon = Icons.Outlined.Notifications,
                trailingContentDescription = "Notifikasi",
                onTrailingClick = onNotificationClick
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(vertical = spacing.spaceMd),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            // Kartu Template Sertifikat
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.margin)
                        .clip(DeventraShapes.Card)
                        .background(DeventraColors.SurfaceContainerLowest)
                        .border(
                            width = DeventraThemeTokens.dimensions.borderWidth,
                            color = DeventraColors.OutlineVariant,
                            shape = DeventraShapes.Card
                        )
                        .padding(spacing.spaceMd),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Template Sertifikat",
                            style = DeventraThemeTokens.typography.h3,
                            color = DeventraColors.DeepNavy
                        )
                        DeventraStatusBadge(
                            text = "Aktif",
                            containerColor = DeventraColors.PrimaryFixed,
                            contentColor = DeventraColors.DeepNavy
                        )
                    }

                    // Miniatur Bingkai Resmi
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(DeventraShapes.Card)
                            .background(DeventraColors.Background)
                            .border(1.5.dp, DeventraColors.DeepNavy, DeventraShapes.Card)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DeventraCrestLogo(size = 22.dp)
                                Column {
                                    Text(
                                        text = "Universitas Islam Indonesia",
                                        style = DeventraThemeTokens.typography.labelMd,
                                        color = DeventraColors.DeepNavy
                                    )
                                    Text(
                                        text = "Deventra Ecosystem • QR Terverifikasi",
                                        style = DeventraThemeTokens.typography.caption,
                                        color = DeventraColors.OnSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Outlined.Verified,
                                contentDescription = null,
                                tint = DeventraColors.MutedGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        HorizontalDivider(color = DeventraColors.MutedGold.copy(alpha = 0.5f))
                        Text(
                            text = "E-SERTIFIKAT KEIKUTSERTAAN",
                            style = DeventraThemeTokens.typography.caption.copy(fontWeight = FontWeight.Bold),
                            color = DeventraColors.MutedGold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = uiState.event.title,
                            style = DeventraThemeTokens.typography.labelLg,
                            color = DeventraColors.DeepNavy,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    DeventraSecondaryButton(
                        text = "Pratinjau Template",
                        leadingIcon = Icons.Outlined.Visibility,
                        onClick = onOpenTemplatePreview
                    )
                }
            }

            // Kartu Pengaturan Kelayakan & Terbitkan Semua
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.margin)
                        .clip(DeventraShapes.Card)
                        .background(DeventraColors.SurfaceContainerLowest)
                        .border(
                            width = DeventraThemeTokens.dimensions.borderWidth,
                            color = DeventraColors.OutlineVariant,
                            shape = DeventraShapes.Card
                        )
                        .padding(spacing.spaceMd),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(DeventraShapes.Control)
                                .background(DeventraColors.PrimaryFixed),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FactCheck,
                                contentDescription = null,
                                tint = DeventraColors.DeepNavy,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${uiState.eligibleCount} Peserta Memenuhi Syarat",
                                style = DeventraThemeTokens.typography.h3,
                                color = DeventraColors.DeepNavy
                            )
                            Text(
                                text = if (uiState.requireCheckIn) {
                                    "Berdasarkan data presensi check-in yang valid pada kegiatan ini."
                                } else {
                                    "Semua peserta terdaftar aktif memenuhi syarat penerbitan."
                                },
                                style = DeventraThemeTokens.typography.caption,
                                color = DeventraColors.OnSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(color = DeventraColors.OutlineVariant.copy(alpha = 0.6f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Wajib Sudah Check-in (Hadir)",
                                style = DeventraThemeTokens.typography.labelLg,
                                color = DeventraColors.OnSurface
                            )
                            Text(
                                text = "Hanya peserta berstatus hadir yang dapat diterbitkan sertifikatnya",
                                style = DeventraThemeTokens.typography.caption,
                                color = DeventraColors.OnSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = uiState.requireCheckIn,
                            onCheckedChange = onToggleRequireCheckIn,
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = DeventraColors.DeepNavy,
                                checkedThumbColor = DeventraColors.OnPrimary
                            )
                        )
                    }

                    DeventraPrimaryButton(
                        text = "Terbitkan Semua Sertifikat",
                        leadingIcon = Icons.Outlined.WorkspacePremium,
                        enabled = uiState.eligibleCount > 0,
                        onClick = onIssueAllEligible
                    )
                }
            }

            // Header Daftar Peserta
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.margin),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daftar Peserta",
                        style = DeventraThemeTokens.typography.h3,
                        color = DeventraColors.DeepNavy
                    )
                    Text(
                        text = "${uiState.eligibleCount} memenuhi syarat",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant
                    )
                }
            }

            items(uiState.rows, key = { it.ticket.id }) { row ->
                CertificateEligibilityRowCard(
                    row = row,
                    isExporting = uiState.isExportingPdf,
                    onIssueClick = { onIssueForTicket(row.ticket.id) },
                    onGeneratePdfClick = { row.issuedCertificate?.let(::generateRealPdf) },
                    onOpenSavedPdfClick = { row.issuedCertificate?.let(::openSavedPdf) },
                    modifier = Modifier.padding(horizontal = spacing.margin)
                )
            }

            item { Spacer(modifier = Modifier.height(spacing.spaceSm)) }
        }
    }

    if (uiState.showTemplatePreview) {
        AlertDialog(
            onDismissRequest = onCloseTemplatePreview,
            containerColor = DeventraColors.SurfaceContainerLowest,
            title = {
                Text(
                    text = "Pratinjau Template Resmi",
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.DeepNavy
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Setiap sertifikat diterbitkan dengan nomor unik (NO. XXXX/CERT-DEV/UII/2025), bingkai Deep Navy & Muted Gold, serta kode QR verifikasi standar ZXing di halaman PDF A4 Landscape.",
                        style = DeventraThemeTokens.typography.bodyMd,
                        color = DeventraColors.OnSurfaceVariant
                    )
                    Text(
                        text = "Acara: ${uiState.event.title}\nPenyelenggara: ${uiState.event.organizer}\nKredit: ${uiState.event.skpPoints}",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.DeepNavy
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onCloseTemplatePreview) {
                    Text("Tutup", color = DeventraColors.DeepNavy, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    val openedUri = uiState.openedPdfUri
    val openedTitle = uiState.openedPdfTitle
    if (openedUri != null && openedTitle != null) {
        SavedCertificatePdfDialog(
            pdfUri = openedUri,
            title = openedTitle,
            onDismiss = onCloseSavedPdfViewer
        )
    }
}

@Composable
private fun CertificateEligibilityRowCard(
    row: EligibleParticipantCertRow,
    isExporting: Boolean,
    onIssueClick: () -> Unit,
    onGeneratePdfClick: () -> Unit,
    onOpenSavedPdfClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ticket = row.ticket
    val cert = row.issuedCertificate
    val attended = ticket.status == TicketStatus.SUDAH_CHECK_IN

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
            .padding(DeventraThemeTokens.spacing.spaceMd),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "${ticket.participantName} (${ticket.participantNim})",
                style = DeventraThemeTokens.typography.labelLg,
                color = DeventraColors.OnSurface
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (attended) "Status: Hadir" else "Status: Belum Hadir",
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.OnSurfaceVariant
                )
                when {
                    cert != null -> DeventraSemanticBadge(
                        text = "Diterbitkan",
                        tone = SemanticTone.INFO
                    )
                    row.isEligible -> DeventraSemanticBadge(
                        text = "Siap Terbit",
                        tone = SemanticTone.WARNING
                    )
                    else -> DeventraSemanticBadge(
                        text = "Belum Layak",
                        tone = SemanticTone.ERROR
                    )
                }
            }

            if (cert != null) {
                Text(
                    text = cert.certificateNumber,
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.Secondary
                )
            }
        }

        when {
            cert != null && !cert.savedUri.isNullOrBlank() -> {
                IconButton(
                    onClick = onOpenSavedPdfClick,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(DeventraShapes.Control)
                        .background(DeventraColors.DeepNavy)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = "Buka PDF",
                        tint = DeventraColors.OnPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            cert != null -> {
                IconButton(
                    onClick = onGeneratePdfClick,
                    enabled = !isExporting,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(DeventraShapes.Control)
                        .border(
                            width = DeventraThemeTokens.dimensions.borderWidth,
                            color = DeventraColors.OutlineVariant,
                            shape = DeventraShapes.Control
                        )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Download,
                        contentDescription = "Buat & Unduh PDF",
                        tint = DeventraColors.DeepNavy,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            else -> {
                Button(
                    onClick = onIssueClick,
                    enabled = row.isEligible,
                    shape = DeventraShapes.Control,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeventraColors.DeepNavy,
                        contentColor = DeventraColors.OnPrimary,
                        disabledContainerColor = DeventraColors.SurfaceContainerHigh,
                        disabledContentColor = DeventraColors.OnSurfaceVariant
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Terbitkan",
                        style = DeventraThemeTokens.typography.labelMd
                    )
                }
            }
        }
    }
}
