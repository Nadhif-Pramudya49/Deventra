package com.deventra.feature.organizer.profile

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
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.AccountBalance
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.deventra.R
import com.deventra.core.components.DeventraDangerButton
import com.deventra.core.components.DeventraEventImage
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraGoldButton
import com.deventra.core.components.DeventraOrganizerBottomBar
import com.deventra.core.components.DeventraOrganizerBrandTopBar
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.OrganizerNavTab
import com.deventra.core.components.SettingsGroupCard
import com.deventra.core.components.SettingsMenuRow
import com.deventra.core.components.deventraGlassSource
import com.deventra.core.components.plusBottom
import com.deventra.core.components.rememberDeventraGlassState
import com.deventra.core.components.withoutBottom
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.OfficialOrganization
import com.deventra.data.model.OrganizationAdminTenure
import com.deventra.data.model.UserAccount
import com.deventra.feature.organization.OrganizationAdminHistoryCard

@Composable
fun ProfilPanitiaScreen(
    organizer: UserAccount,
    hasUnreadNotifications: Boolean,
    onSwitchToParticipantClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onNotificationSettingsClick: () -> Unit,
    onHelpSupportClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onConfirmLogout: () -> Unit,
    onBottomTabSelected: (OrganizerNavTab) -> Unit,
    modifier: Modifier = Modifier,
    onScanClick: (() -> Unit)? = null,
    organizations: List<OfficialOrganization> = emptyList(),
    tenuresByOrg: Map<String, List<OrganizationAdminTenure>> = emptyMap(),
    onManageMandateClick: (String?) -> Unit = {},
    onOpenOrganizationProfileClick: (String) -> Unit = {}
) {
    val spacing = DeventraThemeTokens.spacing
    var showLogoutDialog by remember { mutableStateOf(false) }
    DeventraStatusBarIconEffect(lightIcons = true)

    val glass = rememberDeventraGlassState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraOrganizerBrandTopBar(
                avatarUrl = organizer.avatarUrl,
                hasUnreadNotifications = hasUnreadNotifications,
                onNotificationClick = onNotificationClick,
                onAvatarClick = {}
            )
        },
        bottomBar = {
            DeventraOrganizerBottomBar(
                glassState = glass,
                selectedTab = OrganizerNavTab.PROFIL,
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
            contentPadding = PaddingValues(spacing.margin).plusBottom(innerPadding.calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            item {
                DeventraGoldAccentSectionHeader(
                    title = "Profil Panitia",
                    badgeText = "Mode Panitia Aktif",
                    badgeIcon = Icons.Rounded.Verified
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
                            posterUrl = organizer.avatarUrl,
                            localImageRes = if (organizer.localAvatarRes != 0) {
                                organizer.localAvatarRes
                            } else {
                                R.drawable.avatar_ahmad_fauzan
                            },
                            contentDescription = organizer.name,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .border(2.dp, DeventraColors.GoldMuted, CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = organizer.name,
                                style = DeventraThemeTokens.typography.h3,
                                color = Color.White
                            )
                            Text(
                                text = organizer.organizationName ?: organizer.faculty,
                                style = DeventraThemeTokens.typography.labelMd,
                                color = DeventraColors.GoldCream
                            )
                            Text(
                                text = organizer.email,
                                style = DeventraThemeTokens.typography.caption,
                                color = Color.White.copy(alpha = 0.80f)
                            )
                        }
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.16f))

                    DeventraGoldButton(
                        text = "Kembali ke Mode Peserta",
                        leadingIcon = Icons.Rounded.SwapHoriz,
                        onClick = onSwitchToParticipantClick
                    )
                }
            }

            if (organizations.isNotEmpty()) {
                item {
                    DeventraGoldAccentSectionHeader(
                        title = "Instansi Resmi & Riwayat Admin",
                        badgeText = "${organizations.size} Instansi",
                        badgeIcon = Icons.Rounded.AccountBalance
                    )
                }

                organizations.forEach { org ->
                    item(key = "org_history_${org.id}") {
                        OrganizationAdminHistoryCard(
                            organization = org,
                            tenures = tenuresByOrg[org.id].orEmpty(),
                            onViewOrganizationClick = { onOpenOrganizationProfileClick(org.id) }
                        )
                    }
                }
            }

            item {
                SettingsGroupCard(title = "Pengaturan Akun Panitia") {
                    SettingsMenuRow(
                        icon = Icons.Rounded.VerifiedUser,
                        title = "Status Organisasi",
                        subtitle = "Terverifikasi • ${organizer.organizationName ?: "UII"}",
                        onClick = null
                    )
                    SettingsMenuRow(
                        icon = Icons.Rounded.AccountBalance,
                        title = "Ajukan Tambah / Pergantian Admin",
                        subtitle = "Gunakan Surat Kuasa resmi instansi",
                        onClick = { onManageMandateClick(organizations.firstOrNull()?.id) }
                    )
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

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = DeventraColors.SurfaceContainerLowest,
            title = {
                Text(
                    text = "Keluar dari Deventra?",
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.OnSurface
                )
            },
            text = {
                Text(
                    text = "Sesi akun panitia Anda akan diakhiri.",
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
