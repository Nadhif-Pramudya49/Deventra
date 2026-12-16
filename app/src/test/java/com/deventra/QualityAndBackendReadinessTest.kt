package com.deventra

import com.deventra.core.auth.DemoAccounts
import com.deventra.core.config.AppEnvironmentConfig
import com.deventra.core.config.EnvironmentSettings
import com.deventra.core.di.DeventraServiceLocator
import com.deventra.core.export.DeventraCsvExporter
import com.deventra.core.time.EventDeadlineValidator
import com.deventra.data.model.AdminAuditActionType
import com.deventra.data.model.AdminAuditLog
import com.deventra.data.model.DemoEventRepository
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.EventAttendanceSummary
import com.deventra.data.model.EventCategory
import com.deventra.data.model.EventPublishStatus
import com.deventra.data.model.TicketStatus
import com.deventra.data.model.UserRole
import com.deventra.data.repository.AuthResult
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import com.deventra.data.repository.RegistrationResult
import com.deventra.feature.organizer.events.BuatAcaraViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class QualityAndBackendReadinessTest {

    @Before
    fun setup() {
        LocalSessionRepository.resetForTest()
        ParticipantEventRepository.resetForTest()
        LocalOrganizerEventRepository.resetForTest()
        LocalAdminRepository.resetForTest()
        DeventraServiceLocator.resetToDefaults()
    }

    @After
    fun tearDown() {
        AppEnvironmentConfig.resetToDefault()
        DeventraServiceLocator.resetToDefaults()
        LocalAdminRepository.resetForTest()
        LocalOrganizerEventRepository.resetForTest()
        ParticipantEventRepository.resetForTest()
        LocalSessionRepository.resetForTest()
    }

    @Test
    fun csvExporterBuildsEscapedAttendeesReportAndAuditCsv() {
        val attendee = DigitalTicket(
            id = "tkt-csv-1",
            ticketCode = "DEV-2026-901",
            eventId = "evt-featured-01",
            eventTitle = "Seminar Nasional, FTI \"UII\"",
            eventCategory = EventCategory.SEMINAR,
            eventDateTime = "18 Oktober 2024 • 08:30 WIB",
            eventLocation = "Auditorium Kahar Muzakir UII",
            organizer = "BEM FTI UII",
            participantId = DemoAccounts.peserta.id,
            participantName = "Fulan, S.T.",
            participantNim = "21523099",
            participantEmail = "21523099@students.uii.ac.id",
            status = TicketStatus.SUDAH_CHECK_IN,
            qrPayload = "dvtr://v1/t/test01",
            registeredAt = "12 Okt 2026",
            checkedInAt = "08:25 WIB",
            participantFaculty = "Fakultas Teknologi Industri"
        )

        val attendeesCsv = DeventraCsvExporter.buildAttendeesCsv(
            eventTitle = "Seminar Nasional, FTI \"UII\"",
            attendees = listOf(attendee)
        )
        assertTrue(attendeesCsv.contains("\"Seminar Nasional, FTI \"\"UII\"\"\""))
        assertTrue(attendeesCsv.contains("\"Fulan, S.T.\""))
        assertTrue(attendeesCsv.contains("DEV-2026-901"))

        val summary = EventAttendanceSummary(
            event = DemoEventRepository.featuredEvent,
            totalRegistered = 1,
            totalCheckedIn = 1,
            totalNotCheckedIn = 0,
            attendancePercentage = 100f,
            facultyBreakdown = emptyList(),
            attendees = listOf(attendee)
        )
        val reportCsv = DeventraCsvExporter.buildAttendanceReportCsv(summary)
        assertTrue(reportCsv.contains("100.0%"))
        assertTrue(reportCsv.contains("Hadir"))

        val auditCsv = DeventraCsvExporter.buildAdminAuditCsv(
            listOf(
                AdminAuditLog(
                    id = "aud-1",
                    actionType = AdminAuditActionType.MODERASI_ACARA,
                    title = "Publikasi Disetujui",
                    details = "Acara disetujui oleh admin, siap tayang",
                    targetId = "evt-1",
                    adminId = DemoAccounts.admin.id,
                    adminName = DemoAccounts.admin.name,
                    adminEmail = DemoAccounts.admin.email,
                    timestamp = "12 Des 2026"
                )
            )
        )
        assertTrue(auditCsv.contains("Moderasi Acara"))
        assertTrue(auditCsv.contains("\"Acara disetujui oleh admin, siap tayang\""))
        assertEquals("Peserta_Workshop_AI_UII.csv", DeventraCsvExporter.sanitizeFileName("Peserta", "Workshop AI UII!@#"))
    }

    @Test
    fun registrationBlockedWhenDeadlinePassedOrEventUnpublished() {
        val now = 1_700_000_000_000L
        val pastDeadlineEvent = DemoEventRepository.featuredEvent.copy(
            id = "evt-expired-deadline",
            registrationDeadline = "01 Januari 2024",
            registrationDeadlineEpochMillis = now - 86_400_000L,
            publishStatus = EventPublishStatus.DIPUBLIKASIKAN
        )
        ParticipantEventRepository.syncEventToParticipantCatalog(pastDeadlineEvent)

        val loginRes = LocalSessionRepository.login(DemoAccounts.peserta.email, "deventra123")
        assertTrue(loginRes is AuthResult.Success)

        val regExpired = ParticipantEventRepository.registerForEvent(
            eventId = pastDeadlineEvent.id,
            user = DemoAccounts.peserta,
            nowMillis = now
        )
        assertTrue(regExpired is RegistrationResult.Error)
        assertTrue((regExpired as RegistrationResult.Error).message.contains("Batas waktu pendaftaran"))

        val draftEvent = DemoEventRepository.featuredEvent.copy(
            id = "evt-draft-only",
            publishStatus = EventPublishStatus.MENUNGGU_TINJAUAN
        )
        // Tidak disinkronkan ke katalog sebagai DIPUBLIKASIKAN, atau jika ada status non-published tetap ditolak
        val notPublishedReg = ParticipantEventRepository.registerForEvent(
            eventId = draftEvent.id,
            user = DemoAccounts.peserta,
            nowMillis = now
        )
        assertTrue(notPublishedReg is RegistrationResult.Error)
    }

    @Test
    fun buatAcaraSyncsActiveAdminCategoriesAndRejectsInvalidDeadlineOrder() {
        LocalSessionRepository.login(DemoAccounts.panitiaTerverifikasi.email, "panitia123")
        val vm = BuatAcaraViewModel()

        assertTrue(vm.uiState.value.selectableCategories.contains(EventCategory.FESTIVAL))
        val festivalConfig = LocalAdminRepository.categories.value.first { it.linkedCategory == EventCategory.FESTIVAL }
        LocalAdminRepository.setCategoryActive(festivalConfig.id, isActive = false, admin = DemoAccounts.admin)
        assertFalse(vm.uiState.value.selectableCategories.contains(EventCategory.FESTIVAL))

        val eventMillis = EventDeadlineValidator.futureDateMillis(5)
        val invalidDeadlineMillis = EventDeadlineValidator.futureDateMillis(8)
        vm.onTitleChange("Seminar Arsitektur Digital UII")
        vm.onLocationChange("Auditorium FTSP UII")
        vm.setEventAndDeadlineEpochMillis(eventMillis = eventMillis, deadlineMillis = invalidDeadlineMillis)

        var successCalled = false
        vm.submit(publishDirectly = true) { successCalled = true }

        assertFalse(successCalled)
        assertNotNull(vm.uiState.value.deadlineError)
    }

    @Test
    fun sessionTokenLifecycleAndReleaseConfigSeparationWorkCorrectly() {
        assertNull(LocalSessionRepository.currentToken.value)

        val auth = LocalSessionRepository.login(DemoAccounts.peserta.email, "deventra123")
        assertTrue(auth is AuthResult.Success)
        val token = LocalSessionRepository.currentToken.value
        assertNotNull(token)
        assertEquals(DemoAccounts.peserta.id, token?.userId)
        assertEquals(UserRole.PESERTA, token?.role)
        assertFalse(token!!.isExpired())
        assertTrue(token.accessToken.isNotBlank())
        assertEquals(token, DeventraServiceLocator.tokenStore.currentToken.value)

        LocalSessionRepository.logout()
        assertNull(LocalSessionRepository.currentToken.value)

        AppEnvironmentConfig.setForTest(
            EnvironmentSettings(
                isDemoModeEnabled = false,
                allowDemoQuickLogin = false,
                apiBaseUrl = "https://api.deventra.uii.ac.id/v1/"
            )
        )
        assertFalse(AppEnvironmentConfig.isDemoModeEnabled)
        assertFalse(AppEnvironmentConfig.allowDemoQuickLogin)

        AppEnvironmentConfig.resetToDefault()
        assertNotNull(DeventraServiceLocator.sessionRepository)
        assertNotNull(DeventraServiceLocator.participantRepository)
        assertNotNull(DeventraServiceLocator.organizerRepository)
        assertNotNull(DeventraServiceLocator.adminRepository)
    }
}
