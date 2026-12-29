package com.deventra.data.remote.retrofit

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Menambahkan header wajib Supabase ke setiap permintaan Retrofit:
 * - `apikey`: kunci anon (publishable) proyek;
 * - `Authorization: Bearer <token>`: JWT sesi pengguna yang sedang login (dari Supabase Auth),
 *   atau kunci anon bila belum ada sesi. Aturan RLS di server memakai token ini.
 *
 * Token dibaca ulang tiap permintaan ([accessToken]) sehingga token yang diperbarui otomatis
 * oleh Supabase Auth langsung terpakai.
 */
class SupabaseHeadersInterceptor(
    private val anonKey: String,
    private val accessToken: () -> String?
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val bearer = accessToken()?.takeIf { it.isNotBlank() } ?: anonKey
        val request = chain.request().newBuilder()
            .header("apikey", anonKey)
            .header("Authorization", "Bearer $bearer")
            .header("Accept", "application/json")
            .build()
        return chain.proceed(request)
    }
}
