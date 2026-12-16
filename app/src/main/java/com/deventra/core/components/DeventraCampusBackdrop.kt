package com.deventra.core.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.deventra.R
import com.deventra.core.designsystem.DeventraColors

/**
 * Latar header berupa foto Boulevard UII dengan lapisan Deep Navy agar teks putih tetap terbaca.
 * Dipakai header Login/Daftar/Lupa Kata Sandi dan top bar dashboard (Peserta, Panitia, Admin).
 *
 * @param scrimTop/scrimBottom kepekatan lapisan navy di atas dan bawah (0 = foto penuh, 1 = navy polos).
 * @param verticalBias titik fokus potongan foto (-1 atas, 0 tengah, 1 bawah).
 * @param textSideScrim tambahan navy di sisi kiri (tempat teks) yang memudar ke kanan.
 */
@Composable
fun DeventraCampusBackdrop(
    modifier: Modifier = Modifier,
    scrimTop: Float = 0.62f,
    scrimBottom: Float = 0.86f,
    verticalBias: Float = -0.15f,
    textSideScrim: Float = 0.35f
) {
    Box(modifier = modifier) {
        Image(
            painter = painterResource(id = R.drawable.bg_boulevard_uii),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = BiasAlignment(horizontalBias = 0f, verticalBias = verticalBias),
            modifier = Modifier.fillMaxSize()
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
