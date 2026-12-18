package com.deventra.feature.auth

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Set ikon Lucide Outline (stroke 2dp, rounded cap/join, tanpa isian solid)
 * khusus untuk layar autentikasi agar seragam antara Login, Register, Lupa Kata Sandi,
 * dan Panduan Login.
 */
internal object AuthOutlineIcons {

    private fun lucideIcon(
        name: String,
        vararg svgPaths: String
    ): ImageVector {
        val builder = ImageVector.Builder(
            name = "AuthOutline.$name",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        )
        svgPaths.forEach { d ->
            builder.addPath(
                pathData = addPathNodes(d),
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            )
        }
        return builder.build()
    }

    /** Nama Lengkap & role Peserta (`user-round`). */
    val UserRound: ImageVector by lazy {
        lucideIcon(
            "UserRound",
            "M 12 8 m -5 0 a 5 5 0 1 0 10 0 a 5 5 0 1 0 -10 0",
            "M 20 21 a 8 8 0 0 0 -16 0"
        )
    }

    /** NIM (`contact-round`). */
    val ContactRound: ImageVector by lazy {
        lucideIcon(
            "ContactRound",
            "M 16 2 v 2",
            "M 8 2 v 2",
            "M 5 4 h 14 a 2 2 0 0 1 2 2 v 14 a 2 2 0 0 1 -2 2 H 5 a 2 2 0 0 1 -2 -2 V 6 a 2 2 0 0 1 2 -2 Z",
            "M 12 12 m -3 0 a 3 3 0 1 0 6 0 a 3 3 0 1 0 -6 0",
            "M 17 22 c 0 -2.76 -2.24 -5 -5 -5 s -5 2.24 -5 5"
        )
    }

    /** Fakultas (`landmark`). */
    val Landmark: ImageVector by lazy {
        lucideIcon(
            "Landmark",
            "M 3 22 h 18",
            "M 6 18 v -7",
            "M 10 18 v -7",
            "M 14 18 v -7",
            "M 18 18 v -7",
            "M 12 2 l 8 5 H 4 Z"
        )
    }

    /** Program Studi (`graduation-cap`). */
    val GraduationCap: ImageVector by lazy {
        lucideIcon(
            "GraduationCap",
            "M 21.42 10.922 a 1 1 0 0 0 -0.019 -1.838 L 12.83 5.18 a 2 2 0 0 0 -1.66 0 L 2.6 9.08 a 1 1 0 0 0 0 1.832 l 8.57 3.908 a 2 2 0 0 0 1.66 0 Z",
            "M 22 10 v 6",
            "M 6 12.5 V 16 a 6 3 0 0 0 12 0 v -3.5"
        )
    }

    /** Nomor HP (`phone`). */
    val Phone: ImageVector by lazy {
        lucideIcon(
            "Phone",
            "M 22 16.92 v 3 a 2 2 0 0 1 -2.18 2 a 19.79 19.79 0 0 1 -8.63 -3.07 a 19.5 19.5 0 0 1 -6 -6 a 19.79 19.79 0 0 1 -3.07 -8.67 A 2 2 0 0 1 4.11 2 h 3 a 2 2 0 0 1 2 1.72 c 0.127 0.96 0.361 1.903 0.7 2.81 a 2 2 0 0 1 -0.45 2.11 L 8.09 9.91 a 16 16 0 0 0 6 6 l 1.27 -1.27 a 2 2 0 0 1 2.11 -0.45 c 0.907 0.339 1.85 0.573 2.81 0.7 A 2 2 0 0 1 22 16.92 Z"
        )
    }

    /** Email UII (`mail`). */
    val Mail: ImageVector by lazy {
        lucideIcon(
            "Mail",
            "M 4 4 h 16 a 2 2 0 0 1 2 2 v 12 a 2 2 0 0 1 -2 2 H 4 a 2 2 0 0 1 -2 -2 V 6 a 2 2 0 0 1 2 -2 Z",
            "m 22 7 l -8.991 5.727 a 2 2 0 0 1 -2.009 0 L 2 7"
        )
    }

