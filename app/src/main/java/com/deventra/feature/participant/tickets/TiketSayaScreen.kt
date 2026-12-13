package com.deventra.feature.participant.tickets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraBrandTopBar
import com.deventra.core.components.DeventraParticipantBottomBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraSegmentedTabs
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBadge
import com.deventra.core.components.ParticipantNavTab
import com.deventra.core.components.SemanticTone
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.TicketStatus

@Composable
fun TiketSayaScreen(
    uiState: TiketUiState,
    onTabSelected: (Int) -> Unit,
    onTicketClick: (DigitalTicket) -> Unit,
    onExploreEventsClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onBottomTabSelected: (ParticipantNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    val displayedTickets = if (uiState.selectedTab == 0) {
        uiState.upcomingTickets
    } else {
        uiState.completedTickets
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraBrandTopBar(
                hasUnreadNotifications = uiState.unreadNotificationCount > 0,
                onNotificationClick = onNotificationClick
            )
        },
        bottomBar = {
            DeventraParticipantBottomBar(
                selectedTab = ParticipantNavTab.TIKET,
                onTabSelected = onBottomTabSelected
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
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.margin),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tiket Saya",
                        style = DeventraThemeTokens.typography.h1,
                        color = DeventraColors.DeepNavy
                    )
                    DeventraStatusBadge(
                        text = "UII Kampus Terpadu",
                        containerColor = DeventraColors.TertiaryFixed,
                        contentColor = DeventraColors.OnTertiaryFixedVariant
                    )
                }
            }

            item {
                DeventraSegmentedTabs(
                    tabs = listOf(
                        "Mendatang (${uiState.upcomingTickets.size})",
                        "Selesai (${uiState.completedTickets.size})"
                    ),
                    selectedIndex = uiState.selectedTab,
                    onTabSelected = onTabSelected,
                    modifier = Modifier.padding(horizontal = spacing.margin)
                )
            }

            if (displayedTickets.isEmpty()) {
                item {
                    EmptyTicketsCard(
                        isUpcomingTab = uiState.selectedTab == 0,
                        onExploreEventsClick = onExploreEventsClick,
                        modifier = Modifier.padding(horizontal = spacing.margin)
                    )
                }
            } else {
                items(displayedTickets, key = { it.id }) { ticket ->
                    TicketPassListCard(
                        ticket = ticket,
                        onClick = { onTicketClick(ticket) },
                        modifier = Modifier.padding(horizontal = spacing.margin)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(spacing.spaceSm)) }
        }
    }
}

@Composable
private fun TicketPassListCard(
    ticket: DigitalTicket,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    val tone = when (ticket.status) {
        TicketStatus.AKTIF -> SemanticTone.SUCCESS
        TicketStatus.SUDAH_CHECK_IN -> SemanticTone.INFO
        TicketStatus.DIBATALKAN -> SemanticTone.ERROR
    }
    val footerNote = when (ticket.status) {
        TicketStatus.AKTIF -> "Tunjukkan QR saat presensi"
        TicketStatus.SUDAH_CHECK_IN -> "Kehadiran telah tercatat"
        TicketStatus.DIBATALKAN -> "Pendaftaran dibatalkan"
    }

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
            .clickable(onClick = onClick)
            .padding(spacing.spaceMd),
        verticalArrangement = Arrangement.spacedBy(spacing.spaceSm)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DeventraSemanticBadge(
                text = ticket.status.label,
                tone = tone
            )
            Text(
                text = "#${ticket.ticketCode}",
                style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
                color = DeventraColors.DeepNavy
            )
        }

        Text(
            text = ticket.eventTitle,
            style = DeventraThemeTokens.typography.h3,
            color = DeventraColors.OnSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    tint = DeventraColors.Primary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = ticket.eventDateTime,
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.OnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = DeventraColors.Primary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = ticket.eventLocation,
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.OnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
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
            Text(
                text = footerNote,
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )
            Text(
                text = "Lihat Tiket →",
                style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
                color = DeventraColors.DeepNavy
            )
        }
    }
}

@Composable
private fun EmptyTicketsCard(
    isUpcomingTab: Boolean,
    onExploreEventsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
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
            .padding(spacing.spaceLg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.spaceSm)
    ) {
        Icon(
            imageVector = Icons.Outlined.ConfirmationNumber,
            contentDescription = null,
            tint = DeventraColors.Secondary,
            modifier = Modifier.size(40.dp)
        )
        Text(
            text = if (isUpcomingTab) "Belum ada tiket mendatang" else "Belum ada tiket selesai",
            style = DeventraThemeTokens.typography.h3,
            color = DeventraColors.OnSurface,
            textAlign = TextAlign.Center
        )
        Text(
            text = if (isUpcomingTab) {
                "Daftar acara kampus UII melalui menu Jelajahi untuk mendapatkan tiket digital berkode QR."
            } else {
                "Tiket dari acara yang telah selesai akan tampil di tab ini."
            },
            style = DeventraThemeTokens.typography.bodyMd,
            color = DeventraColors.OnSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (isUpcomingTab) {
            Spacer(modifier = Modifier.height(spacing.spaceXs))
            DeventraPrimaryButton(
                text = "Jelajahi Acara",
                onClick = onExploreEventsClick
            )
        }
    }
}
