package com.deventra.data.remote

import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DeventraBackendTest {

    private val configured = RemoteConfig(url = "https://contoh.supabase.co", anonKey = "kunci-publik")
    private lateinit var remote: FakeRemoteStore

    @Before
    fun setup() {
        remote = FakeRemoteStore()
        DeventraBackend.resetForTest()
        DeventraBackend.remoteStore = remote
    }

    @After
    fun tearDown() = DeventraBackend.resetForTest()

    @Test
    fun `tanpa kunci Supabase aplikasi tetap jalan di mode lokal tanpa menghubungi server`() = runTest {
        val mode = DeventraBackend.initialize(RemoteConfig(url = "", anonKey = ""))
        assertEquals(BackendMode.LOCAL, mode)
        assertEquals(BackendMode.LOCAL, DeventraBackend.mode.value)
        assertTrue(remote.calls.isEmpty())
    }

    @Test
    fun `server tidak terjangkau memakai mode lokal`() = runTest {
        remote.reachable = false
        assertEquals(BackendMode.LOCAL, DeventraBackend.initialize(configured))
    }

    @Test
    fun `server terlalu lama menjawab memakai mode lokal`() = runTest {
        remote.reachableDelayMs = 30_000
        assertEquals(BackendMode.LOCAL, DeventraBackend.initialize(configured, reachabilityTimeoutMs = 4_000))
    }

    @Test
    fun `server terjangkau memakai mode online`() = runTest {
        assertEquals(BackendMode.ONLINE, DeventraBackend.initialize(configured))
        assertEquals(BackendMode.ONLINE, DeventraBackend.mode.value)
    }

    @Test
    fun `konfigurasi kosong dianggap belum diatur`() {
        assertEquals(false, RemoteConfig("", "x").isConfigured)
        assertEquals(false, RemoteConfig("https://a.supabase.co", " ").isConfigured)
        assertEquals(true, configured.isConfigured)
    }
}
