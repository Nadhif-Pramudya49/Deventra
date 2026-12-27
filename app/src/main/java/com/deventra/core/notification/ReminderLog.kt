package com.deventra.core.notification

import android.content.Context

/**
 * Catatan tiket yang pengingatnya sudah tampil (SharedPreferences), supaya pengingat yang sama
 * tidak muncul lagi saat aplikasi dibuka ulang dalam satu jam sebelum acara.
 */
object ReminderLog {
    private const val PREFS = "deventra_reminders"
    private const val KEY = "reminded_ticket_ids"

    fun remindedTicketIds(context: Context): Set<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getStringSet(KEY, emptySet()).orEmpty()

    fun markReminded(context: Context, ticketId: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val updated = prefs.getStringSet(KEY, emptySet()).orEmpty() + ticketId
        prefs.edit().putStringSet(KEY, updated).apply()
    }
}
