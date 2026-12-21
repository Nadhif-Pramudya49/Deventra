package com.deventra.data.remote

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.JsonObject
import java.util.concurrent.ConcurrentHashMap

/** FAILED: server menolak perubahan (bukan masalah jaringan); perubahan itu tidak dikirim ulang. */
enum class SyncStatus { IDLE, SAVING, SAVED, OFFLINE, FAILED }

/**
 * Menyalin perubahan data aplikasi ke Supabase.
 *
 * Setiap tabel punya "snapshot": isi server yang terakhir diketahui. Saat data aplikasi berubah,
 * isinya dibandingkan dengan snapshot dan hanya selisihnya yang dikirim, berurutan per tabel:
 * baris baru utuh, baris lama hanya kolom yang berubah (lihat [computeSyncDiff]).
 * Pengiriman yang gagal karena jaringan diulang terus dengan jeda bertahap; penolakan permanen dari
 * server ([RemoteRejectedException]) tidak diulang agar kunci tidak tertahan selamanya. Tabel tanpa
 * snapshot (belum dimuat dari server) tidak pernah dikirim, agar data lokal tidak menimpa server.
 * Baris dikirim dari belakang daftar ke depan, sehingga data terbaru (di depan) disisipkan terakhir
 * dan kembali muncul pertama saat dimuat ulang (lihat [RemoteStore.fetchAll]).
 */
