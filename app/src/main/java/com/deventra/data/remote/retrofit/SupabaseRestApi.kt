package com.deventra.data.remote.retrofit

import kotlinx.serialization.json.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.QueryMap

/**
 * Endpoint REST Supabase (PostgREST) yang dipakai Deventra, dalam bentuk interface Retrofit.
 * Base URL: `SUPABASE_URL/` dari local.properties. Header `apikey` dan `Authorization` ditambahkan
 * oleh [SupabaseHeadersInterceptor]. Body/response JSON diubah lewat kotlinx-serialization.
 *
 * Filter PostgREST ditulis sebagai query: `id=in.("a","b")`, `order=seq.desc`, `limit`, `offset`.
 */
interface SupabaseRestApi {

    /** GET `/rest/v1/{table}`: baca baris tabel, terbaru dulu, per halaman. */
    @GET("rest/v1/{table}")
    suspend fun select(
        @Path("table") table: String,
        @Query("select") select: String = "*",
        @Query("order") order: String? = null,
        @Query("limit") limit: Long? = null,
        @Query("offset") offset: Long? = null
    ): Response<List<JsonObject>>

    /**
     * POST `/rest/v1/{table}?on_conflict=key`: sisipkan baris; baris dengan kunci sama ditimpa
     * (upsert). `columns` = gabungan semua kolom, agar kolom yang tidak dikirim diisi null/bawaan.
     */
    @POST("rest/v1/{table}")
    suspend fun upsert(
        @Path("table") table: String,
        @Query("on_conflict") onConflict: String,
        @Query("columns") columns: String,
        @Body rows: List<JsonObject>,
        @Header("Prefer") prefer: String = "resolution=merge-duplicates,return=minimal"
    ): Response<Unit>

    /** PATCH `/rest/v1/{table}?key=in.(...)`: ubah hanya kolom di [values] pada baris terpilih. */
    @PATCH("rest/v1/{table}")
    suspend fun update(
        @Path("table") table: String,
        @QueryMap filter: Map<String, String>,
        @Body values: JsonObject,
        @Header("Prefer") prefer: String = "return=minimal"
    ): Response<Unit>

    /** DELETE `/rest/v1/{table}?key=in.(...)`. */
    @DELETE("rest/v1/{table}")
    suspend fun delete(
        @Path("table") table: String,
        @QueryMap filter: Map<String, String>,
        @Header("Prefer") prefer: String = "return=minimal"
    ): Response<Unit>

    /** POST `/rest/v1/rpc/{function}`: panggil fungsi Postgres (mis. `reset_demo_data`). */
    @POST("rest/v1/rpc/{function}")
    suspend fun rpc(
        @Path("function") function: String,
        @Body args: JsonObject = JsonObject(emptyMap())
    ): Response<Unit>
}
