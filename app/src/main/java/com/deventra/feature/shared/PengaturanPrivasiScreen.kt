package com.deventra.feature.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Recommend
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.DeventraTextField
import com.deventra.core.components.SettingsGroupCard
import com.deventra.core.components.SettingsSwitchRow
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.PrivacyPreferences

@Composable
fun PengaturanPrivasiScreen(
    uiState: PengaturanPrivasiUiState,
    onPrivacyPrefsChanged: ((PrivacyPreferences) -> PrivacyPreferences) -> Unit,
    onOldPasswordChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onSubmitChangePassword: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    val prefs = uiState.prefs

    DeventraStatusBarIconEffect(
        lightIcons = true,
        lightNavigationIcons = false
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraNavyTopBar(
                title = "Pengaturan Privasi",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(spacing.margin),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            DeventraGoldAccentSectionHeader(title = "Privasi & Keamanan")

            SettingsGroupCard(title = "Kontrol Data & Visibilitas") {
                SettingsSwitchRow(
                    icon = Icons.Rounded.Visibility,
                    title = "Tampilkan Nama di Daftar Peserta",
                    subtitle = "Panitia acara dapat melihat nama dan NIM Anda saat presensi.",
                    checked = prefs.showInAttendeeList,
                    onCheckedChange = { checked ->
                        onPrivacyPrefsChanged { it.copy(showInAttendeeList = checked) }
                    }
                )
                SettingsSwitchRow(
                    icon = Icons.Rounded.History,
                    title = "Riwayat Keikutsertaan untuk Panitia",
                    subtitle = "Izinkan penyelenggara melihat rekam keikutsertaan acara terkait.",
                    checked = prefs.shareHistoryWithOrganizers,
                    onCheckedChange = { checked ->
                        onPrivacyPrefsChanged { it.copy(shareHistoryWithOrganizers = checked) }
                    }
                )
                SettingsSwitchRow(
                    icon = Icons.Rounded.Recommend,
                    title = "Rekomendasi Acara Personal",
                    subtitle = "Sesuaikan saran kegiatan kampus berdasarkan minat fakultas Anda.",
                    checked = prefs.personalizedRecommendations,
                    onCheckedChange = { checked ->
                        onPrivacyPrefsChanged { it.copy(personalizedRecommendations = checked) }
                    },
                    showDivider = false
                )
            }

            SettingsGroupCard(title = "Keamanan Kata Sandi") {
                Column(
                    modifier = Modifier.padding(spacing.spaceMd),
                    verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
                ) {
                    DeventraTextField(
                        value = uiState.oldPassword,
                        onValueChange = onOldPasswordChange,
                        label = "Kata Sandi Saat Ini",
                        placeholder = "Masukkan kata sandi saat ini",
                        leadingIcon = Icons.Rounded.Lock,
                        isPassword = true,
                        errorMessage = uiState.oldPasswordError,
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    )
                    DeventraTextField(
                        value = uiState.newPassword,
                        onValueChange = onNewPasswordChange,
                        label = "Kata Sandi Baru",
                        placeholder = "Minimal 8 karakter",
                        leadingIcon = Icons.Rounded.Lock,
                        isPassword = true,
                        errorMessage = uiState.newPasswordError,
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    )
                    DeventraTextField(
                        value = uiState.confirmPassword,
                        onValueChange = onConfirmPasswordChange,
                        label = "Konfirmasi Kata Sandi Baru",
                        placeholder = "Ulangi kata sandi baru",
                        leadingIcon = Icons.Rounded.Lock,
                        isPassword = true,
                        errorMessage = uiState.confirmPasswordError,
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                        onImeAction = onSubmitChangePassword
                    )

                    if (uiState.isPasswordSuccess && !uiState.passwordMessage.isNullOrBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(DeventraShapes.Control)
                                .background(DeventraColors.SuccessContainer)
                                .border(1.dp, DeventraColors.Success, DeventraShapes.Control)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = DeventraColors.Success,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = uiState.passwordMessage,
                                style = DeventraThemeTokens.typography.caption,
                                color = DeventraColors.Success
                            )
                        }
                    }

                    DeventraPrimaryButton(
                        text = "Perbarui Kata Sandi",
                        onClick = onSubmitChangePassword
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun PengaturanPrivasiPreview() {
    DeventraTheme {
        PengaturanPrivasiScreen(
            uiState = PengaturanPrivasiUiState(),
            onPrivacyPrefsChanged = {},
            onOldPasswordChange = {},
            onNewPasswordChange = {},
            onConfirmPasswordChange = {},
            onSubmitChangePassword = {},
            onBackClick = {}
        )
    }
}
