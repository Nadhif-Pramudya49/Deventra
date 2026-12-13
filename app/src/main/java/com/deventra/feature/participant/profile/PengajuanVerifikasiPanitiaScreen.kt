package com.deventra.feature.participant.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.PendingActions
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraMultilineTextField
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraStatusBadge
import com.deventra.core.components.DeventraTextField
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.OrganizerVerificationStatus

/**
 * Halaman Pengajuan Verifikasi Panitia sebagai gerbang RBAC bagi Peserta yang ingin mengakses Mode Panitia.
 */
@Composable
fun PengajuanVerifikasiPanitiaScreen(
    uiState: OrganizerVerificationUiState,
    onOrganizationChange: (String) -> Unit,
    onPositionChange: (String) -> Unit,
    onFacultyUnitChange: (String) -> Unit,
    onDocumentSelected: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onSubmitClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    val sampleDocuments = listOf(
        "SK_Kepanitiaan_UII_2025.pdf",
        "Surat_Tugas_BEM_FTI.pdf"
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraNavyTopBar(
                title = "Verifikasi Panitia",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(spacing.margin),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceLg)
        ) {
            // Status Banner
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
                    .padding(spacing.spaceMd),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.PendingActions,
                    contentDescription = null,
                    tint = DeventraColors.MutedGold,
                    modifier = Modifier.size(28.dp)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val statusLabel = when (uiState.status) {
                        OrganizerVerificationStatus.BELUM_MENGAJUKAN -> "Belum Mengajukan"
                        OrganizerVerificationStatus.MENUNGGU -> "Menunggu Tinjauan Admin"
                        OrganizerVerificationStatus.TERVERIFIKASI -> "Terverifikasi"
                        OrganizerVerificationStatus.DITOLAK -> "Perlu Pengajuan Ulang"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Status Izin Panitia",
                            style = DeventraThemeTokens.typography.labelLg,
                            color = DeventraColors.OnSurface
                        )
                        DeventraStatusBadge(
                            text = statusLabel,
                            containerColor = DeventraColors.TertiaryFixed,
                            contentColor = DeventraColors.OnTertiaryFixedVariant
                        )
                    }
                    Text(
                        text = "Mode Panitia hanya dapat dibuka setelah admin memverifikasi surat tugas atau SK organisasi resmi di UII.",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant
                    )
                }
            }

            // Form Card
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
                verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
            ) {
                DeventraTextField(
                    value = uiState.organizationName,
                    onValueChange = onOrganizationChange,
                    label = "Nama Organisasi / UKM / Lembaga",
                    placeholder = "Contoh: BEM Fakultas Teknologi Industri UII",
                    leadingIcon = Icons.Outlined.Groups,
                    errorMessage = uiState.organizationError,
                    imeAction = ImeAction.Next
                )

                DeventraTextField(
                    value = uiState.position,
                    onValueChange = onPositionChange,
                    label = "Jabatan",
                    placeholder = "Contoh: Ketua Panitia / Sekretaris Acara",
                    leadingIcon = Icons.Outlined.Badge,
                    errorMessage = uiState.positionError,
                    imeAction = ImeAction.Next
                )

                DeventraTextField(
                    value = uiState.facultyUnit,
                    onValueChange = onFacultyUnitChange,
                    label = "Fakultas / Unit Pembina",
                    placeholder = "Contoh: Fakultas Teknologi Industri",
                    leadingIcon = Icons.Outlined.AccountBalance,
                    errorMessage = uiState.facultyUnitError,
                    imeAction = ImeAction.Next
                )

                Column(verticalArrangement = Arrangement.spacedBy(spacing.spaceXs)) {
                    Text(
                        text = "Dokumen Pendukung (SK / Surat Tugas)",
                        style = DeventraThemeTokens.typography.labelMd,
                        color = DeventraColors.OnSurface
                    )
                    sampleDocuments.forEach { docName ->
                        val selected = docName == uiState.selectedDocument
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(DeventraShapes.Control)
                                .background(
                                    if (selected) DeventraColors.PrimaryFixed else DeventraColors.SurfaceContainerLow
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (selected) DeventraColors.Primary else DeventraColors.OutlineVariant,
                                    shape = DeventraShapes.Control
                                )
                                .clickable { onDocumentSelected(docName) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Description,
                                contentDescription = null,
                                tint = DeventraColors.Primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = docName,
                                style = DeventraThemeTokens.typography.bodyMd,
                                color = DeventraColors.OnSurface
                            )
                        }
                    }
                }

                DeventraMultilineTextField(
                    value = uiState.notes,
                    onValueChange = onNotesChange,
                    label = "Catatan Tambahan (Opsional)",
                    placeholder = "Jelaskan agenda acara yang akan diselenggarakan...",
                    minLines = 3
                )
            }

            if (uiState.isSubmitted) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(DeventraShapes.Card)
                        .background(DeventraColors.SuccessContainer)
                        .border(1.dp, DeventraColors.Success, DeventraShapes.Card)
                        .padding(spacing.spaceMd),
                    horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = DeventraColors.Success,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Pengajuan Terkirim",
                            style = DeventraThemeTokens.typography.labelLg,
                            color = DeventraColors.Success
                        )
                        Text(
                            text = "Berkas verifikasi panitia Anda telah masuk antrean tinjauan Admin Kemahasiswaan UII.",
                            style = DeventraThemeTokens.typography.caption,
                            color = DeventraColors.OnSurfaceVariant
                        )
                    }
                }
            }

            DeventraPrimaryButton(
                text = "Kirim Pengajuan Verifikasi",
                onClick = onSubmitClick
            )
            Spacer(modifier = Modifier.height(spacing.spaceSm))
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun PengajuanVerifikasiPanitiaPreview() {
    DeventraTheme {
        PengajuanVerifikasiPanitiaScreen(
            uiState = OrganizerVerificationUiState(),
            onOrganizationChange = {},
            onPositionChange = {},
            onFacultyUnitChange = {},
            onDocumentSelected = {},
            onNotesChange = {},
            onSubmitClick = {},
            onBackClick = {}
        )
    }
}
