package com.deventra.feature.organizer.participants

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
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
import android.content.Context
import android.net.Uri
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraCategoryChip
import com.deventra.core.components.DeventraFilterChipDropdown
import com.deventra.core.components.DeventraGoldHighlightBadge
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraOrganizerBottomBar
import com.deventra.core.components.DeventraSearchBar
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.OrganizerNavTab
import com.deventra.core.components.ParticipantInitialAvatar
import com.deventra.core.components.SavedCertificatePdfDialog
import com.deventra.core.components.SemanticTone
import com.deventra.core.components.deventraGlassSource
import com.deventra.core.components.plusBottom
import com.deventra.core.components.rememberDeventraGlassState
import com.deventra.core.components.withoutBottom
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.core.export.DeventraAttendeeExporter
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.TicketStatus

@Composable
fun DaftarPesertaScreen(
    uiState: DaftarPesertaUiState,
    showEventSwitcher: Boolean,
    onEventSelected: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onFilterSelected: (AttendeeFilter) -> Unit,
    onExportClick: (Context) -> Unit,
    onClearFeedback: () -> Unit,
    onBackClick: () -> Unit,
    onBottomTabSelected: (OrganizerNavTab) -> Unit,
    modifier: Modifier = Modifier,
    onScanClick: (() -> Unit)? = null,
    onExportExcelClick: (Context) -> Unit = {},
    onExportPdfClick: (Context) -> Unit = {}
) {
    val spacing = DeventraThemeTokens.spacing
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showExportFormatDialog by remember { mutableStateOf(false) }
    var previewPdfUri by remember { mutableStateOf<Uri?>(null) }
    var previewPdfTitle by remember { mutableStateOf<String?>(null) }
    DeventraStatusBarIconEffect(lightIcons = true)

    LaunchedEffect(uiState.exportFeedback) {
        val message = uiState.exportFeedback
        if (!message.isNullOrBlank()) {
            val exported = uiState.lastExportedFile
            val action = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = if (exported != null) "Buka" else null,
                duration = SnackbarDuration.Long
            )
            if (action == SnackbarResult.ActionPerformed && exported != null) {
                if (exported.isPdf) {
                    previewPdfUri = exported.uri
                    previewPdfTitle = exported.fileName
                } else {
                    DeventraAttendeeExporter.tryOpenExportedFile(context, exported.uri, exported.mimeType)
                }
            }
            onClearFeedback()
        }
    }

    val glass = rememberDeventraGlassState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            DeventraNavyTopBar(
                title = "Daftar Peserta",
                onBackClick = onBackClick,
                trailingIcon = Icons.Rounded.Download,
                trailingContentDescription = "Unduh Daftar Peserta",
                onTrailingClick = { showExportFormatDialog = true }
            )
        },
        bottomBar = {
            DeventraOrganizerBottomBar(
                glassState = glass,
                selectedTab = OrganizerNavTab.PESERTA,
                onTabSelected = onBottomTabSelected,
                onScanClick = onScanClick
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding.withoutBottom())
                .deventraGlassSource(glass),
            contentPadding = PaddingValues(vertical = spacing.spaceMd).plusBottom(innerPadding.calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            // Subheader Acara Aktif
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeventraColors.SurfaceContainerLowest)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.margin, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.EventNote,
                                contentDescription = null,
                                tint = DeventraColors.NavyDeep,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = uiState.activeEvent.title,
                                style = DeventraThemeTokens.typography.labelLg,
                                color = DeventraColors.NavyDeep,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        DeventraGoldHighlightBadge(
                            text = "${uiState.totalRegistered} Peserta",
                            leadingIcon = Icons.Rounded.Groups
                        )
                    }
                    HorizontalDivider(color = DeventraColors.OutlineVariant)
                }
            }

            if (showEventSwitcher && uiState.organizerEvents.size > 1) {
                item {
                    DeventraFilterChipDropdown(
                        selectedValue = uiState.activeEvent.title,
                        options = uiState.organizerEvents.map { it.title },
                        onSelected = { selectedTitle ->
                            uiState.organizerEvents.firstOrNull { it.title == selectedTitle }
                                ?.let { onEventSelected(it.id) }
                        },
                        isActiveFilter = true,
                        modifier = Modifier.padding(horizontal = spacing.margin)
                    )
                }
            }

            item {
                DeventraSearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = onSearchQueryChange,
                    placeholder = "Cari nama mahasiswa atau NIM...",
                    modifier = Modifier.padding(horizontal = spacing.margin)
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = spacing.margin),
                    horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                ) {
                    items(AttendeeFilter.entries, key = { it.name }) { filter ->
                        val count = when (filter) {
                            AttendeeFilter.SEMUA -> uiState.totalRegistered
                            AttendeeFilter.SUDAH_CHECK_IN -> uiState.checkedInCount
                            AttendeeFilter.BELUM_CHECK_IN -> uiState.notCheckedInCount
                        }
                        DeventraCategoryChip(
                            label = "${filter.label} ($count)",
                            selected = filter == uiState.selectedFilter,
                            onClick = { onFilterSelected(filter) }
                        )
                    }
                }
            }

            if (uiState.filteredAttendees.isEmpty()) {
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
                            .padding(spacing.spaceLg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Groups,
                            contentDescription = null,
                            tint = DeventraColors.Secondary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "Tidak ada peserta yang sesuai filter",
                            style = DeventraThemeTokens.typography.h3,
                            color = DeventraColors.OnSurface
                        )
                    }
                }
            } else {
                items(uiState.filteredAttendees, key = { it.id }) { ticket ->
                    AttendeeRowCard(
                        ticket = ticket,
                        modifier = Modifier.padding(horizontal = spacing.margin)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(spacing.spaceSm)) }
        }
    }

    if (showExportFormatDialog) {
        AlertDialog(
            onDismissRequest = { showExportFormatDialog = false },
            containerColor = DeventraColors.SurfaceContainerLowest,
            title = {
                Text(
                    text = "Unduh Daftar Peserta",
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.NavyDeep
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Pilih format template laporan untuk ${uiState.filteredAttendees.size} peserta \"${uiState.activeEvent.title}\":",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant
                    )
                    ExportFormatOptionRow(
                        icon = Icons.Rounded.TableChart,
                        title = "Excel (.xlsx)",
                        subtitle = "Template tabel spreadsheet ber-kop Deventra UII, siap diolah di Excel / Sheets.",
                        onClick = {
                            showExportFormatDialog = false
                            onExportExcelClick(context)
                        }
                    )
                    ExportFormatOptionRow(
                        icon = Icons.Rounded.PictureAsPdf,
                        title = "PDF (.pdf)",
                        subtitle = "Laporan resmi A4 Portrait ber-kop, KPI presensi, dan tabel siap cetak.",
                        onClick = {
                            showExportFormatDialog = false
                            onExportPdfClick(context)
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportFormatDialog = false }) {
                    Text("Batal", color = DeventraColors.OnSurfaceVariant)
                }
            },
            confirmButton = {}
        )
    }

    val uriToShow = previewPdfUri
    val titleToShow = previewPdfTitle
    if (uriToShow != null && titleToShow != null) {
        SavedCertificatePdfDialog(
            pdfUri = uriToShow,
            title = titleToShow,
            onDismiss = {
                previewPdfUri = null
                previewPdfTitle = null
            }
        )
    }
}

