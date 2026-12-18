package com.deventra.feature.participant.profile

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.deventra.R
import com.deventra.core.components.DeventraEventImage
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraGoldHighlightBadge
import com.deventra.core.components.DeventraMultilineTextField
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraSelectField
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.DeventraTextField
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.core.media.ProfilePhotoStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Halaman Edit Profil selaras Institutional Premium Navy & Gold.
 */
@Composable
fun EditProfilScreen(
    uiState: EditProfilUiState,
    onNameChange: (String) -> Unit,
    onFacultyChange: (String) -> Unit,
    onStudyProgramChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onBioChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onAvatarSelected: (String) -> Unit = {},
    onResetAvatar: () -> Unit = {},
    onAvatarError: (String) -> Unit = {}
) {
    val spacing = DeventraThemeTokens.spacing
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showPhotoSourceSheet by remember { mutableStateOf(false) }

    val ownerKey = uiState.userId.ifBlank { uiState.nim }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val saved = withContext(Dispatchers.IO) {
                    ProfilePhotoStorage.saveFromUri(context, ownerKey, uri)
                }
                saved.onSuccess(onAvatarSelected)
                    .onFailure { err ->
                        onAvatarError(err.message ?: "Gagal memproses foto dari galeri.")
                    }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            coroutineScope.launch {
                val saved = withContext(Dispatchers.IO) {
                    ProfilePhotoStorage.saveBitmap(context, ownerKey, bitmap)
                }
                saved.onSuccess(onAvatarSelected)
                    .onFailure { err ->
                        onAvatarError(err.message ?: "Gagal menyimpan foto dari kamera.")
                    }
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraLauncher.launch(null)
        } else {
            onAvatarError("Izin kamera diperlukan untuk mengambil foto profil.")
        }
    }

    DeventraStatusBarIconEffect(
        lightIcons = true,
        lightNavigationIcons = false
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraNavyTopBar(
                title = "Edit Profil",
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
            // Avatar Header Card Deep Navy
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(DeventraShapes.Card)
                    .background(
                        Brush.horizontalGradient(
                            listOf(DeventraColors.NavyDeep, DeventraColors.NavyDark)
                        )
                    )
                    .padding(spacing.spaceMd),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.spaceSm)
            ) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                            onClickLabel = "Ubah foto profil",
                            onClick = { showPhotoSourceSheet = true }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    DeventraEventImage(
                        posterUrl = uiState.avatarUrl,
                        localImageRes = if (uiState.localAvatarRes != 0) {
                            uiState.localAvatarRes
                        } else {
                            R.drawable.avatar_ahmad_fauzan
                        },
                        contentDescription = "Foto Profil",
                        modifier = Modifier
                            .size(86.dp)
                            .clip(CircleShape)
                            .border(2.dp, DeventraColors.GoldMuted, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(DeventraColors.GoldMuted)
                            .border(2.dp, DeventraColors.NavyDeep, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoCamera,
                            contentDescription = null,
                            tint = DeventraColors.NavyDeep,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(CircleShape)
                        .border(1.dp, DeventraColors.GoldMuted.copy(alpha = 0.72f), CircleShape)
                        .clickable(
                            role = Role.Button,
                            onClickLabel = "Pilih atau ubah foto profil",
                            onClick = { showPhotoSourceSheet = true }
                        )
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoCamera,
                        contentDescription = null,
                        tint = DeventraColors.GoldMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Ubah Foto Profil",
                        style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
                if (!uiState.avatarError.isNullOrBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(DeventraShapes.Control)
                            .background(DeventraColors.ErrorContainer)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = DeventraColors.OnErrorContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = uiState.avatarError,
                            style = DeventraThemeTokens.typography.caption,
                            color = DeventraColors.OnErrorContainer
                        )
                    }
                }
                DeventraGoldHighlightBadge(text = "Data Akademik Terverifikasi UII")
                Text(
                    text = "NIM ${uiState.nim} • ${uiState.email}",
                    style = DeventraThemeTokens.typography.caption,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }

            DeventraGoldAccentSectionHeader(title = "Informasi Pribadi")

            // Editable Form Card (permukaan putih)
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
                    value = uiState.fullName,
                    onValueChange = onNameChange,
                    label = "Nama Lengkap",
                    placeholder = "Masukkan nama lengkap",
                    leadingIcon = Icons.Rounded.Person,
                    errorMessage = uiState.nameError,
                    imeAction = ImeAction.Next
                )

                DeventraSelectField(
                    value = uiState.faculty,
                    options = uiState.facultyOptions,
                    onSelected = onFacultyChange,
                    label = "Fakultas",
                    placeholder = "Pilih fakultas",
                    leadingIcon = Icons.Rounded.AccountBalance,
                    errorMessage = uiState.facultyError
                )

                if (uiState.studyProgramOptions.isNotEmpty() || uiState.faculty.isBlank()) {
                    DeventraSelectField(
                        value = uiState.studyProgram,
                        options = uiState.studyProgramOptions,
                        onSelected = onStudyProgramChange,
                        label = "Program Studi",
                        placeholder = "Pilih program studi",
                        leadingIcon = Icons.Rounded.School,
                        errorMessage = uiState.studyProgramError,
                        enabled = uiState.faculty.isNotBlank(),
                        disabledHint = "Pilih fakultas terlebih dahulu."
                    )
                }

                DeventraTextField(
                    value = uiState.phoneNumber,
                    onValueChange = onPhoneChange,
                    label = "Nomor HP",
                    placeholder = "0812-xxxx-xxxx",
                    leadingIcon = Icons.Rounded.Phone,
                    errorMessage = uiState.phoneError,
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next
                )

                DeventraMultilineTextField(
                    value = uiState.bio,
                    onValueChange = onBioChange,
                    label = "Bio Singkat",
                    placeholder = "Ceritakan minat kegiatan atau organisasi Anda...",
                    minLines = 3
                )
            }

            if (uiState.isSaved) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(DeventraShapes.Card)
                        .background(DeventraColors.SuccessContainer)
                        .border(1.dp, DeventraColors.Success, DeventraShapes.Card)
                        .padding(spacing.spaceMd),
                    horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = DeventraColors.Success,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Perubahan profil berhasil disimpan.",
                        style = DeventraThemeTokens.typography.labelLg,
                        color = DeventraColors.Success
                    )
                }
            }

            DeventraPrimaryButton(
                text = "Simpan Perubahan",
                onClick = onSaveClick
            )
            Spacer(modifier = Modifier.height(spacing.spaceSm))
        }
    }

    if (showPhotoSourceSheet) {
        ProfilePhotoSourceSheet(
            hasCustomOrRemoteAvatar = !uiState.avatarUrl.isNullOrBlank(),
            onDismiss = { showPhotoSourceSheet = false },
            onPickGallery = {
                showPhotoSourceSheet = false
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onCaptureCamera = {
                showPhotoSourceSheet = false
                val hasPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                if (hasPermission) {
                    cameraLauncher.launch(null)
                } else {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            },
            onResetDefault = {
                showPhotoSourceSheet = false
                onResetAvatar()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfilePhotoSourceSheet(
    hasCustomOrRemoteAvatar: Boolean,
    onDismiss: () -> Unit,
    onPickGallery: () -> Unit,
    onCaptureCamera: () -> Unit,
    onResetDefault: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DeventraColors.SurfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Pilih Foto Profil",
                style = DeventraThemeTokens.typography.h3,
                color = DeventraColors.NavyDeep
            )
            Text(
                text = "Foto otomatis disesuaikan menjadi persegi dan tersimpan di perangkat untuk seluruh peran.",
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )

            Spacer(modifier = Modifier.height(2.dp))

            PhotoSourceActionRow(
                icon = Icons.Rounded.PhotoLibrary,
                title = "Pilih dari Galeri",
                subtitle = "Ambil foto dari penyimpanan perangkat",
                onClick = onPickGallery
            )
            PhotoSourceActionRow(
                icon = Icons.Rounded.PhotoCamera,
                title = "Ambil Foto dengan Kamera",
                subtitle = "Potret langsung menggunakan kamera perangkat",
                onClick = onCaptureCamera
            )
            if (hasCustomOrRemoteAvatar) {
                PhotoSourceActionRow(
                    icon = Icons.Rounded.RestartAlt,
                    title = "Kembalikan Foto Bawaan",
                    subtitle = "Gunakan avatar bawaan Deventra",
                    onClick = onResetDefault
                )
            }
        }
    }
}

@Composable
private fun PhotoSourceActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(DeventraShapes.Card)
            .background(DeventraColors.Background)
            .border(1.dp, DeventraColors.OutlineVariant, DeventraShapes.Card)
            .clickable(
                role = Role.Button,
                onClickLabel = title,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(DeventraColors.PrimaryFixed),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DeventraColors.NavyDeep,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = DeventraThemeTokens.typography.labelLg.copy(fontWeight = FontWeight.Bold),
                color = DeventraColors.NavyDeep
            )
            Text(
                text = subtitle,
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun EditProfilScreenPreview() {
    DeventraTheme {
        EditProfilScreen(
            uiState = EditProfilUiState(
                fullName = "Ahmad Fauzan",
                faculty = "Fakultas Teknologi Industri",
                studyProgram = "Informatika",
                phoneNumber = "0812-3456-7890",
                bio = "Mahasiswa Informatika UII",
                nim = "21523001",
                email = "21523001@students.uii.ac.id"
            ),
            onNameChange = {},
            onFacultyChange = {},
            onStudyProgramChange = {},
            onPhoneChange = {},
            onBioChange = {},
            onSaveClick = {},
            onBackClick = {}
        )
    }
}
