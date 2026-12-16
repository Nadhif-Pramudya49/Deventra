package com.deventra

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.deventra.data.remote.DeventraBackend
import com.deventra.data.remote.supabase.SupabaseSetup

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SupabaseSetup.install(applicationContext)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT
            ),
            // Transparan agar latar layar (mis. bilah navigasi navy) tampil sampai tepi bawah.
            // darkScrim hanya dipakai di API 24-25 yang belum mendukung ikon navigasi gelap.
            navigationBarStyle = SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = LEGACY_NAVIGATION_SCRIM
            )
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Pada navigasi 3 tombol, sistem menambahkan scrim tipis otomatis agar tombol tetap terbaca.
            window.isNavigationBarContrastEnforced = true
        }
        setContent {
            DeventraApp()
        }
    }

    override fun onStart() {
        super.onStart()
        DeventraBackend.onAppVisible()
    }

    override fun onStop() {
        DeventraBackend.onAppHidden()
        super.onStop()
    }

    private companion object {
        /** Scrim default androidx untuk perangkat tanpa dukungan ikon navigasi gelap. */
        val LEGACY_NAVIGATION_SCRIM: Int = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
    }
}
