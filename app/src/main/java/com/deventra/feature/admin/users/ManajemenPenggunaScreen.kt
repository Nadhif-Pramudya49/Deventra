package com.deventra.feature.admin.users

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deventra.core.components.AdminNavTab
import com.deventra.core.components.DeventraAdminBottomBar
import com.deventra.core.components.DeventraCategoryChip
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraSearchBar
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBadge
import com.deventra.core.components.ParticipantInitialAvatar
import com.deventra.core.components.SemanticTone
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.OrganizerVerificationStatus
import com.deventra.data.model.UserAccount
import com.deventra.data.model.UserAccountStatus
import com.deventra.data.model.UserRole

@Composable
fun ManajemenPenggunaScreen(
    uiState: ManajemenPenggunaUiState,
    onSearchQueryChange: (String) -> Unit,
    onRoleFilterSelected: (UserRoleFilter) -> Unit,
    onStatusFilterSelected: (UserStatusFilter) -> Unit,
    onOpenUserDetail: (String) -> Unit,
    onCloseUserDetail: () -> Unit,
    onToggleUserStatus: (UserAccount) -> Unit,
    onToggleOrganizerAccess: (UserAccount) -> Unit,
    onClearFeedback: () -> Unit,
    onNotificationClick: () -> Unit,
    onBackClick: () -> Unit,
    onBottomTabSelected: (AdminNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.feedbackMessage) {
        uiState.feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearFeedback()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            DeventraNavyTopBar(
                title = "Manajemen Pengguna",
                onBackClick = onBackClick,
                trailingIcon = Icons.Outlined.Notifications,
                trailingContentDescription = "Notifikasi",
                onTrailingClick = onNotificationClick
            )
        },
        bottomBar = {
            DeventraAdminBottomBar(
                selectedTab = AdminNavTab.PENGGUNA,
                onTabSelected = onBottomTabSelected
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(vertical = spacing.margin),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.margin),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    UserKpiMiniCard(
                        label = "Total",
                        value = uiState.totalCount.toString(),
                        valueColor = DeventraColors.DeepNavy,
                        modifier = Modifier.weight(1f)
                    )
                    UserKpiMiniCard(
                        label = "Panitia",
                        value = uiState.organizerCount.toString(),
                        valueColor = DeventraColors.DeepNavy,
                        modifier = Modifier.weight(1f)
                    )
                    UserKpiMiniCard(
                        label = "Nonaktif",
                        value = uiState.inactiveCount.toString(),
                        valueColor = DeventraColors.Error,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                DeventraSearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = onSearchQueryChange,
                    placeholder = "Cari nama, NIM, atau email UII...",
                    modifier = Modifier.padding(horizontal = spacing.margin)
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = spacing.margin),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    UserRoleFilter.entries.forEach { filter ->
                        DeventraCategoryChip(
                            label = filter.label,
                            selected = uiState.roleFilter == filter,
                            onClick = { onRoleFilterSelected(filter) }
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = spacing.margin),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    UserStatusFilter.entries.forEach { filter ->
                        DeventraCategoryChip(
                            label = filter.label,
                            selected = uiState.statusFilter == filter,
                            onClick = { onStatusFilterSelected(filter) }
                        )
                    }
                }
            }

            if (uiState.users.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.margin)
                            .clip(DeventraShapes.Card)
                            .background(DeventraColors.SurfaceContainerLowest)
                            .border(
                                width = DeventraThemeTokens.dimensions.borderWidth,
                                color = DeventraColors.OutlineVariant,
                                shape = DeventraShapes.Card
                            )
                            .padding(spacing.spaceLg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Pengguna tidak ditemukan",
                            style = DeventraThemeTokens.typography.h3,
                            color = DeventraColors.DeepNavy
                        )
                        Text(
                            text = "Coba ubah kata kunci pencarian atau filter peran/status.",
                            style = DeventraThemeTokens.typography.bodyMd,
                            color = DeventraColors.OnSurfaceVariant
                        )
                    }
                }
            } else {
                items(uiState.users, key = { it.id }) { user ->
                    UserDirectoryCard(
                        user = user,
                        onManageClick = { onOpenUserDetail(user.id) },
                        modifier = Modifier.padding(horizontal = spacing.margin)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }

    val selectedUser = uiState.selectedUserForDetail
    if (selectedUser != null) {
        val isVerifiedOrganizer = selectedUser.role == UserRole.PANITIA ||
            selectedUser.organizerStatus == OrganizerVerificationStatus.TERVERIFIKASI
        AlertDialog(
            onDismissRequest = onCloseUserDetail,
            containerColor = DeventraColors.SurfaceContainerLowest,
            title = {
                Text(
                    text = "Detail & Hak Akses Pengguna",
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.DeepNavy
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = selectedUser.name,
                        style = DeventraThemeTokens.typography.h3,
                        color = DeventraColors.OnSurface
                    )
                    Text(
                        text = "NIM: ${selectedUser.nim}\nEmail: ${selectedUser.email}\nFakultas: ${selectedUser.faculty}",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant
                    )
                    HorizontalDivider(color = DeventraColors.OutlineVariant.copy(alpha = 0.6f))
                    Text(
                        text = "Peran Akun: ${selectedUser.role.name} • Status Akun: ${selectedUser.accountStatus.label}",
                        style = DeventraThemeTokens.typography.labelMd,
                        color = DeventraColors.DeepNavy
                    )
                    if (!selectedUser.organizationName.isNullOrBlank()) {
                        Text(
                            text = "Organisasi: ${selectedUser.organizationName}",
                            style = DeventraThemeTokens.typography.caption,
                            color = DeventraColors.Secondary
                        )
                    }

                    if (selectedUser.role != UserRole.ADMIN) {
                        Button(
                            onClick = { onToggleOrganizerAccess(selectedUser) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = DeventraShapes.Control,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeventraColors.DeepNavy,
                                contentColor = DeventraColors.OnPrimary
                            )
                        ) {
                            Text(
                                text = if (isVerifiedOrganizer) {
                                    "Cabut Izin Panitia"
                                } else {
                                    "Aktifkan Izin Panitia Terverifikasi"
                                },
                                style = DeventraThemeTokens.typography.labelMd
                            )
                        }
                        OutlinedButton(
                            onClick = { onToggleUserStatus(selectedUser) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = DeventraShapes.Control
                        ) {
                            Text(
                                text = if (selectedUser.accountStatus == UserAccountStatus.AKTIF) {
                                    "Nonaktifkan Akun"
                                } else {
                                    "Aktifkan Kembali Akun"
                                },
                                style = DeventraThemeTokens.typography.labelMd,
                                color = if (selectedUser.accountStatus == UserAccountStatus.AKTIF) {
                                    DeventraColors.Error
                                } else {
                                    DeventraColors.Success
                                }
                            )
                        }
                    } else {
                        Text(
                            text = "Akun Administrator dilindungi RBAC dan tidak dapat dinonaktifkan atau dipromosikan dari panel klien.",
                            style = DeventraThemeTokens.typography.caption,
                            color = DeventraColors.OnSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onCloseUserDetail) {
                    Text("Tutup", color = DeventraColors.DeepNavy)
                }
            }
        )
    }
}

@Composable
private fun UserKpiMiniCard(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(DeventraShapes.Card)
            .background(DeventraColors.SurfaceContainerLowest)
            .border(
                width = DeventraThemeTokens.dimensions.borderWidth,
                color = DeventraColors.OutlineVariant,
                shape = DeventraShapes.Card
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = DeventraThemeTokens.typography.caption,
            color = DeventraColors.OnSurfaceVariant
        )
        Text(
            text = value,
            style = DeventraThemeTokens.typography.h1.copy(fontWeight = FontWeight.Bold),
            color = valueColor
        )
    }
}

@Composable
private fun UserDirectoryCard(
    user: UserAccount,
    onManageClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isActive = user.accountStatus == UserAccountStatus.AKTIF
    val isOrganizer = user.role == UserRole.PANITIA ||
        user.organizerStatus == OrganizerVerificationStatus.TERVERIFIKASI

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
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ParticipantInitialAvatar(
                fullName = user.name,
                isCheckedIn = isActive && isOrganizer
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.name,
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.DeepNavy
                )
                Text(
                    text = "NIM: ${user.nim}",
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.OnSurfaceVariant
                )
            }
            DeventraSemanticBadge(
                text = user.accountStatus.label,
                tone = if (isActive) SemanticTone.INFO else SemanticTone.ERROR
            )
        }

        Text(
            text = user.email,
            style = DeventraThemeTokens.typography.bodyMd,
            color = DeventraColors.OnSurfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            when {
                user.role == UserRole.ADMIN -> DeventraStatusBadge(
                    text = "Administrator",
                    containerColor = DeventraColors.DeepNavy,
                    contentColor = DeventraColors.OnPrimary
                )
                isOrganizer -> DeventraStatusBadge(
                    text = "Panitia Terverifikasi",
                    containerColor = DeventraColors.TertiaryFixed,
                    contentColor = DeventraColors.OnTertiaryFixedVariant
                )
                else -> DeventraStatusBadge(
                    text = "Peserta",
                    containerColor = DeventraColors.SurfaceContainer,
                    contentColor = DeventraColors.OnSurfaceVariant
                )
            }

            if (user.role == UserRole.ADMIN) {
                OutlinedButton(
                    onClick = onManageClick,
                    shape = DeventraShapes.Control,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text("Detail", style = DeventraThemeTokens.typography.labelMd)
                }
            } else {
                Button(
                    onClick = onManageClick,
                    shape = DeventraShapes.Control,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeventraColors.DeepNavy,
                        contentColor = DeventraColors.OnPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text("Kelola Akses", style = DeventraThemeTokens.typography.labelMd)
                }
            }
        }
    }
}
