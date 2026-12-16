package com.deventra.data.remote.supabase

import android.content.Context
import com.deventra.data.remote.DeventraBackend
import com.deventra.data.remote.OnlineSession
import com.deventra.data.remote.RemoteRows
import com.deventra.data.remote.SharedPrefsRememberMeStore
import com.deventra.data.remote.SyncEngine
import com.deventra.data.remote.SyncTables
import io.github.jan.supabase.auth.Auth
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
        val store = SupabaseRemoteStore(client)
        val auth = SupabaseRemoteAuth(client)
        val engine = SyncEngine(store, SyncTables.all(), DeventraBackend.appScope)

        DeventraBackend.remoteStore = store
        DeventraBackend.remoteAuth = auth
        DeventraBackend.engine = engine
        DeventraBackend.onlineSession = OnlineSession(auth, engine, SharedPrefsRememberMeStore(context))
    }
}
