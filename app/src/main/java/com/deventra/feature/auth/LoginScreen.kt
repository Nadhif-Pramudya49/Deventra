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
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraSecondaryButton
import com.deventra.core.components.DeventraTextField
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.UserRole

/**
 * Layar Masuk (Login) sesuai docs/stitch-reference/login/.
 */
@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRememberMeChange: (Boolean) -> Unit,
    onLoginClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onSelectDemoRole: (UserRole) -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    var showDemoDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeventraColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.margin, vertical = spacing.spaceXl),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.height(spacing.spaceMd))

            // Brand Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(DeventraShapes.Card)
                        .background(DeventraColors.DeepNavy),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.School,
                        contentDescription = "Logo Deventra",
                        tint = DeventraColors.OnPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column {
                    Text(
                        text = "Deventra",
                        style = DeventraThemeTokens.typography.h2.copy(fontWeight = FontWeight.Bold),
                        color = DeventraColors.Primary
                    )
                    Text(
                        text = "Universitas Islam Indonesia",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.spaceLg))

            Text(
                text = "Masuk ke Deventra",
                style = DeventraThemeTokens.typography.h1,
                color = DeventraColors.Primary
            )
            Spacer(modifier = Modifier.height(spacing.spaceSm))
            Text(
                text = "Gunakan akun mahasiswa UII Anda untuk melanjutkan.",
                style = DeventraThemeTokens.typography.bodyMd,
                color = DeventraColors.OnSurfaceVariant
            )

            Spacer(modifier = Modifier.height(spacing.spaceXl))

            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                DeventraTextField(
                    value = uiState.email,
                    onValueChange = onEmailChange,
                    label = "Email UII",
                    placeholder = "nama@students.uii.ac.id",
                    leadingIcon = Icons.Outlined.Mail,
                    errorMessage = uiState.emailError,
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )

                DeventraTextField(
                    value = uiState.password,
                    onValueChange = onPasswordChange,
                    label = "Kata Sandi",
                    placeholder = "Masukkan kata sandi",
                    leadingIcon = Icons.Outlined.Lock,
                    isPassword = true,
                    errorMessage = uiState.passwordError,
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    onImeAction = onLoginClick
                )
            }

            Spacer(modifier = Modifier.height(spacing.spaceSm))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(DeventraShapes.Small)
                        .clickable { onRememberMeChange(!uiState.rememberMe) }
                        .padding(vertical = 4.dp, horizontal = 2.dp)
                ) {
                    Checkbox(
                        checked = uiState.rememberMe,
                        onCheckedChange = onRememberMeChange,
                        colors = CheckboxDefaults.colors(
                            checkedColor = DeventraColors.DeepNavy,
                            uncheckedColor = DeventraColors.OutlineVariant
                        ),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ingat saya",
                        style = DeventraThemeTokens.typography.bodyMd,
                        color = DeventraColors.OnSurfaceVariant
                    )
                }

                Text(
                    text = "Lupa kata sandi?",
                    style = DeventraThemeTokens.typography.labelLg,
                    color = DeventraColors.OnSecondaryFixedVariant,
                    modifier = Modifier
                        .clip(DeventraShapes.Small)
                        .clickable(onClick = onForgotPasswordClick)
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                )
            }

            if (!uiState.generalError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(spacing.spaceMd))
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

            Spacer(modifier = Modifier.height(spacing.spaceLg))

            DeventraPrimaryButton(
                text = "Masuk",
                onClick = onLoginClick
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = spacing.spaceXl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.spaceSm)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Belum punya akun?",
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = DeventraColors.OnSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Daftar sekarang",
                    style = DeventraThemeTokens.typography.labelLg,
                    color = DeventraColors.DeepNavy,
                    modifier = Modifier
                        .clip(DeventraShapes.Small)
                        .clickable(onClick = onRegisterClick)
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            Text(
                text = "Akun Uji Demo Akademik",
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.Secondary,
                modifier = Modifier
                    .clip(DeventraShapes.Small)
                    .clickable { showDemoDialog = true }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }

    if (showDemoDialog) {
        AlertDialog(
            onDismissRequest = { showDemoDialog = false },
            containerColor = DeventraColors.SurfaceContainerLowest,
            title = {
                Text(
                    text = "Pilih Akun Uji Akademik",
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.Primary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Mengisi kredensial pengujian sesuai kontrol akses berbasis peran (RBAC):",
                        style = DeventraThemeTokens.typography.bodyMd,
                        color = DeventraColors.OnSurfaceVariant
                    )
                    DeventraSecondaryButton(
                        text = "Peserta (Ahmad Fauzan)",
                        onClick = {
                            onSelectDemoRole(UserRole.PESERTA)
                            showDemoDialog = false
                        }
                    )
                    DeventraSecondaryButton(
                        text = "Panitia Terverifikasi (FTI UII)",
                        onClick = {
                            onSelectDemoRole(UserRole.PANITIA)
                            showDemoDialog = false
                        }
                    )
                    DeventraSecondaryButton(
                        text = "Admin Kemahasiswaan UII",
                        onClick = {
                            onSelectDemoRole(UserRole.ADMIN)
                            showDemoDialog = false
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showDemoDialog = false }) {
                    Text("Tutup", color = DeventraColors.DeepNavy)
                }
            }
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun LoginScreenPreview() {
    DeventraTheme {
        LoginScreen(
            uiState = LoginUiState(),
            onEmailChange = {},
            onPasswordChange = {},
            onRememberMeChange = {},
            onLoginClick = {},
            onForgotPasswordClick = {},
            onRegisterClick = {},
            onSelectDemoRole = {}
        )
    }
}
