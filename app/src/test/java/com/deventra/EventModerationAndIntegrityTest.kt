package com.deventra

import com.deventra.core.auth.DemoAccounts
import com.deventra.data.model.EventCategory
import com.deventra.data.model.EventPublishStatus
import com.deventra.data.model.OrganizerEventFormInput
import com.deventra.data.model.UserRole
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class EventModerationAndIntegrityTest {

    @Before
    fun setup() {
        LocalSessionRepository.resetForTest()
        ParticipantEventRepository.resetForTest()
        LocalOrganizerEventRepository.resetForTest()
        LocalAdminRepository.resetForTest()
    }

    @After
    fun tearDown() {
        LocalAdminRepository.resetForTest()
        LocalOrganizerEventRepository.resetForTest()
        ParticipantEventRepository.resetForTest()
        LocalSessionRepository.resetForTest()
    }

    private fun sampleForm(
        title: String = "Workshop Keamanan Aplikasi Kampus",
        publishDirectly: Boolean = true,
        totalQuota: Int = 100
    ) = OrganizerEventFormInput(
        title = title,
        category = EventCategory.WORKSHOP,
        description = "Sesi praktik keamanan aplikasi mobile UII.",
        dateText = "28 Mei 2025",
        startTime = "09:00 WIB",
        endTime = "12:00 WIB",
        location = "Auditorium FTI UII",
        totalQuota = totalQuota,
        registrationDeadline = "26 Mei 2025",
        additionalNotes = "",
        localImageRes = R.drawable.event_workshop_ai,
        publishDirectly = publishDirectly
    )

    @Test
    fun organizerSubmitEntersPendingReviewAndNotifiesAdmins() {
        val organizer = DemoAccounts.panitiaTerverifikasi
        val result = LocalOrganizerEventRepository.createEvent(organizer, sampleForm(publishDirectly = true))
        assertTrue(result.isSuccess)

        val created = result.getOrNull()!!
        assertEquals(EventPublishStatus.MENUNGGU_TINJAUAN, created.publishStatus)
        assertNull(ParticipantEventRepository.events.value.firstOrNull { it.id == created.id })

        val adminNotifications = LocalSessionRepository.notifications.value.filter {
            it.recipientId == DemoAccounts.admin.id && it.audienceRole == UserRole.ADMIN
        }
        assertTrue(adminNotifications.any { it.message.contains(created.title) })
    }

    @Test
    fun rejectedEventResubmissionReturnsToPendingReviewWithoutBypass() {
        val organizer = DemoAccounts.panitiaTerverifikasi
        val created = LocalOrganizerEventRepository.createEvent(organizer, sampleForm(publishDirectly = true))
            .getOrThrow()

        LocalSessionRepository.login(DemoAccounts.admin.email, "admin123")
        val admin = LocalSessionRepository.currentUser.value!!
        val rejectRes = LocalAdminRepository.rejectEvent(
            eventId = created.id,
            reason = "Susunan pembicara belum dicantumkan.",
            admin = admin
        )
        assertTrue(rejectRes.isSuccess)
        assertEquals(EventPublishStatus.DITOLAK, LocalOrganizerEventRepository.getEventById(created.id)?.publishStatus)

        // Panitia merevisi dan mengajukan ulang -> harus kembali MENUNGGU_TINJAUAN, bukan langsung DIPUBLIKASIKAN
        val resubmitRes = LocalOrganizerEventRepository.updateEvent(
            organizer = organizer,
            eventId = created.id,
            form = sampleForm(title = "Workshop Keamanan (Revisi)", publishDirectly = true)
        )
        assertTrue(resubmitRes.isSuccess)
        val resubmitted = LocalOrganizerEventRepository.getEventById(created.id)!!
        assertEquals(EventPublishStatus.MENUNGGU_TINJAUAN, resubmitted.publishStatus)
        assertNull(ParticipantEventRepository.events.value.firstOrNull { it.id == created.id })
    }

    @Test
    fun editingPublishedEventToDraftRemovesFromParticipantCatalogWithoutDualState() {
        val organizer = DemoAccounts.panitiaTerverifikasi
        val publishedId = "evt-featured-01"
        assertNotNull(ParticipantEventRepository.events.value.firstOrNull { it.id == publishedId })

        val draftRes = LocalOrganizerEventRepository.updateEvent(
            organizer = organizer,
            eventId = publishedId,
            form = sampleForm(
                title = "Seminar Nasional (Ditarik ke Draf)",
                publishDirectly = false,
                totalQuota = 300
            )
        )
        assertTrue(draftRes.isSuccess)

        val organizerView = LocalOrganizerEventRepository.getEventById(publishedId)
        assertEquals(EventPublishStatus.DRAF, organizerView?.publishStatus)
        assertEquals("Seminar Nasional (Ditarik ke Draf)", organizerView?.title)
        assertNull(ParticipantEventRepository.events.value.firstOrNull { it.id == publishedId })
    }

    @Test
    fun adminCannotApproveOrRejectDraftOrCompletedEvents() {
        LocalSessionRepository.login(DemoAccounts.admin.email, "admin123")
        val admin = LocalSessionRepository.currentUser.value!!

        // Draf tidak boleh disetujui atau ditolak
        assertTrue(LocalAdminRepository.approveEvent("evt-org-draft-01", "", admin).isFailure)
        assertTrue(LocalAdminRepository.rejectEvent("evt-org-draft-01", "Alasan tidak valid", admin).isFailure)

        // Acara selesai tidak boleh dimoderasi
        assertTrue(LocalAdminRepository.approveEvent("evt-past-01", "", admin).isFailure)
        assertTrue(LocalAdminRepository.rejectEvent("evt-past-01", "Alasan tidak valid", admin).isFailure)

        // Acara sudah dipublikasikan tidak dapat disetujui ulang
        assertTrue(LocalAdminRepository.approveEvent("evt-featured-01", "", admin).isFailure)
    }

    @Test
    fun adminRejectingPublishedEventNotifiesAffectedParticipants() {
        LocalSessionRepository.login(DemoAccounts.admin.email, "admin123")
        val admin = LocalSessionRepository.currentUser.value!!
        val targetEventId = "evt-featured-01"

        val result = LocalAdminRepository.rejectEvent(
            eventId = targetEventId,
            reason = "Acara dijadwalkan ulang oleh fakultas.",
            admin = admin
        )
        assertTrue(result.isSuccess)
        assertNull(ParticipantEventRepository.events.value.firstOrNull { it.id == targetEventId })

        val pesertaNotifications = LocalSessionRepository.notifications.value.filter {
            it.recipientId == DemoAccounts.peserta.id && it.title.contains("Penarikan Acara")
        }
        assertEquals(1, pesertaNotifications.size)
        assertTrue(pesertaNotifications.first().message.contains("dijadwalkan ulang"))
    }
}
