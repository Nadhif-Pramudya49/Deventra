package com.deventra.feature.admin.organizations

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.SwapHoriz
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraCategoryChip
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraSearchBar
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.DeventraTextField
import com.deventra.core.components.SemanticTone
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.OfficialAccountRequest
import com.deventra.data.model.OrganizationAdminTenure
import com.deventra.data.model.OrganizerVerificationStatus
import com.deventra.feature.organization.OfficialRequestFilter
import com.deventra.feature.organization.OrganizationAdminHistoryCard
import com.deventra.feature.organization.OrganizationDirectoryUiState

/**
 * Layar Admin untuk mengelola Direktori Instansi Resmi (Fakultas/Prodi/Unit),
 * riwayat masa jabatan multi-admin, serta verifikasi permohonan Surat Kuasa.
 */
@Composable
fun DirektoriInstansiAdminScreen(
    uiState: OrganizationDirectoryUiState,
    onSearchQueryChange: (String) -> Unit,
    onRequestFilterSelected: (OfficialRequestFilter) -> Unit,
    onApproveRequestClick: (String) -> Unit,
    onRejectRequestClick: (String, String) -> Unit,
    onEndTenureClick: (String, String) -> Unit,
    onOpenOrganizationProfileClick: (String) -> Unit,
    onClearFeedback: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    initialTab: Int = 0
) {
    val spacing = DeventraThemeTokens.spacing
    val snackbarHostState = remember { SnackbarHostState() }
    var activeTab by remember { mutableIntStateOf(initialTab) }
    var rejectTarget by remember { mutableStateOf<OfficialAccountRequest?>(null) }
    var rejectReason by remember { mutableStateOf("") }
    var endTenureTarget by remember { mutableStateOf<OrganizationAdminTenure?>(null) }
    var endTenureReason by remember { mutableStateOf("") }

    DeventraStatusBarIconEffect(
        lightIcons = true,
        lightNavigationIcons = false
    )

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
                title = "Instansi Official & Surat Kuasa",
                onBackClick = onBackClick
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
            item(key = "segmented_tabs") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(DeventraShapes.Control)
                        .background(DeventraColors.SurfaceContainerLow)
                        .border(1.dp, DeventraColors.OutlineVariant, DeventraShapes.Control)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AdminDirectoryTabButton(
                        label = "Instansi (${uiState.organizations.size})",
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        modifier = Modifier.weight(1f)
                    )
                    AdminDirectoryTabButton(
                        label = "Surat Kuasa (${uiState.pendingRequestCount})",
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (activeTab == 0) {
                item(key = "search_org") {
                    DeventraSearchBar(
                        query = uiState.searchQuery,
                        onQueryChange = onSearchQueryChange,
                        placeholder = "Cari fakultas, prodi, unit, atau nama admin..."
                    )
                }

                items(
                    items = uiState.filteredOrganizations,
                    key = { it.id }
                ) { org ->
                    OrganizationAdminHistoryCard(
                        organization = org,
                        tenures = uiState.tenuresByOrg[org.id].orEmpty(),
                        onEndActiveTenureClick = { tenure ->
                            endTenureTarget = tenure
                            endTenureReason = ""
                        },
                        onViewOrganizationClick = { onOpenOrganizationProfileClick(org.id) }
                    )
                }
            } else {
                item(key = "request_filters") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OfficialRequestFilter.entries.forEach { filter ->
                            DeventraCategoryChip(
                                label = filter.label,
                                selected = uiState.requestFilter == filter,
                                onClick = { onRequestFilterSelected(filter) }
                            )
                        }
                    }
                }

                if (uiState.filteredRequests.isEmpty()) {
                    item(key = "empty_requests") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(DeventraShapes.Card)
                                .background(DeventraColors.SurfaceContainerLowest)
                                .border(1.dp, DeventraColors.OutlineVariant, DeventraShapes.Card)
                                .padding(spacing.spaceLg),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalance,
                                contentDescription = null,
                                tint = DeventraColors.OnSurfaceVariant,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "Tidak ada permohonan pada filter ini",
                                style = DeventraThemeTokens.typography.labelLg,
                                color = DeventraColors.NavyDeep
                            )
                        }
                    }
                } else {
                    items(
                        items = uiState.filteredRequests,
                        key = { it.id }
                    ) { req ->
                        OfficialRequestAdminCard(
                            request = req,
                            onApproveClick = { onApproveRequestClick(req.id) },
                            onRejectClick = {
                                rejectTarget = req
                                rejectReason = ""
                            }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    rejectTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { rejectTarget = null },
            containerColor = DeventraColors.SurfaceContainerLowest,
            title = {
                Text(
                    text = "Tolak Permohonan Surat Kuasa",
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.NavyDeep
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${target.applicantName} • ${target.organizationName}",
                        style = DeventraThemeTokens.typography.bodyMd,
                        color = DeventraColors.OnSurfaceVariant
                    )
                    DeventraTextField(
                        value = rejectReason,
                        onValueChange = { rejectReason = it },
                        label = "Alasan Penolakan",
                        placeholder = "Minimal 5 karakter (wajib)"
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectTarget = null }) {
                    Text("Batal", color = DeventraColors.OnSurfaceVariant)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRejectRequestClick(target.id, rejectReason)
                        rejectTarget = null
                    }
                ) {
                    Text("Tolak", color = DeventraColors.Error, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    endTenureTarget?.let { tenure ->
        AlertDialog(
            onDismissRequest = { endTenureTarget = null },
            containerColor = DeventraColors.SurfaceContainerLowest,
            title = {
                Text(
                    text = "Akhiri Masa Jabatan Admin?",
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.NavyDeep
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Masa jabatan ${tenure.adminName} (${tenure.roleTitle}) sejak ${tenure.startedAt} akan dicatat BERAKHIR hari ini.",
                        style = DeventraThemeTokens.typography.bodyMd,
                        color = DeventraColors.OnSurfaceVariant
                    )
                    DeventraTextField(
                        value = endTenureReason,
                        onValueChange = { endTenureReason = it },
                        label = "Catatan Serah Terima / Alasan",
                        placeholder = "Contoh: Periode kepengurusan selesai"
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { endTenureTarget = null }) {
                    Text("Batal", color = DeventraColors.OnSurfaceVariant)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEndTenureClick(tenure.id, endTenureReason)
                        endTenureTarget = null
                    }
                ) {
                    Text("Ya, Akhiri", color = DeventraColors.Error, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun AdminDirectoryTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(DeventraShapes.Small)
            .background(if (selected) DeventraColors.NavyDeep else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
            color = if (selected) Color.White else DeventraColors.OnSurfaceVariant
        )
    }
}

@Composable
private fun OfficialRequestAdminCard(
    request: OfficialAccountRequest,
    onApproveClick: () -> Unit,
    onRejectClick: () -> Unit
) {
    val (statusLabel, tone) = when (request.status) {
        OrganizerVerificationStatus.TERVERIFIKASI -> "Terverifikasi" to SemanticTone.SUCCESS
        OrganizerVerificationStatus.MENUNGGU -> "Menunggu" to SemanticTone.WARNING
        OrganizerVerificationStatus.DITOLAK -> "Ditolak" to SemanticTone.ERROR
        OrganizerVerificationStatus.BELUM_MENGAJUKAN -> "Belum Mengajukan" to SemanticTone.INFO
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DeventraShapes.Card)
            .background(DeventraColors.SurfaceContainerLowest)
            .border(1.dp, DeventraColors.OutlineVariant, DeventraShapes.Card)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = request.requestType.label,
                style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
                color = DeventraColors.NavyDeep
            )
            DeventraSemanticBadge(text = statusLabel, tone = tone)
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = request.organizationName,
                style = DeventraThemeTokens.typography.h3,
                color = DeventraColors.OnSurface
            )
            Text(
                text = "${request.unitType.label} • ${request.primaryLocation}",
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(DeventraShapes.Control)
                .background(DeventraColors.Background)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Pemohon: ${request.applicantName} (${request.roleTitle})",
                style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
                color = DeventraColors.NavyDeep
            )
            Text(
                text = "NIM: ${request.applicantNim} • ${request.applicantEmail}",
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )
            if (!request.replacesAdminName.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = null,
                        tint = DeventraColors.Warning,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Menggantikan admin aktif: ${request.replacesAdminName}",
                        style = DeventraThemeTokens.typography.caption.copy(fontWeight = FontWeight.SemiBold),
                        color = DeventraColors.Warning
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Description,
                    contentDescription = null,
                    tint = DeventraColors.NavyDeep,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "SK: ${request.mandateLetterNumber} • ${request.mandateDocumentName}",
                    style = DeventraThemeTokens.typography.caption.copy(fontWeight = FontWeight.Medium),
                    color = DeventraColors.OnSurface
                )
            }
            if (request.notes.isNotBlank()) {
                Text(
                    text = request.notes,
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.OnSurfaceVariant
                )
            }
        }

        if (!request.rejectionReason.isNullOrBlank()) {
            Text(
                text = "Alasan ditolak: ${request.rejectionReason}",
                style = DeventraThemeTokens.typography.caption.copy(fontWeight = FontWeight.Medium),
                color = DeventraColors.Error
            )
        } else if (!request.reviewedBy.isNullOrBlank() && !request.reviewedAt.isNullOrBlank()) {
            Text(
                text = "Ditinjau oleh ${request.reviewedBy} • ${request.reviewedAt}",
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )
        }

        if (request.status == OrganizerVerificationStatus.MENUNGGU) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onRejectClick,
                    shape = DeventraShapes.Control,
                    border = BorderStroke(1.dp, DeventraColors.Error),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DeventraColors.Error),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(" Tolak", style = DeventraThemeTokens.typography.labelMd)
                }
                Button(
                    onClick = onApproveClick,
                    shape = DeventraShapes.Control,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeventraColors.NavyDeep,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(" Setujui", style = DeventraThemeTokens.typography.labelMd)
                }
            }
        }
    }
}
