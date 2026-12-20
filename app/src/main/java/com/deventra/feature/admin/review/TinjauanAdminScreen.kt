package com.deventra.feature.admin.review

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import com.deventra.core.components.AdminNavTab
import com.deventra.core.components.AdminSegmentedReviewTabs
import com.deventra.core.components.DeventraAdminBottomBar
import com.deventra.core.components.DeventraCategoryChip
import com.deventra.core.components.DeventraEventImage
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraSearchBar
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBadge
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
import com.deventra.data.model.EventItem
import com.deventra.data.model.EventPublishStatus
import com.deventra.data.model.OrganizerVerificationApplication
import com.deventra.data.model.OrganizerVerificationStatus

/**
 * Layar terpadu Tinjauan & Moderasi Admin yang menyatukan tab Verifikasi Panitia dan
 * Moderasi Acara dalam satu halaman mulus (tanpa berpindah route NavHost) seperti Tiket Saya.
 */
@Composable
fun TinjauanAdminScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    verifikasiState: VerifikasiPanitiaUiState,
    moderasiState: ModerasiAcaraUiState,
    onVerificationSearchChange: (String) -> Unit,
    onVerificationFilterSelected: (VerificationQueueFilter) -> Unit,
    onApplicationClick: (String) -> Unit,
    onClearVerificationFeedback: () -> Unit,
    onModerationSearchChange: (String) -> Unit,
    onModerationFilterSelected: (ModerationEventFilter) -> Unit,
    onEventClick: (String) -> Unit,
    onQuickApproveEventClick: (String) -> Unit,
    onClearModerationFeedback: () -> Unit,
    onNotificationClick: () -> Unit,
    onBackClick: () -> Unit,
    onBottomTabSelected: (AdminNavTab) -> Unit,
    modifier: Modifier = Modifier,
    hasUnreadNotifications: Boolean = false
) {
    val spacing = DeventraThemeTokens.spacing
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingQuickApproveEvent by remember { mutableStateOf<EventItem?>(null) }
    DeventraStatusBarIconEffect(lightIcons = true)

    LaunchedEffect(verifikasiState.feedbackMessage) {
        verifikasiState.feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearVerificationFeedback()
        }
    }

    LaunchedEffect(moderasiState.feedbackMessage) {
        moderasiState.feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearModerationFeedback()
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding.withoutBottom())
                .deventraGlassSource(glass)
        ) {
            // Header & Segmented Tab tetap diam di tempat saat berganti tab
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.margin)
                    .padding(top = spacing.margin, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DeventraGoldAccentSectionHeader(
                    title = if (selectedTab == 0) "Verifikasi Panitia" else "Moderasi Acara",
                    badgeText = if (selectedTab == 0) {
                        "${verifikasiState.pendingCount} Menunggu"
                    } else {
                        "${moderasiState.pendingCount} Menunggu"
                    }
                )
                AdminSegmentedReviewTabs(
                    selectedIndex = selectedTab,
                    onSelectTab = onSelectTab
                )
            }

            // Konten di bawah tab bergeser halus kiri/kanan tanpa membangun ulang TopBar/BottomBar
            AnimatedContent(
                targetState = selectedTab,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                transitionSpec = {
                    val direction = if (targetState > initialState) 1 else -1
                    (slideInHorizontally(tween(220)) { fullWidth -> (fullWidth * 0.14f * direction).toInt() } +
                        fadeIn(tween(180))) togetherWith
                        (slideOutHorizontally(tween(200)) { fullWidth -> (-fullWidth * 0.10f * direction).toInt() } +
                            fadeOut(tween(140)))
                },
                label = "adminReviewTabContent"
            ) { tabIndex ->
                if (tabIndex == 0) {
                    VerifikasiPanitiaTabContent(
                        uiState = verifikasiState,
                        bottomPadding = innerPadding.calculateBottomPadding(),
                        onSearchQueryChange = onVerificationSearchChange,
                        onFilterSelected = onVerificationFilterSelected,
                        onApplicationClick = onApplicationClick
                    )
                } else {
                    ModerasiAcaraTabContent(
                        uiState = moderasiState,
                        bottomPadding = innerPadding.calculateBottomPadding(),
                        onSearchQueryChange = onModerationSearchChange,
                        onFilterSelected = onModerationFilterSelected,
                        onEventClick = onEventClick,
                        onRequestQuickApprove = { pendingQuickApproveEvent = it }
                    )
                }
            }
        }
    }

    val confirmTarget = pendingQuickApproveEvent
    if (confirmTarget != null) {
        AlertDialog(
            onDismissRequest = { pendingQuickApproveEvent = null },
            containerColor = DeventraColors.SurfaceContainerLowest,
            title = {
                Text(
                    text = "Setujui & Publikasikan Acara?",
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.DeepNavy
                )
            },
            text = {
                Text(
                    text = "Acara \"${confirmTarget.title}\" oleh ${confirmTarget.organizer} akan langsung dipublikasikan ke katalog seluruh Peserta UII.",
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = DeventraColors.OnSurfaceVariant
                )
            },
            dismissButton = {
                TextButton(onClick = { pendingQuickApproveEvent = null }) {
                    Text("Batal", color = DeventraColors.OnSurfaceVariant)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingQuickApproveEvent = null
                        onQuickApproveEventClick(confirmTarget.id)
                    },
                    shape = DeventraShapes.Control,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeventraColors.DeepNavy,
                        contentColor = DeventraColors.OnPrimary
                    )
                ) {
                    Text("Ya, Publikasikan", style = DeventraThemeTokens.typography.labelMd)
                }
            }
        )
    }
}

