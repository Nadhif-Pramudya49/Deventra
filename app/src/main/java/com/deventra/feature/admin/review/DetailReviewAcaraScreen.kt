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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraEventImage
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraGoldHighlightBadge
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBadge
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.DeventraTextField
import com.deventra.core.components.SemanticTone
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.EventPublishStatus

@Composable
fun DetailReviewAcaraScreen(
    uiState: DetailReviewAcaraUiState,
    onNotesChange: (String) -> Unit,
    onApproveClick: (String) -> Unit,
    onRejectClick: (String) -> Unit,
    onClearFeedback: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    val event = uiState.event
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
                title = "Detail Tinjauan Acara",
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            if (event != null && !event.isCompleted &&
                event.publishStatus != EventPublishStatus.DIPUBLIKASIKAN
            ) {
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
                                onClick = { onRejectClick(event.id) },
                                modifier = Modifier
                                    .weight(0.75f)
                                    .height(DeventraThemeTokens.dimensions.buttonHeight),
                                shape = DeventraShapes.Control,
                                border = BorderStroke(1.dp, DeventraColors.Error),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = DeventraColors.Error
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.size(4.dp))
                                Text(
                                    text = "Tolak",
                                    style = DeventraThemeTokens.typography.labelMd,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Button(
                                onClick = { onApproveClick(event.id) },
                                modifier = Modifier
                                    .weight(1.45f)
                                    .height(DeventraThemeTokens.dimensions.buttonHeight),
                                shape = DeventraShapes.Control,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DeventraColors.NavyDeep,
                                    contentColor = DeventraColors.OnPrimary
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = "Setujui & Publikasikan",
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
        if (event == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Data acara tidak ditemukan.",
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = DeventraColors.OnSurfaceVariant
                )
            }
        } else {
            val (statusLabel, statusTone) = when (event.publishStatus) {
                EventPublishStatus.MENUNGGU_TINJAUAN -> "Menunggu Tinjauan" to SemanticTone.WARNING
                EventPublishStatus.DIPUBLIKASIKAN -> "Dipublikasikan" to SemanticTone.SUCCESS
                EventPublishStatus.DITOLAK -> "Ditolak" to SemanticTone.ERROR
                EventPublishStatus.SELESAI -> "Selesai" to SemanticTone.INFO
                EventPublishStatus.DRAF -> "Draf" to SemanticTone.INFO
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
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(DeventraShapes.Card)
                    ) {
                        DeventraEventImage(
                            posterUrl = event.posterUrl,
                            localImageRes = event.localImageRes,
                            contentDescription = event.title,
                            modifier = Modifier.fillMaxSize()
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            DeventraStatusBadge(
                                text = event.category.label,
                                containerColor = DeventraColors.NavyDeep,
                                contentColor = Color.White
                            )
                            DeventraSemanticBadge(text = statusLabel, tone = statusTone)
                        }
                    }
                }

                item {
                    Text(
                        text = event.title,
                        style = DeventraThemeTokens.typography.h1,
                        color = DeventraColors.NavyDeep
                    )
                }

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
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(DeventraShapes.Control)
                                .background(DeventraColors.GoldCream),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = DeventraColors.NavyDeep,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = event.organizer,
                                style = DeventraThemeTokens.typography.labelLg,
                                color = DeventraColors.OnSurface
                            )
                            Text(
                                text = if (uiState.organizerVerified) {
                                    "Penyelenggara Terverifikasi UII"
                                } else {
                                    "Menunggu verifikasi penyelenggara"
                                },
                                style = DeventraThemeTokens.typography.caption,
                                color = if (uiState.organizerVerified) {
                                    DeventraColors.Success
                                } else {
                                    DeventraColors.Warning
                                }
                            )
                        }
                        DeventraGoldHighlightBadge(text = "Tinjauan Admin")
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
                        DeventraGoldAccentSectionHeader(title = "Jadwal, Lokasi & Kuota")
                        DetailKeyValue("Waktu Pelaksanaan", event.dateTime)
                        DetailKeyValue("Lokasi Kegiatan", event.location)
                        DetailKeyValue("Kuota Peserta", "${event.registeredCount} / ${event.totalQuota} Peserta")
                        DetailKeyValue("Batas Pendaftaran", event.registrationDeadline)
                        DetailKeyValue("Diajukan Pada", event.submittedAt)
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
                        DeventraGoldAccentSectionHeader(title = "Deskripsi Acara")
                        Text(
                            text = event.description.ifBlank { "Belum ada deskripsi rinci yang disertakan." },
                            style = DeventraThemeTokens.typography.bodyMd,
                            color = DeventraColors.OnSurfaceVariant
                        )
                    }
                }

                if (event.moderatedBy != null || event.moderationNotes.isNotBlank()) {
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
                            DeventraGoldAccentSectionHeader(title = "Riwayat Moderasi")
                            if (event.moderatedBy != null) {
                                DetailKeyValue(
                                    "Dimoderasi Oleh",
                                    "${event.moderatedBy} (${event.moderatedAt.orEmpty()})"
                                )
                            }
                            if (event.moderationNotes.isNotBlank()) {
                                DetailKeyValue("Catatan / Alasan Moderasi", event.moderationNotes)
                            }
                        }
                    }
                }

                if (!event.isCompleted && event.publishStatus != EventPublishStatus.DIPUBLIKASIKAN) {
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
                            DeventraTextField(
                                value = uiState.moderationNotesInput,
                                onValueChange = onNotesChange,
                                label = "Keputusan & Catatan Moderasi (Wajib diisi jika menolak)",
                                placeholder = "Tuliskan alasan penolakan atau catatan verifikasi...",
                                leadingIcon = Icons.Rounded.Description,
                                errorMessage = uiState.notesError,
                                imeAction = ImeAction.Done
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}
