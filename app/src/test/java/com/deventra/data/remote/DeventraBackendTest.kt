package com.deventra.data.remote

import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
    fun `selama aplikasi tampil data dari HP lain dimuat berkala`() = runTest {
        LocalSessionRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalOrganizerEventRepository.resetToSeed()
        LocalAdminRepository.resetToSeed()
        val auth = FakeRemoteAuth(accounts = mapOf("21523001@students.uii.ac.id" to "deventra123"))
        val engine = SyncEngine(remote, SyncTables.all(), backgroundScope)
        DeventraBackend.engine = engine
        DeventraBackend.onlineSession = OnlineSession(auth, engine, object : RememberMeStore {
            override suspend fun isRemembered() = false
            override suspend fun setRemembered(remember: Boolean) = Unit
        })
        DeventraBackend.initialize(configured)
        DeventraBackend.onlineSession!!.login("21523001@students.uii.ac.id", "deventra123", remember = false)
        advanceTimeBy(60_000)
        runCurrent()
        val otherPhone = JsonObject(remote.rows("tickets").first() + ("id" to JsonPrimitive("tkt-hp-lain")))
        remote.upsert("tickets", listOf(otherPhone), "id")

        DeventraBackend.setForeground(false)
        val loop = backgroundScope.launch { DeventraBackend.runAutoRefresh(intervalMs = 15_000) }
        advanceTimeBy(20_000)
        runCurrent()
        assertNull("aplikasi di latar belakang tidak memuat", ParticipantEventRepository.getTicketById("tkt-hp-lain"))

        DeventraBackend.setForeground(true)
        advanceTimeBy(16_000)
        runCurrent()
        assertNotNull(ParticipantEventRepository.getTicketById("tkt-hp-lain"))
        loop.cancel()
    }

    @Test
    fun `konfigurasi kosong dianggap belum diatur`() {
        assertEquals(false, RemoteConfig("", "x").isConfigured)
        assertEquals(false, RemoteConfig("https://a.supabase.co", " ").isConfigured)
        assertEquals(true, configured.isConfigured)
    }
}
