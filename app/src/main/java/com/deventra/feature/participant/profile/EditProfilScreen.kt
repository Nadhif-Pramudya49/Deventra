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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.School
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing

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
                        .border(2.dp, DeventraColors.GoldMuted, CircleShape)
                )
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
