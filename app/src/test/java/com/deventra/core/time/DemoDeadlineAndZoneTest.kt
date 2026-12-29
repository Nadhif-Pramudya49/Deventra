package com.deventra.core.time

import com.deventra.data.model.DemoEventRepository
import com.deventra.data.model.EventDateFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class DemoDeadlineAndZoneTest {

    @Test
    fun `acara demo hari ini tetap bisa didaftar sampai malam`() {
        // Acara asli UII bertanggal tetap diuji terpisah: setelah jadwalnya lewat, pendaftaran memang tutup.
        val events = DemoEventRepository.allActiveEvents.filterNot { it.id in fixedDateIds }
        listOf(9, 14, 16, 19, 23).forEach { hour ->
            val now = DeventraDates.epochMillis(0, hour)
            events.forEach { event ->
                assertFalse(
                    "${event.id} tertutup pukul $hour:00 (${event.registrationDeadline})",
                    EventDeadlineValidator.isRegistrationDeadlinePassed(event, now)
                )
            }
        }
    }

    /** Acara asli UII dengan tanggal tetap (sama dengan DemoDataFreshnessTest). */
    private val fixedDateIds = setOf("evt-upcoming-03", "evt-upcoming-04", "evt-upcoming-05")

    /** Waktu WIB tertentu, tidak bergantung pada tanggal saat test dijalankan. */
    private fun wib(year: Int, month: Int, day: Int, hour: Int, minute: Int = 0): Long =
        Calendar.getInstance(DeventraDates.zone).apply {
            clear()
            set(year, month, day, hour, minute)
        }.timeInMillis

    @Test
    fun `acara bertanggal tetap tutup tepat setelah batas pendaftarannya`() {
        val cases = mapOf(
            "evt-upcoming-03" to wib(2027, Calendar.JANUARY, 3, 23, 59),
            "evt-upcoming-04" to wib(2026, Calendar.DECEMBER, 28, 23, 59),
            "evt-upcoming-05" to wib(2027, Calendar.JANUARY, 6, 23, 59)
        )
        assertEquals(fixedDateIds, cases.keys)
        cases.forEach { (id, deadline) ->
            val event = DemoEventRepository.findById(id)!!
            assertFalse("$id harus masih buka sejam sebelum batas", EventDeadlineValidator.isRegistrationDeadlinePassed(event, deadline - 3_600_000))
            assertFalse("$id harus masih buka tepat pukul 23:59", EventDeadlineValidator.isRegistrationDeadlinePassed(event, deadline))
            assertTrue("$id harus tutup keesokan harinya", EventDeadlineValidator.isRegistrationDeadlinePassed(event, deadline + 3_600_000))
        }
    }

    private fun <T> inZone(id: String, block: () -> T): T {
        val original = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone(id))
        return try { block() } finally { TimeZone.setDefault(original) }
    }

    @Test
    fun `batas pendaftaran dan hari acara sama di HP WIB WITA WIT`() {
        val event = DemoEventRepository.findById("evt-upcoming-03")!!
        val zones = listOf("Asia/Jakarta", "Asia/Makassar", "Asia/Jayapura", "UTC")
        val deadlines = zones.map { inZone(it) { EventDeadlineValidator.registrationDeadlineMillis(event) } }
        val days = zones.map { inZone(it) { EventDeadlineValidator.eventDayStartMillis(event.dateTime) } }
        assertEquals(1, deadlines.toSet().size)
        assertEquals(1, days.toSet().size)
    }

    @Test
    fun `filter Hari Ini benar di HP WITA`() {
        val now = DeventraDates.epochMillis(0, 10)
        val event = DemoEventRepository.findById("evt-upcoming-04")!!.copy(
            dateTime = DeventraDates.dateTime(0, 15),
            dateBucket = EventDateFilter.BULAN_INI
        )
        inZone("Asia/Makassar") {
            assertTrue(EventDeadlineValidator.matchesDateFilter(event, EventDateFilter.HARI_INI, now))
            assertTrue(EventDeadlineValidator.matchesDateFilter(event, EventDateFilter.MINGGU_INI, now))
        }
    }
}
