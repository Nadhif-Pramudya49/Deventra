package com.deventra

import androidx.compose.runtime.Composable
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.navigation.DeventraNavHost

/**
 * Root composable aplikasi Deventra.
 * Pada Tahap 1 menampilkan Design System, Beranda Peserta, dan navigasi dasar antartab.
 */
@Composable
fun DeventraApp() {
    DeventraTheme {
        DeventraNavHost()
    }
}
