package com.deventra.feature.organizer.checkin

import com.deventra.data.model.CheckInResultType
import com.deventra.data.model.CheckInValidationResult
import com.deventra.data.model.TicketStatus
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

/**
 * Peserta bisa mendaftar di HP lain sesaat sebelum dipindai. Kode yang belum dikenal HP panitia
 * harus dicek ke server dulu, bukan langsung ditolak.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class CheckInRefreshTest {

    @Before
    fun reset() {
        LocalSessionRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalOrganizerEventRepository.resetToSeed()
        LocalAdminRepository.resetToSeed()
    }

    /** Tiket aktif yang baru ada di server (didaftarkan di HP lain): disembunyikan dari HP ini. */
    private fun ticketRegisteredElsewhere(): Triple<String, String, () -> Unit> {
        val all = ParticipantEventRepository.tickets.value
        val ticket = all.first { it.status == TicketStatus.AKTIF && it.eventId == "evt-featured-01" }
        ParticipantEventRepository.replaceTickets(all - ticket)
        return Triple(ticket.qrPayload, ticket.eventId) { ParticipantEventRepository.replaceTickets(all) }
    }

    private fun loginPanitia() {
        LocalSessionRepository.login("panitia.fti@students.uii.ac.id", "panitia123")
    }

    @Test
    fun `kode yang belum dikenal dicek ke server dulu lalu diterima`() = runTest(UnconfinedTestDispatcher()) {
        val (qr, eventId, serverHasIt) = ticketRegisteredElsewhere()
        loginPanitia()
        var refreshed = 0
        val vm = CheckInViewModel(
            isOnline = { true },
            refreshFromServer = { refreshed++; serverHasIt(); true },
            refreshScope = this
        )
        vm.loadEvent(eventId)

        var result: CheckInValidationResult? = null
        vm.processScannedPayload(qr) { result = it }

        assertEquals(1, refreshed)
        assertEquals(CheckInResultType.BERHASIL, result?.type)
    }

    @Test
    fun `kode yang sudah dikenal tidak memuat ulang`() = runTest(UnconfinedTestDispatcher()) {
        loginPanitia()
        val ticket = ParticipantEventRepository.tickets.value.first()
        var refreshed = false
        val vm = CheckInViewModel(isOnline = { true }, refreshFromServer = { refreshed = true; true }, refreshScope = this)
        vm.loadEvent(ticket.eventId)

        vm.processScannedPayload(ticket.qrPayload) { }

        assertFalse(refreshed)
    }
}
