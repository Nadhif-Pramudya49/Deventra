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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.DeventraTextField
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens

/**
 * Layar Lupa Kata Sandi selaras visual Institutional Premium Navy & Gold terbaru.
 */
@Composable
fun LupaPasswordScreen(
    uiState: ForgotPasswordUiState,
    onEmailChange: (String) -> Unit,
    onSubmitClick: () -> Unit,
    onBackToLoginClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    DeventraStatusBarIconEffect(
        lightIcons = true,
        lightNavigationIcons = false
    )

    AuthHeroBackdropLayout(
        titleLeading = "Lupa ",
        titleHighlight = "Kata Sandi",
        subtitle = "Masukkan alamat email UII terdaftar untuk menerima tautan pengaturan ulang kata sandi.",
        showBackButton = true,
        onBackClick = onBackToLoginClick,
        modifier = modifier
    ) {
        AuthFloatingCard {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DeventraColors.GoldCream),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AuthOutlineIcons.LockKeyhole,
                            contentDescription = null,
                            tint = AuthHeroTokens.IconColor,
                            modifier = Modifier.size(21.dp)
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
                            color = AuthHeroTokens.TextSecondary
                        )
                    }
                }

                DeventraTextField(
                    value = uiState.email,
                    onValueChange = onEmailChange,
                    label = "Email UII",
                    placeholder = "nama@students.uii.ac.id",
                    helperText = "Gunakan domain resmi @students.uii.ac.id atau @uii.ac.id",
                    leadingIcon = AuthOutlineIcons.Mail,
                    leadingIconTint = AuthHeroTokens.IconColor,
                    leadingIconSize = 22.dp,
                    containerColor = AuthHeroTokens.InputContainerColor,
                    unfocusedBorderColor = AuthHeroTokens.InputBorderColor,
                    errorMessage = uiState.emailError,
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Done,
                    onImeAction = onSubmitClick
                )

                AuthPillPrimaryButton(
                    text = "Kirim Tautan Pemulihan",
                    onClick = onSubmitClick
                )

                if (!uiState.submittedEmail.isNullOrBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(DeventraShapes.Control)
                            .background(DeventraColors.PrimaryFixed)
                            .border(
                                width = 1.dp,
                                color = DeventraColors.NavyDeep.copy(alpha = 0.25f),
                                shape = DeventraShapes.Control
                            )
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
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

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(DeventraShapes.Small)
                        .clickable(onClick = onBackToLoginClick)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = AuthOutlineIcons.ArrowLeft,
                        contentDescription = null,
                        tint = DeventraColors.NavyDeep,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Kembali ke Halaman Masuk",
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
