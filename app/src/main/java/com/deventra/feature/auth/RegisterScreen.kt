package com.deventra.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraSelectField
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.DeventraTextField
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.UiiFaculties

/**
 * Layar Daftar Akun Baru selaras tampilan LoginScreen terbaru dengan kartu putih mengambang
 * serta ikon Lucide Outline seragam (22dp, stroke 2dp, warna #17365D).
 */
@Composable
fun RegisterScreen(
    uiState: RegisterUiState,
    onNameChange: (String) -> Unit,
    onNimChange: (String) -> Unit,
    onFacultyChange: (String) -> Unit,
    onStudyProgramChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onRegisterClick: () -> Unit,
    onBackToLoginClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    DeventraStatusBarIconEffect(
        lightIcons = true,
        lightNavigationIcons = false
    )

    AuthHeroBackdropLayout(
        titleLeading = "Daftar ",
        titleHighlight = "Akun Baru",
        subtitle = "Bergabung dengan ekosistem acara kampus Universitas Islam Indonesia.",
        showBackButton = true,
        onBackClick = onBackToLoginClick,
        modifier = modifier
    ) {
        AuthFloatingCard {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                DeventraTextField(
                    value = uiState.fullName,
                    onValueChange = onNameChange,
                    label = "Nama Lengkap",
                    placeholder = "Contoh: Ahmad Fauzan",
                    leadingIcon = AuthOutlineIcons.UserRound,
                    leadingIconTint = AuthHeroTokens.IconColor,
                    leadingIconSize = 22.dp,
                    containerColor = AuthHeroTokens.InputContainerColor,
                    unfocusedBorderColor = AuthHeroTokens.InputBorderColor,
                    errorMessage = uiState.nameError,
                    imeAction = ImeAction.Next
                )

                DeventraTextField(
                    value = uiState.nim,
                    onValueChange = onNimChange,
                    label = "NIM",
                    placeholder = "Contoh: 21523001",
                    leadingIcon = AuthOutlineIcons.ContactRound,
                    leadingIconTint = AuthHeroTokens.IconColor,
                    leadingIconSize = 22.dp,
                    containerColor = AuthHeroTokens.InputContainerColor,
                    unfocusedBorderColor = AuthHeroTokens.InputBorderColor,
                    errorMessage = uiState.nimError,
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                )

                DeventraSelectField(
                    value = uiState.faculty,
                    options = UiiFaculties.faculties,
                    onSelected = onFacultyChange,
                    label = "Fakultas",
                    placeholder = "Pilih fakultas",
                    leadingIcon = AuthOutlineIcons.Landmark,
                    leadingIconTint = AuthHeroTokens.IconColor,
                    leadingIconSize = 22.dp,
                    dropdownIcon = AuthOutlineIcons.ChevronDown,
                    dropdownIconTint = AuthHeroTokens.IconColor,
                    dropdownIconSize = 22.dp,
                    containerColor = AuthHeroTokens.InputContainerColor,
                    disabledContainerColor = Color(0xFFE9EEF5),
                    unfocusedBorderColor = AuthHeroTokens.InputBorderColor,
                    errorMessage = uiState.facultyError
                )

                DeventraSelectField(
                    value = uiState.studyProgram,
                    options = UiiFaculties.programsOf(uiState.faculty),
                    onSelected = onStudyProgramChange,
                    label = "Program Studi",
                    placeholder = "Pilih program studi",
                    leadingIcon = AuthOutlineIcons.GraduationCap,
                    leadingIconTint = AuthHeroTokens.IconColor,
                    leadingIconSize = 22.dp,
                    dropdownIcon = AuthOutlineIcons.ChevronDown,
                    dropdownIconTint = AuthHeroTokens.IconColor,
                    dropdownIconSize = 22.dp,
                    containerColor = AuthHeroTokens.InputContainerColor,
                    disabledContainerColor = Color(0xFFE9EEF5),
                    unfocusedBorderColor = AuthHeroTokens.InputBorderColor,
                    errorMessage = uiState.studyProgramError,
                    enabled = uiState.faculty.isNotBlank(),
                    disabledHint = "Pilih fakultas terlebih dahulu."
                )

                DeventraTextField(
                    value = uiState.phoneNumber,
                    onValueChange = onPhoneChange,
                    label = "Nomor HP",
                    placeholder = "Contoh: 085488568741",
                    leadingIcon = AuthOutlineIcons.Phone,
                    leadingIconTint = AuthHeroTokens.IconColor,
                    leadingIconSize = 22.dp,
                    containerColor = AuthHeroTokens.InputContainerColor,
                    unfocusedBorderColor = AuthHeroTokens.InputBorderColor,
                    errorMessage = uiState.phoneError,
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next
                )

                DeventraTextField(
                    value = uiState.email,
                    onValueChange = onEmailChange,
                    label = "Email UII",
                    placeholder = "nim@students.uii.ac.id",
                    helperText = "Terisi otomatis dari NIM.",
                    leadingIcon = AuthOutlineIcons.Mail,
                    leadingIconTint = AuthHeroTokens.IconColor,
                    leadingIconSize = 22.dp,
                    containerColor = AuthHeroTokens.InputContainerColor,
                    unfocusedBorderColor = AuthHeroTokens.InputBorderColor,
                    errorMessage = uiState.emailError,
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )

                DeventraTextField(
                    value = uiState.password,
                    onValueChange = onPasswordChange,
                    label = "Kata Sandi",
                    placeholder = "Minimal 8 karakter",
                    leadingIcon = AuthOutlineIcons.LockKeyhole,
                    leadingIconTint = AuthHeroTokens.IconColor,
                    leadingIconSize = 22.dp,
                    trailingIconTint = AuthHeroTokens.IconColor,
                    trailingIconSize = 22.dp,
                    passwordVisibleIcon = AuthOutlineIcons.EyeOff,
                    passwordHiddenIcon = AuthOutlineIcons.Eye,
                    containerColor = AuthHeroTokens.InputContainerColor,
                    unfocusedBorderColor = AuthHeroTokens.InputBorderColor,
                    isPassword = true,
                    errorMessage = uiState.passwordError,
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                )

                DeventraTextField(
                    value = uiState.confirmPassword,
                    onValueChange = onConfirmPasswordChange,
                    label = "Konfirmasi Kata Sandi",
                    placeholder = "Ulangi kata sandi",
                    leadingIcon = AuthOutlineIcons.LockKeyhole,
                    leadingIconTint = AuthHeroTokens.IconColor,
                    leadingIconSize = 22.dp,
                    trailingIconTint = AuthHeroTokens.IconColor,
                    trailingIconSize = 22.dp,
                    passwordVisibleIcon = AuthOutlineIcons.EyeOff,
                    passwordHiddenIcon = AuthOutlineIcons.Eye,
                    containerColor = AuthHeroTokens.InputContainerColor,
                    unfocusedBorderColor = AuthHeroTokens.InputBorderColor,
                    isPassword = true,
                    errorMessage = uiState.confirmPasswordError,
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    onImeAction = onRegisterClick
                )

                if (!uiState.generalError.isNullOrBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(DeventraShapes.Control)
                            .background(DeventraColors.ErrorContainer)
                            .border(1.dp, DeventraColors.Error, DeventraShapes.Control)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = AuthOutlineIcons.AlertCircle,
                            contentDescription = null,
                            tint = DeventraColors.OnErrorContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = uiState.generalError,
                            style = DeventraThemeTokens.typography.caption,
                            color = DeventraColors.OnErrorContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                AuthPillPrimaryButton(
                    text = "Daftar Sekarang",
                    onClick = onRegisterClick,
                    isLoading = uiState.isLoading,
                    trailingIcon = null
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sudah punya akun?",
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = AuthHeroTokens.TextSecondary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(DeventraShapes.Small)
                        .clickable(onClick = onBackToLoginClick)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Masuk",
                        style = DeventraThemeTokens.typography.labelLg.copy(fontWeight = FontWeight.Bold),
                        color = DeventraColors.NavyDeep
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun RegisterScreenPreview() {
    DeventraTheme {
        RegisterScreen(
            uiState = RegisterUiState(),
            onNameChange = {},
            onNimChange = {},
            onFacultyChange = {},
            onStudyProgramChange = {},
            onPhoneChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onRegisterClick = {},
            onBackToLoginClick = {}
        )
    }
}
