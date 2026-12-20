package com.deventra.data.repository

import com.deventra.core.auth.RoleAccessManager
import com.deventra.core.time.DeventraDates
import com.deventra.data.model.AdminAuditActionType
import com.deventra.data.model.EventItem
import com.deventra.data.model.NotificationItem
import com.deventra.data.model.OfficialAccountRequest
import com.deventra.data.model.OfficialAccountRequestInput
import com.deventra.data.model.OfficialOrganization
import com.deventra.data.model.OfficialRequestType
import com.deventra.data.model.OrganizationAdminStatus
import com.deventra.data.model.OrganizationAdminTenure
import com.deventra.data.model.OrganizationUnitType
import com.deventra.data.model.OrganizerVerificationStatus
import com.deventra.data.model.UserAccount
import com.deventra.data.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Abstraksi repository Akun Official Instansi (Fakultas/Prodi/Unit) beserta
 * riwayat masa jabatan multi-admin dan permohonan surat kuasa.
 */
interface OrganizationRepository {
    val organizations: StateFlow<List<OfficialOrganization>>
    val tenures: StateFlow<List<OrganizationAdminTenure>>
    val requests: StateFlow<List<OfficialAccountRequest>>

    fun findOrganizationById(organizationId: String): OfficialOrganization?
    fun findOrganizationForEvent(event: EventItem): OfficialOrganization?
    fun getActiveOrganizationsForUser(userId: String): List<OfficialOrganization>
    fun getTenuresForOrganization(organizationId: String): List<OrganizationAdminTenure>
    fun isActiveAdminOfOrganization(organizationId: String, userId: String): Boolean

    fun submitOfficialAccountRequest(
        applicant: UserAccount,
        input: OfficialAccountRequestInput
    ): Result<OfficialAccountRequest>

    fun approveOfficialAccountRequest(
        requestId: String,
        admin: UserAccount?
    ): Result<OfficialAccountRequest>

    fun rejectOfficialAccountRequest(
        requestId: String,
        reason: String,
        admin: UserAccount?
    ): Result<OfficialAccountRequest>

    fun endAdminTenure(
        tenureId: String,
        reason: String,
        admin: UserAccount?
    ): Result<OrganizationAdminTenure>

    fun resetToSeed()
}

/**
 * Implementasi lokal terintegrasi penuh dengan [LocalSessionRepository],
 * [LocalAdminRepository], dan [LocalOrganizerEventRepository].
 */
object LocalOrganizationRepository : OrganizationRepository {

    private val initialOrganizations = listOf(
        OfficialOrganization(
            id = "org-ulil-albab",
            name = "Masjid Ulil Albab (Gedung KH. Kahar Muzakkir)",
            unitType = OrganizationUnitType.UNIT_KAMPUS,
            primaryLocation = "Masjid Ulil Albab & Auditorium KH. Kahar Muzakkir UII",
            facultyParent = "Universitas Islam Indonesia",
            description = "Pusat kegiatan keislaman, kajian Al-Qur'an, bedah buku etika digital, serta aktivitas DPPAI UII.",
            isVerified = true,
            createdAt = "08 Jan 2025",
            maxActiveAdmins = 3
        ),
        OfficialOrganization(
            id = "org-fti",
            name = "Fakultas Teknologi Industri (FTI)",
            unitType = OrganizationUnitType.FAKULTAS,
            primaryLocation = "Gedung KH. Mas Mansur, Kampus Terpadu UII",
            facultyParent = "Fakultas Teknologi Industri",
            description = "Akun resmi Fakultas Teknologi Industri UII yang menaungi seminar teknologi, pelatihan, dan pameran inovasi mahasiswa.",
            isVerified = true,
            createdAt = "12 Jan 2025",
            maxActiveAdmins = 3
        ),
        OfficialOrganization(
            id = "org-hmti",
            name = "HMTI UII",
            unitType = OrganizationUnitType.LEMBAGA,
            primaryLocation = "Gedung KH. Mas Mansur Lt. 2, FTI UII",
            facultyParent = "Fakultas Teknologi Industri",
            description = "Himpunan Mahasiswa Teknik Industri Universitas Islam Indonesia.",
            isVerified = true,
            createdAt = "20 Jan 2025",
            maxActiveAdmins = 3
        ),
        OfficialOrganization(
            id = "org-ybw",
            name = "Yayasan Badan Wakaf (YBW) UII",
            unitType = OrganizationUnitType.UNIT_KAMPUS,
            primaryLocation = "Gedung Rektorat GBPH Prabuningrat UII",
            facultyParent = "Universitas Islam Indonesia",
            description = "Penyelenggara kuliah umum kepemimpinan, kegiatan milad, dan forum strategis Universitas Islam Indonesia.",
            isVerified = true,
            createdAt = "05 Jan 2025",
            maxActiveAdmins = 3
        ),
        OfficialOrganization(
            id = "org-fh",
            name = "Fakultas Hukum (FH) UII",
            unitType = OrganizationUnitType.FAKULTAS,
            primaryLocation = "Gedung Moh. Hatta, Kampus Terpadu UII",
            facultyParent = "Fakultas Hukum",
            description = "Akun resmi kegiatan akademik, kuliah umum hukum, dan diskusi kebijakan Fakultas Hukum UII.",
            isVerified = true,
            createdAt = "10 Feb 2025",
            maxActiveAdmins = 3
        ),
        OfficialOrganization(
            id = "org-fk",
            name = "Fakultas Kedokteran (FK) UII",
            unitType = OrganizationUnitType.FAKULTAS,
            primaryLocation = "Gedung Prof. Dr. Sardjito, Kampus Terpadu UII",
            facultyParent = "Fakultas Kedokteran",
            description = "Akun resmi seminar kesehatan, penelitian medis, dan pengabdian masyarakat Fakultas Kedokteran UII.",
            isVerified = true,
            createdAt = "12 Feb 2025",
            maxActiveAdmins = 3
        ),
        OfficialOrganization(
            id = "org-fbe",
            name = "Fakultas Bisnis dan Ekonomika (FBE) UII",
            unitType = OrganizationUnitType.FAKULTAS,
            primaryLocation = "Gedung Ace Partadiredja, Condongcatur UII",
            facultyParent = "Fakultas Bisnis dan Ekonomika",
            description = "Akun resmi talkshow karier digital, simposium ekonomi syariah, dan forum kewirausahaan FBE UII.",
            isVerified = true,
            createdAt = "14 Feb 2025",
            maxActiveAdmins = 3
        )
    )

