package com.deventra.feature.organizer.report

import android.content.Context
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraCategoryChip
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraGoldButton
import com.deventra.core.components.DeventraGoldHighlightBadge
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraQuotaProgressBar
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.OrganizerKpiStatCard
import com.deventra.core.components.ParticipantInitialAvatar
import com.deventra.core.components.SemanticTone
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.core.share.DeventraShareHelper
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.TicketStatus
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun LaporanKehadiranScreen(
    uiState: LaporanKehadiranUiState,
    onFilterSelected: (ReportAttendanceFilter) -> Unit,
    onExportReportClick: (Context) -> Unit,
    onClearExportMessage: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    val summary = uiState.summary
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    DeventraStatusBarIconEffect(lightIcons = true)

    LaunchedEffect(uiState.exportMessage) {
        if (!uiState.exportMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(uiState.exportMessage)
            onClearExportMessage()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            DeventraNavyTopBar(
                title = "Laporan Kehadiran",
                onBackClick = onBackClick,
                onShareClick = {
                    val active = summary ?: return@DeventraNavyTopBar
                    val pct = String.format(Locale.US, "%.1f%%", active.attendancePercentage)
                    val text = buildString {
                        appendLine("Laporan Kehadiran: ${active.event.title}")
                        appendLine("Penyelenggara: ${active.event.organizer}")
                        appendLine("Total Terdaftar: ${active.totalRegistered}")
                        appendLine("Hadir: ${active.totalCheckedIn} ($pct)")
                        append("Belum Hadir: ${active.totalNotCheckedIn}")
                    }
                    val launched = DeventraShareHelper.sharePlainText(
                        context = context,
                        chooserTitle = "Bagikan Laporan Kehadiran",
                        subject = "Laporan Kehadiran - ${active.event.title}",
                        text = text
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
        if (summary == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Data laporan tidak tersedia.",
                    style = DeventraThemeTokens.typography.bodyLg,
                    color = DeventraColors.OnSurfaceVariant
                )
            }
        } else {
            val pctFormatted = String.format(Locale.US, "%.1f%%", summary.attendancePercentage)
            val notCheckedPctFormatted = String.format(
                Locale.US,
                "%.1f%%",
                (100f - summary.attendancePercentage).coerceAtLeast(0f)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(vertical = spacing.spaceMd),
                verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
            ) {
                // Header Acara Deep Navy
                item {
                    Column(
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DeventraGoldHighlightBadge(text = summary.event.category.label)
                        Text(
                            text = summary.event.title,
                            style = DeventraThemeTokens.typography.h2,
                            color = Color.White
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = null,
                                tint = DeventraColors.GoldCream,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = summary.event.dateTime,
                                style = DeventraThemeTokens.typography.caption,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                // Grid 2x2 KPI Kehadiran
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.margin),
                        verticalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                        ) {
                            OrganizerKpiStatCard(
                                icon = Icons.Rounded.Groups,
                                value = summary.totalRegistered.toString(),
                                label = "Total Pendaftar",
                                modifier = Modifier.weight(1f)
                            )
                            OrganizerKpiStatCard(
                                icon = Icons.Rounded.CheckCircle,
                                value = summary.totalCheckedIn.toString(),
                                label = "Total Hadir",
                                valueColor = DeventraColors.Secondary,
                                iconTint = DeventraColors.Secondary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                        ) {
                            OrganizerKpiStatCard(
                                icon = Icons.Rounded.BarChart,
                                value = pctFormatted,
                                label = "Persentase Kehadiran",
                                modifier = Modifier.weight(1f)
                            )
                            OrganizerKpiStatCard(
                                icon = Icons.Rounded.Cancel,
                                value = summary.totalNotCheckedIn.toString(),
                                label = "Belum Hadir",
                                valueColor = DeventraColors.Error,
                                iconTint = DeventraColors.Error,
                                iconContainerColor = DeventraColors.ErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Visualisasi Kehadiran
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
                        DeventraGoldAccentSectionHeader(
                            title = "Visualisasi Kehadiran",
                            badgeText = "${summary.totalCheckedIn} / ${summary.totalRegistered}"
                        )

                        DeventraQuotaProgressBar(
                            registeredCount = summary.totalCheckedIn,
                            totalQuota = summary.totalRegistered.coerceAtLeast(1)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            LegendItem(
                                dotColor = DeventraColors.NavyDeep,
                                title = "Hadir ($pctFormatted)",
                                subtitle = "${summary.totalCheckedIn} Peserta"
                            )
                            LegendItem(
                                dotColor = DeventraColors.GoldMuted,
                                title = "Belum Hadir ($notCheckedPctFormatted)",
                                subtitle = "${summary.totalNotCheckedIn} Peserta"
                            )
                        }
                    }
                }

                // Ringkasan Kehadiran per Fakultas
                if (summary.facultyBreakdown.isNotEmpty()) {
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
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DeventraGoldAccentSectionHeader(title = "Kehadiran per Fakultas")
                            summary.facultyBreakdown.forEachIndexed { idx, row ->
                                if (idx > 0) {
                                    HorizontalDivider(color = DeventraColors.OutlineVariant.copy(alpha = 0.5f))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(DeventraShapes.Control)
                                                .background(DeventraColors.PrimaryFixed),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.School,
                                                contentDescription = null,
                                                tint = DeventraColors.NavyDeep,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = row.label,
                                            style = DeventraThemeTokens.typography.bodyMd,
                                            color = DeventraColors.OnSurface
                                        )
                                    }
                                    Text(
                                        text = "${row.checkedInCount}",
                                        style = DeventraThemeTokens.typography.h3.copy(fontWeight = FontWeight.Bold),
                                        color = DeventraColors.NavyDeep
                                    )
                                }
                            }
                        }
                    }
                }

                // Daftar Peserta Berdasarkan Status Kehadiran
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.margin),
                        verticalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                    ) {
                        DeventraGoldAccentSectionHeader(title = "Daftar Status Kehadiran")
                        Row(horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)) {
                            ReportAttendanceFilter.entries.forEach { filter ->
                                DeventraCategoryChip(
                                    label = filter.label,
                                    selected = filter == uiState.selectedFilter,
                                    onClick = { onFilterSelected(filter) }
                                )
                            }
                        }
                    }
                }

                items(uiState.filteredParticipants, key = { it.id }) { ticket ->
                    ReportParticipantRow(
                        ticket = ticket,
                        modifier = Modifier.padding(horizontal = spacing.margin)
                    )
                }

                item {
                    Column(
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Unduh Rekapitulasi Presensi",
                            style = DeventraThemeTokens.typography.h3,
                            color = Color.White
                        )
                        Text(
                            text = "Ekspor daftar kehadiran lengkap beserta status verifikasi peserta ke format CSV.",
                            style = DeventraThemeTokens.typography.caption,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        DeventraGoldButton(
                            text = "Ekspor Laporan (CSV)",
                            leadingIcon = Icons.Rounded.Download,
                            onClick = { onExportReportClick(context) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(spacing.spaceSm)) }
            }
        }
    }
}

@Composable
private fun LegendItem(
    dotColor: androidx.compose.ui.graphics.Color,
    title: String,
    subtitle: String
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Column {
            Text(
                text = title,
                style = DeventraThemeTokens.typography.labelMd,
                color = DeventraColors.OnSurface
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
private fun ReportParticipantRow(
    ticket: DigitalTicket,
    modifier: Modifier = Modifier
) {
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
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ParticipantInitialAvatar(fullName = ticket.participantName, isCheckedIn = attended)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = ticket.participantName,
                style = DeventraThemeTokens.typography.labelLg,
                color = DeventraColors.OnSurface
            )
            Text(
                text = if (attended) {
                    "NIM ${ticket.participantNim} • Presensi ${ticket.checkedInAt ?: "tercatat"}"
                } else {
                    "NIM ${ticket.participantNim} • Belum presensi"
                },
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )
        }
        DeventraSemanticBadge(
            text = if (attended) "Hadir" else "Belum Hadir",
            tone = if (attended) SemanticTone.SUCCESS else SemanticTone.WARNING
        )
    }
}
