package com.deventra.core.notification

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.deventra.data.local.preferences.reminderDataStore
import com.deventra.data.local.preferences.safeData
import kotlinx.coroutines.flow.first

/**
 * Catatan tiket yang pengingatnya sudah tampil (DataStore Preferences, berkas `deventra_reminders`),
 * supaya pengingat yang sama tidak muncul lagi saat aplikasi dibuka ulang dalam satu jam sebelum acara.
 */
object ReminderLog {
    /** Nama kunci sama dengan versi SharedPreferences agar ikut terbawa migrasi. */
    private val KEY_REMINDED = stringSetPreferencesKey("reminded_ticket_ids")

    suspend fun remindedTicketIds(context: Context): Set<String> =
        context.reminderDataStore.safeData().first()[KEY_REMINDED].orEmpty()

    suspend fun markReminded(context: Context, ticketId: String) {
        context.reminderDataStore.edit { prefs ->
            prefs[KEY_REMINDED] = prefs[KEY_REMINDED].orEmpty() + ticketId
        }
    }
}
