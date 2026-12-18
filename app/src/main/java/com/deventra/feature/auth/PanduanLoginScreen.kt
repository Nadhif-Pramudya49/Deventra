package com.deventra.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens

private data class GuideStepItem(
    val title: String,
    val description: String
)

private val guideSteps = listOf(
    GuideStepItem(
        title = "Masuk atau daftar akun UII",
        description = "Gunakan email kampus berdomain @students.uii.ac.id atau @uii.ac.id untuk masuk maupun mendaftar."
    ),
    GuideStepItem(
        title = "Cari dan daftar acara kampus",
        description = "Jelajahi seminar, workshop, dan kompetisi resmi UII lalu ketuk Daftar Sekarang untuk memperoleh tiket QR."
    ),
    GuideStepItem(
        title = "Hadiri dan lakukan presensi QR",
        description = "Tunjukkan kode QR tiket Anda kepada panitia di lokasi atau pindai QR registrasi acara untuk presensi."
    ),
    GuideStepItem(
        title = "Ajukan verifikasi panitia",
        description = "Ingin membuat dan mengelola acara organisasi? Ajukan verifikasi panitia melalui menu Profil setelah masuk."
    )
)

/**
 * Halaman terpisah Panduan Login agar layar Login tetap ringkas sekaligus memberi informasi lengkap
 * mengenai alur masuk, ketentuan akun UII, dan solusi kendala akses.
 */
@Composable
fun PanduanLoginScreen(
    onBackClick: () -> Unit,
    onGoToRegisterClick: () -> Unit,
    onGoToForgotPasswordClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    DeventraStatusBarIconEffect(
        lightIcons = true,
        lightNavigationIcons = false
    )

    AuthHeroBackdropLayout(
        titleLeading = "Panduan ",
        titleHighlight = "Login",
        subtitle = "Langkah masuk ke aplikasi, ketentuan akun UII, dan solusi jika mengalami kendala akses.",
        showBackButton = true,
        onBackClick = onBackClick,
        modifier = modifier
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            AuthFloatingCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFFEF3D6)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = AuthOutlineIcons.Lightbulb,
                                contentDescription = null,
                                tint = Color(0xFFD49A2A),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "Langkah Menggunakan Deventra",
                            style = DeventraThemeTokens.typography.h3,
                            color = DeventraColors.NavyDeep
                        )
                    }

                    guideSteps.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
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
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = item.title,
                                    style = DeventraThemeTokens.typography.labelLg.copy(fontWeight = FontWeight.Bold),
                                    color = AuthHeroTokens.TextPrimary
                                )
                                Text(
                                    text = item.description,
                                    style = DeventraThemeTokens.typography.bodyMd,
                                    color = AuthHeroTokens.TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            AuthFloatingCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = AuthOutlineIcons.ShieldCheck,
                            contentDescription = null,
                            tint = AuthHeroTokens.IconColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Ketentuan Akun Kampus UII",
                            style = DeventraThemeTokens.typography.h3,
                            color = DeventraColors.NavyDeep
                        )
                    }

                    GuideBulletRow(
                        label = "Format Email Resmi",
                        detail = "Mahasiswa menggunakan NIM@students.uii.ac.id sedangkan pengelola/staf memakai akun @uii.ac.id."
                    )
                    GuideBulletRow(
                        label = "Keamanan Kata Sandi",
                        detail = "Pendaftaran akun baru memerlukan kata sandi minimal 8 karakter. Saat masuk, minimal 6 karakter."
                    )
                    GuideBulletRow(
                        label = "Tombol Akun Demo",
                        detail = "Tiga tombol demo (Peserta, Panitia, Admin) tersedia di halaman Masuk untuk pengujian cepat seluruh peran."
                    )
                }
            }

            AuthFloatingCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = AuthOutlineIcons.Info,
                            contentDescription = null,
                            tint = AuthHeroTokens.IconColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Solusi Kendala Masuk",
                            style = DeventraThemeTokens.typography.h3,
                            color = DeventraColors.NavyDeep
                        )
                    }

                    GuideBulletRow(
                        label = "Lupa Kata Sandi",
                        detail = "Gunakan pemulihan akun untuk mengirim tautan reset ke email UII Anda."
                    )
                    GuideBulletRow(
                        label = "Mode Lokal vs Online",
                        detail = "Saat Supabase belum dikonfigurasi, data sesi tersimpan lokal di perangkat dan bisa dicoba kapan saja."
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onGoToForgotPasswordClick,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, AuthHeroTokens.OutlineButtonBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White,
                                contentColor = DeventraColors.NavyDeep
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(
                                imageVector = AuthOutlineIcons.LockKeyhole,
                                contentDescription = null,
                                tint = AuthHeroTokens.IconColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Reset Sandi",
                                style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        OutlinedButton(
                            onClick = onGoToRegisterClick,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, DeventraColors.NavyDeep),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = DeventraColors.NavyDeep,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(
                                imageVector = AuthOutlineIcons.UserRound,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Daftar Akun",
                                style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    AuthPillPrimaryButton(
                        text = "Kembali ke Halaman Masuk",
                        onClick = onBackClick,
                        trailingIcon = null
                    )
                }
            }
        }
    }
}

@Composable
private fun GuideBulletRow(
    label: String,
    detail: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
            color = AuthHeroTokens.TextPrimary
        )
        Text(
            text = detail,
            style = DeventraThemeTokens.typography.bodyMd,
            color = AuthHeroTokens.TextSecondary
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun PanduanLoginScreenPreview() {
    DeventraTheme {
        PanduanLoginScreen(
            onBackClick = {},
            onGoToRegisterClick = {},
            onGoToForgotPasswordClick = {}
        )
    }
}
