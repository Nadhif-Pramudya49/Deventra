package com.deventra.feature.admin.dashboard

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.PendingActions
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deventra.core.components.AdminAuditLogRowCard
import com.deventra.core.components.AdminNavTab
import com.deventra.core.components.AdminQuickNavCard
import com.deventra.core.components.DeventraAdminBottomBar
import com.deventra.core.components.DeventraAdminBrandTopBar
import com.deventra.core.components.DeventraStatusBadge
import com.deventra.core.components.OrganizerKpiStatCard
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens

@Composable
fun RingkasanAdminScreen(
    uiState: RingkasanAdminUiState,
    onOpenVerifikasiPanitiaClick: () -> Unit,
    onOpenModerasiAcaraClick: () -> Unit,
    onOpenDataAcaraClick: () -> Unit,
    onOpenKategoriAcaraClick: () -> Unit,
    onOpenLaporanAnalitikClick: () -> Unit,
    onOpenManajemenPenggunaClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onBottomTabSelected: (AdminNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraAdminBrandTopBar(
                avatarUrl = uiState.admin?.avatarUrl,
                hasUnreadNotifications = uiState.hasUnreadNotifications,
                onNotificationClick = onNotificationClick,
                onAvatarClick = { onBottomTabSelected(AdminNavTab.PROFIL) }
            )
        },
        bottomBar = {
            DeventraAdminBottomBar(
                selectedTab = AdminNavTab.RINGKASAN,
                onTabSelected = onBottomTabSelected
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
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Akses Terotorisasi",
                            style = DeventraThemeTokens.typography.caption.copy(fontWeight = FontWeight.SemiBold),
                            color = DeventraColors.Secondary
                        )
                        DeventraStatusBadge(
                            text = "Mode Admin",
                            containerColor = DeventraColors.TertiaryFixed,
                            contentColor = DeventraColors.OnTertiaryFixedVariant
                        )
                    }
                    Text(
                        text = "Selamat Datang, ${uiState.admin?.name ?: "Admin Deventra"}",
                        style = DeventraThemeTokens.typography.h1,
                        color = DeventraColors.DeepNavy
                    )
                    Text(
                        text = "Ringkasan operasional, verifikasi panitia, moderasi acara, dan tata kelola UII.",
                        style = DeventraThemeTokens.typography.bodyMd,
                        color = DeventraColors.OnSurfaceVariant
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OrganizerKpiStatCard(
                            icon = Icons.Outlined.Group,
                            value = uiState.totalUsers.toString(),
                            label = "Total Pengguna (${uiState.participantCount} Peserta)",
                            modifier = Modifier.weight(1f)
                        )
                        OrganizerKpiStatCard(
                            icon = Icons.Outlined.VerifiedUser,
                            value = uiState.verifiedOrganizerCount.toString(),
                            label = "Panitia Terverifikasi",
                            modifier = Modifier.weight(1f),
                            iconTint = DeventraColors.OnTertiaryFixedVariant,
                            iconContainerColor = DeventraColors.TertiaryFixed
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OrganizerKpiStatCard(
                            icon = Icons.Outlined.EventAvailable,
                            value = uiState.publishedEventsCount.toString(),
                            label = "Acara Dipublikasikan",
                            modifier = Modifier.weight(1f),
                            iconTint = DeventraColors.Success,
                            iconContainerColor = DeventraColors.SuccessContainer
                        )
                        OrganizerKpiStatCard(
                            icon = Icons.Outlined.ConfirmationNumber,
                            value = uiState.totalRegistrations.toString(),
                            label = "Total Pendaftaran",
                            modifier = Modifier.weight(1f),
                            valueColor = DeventraColors.DeepNavy
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Tugas Menunggu Tindakan",
                    style = DeventraThemeTokens.typography.h2,
                    color = DeventraColors.DeepNavy
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminPendingActionCard(
                        icon = Icons.Outlined.VerifiedUser,
                        title = "Verifikasi Panitia Menunggu",
                        count = uiState.pendingVerificationsCount,
                        badgeLabel = "Perlu Tinjauan",
                        accentContainer = DeventraColors.WarningContainer,
                        accentTint = DeventraColors.Warning,
                        onReviewClick = onOpenVerifikasiPanitiaClick
                    )
                    AdminPendingActionCard(
                        icon = Icons.Outlined.PendingActions,
                        title = "Pengajuan Acara Menunggu Tinjauan",
                        count = uiState.pendingEventsCount,
                        badgeLabel = "Moderasi",
                        accentContainer = DeventraColors.PrimaryFixed,
                        accentTint = DeventraColors.DeepNavy,
                        onReviewClick = onOpenModerasiAcaraClick
                    )
                }
            }

            item {
                Text(
                    text = "Navigasi Cepat",
                    style = DeventraThemeTokens.typography.h2,
                    color = DeventraColors.DeepNavy
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminQuickNavCard(
                            icon = Icons.Outlined.FactCheck,
                            title = "Verifikasi Panitia",
                            subtitle = "${uiState.pendingVerificationsCount} menunggu",
                            onClick = onOpenVerifikasiPanitiaClick,
                            modifier = Modifier.weight(1f)
                        )
                        AdminQuickNavCard(
                            icon = Icons.Outlined.EventAvailable,
                            title = "Moderasi Acara",
                            subtitle = "${uiState.pendingEventsCount} pengajuan",
                            onClick = onOpenModerasiAcaraClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminQuickNavCard(
                            icon = Icons.Outlined.TableChart,
                            title = "Data Acara",
                            subtitle = "${uiState.totalEventsCount} total acara",
                            onClick = onOpenDataAcaraClick,
                            modifier = Modifier.weight(1f)
                        )
                        AdminQuickNavCard(
                            icon = Icons.Outlined.Category,
                            title = "Kategori Acara",
                            subtitle = "${uiState.activeCategoriesCount} aktif",
                            onClick = onOpenKategoriAcaraClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminQuickNavCard(
                            icon = Icons.Outlined.Group,
                            title = "Manajemen Pengguna",
                            subtitle = "${uiState.totalUsers} akun UII",
                            onClick = onOpenManajemenPenggunaClick,
                            modifier = Modifier.weight(1f)
                        )
                        AdminQuickNavCard(
                            icon = Icons.Outlined.Assessment,
                            title = "Laporan & Audit",
                            subtitle = "${uiState.recentAuditLogs.size}+ log aktivitas",
                            onClick = onOpenLaporanAnalitikClick,
                            modifier = Modifier.weight(1f),
                            iconTint = DeventraColors.OnTertiaryFixedVariant,
                            iconBg = DeventraColors.TertiaryFixed
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Aktivitas Platform Terbaru",
                        style = DeventraThemeTokens.typography.h2,
                        color = DeventraColors.DeepNavy
                    )
                    Text(
                        text = "Lihat Semua",
                        style = DeventraThemeTokens.typography.labelMd,
                        color = DeventraColors.Secondary,
                        modifier = Modifier.clickable(onClick = onOpenLaporanAnalitikClick)
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.recentAuditLogs.forEach { log ->
                        AdminAuditLogRowCard(log = log)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun AdminPendingActionCard(
    icon: ImageVector,
    title: String,
    count: Int,
    badgeLabel: String,
    accentContainer: Color,
    accentTint: Color,
    onReviewClick: () -> Unit
) {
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
            .clickable(onClick = onReviewClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(DeventraShapes.Control)
                .background(accentContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentTint,
                modifier = Modifier.size(22.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = DeventraThemeTokens.typography.labelLg,
                color = DeventraColors.OnSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "$count antrean $badgeLabel",
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.OnSurfaceVariant
                )
            }
        }
        Button(
            onClick = onReviewClick,
            shape = DeventraShapes.Control,
            colors = ButtonDefaults.buttonColors(
                containerColor = DeventraColors.DeepNavy,
                contentColor = DeventraColors.OnPrimary
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Tinjau",
                style = DeventraThemeTokens.typography.labelMd
            )
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
