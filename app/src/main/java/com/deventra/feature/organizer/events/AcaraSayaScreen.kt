package com.deventra.feature.organizer.events

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraCategoryChip
import com.deventra.core.components.DeventraEventImage
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraOrganizerBottomBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraSearchBar
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBadge
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.OrganizerNavTab
import com.deventra.core.components.SemanticTone
import com.deventra.core.components.deventraGlassSource
import com.deventra.core.components.plusBottom
import com.deventra.core.components.rememberDeventraGlassState
import com.deventra.core.components.withoutBottom
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.EventItem
import com.deventra.data.model.EventPublishStatus

@Composable
fun AcaraSayaScreen(
    uiState: AcaraSayaUiState,
    onSearchQueryChange: (String) -> Unit,
    onFilterSelected: (OrganizerEventFilter) -> Unit,
    onResetFilters: () -> Unit,
    onCreateEventClick: () -> Unit,
    onManageEventClick: (String) -> Unit,
    onEditDraftClick: (String) -> Unit,
    onOpenReportClick: (String) -> Unit,
    onBackClick: () -> Unit,
    onBottomTabSelected: (OrganizerNavTab) -> Unit,
    modifier: Modifier = Modifier,
    onScanClick: (() -> Unit)? = null
) {
    val spacing = DeventraThemeTokens.spacing
    DeventraStatusBarIconEffect(lightIcons = true)

    val glass = rememberDeventraGlassState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraNavyTopBar(
                title = "Acara Saya",
                onBackClick = onBackClick,
                trailingIcon = Icons.Rounded.Add,
                trailingContentDescription = "Buat Acara",
                onTrailingClick = onCreateEventClick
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
                    title = "Kelola Acara Kampus",
                    badgeText = "${uiState.events.size} Acara",
                    modifier = Modifier.padding(horizontal = spacing.margin)
                )
            }

            item {
                DeventraSearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = onSearchQueryChange,
                    placeholder = "Cari acara yang Anda buat...",
                    modifier = Modifier.padding(horizontal = spacing.margin)
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = spacing.margin),
                    horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                ) {
                    items(OrganizerEventFilter.entries, key = { it.name }) { filter ->
                        DeventraCategoryChip(
                            label = filter.label,
                            selected = filter == uiState.selectedFilter,
                            onClick = { onFilterSelected(filter) }
                        )
                    }
                }
            }

            if (uiState.events.isEmpty()) {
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
                        verticalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EventBusy,
                            contentDescription = null,
                            tint = DeventraColors.Secondary,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "Belum ada acara pada kategori ini",
                            style = DeventraThemeTokens.typography.h3,
                            color = DeventraColors.OnSurface
                        )
                        DeventraPrimaryButton(
                            text = "Tampilkan Semua Acara",
                            onClick = onResetFilters
                        )
                    }
                }
            } else {
                items(uiState.events, key = { it.id }) { event ->
                    OrganizerManagedEventCard(
                        event = event,
                        onPrimaryClick = {
                            when (event.publishStatus) {
                                EventPublishStatus.DRAF,
                                EventPublishStatus.DITOLAK -> onEditDraftClick(event.id)
                                EventPublishStatus.SELESAI -> onOpenReportClick(event.id)
                                EventPublishStatus.DIPUBLIKASIKAN,
                                EventPublishStatus.MENUNGGU_TINJAUAN -> onManageEventClick(event.id)
                            }
                        },
                        onCardClick = { onManageEventClick(event.id) },
                        modifier = Modifier.padding(horizontal = spacing.margin)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(spacing.spaceSm)) }
        }
    }
}

@Composable
private fun OrganizerManagedEventCard(
    event: EventItem,
    onPrimaryClick: () -> Unit,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    val isPrimaryAction = event.publishStatus == EventPublishStatus.DIPUBLIKASIKAN
    val actionLabel = when (event.publishStatus) {
        EventPublishStatus.DIPUBLIKASIKAN -> "Kelola Acara"
        EventPublishStatus.MENUNGGU_TINJAUAN -> "Lihat Detail"
        EventPublishStatus.DRAF -> "Lanjutkan Edit"
        EventPublishStatus.DITOLAK -> "Revisi Acara"
        EventPublishStatus.SELESAI -> "Lihat Laporan"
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
            .clickable(onClick = onCardClick)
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
            Box(modifier = Modifier.padding(10.dp)) {
                when (event.publishStatus) {
                    EventPublishStatus.DIPUBLIKASIKAN -> DeventraStatusBadge(
                        text = event.publishStatus.label,
                        containerColor = DeventraColors.SurfaceContainerLowest,
                        contentColor = DeventraColors.DeepNavy
                    )
                    EventPublishStatus.MENUNGGU_TINJAUAN -> DeventraStatusBadge(
                        text = event.publishStatus.label,
                        containerColor = DeventraColors.TertiaryFixed,
                        contentColor = DeventraColors.OnTertiaryFixedVariant
                    )
                    EventPublishStatus.DRAF -> DeventraStatusBadge(
                        text = event.publishStatus.label,
                        containerColor = DeventraColors.SurfaceContainer,
                        contentColor = DeventraColors.OnSurfaceVariant
                    )
                    EventPublishStatus.DITOLAK -> DeventraSemanticBadge(
                        text = event.publishStatus.label,
                        tone = SemanticTone.ERROR
                    )
                    EventPublishStatus.SELESAI -> DeventraSemanticBadge(
                        text = event.publishStatus.label,
                        tone = SemanticTone.INFO
                    )
                }
            }
        }

        Text(
            text = event.title,
            style = DeventraThemeTokens.typography.h3,
            color = DeventraColors.OnSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.CalendarToday,
                contentDescription = null,
                tint = DeventraColors.OnSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "${event.dateTime} • ${event.location}",
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Groups,
                    contentDescription = null,
                    tint = DeventraColors.OnSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (event.publishStatus == EventPublishStatus.DRAF) {
                        "Kuota: ${event.totalQuota} Peserta"
                    } else {
                        "${event.registeredCount} / ${event.totalQuota} Peserta"
                    },
                    style = DeventraThemeTokens.typography.labelMd,
                    color = DeventraColors.OnSurface
                )
            }

            if (isPrimaryAction) {
                Button(
                    onClick = onPrimaryClick,
                    shape = DeventraShapes.Control,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeventraColors.DeepNavy,
                        contentColor = DeventraColors.OnPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = actionLabel,
                        style = DeventraThemeTokens.typography.labelMd
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onPrimaryClick,
                    shape = DeventraShapes.Control,
                    border = androidx.compose.foundation.BorderStroke(
                        DeventraThemeTokens.dimensions.borderWidth,
                        DeventraColors.OutlineVariant
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = actionLabel,
                        style = DeventraThemeTokens.typography.labelMd,
                        color = DeventraColors.DeepNavy
                    )
                }
            }
        }
    }
}
