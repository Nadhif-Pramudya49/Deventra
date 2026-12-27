package com.deventra.data.local

import com.deventra.core.auth.DemoAccounts
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.EventCategory
import com.deventra.data.model.TicketStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TicketCacheTest {

    private fun ticket(id: String, owner: String, status: TicketStatus = TicketStatus.AKTIF) = DigitalTicket(
        id = id,
        ticketCode = "000$id",
        eventId = "evt-$id",
        eventTitle = "Acara $id",
        eventCategory = EventCategory.WORKSHOP,
        eventDateTime = "4 Januari 2027 • 08:30 WIB",
        eventLocation = "GKU Prof. Sardjito",
        organizer = "HMIF",
        participantId = owner,
        participantName = "Peserta",
        participantNim = "21523001",
        participantEmail = "21523001@students.uii.ac.id",
        status = status,
        qrPayload = "dvtr://v1/t/$id",
        registeredAt = "27 Desember 2026",
        checkedInAt = null
    )

    @Test
    fun `tiket yang disimpan ke Room dibaca kembali tanpa ada yang berubah`() {
        val original = ticket("1", "usr-1", TicketStatus.SUDAH_CHECK_IN).copy(checkedInAt = "08:40 WIB")
        assertEquals(original, original.toEntity(sortOrder = 0).toModel())
    }

    @Test
    fun `nilai enum yang tidak dikenal tidak membuat crash`() {
        val entity = ticket("1", "usr-1").toEntity(0).copy(status = "STATUS_BARU", eventCategory = "LAINNYA")
        val model = entity.toModel()
        assertEquals(TicketStatus.AKTIF, model.status)
        assertEquals(EventCategory.SEMUA, model.eventCategory)
    }

    @Test
    fun `tanpa akun login cache lama dibiarkan`() {
        assertNull(ticketsToCache(null, listOf(ticket("1", "usr-1"))))
    }

    @Test
    fun `hanya tiket milik akun yang login yang disimpan dengan urutan tetap`() {
        val me = DemoAccounts.peserta
        val all = listOf(ticket("3", me.id), ticket("2", "orang-lain"), ticket("1", me.id))
        val snapshot = ticketsToCache(me, all)!!
        assertEquals(me.id, snapshot.ownerId)
        assertEquals(listOf("3", "1"), snapshot.tickets.map { it.id })
    }
}
