package com.deventra.core.time

import com.deventra.data.model.EventDateFilter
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
     * Awal hari acara (00:00 WIB) dari teks jadwal seperti "19 Desember 2026 • 08:30 WIB".
     * Null bila teksnya tidak berformat tanggal.
     */
    fun eventDayStartMillis(dateTime: String): Long? {
        val dateText = dateTime.substringBefore("•").trim()
        val parsed = runCatching {
            SimpleDateFormat("d MMMM yyyy", indonesianLocale).apply {
                isLenient = false
                // Jadwal acara selalu dalam WIB, apa pun zona waktu HP (WITA/WIT tidak boleh bergeser sehari).
                timeZone = com.deventra.core.time.DeventraDates.zone
            }.parse(dateText)
        }.getOrNull() ?: return null
        return Calendar.getInstance(com.deventra.core.time.DeventraDates.zone, indonesianLocale).apply {
            time = parsed
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    /**
     * Waktu mulai acara (tanggal + jam pertama, WIB) dari teks seperti
     * "4 Januari 2027 • 08:30 WIB - 12:00 WIB". Bila jam tidak terbaca, dipakai awal hari.
     */
    fun eventStartMillis(dateTime: String): Long? {
        return parseDateTimeMillis(dateTime, endOfDayIfNoTime = false)
    }

    /**
     * Batas pendaftaran efektif: pakai nilai eksplisit bila ada, jika tidak baca teks
     * "20 Desember 2026 • 12:00 WIB" (tanpa jam = akhir hari). Null bila teks tidak terbaca.
     */
    fun registrationDeadlineMillis(event: EventItem): Long? {
        return event.registrationDeadlineEpochMillis
            ?: parseDateTimeMillis(event.registrationDeadline, endOfDayIfNoTime = true)
    }

    private fun parseDateTimeMillis(text: String, endOfDayIfNoTime: Boolean): Long? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return null
        val dateText = trimmed.substringBefore("•").trim()
        val parsedDate = runCatching {
            SimpleDateFormat("d MMMM yyyy", indonesianLocale).apply {
                isLenient = false
                // Jadwal acara selalu dalam WIB, apa pun zona waktu HP (WITA/WIT tidak boleh bergeser sehari).
                timeZone = com.deventra.core.time.DeventraDates.zone
            }.parse(dateText)
        }.getOrNull() ?: return null
        val timeMatch = Regex("(\\d{1,2}):(\\d{2})").find(trimmed.substringAfter("•", ""))
        return Calendar.getInstance(com.deventra.core.time.DeventraDates.zone, indonesianLocale).apply {
            time = parsedDate
            if (timeMatch != null) {
                set(Calendar.HOUR_OF_DAY, timeMatch.groupValues[1].toInt().coerceIn(0, 23))
                set(Calendar.MINUTE, timeMatch.groupValues[2].toInt().coerceIn(0, 59))
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            } else if (endOfDayIfNoTime) {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            } else {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }.timeInMillis
    }

    /**
     * Cocokkan jadwal acara dengan filter tanggal memakai tanggal sebenarnya, sehingga tetap benar saat
     * hari berganti atau jadwal diubah panitia. Acara demo berpenanda HARI_INI dan jadwal yang tidak
     * terbaca tanggalnya memakai penandanya.
     */
    fun matchesDateFilter(
        event: EventItem,
        filter: EventDateFilter,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (filter == EventDateFilter.SEMUA || event.dateBucket == EventDateFilter.HARI_INI) return true
        val eventDay = eventDayStartMillis(event.dateTime)
            ?: return filter == EventDateFilter.BULAN_INI || event.dateBucket == filter
        val today = Calendar.getInstance(com.deventra.core.time.DeventraDates.zone, indonesianLocale).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val day = Calendar.getInstance(com.deventra.core.time.DeventraDates.zone, indonesianLocale).apply { timeInMillis = eventDay }
        return when (filter) {
            EventDateFilter.SEMUA -> true
            EventDateFilter.HARI_INI -> eventDay == today.timeInMillis
            EventDateFilter.MINGGU_INI -> {
                val weekEnd = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 7) }
                eventDay >= today.timeInMillis && eventDay < weekEnd.timeInMillis
            }
            EventDateFilter.BULAN_INI -> day.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                day.get(Calendar.MONTH) == today.get(Calendar.MONTH)
        }
    }

    fun formatTimeWib(hourOfDay: Int, minute: Int): String {
        return String.format(Locale.US, "%02d:%02d WIB", hourOfDay.coerceIn(0, 23), minute.coerceIn(0, 59))
    }

    fun endOfDayMillis(utcDateMillis: Long): Long {
        val utcCal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcDateMillis
        }
        return Calendar.getInstance(com.deventra.core.time.DeventraDates.zone, indonesianLocale).apply {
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
        val deadlineMillis = registrationDeadlineMillis(event) ?: return false
        return nowMillis > deadlineMillis
    }
}
