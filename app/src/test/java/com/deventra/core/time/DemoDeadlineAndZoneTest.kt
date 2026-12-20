package com.deventra.core.time

import com.deventra.data.model.DemoEventRepository
import com.deventra.data.model.EventDateFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

class DemoDeadlineAndZoneTest {

    @Test
    fun `acara demo hari ini tetap bisa didaftar sampai malam`() {
        val events = DemoEventRepository.allActiveEvents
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
