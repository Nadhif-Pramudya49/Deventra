package com.deventra

import com.deventra.core.auth.DemoAccounts
import com.deventra.data.model.TicketStatus
import com.deventra.data.model.UserRole
import com.deventra.data.repository.AuthResult
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import com.deventra.data.repository.RegistrationResult
import com.deventra.feature.auth.AuthViewModel
import com.deventra.feature.organizer.certificates.KelolaSertifikatViewModel
import com.deventra.feature.organizer.checkin.CheckInViewModel
import com.deventra.feature.organizer.dashboard.RingkasanPanitiaViewModel
import com.deventra.feature.organizer.participants.DaftarPesertaViewModel
import com.deventra.feature.organizer.report.LaporanKehadiranViewModel
import com.deventra.feature.participant.certificates.SertifikatViewModel
import com.deventra.feature.participant.detail.DetailAcaraViewModel
import com.deventra.feature.participant.history.RiwayatViewModel
import com.deventra.feature.participant.profile.ProfilViewModel
import com.deventra.feature.participant.tickets.TiketViewModel
import com.deventra.feature.shared.NotifikasiViewModel
import com.deventra.feature.shared.SettingsViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Tahap 1 — siklus hidup akun dan larangan fallback kepemilikan ke akun demo. */
class AccountLifecycleStage1Test {

    private val featuredEventId = "evt-featured-01"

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

    private fun login(email: String, password: String = "deventra123") {
        assertTrue(LocalSessionRepository.login(email, password) is AuthResult.Success)
    }

    private fun loginAhmad() = login("21523001@students.uii.ac.id")
    private fun loginSiti() = login("21523042@students.uii.ac.id")
    private fun loginRizky() = login("22523018@students.uii.ac.id")
    private fun loginPanitia() = login("panitia.fti@students.uii.ac.id", "panitia123")

    // ---------- Tanpa sesi: tidak ada fallback ke akun demo ----------

    @Test
    fun withoutSessionNoAccountDataIsShown() {
        assertTrue(SertifikatViewModel().uiState.value.certificates.isEmpty())
        assertTrue(RiwayatViewModel().uiState.value.groupedHistory.isEmpty())
        assertTrue(NotifikasiViewModel().uiState.value.notifications.isEmpty())
        assertTrue(TiketViewModel().uiState.value.upcomingTickets.isEmpty())
        assertEquals("", ProfilViewModel().profilState.value.user.id)
        assertNull(DetailAcaraViewModel().uiState.value.existingTicket)
    }

    @Test
    fun registeringWithoutSessionCreatesNoTicketForAnyone() {
        val before = ParticipantEventRepository.tickets.value
        val vm = DetailAcaraViewModel()
        vm.loadEvent("evt-popular-01")

        vm.submitRegistration()

        assertEquals(before, ParticipantEventRepository.tickets.value)
        assertNull(vm.uiState.value.confirmedTicket)
        assertNotNull(vm.uiState.value.registrationError)
    }

    @Test
    fun organizerActionsWithoutSessionAreRejected() {
        val certificatesBefore = ParticipantEventRepository.certificates.value

        KelolaSertifikatViewModel().issueForTicket("tkt-org-101")
        CheckInViewModel().processScannedPayload(com.deventra.data.model.DemoTicketCodes.code(88423)) {}

        assertEquals(certificatesBefore, ParticipantEventRepository.certificates.value)
        assertEquals(
            TicketStatus.AKTIF,
            ParticipantEventRepository.getTicketById("tkt-org-102")?.status
        )
    }

    @Test
    fun certificateIsNotIssuedWhenTicketOwnerAccountDoesNotExist() {
        val newcomer = (
            LocalSessionRepository.register(
                "Budi Santoso", "22523015", "22523015@students.uii.ac.id", "rahasia123",
                "Fakultas Teknologi Industri", "Informatika", "081234567890"
            ) as AuthResult.Success
            ).account
        val ticket = (
            ParticipantEventRepository.registerForEvent(featuredEventId, newcomer, nowMillis = 0L)
                as RegistrationResult.Success
            ).ticket
        LocalSessionRepository.resetToSeed()

        val result = LocalOrganizerEventRepository.issueCertificateForTicket(
            featuredEventId, ticket.id, requireCheckIn = false,
            organizer = DemoAccounts.panitiaTerverifikasi
        )

        assertTrue(result.isFailure)
        assertTrue(ParticipantEventRepository.certificates.value.none { it.ticketId == ticket.id })
    }

    // ---------- Kepemilikan tiket dan berkas PDF ----------

    @Test
    fun anotherAccountsTicketCannotBeOpenedOrCancelled() {
        loginSiti()
        val vm = TiketViewModel()

        assertNull(vm.findTicket("tkt-001"))
        vm.cancelTicket("tkt-001")

        assertEquals(TicketStatus.AKTIF, ParticipantEventRepository.getTicketById("tkt-001")?.status)
    }

    @Test
    fun onlyTheEventOrganizerCanStoreTheIssuedPdf() {
        loginPanitia()
        val managed = KelolaSertifikatViewModel()
        managed.issueForTicket("tkt-org-101")
        val cert = ParticipantEventRepository.certificates.value.first { it.ticketId == "tkt-org-101" }

        loginRizky()
        managed.onPdfSaved(cert.id, "content://x/1", "Downloads/x.pdf", 1_024L)
        assertNull(ParticipantEventRepository.certificates.value.first { it.id == cert.id }.savedUri)

        loginPanitia()
        managed.onPdfSaved(cert.id, "content://x/2", "Downloads/x.pdf", 1_024L)
        assertEquals(
            "content://x/2",
            ParticipantEventRepository.certificates.value.first { it.id == cert.id }.savedUri
        )
    }

