package com.deventra.core.time

import com.deventra.data.model.EventItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Helper penjadwalan & validasi batas waktu pendaftaran acara UII.
 */
object EventDeadlineValidator {

    private val indonesianLocale: Locale = Locale.forLanguageTag("id-ID")

    fun formatDateDisplay(epochMillis: Long): String {
        val formatter = SimpleDateFormat("dd MMMM yyyy", indonesianLocale)
        return formatter.format(Date(epochMillis))
    }

    /**
     * Awal hari acara (00:00 waktu HP) dari teks jadwal seperti "19 Desember 2026 • 08:30 WIB".
     * Null bila teksnya tidak berformat tanggal.
     */
    fun eventDayStartMillis(dateTime: String): Long? {
        val dateText = dateTime.substringBefore("•").trim()
        val parsed = runCatching {
            SimpleDateFormat("d MMMM yyyy", indonesianLocale).apply { isLenient = false }.parse(dateText)
        }.getOrNull() ?: return null
        return Calendar.getInstance().apply {
            time = parsed
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun formatTimeWib(hourOfDay: Int, minute: Int): String {
        return String.format(Locale.US, "%02d:%02d WIB", hourOfDay.coerceIn(0, 23), minute.coerceIn(0, 59))
    }

    fun endOfDayMillis(utcDateMillis: Long): Long {
        val utcCal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcDateMillis
        }
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
            set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
    }

    fun futureDateMillis(daysFromNow: Int, nowMillis: Long = System.currentTimeMillis()): Long {
        return Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, daysFromNow)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun isDeadlineValidForEventDate(eventDateMillis: Long, deadlineMillis: Long): Boolean {
        return deadlineMillis <= eventDateMillis
    }

    fun isRegistrationDeadlinePassed(
        event: EventItem,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        val explicitMillis = event.registrationDeadlineEpochMillis ?: return false
        return nowMillis > explicitMillis
    }
}
