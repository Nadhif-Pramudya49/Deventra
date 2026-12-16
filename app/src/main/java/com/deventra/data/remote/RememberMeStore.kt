package com.deventra.data.remote

import android.content.Context
import androidx.core.content.edit

/** Pilihan "Ingat saya": bila mati, sesi Supabase tidak dipulihkan saat aplikasi dibuka ulang. */
interface RememberMeStore {
    var rememberMe: Boolean
}

class SharedPrefsRememberMeStore(context: Context) : RememberMeStore {
    private val prefs = context.applicationContext.getSharedPreferences("deventra_session", Context.MODE_PRIVATE)

    override var rememberMe: Boolean
        get() = prefs.getBoolean(KEY, false)
        set(value) = prefs.edit { putBoolean(KEY, value) }

    private companion object {
        const val KEY = "remember_me"
    }
}
