package com.deventra.core.notification

import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.EventCategory
import com.deventra.data.model.TicketStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EventReminderPlannerTest {

    private val hour = 60 * 60 * 1000L
    private val now = 1_000_000_000_000L

    /** Jadwal acara di tes ini berupa angka jam dari "sekarang", agar tidak bergantung tanggal. */
    private val startOf: (String) -> Long? = { text -> text.toLongOrNull()?.let { now + it * hour } }

    private fun ticket(
        id: String,
        startsInHours: String,
        owner: String = "usr-1",
        status: TicketStatus = TicketStatus.AKTIF,
        completed: Boolean = false
    ) = DigitalTicket(
        id = id,
        ticketCode = "000$id",
        eventId = "evt-$id",
        eventTitle = "Acara $id",
        eventCategory = EventCategory.SEMINAR,
        eventDateTime = startsInHours,
        eventLocation = "Auditorium",
        organizer = "HMIF",
        participantId = owner,
        participantName = "Peserta",
        participantNim = "21523001",
        participantEmail = "21523001@students.uii.ac.id",
        status = status,
        qrPayload = "dvtr://v1/t/$id",
        registeredAt = "27 Desember 2026",
        isEventCompleted = completed
    )

    private fun plan(tickets: List<DigitalTicket>, enabled: Boolean = true, reminded: Set<String> = emptySet()) =
        planEventReminders("usr-1", tickets, now, enabled, reminded, startOf)

    @Test
    fun `pengingat dijadwalkan satu jam sebelum acara dimulai`() {
        val result = plan(listOf(ticket("1", "5")))
        assertEquals(1, result.size)
        assertEquals(4 * hour, result.single().delayMillis)
        assertEquals(now + 4 * hour, result.single().triggerAtMillis)
    }

    @Test
    fun `acara kurang dari satu jam lagi diingatkan segera`() {
        // Acara yang sudah dimulai tidak diingatkan lagi.
        assertTrue(plan(listOf(ticket("1", "0"))).isEmpty())
        // Setengah jam sebelum acara: pengingat langsung muncul.
        val soon = planEventReminders("usr-1", listOf(ticket("1", "1")), now + hour / 2, true, emptySet(), startOf)
        assertEquals(0L, soon.single().delayMillis)
    }

    @Test
    fun `tiket batal, sudah check-in, acara selesai, atau milik orang lain tidak diingatkan`() {
        val result = plan(
            listOf(
                ticket("batal", "5", status = TicketStatus.DIBATALKAN),
                ticket("hadir", "5", status = TicketStatus.SUDAH_CHECK_IN),
                ticket("selesai", "5", completed = true),
                ticket("lain", "5", owner = "usr-2"),
                ticket("lewat", "-2"),
                ticket("tanpa-jadwal", "TBA")
            )
        )
        assertTrue(result.isEmpty())
    }

    @Test
    fun `preferensi pengingat mati atau sudah pernah diingatkan berarti tidak dijadwalkan`() {
        assertTrue(plan(listOf(ticket("1", "5")), enabled = false).isEmpty())
        assertTrue(plan(listOf(ticket("1", "5")), reminded = setOf("1")).isEmpty())
    }

    @Test
    fun `nama pekerjaan unik per tiket`() {
        assertEquals("event-reminder-tkt-9", reminderWorkName("tkt-9"))
    }
}
