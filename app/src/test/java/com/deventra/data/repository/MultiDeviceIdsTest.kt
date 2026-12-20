package com.deventra.data.repository

import com.deventra.core.auth.DemoAccounts
import com.deventra.data.model.UserAccount
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Beberapa HP memuat data yang sama dari server lalu membuat data baru masing-masing. Data baru
 * dari HP berbeda tidak boleh memakai ID (atau kode tiket) yang sama, karena server menyimpan per ID:
 * ID kembar berarti data orang lain tertimpa.
 */
class MultiDeviceIdsTest {

    private val event = "evt-explore-01"

    @Before
    fun reset() = resetAll()

    private fun resetAll() {
        LocalSessionRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalOrganizerEventRepository.resetToSeed()
        LocalAdminRepository.resetToSeed()
    }

    private fun account(email: String): UserAccount =
        LocalSessionRepository.allUsers.value.first { it.email == email }

    @Test
    fun `tiket dari dua HP berbeda tidak bertabrakan`() {
        val first = (ParticipantEventRepository.registerForEvent(event, account(DemoAccounts.peserta.email), nowMillis = 0L)
            as RegistrationResult.Success).ticket
        val firstNotifications = LocalSessionRepository.notifications.value.map { it.id }.toSet()

        resetAll() // HP kedua: memuat data yang sama dari server
        val second = (ParticipantEventRepository.registerForEvent(event, account("21523042@students.uii.ac.id"), nowMillis = 0L)
            as RegistrationResult.Success).ticket
        val secondNotification = LocalSessionRepository.notifications.value.first().id

        assertNotEquals(first.id, second.id)
        assertNotEquals(first.ticketCode, second.ticketCode)
        assertNotEquals(first.qrPayload, second.qrPayload)
        assertTrue(secondNotification !in firstNotifications)
    }

    @Test
    fun `pengajuan verifikasi dari dua HP berbeda tidak bertabrakan`() {
        fun submitAs(email: String): String {
            LocalSessionRepository.logout()
            assertTrue(LocalSessionRepository.login(email, "deventra123") is AuthResult.Success)
            LocalSessionRepository.submitOrganizerVerification("Komunitas Uji", "Ketua", "FTI", "SK.pdf", "")
            return LocalAdminRepository.verificationApplications.value.first().id
        }
        val first = submitAs("23523011@students.uii.ac.id")
        resetAll()
        val second = submitAs(DemoAccounts.peserta.email)

        assertNotEquals(first, second)
    }

    @Test
    fun `presensi dan sertifikat dari dua HP panitia tidak bertabrakan`() {
        fun checkInAndCertify(ticketId: String): Pair<String, String> {
            val organizer = account("panitia.fti@students.uii.ac.id")
            val ticket = ParticipantEventRepository.getTicketById(ticketId)!!
            LocalOrganizerEventRepository.validateAndCheckIn(ticket.eventId, ticket.qrPayload, organizer)
            val attendance = LocalOrganizerEventRepository.attendanceRecords.value.first().id
            val certificate = LocalOrganizerEventRepository
                .issueCertificateForTicket(ticket.eventId, ticket.id, requireCheckIn = true, organizer = organizer)
                .getOrThrow().id
            return attendance to certificate
        }
        val first = checkInAndCertify("tkt-org-102")
        resetAll()
        val second = checkInAndCertify("tkt-org-104")

        assertNotEquals(first.first, second.first)
        assertNotEquals(first.second, second.second)
    }
}
