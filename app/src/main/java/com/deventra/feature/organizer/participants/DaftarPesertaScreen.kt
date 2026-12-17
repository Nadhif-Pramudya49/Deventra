package com.deventra.feature.organizer.participants

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import android.content.Context
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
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
    onScanClick: (() -> Unit)? = null
) {
    val spacing = DeventraThemeTokens.spacing
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    DeventraStatusBarIconEffect(lightIcons = true)

    LaunchedEffect(uiState.exportFeedback) {
        if (!uiState.exportFeedback.isNullOrBlank()) {
            snackbarHostState.showSnackbar(uiState.exportFeedback)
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
                trailingContentDescription = "Ekspor Daftar Peserta",
                onTrailingClick = { onExportClick(context) }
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
