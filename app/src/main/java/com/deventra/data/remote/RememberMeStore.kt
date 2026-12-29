package com.deventra.data.remote

/**
 * Pilihan "Ingat saya": bila mati, sesi Supabase tidak dipulihkan saat aplikasi dibuka ulang.
 * Fungsinya `suspend` karena penyimpanan nyatanya (DataStore) membaca/menulis disk secara asinkron.
 * Implementasi aplikasi: [com.deventra.data.local.preferences.DataStoreRememberMeStore].
 */
interface RememberMeStore {
    suspend fun isRemembered(): Boolean
    suspend fun setRemembered(remember: Boolean)
}
