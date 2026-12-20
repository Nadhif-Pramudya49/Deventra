package com.deventra.data.remote

import com.deventra.core.auth.DemoAccounts
import com.deventra.data.model.DemoEventRepository
import com.deventra.data.model.EventPublishStatus
import com.deventra.data.model.NotificationPreferences
import com.deventra.data.model.PrivacyPreferences

import com.deventra.data.repository.AuthResult
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import com.deventra.data.repository.RegistrationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RepositoryStateHooksTest {

    @Before
    fun reset() {
        LocalSessionRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalOrganizerEventRepository.resetToSeed()
        LocalAdminRepository.resetToSeed()
    }

    @Test
    fun `replace mengganti isi state participant`() {
        val ticket = ParticipantEventRepository.tickets.value.first()
        ParticipantEventRepository.replaceTickets(listOf(ticket))
        assertEquals(listOf(ticket), ParticipantEventRepository.tickets.value)

        val cert = ParticipantEventRepository.certificates.value.first()
        ParticipantEventRepository.replaceCertificates(listOf(cert))
        assertEquals(listOf(cert), ParticipantEventRepository.certificates.value)

        ParticipantEventRepository.replaceActivityHistory(emptyList())
        assertTrue(ParticipantEventRepository.activityHistory.value.isEmpty())

        val event = ParticipantEventRepository.events.value.first()
        ParticipantEventRepository.replaceEvents(listOf(event))
        assertEquals(listOf(event), ParticipantEventRepository.events.value)
    }

    @Test
    fun `replace mengganti isi state panitia dan admin`() {
        val managed = LocalOrganizerEventRepository.managedEvents.value.take(2)
        LocalOrganizerEventRepository.replaceManagedEvents(managed)
        assertEquals(managed, LocalOrganizerEventRepository.managedEvents.value)

        LocalOrganizerEventRepository.replaceAttendanceRecords(emptyList())
        assertTrue(LocalOrganizerEventRepository.attendanceRecords.value.isEmpty())
        LocalOrganizerEventRepository.replaceRecentActivities(emptyList())
        assertTrue(LocalOrganizerEventRepository.recentActivities.value.isEmpty())

        val category = LocalAdminRepository.categories.value.first()
        LocalAdminRepository.replaceCategories(listOf(category))
        assertEquals(listOf(category), LocalAdminRepository.categories.value)
        LocalAdminRepository.replaceAuditLogs(emptyList())
        assertTrue(LocalAdminRepository.auditLogs.value.isEmpty())
        LocalAdminRepository.replaceVerificationApplications(emptyList())
        assertTrue(LocalAdminRepository.verificationApplications.value.isEmpty())
    }

    @Test
    fun `replaceUsers mempertahankan sandi lokal akun demo`() {
        val renamed = DemoAccounts.peserta.copy(name = "Ahmad Fauzan Baru")
        val others = LocalSessionRepository.allUsers.value.filterNot { it.id == renamed.id }
        LocalSessionRepository.replaceUsers(others + renamed)

        val result = LocalSessionRepository.login("21523001@students.uii.ac.id", "deventra123")
        assertTrue(result is AuthResult.Success)
        assertEquals("Ahmad Fauzan Baru", (result as AuthResult.Success).account.name)
    }

    @Test
    fun `akun remote baru tanpa sandi lokal tidak bisa masuk lewat jalur lokal`() {
        val remoteOnly = DemoAccounts.peserta.copy(id = "usr-remote-1", email = "99999999@students.uii.ac.id")
        LocalSessionRepository.replaceUsers(LocalSessionRepository.allUsers.value + remoteOnly)

        assertTrue(LocalSessionRepository.login("99999999@students.uii.ac.id", "") is AuthResult.Error)
        assertEquals(remoteOnly, LocalSessionRepository.findUserById("usr-remote-1"))
    }

    @Test
    fun `activateRemoteAccount mengaktifkan akun tanpa cek sandi`() {
        LocalSessionRepository.activateRemoteAccount(DemoAccounts.admin)
        assertEquals(DemoAccounts.admin.id, LocalSessionRepository.currentUser.value?.id)
        assertEquals(DemoAccounts.admin.id, LocalSessionRepository.currentToken.value?.userId)
    }

    @Test
    fun `preferensi per akun terlihat sebagai state yang bisa disinkron`() {
        LocalSessionRepository.login("21523001@students.uii.ac.id", "deventra123")
        val prefs = NotificationPreferences(newEvents = false)
        LocalSessionRepository.updateNotificationPrefs(prefs)
        assertEquals(prefs, LocalSessionRepository.notificationPrefsByUserState.value[DemoAccounts.peserta.id])

        val privacy = PrivacyPreferences(showInAttendeeList = false)
        LocalSessionRepository.replacePrivacyPrefs(mapOf(DemoAccounts.peserta.id to privacy))
        assertEquals(privacy, LocalSessionRepository.privacyPrefs.value)
    }

    @Test
    fun `merged memakai jumlah pendaftar terbaru dari katalog`() {
        val catalogEvent = ParticipantEventRepository.events.value.first()
        val managedEvent = catalogEvent.copy(registeredCount = 245)
        val merged = EventsMerge.merged(
            managed = listOf(managedEvent),
            catalog = listOf(catalogEvent.copy(registeredCount = 246, statusLabel = "Kuota Penuh"))
        )
        assertEquals(1, merged.size)
        assertEquals(246, merged.single().registeredCount)
        assertEquals("Kuota Penuh", merged.single().statusLabel)
    }

    @Test
    fun `split tidak memasukkan draf ke katalog peserta`() {
        val all = DemoEventRepository.allOrganizerSeedEvents
        val (managed, catalog) = EventsMerge.split(all)
        assertEquals(all, managed)
        assertTrue(catalog.isNotEmpty())
        assertFalse(catalog.any { it.publishStatus == EventPublishStatus.DRAF })
        assertTrue(catalog.all { ParticipantEventRepository.isInParticipantCatalog(it) })
    }

    @Test
    fun `id baru tidak memakai id yang sudah dimuat agar tidak menimpa data orang lain`() {
        val loaded = ParticipantEventRepository.tickets.value.first().copy(id = "tkt-250")
        ParticipantEventRepository.replaceTickets(ParticipantEventRepository.tickets.value + loaded)
        val loadedIds = ParticipantEventRepository.tickets.value.map { it.id }.toSet()

        LocalSessionRepository.login("21523001@students.uii.ac.id", "deventra123")
        val user = LocalSessionRepository.currentUser.value!!
        val result = ParticipantEventRepository.registerForEvent("evt-explore-01", user, nowMillis = 0L)
        assertTrue(result.toString(), result is RegistrationResult.Success)
        val newId = (result as RegistrationResult.Success).ticket.id
        assertTrue(newId, newId.startsWith("tkt-") && newId !in loadedIds)
    }
}
