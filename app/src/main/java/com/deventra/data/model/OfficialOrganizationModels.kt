package com.deventra.data.model

import kotlinx.serialization.Serializable

/**
 * Klasifikasi unit/instansi resmi di lingkungan Universitas Islam Indonesia.
 */
@Serializable
enum class OrganizationUnitType(val label: String) {
    FAKULTAS("Fakultas"),
    PRODI("Program Studi"),
    UNIT_KAMPUS("Unit / Pusat Studi"),
    LEMBAGA("Lembaga / Organisasi"),
    UKM("UKM")
}

/**
 * Status masa jabatan admin pada suatu instansi resmi Deventra.
 */
@Serializable
enum class OrganizationAdminStatus(val label: String) {
    AKTIF("Aktif"),
    MENUNGGU_VERIFIKASI("Menunggu Verifikasi"),
    BERAKHIR("Berakhir"),
    DITOLAK("Ditolak")
}

/**
 * Jenis permohonan akun resmi & surat kuasa admin yang diajukan ke Administrator Kampus.
 */
@Serializable
enum class OfficialRequestType(val label: String) {
    BUAT_AKUN_OFFICIAL("Buat Akun Official Baru"),
    TAMBAH_ADMIN("Tambah Admin Instansi"),
    GANTI_ADMIN("Pergantian Admin Instansi")
}

/**
 * Profil tetap instansi/fakultas/prodi/unit resmi UII yang dapat memiliki multi-admin bergilir.
 */
@Serializable
data class OfficialOrganization(
    val id: String,
    val name: String,
    val unitType: OrganizationUnitType,
    val primaryLocation: String,
    val facultyParent: String = "",
    val description: String = "",
    val isVerified: Boolean = true,
    val createdAt: String,
    val maxActiveAdmins: Int = 3
)

/**
 * Rekaman masa jabatan admin pada suatu instansi resmi (mulai, berakhir, status, dan surat kuasa)
 * agar transparan dan akuntabel saat kepengurusan berganti.
 */
@Serializable
data class OrganizationAdminTenure(
    val id: String,
    val organizationId: String,
    val userId: String,
    val adminName: String,
    val adminNim: String,
    val adminEmail: String,
    val roleTitle: String,
    val status: OrganizationAdminStatus,
    val startedAt: String,
    val endedAt: String? = null,
    val mandateLetterNumber: String,
    val mandateDocumentName: String,
    val mandateDocumentUri: String? = null,
    val approvedBy: String? = null,
    val notes: String = ""
)

/**
 * Permohonan resmi yang diajukan ke Administrator Kampus (pembuatan akun official baru,
 * penambahan admin pendamping, atau pergantian admin berdasarkan surat kuasa).
 */
@Serializable
data class OfficialAccountRequest(
    val id: String,
    val requestType: OfficialRequestType,
    val targetOrganizationId: String? = null,
    val organizationName: String,
    val unitType: OrganizationUnitType,
    val primaryLocation: String,
    val facultyParent: String = "",
    val organizationDescription: String = "",
    val applicantUserId: String,
    val applicantName: String,
    val applicantNim: String,
    val applicantEmail: String,
    val roleTitle: String,
    val replacesTenureId: String? = null,
    val replacesAdminName: String? = null,
    val mandateLetterNumber: String,
    val mandateDocumentName: String,
    val mandateDocumentUri: String? = null,
    val notes: String = "",
    val status: OrganizerVerificationStatus,
    val submittedAt: String,
    val reviewedAt: String? = null,
    val reviewedBy: String? = null,
    val rejectionReason: String? = null
)

/**
 * Input formulir pengajuan akun official atau surat kuasa admin instansi.
 */
data class OfficialAccountRequestInput(
    val requestType: OfficialRequestType,
    val targetOrganizationId: String? = null,
    val organizationName: String,
    val unitType: OrganizationUnitType,
    val primaryLocation: String,
    val facultyParent: String = "",
    val organizationDescription: String = "",
    val roleTitle: String,
    val replacesTenureId: String? = null,
    val mandateLetterNumber: String,
    val mandateDocumentName: String,
    val mandateDocumentUri: String? = null,
    val notes: String = ""
)
