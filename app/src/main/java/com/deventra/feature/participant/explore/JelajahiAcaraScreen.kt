package com.deventra.feature.participant.explore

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
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.EventBusy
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraBrandTopBar
import com.deventra.core.components.DeventraCategoryChip
import com.deventra.core.components.DeventraEventImage
import com.deventra.core.components.DeventraFilterChipDropdown
import com.deventra.core.components.DeventraParticipantBottomBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraSearchBar
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBadge
import com.deventra.core.components.ParticipantNavTab
import com.deventra.core.components.SemanticTone
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.EventCategory
import com.deventra.data.model.EventDateFilter
import com.deventra.data.model.EventItem

@Composable
fun JelajahiAcaraScreen(
    uiState: JelajahiUiState,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (EventCategory) -> Unit,
    onDateFilterSelected: (String) -> Unit,
    onLocationSelected: (String) -> Unit,
    onResetFilters: () -> Unit,
    onNotificationClick: () -> Unit,
    onEventClick: (EventItem) -> Unit,
    onBottomTabSelected: (ParticipantNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing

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
                selectedTab = ParticipantNavTab.JELAJAHI,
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
                        text = "Jelajahi Acara",
                        style = DeventraThemeTokens.typography.h1,
                        color = DeventraColors.DeepNavy
                    )
                    DeventraStatusBadge(
                        text = "${uiState.events.size} Acara Aktif",
                        containerColor = DeventraColors.PrimaryFixed,
                        contentColor = DeventraColors.DeepNavy
                    )
                }
            }

            item {
                DeventraSearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = onSearchQueryChange,
                    placeholder = "Cari acara, organisasi, atau topik...",
                    modifier = Modifier.padding(horizontal = spacing.margin)
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = spacing.margin),
                    horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                ) {
                    items(uiState.categories, key = { it.name }) { category ->
                        DeventraCategoryChip(
                            label = category.label,
                            selected = category == uiState.selectedCategory,
                            onClick = { onCategorySelected(category) }
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.margin),
                    horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                ) {
                    DeventraFilterChipDropdown(
                        selectedValue = uiState.selectedDateFilter.label,
                        options = EventDateFilter.entries.map { it.label },
                        onSelected = onDateFilterSelected,
                        isActiveFilter = uiState.selectedDateFilter != EventDateFilter.SEMUA,
                        modifier = Modifier.weight(1f)
                    )
                    DeventraFilterChipDropdown(
                        selectedValue = uiState.selectedLocation,
                        options = uiState.locationOptions,
                        onSelected = onLocationSelected,
                        isActiveFilter = uiState.selectedLocation != "Semua Lokasi",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (uiState.events.isEmpty()) {
                item {
                    ExploreEmptyStateCard(
                        onResetFilters = onResetFilters,
                        modifier = Modifier.padding(horizontal = spacing.margin)
                    )
                }
            } else {
                items(uiState.events, key = { it.id }) { event ->
                    ExploreEventCard(
                        event = event,
                        isAlreadyRegistered = uiState.registeredEventIds.contains(event.id),
                        onClick = { onEventClick(event) },
                        modifier = Modifier.padding(horizontal = spacing.margin)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(spacing.spaceSm)) }
        }
    }
}

@Composable
private fun ExploreEventCard(
    event: EventItem,
    isAlreadyRegistered: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    val borderWidth = DeventraThemeTokens.dimensions.borderWidth

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(DeventraShapes.Card)
            .background(DeventraColors.SurfaceContainerLowest)
            .border(borderWidth, DeventraColors.OutlineVariant, DeventraShapes.Card)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(DeventraColors.SurfaceContainer)
        ) {
            DeventraEventImage(
                posterUrl = event.posterUrl,
                localImageRes = event.localImageRes,
                contentDescription = event.title,
                modifier = Modifier.fillMaxSize()
            )
            DeventraStatusBadge(
                text = event.category.label,
                containerColor = DeventraColors.SurfaceContainerLowest.copy(alpha = 0.94f),
                contentColor = DeventraColors.DeepNavy,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            )
            when {
                isAlreadyRegistered -> {
                    DeventraSemanticBadge(
                        text = "Terdaftar",
                        tone = SemanticTone.SUCCESS,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                    )
                }

                event.isQuotaFull -> {
                    DeventraSemanticBadge(
                        text = "Kuota Penuh",
                        tone = SemanticTone.ERROR,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.spaceMd),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceSm)
        ) {
            Text(
                text = event.title,
                style = DeventraThemeTokens.typography.h3,
                color = DeventraColors.OnSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = event.organizer,
                style = DeventraThemeTokens.typography.labelMd,
                color = DeventraColors.Secondary,
                maxLines = 1,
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
                        text = event.dateTime,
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
                        text = event.location,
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
                    text = if (event.isQuotaFull) {
                        "Kuota Penuh (${event.totalQuota}/${event.totalQuota})"
                    } else {
                        "Sisa ${event.remainingQuota} kuota"
                    },
                    style = DeventraThemeTokens.typography.labelMd,
                    color = if (event.isQuotaFull) DeventraColors.Error else DeventraColors.OnSurfaceVariant
                )

                Text(
                    text = "Lihat Detail →",
                    style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
                    color = DeventraColors.DeepNavy
                )
            }
        }
    }
}

@Composable
private fun ExploreEmptyStateCard(
    onResetFilters: () -> Unit,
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
            imageVector = Icons.Outlined.EventBusy,
            contentDescription = null,
            tint = DeventraColors.Secondary,
            modifier = Modifier.size(40.dp)
        )
        Text(
            text = "Tidak ada acara yang cocok",
            style = DeventraThemeTokens.typography.h3,
            color = DeventraColors.OnSurface
        )
        Text(
            text = "Coba ubah kata kunci pencarian, kategori, tanggal, atau lokasi kampus.",
            style = DeventraThemeTokens.typography.bodyMd,
            color = DeventraColors.OnSurfaceVariant
        )
        Spacer(modifier = Modifier.height(spacing.spaceXs))
        DeventraPrimaryButton(
            text = "Atur Ulang Filter",
            onClick = onResetFilters
        )
    }
}
