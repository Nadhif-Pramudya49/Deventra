package com.deventra.core.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.roundToInt
import com.deventra.R
import com.deventra.core.designsystem.DeventraColors

/**
 * Latar header berupa foto Boulevard UII dengan lapisan Deep Navy agar teks putih tetap terbaca.
 * Dipakai header Login/Daftar/Lupa Kata Sandi dan top bar dashboard (Peserta, Panitia, Admin).
 *
 * @param scrimTop/scrimBottom kepekatan lapisan navy di atas dan bawah (0 = foto penuh, 1 = navy polos).
 * @param verticalBias titik fokus potongan foto (-1 atas, 0 tengah, 1 bawah).
 * @param textSideScrim tambahan navy di sisi kiri (tempat teks) yang memudar ke kanan.
 * @param blurRadius pengaburan foto agar tulisan di foto (mis. papan gapura) tidak bersaing dengan teks
 *   di atasnya. Berlaku di Android 12+; versi lama tetap terbaca berkat lapisan navy.
 */
@Composable
fun DeventraCampusBackdrop(
    modifier: Modifier = Modifier,
    scrimTop: Float = 0.62f,
    scrimBottom: Float = 0.86f,
    verticalBias: Float = -0.15f,
    textSideScrim: Float = 0.35f,
    alignment: Alignment = BiasAlignment(horizontalBias = 0f, verticalBias = verticalBias),
    blurRadius: Dp = 0.dp
) {
    Box(modifier = modifier) {
        Image(
            painter = painterResource(id = R.drawable.bg_boulevard_uii),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = alignment,
            modifier = Modifier
                .fillMaxSize()
                .then(if (blurRadius > 0.dp) Modifier.blur(blurRadius) else Modifier)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            DeventraColors.NavyDeep.copy(alpha = scrimTop),
                            DeventraColors.NavyDark.copy(alpha = scrimBottom)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            DeventraColors.NavyDeep.copy(alpha = textSideScrim),
                            DeventraColors.NavyDeep.copy(alpha = 0f)
                        )
                    )
                )
        )
    }
}

/** Posisi vertikal papan gapura "UNIVERSITAS ISLAM INDONESIA" pada foto bg_boulevard_uii (0 = atas, 1 = bawah). */
const val UII_GATE_SIGN_FRACTION_Y = 0.437f

/**
 * Perataan foto yang menempatkan papan gapura UII tepat [targetFromBottomPx] piksel dari tepi bawah wadah,
 * misalnya di tengah baris konten top bar, sehingga tulisan Universitas Islam Indonesia selalu terlihat
 * berapa pun tinggi status bar perangkat. Hasilnya dibatasi agar foto tetap menutupi seluruh wadah.
 */
class UiiGateSignAlignment(private val targetFromBottomPx: Int) : Alignment {
    override fun align(size: IntSize, space: IntSize, layoutDirection: LayoutDirection): IntOffset {
        val x = (space.width - size.width) / 2
        val desiredY = (space.height - targetFromBottomPx) - (size.height * UII_GATE_SIGN_FRACTION_Y).roundToInt()
        val y = desiredY.coerceIn(minOf(0, space.height - size.height), 0)
        return IntOffset(x, y)
    }
}

