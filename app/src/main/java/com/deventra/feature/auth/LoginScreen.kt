package com.deventra.feature.auth

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deventra.core.auth.DemoLoginAccount
import com.deventra.core.auth.DemoLoginAccounts
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.DeventraTextField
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
    modifier: Modifier = Modifier,
    onEmailFocusLost: () -> Unit = {},
    backendNotice: @Composable () -> Unit = {},
    onDemoAccountClick: ((DemoLoginAccount) -> Unit)? = null
) {
    val spacing = DeventraThemeTokens.spacing

    DeventraStatusBarIconEffect(
        lightIcons = true,
        lightNavigationIcons = false
    )

    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    // Tinggi header (foto + judul) diukur sekali; latar foto & bar logo diam, isi bergulir di atasnya.
    var headerHeight by remember { mutableStateOf(0.dp) }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeventraColors.Background)
    ) {
        AuthStickyHeaderBackdrop(height = headerHeight)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(scrollState)
                // Di bawah header, isi halaman berlatar putih agar foto tidak terlihat di belakangnya.
                .drawBehind {
                    val top = headerHeight.toPx()
                    drawRect(
                        color = DeventraColors.Background,
                        topLeft = Offset(0f, top),
                        size = Size(size.width, (size.height - top).coerceAtLeast(0f))
                    )
                },
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                AuthStickyHeaderTitle(
                    title = "Masuk ke Deventra",
                    subtitle = "Temukan, daftar, dan hadiri acara kampus UII dalam satu aplikasi.",
                    modifier = Modifier.onSizeChanged { headerHeight = with(density) { it.height.toDp() } }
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
                            placeholder = "nim@students.uii.ac.id",
                            leadingIcon = Icons.Rounded.Mail,
                            errorMessage = uiState.emailError,
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next,
                            helperText = "Pakai email kampus, contoh 21523001@students.uii.ac.id",
                            isValid = uiState.isEmailValid,
                            onFocusLost = onEmailFocusLost
                        )

                        DeventraTextField(
                            value = uiState.password,
                            onValueChange = onPasswordChange,
                            label = "Kata Sandi",
                            placeholder = "Masukkan kata sandi",
                            leadingIcon = Icons.Rounded.Lock,
                            isPassword = true,
                            errorMessage = uiState.passwordError,
                            helperText = "Minimal 6 karakter",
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
                        onClick = onLoginClick,
                        isLoading = uiState.isLoading
                    )

                    Spacer(modifier = Modifier.height(spacing.spaceXs))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                }
            }

            backendNotice()

            if (onDemoAccountClick != null) {
                LoginDemoAccounts(
                    enabled = !uiState.isLoading,
                    onAccountClick = onDemoAccountClick,
                    modifier = Modifier.padding(
                        start = spacing.margin,
                        end = spacing.margin,
                        top = spacing.spaceLg
                    )
                )
            }

            LoginFirstTimeGuide(
                modifier = Modifier.padding(
                    start = spacing.margin,
                    end = spacing.margin,
                    top = spacing.spaceLg,
                    bottom = spacing.spaceLg
                )
            )
        }

        AuthStickyBrandBar(headerHeight = headerHeight)
    }
}

/** Satu langkah dalam panduan singkat pengguna baru. */
private data class LoginGuideStep(val title: String, val body: String)

private val loginGuideSteps = listOf(
    LoginGuideStep(
        title = "Masuk atau daftar",
        body = "Masuk dengan email kampus dan kata sandimu. Belum punya akun? Ketuk Daftar sekarang."
    ),
    LoginGuideStep(
        title = "Cari & daftar acara",
        body = "Buka menu Jelajahi, pilih acara, lalu ketuk Daftar Sekarang. Tiket QR tersimpan di menu Tiket."
    ),
    LoginGuideStep(
        title = "Hadiri acaranya",
        body = "Tunjukkan QR tiket ke panitia saat presensi. Sertifikat muncul di Sertifikat Saya setelah acara."
    ),
    LoginGuideStep(
        title = "Ingin membuat acara?",
        body = "Ajukan Verifikasi Panitia dari menu Profil. Setelah disetujui admin, buka Mode Panitia."
    )
)

