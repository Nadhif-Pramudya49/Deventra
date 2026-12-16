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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.MarkEmailRead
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
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.DeventraStatusBarProtection
import com.deventra.core.components.DeventraTextField
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens

/**
 * Layar Lupa Kata Sandi selaras Institutional Premium Navy & Gold.
 */
@Composable
fun LupaPasswordScreen(
    uiState: ForgotPasswordUiState,
    onEmailChange: (String) -> Unit,
    onSubmitClick: () -> Unit,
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
                    title = "Lupa Kata Sandi",
                    subtitle = "Masukkan alamat email UII Anda yang terdaftar. Kami akan mengirimkan tautan untuk mengatur ulang kata sandi Anda.",
                    showBackButton = true,
                    onBackClick = onBackToLoginClick
                )

                Spacer(modifier = Modifier.height(spacing.spaceLg))

                // Recovery Form Card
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(DeventraShapes.Control)
                                .background(DeventraColors.GoldCream),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LockReset,
                                contentDescription = null,
                                tint = DeventraColors.NavyDeep,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Pemulihan Akun UII",
                                style = DeventraThemeTokens.typography.h3,
                                color = DeventraColors.NavyDeep
                            )
                            Text(
                                text = "Verifikasi alamat email kampus terdaftar",
                                style = DeventraThemeTokens.typography.caption,
                                color = DeventraColors.OnSurfaceVariant
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(spacing.spaceXs)) {
                        DeventraTextField(
                            value = uiState.email,
                            onValueChange = onEmailChange,
                            label = "Email UII",
                            placeholder = "nama@students.uii.ac.id",
                            leadingIcon = Icons.Rounded.Mail,
                            errorMessage = uiState.emailError,
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Done,
                            onImeAction = onSubmitClick
                        )
                        Text(
                            text = "Gunakan domain resmi @students.uii.ac.id atau @uii.ac.id",
                            style = DeventraThemeTokens.typography.caption,
                            color = DeventraColors.OnSurfaceVariant
                        )
                    }

                    DeventraPrimaryButton(
                        text = "Kirim Tautan Pemulihan",
                        onClick = onSubmitClick
                    )
                }

                if (!uiState.submittedEmail.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(spacing.spaceMd))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.margin)
                            .clip(DeventraShapes.Card)
                            .background(DeventraColors.PrimaryFixed)
                            .border(
                                width = DeventraThemeTokens.dimensions.borderWidth,
                                color = DeventraColors.NavyDeep.copy(alpha = 0.25f),
                                shape = DeventraShapes.Card
                            )
                            .padding(spacing.spaceMd),
                        horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MarkEmailRead,
                            contentDescription = null,
                            tint = DeventraColors.NavyDeep,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Tautan Pemulihan Terkirim",
                                style = DeventraThemeTokens.typography.labelLg,
                                color = DeventraColors.NavyDeep
                            )
                            Text(
                                text = "Instruksi pengaturan ulang kata sandi telah dikirim ke ${uiState.submittedEmail}. Silakan periksa kotak masuk atau folder spam Anda.",
                                style = DeventraThemeTokens.typography.caption,
                                color = DeventraColors.OnPrimaryFixedVariant
                            )
                        }
                    }
                }
            }

            // Secondary Action at Bottom
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.margin, vertical = spacing.spaceXl),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(DeventraShapes.Medium)
                        .clickable(onClick = onBackToLoginClick)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = DeventraColors.NavyDeep,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(spacing.spaceXs))
                    Text(
                        text = "Kembali ke Halaman Masuk",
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
fun LupaPasswordScreenPreview() {
    DeventraTheme {
        LupaPasswordScreen(
            uiState = ForgotPasswordUiState(),
            onEmailChange = {},
            onSubmitClick = {},
            onBackToLoginClick = {}
        )
    }
}
