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
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deventra.core.components.AdminAuditLogRowCard
import com.deventra.core.components.AdminNavTab
import com.deventra.core.components.AdminQuickNavCard
import com.deventra.core.components.DeventraAdminBottomBar
import com.deventra.core.components.DeventraAdminBrandTopBar
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraGoldHighlightBadge
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.OrganizerKpiStatCard
import com.deventra.core.components.deventraGlassSource
import com.deventra.core.components.plusBottom
import com.deventra.core.components.rememberDeventraGlassState
import com.deventra.core.components.withoutBottom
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
    modifier: Modifier = Modifier,
    onOpenDirektoriInstansiClick: () -> Unit = {}
) {
    val spacing = DeventraThemeTokens.spacing
    DeventraStatusBarIconEffect(lightIcons = true)

    val glass = rememberDeventraGlassState()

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
                glassState = glass,
                selectedTab = AdminNavTab.RINGKASAN,
                onTabSelected = onBottomTabSelected
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding.withoutBottom())
                .deventraGlassSource(glass),
            contentPadding = PaddingValues(spacing.margin).plusBottom(innerPadding.calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            // Hero Banner Administrator Deep Navy
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(DeventraShapes.Card)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(DeventraColors.NavyDeep, DeventraColors.NavyDark)
                            )
                        )
                        .padding(spacing.spaceMd),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Akses Terotorisasi UII",
                            style = DeventraThemeTokens.typography.caption.copy(fontWeight = FontWeight.SemiBold),
                            color = DeventraColors.GoldCream
                        )
                        DeventraGoldHighlightBadge(
                            text = "Mode Admin",
                            leadingIcon = Icons.Rounded.AdminPanelSettings
                        )
                    }
                    Text(
                        text = "Selamat Datang, ${uiState.admin?.name ?: "Admin Deventra"}",
                        style = DeventraThemeTokens.typography.h1,
                        color = Color.White
                    )
                    Text(
                        text = "Ringkasan operasional, verifikasi panitia, moderasi acara, dan tata kelola UII.",
                        style = DeventraThemeTokens.typography.bodyMd,
                        color = Color.White.copy(alpha = 0.86f)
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
                            icon = Icons.Rounded.Group,
                            value = uiState.totalUsers.toString(),
                            label = "Total Pengguna (${uiState.participantCount} Peserta)",
                            modifier = Modifier.weight(1f)
                        )
                        OrganizerKpiStatCard(
                            icon = Icons.Rounded.VerifiedUser,
                            value = uiState.verifiedOrganizerCount.toString(),
                            label = "Panitia Terverifikasi",
                            modifier = Modifier.weight(1f),
                            iconTint = DeventraColors.OnTertiaryFixedVariant,
                            iconContainerColor = DeventraColors.GoldCream
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OrganizerKpiStatCard(
                            icon = Icons.Rounded.EventAvailable,
                            value = uiState.publishedEventsCount.toString(),
                            label = "Acara Dipublikasikan",
                            modifier = Modifier.weight(1f),
                            iconTint = DeventraColors.Success,
                            iconContainerColor = DeventraColors.SuccessContainer
                        )
                        OrganizerKpiStatCard(
                            icon = Icons.Rounded.ConfirmationNumber,
                            value = uiState.totalRegistrations.toString(),
                            label = "Total Pendaftaran",
                            modifier = Modifier.weight(1f),
                            valueColor = DeventraColors.NavyDeep
                        )
                    }
                }
            }

            item {
                DeventraGoldAccentSectionHeader(title = "Tugas Menunggu Tindakan")
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminPendingActionCard(
                        icon = Icons.Rounded.VerifiedUser,
                        title = "Verifikasi Panitia Menunggu",
                        count = uiState.pendingVerificationsCount,
                        badgeLabel = "Perlu Tinjauan",
                        accentContainer = DeventraColors.WarningContainer,
                        accentTint = DeventraColors.Warning,
                        onReviewClick = onOpenVerifikasiPanitiaClick
                    )
                    AdminPendingActionCard(
                        icon = Icons.Rounded.PendingActions,
                        title = "Pengajuan Acara Menunggu Tinjauan",
                        count = uiState.pendingEventsCount,
                        badgeLabel = "Moderasi",
                        accentContainer = DeventraColors.PrimaryFixed,
                        accentTint = DeventraColors.NavyDeep,
                        onReviewClick = onOpenModerasiAcaraClick
                    )
                    if (uiState.pendingOfficialRequestsCount > 0) {
                        AdminPendingActionCard(
                            icon = Icons.Rounded.AccountBalance,
                            title = "Surat Kuasa & Akun Official",
                            count = uiState.pendingOfficialRequestsCount,
                            badgeLabel = "Instansi",
                            accentContainer = DeventraColors.GoldCream,
                            accentTint = DeventraColors.NavyDeep,
                            onReviewClick = onOpenDirektoriInstansiClick
                        )
                    }
                }
            }

            item {
                DeventraGoldAccentSectionHeader(title = "Navigasi Cepat")
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminQuickNavCard(
                            icon = Icons.AutoMirrored.Rounded.FactCheck,
                            title = "Verifikasi Panitia",
                            subtitle = "${uiState.pendingVerificationsCount} menunggu",
                            onClick = onOpenVerifikasiPanitiaClick,
                            modifier = Modifier.weight(1f)
                        )
                        AdminQuickNavCard(
                            icon = Icons.Rounded.EventAvailable,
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
                            icon = Icons.Rounded.TableChart,
                            title = "Data Acara",
                            subtitle = "${uiState.totalEventsCount} total acara",
                            onClick = onOpenDataAcaraClick,
                            modifier = Modifier.weight(1f)
                        )
                        AdminQuickNavCard(
                            icon = Icons.Rounded.Category,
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
                            icon = Icons.Rounded.Group,
                            title = "Manajemen Pengguna",
                            subtitle = "${uiState.totalUsers} akun UII",
                            onClick = onOpenManajemenPenggunaClick,
                            modifier = Modifier.weight(1f)
                        )
                        AdminQuickNavCard(
                            icon = Icons.Rounded.Assessment,
                            title = "Laporan & Audit",
                            subtitle = "${uiState.recentAuditLogs.size}+ log aktivitas",
                            onClick = onOpenLaporanAnalitikClick,
                            modifier = Modifier.weight(1f),
                            iconTint = DeventraColors.NavyDeep,
                            iconBg = DeventraColors.GoldCream
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminQuickNavCard(
                            icon = Icons.Rounded.AccountBalance,
                            title = "Instansi Official",
                            subtitle = "${uiState.officialOrganizationsCount} instansi • ${uiState.pendingOfficialRequestsCount} surat kuasa",
                            onClick = onOpenDirektoriInstansiClick,
                            modifier = Modifier.weight(1f),
                            iconTint = DeventraColors.NavyDeep,
                            iconBg = DeventraColors.GoldCream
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
                    DeventraGoldAccentSectionHeader(
                        title = "Aktivitas Platform Terbaru",
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Lihat Semua",
                        style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.SemiBold),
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
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
