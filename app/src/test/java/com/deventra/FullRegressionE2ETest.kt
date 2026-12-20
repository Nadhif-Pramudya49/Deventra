package com.deventra

import com.deventra.core.auth.DemoAccounts
import com.deventra.core.auth.RoleAccessManager
import com.deventra.core.di.DeventraServiceLocator
import com.deventra.data.model.CheckInResultType
import com.deventra.data.model.CheckInValidationResult
import com.deventra.data.model.EventCategory
import com.deventra.data.model.EventPublishStatus
import com.deventra.data.model.NotificationPreferences
import com.deventra.data.model.OrganizerEventFormInput
import com.deventra.data.model.TicketStatus
import com.deventra.data.model.UserRole
import com.deventra.data.repository.AuthResult
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import com.deventra.feature.admin.dashboard.RingkasanAdminViewModel
import com.deventra.feature.admin.review.TinjauanAdminViewModel
import com.deventra.feature.organizer.certificates.KelolaSertifikatViewModel
import com.deventra.feature.organizer.checkin.CheckInViewModel
import com.deventra.feature.organizer.dashboard.RingkasanPanitiaViewModel
import com.deventra.feature.organizer.events.BuatAcaraViewModel
import com.deventra.feature.participant.certificates.SertifikatViewModel
import com.deventra.feature.participant.detail.DetailAcaraViewModel
import com.deventra.feature.participant.explore.JelajahiViewModel
import com.deventra.feature.participant.history.RiwayatViewModel
import com.deventra.feature.participant.home.BerandaViewModel
import com.deventra.feature.participant.tickets.TiketViewModel
import com.deventra.feature.shared.NotifikasiViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Pengujian regresi end-to-end lintas ViewModel dan Repository sebagai kompensasi verifikasi
 * fungsional terintegrasi untuk seluruh skenario Tahap 1–5.
 */
class FullRegressionE2ETest {

    @Before
    fun setup() {
        LocalSessionRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalOrganizerEventRepository.resetToSeed()
        LocalAdminRepository.resetToSeed()
        DeventraServiceLocator.resetToDefaults()
    }

    @After
    fun tearDown() {
        DeventraServiceLocator.resetToDefaults()
        LocalAdminRepository.resetToSeed()
        LocalOrganizerEventRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalSessionRepository.resetToSeed()
    }

    @Test
    fun loginLogoutIsolationAndRecipientScopedNotificationsWorkAcrossAccounts() {
        val berandaVm = BerandaViewModel()
        val tiketVm = TiketViewModel()
        val riwayatVm = RiwayatViewModel()
        val sertifikatVm = SertifikatViewModel()
        val notifVm = NotifikasiViewModel()

        // Login sebagai Ahmad Fauzan (Peserta demo)
        assertTrue(LocalSessionRepository.login(DemoAccounts.peserta.email, "deventra123") is AuthResult.Success)
        assertNotNull(LocalSessionRepository.currentToken.value)
        assertEquals(DemoAccounts.peserta.name, berandaVm.uiState.value.userName)
        assertTrue(tiketVm.uiState.value.upcomingTickets.isNotEmpty() || tiketVm.uiState.value.completedTickets.isNotEmpty())
        assertTrue(riwayatVm.uiState.value.totalActivities > 0)
        assertTrue(sertifikatVm.uiState.value.certificates.isNotEmpty())
        assertTrue(notifVm.uiState.value.unreadCount > 0)
        assertEquals(notifVm.uiState.value.unreadCount, berandaVm.uiState.value.unreadNotificationCount)

        LocalSessionRepository.updateNotificationPrefs(NotificationPreferences(scheduleReminders = false))
        assertFalse(LocalSessionRepository.notificationPrefs.value.scheduleReminders)

        // Logout & Login sebagai Siti Nurhaliza (Panitia/Pengguna lain)
        LocalSessionRepository.logout()
        assertNull(LocalSessionRepository.currentUser.value)
        assertNull(LocalSessionRepository.currentToken.value)
        assertTrue(LocalSessionRepository.notificationPrefs.value.scheduleReminders)

        assertTrue(LocalSessionRepository.login("21523042@students.uii.ac.id", "deventra123") is AuthResult.Success)
        assertTrue(sertifikatVm.uiState.value.certificates.isEmpty())
        assertTrue(notifVm.uiState.value.notifications.none { it.recipientId == DemoAccounts.peserta.id })
        assertTrue(LocalSessionRepository.notificationPrefs.value.scheduleReminders)
        assertEquals(0, berandaVm.uiState.value.unreadNotificationCount)
    }

