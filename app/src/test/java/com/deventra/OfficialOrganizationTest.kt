package com.deventra

import com.deventra.core.auth.DemoAccounts
import com.deventra.core.auth.RoleAccessManager
import com.deventra.data.model.OfficialAccountRequestInput
import com.deventra.data.model.OfficialRequestType
import com.deventra.data.model.OrganizationAdminStatus
import com.deventra.data.model.OrganizationUnitType
import com.deventra.data.model.OrganizerVerificationStatus
import com.deventra.data.model.UserRole
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizationRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class OfficialOrganizationTest {

    @Before
    fun setup() {
        LocalSessionRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalOrganizerEventRepository.resetToSeed()
        LocalAdminRepository.resetToSeed()
        LocalOrganizationRepository.resetToSeed()
    }

    @Test
    fun `seed ulil albab dan fti sesuai rancangan multi-admin dan riwayat`() {
        val ulilTenures = LocalOrganizationRepository.getTenuresForOrganization("org-ulil-albab")
        assertTrue(ulilTenures.any { it.adminName == "Abdul Manaf" && it.status == OrganizationAdminStatus.AKTIF })
        assertTrue(ulilTenures.any { it.adminName == "Iwan Tahirin" && it.status == OrganizationAdminStatus.MENUNGGU_VERIFIKASI })
        assertTrue(ulilTenures.any { it.status == OrganizationAdminStatus.BERAKHIR && !it.endedAt.isNullOrBlank() })

        val ftiTenures = LocalOrganizationRepository.getTenuresForOrganization("org-fti")
        assertTrue(ftiTenures.any { it.adminName == "Fathul Irawan" && it.status == OrganizationAdminStatus.AKTIF })
        assertTrue(ftiTenures.any { it.adminName == "Ahmad Fauzan" && it.status == OrganizationAdminStatus.AKTIF })
    }

    @Test
    fun `permohonan buat akun official baru disetujui admin dan aktifkan mode panitia`() {
        val peserta = LocalSessionRepository.findUserById("usr-mhs-05")!!
        val submit = LocalOrganizationRepository.submitOfficialAccountRequest(
            applicant = peserta,
            input = OfficialAccountRequestInput(
                requestType = OfficialRequestType.BUAT_AKUN_OFFICIAL,
                organizationName = "Program Studi Manajemen UII",
                unitType = OrganizationUnitType.PRODI,
                primaryLocation = "Gedung Ace Partadiredja, FBE UII",
                facultyParent = "Fakultas Bisnis dan Ekonomika",
                organizationDescription = "Akun resmi Prodi Manajemen UII.",
                roleTitle = "Admin Utama",
                mandateLetterNumber = "SK-MNJ/012/XII/2026",
                mandateDocumentName = "Surat_Kuasa_Manajemen.pdf",
                notes = "Permohonan akun official resmi."
            )
        )
        assertTrue(submit.isSuccess)
        val req = submit.getOrThrow()

        // Non-admin ditolak
        assertTrue(LocalOrganizationRepository.approveOfficialAccountRequest(req.id, peserta).isFailure)

        val approved = LocalOrganizationRepository.approveOfficialAccountRequest(req.id, DemoAccounts.admin)
        assertTrue(approved.isSuccess)
        val newOrgId = approved.getOrThrow().targetOrganizationId
        assertNotNull(newOrgId)
        assertTrue(LocalOrganizationRepository.isActiveAdminOfOrganization(newOrgId!!, peserta.id))

        val updatedUser = LocalSessionRepository.findUserById(peserta.id)!!
        assertEquals(UserRole.PANITIA, updatedUser.role)
        assertTrue(RoleAccessManager.canSwitchToOrganizerMode(updatedUser))
    }

    @Test
    fun `batas maksimal 3 admin aktif per instansi ditegakkan`() {
        // FTI sudah punya 2 admin aktif (Fathul Irawan, Ahmad Fauzan)
        val admin3 = LocalSessionRepository.findUserById("usr-mhs-05")!!
        val req3 = LocalOrganizationRepository.submitOfficialAccountRequest(
            applicant = admin3,
            input = OfficialAccountRequestInput(
                requestType = OfficialRequestType.TAMBAH_ADMIN,
                targetOrganizationId = "org-fti",
                organizationName = "Fakultas Teknologi Industri (FTI)",
                unitType = OrganizationUnitType.FAKULTAS,
                primaryLocation = "Gedung FTI UII",
                roleTitle = "Admin 3",
                mandateLetterNumber = "SK-FTI/099/XII/2026",
                mandateDocumentName = "SK_Admin3.pdf"
            )
        ).getOrThrow()
        assertTrue(LocalOrganizationRepository.approveOfficialAccountRequest(req3.id, DemoAccounts.admin).isSuccess)

        // Admin ke-4 harus ditolak karena kuota 3/3 penuh
        val admin4 = LocalSessionRepository.findUserById("usr-mhs-06")!!
        val req4 = LocalOrganizationRepository.submitOfficialAccountRequest(
            applicant = admin4,
            input = OfficialAccountRequestInput(
                requestType = OfficialRequestType.TAMBAH_ADMIN,
                targetOrganizationId = "org-fti",
                organizationName = "Fakultas Teknologi Industri (FTI)",
                unitType = OrganizationUnitType.FAKULTAS,
                primaryLocation = "Gedung FTI UII",
                roleTitle = "Admin 4",
                mandateLetterNumber = "SK-FTI/100/XII/2026",
                mandateDocumentName = "SK_Admin4.pdf"
            )
        ).getOrThrow()
        val failed4 = LocalOrganizationRepository.approveOfficialAccountRequest(req4.id, DemoAccounts.admin)
        assertTrue(failed4.isFailure)
    }

    @Test
    fun `pergantian admin mengakhiri jabatan lama dan acara tetap bisa dikelola admin baru`() {
        val pengganti = LocalSessionRepository.findUserById("usr-mhs-05")!!
        val submit = LocalOrganizationRepository.submitOfficialAccountRequest(
            applicant = pengganti,
            input = OfficialAccountRequestInput(
                requestType = OfficialRequestType.GANTI_ADMIN,
                targetOrganizationId = "org-fti",
                organizationName = "Fakultas Teknologi Industri (FTI)",
                unitType = OrganizationUnitType.FAKULTAS,
                primaryLocation = "Gedung FTI UII",
                roleTitle = "Admin Pengganti",
                replacesTenureId = "ten-fti-active-02", // Ahmad Fauzan
                mandateLetterNumber = "SK-FTI/120/XII/2026",
                mandateDocumentName = "Surat_Kuasa_Serah_Terima_FTI.pdf"
            )
        )
        assertTrue(submit.isSuccess)
        val req = submit.getOrThrow()

        val approved = LocalOrganizationRepository.approveOfficialAccountRequest(req.id, DemoAccounts.admin)
        assertTrue(approved.isSuccess)

        val oldTenure = LocalOrganizationRepository.getTenuresForOrganization("org-fti")
            .first { it.id == "ten-fti-active-02" }
        assertEquals(OrganizationAdminStatus.BERAKHIR, oldTenure.status)
        assertNotNull(oldTenure.endedAt)

        // Admin baru kini bisa mengelola acara FTI yang sudah ada (kontinuitas organisasi)
        val updatedNewAdmin = LocalSessionRepository.findUserById(pengganti.id)!!
        assertTrue(LocalOrganizerEventRepository.canManageEvent("evt-featured-01", updatedNewAdmin))
        assertTrue(LocalOrganizerEventRepository.getEventsForOrganizer(pengganti.id).any { it.id == "evt-featured-01" })
    }

    @Test
    fun `penolakan surat kuasa dan akhiri masa jabatan bekerja sesuai RBAC`() {
        val nonAdmin = DemoAccounts.peserta
        assertTrue(LocalOrganizationRepository.rejectOfficialAccountRequest("req-off-001", "Kurang stempel", nonAdmin).isFailure)
        assertTrue(LocalOrganizationRepository.rejectOfficialAccountRequest("req-off-001", "abc", DemoAccounts.admin).isFailure)

        val rejected = LocalOrganizationRepository.rejectOfficialAccountRequest(
            requestId = "req-off-001",
            reason = "Surat kuasa belum ditandatangani DPPAI",
            admin = DemoAccounts.admin
        )
        assertTrue(rejected.isSuccess)
        assertEquals(OrganizerVerificationStatus.DITOLAK, rejected.getOrThrow().status)

        val pendingTenure = LocalOrganizationRepository.getTenuresForOrganization("org-ulil-albab")
            .first { it.id == "ten-ulil-pending-02" }
        assertEquals(OrganizationAdminStatus.DITOLAK, pendingTenure.status)

        // Akhiri masa jabatan Siti Nurhaliza (HMTI)
        val ended = LocalOrganizationRepository.endAdminTenure("ten-hmti-active-01", "Periode selesai", DemoAccounts.admin)
        assertTrue(ended.isSuccess)
        assertEquals(OrganizationAdminStatus.BERAKHIR, ended.getOrThrow().status)
        assertFalse(LocalOrganizationRepository.isActiveAdminOfOrganization("org-hmti", "usr-mhs-02"))
        assertEquals(UserRole.PESERTA, LocalSessionRepository.findUserById("usr-mhs-02")?.role)
    }
}
