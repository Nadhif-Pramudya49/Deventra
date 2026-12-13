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
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.VerifiedUser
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
import com.deventra.core.components.DeventraDangerButton
import com.deventra.core.components.DeventraEventImage
import com.deventra.core.components.DeventraOrganizerBottomBar
import com.deventra.core.components.DeventraOrganizerBrandTopBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraStatusBadge
import com.deventra.core.components.OrganizerNavTab
import com.deventra.core.components.SettingsGroupCard
import com.deventra.core.components.SettingsMenuRow
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.UserAccount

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
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    var showLogoutDialog by remember { mutableStateOf(false) }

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
                selectedTab = OrganizerNavTab.PROFIL,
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
                        text = "Profil Panitia",
                        style = DeventraThemeTokens.typography.h1,
                        color = DeventraColors.DeepNavy
                    )
                    DeventraStatusBadge(
                        text = "Mode Panitia Aktif",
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
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = organizer.name,
                                style = DeventraThemeTokens.typography.h3,
                                color = DeventraColors.DeepNavy
                            )
                            Text(
                                text = organizer.organizationName ?: organizer.faculty,
                                style = DeventraThemeTokens.typography.labelMd,
                                color = DeventraColors.Secondary
                            )
                            Text(
                                text = organizer.email,
                                style = DeventraThemeTokens.typography.caption,
                                color = DeventraColors.OnSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(color = DeventraColors.OutlineVariant.copy(alpha = 0.6f))

                    DeventraPrimaryButton(
                        text = "Kembali ke Mode Peserta",
                        leadingIcon = Icons.Outlined.SwapHoriz,
                        onClick = onSwitchToParticipantClick
                    )
                }
            }

            item {
                SettingsGroupCard(title = "Pengaturan Akun Panitia") {
                    SettingsMenuRow(
                        icon = Icons.Outlined.VerifiedUser,
                        title = "Status Organisasi",
                        subtitle = "Terverifikasi • ${organizer.organizationName ?: "UII"}",
                        onClick = {}
                    )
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
