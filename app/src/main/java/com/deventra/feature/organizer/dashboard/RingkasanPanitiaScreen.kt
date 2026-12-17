package com.deventra.feature.organizer.dashboard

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraGoldButton
import com.deventra.core.components.DeventraGoldHighlightBadge
import com.deventra.core.components.DeventraOrganizerBottomBar
import com.deventra.core.components.DeventraOrganizerBrandTopBar
import com.deventra.core.components.DeventraQuotaProgressBar
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBadge
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.OrganizerKpiStatCard
import com.deventra.core.components.OrganizerNavTab
import com.deventra.core.components.SectionHeader
import com.deventra.core.components.SemanticTone
import com.deventra.core.components.deventraGlassSource
import com.deventra.core.components.plusBottom
import com.deventra.core.components.rememberDeventraGlassState
import com.deventra.core.components.withoutBottom
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.EventItem
import com.deventra.data.model.OrganizerActivityItem

@Composable
fun RingkasanPanitiaScreen(
    uiState: RingkasanPanitiaUiState,
    onCreateEventClick: () -> Unit,
    onSeeAllEventsClick: () -> Unit,
    onManageEventClick: (String) -> Unit,
    onNotificationClick: () -> Unit,
    onBottomTabSelected: (OrganizerNavTab) -> Unit,
    modifier: Modifier = Modifier,
    onScanClick: (() -> Unit)? = null
) {
    val spacing = DeventraThemeTokens.spacing
    val organizer = uiState.organizer
    DeventraStatusBarIconEffect(lightIcons = true)

    val glass = rememberDeventraGlassState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraOrganizerBrandTopBar(
                avatarUrl = organizer.avatarUrl,
                hasUnreadNotifications = uiState.unreadNotificationCount > 0,
                onNotificationClick = onNotificationClick,
                onAvatarClick = { onBottomTabSelected(OrganizerNavTab.PROFIL) }
            )
        },
        bottomBar = {
            DeventraOrganizerBottomBar(
                glassState = glass,
                selectedTab = OrganizerNavTab.RINGKASAN,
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
            // Hero Panitia Deep Navy (Greeting + Status Terverifikasi + CTA Gold)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.margin)
                        .clip(DeventraShapes.Card)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(DeventraColors.NavyDeep, DeventraColors.NavyDark)
                            )
                        )
                        .padding(spacing.spaceMd),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Halo, ${organizer.name}",
                                style = DeventraThemeTokens.typography.h1,
                                color = Color.White
                            )
                            Text(
                                text = "Panel Panitia • ${organizer.organizationName ?: organizer.faculty}",
                                style = DeventraThemeTokens.typography.bodyMd,
                                color = DeventraColors.GoldCream
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        DeventraGoldHighlightBadge(
                            text = "Terverifikasi",
                            leadingIcon = Icons.Rounded.Verified
                        )
                    }

                    Text(
                        text = "Anda dapat mempublikasikan dan mengelola presensi acara kampus secara langsung.",
                        style = DeventraThemeTokens.typography.bodyMd,
                        color = Color.White.copy(alpha = 0.86f)
                    )

                    DeventraGoldButton(
                        text = "Buat Acara Baru",
                        leadingIcon = Icons.Rounded.Add,
                        onClick = onCreateEventClick
                    )
                }
            }

            // Ringkasan Statistik
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.margin),
                    verticalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                ) {
                    DeventraGoldAccentSectionHeader(title = "Ringkasan Statistik")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                    ) {
                        OrganizerKpiStatCard(
                            icon = Icons.Rounded.EventAvailable,
                            value = uiState.totalEventsCreated.toString(),
                            label = "Total Acara Dibuat",
                            modifier = Modifier.weight(1f)
                        )
                        OrganizerKpiStatCard(
                            icon = Icons.Rounded.Groups,
                            value = uiState.totalRegisteredParticipants.toString(),
                            label = "Total Peserta Terdaftar",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Total Kehadiran Wide Card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(DeventraShapes.Card)
                            .background(DeventraColors.SurfaceContainerLowest)
                            .border(
                                width = DeventraThemeTokens.dimensions.borderWidth,
                                color = DeventraColors.OutlineVariant,
                                shape = DeventraShapes.Card
                            )
                            .padding(spacing.spaceMd),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(DeventraShapes.Control)
                                    .background(DeventraColors.PrimaryFixed.copy(alpha = 0.7f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.HowToReg,
                                    contentDescription = null,
                                    tint = DeventraColors.NavyDeep,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Total Kehadiran Presensi",
                                    style = DeventraThemeTokens.typography.caption,
                                    color = DeventraColors.OnSurfaceVariant
                                )
                                Text(
                                    text = "${uiState.totalAttendanceCount} (${uiState.attendancePercentage}%)",
                                    style = DeventraThemeTokens.typography.h2,
                                    color = DeventraColors.NavyDeep
                                )
                            }
                        }
                        DeventraSemanticBadge(
                            text = if (uiState.attendancePercentage >= 50) "Sangat Baik" else "Aktif",
                            tone = SemanticTone.INFO
                        )
                    }
                }
            }

            // Acara Mendatang
            item {
                SectionHeader(
                    title = "Acara Mendatang",
                    actionText = "Lihat Semua",
                    onActionClick = onSeeAllEventsClick,
                    modifier = Modifier.padding(horizontal = spacing.margin)
                )
            }

            items(uiState.upcomingManagedEvents, key = { it.id }) { event ->
                OrganizerUpcomingEventCard(
                    event = event,
                    onClick = { onManageEventClick(event.id) },
                    modifier = Modifier.padding(horizontal = spacing.margin)
                )
            }

            // Aktivitas Terbaru
            item {
                DeventraGoldAccentSectionHeader(
                    title = "Aktivitas Terbaru",
                    modifier = Modifier.padding(horizontal = spacing.margin)
                )
            }

            items(uiState.recentActivities, key = { it.id }) { activity ->
                OrganizerActivityRowCard(
                    activity = activity,
                    modifier = Modifier.padding(horizontal = spacing.margin)
                )
            }

            item { Spacer(modifier = Modifier.height(spacing.spaceSm)) }
        }
    }
}

