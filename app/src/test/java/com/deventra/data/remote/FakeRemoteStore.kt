package com.deventra.data.remote

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.IOException

/** Server tiruan di memori: mencatat panggilan dan bisa disetel gagal/tak terjangkau. */
class FakeRemoteStore : RemoteStore {
    val tables = mutableMapOf<String, LinkedHashMap<String, JsonObject>>()
    val calls = mutableListOf<String>()
    var reachable = true
    var reachableDelayMs = 0L
    var fetchDelayMs = 0L
    var failNextCalls = 0
    /** Penolakan permanen (mis. kolom tidak ada di server): mengulang tidak akan berhasil. */
    var rejectNextCalls = 0
    private val keyColumns = mutableMapOf<String, String>()

    /** Opsional: catatan bersama dengan FakeRemoteAuth untuk memeriksa urutan kirim vs keluar. */
    var sharedLog: MutableList<String>? = null

    fun rows(table: String): List<JsonObject> = tables[table]?.values?.toList().orEmpty()

    private fun maybeFail(call: String) {
        calls += call
        sharedLog?.add(call)
        if (rejectNextCalls > 0) {
            rejectNextCalls--
            throw RemoteRejectedException("Ditolak server (simulasi)")
        }
        if (failNextCalls > 0) {
            failNextCalls--
            throw IOException("Jaringan terputus (simulasi)")
        }
    }

    override suspend fun isReachable(): Boolean {
        if (reachableDelayMs > 0) kotlinx.coroutines.delay(reachableDelayMs)
        calls += "reachable"
        return reachable
    }

    override suspend fun fetchAll(table: String): List<JsonObject> {
        if (fetchDelayMs > 0) kotlinx.coroutines.delay(fetchDelayMs)
        maybeFail("fetch:$table")
        // Seperti Supabase (order by seq desc): baris yang paling akhir disisipkan muncul pertama;
        // memperbarui baris lama tidak mengubah posisinya.
        return rows(table).asReversed()
    }

    override suspend fun upsert(table: String, rows: List<JsonObject>, keyColumn: String) {
        maybeFail("upsert:$table:${rows.size}")
        keyColumns[table] = keyColumn
        val target = tables.getOrPut(table) { LinkedHashMap() }
        rows.forEach { target[it.getValue(keyColumn).jsonPrimitive.content] = it }
    }

    override suspend fun delete(table: String, keyColumn: String, keys: List<String>) {
        maybeFail("delete:$table:${keys.joinToString(",")}")
        keys.forEach { tables[table]?.remove(it) }
    }

    override suspend fun resetDemoData() {
        maybeFail("reset")
        tables.clear()
    }
}
