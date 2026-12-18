package com.deventra.feature.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deventra.core.auth.DemoLoginAccount
import com.deventra.core.auth.DemoLoginAccounts
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.DeventraTextField
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.UserRole

/**
 * Layar Masuk (Login) Institutional Premium Navy & Gold dengan kartu mengambang,
 * ikon outline konsisten, tombol Google UII, baris akun demo ringkas, dan kartu Panduan Login.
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
    onDemoAccountClick: ((DemoLoginAccount) -> Unit)? = null,
    onGuideClick: () -> Unit = {},
    onGoogleLoginClick: (() -> Unit)? = null
) {
    val spacing = DeventraThemeTokens.spacing
    var showGoogleNotice by rememberSaveable { mutableStateOf(false) }

    DeventraStatusBarIconEffect(
        lightIcons = true,
        lightNavigationIcons = false
    )

    AuthHeroBackdropLayout(
        titleLeading = "Masuk ke ",
        titleHighlight = "Deventra",
        subtitle = "Temukan, daftar, dan hadiri berbagai acara kampus UII dalam satu aplikasi.",
        modifier = modifier,
        trailingHeroAction = {
            HeroGuideShortcutButton(onClick = onGuideClick)
        }
    ) {
        AuthFloatingCard {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                DeventraTextField(
                    value = uiState.email,
                    onValueChange = onEmailChange,
                    label = "Email UII",
                    placeholder = "nim@students.uii.ac.id",
                    leadingIcon = AuthOutlineIcons.Mail,
                    leadingIconTint = AuthHeroTokens.IconColor,
                    leadingIconSize = 22.dp,
                    containerColor = AuthHeroTokens.InputContainerColor,
                    unfocusedBorderColor = AuthHeroTokens.InputBorderColor,
                    errorMessage = uiState.emailError,
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                    helperText = "Pakai email kampus, contoh: 21523001@students.uii.ac.id",
                    isValid = uiState.isEmailValid,
                    onFocusLost = onEmailFocusLost
                )

                DeventraTextField(
                    value = uiState.password,
                    onValueChange = onPasswordChange,
                    label = "Kata Sandi",
                    placeholder = "Masukkan kata sandi",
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
                    helperText = "Minimal 6 karakter",
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    onImeAction = onLoginClick
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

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
                            uncheckedColor = AuthHeroTokens.InputBorderColor
                        ),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ingat saya",
                        style = DeventraThemeTokens.typography.bodyMd,
                        color = AuthHeroTokens.TextPrimary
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
                        style = DeventraThemeTokens.typography.labelLg.copy(fontWeight = FontWeight.SemiBold),
                        color = DeventraColors.NavyDeep
                    )
                }
            }

            if (!uiState.generalError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(spacing.spaceXs))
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

            Spacer(modifier = Modifier.height(10.dp))

            AuthPillPrimaryButton(
                text = "Masuk",
                onClick = onLoginClick,
                isLoading = uiState.isLoading
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = AuthHeroTokens.CardBorderColor
                )
                Text(
                    text = "atau",
                    style = DeventraThemeTokens.typography.caption,
                    color = AuthHeroTokens.TextSecondary
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = AuthHeroTokens.CardBorderColor
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    if (onGoogleLoginClick != null) {
                        onGoogleLoginClick()
                    } else {
                        showGoogleNotice = !showGoogleNotice
                    }
                },
                enabled = !uiState.isLoading,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, AuthHeroTokens.OutlineButtonBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = AuthHeroTokens.TextPrimary
                ),
                contentPadding = PaddingValues(horizontal = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                GoogleBrandIcon(modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Masuk dengan Google (UII)",
                    style = DeventraThemeTokens.typography.labelLg.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = AuthHeroTokens.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            AnimatedVisibility(visible = showGoogleNotice) {
                Text(
                    text = "Login Google UII segera hadir — gunakan Email UII atau akun demo.",
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.Info,
                    modifier = Modifier.padding(top = 8.dp, start = 4.dp, end = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Belum punya akun?",
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = AuthHeroTokens.TextSecondary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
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

            Spacer(modifier = Modifier.height(4.dp))

            backendNotice()

            if (onDemoAccountClick != null) {
                Spacer(modifier = Modifier.height(14.dp))
                CompactDemoAccountBar(
                    enabled = !uiState.isLoading,
                    onAccountClick = onDemoAccountClick
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LoginGuideEntryCard(onClick = onGuideClick)
    }
}

@Composable
private fun HeroGuideShortcutButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(
                role = Role.Button,
                onClickLabel = "Buka Panduan Login",
                onClick = onClick
            )
            .semantics { contentDescription = "Buka Panduan Login" },
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.size(44.dp)) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
                    .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = AuthOutlineIcons.Lightbulb,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-1).dp, y = 1.dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(DeventraColors.GoldMuted)
            )
        }
    }
}

/**
 * Baris "Pilih akun demo" ringkas tepat di bawah banner status Supabase di dalam kartu putih.
 */
@Composable
private fun CompactDemoAccountBar(
    enabled: Boolean,
    onAccountClick: (DemoLoginAccount) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = AuthOutlineIcons.Users,
                contentDescription = null,
                tint = AuthHeroTokens.IconColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Pilih akun demo",
                style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
                color = AuthHeroTokens.TextPrimary
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DemoLoginAccounts.all.forEach { account ->
                CompactDemoRoleButton(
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
private fun CompactDemoRoleButton(
    account: DemoLoginAccount,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = when (account.role) {
        UserRole.PESERTA -> AuthOutlineIcons.UserRound
        UserRole.PANITIA -> AuthOutlineIcons.ShieldCheck
        UserRole.ADMIN -> AuthOutlineIcons.Settings
    }
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, AuthHeroTokens.OutlineButtonBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = AuthHeroTokens.TextPrimary
        ),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
        modifier = modifier
            .height(46.dp)
            .semantics { contentDescription = "Masuk demo sebagai ${account.label}" }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) AuthHeroTokens.IconColor else DeventraColors.OnSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = account.label,
                style = DeventraThemeTokens.typography.labelMd.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = if (enabled) AuthHeroTokens.TextPrimary else DeventraColors.OnSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Kartu navigasi terpisah menuju halaman [PanduanLoginScreen] agar layar masuk tetap bersih.
 */
@Composable
private fun LoginGuideEntryCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, AuthHeroTokens.CardBorderColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFCBD5E1))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFEF3D6)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AuthOutlineIcons.Lightbulb,
                        contentDescription = null,
                        tint = Color(0xFFD49A2A),
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Panduan Login",
                        style = DeventraThemeTokens.typography.labelLg.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = DeventraColors.NavyDeep
                    )
                    Text(
                        text = "Lihat langkah masuk ke aplikasi, ketentuan akun, dan solusi jika mengalami kendala.",
                        style = DeventraThemeTokens.typography.caption.copy(lineHeight = 16.sp),
                        color = AuthHeroTokens.TextSecondary
                    )
                }

                Icon(
                    imageVector = AuthOutlineIcons.ChevronRight,
                    contentDescription = null,
                    tint = AuthHeroTokens.IconColor,
                    modifier = Modifier.size(20.dp)
                )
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
            onRegisterClick = {},
            onDemoAccountClick = {}
        )
    }
}
