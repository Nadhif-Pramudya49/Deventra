package com.deventra.core.navigation

import com.deventra.core.auth.DemoAccounts
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProcessRestoreGuardTest {

    @Test
    fun `layar berisi data tanpa sesi kembali ke splash`() {
        assertTrue(shouldRedirectToSplash("beranda", null))
        assertTrue(shouldRedirectToSplash("panitia/kelola_acara/{eventId}", null))
    }

    @Test
    fun `layar masuk dan daftar tidak dialihkan`() {
        listOf("splash", "login", "register", "lupa_password", "panduan_login", "tiket_offline").forEach {
            assertFalse(it, shouldRedirectToSplash(it, null))
        }
    }

    @Test
    fun `ada sesi atau belum ada rute tidak dialihkan`() {
        assertFalse(shouldRedirectToSplash("beranda", DemoAccounts.peserta))
        assertFalse(shouldRedirectToSplash(null, null))
    }
}
