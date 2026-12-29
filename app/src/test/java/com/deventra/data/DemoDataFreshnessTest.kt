package com.deventra.data

import com.deventra.core.time.DeventraDates
import com.deventra.data.model.DemoEventRepository
import com.deventra.data.model.DemoUpcomingEvents
import com.deventra.data.model.EventDateFilter
import com.deventra.data.model.EventItem
import com.deventra.data.repository.ParticipantEventRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.concurrent.TimeUnit

class DemoDataFreshnessTest {

    private fun dayOf(text: String): Long? {
        val datePart = text.substringBefore(" •").trim()
        if (datePart.startsWith("Hari Ini")) return null
        val parser = SimpleDateFormat("d MMMM yyyy", DeventraDates.locale).apply { timeZone = DeventraDates.zone }
        return parser.parse(datePart)!!.time
    }

    private fun today(): Long = Calendar.getInstance(DeventraDates.zone).apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private fun daysFromToday(text: String): Long? =
        dayOf(text)?.let { TimeUnit.MILLISECONDS.toDays(it - today()) }

    /** Acara asli UII dengan tanggal tetap, tidak mengikuti hari ini. */
    private val fixedDateIds = setOf("evt-upcoming-03", "evt-upcoming-04", "evt-upcoming-05")

    /** Acara yang tidak bertanggal hari ini: tanggal tetap UII dan 50 acara demo yang mulai besok. */
    private val notTodayIds = fixedDateIds + DemoUpcomingEvents.events.map { it.id }

    private val upcoming: List<EventItem>
        get() = with(DemoEventRepository) {
            listOf(featuredEvent) + upcomingEvents + popularEvents + recommendedEvents + exploreAdditionalEvents
        }.filterNot { it.id == "evt-explore-04" || it.id in notTodayIds }

    @Test
    fun `acara aktif bertanggal hari ini dan masuk filter Hari Ini`() {
        upcoming.forEach { event ->
            assertEquals("${event.id} harus hari ini: ${event.dateTime}", 0L, daysFromToday(event.dateTime))
            assertEquals(event.id, EventDateFilter.HARI_INI, event.dateBucket)
        }
    }

    @Test
    fun `tidak ada data seed yang melewati hari ini`() {
        ParticipantEventRepository.resetToSeed()
        val dates = DemoEventRepository.allOrganizerSeedEvents.filterNot { it.id in notTodayIds }.flatMap { listOf(it.dateTime, it.registrationDeadline) } +
            ParticipantEventRepository.tickets.value.flatMap { listOf(it.eventDateTime, it.registeredAt) } +
            ParticipantEventRepository.certificates.value.map { it.issueDate } +
            ParticipantEventRepository.activityHistory.value.map { it.eventDate }
        dates.forEach { text ->
            val days = daysFromToday(text) ?: return@forEach
            assertTrue("Melewati hari ini: $text", days <= 0)
        }
    }

    @Test
    fun `acara UII bertanggal tetap sesuai jadwalnya`() {
        val dates = fixedDateIds.map { DemoEventRepository.findById(it)!!.dateTime.substringBefore(" •") }
        assertEquals(listOf("4 Januari 2027", "29 Desember 2026", "7 Januari 2027"), dates)
    }

    @Test
    fun `acara selesai bertanggal sebelum hari ini`() {
        DemoEventRepository.completedPastEvents.forEach { event ->
            assertTrue("${event.id}: ${event.dateTime}", daysFromToday(event.dateTime)!! < 0)
        }
    }

    @Test
    fun `batas pendaftaran tidak melewati tanggal acara`() {
        DemoEventRepository.allOrganizerSeedEvents.forEach { event ->
            val eventDay = dayOf(event.dateTime) ?: return@forEach
            val deadlineDay = dayOf(event.registrationDeadline) ?: return@forEach
            assertTrue("${event.id}: ${event.registrationDeadline} > ${event.dateTime}", deadlineDay <= eventDay)
        }
    }

    @Test
    fun `kode tiket seed memakai tahun berjalan`() {
        ParticipantEventRepository.resetToSeed()
        val prefix = "DEV-${DeventraDates.currentYear()}-"
        ParticipantEventRepository.tickets.value.forEach { ticket ->
            assertTrue(ticket.ticketCode, ticket.ticketCode.startsWith(prefix))
        }
        assertEquals("${prefix}88421", com.deventra.data.model.DemoTicketCodes.code(88421))
    }

    @Test
    fun `tiket seed memakai tanggal acaranya`() {
        ParticipantEventRepository.resetToSeed()
        ParticipantEventRepository.tickets.value.forEach { ticket ->
            assertEquals(ticket.id, DemoEventRepository.findById(ticket.eventId)!!.dateTime, ticket.eventDateTime)
        }
    }

    @Test
    fun `tidak ada tahun lama di data seed`() {
        ParticipantEventRepository.resetToSeed()
        val dump = DemoEventRepository.allOrganizerSeedEvents.toString() +
            ParticipantEventRepository.tickets.value.toString() +
            ParticipantEventRepository.certificates.value.toString() +
            ParticipantEventRepository.activityHistory.value.toString()
        listOf("2024", "2025").forEach { year ->
            if (DeventraDates.currentYear() != year.toInt()) {
                assertFalse("Masih ada tahun $year", dump.contains(year))
            }
        }
    }

    @Test
    fun `50 acara demo semuanya mulai besok dan memakai foto UII`() {
        val events = DemoUpcomingEvents.events
        assertEquals(50, events.size)
        assertEquals(50, events.map { it.id }.toSet().size)
        assertTrue(events.all { it in DemoEventRepository.allActiveEvents })
        events.forEach { event ->
            val days = daysFromToday(event.dateTime)!!
            assertTrue("${event.id} harus setelah hari ini: ${event.dateTime}", days >= 1)
            val deadlineDays = daysFromToday(event.registrationDeadline)!!
            assertTrue("${event.id} batas daftar harus sebelum acara", deadlineDays in 0 until days)
            val photo = com.deventra.data.model.DrawableNames.nameOf(event.localImageRes)
            assertTrue("${event.id} harus memakai foto UII: $photo", photo?.startsWith("uii_") == true)
        }
    }
}