    private val initialTenures = listOf(
        // Masjid Ulil Albab (sesuai contoh pengguna)
        OrganizationAdminTenure(
            id = "ten-ulil-active-01",
            organizationId = "org-ulil-albab",
            userId = "usr-adm-ulil-01",
            adminName = "Abdul Manaf",
            adminNim = "19421007",
            adminEmail = "abdul.manaf@uii.ac.id",
            roleTitle = "Admin Utama",
            status = OrganizationAdminStatus.AKTIF,
            startedAt = "10 Jan 2026",
            endedAt = null,
            mandateLetterNumber = "SK-DPPAI/004/I/2026",
            mandateDocumentName = "Surat_Kuasa_Ulil_Albab_2026.pdf",
            approvedBy = "Admin Kemahasiswaan",
            notes = "Penanggung jawab publikasi kajian dan kegiatan Masjid Ulil Albab periode 2026."
        ),
        OrganizationAdminTenure(
            id = "ten-ulil-pending-02",
            organizationId = "org-ulil-albab",
            userId = "usr-adm-ulil-02",
            adminName = "Iwan Tahirin",
            adminNim = "22421034",
            adminEmail = "22421034@students.uii.ac.id",
            roleTitle = "Admin 2",
            status = OrganizationAdminStatus.MENUNGGU_VERIFIKASI,
            startedAt = "Menunggu Persetujuan",
            endedAt = null,
            mandateLetterNumber = "SK-DPPAI/089/XII/2026",
            mandateDocumentName = "Surat_Kuasa_Iwan_Tahirin_Ulil_Albab.pdf",
            approvedBy = null,
            notes = "Pendamping operasional presensi dan publikasi agenda Ramadan & kajian rutin."
        ),
        OrganizationAdminTenure(
            id = "ten-ulil-past-01",
            organizationId = "org-ulil-albab",
            userId = "usr-adm-ulil-old",
            adminName = "Hasan Basri",
            adminNim = "18421011",
            adminEmail = "hasan.basri@uii.ac.id",
            roleTitle = "Admin Utama",
            status = OrganizationAdminStatus.BERAKHIR,
            startedAt = "08 Jan 2025",
            endedAt = "09 Jan 2026",
            mandateLetterNumber = "SK-DPPAI/002/I/2025",
            mandateDocumentName = "Surat_Kuasa_Ulil_Albab_2025.pdf",
            approvedBy = "Admin Kemahasiswaan",
            notes = "Masa tugas periode 2025 telah selesai dan diserahterimakan kepada Abdul Manaf."
        ),

        // Fakultas Teknologi Industri (FTI) (sesuai contoh pengguna + sinkron akun demo Ahmad Fauzan)
        OrganizationAdminTenure(
            id = "ten-fti-active-01",
            organizationId = "org-fti",
            userId = "usr-adm-fti-01",
            adminName = "Fathul Irawan",
            adminNim = "19523015",
            adminEmail = "fathul.irawan@uii.ac.id",
            roleTitle = "Admin Utama",
            status = OrganizationAdminStatus.AKTIF,
            startedAt = "15 Jan 2026",
            endedAt = null,
            mandateLetterNumber = "SK-FTI/018/I/2026",
            mandateDocumentName = "Surat_Kuasa_FTI_2026.pdf",
            approvedBy = "Admin Kemahasiswaan",
            notes = "Koordinator resmi publikasi kegiatan Fakultas Teknologi Industri."
        ),
        OrganizationAdminTenure(
            id = "ten-fti-active-02",
            organizationId = "org-fti",
            userId = "usr-panitia-01",
            adminName = "Ahmad Fauzan",
            adminNim = "21523001",
            adminEmail = "panitia.fti@students.uii.ac.id",
            roleTitle = "Admin 2",
            status = OrganizationAdminStatus.AKTIF,
            startedAt = "01 Feb 2026",
            endedAt = null,
            mandateLetterNumber = "SK-FTI/024/II/2026",
            mandateDocumentName = "SK_Panitia_FTI_Ahmad_Fauzan.pdf",
            approvedBy = "Admin Kemahasiswaan",
            notes = "Pengelola teknis acara mahasiswa dan presensi QR FTI UII."
        ),
        OrganizationAdminTenure(
            id = "ten-fti-past-01",
            organizationId = "org-fti",
            userId = "usr-adm-fti-old",
            adminName = "Rizka Putri",
            adminNim = "18523090",
            adminEmail = "rizka.putri@uii.ac.id",
            roleTitle = "Admin Utama",
            status = OrganizationAdminStatus.BERAKHIR,
            startedAt = "12 Jan 2025",
            endedAt = "14 Jan 2026",
            mandateLetterNumber = "SK-FTI/005/I/2025",
            mandateDocumentName = "Surat_Kuasa_FTI_2025.pdf",
            approvedBy = "Admin Kemahasiswaan",
            notes = "Periode kepengurusan 2025 selesai."
        ),

        // HMTI UII (sinkron akun Siti Nurhaliza)
        OrganizationAdminTenure(
            id = "ten-hmti-active-01",
            organizationId = "org-hmti",
            userId = "usr-mhs-02",
            adminName = "Siti Nurhaliza",
            adminNim = "21523042",
            adminEmail = "21523042@students.uii.ac.id",
            roleTitle = "Admin Utama",
            status = OrganizationAdminStatus.AKTIF,
            startedAt = "01 Feb 2026",
            endedAt = null,
            mandateLetterNumber = "SK-HMTI/011/II/2026",
            mandateDocumentName = "SK_HMTI_UII_2026.pdf",
            approvedBy = "Admin Kemahasiswaan",
            notes = "Ketua Divisi Akademik HMTI UII."
        ),

        // YBW, FH, FK, FBE
        OrganizationAdminTenure(
            id = "ten-ybw-active-01",
            organizationId = "org-ybw",
            userId = "usr-panitia-other",
            adminName = "Sekretariat YBW UII",
            adminNim = "STAFF-YBW",
            adminEmail = "sekretariat.ybw@uii.ac.id",
            roleTitle = "Admin Utama",
            status = OrganizationAdminStatus.AKTIF,
            startedAt = "05 Jan 2026",
            endedAt = null,
            mandateLetterNumber = "SK-YBW/001/I/2026",
            mandateDocumentName = "Surat_Kuasa_YBW_2026.pdf",
            approvedBy = "Admin Kemahasiswaan"
        ),
        OrganizationAdminTenure(
            id = "ten-fh-active-01",
            organizationId = "org-fh",
            userId = "usr-adm-fh-01",
            adminName = "Budi Santoso",
            adminNim = "19410022",
            adminEmail = "budi.santoso@uii.ac.id",
            roleTitle = "Admin Utama",
            status = OrganizationAdminStatus.AKTIF,
            startedAt = "10 Feb 2026",
            endedAt = null,
            mandateLetterNumber = "SK-FH/009/II/2026",
            mandateDocumentName = "Surat_Kuasa_FH_2026.pdf",
            approvedBy = "Admin Kemahasiswaan"
        ),
        OrganizationAdminTenure(
            id = "ten-fk-active-01",
            organizationId = "org-fk",
            userId = "usr-adm-fk-01",
            adminName = "dr. Nadia Larasati",
            adminNim = "STAFF-FK",
            adminEmail = "nadia.larasati@uii.ac.id",
            roleTitle = "Admin Utama",
            status = OrganizationAdminStatus.AKTIF,
            startedAt = "12 Feb 2026",
            endedAt = null,
            mandateLetterNumber = "SK-FK/014/II/2026",
            mandateDocumentName = "Surat_Kuasa_FK_2026.pdf",
            approvedBy = "Admin Kemahasiswaan"
        ),
        OrganizationAdminTenure(
            id = "ten-fbe-active-01",
            organizationId = "org-fbe",
            userId = "usr-adm-fbe-01",
            adminName = "Rendra Kusuma",
            adminNim = "20311056",
            adminEmail = "rendra.kusuma@uii.ac.id",
            roleTitle = "Admin Utama",
            status = OrganizationAdminStatus.AKTIF,
            startedAt = "14 Feb 2026",
            endedAt = null,
            mandateLetterNumber = "SK-FBE/021/II/2026",
            mandateDocumentName = "Surat_Kuasa_FBE_2026.pdf",
            approvedBy = "Admin Kemahasiswaan"
        )
    )

