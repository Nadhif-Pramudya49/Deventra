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

    /**
     * Ubah hanya kolom [values] pada baris [keys] yang sudah ada. Kolom lain (mungkin baru diubah HP
     * lain) tidak tersentuh; baris yang sudah tidak ada dilewati, tidak dibuat ulang.
     */
    suspend fun update(table: String, keyColumn: String, keys: List<String>, values: JsonObject)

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

    /** True bila sesi Auth (JWT) masih aktif di klien untuk mengirim permintaan terautentikasi. */
    fun hasActiveSession(): Boolean = true
}

/** Kolom yang berubah pada satu baris yang sudah ada di server. */
data class RowUpdate(val key: String, val values: JsonObject)

/**
 * Perubahan satu tabel yang perlu dikirim: baris baru (utuh), kolom yang berubah pada baris lama,
 * dan kunci baris yang dihapus. Hanya mengirim kolom yang berubah mencegah HP dengan data lama
 * menimpa kolom lain yang baru diubah HP lain (mis. peran yang baru disetujui Admin).
 */
data class SyncDiff(val inserts: List<JsonObject>, val updates: List<RowUpdate>, val deletes: List<String>) {
    val isEmpty: Boolean get() = inserts.isEmpty() && updates.isEmpty() && deletes.isEmpty()
}

/** [serverManagedColumns]: kolom yang dihitung server (mis. jumlah pendaftar); tidak dikirim untuk baris lama. */
fun computeSyncDiff(
    previous: Map<String, JsonObject>,
    current: Map<String, JsonObject>,
    serverManagedColumns: Set<String> = emptySet()
): SyncDiff = SyncDiff(
    inserts = current.filterKeys { it !in previous }.values.toList(),
    updates = current.mapNotNull { (key, row) ->
        val before = previous[key] ?: return@mapNotNull null
        val changed = row.filter { (column, value) -> column !in serverManagedColumns && before[column] != value }
        if (changed.isEmpty()) null else RowUpdate(key, JsonObject(changed))
    },
    deletes = previous.keys.filterNot { it in current }
)
