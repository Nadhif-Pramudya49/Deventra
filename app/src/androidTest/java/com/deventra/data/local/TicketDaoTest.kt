package com.deventra.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.EventCategory
import com.deventra.data.model.TicketStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Test instrumentasi Room (M20 + M24): dijalankan di HP/emulator memakai database di memori,
 * sehingga tidak menyentuh file `deventra.db` milik aplikasi.
 */
@RunWith(AndroidJUnit4::class)
class TicketDaoTest {

    private lateinit var db: DeventraDatabase
    private lateinit var dao: TicketDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            DeventraDatabase::class.java
        ).build()
        dao = db.ticketDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun ticket(id: String, owner: String, status: TicketStatus = TicketStatus.AKTIF) = DigitalTicket(
        id = id,
        ticketCode = "000$id",
        eventId = "evt-$id",
        eventTitle = "Acara $id",
        eventCategory = EventCategory.SEMINAR,
        eventDateTime = "4 Januari 2027 • 08:30 WIB",
        eventLocation = "Auditorium",
        organizer = "HMIF",
        participantId = owner,
        participantName = "Peserta",
        participantNim = "21523001",
        participantEmail = "21523001@students.uii.ac.id",
        status = status,
        qrPayload = "dvtr://v1/t/$id",
        registeredAt = "27 Desember 2026"
    )

    @Test
    fun simpanLaluBacaUrutTerbaru() = runBlocking {
        dao.upsertAll(listOf(ticket("lama", "usr-1").toEntity(1), ticket("baru", "usr-1").toEntity(0)))

        val rows = dao.observeAll().first()

        assertEquals(listOf("baru", "lama"), rows.map { it.id })
        assertEquals(ticket("baru", "usr-1"), rows.first().toModel())
    }

    @Test
    fun upsertMenimpaStatusTiketYangSama() = runBlocking {
        dao.upsertAll(listOf(ticket("1", "usr-1").toEntity(0)))
        dao.upsertAll(listOf(ticket("1", "usr-1", TicketStatus.DIBATALKAN).toEntity(0)))

        assertEquals(TicketStatus.DIBATALKAN.name, dao.findById("1")?.status)
        assertEquals(1, dao.observeAll().first().size)
    }

    @Test
    fun replaceForOwnerMembuangTiketAkunLainDanTiketYangHilang() = runBlocking {
        dao.upsertAll(
            listOf(
                ticket("a", "usr-1").toEntity(0),
                ticket("b", "usr-1").toEntity(1),
                ticket("x", "usr-2").toEntity(2)
            )
        )

        dao.replaceForOwner("usr-1", listOf(ticket("a", "usr-1").toEntity(0), ticket("c", "usr-1").toEntity(1)))

        assertEquals(listOf("a", "c"), dao.observeAll().first().map { it.id })
        assertNull(dao.findById("x"))
    }
}