    private val initialRequests = listOf(
        OfficialAccountRequest(
            id = "req-off-001",
            requestType = OfficialRequestType.TAMBAH_ADMIN,
            targetOrganizationId = "org-ulil-albab",
            organizationName = "Masjid Ulil Albab (Gedung KH. Kahar Muzakkir)",
            unitType = OrganizationUnitType.UNIT_KAMPUS,
            primaryLocation = "Masjid Ulil Albab & Auditorium KH. Kahar Muzakkir UII",
            facultyParent = "Universitas Islam Indonesia",
            organizationDescription = "",
            applicantUserId = "usr-adm-ulil-02",
            applicantName = "Iwan Tahirin",
            applicantNim = "22421034",
            applicantEmail = "22421034@students.uii.ac.id",
            roleTitle = "Admin 2",
            mandateLetterNumber = "SK-DPPAI/089/XII/2026",
            mandateDocumentName = "Surat_Kuasa_Iwan_Tahirin_Ulil_Albab.pdf",
            notes = "Mohon verifikasi sebagai Admin 2 Masjid Ulil Albab untuk membantu Abdul Manaf mengelola publikasi kajian & presensi QR.",
            status = OrganizerVerificationStatus.MENUNGGU,
            submittedAt = DeventraDates.shortDateTime(-2, 10, 20)
        ),
        OfficialAccountRequest(
            id = "req-off-002",
            requestType = OfficialRequestType.BUAT_AKUN_OFFICIAL,
            targetOrganizationId = null,
            organizationName = "Program Studi Informatika UII",
            unitType = OrganizationUnitType.PRODI,
            primaryLocation = "Gedung KH. Mas Mansur Lt. 3, FTI UII",
            facultyParent = "Fakultas Teknologi Industri",
            organizationDescription = "Akun resmi kegiatan akademik, kuliah tamu, expo inovasi, dan pelatihan teknis Prodi Informatika UII.",
            applicantUserId = "usr-mhs-03",
            applicantName = "Muhammad Rizky",
            applicantNim = "22523018",
            applicantEmail = "22523018@students.uii.ac.id",
            roleTitle = "Admin Utama",
            mandateLetterNumber = "SK-INF/041/XII/2026",
            mandateDocumentName = "Surat_Kuasa_Prodi_Informatika_UII.pdf",
            notes = "Permohonan pembuatan profil resmi Program Studi Informatika beserta penugasan admin pertama berdasarkan surat kuasa Kaprodi.",
            status = OrganizerVerificationStatus.MENUNGGU,
            submittedAt = DeventraDates.shortDateTime(-1, 14, 15)
        ),
        OfficialAccountRequest(
            id = "req-off-003",
            requestType = OfficialRequestType.BUAT_AKUN_OFFICIAL,
            targetOrganizationId = "org-fti",
            organizationName = "Fakultas Teknologi Industri (FTI)",
            unitType = OrganizationUnitType.FAKULTAS,
            primaryLocation = "Gedung KH. Mas Mansur, Kampus Terpadu UII",
            facultyParent = "Fakultas Teknologi Industri",
            organizationDescription = "Akun resmi Fakultas Teknologi Industri Universitas Islam Indonesia.",
            applicantUserId = "usr-adm-fti-01",
            applicantName = "Fathul Irawan",
            applicantNim = "19523015",
            applicantEmail = "fathul.irawan@uii.ac.id",
            roleTitle = "Admin Utama",
            mandateLetterNumber = "SK-FTI/018/I/2026",
            mandateDocumentName = "Surat_Kuasa_FTI_2026.pdf",
            notes = "Pengaktifan akun resmi FTI periode 2026.",
            status = OrganizerVerificationStatus.TERVERIFIKASI,
            submittedAt = "12 Jan 2026",
            reviewedAt = "15 Jan 2026",
            reviewedBy = "Admin Kemahasiswaan"
        )
    )

