package com.deventra.feature.organization

import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraCategoryChip
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraMultilineTextField
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraSelectField
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.DeventraTextField
import com.deventra.core.components.SemanticTone
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.OfficialAccountRequest
import com.deventra.data.model.OfficialOrganization
import com.deventra.data.model.OfficialRequestType
import com.deventra.data.model.OrganizationAdminStatus
import com.deventra.data.model.OrganizationAdminTenure
import com.deventra.data.model.OrganizationUnitType
import com.deventra.data.model.OrganizerVerificationStatus

/**
 * Formulir resmi Permohonan Akun Official Instansi (Fakultas/Prodi/Unit),
 * Penambahan Admin pendamping, atau Pergantian Admin berbasis Surat Kuasa.
 */
@Composable
fun PengajuanAkunOfficialScreen(
    formState: OfficialRequestFormUiState,
    organizations: List<OfficialOrganization>,
    tenuresByOrg: Map<String, List<OrganizationAdminTenure>>,
    myRequests: List<OfficialAccountRequest>,
    onRequestTypeSelected: (OfficialRequestType) -> Unit,
    onTargetOrganizationSelected: (String) -> Unit,
    onOrganizationNameChange: (String) -> Unit,
    onUnitTypeSelected: (OrganizationUnitType) -> Unit,
    onPrimaryLocationChange: (String) -> Unit,
    onFacultyParentChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onRoleTitleChange: (String) -> Unit,
    onReplacedTenureSelected: (String) -> Unit,
    onMandateLetterNumberChange: (String) -> Unit,
    onMandateDocumentSelected: (String, String?) -> Unit,
    onNotesChange: (String) -> Unit,
    onSubmitClick: () -> Unit,
    onClearMessages: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    DeventraStatusBarIconEffect(
        lightIcons = true,
        lightNavigationIcons = false
    )

    val documentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val resolvedName = context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            } ?: "Surat_Kuasa_Resmi.pdf"
            onMandateDocumentSelected(resolvedName, uri.toString())
        }
    }

    LaunchedEffect(formState.successMessage) {
        formState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearMessages()
        }
    }

    val selectedOrg = organizations.firstOrNull { it.id == formState.targetOrganizationId }
    val replaceableTenures = selectedOrg?.let { org ->
        tenuresByOrg[org.id].orEmpty().filter { it.status == OrganizationAdminStatus.AKTIF }
    }.orEmpty()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            DeventraNavyTopBar(
                title = "Akun Official & Surat Kuasa",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(spacing.margin),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            // Hero Banner
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(DeventraShapes.Card)
                    .background(
                        Brush.verticalGradient(listOf(DeventraColors.NavyDeep, DeventraColors.NavyDark))
                    )
                    .padding(spacing.spaceMd),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Permohonan Resmi Instansi UII",
                    style = DeventraThemeTokens.typography.h3.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = "Setiap Fakultas, Program Studi, atau Unit memiliki profil resmi tetap. Pengangkatan dan pergantian admin wajib melampirkan Surat Kuasa agar transparan.",
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.GoldCream.copy(alpha = 0.92f)
                )
            }

            DeventraGoldAccentSectionHeader(title = "Jenis Permohonan")

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OfficialRequestType.entries.forEach { type ->
                    DeventraCategoryChip(
                        label = type.label,
                        selected = formState.requestType == type,
                        onClick = { onRequestTypeSelected(type) }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(DeventraShapes.Card)
                    .background(DeventraColors.SurfaceContainerLowest)
                    .border(1.dp, DeventraColors.OutlineVariant, DeventraShapes.Card)
                    .padding(spacing.spaceMd),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (formState.requestType == OfficialRequestType.BUAT_AKUN_OFFICIAL) {
                    DeventraTextField(
                        value = formState.organizationName,
                        onValueChange = onOrganizationNameChange,
                        label = "Nama Instansi / Fakultas / Prodi",
                        placeholder = "Contoh: Program Studi Informatika UII",
                        leadingIcon = Icons.Rounded.AccountBalance
                    )
                    DeventraSelectField(
                        value = formState.unitType.label,
                        options = OrganizationUnitType.entries.map { it.label },
                        onSelected = { label ->
                            OrganizationUnitType.entries.firstOrNull { it.label == label }
                                ?.let(onUnitTypeSelected)
                        },
                        label = "Kategori Unit",
                        placeholder = "Pilih jenis instansi",
                        leadingIcon = Icons.Rounded.Badge
                    )
                    DeventraTextField(
                        value = formState.primaryLocation,
                        onValueChange = onPrimaryLocationChange,
                        label = "Gedung / Lokasi Utama",
                        placeholder = "Contoh: Gedung KH. Mas Mansur, FTI UII",
                        leadingIcon = Icons.Rounded.LocationOn
                    )
                    DeventraTextField(
                        value = formState.facultyParent,
                        onValueChange = onFacultyParentChange,
                        label = "Fakultas / Induk Organisasi",
                        placeholder = "Contoh: Universitas Islam Indonesia"
                    )
                    DeventraMultilineTextField(
                        value = formState.organizationDescription,
                        onValueChange = onDescriptionChange,
                        label = "Deskripsi Singkat Instansi",
                        placeholder = "Jelaskan cakupan kegiatan dan profil resmi instansi..."
                    )
                } else {
                    DeventraSelectField(
                        value = selectedOrg?.name.orEmpty(),
                        options = organizations.map { it.name },
                        onSelected = { pickedName ->
                            organizations.firstOrNull { it.name == pickedName }
                                ?.let { onTargetOrganizationSelected(it.id) }
                        },
                        label = "Pilih Instansi Resmi Terdaftar",
                        placeholder = "Pilih fakultas / prodi / unit",
                        leadingIcon = Icons.Rounded.AccountBalance
                    )

                    if (formState.requestType == OfficialRequestType.GANTI_ADMIN && selectedOrg != null) {
                        val selectedReplacedName = replaceableTenures
                            .firstOrNull { it.id == formState.replacesTenureId }
                            ?.let { "${it.adminName} (${it.roleTitle})" }
                            .orEmpty()
                        DeventraSelectField(
                            value = selectedReplacedName,
                            options = replaceableTenures.map { "${it.adminName} (${it.roleTitle})" },
                            onSelected = { label ->
                                replaceableTenures
                                    .firstOrNull { "${it.adminName} (${it.roleTitle})" == label }
                                    ?.let { onReplacedTenureSelected(it.id) }
                            },
                            label = "Admin Aktif yang Digantikan",
                            placeholder = "Pilih admin yang akan diganti",
                            leadingIcon = Icons.Rounded.Badge,
                            enabled = replaceableTenures.isNotEmpty(),
                            disabledHint = "Belum ada admin aktif pada instansi ini."
                        )
                    }
                }

                DeventraTextField(
                    value = formState.roleTitle,
                    onValueChange = onRoleTitleChange,
                    label = "Jabatan Admin Instansi",
                    placeholder = "Contoh: Admin Utama / Admin 2 / Koordinator",
                    leadingIcon = Icons.Rounded.Badge
                )

                DeventraTextField(
                    value = formState.mandateLetterNumber,
                    onValueChange = onMandateLetterNumberChange,
                    label = "Nomor Surat Kuasa Resmi",
                    placeholder = "Contoh: SK-FTI/092/XII/2026",
                    leadingIcon = Icons.Rounded.Description
                )

                // Pemilih dokumen Surat Kuasa
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Lampiran Surat Kuasa (PDF / Gambar)",
                        style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.SemiBold),
                        color = DeventraColors.OnSurface
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(DeventraShapes.Control)
                            .background(DeventraColors.SurfaceContainerLow)
                            .border(1.dp, DeventraColors.OutlineVariant, DeventraShapes.Control)
                            .clickable {
                                documentPicker.launch(arrayOf("application/pdf", "image/*"))
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (formState.mandateDocumentName.isNotBlank()) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.UploadFile
                            },
                            contentDescription = null,
                            tint = if (formState.mandateDocumentName.isNotBlank()) {
                                DeventraColors.Success
                            } else {
                                DeventraColors.NavyDeep
                            },
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = formState.mandateDocumentName.ifBlank { "Ketuk untuk memilih file Surat Kuasa resmi" },
                            style = DeventraThemeTokens.typography.bodyMd,
                            color = if (formState.mandateDocumentName.isNotBlank()) {
                                DeventraColors.OnSurface
                            } else {
                                DeventraColors.OnSurfaceVariant
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Surat_Kuasa_Fakultas_2026.pdf", "SK_Penunjukan_Admin_Prodi.pdf").forEach { sample ->
                            DeventraCategoryChip(
                                label = "Contoh: $sample",
                                selected = formState.mandateDocumentName == sample,
                                onClick = { onMandateDocumentSelected(sample, null) }
                            )
                        }
                    }
                }

                DeventraMultilineTextField(
                    value = formState.notes,
                    onValueChange = onNotesChange,
                    label = "Catatan untuk Admin Kampus",
                    placeholder = "Tuliskan tujuan permohonan atau periode kepengurusan..."
                )

                if (!formState.errorMessage.isNullOrBlank()) {
                    Text(
                        text = formState.errorMessage,
                        style = DeventraThemeTokens.typography.caption.copy(fontWeight = FontWeight.SemiBold),
                        color = DeventraColors.Error
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                DeventraPrimaryButton(
                    text = "Kirim Permohonan Resmi",
                    onClick = onSubmitClick
                )
            }

            if (myRequests.isNotEmpty()) {
                DeventraGoldAccentSectionHeader(title = "Riwayat Permohonan Anda")
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    myRequests.forEach { req ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(DeventraShapes.Card)
                                .background(DeventraColors.SurfaceContainerLowest)
                                .border(1.dp, DeventraColors.OutlineVariant, DeventraShapes.Card)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = req.requestType.label,
                                    style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
                                    color = DeventraColors.NavyDeep
                                )
                                val (statusText, statusTone) = when (req.status) {
                                    OrganizerVerificationStatus.TERVERIFIKASI -> "Terverifikasi" to SemanticTone.SUCCESS
                                    OrganizerVerificationStatus.MENUNGGU -> "Menunggu" to SemanticTone.WARNING
                                    OrganizerVerificationStatus.DITOLAK -> "Ditolak" to SemanticTone.ERROR
                                    OrganizerVerificationStatus.BELUM_MENGAJUKAN -> "Belum Mengajukan" to SemanticTone.INFO
                                }
                                DeventraSemanticBadge(
                                    text = statusText,
                                    tone = statusTone
                                )
                            }
                            Text(
                                text = req.organizationName,
                                style = DeventraThemeTokens.typography.labelLg,
                                color = DeventraColors.OnSurface
                            )
                            Text(
                                text = "SK: ${req.mandateLetterNumber} • ${req.submittedAt}",
                                style = DeventraThemeTokens.typography.caption,
                                color = DeventraColors.OnSurfaceVariant
                            )
                            if (!req.rejectionReason.isNullOrBlank()) {
                                Text(
                                    text = "Alasan penolakan: ${req.rejectionReason}",
                                    style = DeventraThemeTokens.typography.caption,
                                    color = DeventraColors.Error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
