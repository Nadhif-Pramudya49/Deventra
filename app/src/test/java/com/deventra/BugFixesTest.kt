package com.deventra

import com.deventra.R
import com.deventra.core.auth.DemoAccounts
import com.deventra.core.time.DeventraDates
import com.deventra.data.model.EventCategory
import com.deventra.data.model.OrganizerEventFormInput
import com.deventra.data.model.TicketStatus
import com.deventra.data.model.UserRole
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import com.deventra.data.repository.RegistrationResult
import com.deventra.feature.organizer.dashboard.RingkasanPanitiaViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Regresi untuk perbaikan bug temuan tinggi/sedang. */
class BugFixesTest {

    @Before
    fun setup() = resetAll()

    @After
    fun tearDown() = resetAll()

    private fun resetAll() {
        LocalAdminRepository.resetToSeed()
        LocalOrganizerEventRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalSessionRepository.resetToSeed()
    }

    @Test
    fun `pendaftaran ditolak setelah batas waktu pada teks acara seed`() {
        LocalSessionRepository.login(DemoAccounts.peserta.email, "deventra123")
        // Batas pendaftaran acara seed hari ini: 23:59 WIB.
        val afterDeadline = DeventraDates.epochMillis(0, 23, 59) + 60_000L
        val rejected = ParticipantEventRepository.registerForEvent(
            "evt-featured-01",
            DemoAccounts.peserta,
            nowMillis = afterDeadline
        )
        assertTrue(rejected is RegistrationResult.Error)
        assertTrue((rejected as RegistrationResult.Error).message.contains("Batas waktu pendaftaran"))

        val freshUser = LocalSessionRepository.allUsers.value.first {
            it.role == UserRole.PESERTA &&
                ParticipantEventRepository.findActiveTicketForEvent("evt-featured-01", it.id) == null
        }
        val beforeDeadline = DeventraDates.epochMillis(0, 23, 0)
        val accepted = ParticipantEventRepository.registerForEvent(
            "evt-featured-01",
            freshUser,
            nowMillis = beforeDeadline
        )
        assertTrue(accepted is RegistrationResult.Success)
    }

    @Test
    fun `presensi ditolak sebelum hari acara`() {
        val created = LocalOrganizerEventRepository.createEvent(
            DemoAccounts.panitiaTerverifikasi,
            OrganizerEventFormInput(
                title = "Acara Uji Presensi Dini",
                category = EventCategory.SEMINAR,
                description = "Uji",
                dateText = DeventraDates.date(2),
                startTime = "09:00 WIB",
                endTime = "12:00 WIB",
                location = "Gedung FTI UII",
                totalQuota = 50,
                registrationDeadline = DeventraDates.date(1),
                additionalNotes = "",
                localImageRes = R.drawable.uii_auditorium_kahar_muzakkir,
                publishDirectly = true
            )
        ).getOrThrow()
        LocalAdminRepository.approveEvent(created.id, "Disetujui", DemoAccounts.admin).getOrThrow()

        val ticket = (ParticipantEventRepository.registerForEvent(
            created.id,
            DemoAccounts.peserta,
            nowMillis = 0L
        ) as RegistrationResult.Success).ticket

        val result = LocalOrganizerEventRepository.validateAndCheckIn(
            created.id,
            ticket.qrPayload,
            DemoAccounts.panitiaTerverifikasi
        )

        assertEquals("Presensi Belum Dibuka", result.title)
        assertEquals(TicketStatus.AKTIF, ParticipantEventRepository.getTicketById(ticket.id)?.status)
    }

    @Test
    fun `pembatalan tiket ditolak setelah acara dimulai`() {
        val event = ParticipantEventRepository.getEventById("evt-featured-01")!!
        ParticipantEventRepository.syncEventToParticipantCatalog(
            event.copy(dateTime = DeventraDates.dateTime(0, 0, 0))
        )

        val cancelled = ParticipantEventRepository.cancelTicket("tkt-001", DemoAccounts.peserta.id)

        assertFalse(cancelled)
        assertEquals(TicketStatus.AKTIF, ParticipantEventRepository.getTicketById("tkt-001")?.status)
    }

    @Test
    fun `KPI ringkasan panitia memakai sumber tiket yang sama dengan daftar peserta`() {
        LocalSessionRepository.login(DemoAccounts.panitiaTerverifikasi.email, "panitia123")
        val vm = RingkasanPanitiaViewModel()
        val ownedIds = LocalOrganizerEventRepository
            .getEventsForOrganizer(DemoAccounts.panitiaTerverifikasi.id)
            .map { it.id }
            .toSet()
        val activeTickets = ParticipantEventRepository.tickets.value.filter {
            it.eventId in ownedIds && it.status != TicketStatus.DIBATALKAN
        }
        val checkedIn = activeTickets.count { it.status == TicketStatus.SUDAH_CHECK_IN }

        assertEquals(activeTickets.size, vm.uiState.value.totalRegisteredParticipants)
        assertEquals(checkedIn, vm.uiState.value.totalAttendanceCount)
        assertEquals(
            if (activeTickets.isEmpty()) 0 else (checkedIn * 100f / activeTickets.size).toInt(),
            vm.uiState.value.attendancePercentage
        )
    }
}
