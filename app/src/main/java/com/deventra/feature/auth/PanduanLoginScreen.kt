package com.deventra.feature.auth

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens

private const val SUPPORT_EMAIL = "deventra@uii.ac.id"

private data class LoginHelpTopic(
    val id: String,
    val question: String,
    val answer: String
)

/** Kendala masuk yang paling sering, diurutkan dari yang paling umum. */
private val loginHelpTopics = listOf(
    LoginHelpTopic(
        id = "email",
        question = "Email saya ditolak saat masuk atau daftar",
        answer = "Gunakan email kampus resmi. Mahasiswa: NIM@students.uii.ac.id (contoh 21523001@students.uii.ac.id). " +
            "Dosen dan staf: nama@uii.ac.id. Email pribadi seperti Gmail tidak dapat dipakai."
    ),
    LoginHelpTopic(
        id = "password",
        question = "Kata sandi tidak diterima",
        answer = "Saat masuk, kata sandi minimal 6 karakter; akun baru memerlukan minimal 8 karakter. Periksa huruf " +
            "besar-kecil dan ketuk ikon mata untuk melihat sandi. Jika lupa, gunakan Lupa Kata Sandi."
    ),
    LoginHelpTopic(
        id = "inactive",
        question = "Akun saya tidak bisa dipakai atau dinonaktifkan",
        answer = "Akun dapat dinonaktifkan oleh Administrator Deventra. Hubungi tim bantuan melalui email di bawah " +
            "dengan menyertakan NIM dan email kampus Anda."
    ),
    LoginHelpTopic(
        id = "organizer",
        question = "Bagaimana cara menjadi panitia acara?",
        answer = "Masuk sebagai peserta, buka Profil, lalu pilih Ajukan Verifikasi Panitia. Setelah disetujui " +
            "Administrator, Anda dapat beralih ke Mode Panitia untuk membuat dan mengelola acara."
    ),
    LoginHelpTopic(
        id = "offline",
        question = "Aplikasi tidak tersambung ke server",
        answer = "Periksa koneksi internet Anda. Selama server belum tersedia, aplikasi tetap dapat dicoba dalam mode " +
            "lokal: data hanya tersimpan di perangkat ini."
    )
)

private data class JourneyStep(val icon: ImageVector, val label: String)

private val journeySteps = listOf(
    JourneyStep(Icons.AutoMirrored.Rounded.Login, "Masuk"),
    JourneyStep(Icons.Rounded.EventAvailable, "Daftar acara"),
    JourneyStep(Icons.Rounded.QrCodeScanner, "Presensi QR"),
    JourneyStep(Icons.Rounded.WorkspacePremium, "Sertifikat")
)