    private val _organizations = MutableStateFlow(initialOrganizations)
    override val organizations: StateFlow<List<OfficialOrganization>> = _organizations.asStateFlow()

    private val _tenures = MutableStateFlow(initialTenures)
    override val tenures: StateFlow<List<OrganizationAdminTenure>> = _tenures.asStateFlow()

    private val _requests = MutableStateFlow(initialRequests)
    override val requests: StateFlow<List<OfficialAccountRequest>> = _requests.asStateFlow()

    override fun findOrganizationById(organizationId: String): OfficialOrganization? {
        if (organizationId.isBlank()) return null
        return _organizations.value.firstOrNull { it.id == organizationId }
    }

    override fun findOrganizationForEvent(event: EventItem): OfficialOrganization? {
        if (event.organizationId.isNotBlank()) {
            findOrganizationById(event.organizationId)?.let { return it }
        }
        val orgName = event.organizer.lowercase()
        return _organizations.value.firstOrNull { org ->
            val key = org.name.lowercase()
            orgName.contains(key) ||
                (org.id == "org-ulil-albab" && (orgName.contains("ulil albab") || orgName.contains("al-qur'an"))) ||
                (org.id == "org-hmti" && orgName.contains("hmti")) ||
                (org.id == "org-ybw" && (orgName.contains("ybw") || orgName.contains("wakaf") || orgName.contains("pemasaran"))) ||
                (org.id == "org-fh" && orgName.contains("fh uii")) ||
                (org.id == "org-fk" && orgName.contains("fk uii")) ||
                (org.id == "org-fbe" && (orgName.contains("fbe uii") || orgName.contains("ksei"))) ||
                (org.id == "org-fti" && (orgName.contains("fti uii") || orgName.contains("informatika") || orgName.contains("hmif")))
        }
    }

