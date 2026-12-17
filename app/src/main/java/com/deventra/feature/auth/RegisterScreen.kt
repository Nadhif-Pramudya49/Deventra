package com.deventra.feature.auth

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraSelectField
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.DeventraStatusBarProtection
import com.deventra.core.components.DeventraTextField
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.UiiFaculties

/**
 * Layar Daftar Akun Baru selaras Institutional Premium Navy & Gold.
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
    val spacing = DeventraThemeTokens.spacing

    DeventraStatusBarIconEffect(
        lightIcons = true,
        lightNavigationIcons = false
    )

    val scrollState = rememberScrollState()
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DeventraColors.Background)
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                AuthNavyBrandHeader(
                    title = "Daftar Akun Baru",
                    subtitle = "Bergabung dengan ekosistem acara kampus Universitas Islam Indonesia.",
                    showBackButton = true,
                    onBackClick = onBackToLoginClick
                )

                Spacer(modifier = Modifier.height(spacing.spaceLg))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.margin)
                        .clip(DeventraShapes.Large)
                        .background(DeventraColors.SurfaceContainerLowest)
                        .border(
                            width = DeventraThemeTokens.dimensions.borderWidth,
                            color = DeventraColors.OutlineVariant,
                            shape = DeventraShapes.Large
                        )
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
                ) {
                    DeventraTextField(
                        value = uiState.fullName,
                        onValueChange = onNameChange,
                        label = "Nama Lengkap",
                        placeholder = "Contoh: Ahmad Fauzan",
                        leadingIcon = Icons.Rounded.Person,
                        errorMessage = uiState.nameError,
                        imeAction = ImeAction.Next
                    )

                    DeventraTextField(
                        value = uiState.nim,
                        onValueChange = onNimChange,
                        label = "NIM",
                        placeholder = "Contoh: 21523001",
                        leadingIcon = Icons.Rounded.Badge,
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
                        leadingIcon = Icons.Rounded.AccountBalance,
                        errorMessage = uiState.facultyError
                    )

                    DeventraSelectField(
                        value = uiState.studyProgram,
                        options = UiiFaculties.programsOf(uiState.faculty),
                        onSelected = onStudyProgramChange,
                        label = "Program Studi",
                        placeholder = "Pilih program studi",
                        leadingIcon = Icons.Rounded.School,
                        errorMessage = uiState.studyProgramError,
                        enabled = uiState.faculty.isNotBlank(),
                        disabledHint = "Pilih fakultas terlebih dahulu."
                    )

                    DeventraTextField(
                        value = uiState.phoneNumber,
                        onValueChange = onPhoneChange,
                        label = "Nomor HP",
                        placeholder = "Contoh: 0812-3456-7890",
                        leadingIcon = Icons.Rounded.Phone,
                        errorMessage = uiState.phoneError,
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next
                    )

                    DeventraTextField(
                        value = uiState.email,
                        onValueChange = onEmailChange,
                        label = "Email UII",
                        placeholder = "NIM@students.uii.ac.id",
                        helperText = "Terisi otomatis dari NIM.",
                        leadingIcon = Icons.Rounded.Mail,
                        errorMessage = uiState.emailError,
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )

                    DeventraTextField(
                        value = uiState.password,
                        onValueChange = onPasswordChange,
                        label = "Kata Sandi",
                        placeholder = "Minimal 8 karakter",
                        leadingIcon = Icons.Rounded.Lock,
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
                        leadingIcon = Icons.Rounded.Lock,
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
                                imageVector = Icons.Rounded.WarningAmber,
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

                    Spacer(modifier = Modifier.height(spacing.spaceXs))

                    DeventraPrimaryButton(
                        text = "Daftar Sekarang",
                        onClick = onRegisterClick,
                        isLoading = uiState.isLoading
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.margin, vertical = spacing.spaceLg),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sudah punya akun?",
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = DeventraColors.OnSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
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

        DeventraStatusBarProtection(visible = { scrollState.value > 0 })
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