/**
 * Pusat bantuan masuk dengan pola task-first seperti aplikasi pada umumnya: aksi cepat untuk kendala paling
 * umum di atas, daftar kendala yang bisa dibuka-tutup (hanya judul yang tampil), alur singkat penggunaan
 * dalam satu baris, dan kontak bantuan di bagian akhir.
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

    var expandedTopicId by rememberSaveable { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    AuthHeroBackdropLayout(
        titleLeading = "Bantuan ",
        titleHighlight = "Masuk",
        subtitle = "Pilih kendala Anda untuk solusi tercepat.",
        showBackButton = true,
        onBackClick = onBackClick,
        modifier = modifier
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // 1. Aksi cepat
            AuthFloatingCard(contentPadding = PaddingValues(16.dp)) {
                HelpSectionLabel("Aksi cepat")
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickActionTile(
                            icon = AuthOutlineIcons.LockKeyhole,
                            title = "Lupa kata sandi",
                            caption = "Atur ulang lewat email",
                            onClick = onGoToForgotPasswordClick,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            icon = AuthOutlineIcons.UserRound,
                            title = "Buat akun",
                            caption = "Daftar dengan email UII",
                            onClick = onGoToRegisterClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickActionTile(
                            icon = AuthOutlineIcons.Mail,
                            title = "Format email",
                            caption = "NIM@students.uii.ac.id",
                            onClick = { expandedTopicId = "email" },
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            icon = AuthOutlineIcons.Users,
                            title = "Coba akun demo",
                            caption = "Peserta, Panitia, Admin",
                            onClick = onBackClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 2. Kendala yang sering terjadi
            AuthFloatingCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)) {
                HelpSectionLabel("Kendala yang sering terjadi")
                Spacer(modifier = Modifier.height(4.dp))
                loginHelpTopics.forEachIndexed { index, topic ->
                    HelpTopicRow(
                        topic = topic,
                        expanded = expandedTopicId == topic.id,
                        onToggle = {
                            expandedTopicId = if (expandedTopicId == topic.id) null else topic.id
                        }
                    )
                    if (index < loginHelpTopics.lastIndex) {
                        HorizontalDivider(color = AuthHeroTokens.CardBorderColor)
                    }
                }
            }

            // 3. Alur singkat
            AuthFloatingCard(contentPadding = PaddingValues(16.dp)) {
                HelpSectionLabel("Alur singkat Deventra")
                Spacer(modifier = Modifier.height(12.dp))
                JourneyRow()
            }

            // 4. Kontak bantuan
            SupportContactCard(
                onEmailClick = {
                    val intent = Intent(Intent.ACTION_SENDTO, "mailto:$SUPPORT_EMAIL".toUri()).apply {
                        putExtra(Intent.EXTRA_SUBJECT, "Bantuan Masuk Deventra")
                    }
                    try {
                        context.startActivity(intent)
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(context, "Kirim email ke $SUPPORT_EMAIL", Toast.LENGTH_LONG).show()
                    }
                }
            )
        }
    }
}

@Composable
private fun HelpSectionLabel(text: String) {
    Text(
        text = text,
        style = DeventraThemeTokens.typography.labelLg.copy(fontWeight = FontWeight.Bold),
        color = DeventraColors.NavyDeep
    )
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    title: String,
    caption: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .heightIn(min = 104.dp)
            .clip(shape)
            .background(AuthHeroTokens.InputContainerColor)
            .border(1.dp, AuthHeroTokens.CardBorderColor, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(DeventraColors.NavyDeep),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DeventraColors.GoldMuted,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = title,
                style = DeventraThemeTokens.typography.labelLg.copy(fontWeight = FontWeight.Bold),
                color = AuthHeroTokens.TextPrimary,
                maxLines = 1
            )
            Text(
                text = caption,
                style = DeventraThemeTokens.typography.caption,
                color = AuthHeroTokens.TextSecondary,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun HelpTopicRow(
    topic: LoginHelpTopic,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val chevronRotation by animateFloatAsState(targetValue = if (expanded) 180f else 0f, label = "chevron")
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clickable(role = Role.Button, onClickLabel = if (expanded) "Tutup" else "Buka", onClick = onToggle)
                .semantics { stateDescription = if (expanded) "Terbuka" else "Tertutup" }
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = topic.question,
                style = DeventraThemeTokens.typography.bodyMd.copy(fontWeight = FontWeight.SemiBold),
                color = AuthHeroTokens.TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = AuthOutlineIcons.ChevronDown,
                contentDescription = null,
                tint = AuthHeroTokens.IconColor,
                modifier = Modifier
                    .size(18.dp)
                    .rotate(chevronRotation)
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Text(
                text = topic.answer,
                style = DeventraThemeTokens.typography.bodyMd,
                color = AuthHeroTokens.TextSecondary,
                modifier = Modifier.padding(bottom = 12.dp, end = 28.dp)
            )
        }
    }
}

@Composable
private fun JourneyRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        journeySteps.forEachIndexed { index, step ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Garis penghubung di kiri dan kanan ikon (kecuali ujung).
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(if (index == 0) Color.Transparent else DeventraColors.GoldMuted.copy(alpha = 0.5f))
                    )
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(DeventraColors.NavyDeep),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = step.icon,
                            contentDescription = null,
                            tint = DeventraColors.GoldMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(
                                if (index == journeySteps.lastIndex) Color.Transparent else DeventraColors.GoldMuted.copy(alpha = 0.5f)
                            )
                    )
                }
                Text(
                    text = step.label,
                    style = DeventraThemeTokens.typography.caption.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
                    color = AuthHeroTokens.TextPrimary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun SupportContactCard(onEmailClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(DeventraColors.NavyDeep)
            .clickable(role = Role.Button, onClickLabel = "Kirim email bantuan", onClick = onEmailClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(DeventraColors.GoldMuted.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = AuthOutlineIcons.Mail,
                contentDescription = null,
                tint = DeventraColors.GoldMuted,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Masih butuh bantuan?",
                style = DeventraThemeTokens.typography.labelLg.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = "$SUPPORT_EMAIL • Senin–Jumat 08.00–16.00",
                style = DeventraThemeTokens.typography.caption,
                color = Color.White.copy(alpha = 0.78f)
            )
        }
        Icon(
            imageVector = AuthOutlineIcons.ChevronRight,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp)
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