    override fun getActiveOrganizationsForUser(userId: String): List<OfficialOrganization> {
        if (userId.isBlank()) return emptyList()
        val activeOrgIds = _tenures.value
            .filter { it.userId == userId && it.status == OrganizationAdminStatus.AKTIF }
            .map { it.organizationId }
            .toSet()
        return _organizations.value.filter { it.id in activeOrgIds }
    }

    override fun getTenuresForOrganization(organizationId: String): List<OrganizationAdminTenure> {
        return _tenures.value.filter { it.organizationId == organizationId }
    }

    override fun isActiveAdminOfOrganization(organizationId: String, userId: String): Boolean {
        if (organizationId.isBlank() || userId.isBlank()) return false
        return _tenures.value.any {
            it.organizationId == organizationId &&
                it.userId == userId &&
                it.status == OrganizationAdminStatus.AKTIF
        }
    }

    override fun submitOfficialAccountRequest(
        applicant: UserAccount,
        input: OfficialAccountRequestInput
    ): Result<OfficialAccountRequest> {
        val letterNo = input.mandateLetterNumber.trim()
        val docName = input.mandateDocumentName.trim()
        val roleTitle = input.roleTitle.trim().ifBlank { "Admin" }
        if (letterNo.length < 4) {
            return Result.failure(IllegalArgumentException("Nomor surat kuasa resmi wajib diisi (minimal 4 karakter)."))
        }
        if (docName.isBlank()) {
            return Result.failure(IllegalArgumentException("Lampiran surat kuasa resmi wajib dipilih atau diunggah."))
        }

        val targetOrg = if (input.requestType != OfficialRequestType.BUAT_AKUN_OFFICIAL) {
            input.targetOrganizationId?.let(::findOrganizationById)
                ?: return Result.failure(IllegalArgumentException("Pilih instansi resmi tujuan."))
        } else {
            null
        }

        val orgName = targetOrg?.name ?: input.organizationName.trim()
        if (orgName.length < 3) {
            return Result.failure(IllegalArgumentException("Nama fakultas, prodi, atau unit instansi wajib diisi."))
        }

        var replacedName: String? = null
        if (input.requestType == OfficialRequestType.GANTI_ADMIN) {
            val targetTenure = input.replacesTenureId?.let { id ->
                _tenures.value.firstOrNull {
                    it.id == id &&
                        it.organizationId == targetOrg?.id &&
                        it.status == OrganizationAdminStatus.AKTIF
                }
            } ?: return Result.failure(IllegalArgumentException("Pilih admin aktif yang akan digantikan."))
            replacedName = targetTenure.adminName
        }

        val now = DeventraDates.nowShortDateTime()
        val requestId = DeventraIds.next("req-off-")
        val request = OfficialAccountRequest(
            id = requestId,
            requestType = input.requestType,
            targetOrganizationId = targetOrg?.id,
            organizationName = orgName,
            unitType = targetOrg?.unitType ?: input.unitType,
            primaryLocation = (targetOrg?.primaryLocation ?: input.primaryLocation.trim())
                .ifBlank { "Kampus Terpadu UII" },
            facultyParent = (targetOrg?.facultyParent ?: input.facultyParent.trim())
                .ifBlank { "Universitas Islam Indonesia" },
            organizationDescription = input.organizationDescription.trim(),
            applicantUserId = applicant.id,
            applicantName = applicant.name,
            applicantNim = applicant.nim,
            applicantEmail = applicant.email,
            roleTitle = roleTitle,
            replacesTenureId = input.replacesTenureId,
            replacesAdminName = replacedName,
            mandateLetterNumber = letterNo,
            mandateDocumentName = docName,
            mandateDocumentUri = input.mandateDocumentUri,
            notes = input.notes.trim(),
            status = OrganizerVerificationStatus.MENUNGGU,
            submittedAt = now
        )

        _requests.update { list -> listOf(request) + list }

        // Jika menarget instansi yang sudah terdaftar, langsung catat sebagai Menunggu Verifikasi
        // pada daftar admin instansi agar transparan.
        if (targetOrg != null) {
            val pendingTenure = OrganizationAdminTenure(
                id = "ten-${requestId.removePrefix("req-off-")}",
                organizationId = targetOrg.id,
                userId = applicant.id,
                adminName = applicant.name,
                adminNim = applicant.nim,
                adminEmail = applicant.email,
                roleTitle = roleTitle,
                status = OrganizationAdminStatus.MENUNGGU_VERIFIKASI,
                startedAt = "Menunggu Persetujuan",
                endedAt = null,
                mandateLetterNumber = letterNo,
                mandateDocumentName = docName,
                mandateDocumentUri = input.mandateDocumentUri,
                notes = input.notes.trim()
            )
            _tenures.update { list -> listOf(pendingTenure) + list }
        }

        // Beritahu Administrator kampus
        LocalSessionRepository.allUsers.value
            .filter { it.role == UserRole.ADMIN }
            .forEach { admin ->
                LocalSessionRepository.addNotification(
                    NotificationItem(
                        id = DeventraIds.next("notif-off-"),
                        recipientId = admin.id,
                        audienceRole = UserRole.ADMIN,
                        title = "Permohonan ${input.requestType.label}",
                        message = "${applicant.name} mengajukan ${input.requestType.label.lowercase()} untuk $orgName (SK: $letterNo).",
                        timeAgo = now,
                        category = "Verifikasi Panitia",
                        isRead = false
                    )
                )
            }

        return Result.success(request)
    }

