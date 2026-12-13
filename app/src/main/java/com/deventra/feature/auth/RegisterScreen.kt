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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraTextField
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens

/**
 * Layar Daftar Akun Baru sesuai docs/stitch-reference/register/.
 */
@Composable
fun RegisterScreen(
    uiState: RegisterUiState,
    onNameChange: (String) -> Unit,
    onNimChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onRegisterClick: () -> Unit,
    onBackToLoginClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeventraColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.margin, vertical = spacing.spaceLg),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Minimal Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackToLoginClick,
                    modifier = Modifier.padding(start = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Kembali",
                        tint = DeventraColors.OnSurface
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(DeventraShapes.Pill)
                        .background(DeventraColors.SurfaceContainerLow)
                        .border(
                            width = DeventraThemeTokens.dimensions.borderWidth,
                            color = DeventraColors.OutlineVariant,
                            shape = DeventraShapes.Pill
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.School,
                        contentDescription = null,
                        tint = DeventraColors.Primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Deventra UII",
                        style = DeventraThemeTokens.typography.labelMd,
                        color = DeventraColors.Primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.spaceMd))

            Text(
                text = "Daftar Akun Baru",
                style = DeventraThemeTokens.typography.h1,
                color = DeventraColors.Primary
            )
            Spacer(modifier = Modifier.height(spacing.spaceXs))
            Text(
                text = "Bergabung dengan ekosistem acara kampus UII.",
                style = DeventraThemeTokens.typography.bodyMd,
                color = DeventraColors.OnSurfaceVariant
            )

            Spacer(modifier = Modifier.height(spacing.spaceLg))

            Column(verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)) {
                DeventraTextField(
                    value = uiState.fullName,
                    onValueChange = onNameChange,
                    label = "Nama Lengkap",
                    placeholder = "Contoh: Ahmad Fauzan",
                    errorMessage = uiState.nameError,
                    imeAction = ImeAction.Next
                )

                DeventraTextField(
                    value = uiState.nim,
                    onValueChange = onNimChange,
                    label = "NIM",
                    placeholder = "Contoh: 21523001",
                    errorMessage = uiState.nimError,
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                )

                DeventraTextField(
                    value = uiState.email,
                    onValueChange = onEmailChange,
                    label = "Email UII",
                    placeholder = "nama@students.uii.ac.id",
                    errorMessage = uiState.emailError,
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )

                DeventraTextField(
                    value = uiState.password,
                    onValueChange = onPasswordChange,
                    label = "Kata Sandi",
                    placeholder = "Minimal 8 karakter",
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
                    isPassword = true,
                    errorMessage = uiState.confirmPasswordError,
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    onImeAction = onRegisterClick
                )

                if (!uiState.generalError.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(DeventraShapes.Control)
                            .background(DeventraColors.ErrorContainer)
                            .border(1.dp, DeventraColors.Error, DeventraShapes.Control)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = uiState.generalError,
                            style = DeventraThemeTokens.typography.caption,
                            color = DeventraColors.OnErrorContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(spacing.spaceSm))

                DeventraPrimaryButton(
                    text = "Daftar Sekarang",
                    onClick = onRegisterClick
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = spacing.spaceLg, bottom = spacing.spaceSm),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Sudah punya akun?",
                style = DeventraThemeTokens.typography.bodyMd,
                color = DeventraColors.OnSurfaceVariant
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Masuk",
                style = DeventraThemeTokens.typography.labelLg,
                color = DeventraColors.DeepNavy,
                modifier = Modifier
                    .clip(DeventraShapes.Small)
                    .clickable(onClick = onBackToLoginClick)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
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
            onEmailChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onRegisterClick = {},
            onBackToLoginClick = {}
        )
    }
}