    @Test
    fun fullCrossRoleFlowOrganizerCreateAdminApproveParticipantRegisterCheckInCertificate() {
        val buatVm = BuatAcaraViewModel()
        val jelajahiVm = JelajahiViewModel()
        val detailVm = DetailAcaraViewModel()
        val tinjauanAdminVm = TinjauanAdminViewModel()
        val checkInVm = CheckInViewModel()
        val kelolaSertifikatVm = KelolaSertifikatViewModel()
        val sertifikatPesertaVm = SertifikatViewModel()

        // 1. Panitia login, buat acara -> masuk antrean tinjauan Admin (belum muncul di Peserta)
        assertTrue(LocalSessionRepository.login(DemoAccounts.panitiaTerverifikasi.email, "panitia123") is AuthResult.Success)
        assertTrue(RoleAccessManager.canSwitchToOrganizerMode(LocalSessionRepository.currentUser.value))
        assertFalse(RoleAccessManager.canAccessAdmin(LocalSessionRepository.currentUser.value))

        val draftEditRes = LocalOrganizerEventRepository.createEvent(
            DemoAccounts.panitiaTerverifikasi,
            OrganizerEventFormInput(
                title = "Simulasi Draf Ditolak Admin",
                category = EventCategory.WORKSHOP,
                description = "Acara untuk uji penolakan admin.",
                dateText = "28 Mei 2025",
                startTime = "09:00 WIB",
                endTime = "12:00 WIB",
                location = "Lab FTI UII",
                totalQuota = 50,
                registrationDeadline = "26 Mei 2025",
                additionalNotes = "",
                localImageRes = R.drawable.uii_fti_depan,
                publishDirectly = true
            )
        ).getOrThrow()

        buatVm.loadForCreate()
        // Jadwalkan acara hari ini agar alur check-in di bawah sah menurut aturan hari acara.
        val todayUtcPicker = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            val wib = java.util.Calendar.getInstance(com.deventra.core.time.DeventraDates.zone).apply {
                timeInMillis = System.currentTimeMillis()
            }
            clear()
            set(
                wib.get(java.util.Calendar.YEAR),
                wib.get(java.util.Calendar.MONTH),
                wib.get(java.util.Calendar.DAY_OF_MONTH)
            )
        }.timeInMillis
        buatVm.onDeadlineDatePicked(todayUtcPicker)
        buatVm.onEventDatePicked(todayUtcPicker)
        buatVm.onTitleChange("Simposium Blockchain Kampus UII")
        buatVm.onCategoryChange(EventCategory.SEMINAR)
        buatVm.onLocationChange("Auditorium Kahar Muzakir UII")
        var createdEventId: String? = null
        buatVm.submit(publishDirectly = true) { createdEventId = it }
        assertNotNull(createdEventId)
        val newEventId = createdEventId!!

        // Edit acara sebelum moderasi tetap menjaga status antrean tinjauan
        buatVm.loadForEdit(newEventId)
        buatVm.onTitleChange("Simposium Blockchain & Web3 UII")
        var editedId: String? = null
        buatVm.submit(publishDirectly = true) { editedId = it }
        assertEquals(newEventId, editedId)
        assertEquals(EventPublishStatus.MENUNGGU_TINJAUAN, LocalOrganizerEventRepository.getEventById(newEventId)?.publishStatus)
        assertFalse(jelajahiVm.uiState.value.events.any { it.id == newEventId })

