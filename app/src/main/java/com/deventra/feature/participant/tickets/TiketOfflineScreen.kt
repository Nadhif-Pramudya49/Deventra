package com.deventra.feature.participant.tickets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraEmptyStateCard
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraQrCodeView
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.local.OfflineTicketRepository
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.EventCategory
import com.deventra.data.model.TicketStatus
import com.deventra.data.remote.BackendMode
import com.deventra.data.remote.DeventraBackend

/**
 * Layar Tiket Tersimpan: tiket dari database lokal Room, bisa dibuka tanpa internet.
 * Dibuka dari layar Login saat aplikasi berjalan dalam mode lokal (server tidak terjangkau).
 */
@Composable
fun TiketOfflineScreen(
    uiState: TiketOfflineUiState,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    DeventraStatusBarIconEffect(lightIcons = true, lightNavigationIcons = false)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = { DeventraNavyTopBar(title = "Tiket Tersimpan", onBackClick = onBackClick) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(spacing.margin),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            item { OfflineInfoCard(ownerName = uiState.ownerName) }
            if (!uiState.isLoading && uiState.tickets.isEmpty()) {
                item {
                    DeventraEmptyStateCard(
                        title = "Belum ada tiket tersimpan",
                        description = "Masuk dan daftar acara saat online. Tiket Anda otomatis tersimpan di HP ini.",
                        icon = Icons.Rounded.ConfirmationNumber
                    )
                }
            }
            items(uiState.tickets, key = { it.id }) { ticket -> OfflineTicketCard(ticket) }
        }
    }
}

@Composable
private fun OfflineInfoCard(ownerName: String?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DeventraShapes.Card)
            .background(DeventraColors.NavyDeep)
            .padding(DeventraThemeTokens.spacing.spaceMd),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.OfflinePin,
            contentDescription = null,
            tint = DeventraColors.GoldMuted,
            modifier = Modifier.size(28.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Tersimpan di HP ini",
                style = DeventraThemeTokens.typography.labelLg.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = buildString {
                    append("Bisa dibuka tanpa internet. Status tiket mengikuti sinkronisasi terakhir")
                    if (ownerName != null) append(" akun $ownerName")
                    append(".")
                },
                style = DeventraThemeTokens.typography.caption,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun OfflineTicketCard(ticket: DigitalTicket) {
    val canCheckIn = ticket.status == TicketStatus.AKTIF && !ticket.isEventCompleted
    Surface(
        shape = DeventraShapes.Card,
        color = DeventraColors.SurfaceContainerLowest,
        border = BorderStroke(1.dp, DeventraColors.OutlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(DeventraThemeTokens.spacing.spaceMd),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = ticket.status.label,
                style = DeventraThemeTokens.typography.caption.copy(fontWeight = FontWeight.Bold),
                color = if (canCheckIn) DeventraColors.Success else DeventraColors.OnSurfaceVariant
            )
            Text(
                text = ticket.eventTitle,
                style = DeventraThemeTokens.typography.h3,
                color = DeventraColors.OnSurface
            )
            Text(ticket.eventDateTime, style = DeventraThemeTokens.typography.bodyMd, color = DeventraColors.OnSurfaceVariant)
            Text(ticket.eventLocation, style = DeventraThemeTokens.typography.bodyMd, color = DeventraColors.OnSurfaceVariant)
            Text(
                text = "Kode tiket #${ticket.ticketCode}",
                style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.SemiBold),
                color = DeventraColors.Primary
            )
            if (canCheckIn) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DeventraQrCodeView(payload = ticket.qrPayload, size = 180.dp)
                    Text(
                        text = "Tunjukkan QR ini ke panitia saat check-in",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * Pintasan di layar Login: tampil hanya saat mode lokal (offline) dan ada tiket tersimpan di Room.
 */
@Composable
fun OfflineTicketsShortcut(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val mode by DeventraBackend.mode.collectAsState()
    val tickets by OfflineTicketRepository.tickets.collectAsState(initial = emptyList())
    if (mode == BackendMode.ONLINE || tickets.isEmpty()) return
    Surface(
        shape = RoundedCornerShape(50),
        color = DeventraColors.GoldCream,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClickLabel = "Buka tiket tersimpan", onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.ConfirmationNumber,
                contentDescription = null,
                tint = DeventraColors.NavyDeep,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Lihat ${tickets.size} tiket tersimpan (bisa offline)",
                style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.SemiBold),
                color = DeventraColors.NavyDeep
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TiketOfflineScreenPreview() {
    DeventraTheme {
        TiketOfflineScreen(
            uiState = TiketOfflineUiState(
                tickets = listOf(
                    DigitalTicket(
                        id = "tkt-1",
                        ticketCode = "000123",
                        eventId = "evt-1",
                        eventTitle = "Seminar Nasional AI Kampus",
                        eventCategory = EventCategory.SEMINAR,
                        eventDateTime = "4 Januari 2027 • 08:30 WIB",
                        eventLocation = "Auditorium KH. Abdul Kahar Muzakir",
                        organizer = "HMIF UII",
                        participantId = "usr-1",
                        participantName = "Peserta Demo",
                        participantNim = "21523001",
                        participantEmail = "21523001@students.uii.ac.id",
                        status = TicketStatus.AKTIF,
                        qrPayload = "dvtr://v1/t/demo",
                        registeredAt = "27 Desember 2026"
                    )
                ),
                isLoading = false
            ),
            onBackClick = {}
        )
    }
}