    // ---------- Pergantian akun ----------

    @Test
    fun loginFormForgetsCredentialsAfterSuccessfulLogin() {
        val vm = AuthViewModel()
        vm.onLoginEmailChange("21523001@students.uii.ac.id")
        vm.onLoginPasswordChange("deventra123")
        vm.submitLogin { _, _ -> }

        assertEquals("", vm.loginState.value.password)
        assertEquals("", vm.loginState.value.email)
    }

    @Test
    fun rememberMeKeepsTheEmailButNeverThePassword() {
        val vm = AuthViewModel()
        vm.onLoginEmailChange("21523001@students.uii.ac.id")
        vm.onLoginPasswordChange("deventra123")
        vm.onRememberMeChange(true)
        vm.submitLogin { _, _ -> }

        assertEquals("21523001@students.uii.ac.id", vm.loginState.value.email)
        assertEquals("", vm.loginState.value.password)
    }

    @Test
    fun preferencesAreStoredPerAccount() {
        loginAhmad()
        val settings = SettingsViewModel()
        settings.updateNotifPrefs { it.copy(campusAnnouncements = true) }
        settings.updatePrivacyPrefs { it.copy(showInAttendeeList = false) }

        loginSiti()
        assertFalse(settings.notifSettingsState.value.prefs.campusAnnouncements)
        assertTrue(settings.privacyState.value.prefs.showInAttendeeList)

        loginAhmad()
        assertTrue(settings.notifSettingsState.value.prefs.campusAnnouncements)
        assertFalse(settings.privacyState.value.prefs.showInAttendeeList)
    }

    @Test
    fun typedSettingsInputIsDiscardedWhenTheAccountChanges() {
        loginAhmad()
        val settings = SettingsViewModel()
        settings.onOldPasswordChange("deventra123")
        settings.onNewPasswordChange("sandibaru123")
        settings.onHelpMessageChange("Kendala pribadi milik Ahmad")

        LocalSessionRepository.logout()
        loginSiti()

        assertEquals("", settings.privacyState.value.oldPassword)
        assertEquals("", settings.privacyState.value.newPassword)
        assertEquals("", settings.helpState.value.message)
    }

    @Test
    fun profileFormsDoNotCarryOverToTheNextAccount() {
        loginAhmad()
        val vm = ProfilViewModel()
        vm.prepareEditProfile()
        vm.prepareVerificationForm()
        vm.onVerificationOrgChange("Komunitas Android UII")
        vm.onVerificationPositionChange("Ketua Umum")
        vm.submitVerification()

        loginRizky()

        assertEquals("", vm.editState.value.fullName)
        assertEquals("", vm.verificationState.value.position)
        vm.prepareVerificationForm()
        assertEquals("HMIF UII", vm.verificationState.value.organizationName)
        assertEquals("", vm.verificationState.value.position)
    }

    @Test
    fun registrationConfirmationDoesNotCarryOverToTheNextAccount() {
        loginAhmad()
        ParticipantEventRepository.syncEventToParticipantCatalog(
            ParticipantEventRepository.getEventById("evt-popular-01")!!.copy(registrationDeadlineEpochMillis = Long.MAX_VALUE)
        )
        val vm = DetailAcaraViewModel()
        vm.loadEvent("evt-popular-01")
        vm.submitRegistration()
        assertNotNull(vm.uiState.value.confirmedTicket)

        loginSiti()

        assertNull(vm.uiState.value.confirmedTicket)
        assertNull(vm.uiState.value.existingTicket)
    }

    @Test
    fun organizerPanelsDoNotShowAnotherOrganizersParticipants() {
        loginPanitia()
        val checkIn = CheckInViewModel()
        val dashboard = RingkasanPanitiaViewModel()
        val attendees = DaftarPesertaViewModel()
        val certificates = KelolaSertifikatViewModel()
        val report = LaporanKehadiranViewModel()
        checkIn.processScannedPayload(com.deventra.data.model.DemoTicketCodes.code(88423)) {}
        assertTrue(dashboard.uiState.value.recentActivities.any { "Muhammad Rizky" in it.title })
        assertNotNull(checkIn.uiState.value.lastResult)
        assertTrue(attendees.uiState.value.filteredAttendees.isNotEmpty())
        assertTrue(certificates.uiState.value.rows.isNotEmpty())
        assertTrue(report.uiState.value.filteredParticipants.isNotEmpty())

        loginSiti() // Panitia terverifikasi tanpa acara

        assertNull(checkIn.uiState.value.lastResult)
        assertTrue(dashboard.uiState.value.recentActivities.isEmpty())
        assertTrue(attendees.uiState.value.filteredAttendees.isEmpty())
        assertTrue(certificates.uiState.value.rows.isEmpty())
        assertTrue(report.uiState.value.filteredParticipants.isEmpty())

        loginPanitia()
        assertTrue(dashboard.uiState.value.recentActivities.any { "Muhammad Rizky" in it.title })
    }

    @Test
    fun roleChangeKeepsTheAccountsOwnDataUntouched() {
        loginRizky()
        val history = RiwayatViewModel()
        val historyBefore = history.uiState.value.groupedHistory
        assertTrue(historyBefore.isNotEmpty())

        LocalAdminRepository.approveOrganizerVerification("ver-001", DemoAccounts.admin).getOrThrow()

        assertEquals(UserRole.PANITIA, LocalSessionRepository.currentUser.value?.role)
        assertEquals(historyBefore, history.uiState.value.groupedHistory)
        assertTrue(SertifikatViewModel().uiState.value.certificates.isEmpty())
        assertEquals(
            listOf("Verifikasi Panitia"),
            NotifikasiViewModel().uiState.value.notifications.map { it.category }
        )
    }
}
