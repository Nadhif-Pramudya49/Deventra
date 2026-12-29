package com.deventra.data.remote

import com.deventra.data.repository.AuthResult
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import com.deventra.data.repository.RegistrationResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import org.junit.Test
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive

@OptIn(ExperimentalCoroutinesApi::class)
class OnlineSessionTest {

    private class MemoryRememberMe(var rememberMe: Boolean = false) : RememberMeStore {
        override suspend fun isRemembered(): Boolean = rememberMe
        override suspend fun setRemembered(remember: Boolean) {
            rememberMe = remember
        }
    }

    private val peserta = "21523001@students.uii.ac.id"
    private val panitia = "panitia.fti@students.uii.ac.id"
    private val nonaktif = "23511072@students.uii.ac.id"

    private lateinit var remote: FakeRemoteStore
    private lateinit var auth: FakeRemoteAuth
    private lateinit var remember: MemoryRememberMe

    @Before
    fun reset() {
        LocalSessionRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalOrganizerEventRepository.resetToSeed()
        LocalAdminRepository.resetToSeed()
        auth = FakeRemoteAuth(
            accounts = mapOf(peserta to "deventra123", panitia to "panitia123", nonaktif to "deventra123")
        )
        remote = FakeRemoteStore().also { it.sharedLog = auth.log }
        remember = MemoryRememberMe()
    }

    private fun TestScope.newSession(): OnlineSession {
        val engine = SyncEngine(remote, SyncTables.all(), backgroundScope).also { it.start() }
        return OnlineSession(auth, engine, remember)
    }

    @Test
    fun `login akun demo mengaktifkan akun dari data server`() = runTest {
        val result = newSession().login(peserta, "deventra123", remember = true)

        assertTrue(result.toString(), result is AuthResult.Success)
        assertEquals("usr-peserta-01", LocalSessionRepository.currentUser.value?.id)
        assertTrue(remember.rememberMe)
        assertTrue(remote.rows("events").isNotEmpty())
    }

    @Test
    fun `memuat ulang tanpa akun yang masuk tidak menghubungi server`() = runTest {
        val session = newSession()
        remote.calls.clear()
        assertFalse(session.refresh())
        assertTrue(remote.calls.toString(), remote.calls.none { it.startsWith("fetch") })
    }

    @Test
    fun `akun yang dinonaktifkan Admin dari HP lain otomatis keluar saat memuat ulang`() = runTest {
        val session = newSession()
        session.login(peserta, "deventra123", remember = true)
        advanceTimeBy(60_000)
        runCurrent()
        val row = remote.rows("profiles").first { it["id"]!!.jsonPrimitive.content == "usr-peserta-01" }
        remote.upsert("profiles", listOf(JsonObject(row + ("account_status" to JsonPrimitive("NONAKTIF")))), "id")

        assertTrue(session.refresh())

        assertNull(LocalSessionRepository.currentUser.value)
        assertFalse(remember.rememberMe)
        assertTrue(auth.log.toString(), auth.log.contains("signOut"))
    }

    @Test
    fun `sandi salah ditolak dengan pesan yang sama seperti mode lokal`() = runTest {
        val result = newSession().login(peserta, "salah", remember = false)
        assertEquals(AuthResult.Error("Email UII atau kata sandi tidak sesuai."), result)
        assertNull(LocalSessionRepository.currentUser.value)
    }

    @Test
    fun `perubahan terkirim sebelum keluar dan terlihat oleh akun berikutnya`() = runTest {
        val session = newSession()
        session.login(peserta, "deventra123", remember = false)
        val user = LocalSessionRepository.currentUser.value!!
        val ticket = (ParticipantEventRepository.registerForEvent("evt-explore-01", user, nowMillis = 0L) as RegistrationResult.Success).ticket

        session.logout()
        val signOutAt = auth.log.indexOf("signOut")
        val lastTicketUpload = auth.log.indexOfLast { it.startsWith("upsert:tickets") }
        assertTrue(auth.log.toString(), lastTicketUpload in 0 until signOutAt)
        assertNull(LocalSessionRepository.currentUser.value)

        // HP yang sama setelah aplikasi dibuka ulang (memori kembali ke data awal), akun panitia:
        // tiket peserta tampil karena dimuat dari server, bukan dari memori.
        ParticipantEventRepository.resetToSeed()
        val reopened = newSession()
        assertTrue(reopened.login(panitia, "panitia123", remember = false) is AuthResult.Success)
        assertTrue(ParticipantEventRepository.getTicketsForEvent("evt-explore-01").any { it.id == ticket.id })
    }

