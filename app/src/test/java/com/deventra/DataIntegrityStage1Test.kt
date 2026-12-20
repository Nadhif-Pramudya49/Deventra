package com.deventra

import com.deventra.core.auth.DemoAccounts
import com.deventra.core.time.DeventraDates
import com.deventra.data.model.CertificateItem
import com.deventra.data.model.CheckInResultType
import com.deventra.data.model.UserAccount
import com.deventra.data.repository.AuthResult
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import com.deventra.data.repository.RegistrationResult
import com.deventra.feature.participant.certificates.SertifikatViewModel
import com.deventra.feature.participant.history.RiwayatViewModel
import com.deventra.feature.participant.home.BerandaViewModel
import com.deventra.feature.participant.tickets.TiketViewModel
import com.deventra.feature.shared.NotifikasiViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Tahap 1 — isolasi sertifikat, riwayat aktivitas, dan notifikasi antarakun.
 * Nomor pada komentar mengikuti daftar skenario wajib pada spesifikasi Tahap 1.
 */
class DataIntegrityStage1Test {

    private val organizer = DemoAccounts.panitiaTerverifikasi
    private val featuredEventId = "evt-featured-01"
    private val ahmadSeedCertIds = setOf("cert-001", "cert-002", "cert-003")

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

    private fun login(email: String, password: String): UserAccount {
        val result = LocalSessionRepository.login(email, password)
        assertTrue("Login $email harus berhasil", result is AuthResult.Success)
        return (result as AuthResult.Success).account
    }

    private fun loginAhmad() = login("21523001@students.uii.ac.id", "deventra123")
    private fun loginSiti() = login("21523042@students.uii.ac.id", "deventra123")
    private fun loginRizky() = login("22523018@students.uii.ac.id", "deventra123")
    private fun loginPanitia() = login("panitia.fti@students.uii.ac.id", "panitia123")
    private fun loginAdmin() = login("admin@uii.ac.id", "admin123")

    private fun issueCertificate(ticketId: String, requireCheckIn: Boolean = true): CertificateItem =
        LocalOrganizerEventRepository.issueCertificateForTicket(
            eventId = featuredEventId,
            ticketId = ticketId,
            requireCheckIn = requireCheckIn,
            organizer = organizer
        ).getOrThrow()

    private fun register(eventId: String, user: UserAccount) =
        (ParticipantEventRepository.registerForEvent(eventId, user, nowMillis = 0L) as RegistrationResult.Success).ticket

    private fun RiwayatViewModel.items() = uiState.value.groupedHistory.values.flatten()

    // ---------- Sertifikat ----------

    // Skenario 1
    @Test
    fun certificateIssuedToSitiIsTheOnlyOneShownOnSitiAccount() {
        val sitiCert = issueCertificate("tkt-org-101")

        loginSiti()

        assertEquals(listOf(sitiCert.id), SertifikatViewModel().uiState.value.certificates.map { it.id })
    }

    // Skenario 2
    @Test
    fun certificateIssuedToSitiIsNotShownOnAhmadAccount() {
        issueCertificate("tkt-org-101")

        loginAhmad()

        assertEquals(
            ahmadSeedCertIds,
            SertifikatViewModel().uiState.value.certificates.map { it.id }.toSet()
        )
    }

    // Skenario 3: nama dan NIM milik Siti, tetapi participantId milik akun lain
    @Test
    fun certificateWithMismatchedParticipantIdIsNeverShown() {
        val sitiCert = issueCertificate("tkt-org-101")
        ParticipantEventRepository.addIssuedCertificate(
            sitiCert.copy(id = "cert-salah-pemilik", participantId = "usr-tidak-ada")
        )

        loginSiti()
        assertEquals(listOf(sitiCert.id), SertifikatViewModel().uiState.value.certificates.map { it.id })
        loginAhmad()
        assertEquals(
            ahmadSeedCertIds,
            SertifikatViewModel().uiState.value.certificates.map { it.id }.toSet()
        )
    }

