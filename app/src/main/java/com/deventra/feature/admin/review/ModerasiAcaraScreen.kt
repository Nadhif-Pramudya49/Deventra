package com.deventra.feature.admin.review

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.deventra.core.components.AdminNavTab
import com.deventra.core.components.AdminSegmentedReviewTabs
import com.deventra.core.components.DeventraAdminBottomBar
import com.deventra.core.components.DeventraCategoryChip
import com.deventra.core.components.DeventraEventImage
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraSearchBar
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBadge
import com.deventra.core.components.DeventraStatusBarIconEffect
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
fun ModerasiAcaraScreen(
    uiState: ModerasiAcaraUiState,
    onSearchQueryChange: (String) -> Unit,
    onFilterSelected: (ModerationEventFilter) -> Unit,
    onSwitchToVerifikasiClick: () -> Unit,
    onEventClick: (String) -> Unit,
    onQuickApproveClick: (String) -> Unit,
    onNotificationClick: () -> Unit,
    onClearFeedback: () -> Unit,
    onBackClick: () -> Unit,
    onBottomTabSelected: (AdminNavTab) -> Unit,
    modifier: Modifier = Modifier,
    hasUnreadNotifications: Boolean = false
) {
    val spacing = DeventraThemeTokens.spacing
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingQuickApproveEvent by remember { mutableStateOf<EventItem?>(null) }
    DeventraStatusBarIconEffect(lightIcons = true)

    LaunchedEffect(uiState.feedbackMessage) {
        uiState.feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearFeedback()
        }
    }

    val glass = rememberDeventraGlassState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            DeventraNavyTopBar(
                title = "Tinjauan & Moderasi",
                onBackClick = onBackClick,
                trailingIcon = Icons.Rounded.Notifications,
                trailingContentDescription = "Notifikasi",
                onTrailingClick = onNotificationClick,
                showTrailingBadge = hasUnreadNotifications
            )
        },
        bottomBar = {
            DeventraAdminBottomBar(
                glassState = glass,
                selectedTab = AdminNavTab.TINJAUAN,
                onTabSelected = onBottomTabSelected
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding.withoutBottom())
                .deventraGlassSource(glass),
            contentPadding = PaddingValues(vertical = spacing.margin).plusBottom(innerPadding.calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = spacing.margin),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DeventraGoldAccentSectionHeader(
                        title = "Moderasi Acara",
                        badgeText = "${uiState.pendingCount} Menunggu"
                    )
                    AdminSegmentedReviewTabs(
                        selectedIndex = 1,
                        onSelectTab = { index -> if (index == 0) onSwitchToVerifikasiClick() }
                    )
                    DeventraSearchBar(
                        query = uiState.searchQuery,
                        onQueryChange = onSearchQueryChange,
                        placeholder = "Cari judul acara atau penyelenggara..."
                    )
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
                    ModerationEventFilter.entries.forEach { filter ->
                        DeventraCategoryChip(
                            label = if (filter == ModerationEventFilter.MENUNGGU_TINJAUAN && uiState.pendingCount > 0) {
                                "${filter.label} (${uiState.pendingCount})"
                            } else {
                                filter.label
                            },
                            selected = uiState.selectedFilter == filter,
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Tidak ada acara pada antrean ini",
                            style = DeventraThemeTokens.typography.h3,
                            color = DeventraColors.DeepNavy
                        )
                        Text(
                            text = "Pilih filter status lain untuk meninjau daftar acara kampus.",
                            style = DeventraThemeTokens.typography.bodyMd,
                            color = DeventraColors.OnSurfaceVariant
                        )
                    }
                }
            } else {
                items(uiState.events, key = { it.id }) { event ->
                    ModerationEventCard(
                        event = event,
                        onDetailClick = { onEventClick(event.id) },
                        onQuickApproveClick = { pendingQuickApproveEvent = event },
                        modifier = Modifier.padding(horizontal = spacing.margin)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }

    val confirmTarget = pendingQuickApproveEvent
    if (confirmTarget != null) {
        AlertDialog(
            onDismissRequest = { pendingQuickApproveEvent = null },
            containerColor = DeventraColors.SurfaceContainerLowest,
            title = {
                Text(
                    text = "Setujui & Publikasikan Acara?",
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.DeepNavy
                )
            },
            text = {
                Text(
                    text = "Acara \"${confirmTarget.title}\" oleh ${confirmTarget.organizer} akan langsung dipublikasikan ke katalog seluruh Peserta UII.",
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = DeventraColors.OnSurfaceVariant
                )
            },
            dismissButton = {
                TextButton(onClick = { pendingQuickApproveEvent = null }) {
                    Text("Batal", color = DeventraColors.OnSurfaceVariant)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingQuickApproveEvent = null
                        onQuickApproveClick(confirmTarget.id)
                    },
                    shape = DeventraShapes.Control,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeventraColors.DeepNavy,
                        contentColor = DeventraColors.OnPrimary
                    )
                ) {
                    Text("Ya, Publikasikan", style = DeventraThemeTokens.typography.labelMd)
                }
            }
        )
    }
}

@Composable
private fun ModerationEventCard(
    event: EventItem,
    onDetailClick: () -> Unit,
    onQuickApproveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (statusLabel, statusTone) = when (event.publishStatus) {
        EventPublishStatus.MENUNGGU_TINJAUAN -> "Menunggu Tinjauan" to SemanticTone.WARNING
        EventPublishStatus.DIPUBLIKASIKAN -> "Dipublikasikan" to SemanticTone.SUCCESS
        EventPublishStatus.DITOLAK -> "Ditolak" to SemanticTone.ERROR
        EventPublishStatus.SELESAI -> "Selesai" to SemanticTone.INFO
        EventPublishStatus.DRAF -> "Draf" to SemanticTone.INFO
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
            .clickable(onClick = onDetailClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DeventraStatusBadge(
                    text = event.category.label,
                    containerColor = DeventraColors.SurfaceContainerLowest,
                    contentColor = DeventraColors.DeepNavy
                )
                DeventraSemanticBadge(text = statusLabel, tone = statusTone)
            }
        }

        Text(
            text = event.title,
            style = DeventraThemeTokens.typography.h3,
            color = DeventraColors.DeepNavy
        )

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
            if (event.isOrganizerVerified) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = "Panitia Terverifikasi",
                    tint = DeventraColors.MutedGoldAccent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CalendarToday,
                contentDescription = null,
                tint = DeventraColors.OnSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "${event.dateTime} • ${event.location}",
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onDetailClick,
                modifier = Modifier.weight(1f),
                shape = DeventraShapes.Control,
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                Text("Lihat Detail", style = DeventraThemeTokens.typography.labelMd)
            }
            if (event.publishStatus == EventPublishStatus.MENUNGGU_TINJAUAN) {
                Button(
                    onClick = onQuickApproveClick,
                    modifier = Modifier.weight(1f),
                    shape = DeventraShapes.Control,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeventraColors.DeepNavy,
                        contentColor = DeventraColors.OnPrimary
                    ),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Setujui", style = DeventraThemeTokens.typography.labelMd)
                }
            }
        }
    }
}
