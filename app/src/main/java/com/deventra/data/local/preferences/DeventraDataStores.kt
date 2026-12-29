package com.deventra.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import java.io.IOException

/*
 * Berkas DataStore Preferences milik Deventra (M21). Setiap berkas hanya boleh punya satu objek
 * DataStore per proses, jadi semuanya dibuat lewat delegate `preferencesDataStore` di sini.
 *
 * Nama berkas sengaja sama dengan nama SharedPreferences lama: [SharedPreferencesMigration]
 * menyalin isi lama (pilihan "Ingat saya", daftar pengingat terkirim) satu kali, lalu menghapusnya,
 * sehingga pengguna yang memperbarui aplikasi tidak kehilangan pengaturannya.
 */

private const val SESSION_FILE = "deventra_session"
private const val REMINDER_FILE = "deventra_reminders"
private const val UI_FILE = "deventra_ui"

/** Preferensi sesi: pilihan "Ingat saya". */
internal val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = SESSION_FILE,
    produceMigrations = { context -> listOf(SharedPreferencesMigration(context, SESSION_FILE)) }
)

/** Catatan tiket yang pengingatnya sudah tampil. */
internal val Context.reminderDataStore: DataStore<Preferences> by preferencesDataStore(
    name = REMINDER_FILE,
    produceMigrations = { context -> listOf(SharedPreferencesMigration(context, REMINDER_FILE)) }
)

/** Preferensi tampilan, mis. mode Daftar/Grid di layar Jelajahi. */
internal val Context.uiDataStore: DataStore<Preferences> by preferencesDataStore(name = UI_FILE)

/**
 * Isi DataStore yang tahan berkas rusak: galat baca disk (IOException) diganti preferensi kosong
 * sehingga aplikasi memakai nilai bawaan, bukan crash. Galat lain tetap dilempar.
 */
internal fun DataStore<Preferences>.safeData(): Flow<Preferences> = data.catch { failure ->
    if (failure is IOException) emit(emptyPreferences()) else throw failure
}
