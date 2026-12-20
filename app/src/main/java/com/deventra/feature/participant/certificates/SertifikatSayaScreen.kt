package com.deventra.feature.participant.certificates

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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.net.toUri
import com.deventra.core.components.DeventraCrestLogo
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraGoldHighlightBadge
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraSecondaryButton
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.SavedCertificatePdfDialog
import com.deventra.core.components.SemanticTone
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.core.pdf.CertificatePdfManager
import com.deventra.data.model.CertificateItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SertifikatSayaScreen(
    uiState: SertifikatUiState,
    onPreviewClick: (String) -> Unit,
    onClosePreview: () -> Unit,
    onDownloadPdfClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onStartPdfExport: (certificateId: String) -> CertificateItem? = { null },
    onPdfSaved: (certificateId: String, savedUri: String, displayPath: String, byteSize: Long) -> Unit = { _, _, _, _ -> },
    onPdfError: (String) -> Unit = {},
    onOpenSavedPdfViewer: (Uri, String) -> Unit = { _, _ -> },
    onCloseSavedPdfViewer: () -> Unit = {},
    onClearDownloadFeedback: () -> Unit,
    onBackClick: () -> Unit
) {
    val spacing = DeventraThemeTokens.spacing
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    DeventraStatusBarIconEffect(lightIcons = true)

    fun handleSaveAndVerifyPdf(cert: CertificateItem) {
        if (uiState.isExportingPdf) return
        val ownedCert = onStartPdfExport(cert.id) ?: return
        coroutineScope.launch {
            val result = withContext(Dispatchers.IO) {
                CertificatePdfManager.generateAndSavePdf(context, ownedCert)
            }
            result.onSuccess { saved ->
                onPdfSaved(
                    ownedCert.id,
                    saved.uri.toString(),
                    saved.displayPath,
                    saved.byteSize
                )
            }.onFailure { err ->
                onPdfError("Gagal menyimpan PDF: ${err.message ?: "kesalahan penyimpanan"}")
            }
        }
    }

    fun handleOpenSavedPdf(cert: CertificateItem) {
        val uriString = cert.savedUri ?: return
        val uri = runCatching { uriString.toUri() }.getOrNull() ?: return
        onOpenSavedPdfViewer(uri, cert.pdfFileName)
    }

    LaunchedEffect(uiState.downloadFeedback) {
        val msg = uiState.downloadFeedback
        if (!msg.isNullOrBlank()) {
            val targetCert = uiState.lastSavedCertificateId?.let { id ->
                uiState.certificates.firstOrNull { it.id == id }
            }
            val result = snackbarHostState.showSnackbar(
                message = msg,
                actionLabel = if (targetCert?.savedUri != null) "Buka" else null,
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed && targetCert != null) {
                handleOpenSavedPdf(targetCert)
            }
            onClearDownloadFeedback()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            DeventraNavyTopBar(
                title = "Sertifikat Saya",
                onBackClick = onBackClick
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
            // Banner Deep Navy Portofolio Akademik UII
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.margin)
                        .clip(DeventraShapes.Card)
                        .background(
                            Brush.horizontalGradient(
                                listOf(DeventraColors.NavyDeep, DeventraColors.NavyDark)
                            )
                        )
                        .padding(spacing.spaceMd),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Portofolio Akademik UII",
                            style = DeventraThemeTokens.typography.caption.copy(fontWeight = FontWeight.SemiBold),
                            color = DeventraColors.GoldCream
                        )
                        Text(
                            text = "${uiState.certificates.size} Sertifikat Tersedia",
                            style = DeventraThemeTokens.typography.h2,
                            color = Color.White
                        )
                        Text(
                            text = "Terverifikasi sistem presensi kegiatan Deventra UII",
                            style = DeventraThemeTokens.typography.caption,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = DeventraColors.GoldMuted,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            item {
                DeventraGoldAccentSectionHeader(
                    title = "Daftar E-Sertifikat",
                    badgeText = "${uiState.certificates.size} dokumen",
                    modifier = Modifier.padding(horizontal = spacing.margin)
                )
            }

            items(uiState.certificates, key = { it.id }) { cert ->
                CertificateCard(
                    certificate = cert,
                    isExporting = uiState.isExportingPdf,
                    onPreviewClick = { onPreviewClick(cert.id) },
                    onDownloadClick = { handleSaveAndVerifyPdf(cert) },
                    onOpenSavedPdfClick = { handleOpenSavedPdf(cert) },
                    modifier = Modifier.padding(horizontal = spacing.margin)
                )
            }

            item { Spacer(modifier = Modifier.height(spacing.spaceSm)) }
        }
    }

    uiState.previewCertificate?.let { previewCert ->
        CertificatePreviewModal(
            certificate = previewCert,
            onDownloadClick = { handleSaveAndVerifyPdf(previewCert) },
            onOpenSavedPdfClick = { handleOpenSavedPdf(previewCert) },
            onDismiss = onClosePreview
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
private fun CertificateCard(
    certificate: CertificateItem,
    isExporting: Boolean,
    onPreviewClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onOpenSavedPdfClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    val hasSavedPdf = !certificate.savedUri.isNullOrBlank()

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
            .padding(spacing.spaceMd),
        verticalArrangement = Arrangement.spacedBy(spacing.spaceSm)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DeventraSemanticBadge(
                    text = "Tersedia",
                    tone = SemanticTone.SUCCESS
                )
                if (certificate.isDownloaded) {
                    DeventraSemanticBadge(
                        text = if (hasSavedPdf) "PDF Tersimpan" else "PDF Terunduh",
                        tone = SemanticTone.INFO
                    )
                }
            }
            DeventraGoldHighlightBadge(text = certificate.facultySkpLabel)
        }

        Text(
            text = certificate.eventTitle,
            style = DeventraThemeTokens.typography.h3,
            color = DeventraColors.NavyDeep
        )

        Text(
            text = "Diterbitkan oleh ${certificate.organizer} • ${certificate.issueDate}",
            style = DeventraThemeTokens.typography.caption,
            color = DeventraColors.OnSurfaceVariant
        )

        Text(
            text = certificate.certificateNumber,
            style = DeventraThemeTokens.typography.labelMd,
            color = DeventraColors.Secondary
        )

        if (!certificate.savedDisplayPath.isNullOrBlank()) {
            Text(
                text = "Lokasi file: ${certificate.savedDisplayPath}",
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.Success
            )
        }

        HorizontalDivider(
            thickness = DeventraThemeTokens.dimensions.borderWidth,
            color = DeventraColors.OutlineVariant.copy(alpha = 0.65f)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)
        ) {
            DeventraSecondaryButton(
                text = "Pratinjau",
                leadingIcon = Icons.Rounded.Visibility,
                onClick = onPreviewClick,
                modifier = Modifier.weight(1f)
            )
            if (hasSavedPdf) {
                DeventraPrimaryButton(
                    text = "Buka PDF",
                    leadingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                    onClick = onOpenSavedPdfClick,
                    modifier = Modifier.weight(1f)
                )
            } else {
                DeventraPrimaryButton(
                    text = if (isExporting) "Menyimpan..." else "Unduh PDF",
                    leadingIcon = Icons.Rounded.Download,
                    enabled = !isExporting,
                    onClick = onDownloadClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CertificatePreviewModal(
    certificate: CertificateItem,
    onDownloadClick: () -> Unit,
    onOpenSavedPdfClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val spacing = DeventraThemeTokens.spacing
    val hasSavedPdf = !certificate.savedUri.isNullOrBlank()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.margin)
                .clip(DeventraShapes.Large)
                .background(DeventraColors.SurfaceContainerLowest)
                .border(
                    width = DeventraThemeTokens.dimensions.borderWidth,
                    color = DeventraColors.OutlineVariant,
                    shape = DeventraShapes.Large
                )
                .padding(spacing.spaceMd),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            // Bingkai resmi Sertifikat UII
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(DeventraShapes.Card)
                    .background(DeventraColors.Background)
                    .border(2.dp, DeventraColors.DeepNavy, DeventraShapes.Card)
                    .padding(6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, DeventraColors.MutedGold, DeventraShapes.Medium)
                        .padding(spacing.spaceMd),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DeventraCrestLogo(size = 24.dp)
                        Text(
                            text = "UNIVERSITAS ISLAM INDONESIA",
                            style = DeventraThemeTokens.typography.caption.copy(fontWeight = FontWeight.Bold),
                            color = DeventraColors.DeepNavy
                        )
                    }

                    Text(
                        text = "E-SERTIFIKAT KEIKUTSERTAAN",
                        style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
                        color = DeventraColors.MutedGold
                    )

                    Text(
                        text = certificate.certificateNumber,
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant
                    )

                    HorizontalDivider(
                        color = DeventraColors.MutedGold.copy(alpha = 0.6f),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Text(
                        text = "Diberikan kepada:",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant
                    )
                    Text(
                        text = certificate.recipientName,
                        style = DeventraThemeTokens.typography.h2,
                        color = DeventraColors.DeepNavy,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "NIM ${certificate.recipientNim}",
                        style = DeventraThemeTokens.typography.labelMd,
                        color = DeventraColors.Secondary
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "Sebagai Peserta dalam kegiatan:",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant
                    )
                    Text(
                        text = certificate.eventTitle,
                        style = DeventraThemeTokens.typography.h3,
                        color = DeventraColors.OnSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${certificate.organizer} • ${certificate.facultySkpLabel}",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Yogyakarta, ${certificate.issueDate}",
                        style = DeventraThemeTokens.typography.caption.copy(fontWeight = FontWeight.Medium),
                        color = DeventraColors.DeepNavy
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)
            ) {
                DeventraSecondaryButton(
                    text = "Tutup",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                )
                if (hasSavedPdf) {
                    DeventraPrimaryButton(
                        text = "Buka PDF",
                        leadingIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                        onClick = onOpenSavedPdfClick,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    DeventraPrimaryButton(
                        text = "Unduh PDF",
                        leadingIcon = Icons.Rounded.Download,
                        onClick = onDownloadClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
