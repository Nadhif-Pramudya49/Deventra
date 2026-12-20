package com.deventra.data.repository

import com.deventra.core.auth.DemoAccounts
import com.deventra.core.time.DeventraDates
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * Data baru disimpan ke server dan dibaca HP lain kapan saja, jadi waktunya harus berupa tanggal
 * dan jam sungguhan, bukan teks relatif "Baru saja" yang selamanya tampil sama.
 */
class StoredTimestampsTest {

    @Before
    fun reset() {
        LocalSessionRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalOrganizerEventRepository.resetToSeed()
        LocalAdminRepository.resetToSeed()
    }

    @Test
    fun `pendaftaran dan notifikasinya mencatat tanggal dan jam`() {
        val now = DeventraDates.nowShortDateTime()
        val user = LocalSessionRepository.allUsers.value.first { it.id == DemoAccounts.peserta.id }

        val ticket = (ParticipantEventRepository.registerForEvent("evt-explore-01", user, nowMillis = 0L)
            as RegistrationResult.Success).ticket

        assertEquals(now, ticket.registeredAt)
        assertEquals(now, LocalSessionRepository.notifications.value.first().timeAgo)
    }

    @Test
    fun `notifikasi admin dan aktivitas panitia mencatat tanggal dan jam`() {
        val now = DeventraDates.nowShortDateTime()
        val admin = LocalSessionRepository.allUsers.value.first { it.email == "admin@uii.ac.id" }

        LocalAdminRepository.approveOrganizerVerification("ver-001", admin).getOrThrow()

        assertEquals(now, LocalSessionRepository.notifications.value.first().timeAgo)
    }
}
