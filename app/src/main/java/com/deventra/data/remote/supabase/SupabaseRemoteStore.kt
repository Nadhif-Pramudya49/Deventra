package com.deventra.data.remote.supabase

import com.deventra.data.remote.RemoteStore
import com.deventra.data.remote.RemoteRejectedException
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.JsonObject

/**
 * Tabel Supabase lewat PostgREST. Gangguan jaringan dilempar apa adanya agar SyncEngine mencoba
 * ulang; penolakan permanen (4xx selain 401/408/429) menjadi [RemoteRejectedException].
 */
class SupabaseRemoteStore(private val client: SupabaseClient) : RemoteStore {

    /**
     * Permintaan ringan ke tabel kecil. Tanpa login, RLS mengembalikan daftar kosong (bukan galat),
     * jadi berhasil = server terjangkau dan kunci benar; galat jaringan/kunci salah = tidak.
     */
    override suspend fun isReachable(): Boolean {
        rejectionsAsPermanent { client.from("event_categories").select { limit(1) } }
        return true
    }

    override suspend fun fetchAll(table: String): List<JsonObject> {
        val rows = mutableListOf<JsonObject>()
        var from = 0L
        while (true) {
            val page = rejectionsAsPermanent {
                client.from(table)
                    .select {
                        order("seq", Order.DESCENDING)
                        range(from, from + PAGE_SIZE - 1)
                    }
                    .decodeList<JsonObject>()
            }
            rows += page
            if (page.size < PAGE_SIZE) return rows
            from += PAGE_SIZE
        }
    }

    override suspend fun upsert(table: String, rows: List<JsonObject>, keyColumn: String) {
        if (rows.isEmpty()) return
        rejectionsAsPermanent { client.from(table).upsert(rows) { onConflict = keyColumn } }
    }

    override suspend fun update(table: String, keyColumn: String, keys: List<String>, values: JsonObject) {
        if (keys.isEmpty()) return
        rejectionsAsPermanent { client.from(table).update(values) { filter { isIn(keyColumn, keys) } } }
    }

    override suspend fun delete(table: String, keyColumn: String, keys: List<String>) {
        if (keys.isEmpty()) return
        rejectionsAsPermanent { client.from(table).delete { filter { isIn(keyColumn, keys) } } }
    }

    override suspend fun resetDemoData() {
        rejectionsAsPermanent { client.postgrest.rpc("reset_demo_data") }
    }

    private inline fun <T> rejectionsAsPermanent(block: () -> T): T = try {
        block()
    } catch (rejected: RestException) {
        if (rejected.statusCode in 400..499 && rejected.statusCode !in RETRYABLE_STATUS) {
            throw RemoteRejectedException(rejected.error, rejected)
        }
        throw rejected
    }

    private companion object {
        /** Batas baris per permintaan bawaan Supabase. */
        const val PAGE_SIZE = 1_000L
        /** Sesi kedaluwarsa, timeout, dan rate limit bisa pulih sendiri: tetap dicoba ulang. */
        val RETRYABLE_STATUS = setOf(401, 408, 429)
    }
}
