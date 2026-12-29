package com.deventra

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.deventra.core.di.DeventraServiceLocator
import com.deventra.core.notification.DeventraNotifications
import com.deventra.core.notification.EventReminderScheduler
import com.deventra.data.local.OfflineTicketRepository
import com.deventra.data.local.preferences.DataStoreUiPreferences
import com.deventra.data.local.preferences.uiDataStore
import com.deventra.data.remote.DeventraBackend
import com.deventra.data.remote.supabase.SupabaseSetup

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SupabaseSetup.install(applicationContext)
        // M21: preferensi tampilan (mis. Daftar/Grid di Jelajahi) disimpan di DataStore.
        DeventraServiceLocator.installUiPreferences(DataStoreUiPreferences(applicationContext.uiDataStore))
        // M20: salin tiket akun yang login ke database Room agar bisa dibuka offline.
        OfflineTicketRepository.start(applicationContext)
        // M23: channel notifikasi + penjadwal pengingat acara lewat WorkManager.
        DeventraNotifications.createChannels(applicationContext)
        EventReminderScheduler.start(applicationContext)
        if (savedInstanceState == null) DeventraNotifications.handleIntent(intent)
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

    /** Aplikasi sudah terbuka lalu notifikasi pengingat diketuk. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        DeventraNotifications.handleIntent(intent)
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
