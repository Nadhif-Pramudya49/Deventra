package com.deventra

import com.deventra.core.auth.DemoAccounts
import com.deventra.core.components.DeventraQrMatrixGenerator
import com.deventra.core.time.DeventraDates
import com.deventra.data.model.AttendanceStatus
import com.deventra.data.model.EventCategory
import com.deventra.data.model.EventDateFilter
import com.deventra.data.model.TicketStatus
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import com.deventra.data.repository.RegistrationResult
import com.deventra.feature.participant.certificates.SertifikatViewModel
import com.deventra.feature.participant.detail.DetailAcaraViewModel
import com.deventra.feature.participant.explore.JelajahiViewModel
import com.deventra.feature.participant.history.HistoryFilter
import com.deventra.feature.participant.history.RiwayatViewModel
import com.deventra.feature.participant.tickets.TiketViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ParticipantStage3Test {

    @Before
    fun setup() {
        LocalSessionRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalSessionRepository.login(DemoAccounts.peserta.email, "deventra123")
    }

    @After
    fun tearDown() {
        ParticipantEventRepository.resetToSeed()
        LocalSessionRepository.resetToSeed()
    }

    /** Buka batas pendaftaran acara agar skenario tidak bergantung pada jam sistem. */
    private fun openRegistration(eventId: String) {
        val event = ParticipantEventRepository.getEventById(eventId) ?: return
        ParticipantEventRepository.syncEventToParticipantCatalog(
            event.copy(registrationDeadlineEpochMillis = Long.MAX_VALUE)
        )
    }

    @Test
    fun jelajahiFiltersByQueryCategoryDateAndLocation() {
        val vm = JelajahiViewModel()
        assertTrue(vm.uiState.value.events.size >= 8)

        vm.onCategorySelected(EventCategory.KOMPETISI)
        assertTrue(vm.uiState.value.events.isNotEmpty())
        assertTrue(vm.uiState.value.events.all { it.category == EventCategory.KOMPETISI })

        vm.onLocationSelected("Gedung FTI UII")
        assertTrue(vm.uiState.value.events.any { it.id == "evt-explore-01" })

        vm.onDateFilterSelected("Hari Ini")
        // Seluruh acara demo dijadwalkan hari ini, jadi filter Hari Ini tetap memuatnya
        assertTrue(vm.uiState.value.events.any { it.id == "evt-explore-01" })
        assertTrue(vm.uiState.value.events.all { it.dateBucket == EventDateFilter.HARI_INI })

        vm.resetFilters()
        vm.onSearchQueryChange("Bedah Buku")
        assertEquals(1, vm.uiState.value.events.size)
        assertEquals("evt-explore-04", vm.uiState.value.events.first().id)
    }

    @Test
    fun registerEventCreatesUniqueTicketAndDecrementsQuota() {
        val detailVm = DetailAcaraViewModel()
        val tiketVm = TiketViewModel()

        val initialUnread = LocalSessionRepository.notifications.value.count { !it.isRead }
        val initialUpcoming = tiketVm.uiState.value.upcomingTickets.size

        openRegistration("evt-popular-01")
        detailVm.loadEvent("evt-popular-01")
        val initialRemaining = detailVm.uiState.value.event.remainingQuota
        assertNull(detailVm.uiState.value.existingTicket)

        detailVm.submitRegistration()

        val createdTicket = detailVm.uiState.value.confirmedTicket
        assertNotNull(createdTicket)
        assertEquals(TicketStatus.AKTIF, createdTicket?.status)
        assertEquals("evt-popular-01", createdTicket?.eventId)
        assertEquals(initialRemaining - 1, detailVm.uiState.value.event.remainingQuota)
        assertEquals(initialUpcoming + 1, tiketVm.uiState.value.upcomingTickets.size)
        assertEquals(initialUnread + 1, LocalSessionRepository.notifications.value.count { !it.isRead })
    }

    @Test
    fun duplicateRegistrationIsBlockedAndReturnsExistingTicket() {
        val user = DemoAccounts.peserta
        val first = ParticipantEventRepository.registerForEvent("evt-explore-01", user, nowMillis = 0L)
        assertTrue(first is RegistrationResult.Success)
        val remainingAfterFirst = ParticipantEventRepository.getEventById("evt-explore-01")!!.remainingQuota

        val second = ParticipantEventRepository.registerForEvent("evt-explore-01", user, nowMillis = 0L)
        assertTrue(second is RegistrationResult.AlreadyRegistered)
        val existing = (second as RegistrationResult.AlreadyRegistered).existingTicket
        assertEquals((first as RegistrationResult.Success).ticket.id, existing.id)
        assertEquals(
            remainingAfterFirst,
            ParticipantEventRepository.getEventById("evt-explore-01")!!.remainingQuota
        )
    }

    @Test
    fun fullQuotaEventRejectsRegistration() {
        val detailVm = DetailAcaraViewModel()
        openRegistration("evt-explore-04")
        detailVm.loadEvent("evt-explore-04")
        assertTrue(detailVm.uiState.value.event.isQuotaFull)

        detailVm.submitRegistration()

        assertNull(detailVm.uiState.value.confirmedTicket)
        assertNotNull(detailVm.uiState.value.registrationError)
        assertTrue(detailVm.uiState.value.registrationError!!.contains("penuh", ignoreCase = true))
    }

    @Test
    fun qrMatrixIsDeterministicAndUniquePerTicket() {
        val first = ParticipantEventRepository.registerForEvent("evt-popular-01", DemoAccounts.peserta, nowMillis = 0L)
            as RegistrationResult.Success
        val second = ParticipantEventRepository.registerForEvent("evt-rec-01", DemoAccounts.peserta, nowMillis = 0L)
            as RegistrationResult.Success

        val matrixA1 = DeventraQrMatrixGenerator.generate(first.ticket.qrPayload)
        val matrixA2 = DeventraQrMatrixGenerator.generate(first.ticket.qrPayload)
        val matrixB = DeventraQrMatrixGenerator.generate(second.ticket.qrPayload)

        assertTrue(matrixA1.size >= 21)
        assertEquals(matrixA1.size, matrixA1[0].size)
        assertTrue(matrixA1.contentDeepEquals(matrixA2))
        assertFalse(matrixA1.contentDeepEquals(matrixB))
    }

    @Test
    fun tiketSayaSeparatesUpcomingAndCompletedAndSupportsCancel() {
        val tiketVm = TiketViewModel()
        assertTrue(tiketVm.uiState.value.upcomingTickets.isNotEmpty())
        assertTrue(tiketVm.uiState.value.completedTickets.isNotEmpty())
        assertTrue(tiketVm.uiState.value.upcomingTickets.none { it.isEventCompleted })
        assertTrue(tiketVm.uiState.value.completedTickets.all { it.isEventCompleted })

        val activeTicket = tiketVm.uiState.value.upcomingTickets.first { it.status == TicketStatus.AKTIF }
        // Pembatalan hanya sah sebelum acara dimulai; geser jadwal acara ke besok untuk skenario ini.
        ParticipantEventRepository.syncEventToParticipantCatalog(
            ParticipantEventRepository.getEventById(activeTicket.eventId)!!.copy(dateTime = DeventraDates.dateTime(1, 9))
        )
        val quotaBeforeCancel = ParticipantEventRepository.getEventById(activeTicket.eventId)!!.remainingQuota

        tiketVm.cancelTicket(activeTicket.id)

        val cancelled = ParticipantEventRepository.getTicketById(activeTicket.id)
        assertEquals(TicketStatus.DIBATALKAN, cancelled?.status)
        assertEquals(
            quotaBeforeCancel + 1,
            ParticipantEventRepository.getEventById(activeTicket.eventId)!!.remainingQuota
        )
    }

    @Test
    fun riwayatAktivitasFiltersByAttendanceAndCalculatesKpi() {
        val riwayatVm = RiwayatViewModel()
        assertEquals(3, riwayatVm.uiState.value.totalActivities)
        assertEquals(3, riwayatVm.uiState.value.certificatesEarned)
        assertEquals(2, riwayatVm.uiState.value.upcomingTicketCount)

        riwayatVm.selectFilter(HistoryFilter.HADIR)
        val hadirItems = riwayatVm.uiState.value.groupedHistory.values.flatten()
        assertEquals(2, hadirItems.size)
        assertTrue(hadirItems.all { it.attendanceStatus == AttendanceStatus.HADIR })

        riwayatVm.selectFilter(HistoryFilter.TIDAK_HADIR)
        val tidakHadirItems = riwayatVm.uiState.value.groupedHistory.values.flatten()
        assertEquals(1, tidakHadirItems.size)
        assertEquals(AttendanceStatus.TIDAK_HADIR, tidakHadirItems.first().attendanceStatus)
    }

    @Test
    fun sertifikatPreviewAndSimulatedPdfDownloadUpdatesState() {
        val vm = SertifikatViewModel()
        assertEquals(3, vm.uiState.value.certificates.size)

        val targetId = vm.uiState.value.certificates.first().id
        vm.openPreview(targetId)
        assertEquals(targetId, vm.uiState.value.previewCertificate?.id)

        vm.downloadCertificatePdf(targetId)
        assertNotNull(vm.uiState.value.downloadFeedback)
        assertTrue(vm.uiState.value.certificates.first { it.id == targetId }.isDownloaded)
        assertTrue(vm.uiState.value.previewCertificate?.isDownloaded == true)
    }
}
