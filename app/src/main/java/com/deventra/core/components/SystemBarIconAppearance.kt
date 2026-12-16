package com.deventra.core.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Tumpukan permintaan warna ikon system bar. Permintaan layar yang paling akhir masuk yang berlaku.
 *
 * Navigation Compose menyusun layar baru lebih dulu lalu membuang layar lama setelah transisi selesai,
 * sehingga pola "pulihkan nilai sebelumnya saat dibuang" akan menimpa pilihan layar baru.
 * Dengan tumpukan, layar lama yang dibuang hanya menarik permintaannya sendiri.
 */
internal class SystemBarIconStack {
    private val requests = ArrayList<Pair<Any, Boolean>>()

    /** Mendaftarkan permintaan [token]; mengembalikan nilai lightIcons yang kini berlaku. */
    fun push(token: Any, lightIcons: Boolean): Boolean {
        requests.removeAll { it.first === token }
        requests += token to lightIcons
        return lightIcons
    }

    /** Menarik permintaan [token]; mengembalikan nilai yang berlaku (default ikon gelap bila kosong). */
    fun remove(token: Any): Boolean {
        requests.removeAll { it.first === token }
        return requests.lastOrNull()?.second ?: false
    }
}

internal object SystemBarIconStacks {
    val status = SystemBarIconStack()
    val navigation = SystemBarIconStack()
}

/**
 * Menerapkan warna ikon status bar dan/atau navigation bar selama composable ini tampil.
 * Parameter bernilai null berarti bar tersebut tidak diatur oleh pemanggil.
 */
@Composable
internal fun SystemBarIconEffect(lightStatusIcons: Boolean?, lightNavigationIcons: Boolean?) {
    if (LocalInspectionMode.current) return
    val view = LocalView.current
    DisposableEffect(view, lightStatusIcons, lightNavigationIcons) {
        val window = view.context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val token = Any()
        if (lightStatusIcons != null) {
            val light = SystemBarIconStacks.status.push(token, lightStatusIcons)
            controller?.isAppearanceLightStatusBars = !light
        }
        if (lightNavigationIcons != null) {
            val light = SystemBarIconStacks.navigation.push(token, lightNavigationIcons)
            controller?.isAppearanceLightNavigationBars = !light
        }
        onDispose {
            if (lightStatusIcons != null) {
                controller?.isAppearanceLightStatusBars = !SystemBarIconStacks.status.remove(token)
            }
            if (lightNavigationIcons != null) {
                controller?.isAppearanceLightNavigationBars = !SystemBarIconStacks.navigation.remove(token)
            }
        }
    }
}