    // Skenario 4: usr-peserta-01 dan usr-panitia-01 sama-sama ber-NIM 21523001
    @Test
    fun accountsSharingTheSameNimKeepSeparateCertificates() {
        assertEquals(DemoAccounts.peserta.nim, organizer.nim)
        val organizerTicket = register(featuredEventId, organizer)

        val pesertaCert = issueCertificate("tkt-001", requireCheckIn = false)
        val organizerCert = issueCertificate(organizerTicket.id, requireCheckIn = false)

        assertNotEquals(pesertaCert.id, organizerCert.id)
        assertNotEquals(
            "Nama file PDF tidak boleh saling menimpa",
            pesertaCert.pdfFileName,
            organizerCert.pdfFileName
        )

        loginPanitia()
        assertEquals(
            listOf(organizerCert.id),
            SertifikatViewModel().uiState.value.certificates.map { it.id }
        )
        loginAhmad()
        assertEquals(
            ahmadSeedCertIds + pesertaCert.id,
            SertifikatViewModel().uiState.value.certificates.map { it.id }.toSet()
        )
    }

    // Skenario 5
    @Test
    fun downloadingAnotherAccountsCertificateIsRejected() {
        loginSiti()
        val vm = SertifikatViewModel()

        vm.openPreview("cert-001")
        vm.downloadCertificatePdf("cert-001")
        vm.onPdfSaved("cert-001", "content://foreign/1", "Downloads/Deventra/foreign.pdf", 1_024L)

        assertNull(vm.uiState.value.previewCertificate)
        assertNull(vm.uiState.value.lastSavedCertificateId)
        assertNull("Dokumen PDF tidak boleh dapat dibuat", vm.startPdfExport("cert-001"))
        assertFalse(vm.uiState.value.isExportingPdf)
        val stored = ParticipantEventRepository.certificates.value.first { it.id == "cert-001" }
        assertFalse(stored.isDownloaded)
        assertNull(stored.savedUri)
    }

    // ---------- Riwayat ----------

    // Skenario 6
    @Test
    fun successfulRegistrationIsRecordedInRegistrantsHistoryOnly() {
        val siti = loginSiti()
        register("evt-popular-01", siti)

        assertEquals(1, RiwayatViewModel().items().count { it.eventId == "evt-popular-01" })
        loginAhmad()
        assertEquals(0, RiwayatViewModel().items().count { it.eventId == "evt-popular-01" })
    }

    @Test
    fun cancellationAddsAnEntryWithoutErasingTheRegistrationEntry() {
        val siti = loginSiti()
        val ticket = register("evt-popular-01", siti)
        // Pembatalan hanya sah sebelum acara dimulai; geser jadwal acara ke besok untuk skenario ini.
        ParticipantEventRepository.syncEventToParticipantCatalog(
            ParticipantEventRepository.getEventById("evt-popular-01")!!.copy(dateTime = DeventraDates.dateTime(1, 9))
        )
        TiketViewModel().cancelTicket(ticket.id)

        assertEquals(2, RiwayatViewModel().items().count { it.eventId == "evt-popular-01" })
    }

    // Skenario 7
    @Test
    fun organizerCheckInUpdatesTheCheckedInParticipantsHistory() {
        loginPanitia()
        val ticket = ParticipantEventRepository.getTicketById("tkt-org-102")!!
        val result = LocalOrganizerEventRepository.validateAndCheckIn(
            featuredEventId, ticket.qrPayload, organizer
        )
        assertEquals(CheckInResultType.BERHASIL, result.type)

        assertTrue(
            "Check-in tidak boleh tercatat pada akun panitia yang memindai",
            RiwayatViewModel().items().none { it.eventId == featuredEventId }
        )
        loginRizky()
        assertEquals(
            1,
            RiwayatViewModel().items().count {
                it.eventId == featuredEventId &&
                    it.attendanceStatus == com.deventra.data.model.AttendanceStatus.HADIR
            }
        )
    }