@Composable
private fun OrganizerUpcomingEventCard(
    event: EventItem,
    onClick: () -> Unit,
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
            .clickable(onClick = onClick)
            .padding(spacing.spaceMd),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        DeventraStatusBadge(text = event.category.label)

        Text(
            text = event.title,
            style = DeventraThemeTokens.typography.h3,
            color = DeventraColors.OnSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Rounded.CalendarToday,
                    contentDescription = null,
                    tint = DeventraColors.OnSurfaceVariant,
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
                    imageVector = Icons.Rounded.Groups,
                    contentDescription = null,
                    tint = DeventraColors.OnSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${event.registeredCount}/${event.totalQuota} peserta",
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.OnSurfaceVariant
                )
            }
        }

        DeventraQuotaProgressBar(
            registeredCount = event.registeredCount,
            totalQuota = event.totalQuota
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Kelola Acara",
                style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
                color = DeventraColors.DeepNavy
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = DeventraColors.NavyDeep,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun OrganizerActivityRowCard(
    activity: OrganizerActivityItem,
    modifier: Modifier = Modifier
) {
    val icon = if (activity.isCertificateEvent) {
        Icons.Rounded.WorkspacePremium
    } else {
        Icons.Rounded.PersonAdd
    }
    val bg = if (activity.isCertificateEvent) {
        DeventraColors.TertiaryFixed
    } else {
        DeventraColors.PrimaryFixed
    }
    val tint = if (activity.isCertificateEvent) {
        DeventraColors.OnTertiaryFixedVariant
    } else {
        DeventraColors.DeepNavy
    }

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
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(bg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = activity.title,
                style = DeventraThemeTokens.typography.bodyMd,
                color = DeventraColors.OnSurface
            )
            Text(
                text = activity.timeAgo,
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )
        }
    }
}
