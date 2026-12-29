package com.deventra.data.remote

import com.deventra.R
import com.deventra.data.model.OrganizerVerificationStatus
import com.deventra.data.model.UserAccount
import com.deventra.data.model.UserAccountStatus
import com.deventra.data.model.UserRole
import com.deventra.data.repository.AuthResult
import com.deventra.data.repository.LocalSessionRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import java.util.UUID

/**
 * Login, daftar, dan keluar lewat Supabase Auth, lalu memuat data server ke aplikasi.
 * Pesan galat sama dengan mode lokal agar tampilan tidak berbeda.
 */
class OnlineSession(
    private val auth: RemoteAuth,
    private val engine: SyncEngine,
    private val rememberMe: RememberMeStore
) {
    private val lock = Mutex()

    suspend fun login(email: String, password: String, remember: Boolean): AuthResult = lock.withLock {
        val normalized = email.trim().lowercase()
        guarded {
            if (auth.signIn(normalized, password) is RemoteAuthResult.Failure) {
                return@guarded AuthResult.Error(MSG_WRONG_CREDENTIALS)
            }
            loadServerDataOrSignOut()?.let { return@guarded it }
            // Akun Auth tanpa profil (mis. aplikasi tertutup tepat setelah mendaftar): buat profilnya.
            val account = findAccount(normalized) ?: profileForEmailOnlyAccount(normalized)
            when {
                account.accountStatus == UserAccountStatus.NONAKTIF -> {
                    signOutQuietly()
                    AuthResult.Error(MSG_INACTIVE)
                }
                else -> {
                    LocalSessionRepository.activateRemoteAccount(account)
                    rememberMe.setRemembered(remember)
                    AuthResult.Success(account)
                }
            }
        }
    }

    suspend fun register(
        name: String,
        nim: String,
        email: String,
        password: String,
        faculty: String,
        studyProgram: String,
        phoneNumber: String
    ): AuthResult = lock.withLock {
        val normalized = email.trim().lowercase()
        guarded {
            val signUp = auth.signUp(normalized, password)
            if (signUp is RemoteAuthResult.Failure) return@guarded signUpError(signUp.message)
            // Muat data dulu agar profil baru ikut tersinkron (tabel tanpa data awal tidak dikirim).
            loadServerDataOrSignOut()?.let { return@guarded it }
            val account = newParticipant(
                name = name.trim(),
                nim = nim.trim(),
                email = normalized,
                faculty = faculty.trim(),
                studyProgram = studyProgram.trim(),
                phoneNumber = phoneNumber.trim()
            )
            LocalSessionRepository.activateRemoteAccount(account)
            AuthResult.Success(account)
        }
    }

    /** Kirim semua perubahan yang tertunda dulu, baru keluar, agar akun berikutnya melihatnya. */
    suspend fun logout() = lock.withLock {
        engine.awaitIdle()
        // Yang belum terkirim (mis. internet mati) ditunda sampai login berikutnya, tidak dikirim
        // tanpa sesi (ditolak/diabaikan aturan akses server).
        engine.pauseSending()
        signOutQuietly()
        LocalSessionRepository.logout()
        rememberMe.setRemembered(false)
    }

    /**
     * Ambil perubahan dari HP lain (dipanggil berkala selama aplikasi dibuka). Dilewati bila belum
     * ada akun yang masuk atau sedang login/keluar. Akun yang ternyata sudah dinonaktifkan Admin
     * langsung dikeluarkan; layar kembali ke halaman masuk dengan sendirinya.
     */
    suspend fun refresh(): Boolean {
        if (LocalSessionRepository.currentUser.value == null) return false
        if (!auth.hasActiveSession()) return false
        if (!lock.tryLock()) return false
        try {
            if (LocalSessionRepository.currentUser.value == null || !auth.hasActiveSession()) return false
            val refreshed = engine.refresh()
            val user = LocalSessionRepository.currentUser.value
            if (refreshed && user != null && user.accountStatus == UserAccountStatus.NONAKTIF) {
                engine.pauseSending()
                signOutQuietly()
                LocalSessionRepository.logout()
                rememberMe.setRemembered(false)
            }
            return refreshed
        } finally {
            lock.unlock()
        }
    }

    suspend fun changePassword(email: String, oldPassword: String, newPassword: String): AuthResult =
        lock.withLock {
            guarded {
                val normalized = email.trim().lowercase()
                if (auth.signIn(normalized, oldPassword) is RemoteAuthResult.Failure) {
                    return@guarded AuthResult.Error(MSG_WRONG_OLD_PASSWORD)
                }
                when (val updated = auth.updatePassword(newPassword)) {
                    is RemoteAuthResult.Failure -> AuthResult.Error(updated.message)
                    is RemoteAuthResult.Success -> LocalSessionRepository.currentUser.value
                        ?.let { AuthResult.Success(it) }
                        ?: AuthResult.Error("Sesi pengguna tidak ditemukan.")
                }
            }
        }

    suspend fun requestPasswordReset(email: String): Boolean = lock.withLock {
        try {
            auth.sendPasswordReset(email.trim().lowercase())
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (failure: Exception) {
            false
        }
    }

    /** Pulihkan sesi tersimpan hanya bila "Ingat saya" aktif; selain itu sesi server ditutup. */
    suspend fun restoreIfRemembered(): UserAccount? = lock.withLock {
        try {
            val email = if (rememberMe.isRemembered()) auth.restoredSessionEmail() else null
            if (email == null) {
                signOutQuietly()
                return@withLock null
            }
            // Termasuk unggah data awal bila server belum lengkap (mis. Reset yang terputus).
            if (loadServerData() != null) return@withLock null
            val account = findAccount(email)
            if (account == null || account.accountStatus == UserAccountStatus.NONAKTIF) {
                signOutQuietly()
                rememberMe.setRemembered(false)
                return@withLock null
            }
            LocalSessionRepository.activateRemoteAccount(account)
            account
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (failure: Exception) {
            null
        }
    }

    /**
     * Unggah data awal (server baru) lalu muat semua data server, dengan batas waktu agar layar tidak
     * menunggu selamanya. Gagal ⇒ sesi Supabase ditutup dan pesan galat dikembalikan; berhasil ⇒ null.
     */
    private suspend fun loadServerDataOrSignOut(): AuthResult.Error? {
        val error = loadServerData()
        if (error != null) signOutQuietly()
        return error
    }

    /** Kirim perubahan tertunda dari sesi sebelumnya, unggah data awal bila perlu, lalu muat semua. */
    private suspend fun loadServerData(): AuthResult.Error? =
        try {
            val loaded = withTimeoutOrNull(LOAD_TIMEOUT_MS) {
                engine.resumeSending()
                engine.awaitIdle()
                engine.seedIfEmpty()
                engine.loadAll()
            }
            if (loaded == null) AuthResult.Error(MSG_NETWORK) else null
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (rejected: RemoteRejectedException) {
            AuthResult.Error(MSG_SERVER_REJECTED)
        } catch (failure: Exception) {
            AuthResult.Error(MSG_NETWORK)
        }

    /** Fakultas, prodi, dan nomor HP hanya dari isian pemilik akun; kosong bila belum diisi. */
    private fun newParticipant(
        name: String,
        nim: String,
        email: String,
        faculty: String = "",
        studyProgram: String = "",
        phoneNumber: String = ""
    ): UserAccount {
        val account = UserAccount(
            id = "usr-" + UUID.randomUUID().toString().take(8),
            name = name,
            nim = nim,
            email = email,
            faculty = faculty,
            studyProgram = studyProgram,
            phoneNumber = phoneNumber,
            role = UserRole.PESERTA,
            organizerStatus = OrganizerVerificationStatus.BELUM_MENGAJUKAN,
            avatarUrl = LocalSessionRepository.AVATAR_STITCH_URL,
            localAvatarRes = R.drawable.avatar_ahmad_fauzan
        )
        LocalSessionRepository.addRemoteRegisteredAccount(account)
        return account
    }

    /** Profil sementara dari email; nama bisa diubah lewat Edit Profil. */
    private fun profileForEmailOnlyAccount(email: String): UserAccount {
        val localPart = email.substringBefore("@")
        return newParticipant(
            name = localPart,
            nim = localPart.takeIf { part -> part.isNotEmpty() && part.all(Char::isDigit) }.orEmpty(),
            email = email
        )
    }

    private fun signUpError(serverMessage: String): AuthResult.Error {
        val message = serverMessage.lowercase()
        return AuthResult.Error(
            when {
                "already" in message || "exists" in message -> MSG_EMAIL_TAKEN
                "password" in message -> MSG_WEAK_PASSWORD
                "rate" in message || "too many" in message -> MSG_RATE_LIMITED
                else -> "Pendaftaran gagal: $serverMessage"
            }
        )
    }

    private fun findAccount(email: String): UserAccount? =
        LocalSessionRepository.allUsers.value.firstOrNull { it.email.lowercase() == email }

    private suspend fun signOutQuietly() {
        try {
            auth.signOut()
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (failure: Exception) {
            // Sesi lokal tetap diakhiri walau server tak terjangkau.
        }
    }

    private suspend fun guarded(block: suspend () -> AuthResult): AuthResult =
        try {
            block()
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (failure: Exception) {
            AuthResult.Error(MSG_NETWORK)
        }

    companion object {
        const val MSG_WRONG_CREDENTIALS = "Email UII atau kata sandi tidak sesuai."
        const val MSG_INACTIVE =
            "Akun Anda sedang dinonaktifkan oleh Administrator. Hubungi Direktorat Kemahasiswaan UII."
        const val MSG_EMAIL_TAKEN = "Email UII tersebut sudah terdaftar. Silakan masuk."
        const val MSG_WRONG_OLD_PASSWORD = "Kata sandi saat ini tidak sesuai."
        const val MSG_NETWORK = "Tidak dapat terhubung ke server. Periksa koneksi internet lalu coba lagi."
        const val MSG_SERVER_REJECTED =
            "Server Supabase menolak permintaan. Pastikan supabase/schema.sql sudah dijalankan."
        const val LOAD_TIMEOUT_MS = 20_000L
        const val MSG_WEAK_PASSWORD =
            "Kata sandi ditolak server karena terlalu lemah. Gunakan kombinasi huruf dan angka yang lebih panjang."
        const val MSG_RATE_LIMITED = "Terlalu banyak percobaan pendaftaran. Tunggu sebentar lalu coba lagi."
    }
}