    // Skenario 8
    @Test
    fun certificateIssuanceIsRecordedInOwnersHistory() {
        val cert = issueCertificate("tkt-org-101")

        loginSiti()
        val siti = RiwayatViewModel()
        assertTrue(siti.items().any { it.certificateId == cert.id })
        assertEquals(1, siti.uiState.value.certificatesEarned)

        loginAhmad()
        assertTrue(RiwayatViewModel().items().none { it.certificateId == cert.id })
    }

    // Skenario 9
    @Test
    fun ahmadAndSitiHistoriesDoNotOverlap() {
        issueCertificate("tkt-org-101")
        loginAhmad()
        val ahmadIds = RiwayatViewModel().items().map { it.id }.toSet()
        loginSiti()
        val sitiIds = RiwayatViewModel().items().map { it.id }.toSet()

        assertTrue(ahmadIds.isNotEmpty())
        assertTrue(sitiIds.isNotEmpty())
        assertTrue(ahmadIds.intersect(sitiIds).isEmpty())
    }

    // Skenario 10
    @Test
    fun repeatingTheSameActionDoesNotDuplicateHistory() {
        val rizky = loginRizky()
        val ticket = register("evt-popular-01", rizky)
        ParticipantEventRepository.registerForEvent("evt-popular-01", rizky)
        assertEquals(1, RiwayatViewModel().items().count { it.eventId == ticket.eventId })

        val before = RiwayatViewModel().items().size
        val seat = ParticipantEventRepository.getTicketById("tkt-org-102")!!
        repeat(2) {
            LocalOrganizerEventRepository.validateAndCheckIn(featuredEventId, seat.qrPayload, organizer)
        }
        assertEquals(before + 1, RiwayatViewModel().items().size)

        repeat(2) { issueCertificate("tkt-org-102") }
        assertEquals(before + 2, RiwayatViewModel().items().size)
    }

    // ---------- Notifikasi ----------

    // Skenario 11
    @Test
    fun ticketNotificationIsOnlyShownToTheRegistrant() {
        val siti = loginSiti()
        val ticket = register("evt-popular-01", siti)
        fun visible() = NotifikasiViewModel().uiState.value.notifications
            .any { it.message.contains(ticket.ticketCode) }

        assertTrue(visible())
        loginAhmad()
        assertFalse(visible())
    }

    // Skenario 12: Siti juga berperan Panitia, tetapi bukan pemilik acara
    @Test
    fun moderationNotificationIsOnlyShownToTheEventOwner() {
        val admin = loginAdmin()
        LocalAdminRepository.approveEvent("evt-org-review-01", "", admin).getOrThrow()
        fun visible() = NotifikasiViewModel().uiState.value.notifications
            .any { it.category == "Moderasi Acara" }

        assertFalse("Admin pelaku bukan penerima", visible())
        loginSiti()
        assertFalse("Panitia lain bukan penerima", visible())
        loginAhmad()
        assertFalse("Peserta bukan penerima", visible())
        loginPanitia()
        assertTrue(visible())
    }

    @Test
    fun verificationResultIsOnlyShownToTheApplicant() {
        val admin = loginAdmin()
        LocalAdminRepository.approveOrganizerVerification("ver-001", admin).getOrThrow()
        fun visible() = NotifikasiViewModel().uiState.value.notifications
            .any { it.category == "Verifikasi Panitia" }

        assertFalse(visible())
        loginAhmad()
        assertFalse(visible())
        loginRizky()
        assertTrue(visible())
    }

    // Skenario 13
    @Test
    fun adminNotificationIsShownToAdminButNotToParticipants() {
        loginAhmad()
        LocalSessionRepository.submitOrganizerVerification(
            organizationName = "Komunitas Android UII",
            position = "Ketua Umum",
            facultyUnit = "Fakultas Teknologi Industri",
            documentFileName = "SK_Android_UII.pdf",
            notes = ""
        )
        fun visible() = NotifikasiViewModel().uiState.value.notifications
            .any { it.message.contains("Komunitas Android UII") }

        assertFalse("Pemohon tidak menerima notifikasi antrean Admin", visible())
        loginSiti()
        assertFalse(visible())
        loginAdmin()
        assertTrue(visible())
    }

