package com.deventra.feature.shared

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deventra.core.components.DeventraCategoryChip
import com.deventra.core.components.DeventraGoldHighlightBadge
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraSecondaryButton
import com.deventra.core.components.DeventraStatusBadge
import com.deventra.core.components.DeventraStatusBarIconEffect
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

    DeventraStatusBarIconEffect(
        lightIcons = true,
        lightNavigationIcons = false
    )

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
            // Header Ringkasan Notifikasi
            item(key = "header_banner") {
                NotificationHeaderBanner(
                    unreadCount = uiState.unreadCount,
                    totalCount = uiState.totalCount,
                    onMarkAllReadClick = onMarkAllReadClick
                )
            }

            // Baris Filter Kategori Horizontal
            item(key = "filter_bar") {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                ) {
                    items(NotificationFilter.entries.toTypedArray()) { filter ->
                        val label = when (filter) {
                            NotificationFilter.BELUM_DIBACA -> "${filter.label} (${uiState.unreadCount})"
                            NotificationFilter.SEMUA -> "${filter.label} (${uiState.totalCount})"
                            else -> filter.label
                        }
                        DeventraCategoryChip(
                            label = label,
                            selected = filter == uiState.selectedFilter,
                            onClick = { onFilterSelected(filter) }
                        )
                    }
                }
            }

            // Tampilan Kosong / List Card Notifikasi
            if (uiState.notifications.isEmpty()) {
                item(key = "empty_notif") {
                    EmptyNotificationCard(
                        selectedFilter = uiState.selectedFilter,
                        onResetFilter = { onFilterSelected(NotificationFilter.SEMUA) }
                    )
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
private fun NotificationHeaderBanner(
    unreadCount: Int,
    totalCount: Int,
    onMarkAllReadClick: () -> Unit
) {
    val spacing = DeventraThemeTokens.spacing

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DeventraShapes.Card)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        DeventraColors.NavyDeep,
                        DeventraColors.NavyDark
                    )
                )
            )
            .border(
                width = 1.dp,
                color = DeventraColors.GoldMuted.copy(alpha = 0.4f),
                shape = DeventraShapes.Card
            )
            .padding(spacing.spaceMd)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                if (unreadCount > 0) DeventraColors.GoldMuted else Color.Gray
                            )
                    )
                    Text(
                        text = if (unreadCount > 0) "$unreadCount Pesan Belum Dibaca" else "Semua Pesan Telah Dibaca",
                        style = DeventraThemeTokens.typography.labelLg.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.3.sp
                        ),
                        color = Color.White
                    )
                }
                Text(
                    text = "Total $totalCount pemberitahuan aktivitas & acara",
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.GoldCream.copy(alpha = 0.85f)
                )
            }

            AnimatedVisibility(
                visible = unreadCount > 0,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Row(
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(DeventraColors.GoldCream)
                        .clickable(onClick = onMarkAllReadClick)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DoneAll,
                        contentDescription = null,
                        tint = DeventraColors.NavyDeep,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tandai Dibaca",
                        style = DeventraThemeTokens.typography.caption.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = DeventraColors.NavyDeep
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

    val (icon, iconBgColor, iconTintColor) = getCategoryVisuals(item.category)

    val cardBg = if (item.isRead) {
        DeventraColors.SurfaceContainerLowest
    } else {
        DeventraColors.NavyDeep.copy(alpha = 0.05f)
    }

    val borderColor = if (item.isRead) {
        DeventraColors.OutlineVariant
    } else {
        DeventraColors.NavyDeep.copy(alpha = 0.30f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DeventraShapes.Card)
            .background(cardBg)
            .border(
                width = DeventraThemeTokens.dimensions.borderWidth,
                color = borderColor,
                shape = DeventraShapes.Card
            )
            .clickable(onClick = onClick)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Garis Aksen Emas di Sisi Kiri untuk Notifikasi Belum Dibaca
            if (!item.isRead) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .heightIn(min = 88.dp)
                        .background(DeventraColors.GoldMuted)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.spaceMd),
                verticalArrangement = Arrangement.spacedBy(spacing.spaceSm)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm),
                        modifier = Modifier.weight(1f)
                    ) {
                        // Icon Circle Kategori Notifikasi
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(iconBgColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = iconTintColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column {
                            if (!item.isRead) {
                                DeventraGoldHighlightBadge(text = item.category)
                            } else {
                                DeventraStatusBadge(text = item.category)
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = DeventraColors.OnSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = item.timeAgo,
                            style = DeventraThemeTokens.typography.caption,
                            color = DeventraColors.OnSurfaceVariant
                        )
                    }
                }

                Text(
                    text = item.title,
                    style = DeventraThemeTokens.typography.labelLg.copy(
                        fontWeight = if (!item.isRead) FontWeight.Bold else FontWeight.SemiBold
                    ),
                    color = DeventraColors.NavyDeep
                )

                Text(
                    text = item.message,
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = DeventraColors.OnSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!item.isRead) {
                        Text(
                            text = "• Belum Dibaca",
                            style = DeventraThemeTokens.typography.caption.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = DeventraColors.GoldMuted
                        )
                    } else {
                        Text(
                            text = "Sudah Dibaca",
                            style = DeventraThemeTokens.typography.caption,
                            color = DeventraColors.OnSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Buka Detail",
                            style = DeventraThemeTokens.typography.caption.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = DeventraColors.NavyDeep
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = DeventraColors.NavyDeep,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyNotificationCard(
    selectedFilter: NotificationFilter,
    onResetFilter: () -> Unit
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
            .padding(spacing.spaceLg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(DeventraColors.GoldCream.copy(alpha = 0.6f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.NotificationsNone,
                contentDescription = null,
                tint = DeventraColors.NavyDeep,
                modifier = Modifier.size(32.dp)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (selectedFilter == NotificationFilter.SEMUA) "Tidak ada notifikasi" else "Tidak ada notifikasi pada kategori ini",
                style = DeventraThemeTokens.typography.h3,
                color = DeventraColors.NavyDeep
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Seluruh pemberitahuan jadwal acara, tiket digital, dan sertifikat Anda akan tampil di sini.",
                style = DeventraThemeTokens.typography.bodyMd,
                color = DeventraColors.OnSurfaceVariant
            )
        }

        if (selectedFilter != NotificationFilter.SEMUA) {
            DeventraSecondaryButton(
                text = "Tampilkan Semua Notifikasi",
                onClick = onResetFilter
            )
        }
    }
}

private fun getCategoryVisuals(category: String): Triple<ImageVector, Color, Color> {
    return when {
        category.contains("Sertifikat", ignoreCase = true) -> Triple(
            Icons.Rounded.WorkspacePremium,
            DeventraColors.GoldCream,
            DeventraColors.NavyDeep
        )
        category.contains("Verifikasi", ignoreCase = true) ||
                category.contains("Admin", ignoreCase = true) -> Triple(
            Icons.Rounded.VerifiedUser,
            Color(0xFFE8EAF6),
            Color(0xFF283593)
        )
        category.contains("Tiket", ignoreCase = true) ||
                category.contains("Pendaftaran", ignoreCase = true) -> Triple(
            Icons.Rounded.ConfirmationNumber,
            Color(0xFFE8F5E9),
            Color(0xFF2E7D32)
        )
        category.contains("Acara", ignoreCase = true) ||
                category.contains("Jadwal", ignoreCase = true) -> Triple(
            Icons.Rounded.EventAvailable,
            Color(0xFFE3F2FD),
            Color(0xFF1565C0)
        )
        else -> Triple(
            Icons.Rounded.Campaign,
            Color(0xFFFFF3E0),
            Color(0xFFE65100)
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
                        message = "Seminar Nasional AI dimulai pukul 08:30 WIB di Gedung Auditorium UII.",
                        timeAgo = "15 menit lalu",
                        category = "Jadwal Acara",
                        isRead = false
                    ),
                    NotificationItem(
                        id = "2",
                        recipientId = "pratinjau",
                        title = "Sertifikat Kelulusan Siap",
                        message = "E-Sertifikat Workshop UI/UX telah diterbitkan dan dapat diunduh.",
                        timeAgo = "1 jam lalu",
                        category = "Sertifikat",
                        isRead = true
                    )
                ),
                unreadCount = 1,
                totalCount = 2
            ),
            onFilterSelected = {},
            onNotificationItemClick = {},
            onMarkAllReadClick = {},
            onBackClick = {}
        )
    }
}