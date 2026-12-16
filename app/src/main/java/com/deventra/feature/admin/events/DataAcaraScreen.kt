package com.deventra.feature.admin.events

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.deventra.core.components.DeventraSearchBar
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBadge
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.OrganizerKpiStatCard
import com.deventra.core.components.SemanticTone
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.EventCategory
import com.deventra.data.model.EventItem
import com.deventra.data.model.EventPublishStatus

/**
 * Adaptasi mobile portrait vertikal untuk halaman data_acara (tanpa tabel desktop).
 */
@Composable
fun DataAcaraScreen(
    uiState: DataAcaraAdminUiState,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (EventCategory) -> Unit,
    onStatusSelected: (DataAcaraStatusFilter) -> Unit,
    onResetFilters: () -> Unit,
    onEventDetailClick: (String) -> Unit,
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
                title = "Manajemen Data Acara",
                onBackClick = onBackClick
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
                Column(
                    modifier = Modifier.padding(horizontal = spacing.margin),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DeventraGoldAccentSectionHeader(
                        title = "Ringkasan Data Acara",
                        badgeText = "${uiState.totalEvents} Acara"
                    )
                    Text(
                        text = "Pantau seluruh acara akademik, organisasi, dan kemahasiswaan UII.",
                        style = DeventraThemeTokens.typography.bodyMd,
                        color = DeventraColors.OnSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OrganizerKpiStatCard(
                            icon = Icons.AutoMirrored.Rounded.EventNote,
                            value = uiState.totalEvents.toString(),
                            label = "Total Acara Terdaftar",
                            modifier = Modifier.weight(1f)
                        )
                        OrganizerKpiStatCard(
                            icon = Icons.Rounded.CheckCircle,
                            value = uiState.publishedEvents.toString(),
                            label = "Dipublikasikan",
                            modifier = Modifier.weight(1f),
                            iconTint = DeventraColors.Success,
                            iconContainerColor = DeventraColors.SuccessContainer
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OrganizerKpiStatCard(
                            icon = Icons.Rounded.PendingActions,
                            value = uiState.pendingReviewEvents.toString(),
                            label = "Menunggu Tinjauan",
                            modifier = Modifier.weight(1f),
                            iconTint = DeventraColors.Warning,
                            iconContainerColor = DeventraColors.WarningContainer
                        )
                        OrganizerKpiStatCard(
                            icon = Icons.Rounded.Groups,
                            value = uiState.totalRegistrations.toString(),
                            label = "Total Partisipasi",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = spacing.margin),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DeventraSearchBar(
                        query = uiState.searchQuery,
                        onQueryChange = onSearchQueryChange,
                        placeholder = "Cari judul acara, lokasi, atau penyelenggara..."
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Menampilkan ${uiState.events.size} dari ${uiState.totalEvents} acara",
                            style = DeventraThemeTokens.typography.caption,
                            color = DeventraColors.OnSurfaceVariant
                        )
                        if (uiState.searchQuery.isNotBlank() ||
                            uiState.selectedCategory != EventCategory.SEMUA ||
                            uiState.selectedStatus != DataAcaraStatusFilter.SEMUA
                        ) {
                            TextButton(onClick = onResetFilters) {
                                Icon(
                                    imageVector = Icons.Rounded.RestartAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("Reset", style = DeventraThemeTokens.typography.labelMd)
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = spacing.margin),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DataAcaraStatusFilter.entries.forEach { filter ->
                        DeventraCategoryChip(
                            label = filter.label,
                            selected = uiState.selectedStatus == filter,
                            onClick = { onStatusSelected(filter) }
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = spacing.margin),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EventCategory.entries.forEach { cat ->
                        DeventraCategoryChip(
                            label = cat.label,
                            selected = uiState.selectedCategory == cat,
                            onClick = { onCategorySelected(cat) }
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Tidak ada data acara sesuai filter",
                            style = DeventraThemeTokens.typography.h3,
                            color = DeventraColors.DeepNavy
                        )
                        OutlinedButton(onClick = onResetFilters) {
                            Text("Reset Filter")
                        }
                    }
                }
            } else {
                items(uiState.events, key = { it.id }) { event ->
                    AdminMobileEventDataCard(
                        event = event,
                        onDetailClick = { onEventDetailClick(event.id) },
                        modifier = Modifier.padding(horizontal = spacing.margin)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun AdminMobileEventDataCard(
    event: EventItem,
    onDetailClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (statusLabel, statusTone) = when (event.publishStatus) {
        EventPublishStatus.DIPUBLIKASIKAN -> "Dipublikasikan" to SemanticTone.SUCCESS
        EventPublishStatus.MENUNGGU_TINJAUAN -> "Menunggu Tinjauan" to SemanticTone.WARNING
        EventPublishStatus.DITOLAK -> "Ditolak" to SemanticTone.ERROR
        EventPublishStatus.DRAF -> "Draf" to SemanticTone.INFO
        EventPublishStatus.SELESAI -> "Selesai" to SemanticTone.INFO
    }
    val progress = if (event.totalQuota > 0) {
        (event.registeredCount.toFloat() / event.totalQuota.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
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
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DeventraStatusBadge(
                text = event.category.label,
                containerColor = DeventraColors.PrimaryFixed,
                contentColor = DeventraColors.NavyDeep
            )
            DeventraSemanticBadge(text = statusLabel, tone = statusTone)
        }

        Text(
            text = event.title,
            style = DeventraThemeTokens.typography.h3,
            color = DeventraColors.NavyDeep,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Business,
                    contentDescription = null,
                    tint = DeventraColors.Secondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = event.organizer,
                    style = DeventraThemeTokens.typography.labelMd,
                    color = DeventraColors.OnSurface
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarToday,
                    contentDescription = null,
                    tint = DeventraColors.NavyDeep,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = event.dateTime,
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.OnSurfaceVariant
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = DeventraColors.NavyDeep,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = event.location,
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.OnSurfaceVariant
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Kapasitas Peserta",
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.OnSurfaceVariant
                )
                Text(
                    text = "${event.registeredCount} / ${event.totalQuota}",
                    style = DeventraThemeTokens.typography.labelMd,
                    color = DeventraColors.NavyDeep
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(DeventraShapes.Pill),
                color = DeventraColors.NavyDeep,
                trackColor = DeventraColors.SurfaceContainer
            )
        }

        val isPendingReview = event.publishStatus == EventPublishStatus.MENUNGGU_TINJAUAN
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onDetailClick,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                shape = DeventraShapes.Control,
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                Text(
                    text = "Lihat Detail",
                    style = DeventraThemeTokens.typography.labelMd,
                    color = DeventraColors.NavyDeep
                )
            }
            Button(
                onClick = onDetailClick,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                shape = DeventraShapes.Control,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isPendingReview) DeventraColors.GoldMuted else DeventraColors.NavyDeep,
                    contentColor = if (isPendingReview) DeventraColors.NavyDeep else Color.White
                ),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                Text(
                    text = if (isPendingReview) "Moderasi" else "Tinjau",
                    style = DeventraThemeTokens.typography.labelMd.copy(
                        fontWeight = if (isPendingReview) FontWeight.Bold else FontWeight.SemiBold
                    )
                )
            }
        }
    }
}
