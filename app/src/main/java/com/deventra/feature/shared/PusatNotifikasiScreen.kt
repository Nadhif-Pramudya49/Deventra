package com.deventra.feature.shared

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraCategoryChip
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraStatusBadge
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.NotificationItem

@Composable
fun PusatNotifikasiScreen(
    uiState: PusatNotifikasiUiState,
    onFilterSelected: (NotificationFilter) -> Unit,
    onNotificationItemClick: (NotificationItem) -> Unit,
    onMarkAllReadClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraNavyTopBar(
                title = "Pusat Notifikasi",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(spacing.margin),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            item(key = "filter_bar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)) {
                        NotificationFilter.entries.forEach { filter ->
                            val label = if (filter == NotificationFilter.BELUM_DIBACA) {
                                "${filter.label} (${uiState.unreadCount})"
                            } else {
                                filter.label
                            }
                            DeventraCategoryChip(
                                label = label,
                                selected = filter == uiState.selectedFilter,
                                onClick = { onFilterSelected(filter) }
                            )
                        }
                    }

                    if (uiState.unreadCount > 0) {
                        Row(
                            modifier = Modifier
                                .clip(DeventraShapes.Small)
                                .clickable(onClick = onMarkAllReadClick)
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DoneAll,
                                contentDescription = null,
                                tint = DeventraColors.Secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Tandai Dibaca",
                                style = DeventraThemeTokens.typography.labelMd,
                                color = DeventraColors.Secondary
                            )
                        }
                    }
                }
            }

            if (uiState.notifications.isEmpty()) {
                item(key = "empty_notif") {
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
                            .padding(spacing.spaceLg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsNone,
                            contentDescription = null,
                            tint = DeventraColors.OnSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "Tidak ada notifikasi baru",
                            style = DeventraThemeTokens.typography.h3,
                            color = DeventraColors.OnSurface
                        )
                        Text(
                            text = "Seluruh pemberitahuan acara dan tiket Anda telah dibaca.",
                            style = DeventraThemeTokens.typography.bodyMd,
                            color = DeventraColors.OnSurfaceVariant
                        )
                    }
                }
            } else {
                items(
                    items = uiState.notifications,
                    key = { it.id }
                ) { item ->
                    NotificationCard(
                        item = item,
                        onClick = { onNotificationItemClick(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(
    item: NotificationItem,
    onClick: () -> Unit
) {
    val spacing = DeventraThemeTokens.spacing
    val bgColor = if (item.isRead) {
        DeventraColors.SurfaceContainerLowest
    } else {
        DeventraColors.PrimaryFixed.copy(alpha = 0.35f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DeventraShapes.Card)
            .background(bgColor)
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
            DeventraStatusBadge(text = item.category)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.timeAgo,
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.OnSurfaceVariant
                )
                if (!item.isRead) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(DeventraColors.Error)
                    )
                }
            }
        }

        Text(
            text = item.title,
            style = DeventraThemeTokens.typography.labelLg,
            color = DeventraColors.OnSurface
        )
        Text(
            text = item.message,
            style = DeventraThemeTokens.typography.bodyMd,
            color = DeventraColors.OnSurfaceVariant
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun PusatNotifikasiScreenPreview() {
    DeventraTheme {
        PusatNotifikasiScreen(
            uiState = PusatNotifikasiUiState(
                notifications = listOf(
                    NotificationItem(
                        id = "1",
                        recipientId = "pratinjau",
                        title = "Pengingat Acara Besok",
                        message = "Seminar Nasional dimulai pukul 08:30 WIB.",
                        timeAgo = "15 menit lalu",
                        category = "Jadwal Acara",
                        isRead = false
                    )
                ),
                unreadCount = 1
            ),
            onFilterSelected = {},
            onNotificationItemClick = {},
            onMarkAllReadClick = {},
            onBackClick = {}
        )
    }
}