    override fun approveOfficialAccountRequest(
        requestId: String,
        admin: UserAccount?
    ): Result<OfficialAccountRequest> {
        val authorizedAdmin = requireAdmin(admin).getOrElse { return Result.failure(it) }
        val existing = _requests.value.firstOrNull { it.id == requestId }
            ?: return Result.failure(IllegalArgumentException("Permohonan tidak ditemukan."))
        if (existing.status != OrganizerVerificationStatus.MENUNGGU) {
            return Result.failure(IllegalStateException("Permohonan ini sudah diproses sebelumnya."))
        }

        val now = DeventraDates.nowShortDateTime()
        val resolvedOrgId: String
        var replacedTenure: OrganizationAdminTenure? = null

        when (existing.requestType) {
            OfficialRequestType.BUAT_AKUN_OFFICIAL -> {
                resolvedOrgId = existing.targetOrganizationId?.takeIf { it.isNotBlank() }
                    ?: DeventraIds.next("org-")
                if (findOrganizationById(resolvedOrgId) == null) {
                    val createdOrg = OfficialOrganization(
                        id = resolvedOrgId,
                        name = existing.organizationName,
                        unitType = existing.unitType,
                        primaryLocation = existing.primaryLocation,
                        facultyParent = existing.facultyParent,
                        description = existing.organizationDescription.ifBlank {
                            "Akun resmi ${existing.organizationName} di lingkungan Universitas Islam Indonesia."
                        },
                        isVerified = true,
                        createdAt = now,
                        maxActiveAdmins = 3
                    )
                    _organizations.update { list -> listOf(createdOrg) + list }
                }
            }

            OfficialRequestType.TAMBAH_ADMIN -> {
                val org = existing.targetOrganizationId?.let(::findOrganizationById)
                    ?: return Result.failure(IllegalArgumentException("Instansi tujuan tidak ditemukan."))
                val activeCount = _tenures.value.count {
                    it.organizationId == org.id && it.status == OrganizationAdminStatus.AKTIF
                }
                if (activeCount >= org.maxActiveAdmins) {
                    return Result.failure(
                        IllegalStateException(
                            "Batas maksimal ${org.maxActiveAdmins} admin aktif untuk ${org.name} sudah tercapai. Gunakan opsi Ganti Admin atau akhiri masa jabatan salah satu admin."
                        )
                    )
                }
                resolvedOrgId = org.id
            }

            OfficialRequestType.GANTI_ADMIN -> {
                val org = existing.targetOrganizationId?.let(::findOrganizationById)
                    ?: return Result.failure(IllegalArgumentException("Instansi tujuan tidak ditemukan."))
                resolvedOrgId = org.id
                replacedTenure = existing.replacesTenureId?.let { targetId ->
                    _tenures.value.firstOrNull {
                        it.id == targetId &&
                            it.organizationId == org.id &&
                            it.status == OrganizationAdminStatus.AKTIF
                    }
                }
            }
        }

        // Jika pergantian admin, tutup masa jabatan admin lama dengan tanggal berakhir yang jelas
        if (replacedTenure != null) {
            val closed = replacedTenure.copy(
                status = OrganizationAdminStatus.BERAKHIR,
                endedAt = now,
                notes = listOf(replacedTenure.notes, "Digantikan oleh ${existing.applicantName} (SK: ${existing.mandateLetterNumber}).")
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
            )
            _tenures.update { list -> list.map { if (it.id == closed.id) closed else it } }

            maybeDemoteIfNoActiveTenure(replacedTenure.userId, existing.organizationName, now, replacedBy = existing.applicantName)
        }

        // Aktifkan masa jabatan admin baru (update tenure pending bila ada, atau buat baru)
        val linkedPendingId = "ten-${existing.id.removePrefix("req-off-")}"
        val matchedPending = _tenures.value.firstOrNull { item ->
            item.id == linkedPendingId || (
                item.organizationId == resolvedOrgId &&
                    item.userId == existing.applicantUserId &&
                    item.status == OrganizationAdminStatus.MENUNGGU_VERIFIKASI
                )
        }
        if (matchedPending != null) {
            _tenures.update { list ->
                list.map { item ->
                    if (item.id == matchedPending.id) {
                        item.copy(
                            organizationId = resolvedOrgId,
                            status = OrganizationAdminStatus.AKTIF,
                            startedAt = now,
                            endedAt = null,
                            approvedBy = authorizedAdmin.name
                        )
                    } else {
                        item
                    }
                }
            }
        } else {
            val newTenure = OrganizationAdminTenure(
                id = linkedPendingId,
                organizationId = resolvedOrgId,
                userId = existing.applicantUserId,
                adminName = existing.applicantName,
                adminNim = existing.applicantNim,
                adminEmail = existing.applicantEmail,
                roleTitle = existing.roleTitle,
                status = OrganizationAdminStatus.AKTIF,
                startedAt = now,
                endedAt = null,
                mandateLetterNumber = existing.mandateLetterNumber,
                mandateDocumentName = existing.mandateDocumentName,
                mandateDocumentUri = existing.mandateDocumentUri,
                approvedBy = authorizedAdmin.name,
                notes = existing.notes
            )
            _tenures.update { list -> listOf(newTenure) + list }
        }

        val updatedRequest = existing.copy(
            targetOrganizationId = resolvedOrgId,
            status = OrganizerVerificationStatus.TERVERIFIKASI,
            reviewedAt = now,
            reviewedBy = authorizedAdmin.name,
            rejectionReason = null
        )
        _requests.update { list -> list.map { if (it.id == requestId) updatedRequest else it } }

        // Sinkronkan hak Mode Panitia pada akun pemohon bila akun terdaftar di LocalSessionRepository
        LocalSessionRepository.adminUpdateUserAccount(existing.applicantUserId) { user ->
            user.copy(
                organizerStatus = OrganizerVerificationStatus.TERVERIFIKASI,
                role = if (user.role == UserRole.ADMIN) UserRole.ADMIN else UserRole.PANITIA,
                organizationName = existing.organizationName
            )
        }

        LocalSessionRepository.addNotification(
            NotificationItem(
                id = DeventraIds.next("notif-off-"),
                recipientId = existing.applicantUserId,
                audienceRole = UserRole.PANITIA,
                title = "Permohonan Instansi Disetujui",
                message = "${existing.requestType.label} untuk ${existing.organizationName} (SK: ${existing.mandateLetterNumber}) telah disetujui.",
                timeAgo = now,
                category = "Verifikasi Panitia",
                isRead = false
            )
        )

        LocalAdminRepository.recordOrganizationAuditLog(
            title = "${existing.requestType.label} disetujui: ${existing.applicantName} (${existing.organizationName})",
            details = buildString {
                append("Nomor Surat Kuasa: ${existing.mandateLetterNumber} • Dokumen: ${existing.mandateDocumentName}.")
                if (replacedTenure != null) {
                    append(" Menggantikan ${replacedTenure.adminName} (masa jabatan berakhir $now).")
                }
            },
            targetId = resolvedOrgId,
            admin = authorizedAdmin,
            timestamp = now
        )

        return Result.success(updatedRequest)
    }