    @Test
    fun `akun nonaktif ditolak dan sesi server ditutup`() = runTest {
        val result = newSession().login(nonaktif, "deventra123", remember = true)

        assertEquals(
            AuthResult.Error("Akun Anda sedang dinonaktifkan oleh Administrator. Hubungi Direktorat Kemahasiswaan UII."),
            result
        )
        assertEquals("signOut", auth.log.last())
        assertNull(LocalSessionRepository.currentUser.value)
        assertFalse(remember.rememberMe)
    }

    @Test
    fun `tanpa ingat saya sesi tersimpan tidak dipulihkan`() = runTest {
        auth.persistedSession = peserta
        remember.rememberMe = false

        assertNull(newSession().restoreIfRemembered())
        assertTrue(auth.log.contains("signOut"))
        assertNull(LocalSessionRepository.currentUser.value)
    }

    @Test
    fun `ingat saya memulihkan akun setelah aplikasi dibuka ulang`() = runTest {
        newSession().login(panitia, "panitia123", remember = true)
        LocalSessionRepository.logout()

        val restored = newSession().restoreIfRemembered()
        assertEquals("usr-panitia-01", restored?.id)
        assertEquals("usr-panitia-01", LocalSessionRepository.currentUser.value?.id)
    }

    @Test
    fun `ganti sandi dengan sandi lama salah tidak mengubah apa pun`() = runTest {
        val session = newSession()
        session.login(peserta, "deventra123", remember = false)

        val result = session.changePassword(peserta, "salah", "sandibaru123")
        assertEquals(AuthResult.Error("Kata sandi saat ini tidak sesuai."), result)
        assertFalse(auth.log.contains("updatePassword"))
        assertEquals("deventra123", auth.accounts[peserta])
    }

    @Test
    fun `daftar akun baru menyimpan profil peserta di server`() = runTest {
        val session = newSession()
        val result = session.register("Budi Santoso", "24523099", "24523099@students.uii.ac.id", "rahasia123", "Fakultas Teknologi Industri", "Informatika", "081234567890")

        assertTrue(result.toString(), result is AuthResult.Success)
        val account = (result as AuthResult.Success).account
        assertTrue(account.id, account.id.matches(Regex("usr-[0-9a-f]{8}")))
        assertEquals(account.id, LocalSessionRepository.currentUser.value?.id)
        assertTrue(LocalSessionRepository.allUsers.value.any { it.id == account.id })

        session.logout()
        assertTrue(remote.rows("profiles").any { it["email"].toString().contains("24523099@students.uii.ac.id") })
    }

    @Test
    fun `daftar dengan email yang sudah ada memakai pesan mode lokal`() = runTest {
        val result = newSession().register("Siapa", "21523001", peserta, "apapun123", "Fakultas Teknologi Industri", "Informatika", "081234567890")
        assertEquals(AuthResult.Error("Email UII tersebut sudah terdaftar. Silakan masuk."), result)
    }

    @Test
    fun `server menolak data awal maka login gagal dengan pesan dan sesi ditutup`() = runTest {
        // Penolakan pertama mengenai pemeriksaan tabel events di seedIfEmpty (mis. skema belum dijalankan).
        remote.rejectNextCalls = 1
        remote.sharedLog = null
        val result = newSession().login(peserta, "deventra123", remember = true)

        assertEquals(AuthResult.Error(OnlineSession.MSG_SERVER_REJECTED), result)
        assertEquals("signOut", auth.log.last())
        assertNull(LocalSessionRepository.currentUser.value)
    }

    @Test
    fun `server tidak menjawab saat memuat data maka login berhenti dengan pesan jaringan`() = runTest {
        // Unggah data awal gagal terus (offline): login tidak boleh menunggu selamanya.
        val session = newSession()
        remote.failNextCalls = Int.MAX_VALUE
        val result = session.login(peserta, "deventra123", remember = false)

        assertEquals(AuthResult.Error(OnlineSession.MSG_NETWORK), result)
        assertEquals("signOut", auth.log.last())
    }

