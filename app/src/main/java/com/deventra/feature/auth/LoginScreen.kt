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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.WarningAmber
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
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.DeventraStatusBarProtection
import com.deventra.core.components.DeventraTextField
import com.deventra.core.config.AppEnvironmentConfig
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.UserRole

/**
 * Layar Masuk (Login) selaras Institutional Premium Navy & Gold.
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
    modifier: Modifier = Modifier,
    allowDemoQuickLogin: Boolean = AppEnvironmentConfig.allowDemoQuickLogin
) {
    val spacing = DeventraThemeTokens.spacing
    var showDemoDialog by remember { mutableStateOf(false) }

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
                    title = "Masuk ke Deventra",
                    subtitle = "Gunakan akun mahasiswa atau panitia UII Anda untuk melanjutkan."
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
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)) {
                        DeventraTextField(
                            value = uiState.email,
                            onValueChange = onEmailChange,
                            label = "Email UII",
                            placeholder = "nama@students.uii.ac.id",
                            leadingIcon = Icons.Rounded.Mail,
                            errorMessage = uiState.emailError,
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        )

                        DeventraTextField(
                            value = uiState.password,
                            onValueChange = onPasswordChange,
                            label = "Kata Sandi",
                            placeholder = "Masukkan kata sandi",
                            leadingIcon = Icons.Rounded.Lock,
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
                                .heightIn(min = 48.dp)
                                .clip(DeventraShapes.Small)
                                .clickable { onRememberMeChange(!uiState.rememberMe) }
                                .padding(end = 8.dp)
                        ) {
                            Checkbox(
                                checked = uiState.rememberMe,
                                onCheckedChange = onRememberMeChange,
                                colors = CheckboxDefaults.colors(
                                    checkedColor = DeventraColors.NavyDeep,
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

                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(DeventraShapes.Small)
                                .clickable(onClick = onForgotPasswordClick)
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Lupa kata sandi?",
                                style = DeventraThemeTokens.typography.labelLg,
                                color = DeventraColors.NavyDeep
                            )
                        }
                    }

                    if (!uiState.generalError.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(spacing.spaceSm))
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

                    Spacer(modifier = Modifier.height(spacing.spaceMd))

                    DeventraPrimaryButton(
                        text = "Masuk",
                        onClick = onLoginClick
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.margin, vertical = spacing.spaceLg),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.spaceXs)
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
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(DeventraShapes.Small)
                            .clickable(onClick = onRegisterClick)
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Daftar sekarang",
                            style = DeventraThemeTokens.typography.labelLg.copy(fontWeight = FontWeight.Bold),
                            color = DeventraColors.NavyDeep
                        )
                    }
                }

                if (allowDemoQuickLogin) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(DeventraShapes.Small)
                            .clickable { showDemoDialog = true }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Akun Uji Demo Akademik",
                            style = DeventraThemeTokens.typography.labelMd,
                            color = DeventraColors.Secondary
                        )
                    }
                }
            }
        }

        DeventraStatusBarProtection(visible = { scrollState.value > 0 })
    }

    if (allowDemoQuickLogin && showDemoDialog) {
        AlertDialog(
            onDismissRequest = { showDemoDialog = false },
            containerColor = DeventraColors.SurfaceContainerLowest,
            title = {
                Text(
                    text = "Pilih Akun Uji Akademik",
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.NavyDeep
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
                    Text("Tutup", color = DeventraColors.NavyDeep, fontWeight = FontWeight.Bold)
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
