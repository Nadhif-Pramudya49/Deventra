package com.deventra.data.local.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.deventra.data.remote.RememberMeStore
import kotlinx.coroutines.flow.first

/**
 * Pilihan "Ingat saya" disimpan di DataStore Preferences (berkas `deventra_session`).
 * Dibaca saat aplikasi dibuka untuk memutuskan apakah sesi Supabase dipulihkan.
 */
class DataStoreRememberMeStore(private val dataStore: DataStore<Preferences>) : RememberMeStore {

    override suspend fun isRemembered(): Boolean = dataStore.safeData().first()[KEY_REMEMBER_ME] ?: false

    override suspend fun setRemembered(remember: Boolean) {
        dataStore.edit { prefs -> prefs[KEY_REMEMBER_ME] = remember }
    }

    private companion object {
        /** Nama kunci sama dengan versi SharedPreferences agar ikut terbawa migrasi. */
        val KEY_REMEMBER_ME = booleanPreferencesKey("remember_me")
    }
}