        LocalSessionRepository.logout()

        // 2. Admin login -> tolak satu acara dengan alasan & setujui acara baru -> sinkron ke katalog Peserta
        assertTrue(LocalSessionRepository.login(DemoAccounts.admin.email, "admin123") is AuthResult.Success)
        assertTrue(RoleAccessManager.canAccessAdmin(LocalSessionRepository.currentUser.value))

        tinjauanAdminVm.loadEventForReview(draftEditRes.id)
        tinjauanAdminVm.onModerationNotesChange("Deskripsi materi dan surat izin ruangan belum lengkap.")
        tinjauanAdminVm.rejectEvent(draftEditRes.id)
        assertEquals(EventPublishStatus.DITOLAK, LocalOrganizerEventRepository.getEventById(draftEditRes.id)?.publishStatus)
        assertFalse(jelajahiVm.uiState.value.events.any { it.id == draftEditRes.id })

        tinjauanAdminVm.approveEvent(newEventId, fromListQuickAction = true)
        assertEquals(EventPublishStatus.DIPUBLIKASIKAN, LocalOrganizerEventRepository.getEventById(newEventId)?.publishStatus)
        assertTrue(LocalAdminRepository.auditLogs.value.any { it.targetId == newEventId })
        assertTrue(LocalSessionRepository.notifications.value.any { it.recipientId == DemoAccounts.panitiaTerverifikasi.id })

        LocalSessionRepository.logout()

        // 3. Peserta login -> acara tampil di Jelajahi -> daftar -> QR unik -> blokir pendaftaran ganda
        assertTrue(LocalSessionRepository.login(DemoAccounts.peserta.email, "deventra123") is AuthResult.Success)
        jelajahiVm.onSearchQueryChange("Simposium Blockchain")
        assertTrue(jelajahiVm.uiState.value.events.any { it.id == newEventId })

        detailVm.loadEvent(newEventId)
        detailVm.submitRegistration()
        val issuedTicket = detailVm.uiState.value.confirmedTicket
        assertNotNull(issuedTicket)
        assertEquals(TicketStatus.AKTIF, issuedTicket?.status)

        // Daftar kedua kalinya harus ditolak
        detailVm.submitRegistration()
        assertNotNull(detailVm.uiState.value.registrationError)

        // Sertifikat belum boleh terbit sebelum check-in
        assertTrue(sertifikatPesertaVm.uiState.value.certificates.none { it.eventId == newEventId })

        LocalSessionRepository.logout()

        // 4. Panitia check-in QR: invalid, cross-event mismatch, valid, duplikat -> lalu terbitkan sertifikat
        assertTrue(LocalSessionRepository.login(DemoAccounts.panitiaTerverifikasi.email, "panitia123") is AuthResult.Success)
        checkInVm.loadEvent(newEventId)

        var lastScan: CheckInValidationResult? = null
        checkInVm.processScannedPayload("dvtr://v1/t/tidak-ada") { lastScan = it }
        assertEquals(CheckInResultType.TIDAK_VALID, lastScan?.type)

        // Tiket acara lain milik Ahmad Fauzan (tkt-001 dari evt-featured-01) harus ditolak pada acara baru
        val foreignEventTicket = ParticipantEventRepository.getTicketById("tkt-001")!!
        checkInVm.processScannedPayload(foreignEventTicket.qrPayload) { lastScan = it }
        assertEquals(CheckInResultType.ACARA_TIDAK_COCOK, lastScan?.type)

        // Tiket sah acara baru berhasil check-in
        checkInVm.processScannedPayload(issuedTicket!!.qrPayload) { lastScan = it }
        assertEquals(CheckInResultType.BERHASIL, lastScan?.type)
        assertEquals(1, checkInVm.uiState.value.checkedInCount)

