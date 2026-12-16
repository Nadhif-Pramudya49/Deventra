package com.deventra.core.time

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Sumber tunggal tanggal & jam Deventra: semua tanggal dihitung relatif terhadap hari ini
 * dan diformat dalam zona Asia/Jakarta (WIB) berlocale Indonesia, apa pun zona waktu perangkat.
 */
object DeventraDates {

    val zone: TimeZone = TimeZone.getTimeZone("Asia/Jakarta")
    val locale: Locale = Locale.forLanguageTag("id-ID")

    private val romanMonths = listOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII")

    fun dateTime(dayOffset: Int, hour: Int, minute: Int = 0, nowMillis: Long = System.currentTimeMillis()): String =
        format("d MMMM yyyy • HH:mm 'WIB'", epochMillis(dayOffset, hour, minute, nowMillis))

    fun date(dayOffset: Int, nowMillis: Long = System.currentTimeMillis()): String =
        format("d MMMM yyyy", shifted(dayOffset, nowMillis).timeInMillis)

    fun shortDateTime(dayOffset: Int, hour: Int, minute: Int = 0, nowMillis: Long = System.currentTimeMillis()): String =
        format("dd MMM yyyy • HH:mm 'WIB'", epochMillis(dayOffset, hour, minute, nowMillis))

    fun shortDate(dayOffset: Int, nowMillis: Long = System.currentTimeMillis()): String =
        format("dd MMM yyyy", shifted(dayOffset, nowMillis).timeInMillis)

    fun epochMillis(dayOffset: Int, hour: Int, minute: Int = 0, nowMillis: Long = System.currentTimeMillis()): Long =
        shifted(dayOffset, nowMillis).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    fun nowDateTime(nowMillis: Long = System.currentTimeMillis()): String =
        format("d MMMM yyyy • HH:mm 'WIB'", nowMillis)

    fun nowShortDateTime(nowMillis: Long = System.currentTimeMillis()): String =
        format("dd MMM yyyy • HH:mm 'WIB'", nowMillis)

    fun nowTime(nowMillis: Long = System.currentTimeMillis()): String = format("HH:mm 'WIB'", nowMillis)

    fun currentYear(nowMillis: Long = System.currentTimeMillis()): Int = calendarAt(nowMillis).get(Calendar.YEAR)

    fun yearOf(dayOffset: Int, nowMillis: Long = System.currentTimeMillis()): Int =
        shifted(dayOffset, nowMillis).get(Calendar.YEAR)

    fun romanMonth(dayOffset: Int, nowMillis: Long = System.currentTimeMillis()): String =
        romanMonths[shifted(dayOffset, nowMillis).get(Calendar.MONTH)]

    /** Tahun akademik UII berganti pada bulan Agustus. */
    fun academicYear(nowMillis: Long = System.currentTimeMillis()): String {
        val calendar = calendarAt(nowMillis)
        val year = calendar.get(Calendar.YEAR)
        val startYear = if (calendar.get(Calendar.MONTH) >= Calendar.AUGUST) year else year - 1
        return "$startYear/${startYear + 1}"
    }

    private fun calendarAt(millis: Long): Calendar =
        Calendar.getInstance(zone, locale).apply { timeInMillis = millis }

    private fun shifted(dayOffset: Int, nowMillis: Long): Calendar =
        calendarAt(nowMillis).apply { add(Calendar.DAY_OF_YEAR, dayOffset) }

    private fun format(pattern: String, millis: Long): String =
        SimpleDateFormat(pattern, locale).apply { timeZone = zone }.format(Date(millis))
}
