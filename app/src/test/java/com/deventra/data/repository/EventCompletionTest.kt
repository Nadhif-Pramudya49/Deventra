package com.deventra.data.repository

import com.deventra.R
import com.deventra.core.time.DeventraDates
import com.deventra.data.model.AdminAuditActionType
import com.deventra.data.model.CheckInResultType
import com.deventra.data.model.TicketStatus
import com.deventra.data.model.EventCategory
import com.deventra.data.model.EventItem
import com.deventra.data.model.EventPublishStatus
import com.deventra.data.model.OrganizerEventFormInput
import com.deventra.data.model.OrganizerVerificationStatus
import com.deventra.data.model.UserAccount
import com.deventra.data.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Panitia menandai acaranya selesai setelah hari acara. Bila itu acara aktif terakhirnya,
 * masa kepanitiaan berakhir: akun kembali menjadi Peserta biasa dan bisa mengajukan lagi.
 */
class EventCompletionTest {

    private val day = 24 * 60 * 60 * 1000L
    private lateinit var admin: UserAccount

    @Before
    fun reset() {
        LocalSessionRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalOrganizerEventRepository.resetToSeed()
        LocalAdminRepository.resetToSeed()
        admin = LocalSessionRepository.allUsers.value.first { it.role == UserRole.ADMIN }
    }

    private fun user(id: String) = LocalSessionRepository.findUserById(id)!!

    /** Rizky (peserta) diverifikasi Admin, lalu membuat satu acara yang disetujui. */
    private fun newPanitiaWithPublishedEvent(dateOffsetDays: Int = 2, count: Int = 1): Pair<UserAccount, List<EventItem>> {
        LocalAdminRepository.approveOrganizerVerification("ver-001", admin).getOrThrow()
        val events = (1..count).map { n ->
            val created = LocalOrganizerEventRepository.createEvent(
                user("usr-mhs-03"),
                OrganizerEventFormInput(
                    title = "Workshop HMIF $n",
                    category = EventCategory.WORKSHOP,
                    description = "Workshop",
                    dateText = DeventraDates.date(dateOffsetDays),
                    startTime = "09:00 WIB",
                    endTime = "12:00 WIB",
                    location = "Lab FTI",
                    totalQuota = 50,
                    registrationDeadline = DeventraDates.date(dateOffsetDays - 1),
                    additionalNotes = "",
                    localImageRes = R.drawable.uii_auditorium_kahar_muzakkir,
                    publishDirectly = true
                )
            ).getOrThrow()
            LocalAdminRepository.approveEvent(created.id, "Disetujui", admin).getOrThrow()
        }
        return user("usr-mhs-03") to events
    }

    @Test
    fun `acara belum bisa ditandai selesai sebelum hari acara`() {
        val (panitia, events) = newPanitiaWithPublishedEvent(dateOffsetDays = 2)

        val result = LocalOrganizerEventRepository.markEventCompleted(panitia, events.single().id)

        assertTrue(result.isFailure)
        assertEquals(EventPublishStatus.DIPUBLIKASIKAN, LocalOrganizerEventRepository.getEventById(events.single().id)?.publishStatus)
        assertEquals(UserRole.PANITIA, user("usr-mhs-03").role)
    }

    @Test
    fun `acara terakhir selesai mengembalikan panitia menjadi peserta biasa`() {
        val (panitia, events) = newPanitiaWithPublishedEvent(dateOffsetDays = 2)
        val eventId = events.single().id
        assertTrue(LocalOrganizerEventRepository.endsOrganizerTerm(panitia, eventId))

        val outcome = LocalOrganizerEventRepository
            .markEventCompleted(panitia, eventId, nowMillis = System.currentTimeMillis() + 3 * day)
            .getOrThrow()

        assertTrue(outcome.organizerTermEnded)
        val stored = LocalOrganizerEventRepository.getEventById(eventId)!!
        assertEquals(EventPublishStatus.SELESAI, stored.publishStatus)
        assertTrue(stored.isCompleted)
        assertFalse("tidak lagi di katalog peserta", ParticipantEventRepository.events.value.any { it.id == eventId })

        val after = user("usr-mhs-03")
        assertEquals(UserRole.PESERTA, after.role)
        assertEquals(OrganizerVerificationStatus.BELUM_MENGAJUKAN, after.organizerStatus)
        assertTrue(LocalSessionRepository.notifications.value.any {
            it.recipientId == "usr-mhs-03" && it.title == "Masa Kepanitiaan Berakhir"
        })
        assertEquals(AdminAuditActionType.MANAJEMEN_PENGGUNA, LocalAdminRepository.auditLogs.value.first().actionType)
        assertTrue(LocalAdminRepository.auditLogs.value.first().title.contains("Muhammad Rizky"))
    }

