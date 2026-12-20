package com.deventra

import com.deventra.core.auth.DemoAccounts
import com.deventra.core.privacy.ParticipantPrivacy
import com.deventra.data.model.NotificationCategories
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import com.deventra.feature.organizer.participants.DaftarPesertaViewModel
import com.deventra.feature.participant.detail.DetailAcaraViewModel
import com.deventra.feature.shared.SettingsViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Pengaturan Notifikasi, Privasi, dan Bantuan harus benar-benar berdampak, bukan sekadar tersimpan. */
class SettingsEffectsTest {

    @Before
    fun reset() {
        LocalSessionRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalOrganizerEventRepository.resetToSeed()
        LocalAdminRepository.resetToSeed()
    }

    @After
    fun tearDown() = reset()

    private fun loginPeserta() = LocalSessionRepository.login(DemoAccounts.peserta.email, "deventra123")
    private fun loginPanitia() = LocalSessionRepository.login(DemoAccounts.panitiaTerverifikasi.email, "panitia123")
    private fun loginAdmin() = LocalSessionRepository.login(DemoAccounts.admin.email, "admin123")

    private fun notificationsOf(userId: String, category: String) =
        LocalSessionRepository.notifications.value.filter { it.recipientId == userId && it.category == category }

    @Test
    fun `mematikan status pendaftaran menahan notifikasi tiket`() {
        loginPeserta()
        val before = notificationsOf(DemoAccounts.peserta.id, NotificationCategories.PENDAFTARAN).size
        SettingsViewModel().updateNotifPrefs { it.copy(registrationStatus = false) }

        // Buka batas pendaftaran agar pengujian preferensi notifikasi tidak bergantung jam sistem.
        ParticipantEventRepository.syncEventToParticipantCatalog(
            ParticipantEventRepository.getEventById("evt-popular-01")!!.copy(registrationDeadlineEpochMillis = Long.MAX_VALUE)
        )
        val detail = DetailAcaraViewModel()
        detail.loadEvent("evt-popular-01")
        detail.submitRegistration()

        assertNotNull(detail.uiState.value.confirmedTicket)
        assertEquals(before, notificationsOf(DemoAccounts.peserta.id, NotificationCategories.PENDAFTARAN).size)
    }

    @Test
    fun `acara baru yang disetujui dikabarkan sesuai preferensi`() {
        loginPeserta()
        SettingsViewModel().updateNotifPrefs { it.copy(newEvents = false) }

        loginAdmin()
        LocalAdminRepository.approveEvent("evt-org-review-01", "Oke", LocalSessionRepository.currentUser.value)
            .getOrThrow()

        val event = LocalOrganizerEventRepository.getEventById("evt-org-review-01")!!
        val newEventNotifs = LocalSessionRepository.notifications.value
            .filter { it.category == NotificationCategories.ACARA_BARU }
        assertTrue("Peserta yang mengizinkan harus menerima kabar acara baru", newEventNotifs.isNotEmpty())
        assertTrue(newEventNotifs.none { it.recipientId == DemoAccounts.peserta.id })
        assertTrue(newEventNotifs.none { it.recipientId == event.organizerId })
        assertTrue(newEventNotifs.none { it.recipientId == DemoAccounts.admin.id })
    }

    @Test
    fun `pesan bantuan diteruskan ke administrator`() {
        loginPeserta()
        val settings = SettingsViewModel()
        settings.onHelpSubjectChange("Sertifikat tidak muncul")
        settings.onHelpMessageChange("Sertifikat seminar kemarin belum ada di menu saya.")
        settings.submitHelpRequest()

        assertTrue(settings.helpState.value.isSubmitted)
        val adminInbox = notificationsOf(DemoAccounts.admin.id, NotificationCategories.BANTUAN)
        assertEquals(1, adminInbox.size)
        assertTrue(adminInbox.first().title.contains("Sertifikat tidak muncul"))
        assertTrue(adminInbox.first().message.contains(DemoAccounts.peserta.name))
    }

    @Test
    fun `menyembunyikan nama menyamarkan identitas di daftar peserta panitia`() {
        loginPanitia()
        val organizerVm = DaftarPesertaViewModel()
        val ownTicket = organizerVm.uiState.value.filteredAttendees
            .firstOrNull { it.participantId == DemoAccounts.peserta.id }
        assertNotNull("Data seed: peserta demo terdaftar di acara panitia demo", ownTicket)
        assertEquals(DemoAccounts.peserta.name, ownTicket!!.participantName)

        loginPeserta()
        SettingsViewModel().updatePrivacyPrefs { it.copy(showInAttendeeList = false) }
        loginPanitia()

        val masked = DaftarPesertaViewModel().uiState.value.filteredAttendees
            .first { it.participantId == DemoAccounts.peserta.id }
        assertFalse(masked.participantName.contains(DemoAccounts.peserta.name))
        assertFalse(masked.participantNim == ownTicket.participantNim)
        assertEquals(ownTicket.ticketCode, masked.ticketCode)
    }

    @Test
    fun `format penyamaran identitas`() {
        assertEquals("A**** F*****", ParticipantPrivacy.maskName("Ahmad Fauzan"))
        assertEquals("235***11", ParticipantPrivacy.maskNim("23523011"))
        assertEquals("a***@students.uii.ac.id", ParticipantPrivacy.maskEmail("ahmad@students.uii.ac.id"))
    }
}
