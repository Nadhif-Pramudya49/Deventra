package com.deventra.feature.participant.tickets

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.LocationOn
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraDarkBrandTopBar
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraParticipantBottomBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraSegmentedTabs
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.ParticipantNavTab
import com.deventra.core.components.SemanticTone
import com.deventra.core.components.deventraGlassSource
import com.deventra.core.components.plusBottom
import com.deventra.core.components.rememberDeventraGlassState
import com.deventra.core.components.withoutBottom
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
    modifier: Modifier = Modifier,
    onScanClick: (() -> Unit)? = null
) {
    val spacing = DeventraThemeTokens.spacing
    DeventraStatusBarIconEffect(lightIcons = true)
    val displayedTickets = if (uiState.selectedTab == 0) {
        uiState.upcomingTickets
    } else {
        uiState.completedTickets
    }

    val glass = rememberDeventraGlassState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraDarkBrandTopBar(
                hasUnreadNotifications = uiState.unreadNotificationCount > 0,
                onNotificationClick = onNotificationClick
            )
        },
        bottomBar = {
            DeventraParticipantBottomBar(
                glassState = glass,
                selectedTab = ParticipantNavTab.TIKET,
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
            item {
                DeventraGoldAccentSectionHeader(
                    title = "Tiket Saya",
                    badgeText = "UII Kampus Terpadu",
                    badgeIcon = Icons.Rounded.ConfirmationNumber,
                    modifier = Modifier.padding(horizontal = spacing.margin)
                )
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
    ) {
        // Header strip Deep Navy khas pass tiket Deventra
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeventraColors.NavyDeep)
                .padding(horizontal = spacing.spaceMd, vertical = 10.dp),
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
                color = DeventraColors.GoldCream
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.spaceMd),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceSm)
        ) {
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
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = DeventraColors.NavyDeep,
                        modifier = Modifier.size(16.dp)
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
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = DeventraColors.NavyDeep,
                        modifier = Modifier.size(16.dp)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Lihat Tiket",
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
            imageVector = Icons.Rounded.ConfirmationNumber,
            contentDescription = null,
            tint = DeventraColors.NavyDeep,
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
