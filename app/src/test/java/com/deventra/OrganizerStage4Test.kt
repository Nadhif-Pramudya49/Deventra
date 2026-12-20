package com.deventra

import com.deventra.core.auth.DemoAccounts
import com.deventra.core.components.DeventraQrMatrixGenerator
import com.deventra.core.qr.QrCameraFrameDecoder
import com.deventra.data.model.CheckInResultType
import com.deventra.data.model.EventCategory
import com.deventra.data.model.EventPublishStatus
import com.deventra.data.model.OrganizerEventFormInput
import com.deventra.data.model.TicketStatus
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import com.deventra.feature.organizer.events.BuatAcaraViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class OrganizerStage4Test {

    @Before
    fun setup() {
        LocalSessionRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalOrganizerEventRepository.resetToSeed()
        LocalAdminRepository.resetToSeed()
        LocalSessionRepository.login(DemoAccounts.panitiaTerverifikasi.email, "panitia123")
    }

    @After
    fun tearDown() {
        LocalAdminRepository.resetToSeed()
        LocalOrganizerEventRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalSessionRepository.resetToSeed()
    }

    @Test
    fun rbacBlocksUnverifiedParticipantFromManagingEvents() {
        val unverified = DemoAccounts.peserta
        assertFalse(LocalOrganizerEventRepository.canManageEvent("evt-featured-01", unverified))

        val createResult = LocalOrganizerEventRepository.createEvent(
            organizer = unverified,
            form = OrganizerEventFormInput(
                title = "Acara Ilegal Peserta",
                category = EventCategory.SEMINAR,
                description = "Uji coba",
                dateText = "30 Mei 2025",
                startTime = "09:00 WIB",
                endTime = "12:00 WIB",
                location = "Gedung FTI UII",
                totalQuota = 50,
                registrationDeadline = "29 Mei 2025",
                additionalNotes = "",
                localImageRes = R.drawable.uii_auditorium_kahar_muzakkir,
                publishDirectly = true
            )
        )
        assertTrue(createResult.isFailure)

        val checkInResult = LocalOrganizerEventRepository.validateAndCheckIn(
            eventId = "evt-featured-01",
            rawQrOrCode = com.deventra.data.model.DemoTicketCodes.code(88421),
            organizer = unverified
        )
        assertEquals(CheckInResultType.TIDAK_VALID, checkInResult.type)
    }

    @Test
    fun organizerCanOnlyManageOwnedEvents() {
        val organizer = DemoAccounts.panitiaTerverifikasi
        assertTrue(LocalOrganizerEventRepository.canManageEvent("evt-featured-01", organizer))
        // evt-explore-03 dimiliki oleh usr-panitia-other
        assertFalse(LocalOrganizerEventRepository.canManageEvent("evt-explore-03", organizer))

        val editOtherResult = LocalOrganizerEventRepository.updateEvent(
            organizer = organizer,
            eventId = "evt-explore-03",
            form = OrganizerEventFormInput(
                title = "Edit Tanpa Izin",
                category = EventCategory.FESTIVAL,
                description = "Test",
                dateText = "24 Nov 2024",
                startTime = "15:00 WIB",
                endTime = "18:00 WIB",
                location = "Boulevard UII",
                totalQuota = 500,
                registrationDeadline = "23 Nov 2024",
                additionalNotes = "",
                localImageRes = R.drawable.uii_kampus_terpadu_aerial,
                publishDirectly = true
            )
        )
        assertTrue(editOtherResult.isFailure)
    }

    @Test
    fun createAndEditEventSyncsWithParticipantCatalog() {
        val buatVm = BuatAcaraViewModel()
        buatVm.loadForCreate()
        buatVm.onTitleChange("Kuliah Umum Android Compose")
        buatVm.onLocationChange("Auditorium FTI UII")
        buatVm.onQuotaChange("120")

        var draftId: String? = null
        buatVm.submit(publishDirectly = false) { draftId = it }
        assertNotNull(draftId)
        assertTrue(ParticipantEventRepository.events.value.none { it.id == draftId })
        assertEquals(
            EventPublishStatus.DRAF,
            LocalOrganizerEventRepository.getEventById(draftId!!)?.publishStatus
        )

        // Edit & ajukan publikasi -> masuk antrean MENUNGGU_TINJAUAN (belum tembus ke Peserta sebelum Admin setujui)
        buatVm.loadForEdit(draftId!!)
        buatVm.onQuotaChange("150")
        buatVm.submit(publishDirectly = true) {}

        val submitted = LocalOrganizerEventRepository.getEventById(draftId!!)
        assertNotNull(submitted)
        assertEquals(150, submitted?.totalQuota)
        assertEquals(EventPublishStatus.MENUNGGU_TINJAUAN, submitted?.publishStatus)
        assertTrue(ParticipantEventRepository.events.value.none { it.id == draftId })

        // Admin menyetujui -> status DIPUBLIKASIKAN dan tampil di katalog Peserta
        LocalSessionRepository.login(DemoAccounts.admin.email, "admin123")
        val approveResult = LocalAdminRepository.approveEvent(
            eventId = draftId!!,
            admin = LocalSessionRepository.currentUser.value
        )
        assertTrue(approveResult.isSuccess)

        val published = ParticipantEventRepository.getEventById(draftId!!)
        assertNotNull(published)
        assertEquals(EventPublishStatus.DIPUBLIKASIKAN, published?.publishStatus)
    }

    @Test
    fun qrFrameDecoderAndRepositoryCheckInValidatesValidWrongEventInvalidAndDuplicate() {
        val organizer = DemoAccounts.panitiaTerverifikasi
        val targetTicket = ParticipantEventRepository.getTicketById("tkt-001")!!

        // Bangun buffer frame YUV grayscale dari matriks QR asli ZXing
        val matrix = DeventraQrMatrixGenerator.generate(targetTicket.qrPayload)
        val scale = 8
        val width = matrix[0].size * scale
        val height = matrix.size * scale
        val yBytes = ByteArray(width * height)
        for (r in 0 until height) {
            val sr = r / scale
            for (c in 0 until width) {
                val sc = c / scale
                yBytes[r * width + c] = if (matrix[sr][sc]) 0.toByte() else 255.toByte()
            }
        }

        val decodedFromCameraFrame = QrCameraFrameDecoder.decodeYuvLuminance(yBytes, width, height)
        assertEquals(targetTicket.qrPayload, decodedFromCameraFrame)

        // 1. Check-in tiket valid pada acara yang benar -> BERHASIL
        val ok = LocalOrganizerEventRepository.validateAndCheckIn(
            eventId = "evt-featured-01",
            rawQrOrCode = decodedFromCameraFrame!!,
            organizer = organizer
        )
        assertEquals(CheckInResultType.BERHASIL, ok.type)
        assertEquals(TicketStatus.SUDAH_CHECK_IN, ParticipantEventRepository.getTicketById("tkt-001")?.status)
        assertTrue(LocalOrganizerEventRepository.attendanceRecords.value.any { it.ticketId == "tkt-001" })

        // 2. Check-in ulang tiket yang sama -> ditolak SUDAH_CHECK_IN
        val duplicate = LocalOrganizerEventRepository.validateAndCheckIn(
            eventId = "evt-featured-01",
            rawQrOrCode = targetTicket.ticketCode,
            organizer = organizer
        )
        assertEquals(CheckInResultType.SUDAH_CHECK_IN, duplicate.type)

        // 3. Tiket milik acara lain (tkt-002 pada evt-upcoming-01) -> ACARA_TIDAK_COCOK
        val otherEventTicket = ParticipantEventRepository.getTicketById("tkt-002")!!
        val mismatch = LocalOrganizerEventRepository.validateAndCheckIn(
            eventId = "evt-featured-01",
            rawQrOrCode = otherEventTicket.qrPayload,
            organizer = organizer
        )
        assertEquals(CheckInResultType.ACARA_TIDAK_COCOK, mismatch.type)

        // 4. Token tidak dikenal -> TIDAK_VALID
        val invalid = LocalOrganizerEventRepository.validateAndCheckIn(
            eventId = "evt-featured-01",
            rawQrOrCode = "DEV-FAKE-00000",
            organizer = organizer
        )
        assertEquals(CheckInResultType.TIDAK_VALID, invalid.type)
    }

    @Test
    fun attendanceReportCalculatesCountsAndPercentageAccurately() {
        val summary = LocalOrganizerEventRepository.getAttendanceSummary("evt-featured-01")
        assertNotNull(summary)
        // Awal pada evt-featured-01: 5 tiket (2 SUDAH_CHECK_IN: tkt-org-101, tkt-org-103; 3 AKTIF)
        assertEquals(5, summary!!.totalRegistered)
        assertEquals(2, summary.totalCheckedIn)
        assertEquals(3, summary.totalNotCheckedIn)
        assertEquals(40.0f, summary.attendancePercentage, 0.1f)
        assertTrue(summary.facultyBreakdown.isNotEmpty())
    }

    @Test
    fun certificateManagementEnforcesAttendanceEligibilityAndIssuesUniqueNumbers() {
        val organizer = DemoAccounts.panitiaTerverifikasi

        // tkt-001 belum check-in pada awalnya -> wajib check-in menolak penerbitan
        val rejected = LocalOrganizerEventRepository.issueCertificateForTicket(
            eventId = "evt-featured-01",
            ticketId = "tkt-001",
            requireCheckIn = true,
            organizer = organizer
        )
        assertTrue(rejected.isFailure)

        // Terbitkan massal untuk yang sudah check-in (tkt-org-101 & tkt-org-103)
        val batch = LocalOrganizerEventRepository.issueAllEligibleCertificates(
            eventId = "evt-featured-01",
            requireCheckIn = true,
            organizer = organizer
        )
        assertTrue(batch.isSuccess)
        val issued = batch.getOrThrow()
        assertEquals(2, issued.size)
        assertNotEquals(issued[0].certificateNumber, issued[1].certificateNumber)
        assertTrue(ParticipantEventRepository.certificates.value.any { it.id == issued[0].id })
    }
}
