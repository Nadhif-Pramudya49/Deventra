package com.deventra.core.components

import android.os.Build
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

/**
 * Penghubung antara konten layar dan bilah navigasi kaca: konten yang ditandai
 * [deventraGlassSource] akan terlihat buram di balik bilah yang menerima state yang sama.
 */
@Stable
class DeventraGlassState internal constructor(internal val haze: HazeState?)

/** Blur latar (RenderEffect) hanya tersedia mulai Android 12; versi lebih lama memakai kaca pekat. */
internal val isGlassBlurSupported: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

@Composable
fun rememberDeventraGlassState(): DeventraGlassState {
    if (LocalTabBarHosted.current) {
        return androidx.compose.runtime.remember { DeventraGlassState(haze = null) }
    }
    // Haze 2.x: aktif/tidaknya blur diatur di gaya bilah (blurEnabled), bukan di state.
    val haze = rememberHazeState()
    return androidx.compose.runtime.remember(haze) { DeventraGlassState(haze) }
}

/** Tandai konten yang bergulir di balik bilah kaca. */
fun Modifier.deventraGlassSource(state: DeventraGlassState): Modifier =
    state.haze?.let { hazeSource(it) } ?: this

/**
 * Kepekatan warna navy di atas kaca. Dipilih agar label putih tetap berkontras ≥ 4,5:1 walau
 * konten di belakangnya putih; tanpa blur, kaca dibuat lebih pekat supaya konten tidak mengganggu.
 */
internal fun glassTintAlpha(blurSupported: Boolean): Float = if (blurSupported) 0.72f else 0.94f

/** Padding Scaffold tanpa sisi bawah, agar daftar bisa bergulir sampai di balik bilah kaca. */
fun PaddingValues.withoutBottom(layoutDirection: LayoutDirection): PaddingValues = PaddingValues(
    start = calculateStartPadding(layoutDirection),
    top = calculateTopPadding(),
    end = calculateEndPadding(layoutDirection),
    bottom = 0.dp
)

/** Tambahkan ruang bawah (tinggi bilah kaca) agar item terakhir tidak tertutup. */
fun PaddingValues.plusBottom(extra: Dp, layoutDirection: LayoutDirection): PaddingValues = PaddingValues(
    start = calculateStartPadding(layoutDirection),
    top = calculateTopPadding(),
    end = calculateEndPadding(layoutDirection),
    bottom = calculateBottomPadding() + extra
)

@Composable
fun PaddingValues.withoutBottom(): PaddingValues = withoutBottom(LocalLayoutDirection.current)

@Composable
fun PaddingValues.plusBottom(extra: Dp): PaddingValues = plusBottom(extra, LocalLayoutDirection.current)
