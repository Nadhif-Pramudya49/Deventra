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
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.MarkEmailRead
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
 * Layar Lupa Kata Sandi sesuai docs/stitch-reference/lupa_password/.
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeventraColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.margin),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Back Navigation
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                IconButton(
                    onClick = onBackToLoginClick,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Kembali",
                        tint = DeventraColors.OnSurface
                    )
                }

                Row(
                    modifier = Modifier.align(Alignment.Center),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.School,
                        contentDescription = null,
                        tint = DeventraColors.Primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Deventra",
                        style = DeventraThemeTokens.typography.labelLg,
                        color = DeventraColors.Primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.spaceMd))

            // Institutional Header
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(DeventraShapes.Card)
                    .background(DeventraColors.PrimaryFixed)
                    .border(
                        width = DeventraThemeTokens.dimensions.borderWidth,
                        color = DeventraColors.OutlineVariant,
                        shape = DeventraShapes.Card
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.LockReset,
                    contentDescription = null,
                    tint = DeventraColors.Primary
                )
            }

            Spacer(modifier = Modifier.height(spacing.spaceMd))

            Text(
                text = "Lupa Kata Sandi",
                style = DeventraThemeTokens.typography.h1,
                color = DeventraColors.OnSurface
            )
            Spacer(modifier = Modifier.height(spacing.spaceSm))
            Text(
                text = "Masukkan alamat email UII Anda yang terdaftar. Kami akan mengirimkan tautan untuk mengatur ulang kata sandi Anda.",
                style = DeventraThemeTokens.typography.bodyMd,
                color = DeventraColors.OnSurfaceVariant
            )

            Spacer(modifier = Modifier.height(spacing.spaceLg))

            // Recovery Form Card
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
                verticalArrangement = Arrangement.spacedBy(spacing.spaceLg)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.spaceXs)) {
                    DeventraTextField(
                        value = uiState.email,
                        onValueChange = onEmailChange,
                        label = "Email UII",
                        placeholder = "nama@students.uii.ac.id",
                        leadingIcon = Icons.Outlined.Mail,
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
                        .clip(DeventraShapes.Card)
                        .background(DeventraColors.PrimaryFixed)
                        .border(
                            width = DeventraThemeTokens.dimensions.borderWidth,
                            color = DeventraColors.OutlineVariant,
                            shape = DeventraShapes.Card
                        )
                        .padding(spacing.spaceMd),
                    horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MarkEmailRead,
                        contentDescription = null,
                        tint = DeventraColors.Primary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Tautan Pemulihan Terkirim",
                            style = DeventraThemeTokens.typography.labelLg,
                            color = DeventraColors.OnPrimaryFixed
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
                .padding(vertical = spacing.spaceXl),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .clip(DeventraShapes.Medium)
                    .clickable(onClick = onBackToLoginClick)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = null,
                    tint = DeventraColors.DeepNavy,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(spacing.spaceXs))
                Text(
                    text = "Kembali ke Halaman Masuk",
                    style = DeventraThemeTokens.typography.labelLg,
                    color = DeventraColors.DeepNavy
                )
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
