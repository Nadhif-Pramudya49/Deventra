package com.deventra.feature.participant.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deventra.R
import com.deventra.core.components.DeventraEventImage
import com.deventra.core.components.DeventraMultilineTextField
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraTextField
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens

/**
 * Halaman Edit Profil konsisten dengan Design System Deventra.
 */
@Composable
fun EditProfilScreen(
    uiState: EditProfilUiState,
    onNameChange: (String) -> Unit,
    onFacultyChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onBioChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing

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
                .verticalScroll(rememberScrollState())
                .padding(spacing.margin),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceLg)
        ) {
            // Avatar Header Card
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
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.spaceSm)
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
                        .size(80.dp)
                        .clip(CircleShape)
                        .border(1.dp, DeventraColors.OutlineVariant, CircleShape)
                )
                Text(
                    text = "Data Akademik Terverifikasi UII",
                    style = DeventraThemeTokens.typography.labelMd,
                    color = DeventraColors.DeepNavy
                )
                Text(
                    text = "NIM ${uiState.nim} • ${uiState.email}",
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.OnSurfaceVariant
                )
            }

            // Editable Form Card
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
                    leadingIcon = Icons.Outlined.Person,
                    errorMessage = uiState.nameError,
                    imeAction = ImeAction.Next
                )

                DeventraTextField(
                    value = uiState.faculty,
                    onValueChange = onFacultyChange,
                    label = "Fakultas / Program Studi",
                    placeholder = "Contoh: Fakultas Teknologi Industri",
                    leadingIcon = Icons.Outlined.AccountBalance,
                    errorMessage = uiState.facultyError,
                    imeAction = ImeAction.Next
                )

                DeventraTextField(
                    value = uiState.phoneNumber,
                    onValueChange = onPhoneChange,
                    label = "Nomor Telepon",
                    placeholder = "0812-xxxx-xxxx",
                    leadingIcon = Icons.Outlined.Phone,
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
                        imageVector = Icons.Outlined.CheckCircle,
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
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun EditProfilScreenPreview() {
    DeventraTheme {
        EditProfilScreen(
            uiState = EditProfilUiState(
                fullName = "Ahmad Fauzan",
                faculty = "Fakultas Teknologi Industri",
                phoneNumber = "0812-3456-7890",
                bio = "Mahasiswa Informatika UII",
                nim = "21523001",
                email = "21523001@students.uii.ac.id"
            ),
            onNameChange = {},
            onFacultyChange = {},
            onPhoneChange = {},
            onBioChange = {},
            onSaveClick = {},
            onBackClick = {}
        )
    }
}