@Composable
private fun ExportFormatOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DeventraShapes.Card)
            .background(DeventraColors.Background)
            .border(
                width = DeventraThemeTokens.dimensions.borderWidth,
                color = DeventraColors.OutlineVariant,
                shape = DeventraShapes.Card
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(DeventraShapes.Control)
                .background(DeventraColors.GoldCream),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DeventraColors.NavyDeep,
                modifier = Modifier.size(22.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = DeventraThemeTokens.typography.labelLg.copy(fontWeight = FontWeight.Bold),
                color = DeventraColors.NavyDeep
            )
            Text(
                text = subtitle,
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )
        }
    }
}

@Composable
private fun AttendeeRowCard(
    ticket: DigitalTicket,
    modifier: Modifier = Modifier
) {
    val isCheckedIn = ticket.status == TicketStatus.SUDAH_CHECK_IN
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
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ParticipantInitialAvatar(
            fullName = ticket.participantName,
            isCheckedIn = isCheckedIn
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = ticket.participantName,
                style = DeventraThemeTokens.typography.labelLg,
                color = DeventraColors.OnSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "NIM: ${ticket.participantNim} • ${ticket.participantFaculty}",
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        DeventraSemanticBadge(
            text = if (isCheckedIn) "Sudah Check-in" else "Belum Check-in",
            tone = if (isCheckedIn) SemanticTone.INFO else SemanticTone.WARNING
        )
    }
}