        // Scan ulang token yang sama -> ditolak sebagai duplikat check-in
        checkInVm.processScannedPayload(issuedTicket.qrPayload) { lastScan = it }
        assertEquals(CheckInResultType.SUDAH_CHECK_IN, lastScan?.type)

        // Kelola Sertifikat: hanya peserta check-in yang eligible & sertifikat muncul ke pemiliknya saja
        kelolaSertifikatVm.loadEvent(newEventId)
        kelolaSertifikatVm.setRequireCheckIn(true)
        assertEquals(1, kelolaSertifikatVm.uiState.value.eligibleCount)
        kelolaSertifikatVm.issueForTicket(issuedTicket.id)

        LocalSessionRepository.logout()

        // Peserta kembali login dan memverifikasi sertifikat terbit
        assertTrue(LocalSessionRepository.login(DemoAccounts.peserta.email, "deventra123") is AuthResult.Success)
        assertTrue(sertifikatPesertaVm.uiState.value.certificates.any { it.eventId == newEventId })

        // Akun lain tetap tidak menerima sertifikat milik Ahmad
        LocalSessionRepository.logout()
        assertTrue(LocalSessionRepository.login("21523042@students.uii.ac.id", "deventra123") is AuthResult.Success)
        assertFalse(sertifikatPesertaVm.uiState.value.certificates.any { it.eventId == newEventId })
    }

    @Test
    fun rbacAndCrossRoleNotificationBadgesRemainConsistent() {
        val ringkasanPanitiaVm = RingkasanPanitiaViewModel()
        val ringkasanAdminVm = RingkasanAdminViewModel()
        val notifVm = NotifikasiViewModel()

        // Non-admin ditolak mutasi admin
        assertTrue(LocalSessionRepository.login(DemoAccounts.peserta.email, "deventra123") is AuthResult.Success)
        assertFalse(RoleAccessManager.canAccessAdmin(LocalSessionRepository.currentUser.value))
        assertFalse(RoleAccessManager.canSwitchToOrganizerMode(LocalSessionRepository.currentUser.value))
        assertTrue(LocalAdminRepository.approveEvent("evt-featured-01", "bypass", LocalSessionRepository.currentUser.value).isFailure)
        assertTrue(
            LocalOrganizerEventRepository.createEvent(
                LocalSessionRepository.currentUser.value!!,
                OrganizerEventFormInput(
                    title = "Ilegal Event",
                    category = EventCategory.SEMINAR,
                    description = "-",
                    dateText = "20 Mei 2025",
                    startTime = "09:00 WIB",
                    endTime = "10:00 WIB",
                    location = "UII",
                    totalQuota = 10,
                    registrationDeadline = "19 Mei 2025",
                    additionalNotes = "",
                    localImageRes = R.drawable.uii_auditorium_kahar_muzakkir,
                    publishDirectly = true
                )
            ).isFailure
        )

        // Tandai semua dibaca oleh Peserta tidak memengaruhi akun Admin
        notifVm.markAllRead()
        assertEquals(0, notifVm.uiState.value.unreadCount)

        // Panitia B tidak boleh mengelola acara milik Panitia A
        LocalSessionRepository.logout()
        assertTrue(LocalSessionRepository.login("21523042@students.uii.ac.id", "deventra123") is AuthResult.Success)
        assertFalse(LocalOrganizerEventRepository.canManageEvent("evt-featured-01", LocalSessionRepository.currentUser.value))
        assertEquals(
            ringkasanPanitiaVm.uiState.value.unreadNotificationCount > 0,
            notifVm.uiState.value.unreadCount > 0
        )

        // Admin badge sinkron dengan Notifikasi milik Admin
        LocalSessionRepository.logout()
        assertTrue(LocalSessionRepository.login(DemoAccounts.admin.email, "admin123") is AuthResult.Success)
        assertEquals(
            ringkasanAdminVm.uiState.value.hasUnreadNotifications,
            notifVm.uiState.value.unreadCount > 0
        )
    }
}
