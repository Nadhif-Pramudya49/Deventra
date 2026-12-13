package com.deventra.feature.admin.profile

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.deventra.R
import com.deventra.core.components.AdminNavTab
import com.deventra.core.components.DeventraAdminBottomBar
import com.deventra.core.components.DeventraAdminBrandTopBar
import com.deventra.core.components.DeventraDangerButton
import com.deventra.core.components.DeventraEventImage
import com.deventra.core.components.DeventraStatusBadge
import com.deventra.core.components.SettingsGroupCard
import com.deventra.core.components.SettingsMenuRow
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.UserAccount

@Composable
fun ProfilAdminScreen(
    admin: UserAccount,
    hasUnreadNotifications: Boolean,
    onOpenDataAcaraClick: () -> Unit,
    onOpenKategoriAcaraClick: () -> Unit,
    onOpenLaporanAnalitikClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onNotificationSettingsClick: () -> Unit,
    onHelpSupportClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onConfirmLogout: () -> Unit,
    onBottomTabSelected: (AdminNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    var showLogoutDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraAdminBrandTopBar(
                avatarUrl = admin.avatarUrl,
                hasUnreadNotifications = hasUnreadNotifications,
                onNotificationClick = onNotificationClick,
                onAvatarClick = {}
            )
        },
        bottomBar = {
            DeventraAdminBottomBar(
                selectedTab = AdminNavTab.PROFIL,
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Profil Administrator",
                        style = DeventraThemeTokens.typography.h1,
                        color = DeventraColors.DeepNavy
                    )
                    DeventraStatusBadge(
                        text = "Mode Admin Aktif",
                        containerColor = DeventraColors.TertiaryFixed,
                        contentColor = DeventraColors.OnTertiaryFixedVariant
                    )
                }
            }

            item {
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
                        .padding(spacing.spaceMd),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DeventraEventImage(
                            posterUrl = admin.avatarUrl,
                            localImageRes = if (admin.localAvatarRes != 0) {
                                admin.localAvatarRes
                            } else {
                                R.drawable.avatar_ahmad_fauzan
                            },
                            contentDescription = admin.name,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = admin.name,
                                style = DeventraThemeTokens.typography.h3,
                                color = DeventraColors.DeepNavy
                            )
                            Text(
                                text = admin.faculty,
                                style = DeventraThemeTokens.typography.labelMd,
                                color = DeventraColors.Secondary
                            )
                            Text(
                                text = admin.email,
                                style = DeventraThemeTokens.typography.caption,
                                color = DeventraColors.OnSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(color = DeventraColors.OutlineVariant.copy(alpha = 0.6f))

                    Text(
                        text = "Hak akses Administrator ditetapkan oleh sistem otorisasi Universitas Islam Indonesia.",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant
                    )
                }
            }

            item {
                SettingsGroupCard(title = "Modul Pengelolaan Platform") {
                    SettingsMenuRow(
                        icon = Icons.Outlined.TableChart,
                        title = "Manajemen Data Acara",
                        subtitle = "Pantau seluruh acara & status publikasi",
                        onClick = onOpenDataAcaraClick
                    )
                    SettingsMenuRow(
                        icon = Icons.Outlined.Category,
                        title = "Kategori Acara",
                        subtitle = "Tambah, ubah, dan kelola status kategori",
                        onClick = onOpenKategoriAcaraClick
                    )
                    SettingsMenuRow(
                        icon = Icons.Outlined.Assessment,
                        title = "Laporan, Analitik & Log Audit",
                        subtitle = "Statistik platform & riwayat tindakan admin",
                        onClick = onOpenLaporanAnalitikClick,
                        showDivider = false
                    )
                }
            }

            item {
                SettingsGroupCard(title = "Akun & Preferensi") {
                    SettingsMenuRow(
                        icon = Icons.Outlined.Edit,
                        title = "Edit Profil",
                        onClick = onEditProfileClick
                    )
                    SettingsMenuRow(
                        icon = Icons.Outlined.NotificationsActive,
                        title = "Pengaturan Notifikasi",
                        onClick = onNotificationSettingsClick
                    )
                    SettingsMenuRow(
                        icon = Icons.AutoMirrored.Outlined.HelpOutline,
                        title = "Bantuan & Dukungan",
                        onClick = onHelpSupportClick,
                        showDivider = false
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                DeventraDangerButton(
                    text = "Keluar",
                    leadingIcon = Icons.AutoMirrored.Outlined.Logout,
                    onClick = { showLogoutDialog = true }
                )
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = DeventraColors.SurfaceContainerLowest,
            title = {
                Text(
                    text = "Keluar dari Mode Admin?",
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.OnSurface
                )
            },
            text = {
                Text(
                    text = "Sesi akun Administrator Anda akan diakhiri dengan aman.",
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = DeventraColors.OnSurfaceVariant
                )
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal", color = DeventraColors.OnSurfaceVariant)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onConfirmLogout()
                    }
                ) {
                    Text("Ya, Keluar", color = DeventraColors.Error)
                }
            }
        )
    }
}
