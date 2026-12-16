package com.deventra.feature.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.SettingsGroupCard
import com.deventra.core.components.SettingsSwitchRow
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.NotificationPreferences

@Composable
fun PengaturanNotifikasiScreen(
    uiState: PengaturanNotifikasiUiState,
    onPrefsChanged: ((NotificationPreferences) -> NotificationPreferences) -> Unit,
    onSaveClick: () -> Unit,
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
                title = "Pengaturan Notifikasi",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(spacing.margin),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            DeventraGoldAccentSectionHeader(title = "Preferensi Notifikasi")

            SettingsGroupCard(title = "Notifikasi Kegiatan & Tiket") {
                SettingsSwitchRow(
                    icon = Icons.Rounded.EventAvailable,
                    title = "Acara Kampus Terbaru",
                    subtitle = "Info seminar, workshop, dan kompetisi baru di UII.",
                    checked = prefs.newEvents,
                    onCheckedChange = { checked ->
                        onPrefsChanged { it.copy(newEvents = checked) }
                    }
                )
                SettingsSwitchRow(
                    icon = Icons.Rounded.Schedule,
                    title = "Pengingat Jadwal Acara",
                    subtitle = "Pengingat otomatis H-1 dan 1 jam sebelum acara dimulai.",
                    checked = prefs.scheduleReminders,
                    onCheckedChange = { checked ->
                        onPrefsChanged { it.copy(scheduleReminders = checked) }
                    }
                )
                SettingsSwitchRow(
                    icon = Icons.Rounded.ConfirmationNumber,
                    title = "Status Pendaftaran & Tiket",
                    subtitle = "Konfirmasi tiket digital dan pembaruan status presensi.",
                    checked = prefs.registrationStatus,
                    onCheckedChange = { checked ->
                        onPrefsChanged { it.copy(registrationStatus = checked) }
                    }
                )
                SettingsSwitchRow(
                    icon = Icons.Rounded.WorkspacePremium,
                    title = "Penerbitan E-Sertifikat",
                    subtitle = "Pemberitahuan ketika sertifikat resmi siap diunduh.",
                    checked = prefs.certificateIssued,
                    onCheckedChange = { checked ->
                        onPrefsChanged { it.copy(certificateIssued = checked) }
                    }
                )
                SettingsSwitchRow(
                    icon = Icons.Rounded.Campaign,
                    title = "Pengumuman Resmi Kampus",
                    subtitle = "Berita dan imbauan dari Kemahasiswaan Universitas Islam Indonesia.",
                    checked = prefs.campusAnnouncements,
                    onCheckedChange = { checked ->
                        onPrefsChanged { it.copy(campusAnnouncements = checked) }
                    },
                    showDivider = false
                )
            }

            if (uiState.isSaved) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(DeventraShapes.Card)
                        .background(DeventraColors.SuccessContainer)
                        .border(1.dp, DeventraColors.Success, DeventraShapes.Card)
                        .padding(spacing.spaceMd),
                    horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = DeventraColors.Success,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Preferensi notifikasi berhasil disimpan.",
                        style = DeventraThemeTokens.typography.labelLg,
                        color = DeventraColors.Success
                    )
                }
            }

            DeventraPrimaryButton(
                text = "Simpan Pengaturan",
                onClick = onSaveClick
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun PengaturanNotifikasiPreview() {
    DeventraTheme {
        PengaturanNotifikasiScreen(
            uiState = PengaturanNotifikasiUiState(),
            onPrefsChanged = {},
            onSaveClick = {},
            onBackClick = {}
        )
    }
}
