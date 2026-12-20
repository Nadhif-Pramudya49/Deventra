package com.deventra.feature.admin.review

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraGoldHighlightBadge
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.DeventraTextField
import com.deventra.core.components.ParticipantInitialAvatar
import com.deventra.core.components.SemanticTone
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.OrganizerVerificationStatus

@Composable
fun DetailVerifikasiPanitiaScreen(
    uiState: DetailVerifikasiPanitiaUiState,
    onRejectionReasonChange: (String) -> Unit,
    onApproveClick: (String) -> Unit,
    onRejectClick: (String) -> Unit,
    onClearFeedback: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    val app = uiState.application
    var showDocPreview by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    DeventraStatusBarIconEffect(
        lightIcons = true,
        lightNavigationIcons = false
    )

    LaunchedEffect(uiState.feedbackMessage) {
        uiState.feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearFeedback()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            DeventraNavyTopBar(
                title = "Detail Verifikasi Panitia",
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            if (app != null && app.status == OrganizerVerificationStatus.MENUNGGU) {
                Surface(
                    color = DeventraColors.SurfaceContainerLowest,
                    shadowElevation = DeventraThemeTokens.elevation.bottomBar
                ) {
                    Column {
                        HorizontalDivider(color = DeventraColors.SurfaceContainerHigh)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = spacing.margin, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onRejectClick(app.id) },
                                modifier = Modifier
                                    .weight(0.78f)
                                    .height(DeventraThemeTokens.dimensions.buttonHeight),
                                shape = DeventraShapes.Control,
                                border = BorderStroke(1.dp, DeventraColors.Error),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = DeventraColors.Error
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = "Tolak",
                                    style = DeventraThemeTokens.typography.labelMd,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Button(
                                onClick = { onApproveClick(app.id) },
                                modifier = Modifier
                                    .weight(1.38f)
                                    .height(DeventraThemeTokens.dimensions.buttonHeight),
                                shape = DeventraShapes.Control,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DeventraColors.NavyDeep,
                                    contentColor = DeventraColors.OnPrimary
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = "Setujui Panitia",
                                    style = DeventraThemeTokens.typography.labelMd,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (app == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Data permohonan tidak ditemukan.",
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = DeventraColors.OnSurfaceVariant
                )
            }
        } else {
            val (badgeText, badgeTone) = when (app.status) {
                OrganizerVerificationStatus.MENUNGGU -> "Menunggu Tinjauan" to SemanticTone.WARNING
                OrganizerVerificationStatus.TERVERIFIKASI -> "Terverifikasi" to SemanticTone.SUCCESS
                OrganizerVerificationStatus.DITOLAK -> "Ditolak" to SemanticTone.ERROR
                OrganizerVerificationStatus.BELUM_MENGAJUKAN -> "Belum Mengajukan" to SemanticTone.INFO
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding(),
                contentPadding = PaddingValues(spacing.margin),
                verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
            ) {
                item {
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
                        ParticipantInitialAvatar(
                            fullName = app.applicantName,
                            isCheckedIn = app.status == OrganizerVerificationStatus.TERVERIFIKASI
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.applicantName,
                                style = DeventraThemeTokens.typography.h2,
                                color = DeventraColors.NavyDeep
                            )
                            Text(
                                text = app.organizationName,
                                style = DeventraThemeTokens.typography.labelMd,
                                color = DeventraColors.Secondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            DeventraSemanticBadge(text = badgeText, tone = badgeTone)
                        }
                    }
                }

                item {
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
                        DeventraGoldAccentSectionHeader(title = "Informasi Mahasiswa")
                        DetailKeyValue("NIM Mahasiswa", app.applicantNim)
                        DetailKeyValue("Email UII", app.applicantEmail)
                        DetailKeyValue("Fakultas / Unit", app.faculty)
                        DetailKeyValue("Organisasi", app.organizationName)
                        DetailKeyValue("Jabatan", app.position)
                        DetailKeyValue("Catatan Pengaju", app.notes)
                    }
                }

                item {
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
                        DeventraGoldAccentSectionHeader(title = "Bukti Verifikasi")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(DeventraShapes.Control)
                                .background(DeventraColors.SurfaceContainerLow)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PictureAsPdf,
                                contentDescription = null,
                                tint = DeventraColors.Error,
                                modifier = Modifier.size(28.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.documentFileName,
                                    style = DeventraThemeTokens.typography.labelMd,
                                    color = DeventraColors.OnSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Dokumen PDF Terlampir • Terverifikasi format",
                                    style = DeventraThemeTokens.typography.caption,
                                    color = DeventraColors.OnSurfaceVariant
                                )
                            }
                            OutlinedButton(
                                onClick = { showDocPreview = true },
                                modifier = Modifier.heightIn(min = 48.dp),
                                shape = DeventraShapes.Control,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Visibility,
                                    contentDescription = null,
                                    tint = DeventraColors.NavyDeep,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(4.dp))
                                Text(
                                    text = "Pratinjau",
                                    style = DeventraThemeTokens.typography.labelMd,
                                    color = DeventraColors.NavyDeep
                                )
                            }
                        }
                    }
                }

                item {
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DeventraGoldAccentSectionHeader(title = "Riwayat Verifikasi")
                        DetailKeyValue("Diajukan Pada", app.submittedAt)
                        if (app.reviewedAt != null && app.reviewedBy != null) {
                            DetailKeyValue("Ditinjau Oleh", "${app.reviewedBy} (${app.reviewedAt})")
                        }
                        if (!app.rejectionReason.isNullOrBlank()) {
                            DetailKeyValue("Alasan Penolakan", app.rejectionReason)
                        }
                    }
                }

                if (app.status == OrganizerVerificationStatus.MENUNGGU) {
                    item {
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
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DeventraGoldAccentSectionHeader(
                                title = "Keputusan Admin",
                                badgeText = "Tinjauan"
                            )
                            DeventraTextField(
                                value = uiState.rejectionReason,
                                onValueChange = onRejectionReasonChange,
                                label = "Alasan Penolakan (Wajib diisi jika menolak)",
                                placeholder = "Contoh: Lampirkan SK Dekan atau surat tugas resmi terbaru...",
                                leadingIcon = Icons.Rounded.Description,
                                errorMessage = uiState.reasonError,
                                imeAction = ImeAction.Done
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }

    if (showDocPreview && app != null) {
        AlertDialog(
            onDismissRequest = { showDocPreview = false },
            containerColor = DeventraColors.SurfaceContainerLowest,
            title = {
                Text(
                    text = app.documentFileName,
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.NavyDeep
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DeventraGoldHighlightBadge(text = "Dokumen Verifikasi UII")
                    Text(
                        text = app.documentSummary,
                        style = DeventraThemeTokens.typography.bodyMd,
                        color = DeventraColors.OnSurface
                    )
                    Text(
                        text = "Pemohon: ${app.applicantName} (${app.applicantNim})\nOrganisasi: ${app.organizationName} • ${app.position}",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showDocPreview = false }) {
                    Text(
                        text = "Tutup Pratinjau",
                        color = DeventraColors.NavyDeep,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }
}

@Composable
internal fun DetailKeyValue(
    label: String,
    value: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = DeventraThemeTokens.typography.caption,
            color = DeventraColors.OnSurfaceVariant
        )
        Text(
            text = value,
            style = DeventraThemeTokens.typography.bodyMd.copy(fontWeight = FontWeight.Medium),
            color = DeventraColors.OnSurface
        )
    }
}