    @Test
    fun `perubahan tertunda tidak dikirim saat keluar dan terkirim saat login berikutnya`() = runTest {
        val session = newSession()
        session.login(peserta, "deventra123", remember = false)
        val user = LocalSessionRepository.currentUser.value!!
        remote.failNextCalls = Int.MAX_VALUE
        val ticket = (ParticipantEventRepository.registerForEvent("evt-explore-02", user, nowMillis = 0L) as RegistrationResult.Success).ticket

        session.logout() // internet mati: menunggu sampai batas waktu lalu keluar
        val signedOutAt = auth.log.lastIndexOf("signOut")
        remote.failNextCalls = 0
        advanceTimeBy(120_000)
        runCurrent()
        assertTrue(auth.log.toString(), auth.log.drop(signedOutAt + 1).none { it.startsWith("upsert") || it.startsWith("delete") })

        assertTrue(session.login(panitia, "panitia123", remember = false) is AuthResult.Success)
        assertTrue(ParticipantEventRepository.getTicketsForEvent("evt-explore-02").any { it.id == ticket.id })
    }

    @Test
    fun `akun auth tanpa profil dibuatkan profil peserta saat login`() = runTest {
        val email = "24523077@students.uii.ac.id"
        auth.accounts[email] = "rahasia123"

        val result = newSession().login(email, "rahasia123", remember = false)

        assertTrue(result.toString(), result is AuthResult.Success)
        val account = (result as AuthResult.Success).account
        assertEquals(email, account.email)
        assertEquals("24523077", account.nim)
        assertTrue(LocalSessionRepository.allUsers.value.any { it.email == email })
    }

    @Test
    fun `daftar online memakai avatar yang sama dengan mode lokal`() = runTest {
        val result = newSession().register("Budi Santoso", "24523099", "24523099@students.uii.ac.id", "rahasia123", "Fakultas Teknologi Industri", "Informatika", "081234567890")
        assertEquals(LocalSessionRepository.AVATAR_STITCH_URL, (result as AuthResult.Success).account.avatarUrl)
    }

    @Test
    fun `penolakan pendaftaran selain email terdaftar diberi pesan yang sesuai`() = runTest {
        val session = newSession()
        auth.signUpRejection = "Password should be at least 12 characters. weak_password"
        assertEquals(
            AuthResult.Error(OnlineSession.MSG_WEAK_PASSWORD),
            session.register("Budi Santoso", "24523099", "24523099@students.uii.ac.id", "rahasia123", "Fakultas Teknologi Industri", "Informatika", "081234567890")
        )
        auth.signUpRejection = "over_email_send_rate_limit Too many requests"
        assertEquals(
            AuthResult.Error(OnlineSession.MSG_RATE_LIMITED),
            session.register("Budi Santoso", "24523099", "24523099@students.uii.ac.id", "rahasia123", "Fakultas Teknologi Industri", "Informatika", "081234567890")
        )
    }

    @Test
    fun `pemulihan sesi pada server yang belum lengkap mengunggah data awal`() = runTest {
        auth.persistedSession = panitia
        remember.rememberMe = true

        assertEquals("usr-panitia-01", newSession().restoreIfRemembered()?.id)
        assertTrue(remote.rows("events").isNotEmpty())
    }

    @Test
    fun `refresh dilewati bila sesi auth Supabase tidak aktif sehingga data lokal tidak terhapus`() = runTest {
        val session = newSession()
        assertTrue(session.login(peserta, "deventra123", remember = false) is AuthResult.Success)
        val beforeEvents = ParticipantEventRepository.events.value
        assertTrue(beforeEvents.isNotEmpty())

        // Simulasikan sesi JWT hilang di klien Auth sementara server mengembalikan kosong untuk anon.
        auth.sessionEmail = null
        remote.tables.values.forEach { it.clear() }

        assertFalse(session.refresh())
        assertEquals(beforeEvents.map { it.id }, ParticipantEventRepository.events.value.map { it.id })
    }
}
