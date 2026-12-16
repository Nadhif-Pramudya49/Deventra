package com.deventra.data.remote

import com.deventra.data.model.DigitalTicket
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import com.deventra.data.repository.RegistrationResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.int
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SyncEngineTest {

    private lateinit var remote: FakeRemoteStore

    @Before
    fun reset() {
        LocalSessionRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalOrganizerEventRepository.resetToSeed()
        LocalAdminRepository.resetToSeed()
        remote = FakeRemoteStore()
    }

    /**
     * Pengamat dan pengirim berjalan di backgroundScope, yang tidak ikut dijalankan oleh
     * advanceUntilIdle; maju 60 detik waktu virtual cukup untuk semua jeda coba ulang.
     */
    private fun TestScope.settle() {
        advanceTimeBy(60_000)
        runCurrent()
    }

    private fun TestScope.newEngine(): SyncEngine =
        SyncEngine(remote, SyncTables.all(), backgroundScope).also { it.start() }

    private fun registerPesertaFor(eventId: String): DigitalTicket {
        LocalSessionRepository.login("21523001@students.uii.ac.id", "deventra123")
        val user = LocalSessionRepository.currentUser.value!!
        val result = ParticipantEventRepository.registerForEvent(eventId, user)
        return (result as RegistrationResult.Success).ticket
    }

    @Test
    fun `seed mengisi server kosong dan tidak mengirim apa pun bila server sudah berisi`() = runTest {
        val engine = newEngine()
        assertTrue(engine.seedIfEmpty())
        settle()

        SyncTables.all().forEach { table ->
            assertEquals(table.name, table.currentRows().size, remote.rows(table.name).size)
        }
        assertTrue(remote.rows("events").isNotEmpty())

        remote.calls.clear()
        assertFalse(engine.seedIfEmpty())
        assertTrue(remote.calls.none { it.startsWith("upsert") })
    }

    @Test
    fun `mendaftar acara mengirim tiket baru dan jumlah pendaftar terbaru`() = runTest {
        val engine = newEngine()
        engine.seedIfEmpty()
        val before = remote.rows("events").first { it["id"]!!.jsonPrimitive.content == "evt-explore-01" }
            .getValue("registered_count").jsonPrimitive.int

        val ticket = registerPesertaFor("evt-explore-01")
        settle()

        assertTrue(remote.rows("tickets").any { it["id"]!!.jsonPrimitive.content == ticket.id })
        val after = remote.rows("events").first { it["id"]!!.jsonPrimitive.content == "evt-explore-01" }
            .getValue("registered_count").jsonPrimitive.int
        assertEquals(before + 1, after)
    }

    @Test
    fun `memuat data server mengganti isi aplikasi tanpa mengirim balik`() = runTest {
        val engine = newEngine()
        engine.seedIfEmpty()
        settle()
        val keep = remote.rows("tickets").first()
        remote.tables["tickets"]!!.apply { clear(); put(keep["id"]!!.jsonPrimitive.content, keep) }

        remote.calls.clear()
        engine.loadAll()
        settle()

        assertEquals(listOf(keep["id"]!!.jsonPrimitive.content), ParticipantEventRepository.tickets.value.map { it.id })
        assertTrue(remote.calls.toString(), remote.calls.none { it.startsWith("upsert") || it.startsWith("delete") })
    }

    @Test
    fun `internet putus saat menyimpan dikirim ulang otomatis tanpa crash`() = runTest {
        val engine = newEngine()
        engine.seedIfEmpty()
        settle()
        val statuses = mutableListOf<SyncStatus>()
        engine.status.onEach { statuses += it }.launchIn(backgroundScope)

        remote.failNextCalls = 2
        val ticket = registerPesertaFor("evt-explore-02")
        settle()

        assertTrue(statuses.toString(), SyncStatus.OFFLINE in statuses)
        assertTrue(statuses.toString(), SyncStatus.SAVED in statuses)
        assertTrue(remote.rows("tickets").any { it["id"]!!.jsonPrimitive.content == ticket.id })
        assertEquals(SyncStatus.IDLE, engine.status.value)
    }

    @Test
    fun `baris yang hilang dihapus di server`() = runTest {
        val engine = newEngine()
        engine.seedIfEmpty()
        settle()
        val removed = LocalAdminRepository.categories.value.last()

        LocalAdminRepository.replaceCategories(LocalAdminRepository.categories.value.dropLast(1))
        settle()

        assertTrue(remote.calls.contains("delete:event_categories:${removed.id}"))
        assertFalse(remote.rows("event_categories").any { it["id"]!!.jsonPrimitive.content == removed.id })
    }

    @Test
    fun `tabel yang belum dimuat tidak pernah ditimpa data lokal`() = runTest {
        newEngine()
        registerPesertaFor("evt-explore-01")
        settle()
        assertTrue(remote.calls.toString(), remote.calls.isEmpty())
    }

    @Test
    fun `awaitIdle menunggu perubahan terakhir terkirim`() = runTest {
        val engine = newEngine()
        engine.seedIfEmpty()
        val ticket = registerPesertaFor("evt-explore-01")

        assertTrue(engine.awaitIdle())
        assertTrue(remote.rows("tickets").any { it["id"]!!.jsonPrimitive.content == ticket.id })
    }

    @Test
    fun `urutan daftar tetap sama setelah dimuat ulang dari server`() = runTest {
        val engine = newEngine()
        engine.seedIfEmpty()
        val before = SyncTables.all().associate { it.name to it.currentRows().keys.toList() }

        engine.loadAll()

        SyncTables.all().forEach { table ->
            assertEquals(table.name, before.getValue(table.name), table.currentRows().keys.toList())
        }
    }

    @Test
    fun `data terbaru tetap di atas setelah dimuat ulang`() = runTest {
        val engine = newEngine()
        engine.seedIfEmpty()
        val ticket = registerPesertaFor("evt-explore-01")
        settle()

        engine.loadAll()

        assertEquals(ticket.id, ParticipantEventRepository.tickets.value.first().id)
    }

    @Test
    fun `penolakan permanen tidak mengunci sinkronisasi`() = runTest {
        val engine = newEngine()
        engine.seedIfEmpty()
        settle()
        val statuses = mutableListOf<SyncStatus>()
        engine.status.onEach { statuses += it }.launchIn(backgroundScope)

        remote.rejectNextCalls = 1
        registerPesertaFor("evt-explore-01")
        settle()
        assertTrue(statuses.toString(), SyncStatus.FAILED in statuses)

        // Perubahan berikutnya tetap terkirim; kunci tidak tertahan.
        val next = registerPesertaFor("evt-explore-02")
        assertTrue(engine.awaitIdle())
        assertTrue(remote.rows("tickets").any { it["id"]!!.jsonPrimitive.content == next.id })
    }

    @Test
    fun `seed yang ditolak server melempar galat alih-alih menunggu selamanya`() = runTest {
        val engine = newEngine()
        remote.rejectNextCalls = 1 // mengenai pemeriksaan tabel events
        val failure = runCatching { engine.seedIfEmpty() }.exceptionOrNull()
        assertTrue(failure.toString(), failure is RemoteRejectedException)
    }

    @Test
    fun `baris server yang rusak dilewati tanpa menggagalkan pemuatan`() = runTest {
        val engine = newEngine()
        engine.seedIfEmpty()
        val tickets = remote.tables.getValue("tickets")
        val brokenId = tickets.keys.first()
        tickets[brokenId] = kotlinx.serialization.json.JsonObject(
            tickets.getValue(brokenId) + ("status" to kotlinx.serialization.json.JsonPrimitive("STATUS_TIDAK_DIKENAL"))
        )

        engine.loadAll()

        val loaded = ParticipantEventRepository.tickets.value.map { it.id }
        assertFalse(brokenId in loaded)
        assertEquals(tickets.size - 1, loaded.size)
    }

    @Test
    fun `tabel events diunggah paling akhir sebagai penanda data awal lengkap`() = runTest {
        val engine = newEngine()
        engine.seedIfEmpty()
        assertTrue(remote.calls.toString(), remote.calls.last { it.startsWith("upsert") }.startsWith("upsert:events:"))
    }

    @Test
    fun `semua tabel dimuat bersamaan`() = runTest {
        val engine = newEngine()
        engine.seedIfEmpty()
        remote.fetchDelayMs = 1_000
        val started = testScheduler.currentTime

        engine.loadAll()

        assertTrue("${testScheduler.currentTime - started} ms", testScheduler.currentTime - started < 2_000)
    }
}