class SyncEngine(
    private val remote: RemoteStore,
    private val tables: List<SyncTable<*>>,
    private val scope: CoroutineScope,
    private val retryDelaysMs: List<Long> = listOf(1_000, 2_000, 5_000, 10_000),
    private val savedLingerMs: Long = 1_500,
    private val failedLingerMs: Long = 4_000
) {
    private val _status = MutableStateFlow(SyncStatus.IDLE)
    val status: StateFlow<SyncStatus> = _status.asStateFlow()

    private val lock = Mutex()
    private val snapshots = ConcurrentHashMap<String, Map<String, JsonObject>>()
    private val dirty: MutableSet<String> = ConcurrentHashMap.newKeySet()
    private val wakeUp = Channel<Unit>(Channel.CONFLATED)
    private val idle = MutableStateFlow(true)
    private val jobs = mutableListOf<Job>()
    private var lingerJob: Job? = null

    /** Dijeda saat tidak ada akun yang masuk: perubahan tertunda menunggu login berikutnya. */
    @Volatile
    private var sendingPaused = false

    private class SendingPausedException : Exception()

    fun start() {
        if (jobs.isNotEmpty()) return
        tables.forEach { table ->
            jobs += scope.launch { table.changes.collect { markDirty(table.name) } }
        }
        jobs += scope.launch {
            for (signal in wakeUp) {
                lock.withLock { flushDirtyTables() }
                if (dirty.isEmpty()) idle.value = true
            }
        }
    }

    fun stop() {
        jobs.forEach { it.cancel() }
        jobs.clear()
    }

    private fun markDirty(tableName: String) {
        if (!snapshots.containsKey(tableName)) return
        dirty += tableName
        idle.value = false
        wakeUp.trySend(Unit)
    }

    /**
     * Hentikan pengiriman (dipanggil saat keluar akun). Perubahan yang belum terkirim tidak hilang:
     * dikirim setelah [resumeSending], dengan sesi akun yang masuk berikutnya.
     */
    fun pauseSending() {
        sendingPaused = true
    }

    fun resumeSending() {
        sendingPaused = false
        wakeUp.trySend(Unit)
    }

    /** Tunggu sampai semua perubahan terkirim. False bila waktu habis (mis. masih offline). */
    suspend fun awaitIdle(timeoutMs: Long = 10_000): Boolean {
        // Periksa ulang semua tabel: perubahan yang baru saja terjadi mungkin belum terdeteksi.
        tables.forEach { markDirty(it.name) }
        return withTimeoutOrNull(timeoutMs) { idle.first { it } } != null
    }

    /** Ambil semua tabel dari server dan jadikan isi aplikasi. Tidak ada yang dikirim balik. */
    suspend fun loadAll() = lock.withLock { applyFetched(fetchAllTables()) }

    /**
     * Muat ulang data server (perubahan dari HP lain) selama aplikasi dipakai. Dilewati (false) bila
     * ada perubahan lokal yang belum terkirim, atau ada perubahan lokal selama data diambil: data
     * server tidak boleh menimpanya. Perubahan itu terkirim lebih dulu, lalu pemuatan berikutnya
     * berhasil. Gangguan jaringan juga menghasilkan false (dicoba lagi nanti), bukan galat.
     */
    suspend fun refresh(): Boolean {
        if (sendingPaused || hasUnsentChanges()) return false
        // Sedang mengirim (mis. offline dan terus mencoba ulang): jangan menunggu, coba lagi nanti.
        if (!lock.tryLock()) return false
        try {
            val fetched = try {
                fetchAllTables()
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (failure: Exception) {
                return false
            }
            // Tanpa jeda (suspend) sejak pemeriksaan ini sampai data diganti: tidak ada perubahan
            // lokal yang bisa menyelip dan tertimpa.
            if (hasUnsentChanges()) return false
            // Jangan menimpa data lokal yang sudah terisi dengan hasil kosong (mis. RLS tanpa JWT
            // atau server sedang dalam proses reset data demo dari perangkat lain).
            if (isSuspiciousEmptyFetch(fetched)) return false
            applyFetched(fetched)
            return true
        } finally {
            lock.unlock()
        }
    }

    private fun hasUnsentChanges(): Boolean =
        dirty.isNotEmpty() || tables.any { table ->
            val snapshot = snapshots[table.name]
            snapshot != null && snapshot != table.currentRows()
        }

    /**
     * Mendeteksi hasil `refresh()` yang mencurigakan kosong (mis. sesi JWT sempat hilang sehingga
     * PostgREST RLS mengembalikan `200 OK` dengan `[]`, atau Admin di perangkat lain sedang
     * menjalankan Reset Data Demo sementara tabel `events` belum selesai diunggah ulang).
     */
    private fun isSuspiciousEmptyFetch(fetched: List<Pair<SyncTable<*>, List<JsonObject>>>): Boolean {
        val eventsPair = fetched.firstOrNull { (table, _) -> table.name == SEED_MARKER_TABLE }
        if (eventsPair != null && eventsPair.second.isEmpty() && eventsPair.first.currentRows().isNotEmpty()) {
            return true
        }
        val profilesPair = fetched.firstOrNull { (table, _) -> table.name == PROFILES_TABLE }
        if (profilesPair != null && profilesPair.second.isEmpty() && profilesPair.first.currentRows().isNotEmpty()) {
            return true
        }
        return false
    }

    private suspend fun fetchAllTables(): List<Pair<SyncTable<*>, List<JsonObject>>> = coroutineScope {
        tables.map { table -> async { table to remote.fetchAll(table.name) } }.awaitAll()
    }

    private fun applyFetched(fetched: List<Pair<SyncTable<*>, List<JsonObject>>>) {
        fetched.forEach { (table, rows) -> table.replaceFromRows(rows) }
        tables.forEach { snapshots[it.name] = it.currentRows() }
    }

    /**
     * Server baru (tabel events kosong): unggah seluruh data awal aplikasi. Tabel events diunggah
     * paling akhir, jadi unggahan yang terputus (mis. aplikasi ditutup saat Reset) diulang penuh.
     */
    suspend fun seedIfEmpty(): Boolean = lock.withLock {
        if (remote.fetchAll(SEED_MARKER_TABLE).isNotEmpty()) return@withLock false
        uploadEverythingLocked()
        true
    }

    /** Unggah seluruh isi aplikasi apa adanya (dipakai saat seed). */
    suspend fun uploadEverything() = lock.withLock { uploadEverythingLocked() }

    /**
     * Reset Data Demo: kosongkan server, kembalikan aplikasi ke data awal lewat [resetLocal],
     * lalu unggah ulang. Berjalan dalam satu kunci agar tidak ada pengiriman lain yang menyela.
     */
    suspend fun resetServerAndReseed(resetLocal: () -> Unit) = lock.withLock {
        sendWithRetry { remote.resetDemoData() }
        resetLocal()
        uploadEverythingLocked()
    }

    private suspend fun uploadEverythingLocked() {
        tables.sortedBy { it.name == SEED_MARKER_TABLE }.forEach { table ->
            val rows = table.currentRows()
            rows.values.toList().asReversed().chunked(UPLOAD_CHUNK).forEach { chunk ->
                sendWithRetry { remote.upsert(table.name, chunk, table.keyColumn) }
            }
            snapshots[table.name] = rows
            dirty -= table.name
        }
    }

    private suspend fun flushDirtyTables() {
        // Urutan tabel tetap sesuai daftar, bukan urutan perubahan.
        for (table in tables.filter { it.name in dirty }) {
            if (sendingPaused) return
            dirty -= table.name
            val previous = snapshots[table.name] ?: continue
            val current = table.currentRows()
            val diff = computeSyncDiff(previous, current, table.serverManagedColumns)
            if (diff.isEmpty) {
                // Mis. hanya kolom yang dihitung server berubah: tidak ada yang dikirim, tapi catat
                // sebagai sudah sesuai agar tidak dianggap perubahan tertunda.
                snapshots[table.name] = current
                continue
            }
            try {
                if (diff.inserts.isNotEmpty()) {
                    sendWithRetry { remote.upsert(table.name, diff.inserts.asReversed(), table.keyColumn) }
                }
                // Baris dengan perubahan yang sama (mis. "tandai semua dibaca") dikirim sekaligus.
                diff.updates.groupBy({ it.values }, { it.key }).forEach { (values, keys) ->
                    sendWithRetry { remote.update(table.name, table.keyColumn, keys, values) }
                }
                if (diff.deletes.isNotEmpty()) {
                    sendWithRetry { remote.delete(table.name, table.keyColumn, diff.deletes) }
                }
            } catch (rejected: RemoteRejectedException) {
                // Ditolak server: lewati perubahan ini (status FAILED sudah tampil) dan lanjut.
            } catch (paused: SendingPausedException) {
                // Keluar akun: simpan sebagai tertunda, snapshot lama tetap jadi pembanding.
                dirty += table.name
                return
            }
            snapshots[table.name] = current
        }
    }

    private suspend fun sendWithRetry(operation: suspend () -> Unit) {
        var attempt = 0
        while (true) {
            if (sendingPaused) throw SendingPausedException()
            // OFFLINE dan FAILED tetap tampil sampai ada hasil; tidak ditimpa "Menyimpan…".
            if (_status.value == SyncStatus.IDLE || _status.value == SyncStatus.SAVED) {
                lingerJob?.cancel()
                _status.value = SyncStatus.SAVING
            }
            try {
                operation()
                break
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (rejected: RemoteRejectedException) {
                _status.value = SyncStatus.FAILED
                settleStatusAfter(failedLingerMs, SyncStatus.FAILED)
                throw rejected
            } catch (failure: Exception) {
                lingerJob?.cancel()
                _status.value = SyncStatus.OFFLINE
                delay(retryDelaysMs[attempt.coerceAtMost(retryDelaysMs.lastIndex)])
                attempt++
            }
        }
        // Pesan gagal dibiarkan tampil sampai waktunya habis.
        if (_status.value == SyncStatus.FAILED) return
        _status.value = SyncStatus.SAVED
        settleStatusAfter(savedLingerMs, SyncStatus.SAVED)
    }

    private fun settleStatusAfter(lingerMs: Long, shown: SyncStatus) {
        lingerJob?.cancel()
        lingerJob = scope.launch {
            delay(lingerMs)
            if (_status.value == shown) _status.value = SyncStatus.IDLE
        }
    }

    private companion object {
        const val UPLOAD_CHUNK = 500
        const val SEED_MARKER_TABLE = "events"
        const val PROFILES_TABLE = "profiles"
    }
}
