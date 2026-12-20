package com.deventra.feature.organizer.events

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deventra.core.components.DeventraEventImage
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraGoldButton
import com.deventra.core.components.DeventraGoldHighlightBadge
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraOrganizerBottomBar
import com.deventra.core.components.DeventraQrCodeView
import com.deventra.core.components.DeventraQuotaProgressBar
import com.deventra.core.components.DeventraSecondaryButton
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.OrganizerMenuActionCard
import com.deventra.core.components.OrganizerNavTab
import com.deventra.core.components.deventraGlassSource
import com.deventra.core.components.plusBottom
import com.deventra.core.components.rememberDeventraGlassState
import com.deventra.core.components.withoutBottom
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.core.qr.EventRegistrationQrCodec

@Composable
fun DetailPengelolaanAcaraScreen(
    uiState: DetailPengelolaanUiState,
    onOpenQrScannerClick: (String) -> Unit,
    onEditEventClick: (String) -> Unit,
    onOpenParticipantsClick: (String) -> Unit,
    onOpenAttendanceReportClick: (String) -> Unit,
    onOpenCertificatesClick: (String) -> Unit,
    onConfirmMarkCompleted: () -> Unit,
    onBackClick: () -> Unit,
    onBottomTabSelected: (OrganizerNavTab) -> Unit,
    modifier: Modifier = Modifier,
    onScanClick: (() -> Unit)? = null
) {
    val spacing = DeventraThemeTokens.spacing
    val event = uiState.event

    DeventraStatusBarIconEffect(lightIcons = true)

    val glass = rememberDeventraGlassState()
    var showCompleteDialog by remember { mutableStateOf(false) }
    var showRegistrationQrDialog by remember { mutableStateOf(false) }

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
                glassState = glass,
                selectedTab = OrganizerNavTab.ACARA_SAYA,
                onTabSelected = onBottomTabSelected,
                onScanClick = onScanClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding.withoutBottom())
                .deventraGlassSource(glass)
                .verticalScroll(rememberScrollState())
                .padding(spacing.margin)
                .padding(bottom = innerPadding.calculateBottomPadding()),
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
                    DeventraGoldHighlightBadge(
                        text = event.publishStatus.label,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    )
                }

                Text(
                    text = event.title,
                    style = DeventraThemeTokens.typography.h2,
                    color = DeventraColors.NavyDeep
                )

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
                            text = event.dateTime,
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
                        valueColor = DeventraColors.NavyDeep,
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
                        color = DeventraColors.NavyDeep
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

            // Kartu Aksi Cepat Pemindai QR Navy & Gold
            Column(
                modifier = Modifier
                    .fillMaxWidth()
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
                    text = "Operasional Hari-H Presensi",
                    style = DeventraThemeTokens.typography.h3,
                    color = Color.White
                )
                Text(
                    text = "${uiState.checkedInCount} dari ${uiState.registeredCount} peserta terdaftar telah melakukan check-in QR.",
                    style = DeventraThemeTokens.typography.caption,
                    color = Color.White.copy(alpha = 0.85f)
                )
                DeventraGoldButton(
                    text = "Buka Pemindai QR",
                    leadingIcon = Icons.Rounded.QrCodeScanner,
                    onClick = { onOpenQrScannerClick(event.id) }
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(DeventraShapes.Control)
                        .border(
                            width = 1.dp,
                            color = DeventraColors.GoldMuted.copy(alpha = 0.72f),
                            shape = DeventraShapes.Control
                        )
                        .clickable(
                            role = Role.Button,
                            onClickLabel = "Tampilkan QR registrasi acara",
                            onClick = { showRegistrationQrDialog = true }
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCode2,
                        contentDescription = null,
                        tint = DeventraColors.GoldMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "QR Registrasi Acara",
                        style = DeventraThemeTokens.typography.labelLg,
                        color = Color.White
                    )
                }
            }

            if (uiState.canMarkCompleted) {
                CompleteEventCard(
                    isOpen = uiState.isCompletionOpen,
                    opensOn = uiState.completionOpensOn,
                    onClick = { showCompleteDialog = true }
                )
            }

            // Menu Pengelolaan
            DeventraGoldAccentSectionHeader(title = "Menu Pengelolaan")

            OrganizerMenuActionCard(
                icon = Icons.Rounded.EditNote,
                title = "Edit Acara",
                subtitle = "Ubah detail, jadwal, lokasi, atau kuota",
                onClick = { onEditEventClick(event.id) }
            )

            OrganizerMenuActionCard(
                icon = Icons.Rounded.Groups,
                title = "Daftar Peserta",
                subtitle = "${uiState.registeredCount} peserta terdaftar • Cari & filter presensi",
                onClick = { onOpenParticipantsClick(event.id) }
            )

            OrganizerMenuActionCard(
                icon = Icons.Rounded.Assessment,
                title = "Laporan Kehadiran",
                subtitle = "Statistik kehadiran & ekspor laporan",
                onClick = { onOpenAttendanceReportClick(event.id) }
            )

            OrganizerMenuActionCard(
                icon = Icons.Rounded.WorkspacePremium,
                title = "Kelola Sertifikat",
                subtitle = "Atur kelayakan hadir, terbitkan & buat PDF",
                onClick = { onOpenCertificatesClick(event.id) }
            )

            Spacer(modifier = Modifier.height(spacing.spaceSm))
        }
    }

    if (showCompleteDialog) {
        AlertDialog(
            onDismissRequest = { showCompleteDialog = false },
            containerColor = DeventraColors.SurfaceContainerLowest,
            icon = { Icon(Icons.Rounded.TaskAlt, contentDescription = null, tint = DeventraColors.Primary) },
            title = {
                Text(
                    text = "Tandai Acara Selesai?",
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.OnSurface
                )
            },
            text = {
                Text(
                    text = buildString {
                        append("Pendaftaran dan presensi \"${event.title}\" akan ditutup. ")
                        append("Pastikan presensi dan sertifikat sudah beres.")
                        if (uiState.completionEndsOrganizerTerm) {
                            append("\n\nIni acara aktif terakhir Anda. Setelah selesai, masa kepanitiaan berakhir ")
                            append("dan akun kembali menjadi Peserta. Anda bisa mengajukan verifikasi panitia lagi kapan saja.")
                        }
                    },
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = DeventraColors.OnSurfaceVariant
                )
            },
            dismissButton = {
                TextButton(onClick = { showCompleteDialog = false }) {
                    Text("Batal", color = DeventraColors.OnSurfaceVariant)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCompleteDialog = false
                        onConfirmMarkCompleted()
                    }
                ) {
                    Text("Ya, Tandai Selesai", color = DeventraColors.Primary)
                }
            }
        )
    }

    if (showRegistrationQrDialog) {
        AlertDialog(
            onDismissRequest = { showRegistrationQrDialog = false },
            containerColor = DeventraColors.SurfaceContainerLowest,
            title = {
                Text(
                    text = "QR Registrasi Acara",
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.NavyDeep
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = event.title,
                        style = DeventraThemeTokens.typography.labelLg.copy(fontWeight = FontWeight.Bold),
                        color = DeventraColors.NavyDeep,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${event.dateTime} • ${event.location}",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    DeventraQrCodeView(
                        payload = EventRegistrationQrCodec.encodeEventId(event.id),
                        size = 212.dp
                    )
                    val shortCode = EventRegistrationQrCodec.formatShortCode(
                        EventRegistrationQrCodec.shortCodeFor(event.id)
                    )
                    val clipboardManager = LocalClipboardManager.current
                    val dialogContext = LocalContext.current
                    Row(
                        modifier = Modifier
                            .clip(DeventraShapes.Medium)
                            .background(DeventraColors.SurfaceContainerLow)
                            .clickable(role = Role.Button) {
                                clipboardManager.setText(AnnotatedString(shortCode))
                                Toast.makeText(
                                    dialogContext,
                                    "Code $shortCode disalin",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Code: $shortCode",
                            style = DeventraThemeTokens.typography.labelLg.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.6.sp
                            ),
                            color = DeventraColors.NavyDeep
                        )
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Salin Code",
                            tint = DeventraColors.NavyDeep,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "Peserta dapat memindai QR atau memasukkan Code 6 karakter melalui tombol Scan di bilah bawah.",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showRegistrationQrDialog = false }) {
                    Text(
                        text = "Tutup",
                        color = DeventraColors.NavyDeep,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }
}

/** Kartu penutup acara: aktif mulai hari acara. */
@Composable
private fun CompleteEventCard(
    isOpen: Boolean,
    opensOn: String,
    onClick: () -> Unit
) {
    val spacing = DeventraThemeTokens.spacing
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
        Text(
            text = "Selesaikan Acara",
            style = DeventraThemeTokens.typography.h3,
            color = DeventraColors.NavyDeep
        )
        Text(
            text = if (isOpen) {
                "Tandai selesai setelah presensi dan sertifikat beres. Acara pindah ke daftar Selesai dan laporannya tetap bisa dibuka."
            } else {
                "Bisa ditandai selesai mulai $opensOn."
            },
            style = DeventraThemeTokens.typography.caption,
            color = DeventraColors.OnSurfaceVariant
        )
        DeventraSecondaryButton(
            text = "Tandai Selesai",
            leadingIcon = Icons.Rounded.TaskAlt,
            enabled = isOpen,
            onClick = onClick,
            modifier = Modifier.fillMaxWidth()
        )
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
