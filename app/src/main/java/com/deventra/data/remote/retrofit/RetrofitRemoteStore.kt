package com.deventra.data.remote.retrofit

import com.deventra.data.remote.RemoteRejectedException
import com.deventra.data.remote.RemoteRows
import com.deventra.data.remote.RemoteStore
import kotlinx.serialization.json.JsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Implementasi [RemoteStore] dengan Retrofit + OkHttp, memanggil REST API Supabase (PostgREST)
 * secara langsung lewat [SupabaseRestApi].
 *
 * Aturan galat sama dengan [com.deventra.data.remote.supabase.SupabaseRemoteStore]: penolakan
 * permanen (HTTP 4xx selain 401/408/429) menjadi [RemoteRejectedException] sehingga SyncEngine
 * tidak mengulang; galat lain (jaringan, 5xx, sesi kedaluwarsa) dilempar sebagai [IOException]
 * dan dicoba ulang oleh SyncEngine.
 */
class RetrofitRemoteStore(private val api: SupabaseRestApi) : RemoteStore {

    /** Permintaan ringan ke tabel kecil; tanpa login RLS mengembalikan daftar kosong (bukan galat). */
    override suspend fun isReachable(): Boolean {
        call { api.select(table = "event_categories", limit = 1) }
        return true
    }

    override suspend fun fetchAll(table: String): List<JsonObject> {
        val rows = mutableListOf<JsonObject>()
        var offset = 0L
        while (true) {
            val page = call {
                api.select(table = table, order = "seq.desc", limit = PAGE_SIZE, offset = offset)
            }.orEmpty()
            rows += page
            if (page.size < PAGE_SIZE) return rows
            offset += PAGE_SIZE
        }
    }

    override suspend fun upsert(table: String, rows: List<JsonObject>, keyColumn: String) {
        if (rows.isEmpty()) return
        val columns = rows.flatMap { it.keys }.distinct().joinToString(",")
        call { api.upsert(table = table, onConflict = keyColumn, columns = columns, rows = rows) }
    }

    override suspend fun update(table: String, keyColumn: String, keys: List<String>, values: JsonObject) {
        if (keys.isEmpty()) return
        call { api.update(table = table, filter = mapOf(keyColumn to inFilter(keys)), values = values) }
    }

    override suspend fun delete(table: String, keyColumn: String, keys: List<String>) {
        if (keys.isEmpty()) return
        call { api.delete(table = table, filter = mapOf(keyColumn to inFilter(keys))) }
    }

    override suspend fun resetDemoData() {
        call { api.rpc("reset_demo_data") }
    }

    /** Jalankan panggilan Retrofit dan ubah status HTTP gagal menjadi exception yang dipahami SyncEngine. */
    private suspend fun <T> call(request: suspend () -> Response<T>): T? {
        val response = request()
        if (response.isSuccessful) return response.body()
        val code = response.code()
        val detail = response.errorBody()?.string().orEmpty().ifBlank { response.message() }
        val message = "HTTP $code: $detail"
        if (code in 400..499 && code !in RETRYABLE_STATUS) throw RemoteRejectedException(message)
        throw IOException(message)
    }

    companion object {
        /** Batas baris per permintaan bawaan Supabase. */
        const val PAGE_SIZE = 1_000L

        /** Sesi kedaluwarsa, timeout, dan rate limit bisa pulih sendiri: tetap dicoba ulang. */
        private val RETRYABLE_STATUS = setOf(401, 408, 429)

        /**
         * Filter PostgREST `in.("a","b")`. Setiap nilai diberi tanda kutip agar koma/kurung di dalam
         * nilai tidak memecah daftar; Retrofit meng-encode hasilnya untuk URL.
         */
        internal fun inFilter(keys: List<String>): String =
            keys.joinToString(prefix = "in.(", postfix = ")", separator = ",") { key ->
                "\"" + key.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
            }

        /**
         * Merakit Retrofit untuk proyek Supabase.
         * @param supabaseUrl `SUPABASE_URL`, mis. `https://abcd.supabase.co`
         * @param accessToken JWT sesi saat ini (null bila belum login)
         * @param client OkHttpClient dasar; test memberi client dengan server tiruan.
         */
        fun create(
            supabaseUrl: String,
            anonKey: String,
            accessToken: () -> String?,
            client: OkHttpClient = OkHttpClient()
        ): RetrofitRemoteStore {
            val http = client.newBuilder()
                // Paling depan: interceptor lain (mis. logging) sudah melihat header Supabase.
                .apply { interceptors().add(0, SupabaseHeadersInterceptor(anonKey, accessToken)) }
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()
            val retrofit = Retrofit.Builder()
                .baseUrl(supabaseUrl.trimEnd('/') + "/")
                .client(http)
                .addConverterFactory(RemoteRows.json.asConverterFactory("application/json".toMediaType()))
                .build()
            return RetrofitRemoteStore(retrofit.create(SupabaseRestApi::class.java))
        }
    }
}
