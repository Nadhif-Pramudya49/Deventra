package com.deventra.feature.participant.history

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraCategoryChip
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.SemanticTone
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.ActivityHistoryItem
import com.deventra.data.model.ActivityHistoryType
import com.deventra.data.model.AttendanceStatus

@Composable
fun RiwayatAktivitasScreen(
    uiState: RiwayatUiState,
    onFilterSelected: (HistoryFilter) -> Unit,
    onOpenUpcomingTicketsClick: () -> Unit,
    onEventDetailClick: (String) -> Unit,
    onOpenCertificateClick: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing

    DeventraStatusBarIconEffect(lightIcons = true)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraNavyTopBar(
                title = "Riwayat Aktivitas",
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
            // KPI Ringkasan
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.margin),
                    horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                ) {
                    HistoryKpiCard(
                        title = "Total Kegiatan",
                        value = uiState.totalActivities.toString(),
                        subtitle = "Kehadiran tercatat",
                        accentColor = DeventraColors.NavyDeep,
                        modifier = Modifier.weight(1f)
                    )
                    HistoryKpiCard(
                        title = "Sertifikat Diraih",
                        value = uiState.certificatesEarned.toString(),
                        subtitle = "E-Sertifikat UII",
                        accentColor = DeventraColors.GoldMuted,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Info pemisahan acara mendatang vs selesai
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.margin)
                        .heightIn(min = 48.dp)
                        .clip(DeventraShapes.Card)
                        .background(DeventraColors.PrimaryFixed)
                        .border(
                            width = DeventraThemeTokens.dimensions.borderWidth,
                            color = DeventraColors.NavyDeep.copy(alpha = 0.2f),
                            shape = DeventraShapes.Card
                        )
                        .clickable(onClick = onOpenUpcomingTicketsClick)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EventAvailable,
                            contentDescription = null,
                            tint = DeventraColors.NavyDeep,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "${uiState.upcomingTicketCount} acara mendatang aktif tersedia di Tiket Saya",
                            style = DeventraThemeTokens.typography.caption,
                            color = DeventraColors.NavyDeep
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Lihat",
                            style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
                            color = DeventraColors.NavyDeep
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = DeventraColors.NavyDeep,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.margin),
                    horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                ) {
                    HistoryFilter.entries.forEach { filter ->
                        DeventraCategoryChip(
                            label = filter.label,
                            selected = filter == uiState.selectedFilter,
                            onClick = { onFilterSelected(filter) }
                        )
                    }
                }
            }

            uiState.groupedHistory.forEach { (monthGroup, itemsInMonth) ->
                item(key = "header-$monthGroup") {
                    DeventraGoldAccentSectionHeader(
                        title = monthGroup,
                        badgeText = "${itemsInMonth.size} kegiatan",
                        modifier = Modifier.padding(horizontal = spacing.margin)
                    )
                }
                items(itemsInMonth, key = { it.id }) { historyItem ->
                    HistoryActivityCard(
                        item = historyItem,
                        onDetailClick = { onEventDetailClick(historyItem.eventId) },
                        onCertificateClick = {
                            historyItem.certificateId?.let(onOpenCertificateClick)
                        },
                        modifier = Modifier.padding(horizontal = spacing.margin)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(spacing.spaceSm)) }
        }
    }
}

@Composable
private fun HistoryKpiCard(
    title: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(DeventraShapes.Card)
            .background(DeventraColors.SurfaceContainerLowest)
            .border(
                width = DeventraThemeTokens.dimensions.borderWidth,
                color = DeventraColors.OutlineVariant,
                shape = DeventraShapes.Card
            )
            .padding(DeventraThemeTokens.spacing.spaceMd),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .width(28.dp)
                .height(3.dp)
                .clip(DeventraShapes.Pill)
                .background(accentColor)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = title,
            style = DeventraThemeTokens.typography.caption,
            color = DeventraColors.OnSurfaceVariant
        )
        Text(
            text = value,
            style = DeventraThemeTokens.typography.display,
            color = DeventraColors.NavyDeep
        )
        Text(
            text = subtitle,
            style = DeventraThemeTokens.typography.caption,
            color = DeventraColors.Secondary
        )
    }
}

@Composable
private fun HistoryActivityCard(
    item: ActivityHistoryItem,
    onDetailClick: () -> Unit,
    onCertificateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    val attended = item.attendanceStatus == AttendanceStatus.HADIR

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
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = item.eventTitle,
                style = DeventraThemeTokens.typography.h3,
                color = DeventraColors.OnSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            DeventraSemanticBadge(
                text = item.attendanceStatus?.label ?: item.type.label,
                tone = when {
                    attended || item.type == ActivityHistoryType.SERTIFIKAT -> SemanticTone.SUCCESS
                    item.type == ActivityHistoryType.PENDAFTARAN -> SemanticTone.INFO
                    else -> SemanticTone.ERROR
                }
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.CalendarToday,
                    contentDescription = null,
                    tint = DeventraColors.NavyDeep,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = item.eventDate,
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.OnSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = DeventraColors.NavyDeep,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = item.location,
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.OnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (item.recordedAt.isNotBlank()) {
            Text(
                text = "Tercatat: ${item.recordedAt}",
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )
        }

        HorizontalDivider(
            thickness = DeventraThemeTokens.dimensions.borderWidth,
            color = DeventraColors.OutlineVariant.copy(alpha = 0.65f)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(DeventraShapes.Small)
                    .clickable(onClick = onDetailClick)
                    .padding(vertical = 8.dp, horizontal = 4.dp)
            ) {
                Text(
                    text = "Lihat Detail",
                    style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
                    color = DeventraColors.NavyDeep
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = DeventraColors.NavyDeep,
                    modifier = Modifier.size(16.dp)
                )
            }

            if (item.certificateId != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(DeventraShapes.Small)
                        .clickable(onClick = onCertificateClick)
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = DeventraColors.GoldMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Lihat Sertifikat",
                        style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
                        color = DeventraColors.NavyDeep
                    )
                }
            } else if (item.attendanceStatus != null) {
                Text(
                    text = "Sertifikat tidak tersedia",
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.OnSurfaceVariant
                )
            }
        }
    }
}
