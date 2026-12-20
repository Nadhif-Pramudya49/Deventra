package com.deventra.data.remote

import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizationRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

enum class DemoResetState { IDLE, RUNNING, DONE, FAILED }

/**
 * Reset Data Demo (menu Admin): semua data kembali ke kondisi awal, akun yang didaftarkan saat
 * demo dihapus, dan Admin yang menjalankannya tetap masuk.
 */
object DemoDataReset {

    private val _state = MutableStateFlow(DemoResetState.IDLE)
    val state: StateFlow<DemoResetState> = _state.asStateFlow()

    /** Dijalankan dari menu Admin; berjalan di scope aplikasi agar tetap selesai walau layar berganti. */
    fun start() {
        if (_state.value == DemoResetState.RUNNING) return
        _state.value = DemoResetState.RUNNING
        DeventraBackend.appScope.launch {
            val succeeded = try {
                run(engine = if (DeventraBackend.isOnline) DeventraBackend.engine else null)
            } catch (failure: Exception) {
                if (failure is kotlinx.coroutines.CancellationException) throw failure
                false
            }
            _state.value = if (succeeded) DemoResetState.DONE else DemoResetState.FAILED
        }
    }

    /** Pesan hasil reset sudah ditampilkan. */
    fun acknowledge() {
        if (_state.value == DemoResetState.DONE || _state.value == DemoResetState.FAILED) {
            _state.value = DemoResetState.IDLE
        }
    }

    /**
     * [engine] null = mode lokal (hanya memori HP). Mengembalikan false bila server menolak atau
     * tidak terjangkau sampai batas waktu; data aplikasi tidak diubah bila reset server belum jalan.
     */
    suspend fun run(engine: SyncEngine?): Boolean {
        if (engine == null) {
            resetLocalKeepingSession()
            return true
        }
        return try {
            withTimeoutOrNull(RESET_TIMEOUT_MS) {
                engine.resetServerAndReseed(::resetLocalKeepingSession)
                engine.awaitIdle()
            } == true
        } catch (rejected: RemoteRejectedException) {
            false
        }
    }

    private const val RESET_TIMEOUT_MS = 30_000L

    private fun resetLocalKeepingSession() {
        val activeUserId = LocalSessionRepository.currentUser.value?.id
        LocalSessionRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalOrganizerEventRepository.resetToSeed()
        LocalAdminRepository.resetToSeed()
        LocalOrganizationRepository.resetToSeed()
        LocalSessionRepository.allUsers.value.firstOrNull { it.id == activeUserId }
            ?.let(LocalSessionRepository::activateRemoteAccount)
    }
}