    /** Kata Sandi & Konfirmasi Kata Sandi (`lock-keyhole`). */
    val LockKeyhole: ImageVector by lazy {
        lucideIcon(
            "LockKeyhole",
            "M 12 16 m -1 0 a 1 1 0 1 0 2 0 a 1 1 0 1 0 -2 0",
            "M 5 10 h 14 a 2 2 0 0 1 2 2 v 8 a 2 2 0 0 1 -2 2 H 5 a 2 2 0 0 1 -2 -2 v -8 a 2 2 0 0 1 2 -2 Z",
            "M 7 10 V 7 a 5 5 0 0 1 10 0 v 3"
        )
    }

    /** Dropdown (`chevron-down`). */
    val ChevronDown: ImageVector by lazy {
        lucideIcon(
            "ChevronDown",
            "m 6 9 l 6 6 l 6 -6"
        )
    }

    /** Aksi kanan kartu panduan (`chevron-right`). */
    val ChevronRight: ImageVector by lazy {
        lucideIcon(
            "ChevronRight",
            "m 9 18 l 6 -6 l -6 -6"
        )
    }

    /** Tampilkan Password (`eye`). */
    val Eye: ImageVector by lazy {
        lucideIcon(
            "Eye",
            "M 2.062 12.348 a 1 1 0 0 1 0 -0.696 a 10.75 10.75 0 0 1 19.876 0 a 1 1 0 0 1 0 0.696 a 10.75 10.75 0 0 1 -19.876 0 Z",
            "M 12 12 m -3 0 a 3 3 0 1 0 6 0 a 3 3 0 1 0 -6 0"
        )
    }

    /** Sembunyikan Password (`eye-off`). */
    val EyeOff: ImageVector by lazy {
        lucideIcon(
            "EyeOff",
            "M 10.733 5.076 a 10.744 10.744 0 0 1 11.205 6.575 a 1 1 0 0 1 0 0.696 a 10.747 10.747 0 0 1 -1.444 2.49",
            "M 14.084 14.158 a 3 3 0 0 1 -4.242 -4.242",
            "M 17.479 17.499 a 10.75 10.75 0 0 1 -15.417 -5.151 a 1 1 0 0 1 0 -0.696 a 10.75 10.75 0 0 1 4.446 -5.143",
            "m 2 2 l 20 20"
        )
    }

    /** Panah tombol utama (`arrow-right`). */
    val ArrowRight: ImageVector by lazy {
        lucideIcon(
            "ArrowRight",
            "M 5 12 h 14",
            "m 12 5 l 7 7 l -7 7"
        )
    }

    /** Panah kembali (`arrow-left`). */
    val ArrowLeft: ImageVector by lazy {
        lucideIcon(
            "ArrowLeft",
            "m 12 19 l -7 -7 l 7 -7",
            "M 19 12 H 5"
        )
    }

    /** Label "Pilih akun demo" (`users`). */
    val Users: ImageVector by lazy {
        lucideIcon(
            "Users",
            "M 16 21 v -2 a 4 4 0 0 0 -4 -4 H 6 a 4 4 0 0 0 -4 4 v 2",
            "M 9 7 m -4 0 a 4 4 0 1 0 8 0 a 4 4 0 1 0 -8 0",
            "M 22 21 v -2 a 4 4 0 0 0 -3 -3.87",
            "M 16 3.13 a 4 4 0 0 1 0 7.75"
        )
    }

    /** Role Panitia (`shield-check`). */
    val ShieldCheck: ImageVector by lazy {
        lucideIcon(
            "ShieldCheck",
            "M 20 13 c 0 5 -3.5 7.5 -7.66 8.95 a 1 1 0 0 1 -0.67 0 C 7.5 20.5 4 18 4 13 V 6 a 1 1 0 0 1 1 -1 c 2 0 4.5 -1.2 6.24 -2.72 a 1.17 1.17 0 0 1 1.52 0 C 14.51 3.81 17 5 19 5 a 1 1 0 0 1 1 1 Z",
            "m 9 12 l 2 2 l 4 -4"
        )
    }

