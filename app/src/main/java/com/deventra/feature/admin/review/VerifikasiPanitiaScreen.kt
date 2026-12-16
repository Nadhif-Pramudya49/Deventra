package com.deventra.feature.admin.review

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.deventra.core.components.AdminNavTab
import com.deventra.core.components.AdminSegmentedReviewTabs
import com.deventra.core.components.DeventraAdminBottomBar
import com.deventra.core.components.DeventraCategoryChip
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraSearchBar
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.ParticipantInitialAvatar
import com.deventra.core.components.SemanticTone
import com.deventra.core.components.deventraGlassSource
import com.deventra.core.components.plusBottom
import com.deventra.core.components.rememberDeventraGlassState
import com.deventra.core.components.withoutBottom
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.OrganizerVerificationApplication
import com.deventra.data.model.OrganizerVerificationStatus

@Composable
fun VerifikasiPanitiaScreen(
    uiState: VerifikasiPanitiaUiState,
    onSearchQueryChange: (String) -> Unit,
    onFilterSelected: (VerificationQueueFilter) -> Unit,
    onSwitchToModerasiClick: () -> Unit,
    onApplicationClick: (String) -> Unit,
    onNotificationClick: () -> Unit,
    onClearFeedback: () -> Unit,
    onBackClick: () -> Unit,
    onBottomTabSelected: (AdminNavTab) -> Unit,
    modifier: Modifier = Modifier,
    hasUnreadNotifications: Boolean = false
) {
    val spacing = DeventraThemeTokens.spacing
    val snackbarHostState = remember { SnackbarHostState() }
    DeventraStatusBarIconEffect(lightIcons = true)

    LaunchedEffect(uiState.feedbackMessage) {
        uiState.feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearFeedback()
        }
    }

    val glass = rememberDeventraGlassState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            DeventraNavyTopBar(
                title = "Tinjauan & Moderasi",
                onBackClick = onBackClick,
                trailingIcon = Icons.Rounded.Notifications,
                trailingContentDescription = "Notifikasi",
                onTrailingClick = onNotificationClick,
                showTrailingBadge = hasUnreadNotifications
            )
        },
        bottomBar = {
            DeventraAdminBottomBar(
                glassState = glass,
                selectedTab = AdminNavTab.TINJAUAN,
                onTabSelected = onBottomTabSelected
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding.withoutBottom())
                .deventraGlassSource(glass),
            contentPadding = PaddingValues(vertical = spacing.margin).plusBottom(innerPadding.calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = spacing.margin),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DeventraGoldAccentSectionHeader(
                        title = "Verifikasi Panitia",
                        badgeText = "${uiState.pendingCount} Menunggu"
                    )
                    AdminSegmentedReviewTabs(
                        selectedIndex = 0,
                        onSelectTab = { index -> if (index == 1) onSwitchToModerasiClick() }
                    )
                    DeventraSearchBar(
                        query = uiState.searchQuery,
                        onQueryChange = onSearchQueryChange,
                        placeholder = "Cari nama pemohon, NIM, atau organisasi..."
                    )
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
                    VerificationQueueFilter.entries.forEach { filter ->
                        DeventraCategoryChip(
                            label = if (filter == VerificationQueueFilter.MENUNGGU && uiState.pendingCount > 0) {
                                "${filter.label} (${uiState.pendingCount})"
                            } else {
                                filter.label
                            },
                            selected = uiState.selectedFilter == filter,
                            onClick = { onFilterSelected(filter) }
                        )
                    }
                }
            }

            if (uiState.applications.isEmpty()) {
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Tidak ada permohonan verifikasi ditemukan",
                            style = DeventraThemeTokens.typography.h3,
                            color = DeventraColors.DeepNavy
                        )
                        Text(
                            text = "Ubah kata kunci pencarian atau filter status untuk melihat permohonan lain.",
                            style = DeventraThemeTokens.typography.bodyMd,
                            color = DeventraColors.OnSurfaceVariant
                        )
                    }
                }
            } else {
                items(uiState.applications, key = { it.id }) { app ->
                    VerificationApplicationCard(
                        app = app,
                        onClick = { onApplicationClick(app.id) },
                        modifier = Modifier.padding(horizontal = spacing.margin)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun VerificationApplicationCard(
    app: OrganizerVerificationApplication,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (badgeLabel, badgeTone) = when (app.status) {
        OrganizerVerificationStatus.MENUNGGU -> "Menunggu" to SemanticTone.WARNING
        OrganizerVerificationStatus.TERVERIFIKASI -> "Terverifikasi" to SemanticTone.SUCCESS
        OrganizerVerificationStatus.DITOLAK -> "Ditolak" to SemanticTone.ERROR
        OrganizerVerificationStatus.BELUM_MENGAJUKAN -> "Belum Mengajukan" to SemanticTone.INFO
    }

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
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ParticipantInitialAvatar(
                fullName = app.applicantName,
                isCheckedIn = app.status == OrganizerVerificationStatus.TERVERIFIKASI
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.applicantName,
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.DeepNavy
                )
                Text(
                    text = "NIM: ${app.applicantNim} • ${app.faculty}",
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.OnSurfaceVariant
                )
            }
            DeventraSemanticBadge(text = badgeLabel, tone = badgeTone)
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Business,
                contentDescription = null,
                tint = DeventraColors.Secondary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "${app.organizationName} • ${app.position}",
                style = DeventraThemeTokens.typography.labelMd,
                color = DeventraColors.OnSurface
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Description,
                contentDescription = null,
                tint = DeventraColors.OnSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "${app.documentFileName} • Diajukan ${app.submittedAt}",
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            if (app.status == OrganizerVerificationStatus.MENUNGGU) {
                Button(
                    onClick = onClick,
                    shape = DeventraShapes.Control,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeventraColors.DeepNavy,
                        contentColor = DeventraColors.OnPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Tinjau Berkas", style = DeventraThemeTokens.typography.labelMd)
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onClick,
                    shape = DeventraShapes.Control,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Lihat Detail", style = DeventraThemeTokens.typography.labelMd)
                }
            }
        }
    }
}
