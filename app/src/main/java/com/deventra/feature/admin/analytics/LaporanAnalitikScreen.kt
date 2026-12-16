package com.deventra.feature.admin.analytics

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deventra.core.components.AdminAuditLogRowCard
import com.deventra.core.components.DeventraCategoryChip
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraGoldButton
import com.deventra.core.components.DeventraGoldHighlightBadge
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.OrganizerKpiStatCard
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens

@Composable
fun LaporanAnalitikScreen(
    uiState: LaporanAnalitikUiState,
    onAuditFilterSelected: (AuditFilterType) -> Unit,
    onExportReportClick: (Context) -> Unit,
    onClearExportMessage: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    DeventraStatusBarIconEffect(lightIcons = true)

    LaunchedEffect(uiState.exportMessage) {
        uiState.exportMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearExportMessage()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            DeventraNavyTopBar(
                title = "Laporan & Analitik",
                onBackClick = onBackClick,
                trailingIcon = Icons.Rounded.Download,
                trailingContentDescription = "Ekspor Laporan",
                onTrailingClick = { onExportReportClick(context) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(vertical = spacing.margin),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            item {
                DeventraGoldAccentSectionHeader(
                    title = "Analitik Platform",
                    badgeText = "6 Bulan Terakhir",
                    modifier = Modifier.padding(horizontal = spacing.margin)
                )
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = spacing.margin),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OrganizerKpiStatCard(
                            icon = Icons.Rounded.Group,
                            value = uiState.totalUsers.toString(),
                            label = "Total Pengguna",
                            modifier = Modifier.weight(1f)
                        )
                        OrganizerKpiStatCard(
                            icon = Icons.Rounded.EventAvailable,
                            value = uiState.totalEvents.toString(),
                            label = "Total Acara",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OrganizerKpiStatCard(
                            icon = Icons.Rounded.ConfirmationNumber,
                            value = uiState.totalRegistrations.toString(),
                            label = "Total Pendaftaran",
                            modifier = Modifier.weight(1f)
                        )
                        OrganizerKpiStatCard(
                            icon = Icons.Rounded.Verified,
                            value = uiState.averageAttendancePercent,
                            label = "Rata-rata Kehadiran",
                            modifier = Modifier.weight(1f),
                            iconTint = DeventraColors.NavyDeep,
                            iconContainerColor = DeventraColors.GoldCream
                        )
                    }
                }
            }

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
                    Text(
                        text = "Tren Publikasi & Pendaftaran",
                        style = DeventraThemeTokens.typography.h3,
                        color = DeventraColors.NavyDeep
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        LegendChip(color = DeventraColors.NavyDeep, label = "Publikasi Acara")
                        LegendChip(color = DeventraColors.GoldMuted, label = "Pendaftaran")
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(124.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        uiState.monthlyTrends.forEach { bar ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.height(94.dp),
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(10.dp)
                                            .fillMaxHeight(bar.publishedRatio)
                                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                            .background(DeventraColors.NavyDeep)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(10.dp)
                                            .fillMaxHeight(bar.registrationRatio)
                                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                            .background(DeventraColors.GoldMuted)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = bar.month,
                                    style = DeventraThemeTokens.typography.caption,
                                    color = DeventraColors.OnSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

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
                    Text(
                        text = "Kategori Terpopuler",
                        style = DeventraThemeTokens.typography.h3,
                        color = DeventraColors.NavyDeep
                    )
                    uiState.popularCategories.forEachIndexed { idx, cat ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = cat.name,
                                    style = DeventraThemeTokens.typography.labelMd,
                                    color = DeventraColors.OnSurface
                                )
                                Text(
                                    text = "${cat.percentage}%",
                                    style = DeventraThemeTokens.typography.labelMd,
                                    color = DeventraColors.NavyDeep
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (cat.percentage / 100f).coerceIn(0.05f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(DeventraShapes.Pill),
                                color = if (idx % 2 == 0) DeventraColors.NavyDeep else DeventraColors.GoldMuted,
                                trackColor = DeventraColors.SurfaceContainer
                            )
                        }
                    }
                }
            }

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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Panitia & Organisasi Teraktif",
                            style = DeventraThemeTokens.typography.h3,
                            color = DeventraColors.NavyDeep
                        )
                        Icon(
                            imageVector = Icons.Rounded.Assessment,
                            contentDescription = null,
                            tint = DeventraColors.GoldMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    uiState.topOrganizers.forEach { org ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(DeventraShapes.Small)
                                    .background(
                                        if (org.rank == 1) DeventraColors.GoldCream else DeventraColors.SurfaceContainer
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = org.rank.toString(),
                                    style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
                                    color = DeventraColors.NavyDeep
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = org.name,
                                    style = DeventraThemeTokens.typography.labelMd,
                                    color = DeventraColors.OnSurface
                                )
                                Text(
                                    text = "${org.eventCount} Acara",
                                    style = DeventraThemeTokens.typography.caption,
                                    color = DeventraColors.OnSurfaceVariant
                                )
                            }
                            DeventraGoldHighlightBadge(text = org.attendanceRateText)
                        }
                    }
                }
            }

            item {
                DeventraGoldAccentSectionHeader(
                    title = "Riwayat & Audit Admin",
                    badgeText = "${uiState.auditLogs.size} log",
                    modifier = Modifier.padding(horizontal = spacing.margin)
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = spacing.margin),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AuditFilterType.entries.forEach { filter ->
                        DeventraCategoryChip(
                            label = filter.label,
                            selected = uiState.selectedAuditFilter == filter,
                            onClick = { onAuditFilterSelected(filter) }
                        )
                    }
                }
            }

            items(uiState.auditLogs, key = { it.id }) { log ->
                AdminAuditLogRowCard(
                    log = log,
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
                        text = "Unduh Rekapitulasi Audit & Analitik",
                        style = DeventraThemeTokens.typography.h3,
                        color = Color.White
                    )
                    Text(
                        text = "Ekspor laporan metrik semester aktif dan catatan tindakan administrator ke format CSV.",
                        style = DeventraThemeTokens.typography.caption,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    DeventraGoldButton(
                        text = "Ekspor Laporan Audit (CSV)",
                        leadingIcon = Icons.Rounded.Download,
                        onClick = { onExportReportClick(context) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun LegendChip(
    color: androidx.compose.ui.graphics.Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Text(
            text = label,
            style = DeventraThemeTokens.typography.caption,
            color = DeventraColors.OnSurfaceVariant
        )
    }
}