    /** Role Admin (`settings`). */
    val Settings: ImageVector by lazy {
        lucideIcon(
            "Settings",
            "M 12.22 2 h -0.44 a 2 2 0 0 0 -2 2 v 0.18 a 2 2 0 0 1 -1 1.73 l -0.43 0.25 a 2 2 0 0 1 -2 0 l -0.15 -0.08 a 2 2 0 0 0 -2.73 0.73 l -0.22 0.38 a 2 2 0 0 0 0.73 2.73 l 0.15 0.1 a 2 2 0 0 1 1 1.72 v 0.51 a 2 2 0 0 1 -1 1.74 l -0.15 0.09 a 2 2 0 0 0 -0.73 2.73 l 0.22 0.38 a 2 2 0 0 0 2.73 0.73 l 0.15 -0.08 a 2 2 0 0 1 2 0 l 0.43 0.25 a 2 2 0 0 1 1 1.73 V 20 a 2 2 0 0 0 2 2 h 0.44 a 2 2 0 0 0 2 -2 v -0.18 a 2 2 0 0 1 1 -1.73 l 0.43 -0.25 a 2 2 0 0 1 2 0 l 0.15 0.08 a 2 2 0 0 0 2.73 -0.73 l 0.22 -0.39 a 2 2 0 0 0 -0.73 -2.73 l -0.15 -0.08 a 2 2 0 0 1 -1 -1.74 v -0.5 a 2 2 0 0 1 1 -1.74 l 0.15 -0.09 a 2 2 0 0 0 0.73 -2.73 l -0.22 -0.38 a 2 2 0 0 0 -2.73 -0.73 l -0.15 0.08 a 2 2 0 0 1 -2 0 l -0.43 -0.25 a 2 2 0 0 1 -1 -1.73 V 4 a 2 2 0 0 0 -2 -2 Z",
            "M 12 12 m -3 0 a 3 3 0 1 0 6 0 a 3 3 0 1 0 -6 0"
        )
    }

    /** Status Supabase (`cloud`). */
    val Cloud: ImageVector by lazy {
        lucideIcon(
            "Cloud",
            "M 17.5 19 H 9 a 7 7 0 1 1 6.71 -9 h 1.79 a 4.5 4.5 0 1 1 0 9 Z"
        )
    }

    /** Info status banner (`info`). */
    val Info: ImageVector by lazy {
        lucideIcon(
            "Info",
            "M 12 12 m -10 0 a 10 10 0 1 0 20 0 a 10 10 0 1 0 -20 0",
            "M 12 16 v -4",
            "M 12 8 h 0.01"
        )
    }

    /** Panduan Login (`lightbulb`). */
    val Lightbulb: ImageVector by lazy {
        lucideIcon(
            "Lightbulb",
            "M 15 14 c 0.2 -1 0.7 -1.7 1.5 -2.5 c 1 -0.9 1.5 -2.2 1.5 -3.5 A 6 6 0 0 0 6 8 c 0 1 0.2 2.2 1.5 3.5 c 0.7 0.7 1.3 1.5 1.5 2.5",
            "M 9 18 h 6",
            "M 10 22 h 4"
        )
    }

    /** Warning / galat form (`alert-circle`). */
    val AlertCircle: ImageVector by lazy {
        lucideIcon(
            "AlertCircle",
            "M 12 12 m -10 0 a 10 10 0 1 0 20 0 a 10 10 0 1 0 -20 0",
            "M 12 8 v 4",
            "M 12 16 h 0.01"
        )
    }
}

/**
 * Ikon G empat warna resmi untuk tombol "Masuk dengan Google (UII)".
 */
@Composable
internal fun GoogleBrandIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.21f
        val inset = strokeWidth / 2f
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        val topLeft = Offset(inset, inset)

        // Kuning (kiri)
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 148f,
            sweepAngle = 64f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Merah (atas)
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 210f,
            sweepAngle = 112f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Hijau (bawah)
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 36f,
            sweepAngle = 114f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Biru (kanan bawah + palang tengah)
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -5f,
            sweepAngle = 44f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )

        val centerY = size.height / 2f
        val barTop = centerY - strokeWidth / 2f
        val barBottom = centerY + strokeWidth / 2f
        val barPath = Path().apply {
            moveTo(size.width * 0.51f, barTop)
            lineTo(size.width - inset * 0.25f, barTop)
            lineTo(size.width - inset * 0.25f, barBottom)
            lineTo(size.width * 0.51f, barBottom)
            close()
        }
        drawPath(barPath, color = Color(0xFF4285F4))
    }
}