    // Skenario 14
    @Test
    fun unreadCountAndMarkAllReadAreScopedToTheActiveAccount() {
        val siti = loginSiti()
        register("evt-popular-01", siti)
        val vm = NotifikasiViewModel()
        val home = BerandaViewModel()
        assertEquals(1, vm.uiState.value.unreadCount)
        assertEquals(1, home.uiState.value.unreadNotificationCount)

        vm.markAllRead()
        assertEquals(0, vm.uiState.value.unreadCount)

        loginAhmad()
        assertEquals(3, vm.uiState.value.unreadCount)
        assertEquals(3, home.uiState.value.unreadNotificationCount)
    }

    @Test
    fun markingAnotherAccountsNotificationAsReadIsIgnored() {
        loginSiti()
        NotifikasiViewModel().markRead("notif-1")

        loginAhmad()
        assertEquals(3, NotifikasiViewModel().uiState.value.unreadCount)
    }

    // ---------- Siklus hidup akun ----------

    // Skenario 15 & 17: ViewModel yang sama dipakai lintas akun karena bercakupan Activity
    @Test
    fun switchingAccountRefreshesHistoryAndNotificationsInTheSameViewModel() {
        loginAhmad()
        val notifications = NotifikasiViewModel()
        val history = RiwayatViewModel()
        val ahmadNotifIds = notifications.uiState.value.notifications.map { it.id }.toSet()
        val ahmadHistoryIds = history.items().map { it.id }.toSet()
        assertTrue(ahmadNotifIds.isNotEmpty() && ahmadHistoryIds.isNotEmpty())

        LocalSessionRepository.logout()
        assertTrue(notifications.uiState.value.notifications.isEmpty())
        assertTrue(history.items().isEmpty())

        loginSiti()
        assertTrue(notifications.uiState.value.notifications.none { it.id in ahmadNotifIds })
        assertTrue(history.items().none { it.id in ahmadHistoryIds })
    }

    // Skenario 16
    @Test
    fun certificateScreenStateOfAhmadIsGoneAfterSitiLogsIn() {
        loginAhmad()
        val vm = SertifikatViewModel()
        vm.openPreview("cert-001")
        vm.onPdfSaved("cert-001", "content://ahmad/1", "Downloads/Deventra/ahmad.pdf", 1_024L)
        assertEquals("cert-001", vm.startPdfExport("cert-001")?.id)
        assertEquals("cert-001", vm.uiState.value.previewCertificate?.id)

        LocalSessionRepository.logout()
        loginSiti()

        val state = vm.uiState.value
        assertTrue(state.certificates.isEmpty())
        assertNull(state.previewCertificate)
        assertNull(state.downloadFeedback)
        assertNull(state.lastSavedCertificateId)
        assertFalse(state.isExportingPdf)
    }

    // Skenario 18
    @Test
    fun logoutKeepsDataOfEveryAccount() {
        val siti = loginSiti()
        register("evt-popular-01", siti)
        issueCertificate("tkt-org-101")
        val certificates = SertifikatViewModel().uiState.value.certificates
        val history = RiwayatViewModel().items()
        val notifications = NotifikasiViewModel().uiState.value.notifications

        LocalSessionRepository.logout()
        loginAhmad()
        assertEquals(3, SertifikatViewModel().uiState.value.certificates.size)
        LocalSessionRepository.logout()
        loginSiti()

        assertEquals(certificates, SertifikatViewModel().uiState.value.certificates)
        assertEquals(history, RiwayatViewModel().items())
        assertEquals(notifications, NotifikasiViewModel().uiState.value.notifications)
    }
}
