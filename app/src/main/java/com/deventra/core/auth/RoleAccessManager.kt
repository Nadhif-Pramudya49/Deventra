package com.deventra.core.auth

import com.deventra.data.model.OrganizerVerificationStatus
import com.deventra.data.model.UserAccount
import com.deventra.data.model.UserRole
import com.deventra.data.repository.LocalOrganizationRepository

/**
 * Mengatur kontrol akses berbasis peran (RBAC) untuk ekosistem Deventra UII.
 */
object RoleAccessManager {

    fun canAccessParticipant(user: UserAccount?): Boolean = user != null

    fun canSwitchToOrganizerMode(user: UserAccount?): Boolean {
        if (user == null) return false
        return user.role == UserRole.PANITIA ||
            user.organizerStatus == OrganizerVerificationStatus.TERVERIFIKASI ||
            LocalOrganizationRepository.getActiveOrganizationsForUser(user.id).isNotEmpty()
    }

    fun requiresOrganizerVerification(user: UserAccount?): Boolean {
        if (user == null) return false
        return user.role == UserRole.PESERTA &&
            user.organizerStatus != OrganizerVerificationStatus.TERVERIFIKASI
    }

    fun canAccessAdmin(user: UserAccount?): Boolean {
        return user?.role == UserRole.ADMIN
    }

    fun defaultLandingRole(user: UserAccount): UserRole {
        return when (user.role) {
            UserRole.ADMIN -> UserRole.ADMIN
            UserRole.PANITIA, UserRole.PESERTA -> UserRole.PESERTA
        }
    }
}

/**
 * Penampung tampilan ketika tidak ada sesi aktif. ID-nya sengaja kosong sehingga tidak pernah
 * cocok dengan pemilik data mana pun; jangan diganti dengan akun demo.
 */
val NoSessionAccount = UserAccount(
    id = "",
    name = "Pengguna",
    nim = "-",
    email = "-",
    faculty = "-",
    role = UserRole.PESERTA,
    organizerStatus = OrganizerVerificationStatus.BELUM_MENGAJUKAN,
    phoneNumber = "",
    bio = ""
)

object DemoAccounts {
    val peserta = UserAccount(
        id = "usr-peserta-01",
        name = "Ahmad Fauzan",
        nim = "21523001",
        email = "21523001@students.uii.ac.id",
        faculty = "Fakultas Teknologi Industri",
        studyProgram = "Informatika",
        role = UserRole.PESERTA,
        organizerStatus = OrganizerVerificationStatus.BELUM_MENGAJUKAN,
        phoneNumber = "0812-3456-7890",
        bio = "Mahasiswa Informatika UII yang aktif dalam kegiatan teknologi dan inovasi kampus."
    )

    val panitiaTerverifikasi = UserAccount(
        id = "usr-panitia-01",
        name = "Ahmad Fauzan",
        nim = "21523001",
        email = "panitia.fti@students.uii.ac.id",
        faculty = "Fakultas Teknologi Industri",
        studyProgram = "Informatika",
        phoneNumber = "0812-3456-7890",
        bio = "Mahasiswa Informatika UII yang aktif dalam kegiatan teknologi dan inovasi kampus.",
        role = UserRole.PANITIA,
        organizerStatus = OrganizerVerificationStatus.TERVERIFIKASI,
        organizationName = "Panitia Mahasiswa FTI UII"
    )

    val admin = UserAccount(
        id = "usr-admin-01",
        name = "Admin Kemahasiswaan",
        nim = "ADMIN-UII",
        email = "admin@uii.ac.id",
        faculty = "Direktorat Pembinaan Kemahasiswaan UII",
        role = UserRole.ADMIN,
        organizerStatus = OrganizerVerificationStatus.TERVERIFIKASI,
        organizationName = "Universitas Islam Indonesia",
        phoneNumber = "0812-2700-1945",
        bio = "Administrator Direktorat Pembinaan Kemahasiswaan UII."
    )
}