    override fun rejectOfficialAccountRequest(
        requestId: String,
        reason: String,
        admin: UserAccount?
    ): Result<OfficialAccountRequest> {
        val authorizedAdmin = requireAdmin(admin).getOrElse { return Result.failure(it) }
        val cleanedReason = reason.trim()
        if (cleanedReason.length < 5) {
            return Result.failure(IllegalArgumentException("Alasan penolakan minimal 5 karakter wajib diisi."))
        }
        val existing = _requests.value.firstOrNull { it.id == requestId }
            ?: return Result.failure(IllegalArgumentException("Permohonan tidak ditemukan."))

        val now = DeventraDates.nowShortDateTime()
        val updated = existing.copy(
            status = OrganizerVerificationStatus.DITOLAK,
            reviewedAt = now,
            reviewedBy = authorizedAdmin.name,
            rejectionReason = cleanedReason
        )
        _requests.update { list -> list.map { if (it.id == requestId) updated else it } }

        val linkedPendingId = "ten-${existing.id.removePrefix("req-off-")}"
        _tenures.update { list ->
            list.map { item ->
                val matchesPending = item.status == OrganizationAdminStatus.MENUNGGU_VERIFIKASI && (
                    item.id == linkedPendingId || (
                        item.organizationId == existing.targetOrganizationId &&
                            item.userId == existing.applicantUserId
                        )
                    )
                if (matchesPending) {
                    item.copy(
                        status = OrganizationAdminStatus.DITOLAK,
                        endedAt = now,
                        approvedBy = authorizedAdmin.name,
                        notes = "Ditolak: $cleanedReason"
                    )
                } else {
                    item
                }
            }
        }

        LocalSessionRepository.addNotification(
            NotificationItem(
                id = DeventraIds.next("notif-off-"),
                recipientId = existing.applicantUserId,
                audienceRole = UserRole.PESERTA,
                title = "Permohonan Instansi Ditolak",
                message = "Permohonan ${existing.organizationName} ditolak: $cleanedReason",
                timeAgo = now,
                category = "Verifikasi Panitia",
                isRead = false
            )
        )

        LocalAdminRepository.recordOrganizationAuditLog(
            title = "${existing.requestType.label} ditolak: ${existing.applicantName} (${existing.organizationName})",
            details = "Alasan: $cleanedReason • SK: ${existing.mandateLetterNumber}",
            targetId = existing.id,
            admin = authorizedAdmin,
            timestamp = now
        )

        return Result.success(updated)
    }

