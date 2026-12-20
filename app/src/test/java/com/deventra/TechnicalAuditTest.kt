package com.deventra

import com.deventra.core.auth.DemoAccounts
import com.deventra.core.components.DeventraQrMatrixGenerator
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import com.deventra.data.repository.RegistrationResult
import com.deventra.feature.participant.certificates.SertifikatViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TechnicalAuditTest {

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

    @Test
    fun qrCodeGeneratedByZxingCanBeDecodedByRealZxingReader() {
        val regResult = ParticipantEventRepository.registerForEvent("evt-popular-01", DemoAccounts.peserta, nowMillis = 0L)
        assertTrue(regResult is RegistrationResult.Success)
        val createdTicket = (regResult as RegistrationResult.Success).ticket

        val ticketsToVerify = listOf(
            ParticipantEventRepository.getTicketById("tkt-001")!!,
            createdTicket
        )

        ticketsToVerify.forEach { ticket ->
            val matrix = DeventraQrMatrixGenerator.generate(ticket.qrPayload)
            val decoded = DeventraQrMatrixGenerator.decodeFromMatrix(matrix, scale = 10)
            assertNotNull("QR Code harus dapat didekode oleh ZXing QRCodeReader", decoded)
            assertEquals(ticket.qrPayload, decoded)
        }
    }

    @Test
    fun qrPayloadContainsNoPersonalInformation() {
        val regResult = ParticipantEventRepository.registerForEvent("evt-explore-01", DemoAccounts.peserta, nowMillis = 0L)
            as RegistrationResult.Success
        val allTickets = ParticipantEventRepository.tickets.value + regResult.ticket

        allTickets.forEach { ticket ->
            val payload = ticket.qrPayload
            assertTrue("Payload harus berformat token opak dvtr://v1/t/...", payload.startsWith("dvtr://v1/t/"))
            assertFalse("Payload tidak boleh memuat nama peserta", payload.contains(ticket.participantName, ignoreCase = true))
            assertFalse("Payload tidak boleh memuat NIM peserta", payload.contains(ticket.participantNim, ignoreCase = true))
            assertFalse("Payload tidak boleh memuat email peserta", payload.contains(ticket.participantEmail, ignoreCase = true))
            assertFalse("Payload tidak boleh memuat domain email UII", payload.contains("uii.ac.id", ignoreCase = true))
            assertFalse("Payload tidak boleh memuat nomor tiket langsung", payload.contains(ticket.ticketCode, ignoreCase = true))
        }
    }

    @Test
    fun qrPayloadCanResolveTicketInRepository() {
        val created = (ParticipantEventRepository.registerForEvent("evt-rec-01", DemoAccounts.peserta, nowMillis = 0L)
            as RegistrationResult.Success).ticket

        val matrix = DeventraQrMatrixGenerator.generate(created.qrPayload)
        val decoded = DeventraQrMatrixGenerator.decodeFromMatrix(matrix)!!
        val resolvedTicket = ParticipantEventRepository.findTicketByQrPayload(decoded)

        assertNotNull(resolvedTicket)
        assertEquals(created.id, resolvedTicket?.id)
        assertEquals(created.ticketCode, resolvedTicket?.ticketCode)
    }

    @Test
    fun certificateSavedMetadataUpdatesViewModelState() {
        val vm = SertifikatViewModel()
        val certId = vm.uiState.value.certificates.first().id

        vm.onPdfSaved(
            certificateId = certId,
            savedUri = "content://media/external/downloads/1001",
            displayPath = "Downloads/Deventra/Sertifikat_Seminar_Inovasi_AI_UII.pdf",
            byteSize = 48_250L
        )

        val updated = vm.uiState.value.certificates.first { it.id == certId }
        assertTrue(updated.isDownloaded)
        assertEquals("content://media/external/downloads/1001", updated.savedUri)
        assertEquals("Downloads/Deventra/Sertifikat_Seminar_Inovasi_AI_UII.pdf", updated.savedDisplayPath)
        assertTrue(vm.uiState.value.downloadFeedback?.contains("Downloads/Deventra/") == true)
    }
}
