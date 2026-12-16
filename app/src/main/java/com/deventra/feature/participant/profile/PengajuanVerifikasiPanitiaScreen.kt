package com.deventra.feature.participant.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraGoldHighlightBadge
import com.deventra.core.components.DeventraMultilineTextField
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.DeventraTextField
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.core.time.DeventraDates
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
        "SK_Kepanitiaan_UII_${DeventraDates.currentYear()}.pdf",
        "Surat_Tugas_BEM_FTI.pdf"
    )

    DeventraStatusBarIconEffect(
        lightIcons = true,
        lightNavigationIcons = false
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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(spacing.margin),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            // Status Banner Deep Navy
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(DeventraShapes.Card)
                    .background(
                        Brush.horizontalGradient(
                            listOf(DeventraColors.NavyDeep, DeventraColors.NavyDark)
                        )
                    )
                    .padding(spacing.spaceMd),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(DeventraShapes.Control)
                        .background(DeventraColors.GoldCream),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PendingActions,
                        contentDescription = null,
                        tint = DeventraColors.NavyDeep,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val statusLabel = when (uiState.status) {
                        OrganizerVerificationStatus.BELUM_MENGAJUKAN -> "Belum Mengajukan"
                        OrganizerVerificationStatus.MENUNGGU -> "Menunggu Tinjauan"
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
                            color = Color.White
                        )
                        DeventraGoldHighlightBadge(text = statusLabel)
                    }
                    Text(
                        text = "Mode Panitia hanya dapat dibuka setelah admin memverifikasi surat tugas atau SK organisasi resmi di UII.",
                        style = DeventraThemeTokens.typography.caption,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            DeventraGoldAccentSectionHeader(title = "Formulir Pengajuan")

            // Form Card (permukaan putih)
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
                    leadingIcon = Icons.Rounded.Groups,
                    errorMessage = uiState.organizationError,
                    imeAction = ImeAction.Next
                )

                DeventraTextField(
                    value = uiState.position,
                    onValueChange = onPositionChange,
                    label = "Jabatan",
                    placeholder = "Contoh: Ketua Panitia / Sekretaris Acara",
                    leadingIcon = Icons.Rounded.Badge,
                    errorMessage = uiState.positionError,
                    imeAction = ImeAction.Next
                )

                DeventraTextField(
                    value = uiState.facultyUnit,
                    onValueChange = onFacultyUnitChange,
                    label = "Fakultas / Unit Pembina",
                    placeholder = "Contoh: Fakultas Teknologi Industri",
                    leadingIcon = Icons.Rounded.AccountBalance,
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
                                .heightIn(min = 48.dp)
                                .clip(DeventraShapes.Control)
                                .background(
                                    if (selected) DeventraColors.PrimaryFixed else DeventraColors.SurfaceContainerLow
                                )
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) DeventraColors.NavyDeep else DeventraColors.OutlineVariant,
                                    shape = DeventraShapes.Control
                                )
                                .clickable { onDocumentSelected(docName) }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Description,
                                contentDescription = null,
                                tint = DeventraColors.NavyDeep,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = docName,
                                style = DeventraThemeTokens.typography.bodyMd,
                                color = DeventraColors.OnSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (selected) {
                                DeventraGoldHighlightBadge(text = "Dipilih")
                            }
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
                        imageVector = Icons.Rounded.CheckCircle,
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