    override fun endAdminTenure(
        tenureId: String,
        reason: String,
        admin: UserAccount?
    ): Result<OrganizationAdminTenure> {
        val authorizedAdmin = requireAdmin(admin).getOrElse { return Result.failure(it) }
        val existing = _tenures.value.firstOrNull { it.id == tenureId }
            ?: return Result.failure(IllegalArgumentException("Data masa jabatan admin tidak ditemukan."))
        if (existing.status != OrganizationAdminStatus.AKTIF) {
            return Result.failure(IllegalStateException("Hanya masa jabatan aktif yang dapat diakhiri."))
        }

        val now = DeventraDates.nowShortDateTime()
        val orgName = findOrganizationById(existing.organizationId)?.name ?: "Instansi UII"
        val cleanedReason = reason.trim().ifBlank { "Masa jabatan diakhiri oleh Administrator Kampus." }
        val closed = existing.copy(
            status = OrganizationAdminStatus.BERAKHIR,
            endedAt = now,
            notes = listOf(existing.notes, cleanedReason).filter { it.isNotBlank() }.joinToString(" ")
        )
        _tenures.update { list -> list.map { if (it.id == tenureId) closed else it } }

        maybeDemoteIfNoActiveTenure(existing.userId, orgName, now, replacedBy = null)

        LocalAdminRepository.recordOrganizationAuditLog(
            title = "Masa jabatan admin berakhir: ${existing.adminName} ($orgName)",
            details = "Mulai: ${existing.startedAt} • Berakhir: $now • Catatan: $cleanedReason",
            targetId = closed.id,
            admin = authorizedAdmin,
            timestamp = now
        )

        return Result.success(closed)
    }

    private fun maybeDemoteIfNoActiveTenure(
        userId: String,
        orgName: String,
        endedAt: String,
        replacedBy: String?
    ) {
        val stillActive = _tenures.value.any {
            it.userId == userId && it.status == OrganizationAdminStatus.AKTIF
        }
        if (!stillActive) {
            LocalSessionRepository.adminUpdateUserAccount(userId) { user ->
                if (user.role == UserRole.ADMIN) {
                    user
                } else {
                    user.copy(
                        role = UserRole.PESERTA,
                        organizerStatus = OrganizerVerificationStatus.BELUM_MENGAJUKAN
                    )
                }
            }
        }
        val extra = if (!replacedBy.isNullOrBlank()) " dan diserahterimakan kepada $replacedBy" else ""
        LocalSessionRepository.addNotification(
            NotificationItem(
                id = DeventraIds.next("notif-term-"),
                recipientId = userId,
                audienceRole = UserRole.PESERTA,
                title = "Masa Jabatan Admin $orgName Berakhir",
                message = "Masa tugas Anda pada $orgName resmi berakhir pada $endedAt$extra.",
                timeAgo = endedAt,
                category = "Verifikasi Panitia",
                isRead = false
            )
        )
    }

    private fun requireAdmin(admin: UserAccount?): Result<UserAccount> {
        if (admin == null || !RoleAccessManager.canAccessAdmin(admin)) {
            return Result.failure(
                SecurityException("Akses ditolak: tindakan ini hanya diizinkan bagi akun Administrator Deventra.")
            )
        }
        return Result.success(admin)
    }

    internal fun replaceOrganizations(items: List<OfficialOrganization>) {
        _organizations.value = items
    }

    internal fun replaceTenures(items: List<OrganizationAdminTenure>) {
        _tenures.value = items
    }

    internal fun replaceRequests(items: List<OfficialAccountRequest>) {
        _requests.value = items
    }

    override fun resetToSeed() {
        _organizations.value = initialOrganizations
        _tenures.value = initialTenures
        _requests.value = initialRequests
    }
}
