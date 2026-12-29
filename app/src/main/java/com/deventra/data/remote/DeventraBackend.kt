package com.deventra.data.remote

import com.deventra.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

/** LOCAL: data hanya di memori HP (seperti sebelumnya). ONLINE: data disimpan di Supabase. */
enum class BackendMode { LOCAL, ONLINE }

/** Klien REST untuk tabel Supabase (pilih lewat `SUPABASE_REST_CLIENT` di local.properties). */
enum class RestClient { RETROFIT, SUPABASE_KT;
    companion object {
        /** "supabase-kt" memilih SDK Supabase; nilai lain (termasuk kosong) memakai Retrofit. */
        fun parse(value: String): RestClient =
            if (value.trim().equals("supabase-kt", ignoreCase = true)) SUPABASE_KT else RETROFIT
    }
}

data class RemoteConfig(
    val url: String,
    val anonKey: String,
    val restClient: RestClient = RestClient.RETROFIT
) {
    val isConfigured: Boolean get() = url.isNotBlank() && anonKey.isNotBlank()
}

/**
 * Menentukan apakah aplikasi berjalan online (Supabase) atau lokal, dan memegang komponen online.
 * Anggota tim tanpa kunci Supabase, atau saat server tidak terjangkau, otomatis memakai mode lokal.
 */
object DeventraBackend {

    private val _mode = MutableStateFlow(BackendMode.LOCAL)
    val mode: StateFlow<BackendMode> = _mode.asStateFlow()

    val config: RemoteConfig
        get() = RemoteConfig(
            BuildConfig.SUPABASE_URL,
            BuildConfig.SUPABASE_ANON_KEY,
            RestClient.parse(BuildConfig.SUPABASE_REST_CLIENT)
        )

    // Diisi saat aplikasi dibuka bila Supabase dikonfigurasi; bisa diganti versi tiruan di test.
    var remoteStore: RemoteStore? = null
    var remoteAuth: RemoteAuth? = null
    var engine: SyncEngine? = null
    var onlineSession: OnlineSession? = null

    val isOnline: Boolean get() = _mode.value == BackendMode.ONLINE

    /**
     * Scope seumur aplikasi untuk sinkronisasi dan proses yang harus selesai walau layar berganti
     * (mis. keluar akun, reset data). Main thread: data aplikasi hanya diubah dari satu thread;
     * pemanggilan jaringan Supabase berpindah thread sendiri.
     */
    val appScope: CoroutineScope by lazy { CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate) }

    private val initLock = Mutex()
    private var initialized = false

    /** Dipanggil Splash: tentukan mode sekali per proses aplikasi. */
    suspend fun ensureInitialized(): BackendMode = initLock.withLock {
        if (!initialized) {
            initialize()
            initialized = true
        }
        _mode.value
    }

    suspend fun initialize(
        config: RemoteConfig = this.config,
        reachabilityTimeoutMs: Long = 4_000
    ): BackendMode {
        val store = remoteStore
        val reachable = config.isConfigured && store != null && withTimeoutOrNull(reachabilityTimeoutMs) {
            try {
                store.isReachable()
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (failure: Exception) {
                false
            }
        } == true
        val next = if (reachable) BackendMode.ONLINE else BackendMode.LOCAL
        if (next == BackendMode.ONLINE) engine?.start()
        _mode.value = next
        return next
    }

    /** Aplikasi tampil di layar (MainActivity onStart/onStop); hanya saat itu data dimuat ulang. */
    @Volatile
    private var inForeground = false
    private var autoRefreshJob: Job? = null

    fun setForeground(visible: Boolean) {
        inForeground = visible
    }

    /** Ambil sekarang perubahan dari HP lain (mis. kode QR belum dikenal). False bila dilewati/gagal. */
    suspend fun refreshNow(): Boolean = if (isOnline) onlineSession?.refresh() ?: false else false

    /** Muat ulang berkala selama aplikasi tampil, agar data dari HP lain ikut terlihat. */
    suspend fun runAutoRefresh(intervalMs: Long = AUTO_REFRESH_MS) {
        while (true) {
            delay(intervalMs)
            if (inForeground) refreshNow()
        }
    }

    /** MainActivity onStart: langsung muat ulang, lalu berkala. */
    fun onAppVisible() {
        setForeground(true)
        // Tanpa syarat mode: saat pertama dibuka mode belum ditentukan Splash; refreshNow memeriksanya.
        appScope.launch { refreshNow() }
        if (autoRefreshJob?.isActive != true) autoRefreshJob = appScope.launch { runAutoRefresh() }
    }

    /** MainActivity onStop: berhenti memuat ulang agar tidak memakai kuota di latar belakang. */
    fun onAppHidden() {
        setForeground(false)
        autoRefreshJob?.cancel()
        autoRefreshJob = null
    }

    private const val AUTO_REFRESH_MS = 15_000L

    internal fun resetForTest() {
        inForeground = false
        autoRefreshJob?.cancel()
        autoRefreshJob = null
        engine?.stop()
        remoteStore = null
        remoteAuth = null
        engine = null
        onlineSession = null
        initialized = false
        _mode.value = BackendMode.LOCAL
    }
}
