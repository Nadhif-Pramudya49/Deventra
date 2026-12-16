package com.deventra.data.remote

import kotlinx.serialization.json.JsonObject

/** Akses tabel di server. Implementasi nyata memakai Supabase; test memakai versi di memori. */
interface RemoteStore {
    /** Pemeriksaan ringan apakah server bisa dijangkau dan dikonfigurasi dengan benar. */
    suspend fun isReachable(): Boolean

    /**
     * Semua baris tabel, yang paling akhir disisipkan lebih dulu (di Supabase: `order by seq desc`).
     * Karena aplikasi menaruh data terbaru di depan daftar dan mengirimnya dari belakang, urutan
     * daftar tetap sama setelah dimuat ulang.
     */
    suspend fun fetchAll(table: String): List<JsonObject>

    suspend fun upsert(table: String, rows: List<JsonObject>, keyColumn: String)

    suspend fun delete(table: String, keyColumn: String, keys: List<String>)

    /** Kosongkan data demo di server (RPC reset_demo_data, hanya untuk Admin). */
    suspend fun resetDemoData()
}

/**
 * Server menolak permintaan secara permanen (mis. kolom/tabel tidak ada, akses ditolak, RPC
 * melempar galat): mengulang tidak akan berhasil. Galat lain dianggap gangguan jaringan sementara.
 */
class RemoteRejectedException(message: String, cause: Throwable? = null) : Exception(message, cause)

sealed interface RemoteAuthResult {
    data class Success(val email: String) : RemoteAuthResult
    data class Failure(val message: String) : RemoteAuthResult
}

/** Autentikasi di server (Supabase Auth). */
interface RemoteAuth {
    suspend fun signIn(email: String, password: String): RemoteAuthResult
    suspend fun signUp(email: String, password: String): RemoteAuthResult
    suspend fun signOut()
    suspend fun updatePassword(newPassword: String): RemoteAuthResult
    suspend fun sendPasswordReset(email: String): Boolean

    /** Email sesi yang tersimpan di perangkat, atau null bila tidak ada sesi. */
    suspend fun restoredSessionEmail(): String?
}

/** Perubahan satu tabel yang perlu dikirim: baris baru/berubah, dan kunci baris yang dihapus. */
data class SyncDiff(val upserts: List<JsonObject>, val deletes: List<String>) {
    val isEmpty: Boolean get() = upserts.isEmpty() && deletes.isEmpty()
}

fun computeSyncDiff(previous: Map<String, JsonObject>, current: Map<String, JsonObject>): SyncDiff =
    SyncDiff(
        upserts = current.filter { (key, row) -> previous[key] != row }.values.toList(),
        deletes = previous.keys.filterNot { it in current }
    )