/**
 * Masuk cepat dengan akun demo (sama dengan README): satu ketukan per peran, tanpa mengetik.
 */
@Composable
private fun LoginDemoAccounts(
    enabled: Boolean,
    onAccountClick: (DemoLoginAccount) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(DeventraShapes.Large)
            .background(DeventraColors.SurfaceContainerLowest)
            .border(
                width = DeventraThemeTokens.dimensions.borderWidth,
                color = DeventraColors.OutlineVariant,
                shape = DeventraShapes.Large
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column {
            Text(
                text = "Coba akun demo",
                style = DeventraThemeTokens.typography.labelLg.copy(fontWeight = FontWeight.Bold),
                color = DeventraColors.NavyDeep
            )
            Text(
                text = "Ketuk salah satu peran untuk langsung masuk",
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DemoLoginAccounts.all.forEach { account ->
                DemoAccountButton(
                    account = account,
                    enabled = enabled,
                    onClick = { onAccountClick(account) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DemoAccountButton(
    account: DemoLoginAccount,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = when (account.role) {
        UserRole.PESERTA -> Icons.Rounded.School
        UserRole.PANITIA -> Icons.Rounded.Groups
        UserRole.ADMIN -> Icons.Rounded.AdminPanelSettings
    }
    Column(
        modifier = modifier
            .clip(DeventraShapes.Medium)
            .background(DeventraColors.SurfaceContainerLow)
            .border(
                width = DeventraThemeTokens.dimensions.borderWidth,
                color = DeventraColors.OutlineVariant,
                shape = DeventraShapes.Medium
            )
            .clickable(
                enabled = enabled,
                onClickLabel = "Masuk sebagai ${account.label}",
                role = Role.Button,
                onClick = onClick
            )
            .heightIn(min = 72.dp)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) DeventraColors.Primary else DeventraColors.OnSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = account.label,
            style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.SemiBold),
            color = DeventraColors.NavyDeep
        )
    }
}

/**
 * Panduan singkat untuk pengguna yang baru pertama kali membuka Deventra. Tertutup secara default
 * agar layar masuk tetap ringkas bagi pengguna lama; dibuka hanya jika dibutuhkan.
 */
@Composable
private fun LoginFirstTimeGuide(modifier: Modifier = Modifier) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "loginGuideChevron"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(DeventraShapes.Large)
            .background(DeventraColors.SurfaceContainerLowest)
            .border(
                width = DeventraThemeTokens.dimensions.borderWidth,
                color = DeventraColors.OutlineVariant,
                shape = DeventraShapes.Large
            )
            .animateContentSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable(
                    onClickLabel = if (expanded) "Tutup panduan" else "Buka panduan",
                    role = Role.Button
                ) { expanded = !expanded }
                .semantics { stateDescription = if (expanded) "Terbuka" else "Tertutup" }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Lightbulb,
                contentDescription = null,
                tint = DeventraColors.GoldMuted,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Baru pertama kali?",
                    style = DeventraThemeTokens.typography.labelLg.copy(fontWeight = FontWeight.Bold),
                    color = DeventraColors.NavyDeep
                )
                Text(
                    text = "Lihat cara pakai Deventra",
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.OnSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = DeventraColors.NavyDeep,
                modifier = Modifier
                    .size(24.dp)
                    .rotate(chevronRotation)
            )
        }

        if (expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                loginGuideSteps.forEachIndexed { index, step ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(DeventraColors.NavyDeep),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                style = DeventraThemeTokens.typography.caption.copy(fontWeight = FontWeight.Bold),
                                color = DeventraColors.GoldMuted
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = step.title,
                                style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
                                color = DeventraColors.OnSurface
                            )
                            Text(
                                text = step.body,
                                style = DeventraThemeTokens.typography.bodyMd,
                                color = DeventraColors.OnSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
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
            onRegisterClick = {}
        )
    }
}
