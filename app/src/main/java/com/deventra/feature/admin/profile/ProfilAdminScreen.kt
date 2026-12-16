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
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.deventra.R
import com.deventra.core.components.AdminNavTab
import com.deventra.core.components.DeventraAdminBottomBar
import com.deventra.core.components.DeventraAdminBrandTopBar
import com.deventra.core.components.DeventraDangerButton
import com.deventra.core.components.DeventraEventImage
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.SettingsGroupCard
import com.deventra.core.components.SettingsMenuRow
import com.deventra.core.components.deventraGlassSource
import com.deventra.core.components.plusBottom
import com.deventra.core.components.rememberDeventraGlassState
import com.deventra.core.components.withoutBottom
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
    modifier: Modifier = Modifier,
    isResettingDemoData: Boolean = false,
    resetResultMessage: String? = null,
    onConfirmResetDemoData: () -> Unit = {},
    onResetDoneMessageShown: () -> Unit = {}
) {
    val spacing = DeventraThemeTokens.spacing
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(resetResultMessage) {
        if (resetResultMessage != null) {
            snackbarHostState.showSnackbar(resetResultMessage)
            onResetDoneMessageShown()
        }
    }
    DeventraStatusBarIconEffect(lightIcons = true)

    val glass = rememberDeventraGlassState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
                glassState = glass,
                selectedTab = AdminNavTab.PROFIL,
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
            item {
                DeventraGoldAccentSectionHeader(
                    title = "Profil Administrator",
                    badgeText = "Mode Admin Aktif",
                    badgeIcon = Icons.Rounded.AdminPanelSettings
                )
            }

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
                                .border(2.dp, DeventraColors.GoldMuted, CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = admin.name,
                                style = DeventraThemeTokens.typography.h3,
                                color = Color.White
                            )
                            Text(
                                text = admin.faculty,
                                style = DeventraThemeTokens.typography.labelMd,
                                color = DeventraColors.GoldCream
                            )
                            Text(
                                text = admin.email,
                                style = DeventraThemeTokens.typography.caption,
                                color = Color.White.copy(alpha = 0.80f)
                            )
                        }
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.16f))

                    Text(
                        text = "Hak akses Administrator ditetapkan oleh sistem otorisasi Universitas Islam Indonesia.",
                        style = DeventraThemeTokens.typography.caption,
                        color = Color.White.copy(alpha = 0.84f)
                    )
                }
            }

            item {
                SettingsGroupCard(title = "Modul Pengelolaan Platform") {
                    SettingsMenuRow(
                        icon = Icons.Rounded.TableChart,
                        title = "Manajemen Data Acara",
                        subtitle = "Pantau seluruh acara & status publikasi",
                        onClick = onOpenDataAcaraClick
                    )
                    SettingsMenuRow(
                        icon = Icons.Rounded.Category,
                        title = "Kategori Acara",
                        subtitle = "Tambah, ubah, dan kelola status kategori",
                        onClick = onOpenKategoriAcaraClick
                    )
                    SettingsMenuRow(
                        icon = Icons.Rounded.Assessment,
                        title = "Laporan, Analitik & Log Audit",
                        subtitle = "Statistik platform & riwayat tindakan admin",
                        onClick = onOpenLaporanAnalitikClick
                    )
                    SettingsMenuRow(
                        icon = Icons.Rounded.RestartAlt,
                        title = "Reset Data Demo",
                        subtitle = "Kembalikan semua data ke kondisi awal demo",
                        onClick = { if (!isResettingDemoData) showResetDialog = true },
                        showDivider = false
                    )
                }
            }

            item {
                SettingsGroupCard(title = "Akun & Preferensi") {
                    SettingsMenuRow(
                        icon = Icons.Rounded.Edit,
                        title = "Edit Profil",
                        onClick = onEditProfileClick
                    )
                    SettingsMenuRow(
                        icon = Icons.Rounded.NotificationsActive,
                        title = "Pengaturan Notifikasi",
                        onClick = onNotificationSettingsClick
                    )
                    SettingsMenuRow(
                        icon = Icons.AutoMirrored.Rounded.HelpOutline,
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
                    leadingIcon = Icons.AutoMirrored.Rounded.Logout,
                    onClick = { showLogoutDialog = true }
                )
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = DeventraColors.SurfaceContainerLowest,
            icon = { Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = DeventraColors.Primary) },
            title = {
                Text(
                    text = "Reset Data Demo?",
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.OnSurface
                )
            },
            text = {
                Text(
                    text = "Semua data akan dikembalikan ke kondisi awal. Akun yang didaftarkan saat demo akan dihapus.",
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = DeventraColors.OnSurfaceVariant
                )
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Batal", color = DeventraColors.OnSurfaceVariant)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onConfirmResetDemoData()
                    }
                ) {
                    Text("Ya, Reset", color = DeventraColors.Error)
                }
            }
        )
    }

    if (isResettingDemoData) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = DeventraColors.SurfaceContainerLowest,
            confirmButton = {},
            text = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(color = DeventraColors.Primary, strokeWidth = 3.dp)
                    Text(
                        text = "Mereset data demo…",
                        style = DeventraThemeTokens.typography.bodyMd,
                        color = DeventraColors.OnSurface
                    )
                }
            }
        )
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