    @Test
    fun `presensi ditutup setelah acara ditandai selesai`() {
        val (_, events) = newPanitiaWithPublishedEvent(count = 2)
        val eventId = events[0].id
        val peserta = user("usr-peserta-01")
        val ticket = (ParticipantEventRepository.registerForEvent(eventId, peserta) as RegistrationResult.Success).ticket
        LocalOrganizerEventRepository.markEventCompleted(user("usr-mhs-03"), eventId, System.currentTimeMillis() + 3 * day)
            .getOrThrow()

        val result = LocalOrganizerEventRepository.validateAndCheckIn(eventId, ticket.qrPayload, user("usr-mhs-03"))

        assertEquals(CheckInResultType.TIDAK_VALID, result.type)
        assertEquals(TicketStatus.AKTIF, ParticipantEventRepository.getTicketById(ticket.id)?.status)
    }

    @Test
    fun `masih punya acara aktif lain maka tetap panitia`() {
        val (panitia, events) = newPanitiaWithPublishedEvent(count = 2)
        assertFalse(LocalOrganizerEventRepository.endsOrganizerTerm(panitia, events[0].id))

        val outcome = LocalOrganizerEventRepository
            .markEventCompleted(panitia, events[0].id, nowMillis = System.currentTimeMillis() + 3 * day)
            .getOrThrow()

        assertFalse(outcome.organizerTermEnded)
        assertEquals(UserRole.PANITIA, user("usr-mhs-03").role)
    }

    @Test
    fun `setelah kembali menjadi peserta bisa mengajukan verifikasi lagi`() {
        val (panitia, events) = newPanitiaWithPublishedEvent()
        LocalOrganizerEventRepository.markEventCompleted(panitia, events.single().id, System.currentTimeMillis() + 3 * day)
        LocalSessionRepository.login("22523018@students.uii.ac.id", "deventra123")

        LocalSessionRepository.submitOrganizerVerification("HMIF UII", "Ketua Panitia", "FTI", "SK.pdf", "")

        assertEquals(OrganizerVerificationStatus.MENUNGGU, user("usr-mhs-03").organizerStatus)
        assertTrue(LocalAdminRepository.verificationApplications.value.any {
            it.userId == "usr-mhs-03" && it.status == OrganizerVerificationStatus.MENUNGGU
        })
    }

    @Test
    fun `hanya pemilik dan hanya acara yang dipublikasikan yang bisa ditandai selesai`() {
        val (_, events) = newPanitiaWithPublishedEvent()
        val later = System.currentTimeMillis() + 3 * day
        val otherPanitia = user("usr-panitia-01")

        assertTrue(LocalOrganizerEventRepository.markEventCompleted(otherPanitia, events.single().id, later).isFailure)
        assertTrue(LocalOrganizerEventRepository.markEventCompleted(null, events.single().id, later).isFailure)

        val draft = LocalOrganizerEventRepository.getEventsForOrganizer("usr-panitia-01")
            .first { it.publishStatus == EventPublishStatus.DRAF }
        assertTrue(LocalOrganizerEventRepository.markEventCompleted(otherPanitia, draft.id, later).isFailure)
    }

    @Test
    fun `panitia demo tetap panitia karena masih punya acara aktif`() {
        val panitia = user("usr-panitia-01")
        val published = LocalOrganizerEventRepository.getEventsForOrganizer(panitia.id)
            .filter { it.publishStatus == EventPublishStatus.DIPUBLIKASIKAN }
        assertTrue(published.size > 1)
        assertFalse(LocalOrganizerEventRepository.endsOrganizerTerm(panitia, published.first().id))
    }
}
