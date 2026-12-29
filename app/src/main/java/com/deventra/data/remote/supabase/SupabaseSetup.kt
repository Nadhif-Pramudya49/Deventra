package com.deventra.data.remote.supabase

import android.content.Context
import com.deventra.data.local.preferences.DataStoreRememberMeStore
import com.deventra.data.local.preferences.sessionDataStore
import com.deventra.data.remote.DeventraBackend
import com.deventra.data.remote.OnlineSession
import com.deventra.data.remote.RemoteRows
import com.deventra.data.remote.RemoteStore
import com.deventra.data.remote.RestClient
import com.deventra.data.remote.SyncEngine
import com.deventra.data.remote.SyncTables
import com.deventra.data.remote.retrofit.RetrofitRemoteStore
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.serializer.KotlinXSerializer

/** Menyiapkan komponen online bila kunci Supabase ada di local.properties; tanpa kunci tidak melakukan apa pun. */
object SupabaseSetup {

    fun install(context: Context) {
        val config = DeventraBackend.config
        if (!config.isConfigured || DeventraBackend.remoteStore != null) return

        val client = createSupabaseClient(supabaseUrl = config.url, supabaseKey = config.anonKey) {
            defaultSerializer = KotlinXSerializer(RemoteRows.json)
            install(Auth)
            install(Postgrest)
        }
        // Tabel dibaca/ditulis lewat Retrofit (bawaan) atau SDK supabase-kt; login tetap lewat supabase-kt
        // karena SDK itu yang menyimpan dan memperbarui token sesi (JWT).
        val store: RemoteStore = when (config.restClient) {
            RestClient.RETROFIT -> RetrofitRemoteStore.create(
                supabaseUrl = config.url,
                anonKey = config.anonKey,
                accessToken = { client.auth.currentSessionOrNull()?.accessToken }
            )
            RestClient.SUPABASE_KT -> SupabaseRemoteStore(client)
        }
        val auth = SupabaseRemoteAuth(client)
        val engine = SyncEngine(store, SyncTables.all(), DeventraBackend.appScope)

        DeventraBackend.remoteStore = store
        DeventraBackend.remoteAuth = auth
        DeventraBackend.engine = engine
        DeventraBackend.onlineSession = OnlineSession(auth, engine, DataStoreRememberMeStore(context.applicationContext.sessionDataStore))
    }
}