@Composable
private fun VerifikasiPanitiaTabContent(
    uiState: VerifikasiPanitiaUiState,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onSearchQueryChange: (String) -> Unit,
    onFilterSelected: (VerificationQueueFilter) -> Unit,
    onApplicationClick: (String) -> Unit
) {
    val spacing = DeventraThemeTokens.spacing
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = spacing.margin).plusBottom(bottomPadding),
        verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
    ) {
        item {
            DeventraSearchBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = "Cari nama pemohon, NIM, atau organisasi...",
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
                UnifiedVerificationApplicationCard(
                    app = app,
                    onClick = { onApplicationClick(app.id) },
                    modifier = Modifier.padding(horizontal = spacing.margin)
                )
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun ModerasiAcaraTabContent(
    uiState: ModerasiAcaraUiState,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onSearchQueryChange: (String) -> Unit,
    onFilterSelected: (ModerationEventFilter) -> Unit,
    onEventClick: (String) -> Unit,
    onRequestQuickApprove: (EventItem) -> Unit
) {
    val spacing = DeventraThemeTokens.spacing
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = spacing.margin).plusBottom(bottomPadding),
        verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
    ) {
        item {
            DeventraSearchBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = "Cari judul acara atau penyelenggara...",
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
                ModerationEventFilter.entries.forEach { filter ->
                    DeventraCategoryChip(
                        label = if (filter == ModerationEventFilter.MENUNGGU_TINJAUAN && uiState.pendingCount > 0) {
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

        if (uiState.events.isEmpty()) {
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
                        text = "Tidak ada acara pada antrean ini",
                        style = DeventraThemeTokens.typography.h3,
                        color = DeventraColors.DeepNavy
                    )
                    Text(
                        text = "Pilih filter status lain untuk meninjau daftar acara kampus.",
                        style = DeventraThemeTokens.typography.bodyMd,
                        color = DeventraColors.OnSurfaceVariant
                    )
                }
            }
        } else {
            items(uiState.events, key = { it.id }) { event ->
                UnifiedModerationEventCard(
                    event = event,
                    onDetailClick = { onEventClick(event.id) },
                    onQuickApproveClick = { onRequestQuickApprove(event) },
                    modifier = Modifier.padding(horizontal = spacing.margin)
                )
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun UnifiedVerificationApplicationCard(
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

@Composable
private fun UnifiedModerationEventCard(
    event: EventItem,
    onDetailClick: () -> Unit,
    onQuickApproveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (statusLabel, statusTone) = when (event.publishStatus) {
        EventPublishStatus.MENUNGGU_TINJAUAN -> "Menunggu Tinjauan" to SemanticTone.WARNING
        EventPublishStatus.DIPUBLIKASIKAN -> "Dipublikasikan" to SemanticTone.SUCCESS
        EventPublishStatus.DITOLAK -> "Ditolak" to SemanticTone.ERROR
        EventPublishStatus.SELESAI -> "Selesai" to SemanticTone.INFO
        EventPublishStatus.DRAF -> "Draf" to SemanticTone.INFO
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
            .clickable(onClick = onDetailClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(DeventraShapes.Medium)
        ) {
            DeventraEventImage(
                posterUrl = event.posterUrl,
                localImageRes = event.localImageRes,
                contentDescription = event.title,
                modifier = Modifier.fillMaxSize()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DeventraStatusBadge(
                    text = event.category.label,
                    containerColor = DeventraColors.SurfaceContainerLowest,
                    contentColor = DeventraColors.DeepNavy
                )
                DeventraSemanticBadge(text = statusLabel, tone = statusTone)
            }
        }

        Text(
            text = event.title,
            style = DeventraThemeTokens.typography.h3,
            color = DeventraColors.DeepNavy
        )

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
                text = event.organizer,
                style = DeventraThemeTokens.typography.labelMd,
                color = DeventraColors.OnSurface
            )
            if (event.isOrganizerVerified) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = "Panitia Terverifikasi",
                    tint = DeventraColors.MutedGoldAccent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CalendarToday,
                contentDescription = null,
                tint = DeventraColors.OnSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "${event.dateTime} • ${event.location}",
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onDetailClick,
                modifier = Modifier.weight(1f),
                shape = DeventraShapes.Control,
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                Text("Lihat Detail", style = DeventraThemeTokens.typography.labelMd)
            }
            if (event.publishStatus == EventPublishStatus.MENUNGGU_TINJAUAN) {
                Button(
                    onClick = onQuickApproveClick,
                    modifier = Modifier.weight(1f),
                    shape = DeventraShapes.Control,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeventraColors.DeepNavy,
                        contentColor = DeventraColors.OnPrimary
                    ),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Setujui", style = DeventraThemeTokens.typography.labelMd)
                }
            }
        }
    }
}
