package com.deventra.feature.organizer.events

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraEventImage
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraOrganizerBottomBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraQuotaProgressBar
import com.deventra.core.components.DeventraStatusBadge
import com.deventra.core.components.OrganizerMenuActionCard
import com.deventra.core.components.OrganizerNavTab
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens

@Composable
fun DetailPengelolaanAcaraScreen(
    uiState: DetailPengelolaanUiState,
    onOpenQrScannerClick: (String) -> Unit,
    onEditEventClick: (String) -> Unit,
    onOpenParticipantsClick: (String) -> Unit,
    onOpenAttendanceReportClick: (String) -> Unit,
    onOpenCertificatesClick: (String) -> Unit,
    onBackClick: () -> Unit,
    onBottomTabSelected: (OrganizerNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    val event = uiState.event

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraNavyTopBar(
                title = "Kelola Acara",
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            DeventraOrganizerBottomBar(
                selectedTab = OrganizerNavTab.ACARA_SAYA,
                onTabSelected = onBottomTabSelected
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
            // Kartu Header Acara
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(DeventraShapes.Medium)
                ) {
                    DeventraEventImage(
                        posterUrl = event.posterUrl,
                        localImageRes = event.localImageRes,
                        contentDescription = event.title,
                        modifier = Modifier.fillMaxSize()
                    )
                    DeventraStatusBadge(
                        text = event.publishStatus.label,
                        containerColor = DeventraColors.SurfaceContainerLowest.copy(alpha = 0.94f),
                        contentColor = DeventraColors.DeepNavy,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    )
                }

                Text(
                    text = event.title,
                    style = DeventraThemeTokens.typography.h2,
                    color = DeventraColors.DeepNavy
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            tint = DeventraColors.OnSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = event.dateTime,
                            style = DeventraThemeTokens.typography.caption,
                            color = DeventraColors.OnSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = DeventraColors.OnSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = event.location,
                            style = DeventraThemeTokens.typography.caption,
                            color = DeventraColors.OnSurfaceVariant
                        )
                    }
                }
            }

            // Kartu Statistik 3 Kolom + Progress Kuota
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniStatTile(
                        label = "Terdaftar",
                        value = uiState.registeredCount.toString(),
                        valueColor = DeventraColors.DeepNavy,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatTile(
                        label = "Presensi",
                        value = uiState.checkedInCount.toString(),
                        valueColor = DeventraColors.Secondary,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatTile(
                        label = "Sisa Kuota",
                        value = uiState.remainingQuota.toString(),
                        valueColor = DeventraColors.OnSurface,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${uiState.fillPercent}% Kuota Terisi (${uiState.registeredCount}/${event.totalQuota})",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.DeepNavy
                    )
                    Text(
                        text = "${event.totalQuota} Maks",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant
                    )
                }

                DeventraQuotaProgressBar(
                    registeredCount = uiState.registeredCount,
                    totalQuota = event.totalQuota
                )
            }

            // Tombol Pemindai QR
            DeventraPrimaryButton(
                text = "Buka Pemindai QR",
                leadingIcon = Icons.Outlined.QrCodeScanner,
                onClick = { onOpenQrScannerClick(event.id) }
            )

            // Menu Pengelolaan
            Text(
                text = "Menu Pengelolaan",
                style = DeventraThemeTokens.typography.h3,
                color = DeventraColors.DeepNavy
            )

            OrganizerMenuActionCard(
                icon = Icons.Outlined.EditNote,
                title = "Edit Acara",
                subtitle = "Ubah detail, jadwal, lokasi, atau kuota",
                onClick = { onEditEventClick(event.id) }
            )

            OrganizerMenuActionCard(
                icon = Icons.Outlined.Groups,
                title = "Daftar Peserta",
                subtitle = "${uiState.registeredCount} peserta terdaftar • Cari & filter presensi",
                onClick = { onOpenParticipantsClick(event.id) }
            )

            OrganizerMenuActionCard(
                icon = Icons.Outlined.Assessment,
                title = "Laporan Kehadiran",
                subtitle = "Statistik kehadiran & ekspor laporan",
                onClick = { onOpenAttendanceReportClick(event.id) }
            )

            OrganizerMenuActionCard(
                icon = Icons.Outlined.WorkspacePremium,
                title = "Kelola Sertifikat",
                subtitle = "Atur kelayakan hadir, terbitkan & buat PDF",
                onClick = { onOpenCertificatesClick(event.id) }
            )

            Spacer(modifier = Modifier.height(spacing.spaceSm))
        }
    }
}

@Composable
private fun MiniStatTile(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(DeventraShapes.Control)
            .background(DeventraColors.SurfaceContainerLow)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = DeventraThemeTokens.typography.caption,
            color = DeventraColors.OnSurfaceVariant
        )
        Text(
            text = value,
            style = DeventraThemeTokens.typography.h1,
            color = valueColor
        )
    }
}
