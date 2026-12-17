package com.deventra.data.remote

import com.deventra.data.repository.AuthResult
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DemoDataResetTest {

    @Before
    fun reset() {
        LocalSessionRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalOrganizerEventRepository.resetToSeed()
        LocalAdminRepository.resetToSeed()
    }

    @Test
    fun `mode lokal mengembalikan data awal dan admin tetap masuk`() = runTest {
        LocalSessionRepository.register("Akun Demo", "24523001", "24523001@students.uii.ac.id", "rahasia123", "Fakultas Teknologi Industri", "Informatika", "081234567890")
        LocalSessionRepository.login("admin@uii.ac.id", "admin123")
        val seedCategoryCount = LocalAdminRepository.categories.value.size
        LocalAdminRepository.replaceCategories(LocalAdminRepository.categories.value.drop(1))

        assertTrue(DemoDataReset.run(engine = null))

        assertFalse(LocalSessionRepository.allUsers.value.any { it.email == "24523001@students.uii.ac.id" })
        assertEquals("usr-admin-01", LocalSessionRepository.currentUser.value?.id)
        assertEquals(seedCategoryCount, LocalAdminRepository.categories.value.size)
        // Akun demo README tetap bisa dipakai setelah reset.
        assertTrue(LocalSessionRepository.login("21523001@students.uii.ac.id", "deventra123") is AuthResult.Success)
    }

    @Test
    fun `mode online mengosongkan server lalu mengunggah data awal`() = runTest {
        val remote = FakeRemoteStore()
        val engine = SyncEngine(remote, SyncTables.all(), backgroundScope).also { it.start() }
        engine.seedIfEmpty()
        remote.tables["profiles"]!!["usr-demo1234"] =
            RemoteRows.encode(com.deventra.data.model.UserAccount.serializer(),
                com.deventra.core.auth.DemoAccounts.peserta.copy(id = "usr-demo1234", email = "x@students.uii.ac.id"))
        LocalSessionRepository.login("admin@uii.ac.id", "admin123")

        assertTrue(DemoDataReset.run(engine))

        assertTrue(remote.calls.contains("reset"))
        assertFalse(remote.rows("profiles").any { it["id"]!!.jsonPrimitive.content == "usr-demo1234" })
        SyncTables.all().forEach { table ->
            assertEquals(table.name, table.currentRows().keys, remote.rows(table.name).map(table::keyOfRow).toSet())
        }
        assertEquals("usr-admin-01", LocalSessionRepository.currentUser.value?.id)
    }

    @Test
    fun `reset yang ditolak server berhenti dan melaporkan gagal`() = runTest {
        val remote = FakeRemoteStore()
        val engine = SyncEngine(remote, SyncTables.all(), backgroundScope).also { it.start() }
        engine.seedIfEmpty()
        remote.rejectNextCalls = 1

        assertFalse(DemoDataReset.run(engine))
    }

    @Test
    fun `reset saat server tak terjangkau berhenti setelah batas waktu`() = runTest {
        val remote = FakeRemoteStore()
        val engine = SyncEngine(remote, SyncTables.all(), backgroundScope).also { it.start() }
        engine.seedIfEmpty()
        remote.failNextCalls = Int.MAX_VALUE

        assertFalse(DemoDataReset.run(engine))
    }
}
