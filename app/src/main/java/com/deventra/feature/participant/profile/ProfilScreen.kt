package com.deventra.feature.participant.profile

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deventra.R
import com.deventra.core.components.DeventraDangerButton
import com.deventra.core.components.DeventraDarkBrandTopBar
import com.deventra.core.components.DeventraEventImage
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraParticipantBottomBar
import com.deventra.core.components.DeventraStatusBadge
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.ParticipantNavTab
import com.deventra.core.components.SettingsGroupCard
import com.deventra.core.components.SettingsMenuRow
import com.deventra.core.components.deventraGlassSource
import com.deventra.core.components.plusBottom
import com.deventra.core.components.rememberDeventraGlassState
import com.deventra.core.components.withoutBottom
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.OrganizerVerificationStatus

/**
 * Layar Profil Peserta sesuai docs/stitch-reference/profil/,
 * dilengkapi akses Mode Panitia berbasis RBAC.
 */
@Composable
fun ProfilScreen(
    uiState: ProfilUiState,
    onNotificationClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onCertificatesClick: () -> Unit,
    onOrganizerModeClick: () -> Unit,
    onNotificationSettingsClick: () -> Unit,
    onPrivacySettingsClick: () -> Unit,
    onHelpSupportClick: () -> Unit,
    onConfirmLogout: () -> Unit,
    onBottomTabSelected: (ParticipantNavTab) -> Unit,
    modifier: Modifier = Modifier,
    onScanClick: (() -> Unit)? = null
) {
    val spacing = DeventraThemeTokens.spacing
    val user = uiState.user
    var showLogoutDialog by remember { mutableStateOf(false) }
    DeventraStatusBarIconEffect(lightIcons = true)

    val roleBadgeLabel = if (uiState.canSwitchToOrganizerMode) {
        "Panitia Terverifikasi"
    } else {
        "Peserta UII"
    }

    val glass = rememberDeventraGlassState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraDarkBrandTopBar(
                hasUnreadNotifications = uiState.unreadNotificationCount > 0,
                onNotificationClick = onNotificationClick
            )
        },
        bottomBar = {
            DeventraParticipantBottomBar(
                glassState = glass,
                selectedTab = ParticipantNavTab.PROFIL,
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
            contentPadding = PaddingValues(
                start = spacing.margin,
                end = spacing.margin,
                top = spacing.spaceLg,
                bottom = spacing.spaceLg
            ).plusBottom(innerPadding.calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceLg)
        ) {
            // Page Title & Role Badge
            item(key = "title_row") {
                DeventraGoldAccentSectionHeader(
                    title = "Profil",
                    badgeText = roleBadgeLabel,
                    badgeIcon = Icons.Rounded.VerifiedUser,
                    badgeContainerColor = if (uiState.canSwitchToOrganizerMode) {
                        DeventraColors.GoldCream
                    } else {
                        DeventraColors.SurfaceContainerLow
                    },
                    badgeContentColor = DeventraColors.NavyDeep
                )
            }

            // Profile Card (Deep Navy Hero Identity Card)
            item(key = "profile_card") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(DeventraShapes.Card)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(DeventraColors.NavyDeep, DeventraColors.NavyDark)
                            )
                        )
                        .padding(spacing.spaceMd)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.spaceMd)
                    ) {
                        DeventraEventImage(
                            posterUrl = user.avatarUrl,
                            localImageRes = if (user.localAvatarRes != 0) {
                                user.localAvatarRes
                            } else {
                                R.drawable.avatar_ahmad_fauzan
                            },
                            contentDescription = "Foto Profil ${user.name}",
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .border(
                                    width = 2.dp,
                                    color = DeventraColors.GoldMuted,
                                    shape = CircleShape
                                )
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(spacing.spaceXs)
                        ) {
                            Text(
                                text = user.name,
                                style = DeventraThemeTokens.typography.h3,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "NIM: ${user.nim}",
                                style = DeventraThemeTokens.typography.bodyMd,
                                color = DeventraColors.GoldCream
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(spacing.spaceMd))
                    HorizontalDivider(
                        thickness = DeventraThemeTokens.dimensions.borderWidth,
                        color = Color.White.copy(alpha = 0.16f)
                    )
                    Spacer(modifier = Modifier.height(spacing.spaceMd))

                    Column(verticalArrangement = Arrangement.spacedBy(spacing.spaceSm)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Mail,
                                contentDescription = null,
                                tint = DeventraColors.GoldMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(spacing.spaceSm))
                            Text(
                                text = user.email,
                                style = DeventraThemeTokens.typography.bodyMd,
                                color = Color.White.copy(alpha = 0.90f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalance,
                                contentDescription = null,
                                tint = DeventraColors.GoldMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(spacing.spaceSm))
                            Text(
                                text = listOf(user.studyProgram, user.faculty)
                                    .filter { it.isNotBlank() && it != "-" }
                                    .joinToString(" · ")
                                    .ifBlank { "Fakultas belum diisi" },
                                style = DeventraThemeTokens.typography.bodyMd,
                                color = Color.White.copy(alpha = 0.90f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Menu Group 1: Akun & Aktivitas
            item(key = "menu_account") {
                SettingsGroupCard(title = "Akun & Aktivitas") {
                    SettingsMenuRow(
                        icon = Icons.Rounded.Edit,
                        title = "Edit Profil",
                        onClick = onEditProfileClick
                    )
                    SettingsMenuRow(
                        icon = Icons.Rounded.History,
                        title = "Riwayat Aktivitas",
                        onClick = onHistoryClick
                    )
                    SettingsMenuRow(
                        icon = Icons.Rounded.WorkspacePremium,
                        title = "Sertifikat Saya",
                        onClick = onCertificatesClick
                    )
                    SettingsMenuRow(
                        icon = Icons.Rounded.VerifiedUser,
                        title = "Mode Panitia",
                        subtitle = when {
                            uiState.canSwitchToOrganizerMode -> "Beralih ke panel pengelolaan acara"
                            uiState.hasPendingOrganizerVerification -> "Menunggu verifikasi Surat Kuasa oleh Admin"
                            user.organizerStatus == OrganizerVerificationStatus.DITOLAK -> "Ajukan ulang Akun Official & Surat Kuasa"
                            else -> "Ajukan Akun Official & Surat Kuasa instansi"
                        },
                        trailingBadge = {
                            val (badgeText, badgeBg, badgeFg) = when {
                                uiState.canSwitchToOrganizerMode -> Triple(
                                    "Aktif",
                                    DeventraColors.TertiaryFixed,
                                    DeventraColors.OnTertiaryFixedVariant
                                )
                                uiState.hasPendingOrganizerVerification -> Triple(
                                    "Menunggu",
                                    DeventraColors.WarningContainer,
                                    DeventraColors.Warning
                                )
                                user.organizerStatus == OrganizerVerificationStatus.DITOLAK -> Triple(
                                    "Ditolak",
                                    DeventraColors.ErrorContainer,
                                    DeventraColors.OnErrorContainer
                                )
                                else -> Triple(
                                    "Ajukan",
                                    DeventraColors.PrimaryFixed,
                                    DeventraColors.Primary
                                )
                            }
                            DeventraStatusBadge(
                                text = badgeText,
                                containerColor = badgeBg,
                                contentColor = badgeFg
                            )
                        },
                        onClick = onOrganizerModeClick,
                        showDivider = false
                    )
                }
            }

            // Menu Group 2: Preferensi & Dukungan
            item(key = "menu_preferences") {
                SettingsGroupCard(title = "Preferensi & Dukungan") {
                    SettingsMenuRow(
                        icon = Icons.Rounded.NotificationsActive,
                        title = "Pengaturan Notifikasi",
                        onClick = onNotificationSettingsClick
                    )
                    SettingsMenuRow(
                        icon = Icons.Rounded.Lock,
                        title = "Pengaturan Privasi",
                        onClick = onPrivacySettingsClick
                    )
                    SettingsMenuRow(
                        icon = Icons.AutoMirrored.Rounded.HelpOutline,
                        title = "Bantuan & Dukungan",
                        onClick = onHelpSupportClick,
                        showDivider = false
                    )
                }
            }

            // Logout Button
            item(key = "logout") {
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
                    text = "Anda perlu masuk kembali menggunakan email UII untuk mengakses tiket dan profil Anda.",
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

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun ProfilScreenPreview() {
    DeventraTheme {
        ProfilScreen(
            uiState = ProfilUiState(),
            onNotificationClick = {},
            onEditProfileClick = {},
            onHistoryClick = {},
            onCertificatesClick = {},
            onOrganizerModeClick = {},
            onNotificationSettingsClick = {},
            onPrivacySettingsClick = {},
            onHelpSupportClick = {},
            onConfirmLogout = {},
            onBottomTabSelected = {}
        )
    }
}
