package com.deventra.data.repository

import com.deventra.core.auth.RoleAccessManager
import com.deventra.core.time.DeventraDates
import com.deventra.data.model.AdminAuditActionType
import com.deventra.data.model.AdminAuditLog
import com.deventra.data.model.EventCategory
import com.deventra.data.model.EventCategoryConfig
import com.deventra.data.model.EventItem
import com.deventra.data.model.NotificationCategories
import com.deventra.data.model.NotificationItem
import com.deventra.data.model.OrganizerVerificationApplication
import com.deventra.data.model.OrganizerVerificationRequest
import com.deventra.data.model.OrganizerVerificationStatus
import com.deventra.data.model.UserAccount
import com.deventra.data.model.UserAccountStatus
import com.deventra.data.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Abstraksi repository manajemen Admin Deventra (siap dihubungkan ke backend REST/GraphQL).
 */
interface AdminRepository {
    val verificationApplications: StateFlow<List<OrganizerVerificationApplication>>
    val categories: StateFlow<List<EventCategoryConfig>>
    val auditLogs: StateFlow<List<AdminAuditLog>>

    fun approveOrganizerVerification(
        applicationId: String,
        admin: UserAccount?
    ): Result<OrganizerVerificationApplication>

    fun rejectOrganizerVerification(
        applicationId: String,
        reason: String,
        admin: UserAccount?
    ): Result<OrganizerVerificationApplication>

    fun approveEvent(
        eventId: String,
        notes: String = "",
        admin: UserAccount?
    ): Result<EventItem>

    fun rejectEvent(
        eventId: String,
        reason: String,
        admin: UserAccount?
    ): Result<EventItem>

    fun updateUserAccountStatus(
        targetUserId: String,
        newStatus: UserAccountStatus,
        admin: UserAccount?
    ): Result<UserAccount>

    fun updateUserOrganizerAccess(
        targetUserId: String,
        grantOrganizer: Boolean,
        admin: UserAccount?
    ): Result<UserAccount>

    fun addCategory(
        name: String,
        description: String,
        admin: UserAccount?
    ): Result<EventCategoryConfig>

    fun editCategory(
        categoryId: String,
        name: String,
        description: String,
        admin: UserAccount?
    ): Result<EventCategoryConfig>

    fun setCategoryActive(
        categoryId: String,
        isActive: Boolean,
        admin: UserAccount?
    ): Result<EventCategoryConfig>

    fun syncSubmittedVerificationApplication(
        user: UserAccount,
        request: OrganizerVerificationRequest
    )

    fun resetToSeed()
}

/**
 * Implementasi lokal terintegrasi penuh dengan [LocalSessionRepository],
 * [LocalOrganizerEventRepository], dan [ParticipantEventRepository].
 */
object LocalAdminRepository : AdminRepository {


    private val initialApplications = listOf(
        OrganizerVerificationApplication(
            id = "ver-001",
            userId = "usr-mhs-03",
            applicantName = "Muhammad Rizky",
            applicantNim = "22523018",
            applicantEmail = "22523018@students.uii.ac.id",
            faculty = "Fakultas Teknologi Industri",
            organizationName = "HMIF UII",
            position = "Koordinator Divisi Workshop",
            documentFileName = "SK_Pengurus_HMIF_${DeventraDates.currentYear()}.pdf",
            documentSummary = "SK Dekan FTI UII No. 114/SK-FTI/${DeventraDates.currentYear()} tentang Kepengurusan Himpunan Mahasiswa Informatika.",
            notes = "Mengajukan hak akses panitia untuk pengelolaan Workshop Artificial Intelligence dan kompetisi FTI.",
            status = OrganizerVerificationStatus.MENUNGGU,
            submittedAt = DeventraDates.shortDateTime(-4, 9, 15)
        ),
        OrganizerVerificationApplication(
            id = "ver-002",
            userId = "usr-mhs-04",
            applicantName = "Aulia Rahmawati",
            applicantNim = "21523089",
            applicantEmail = "21523089@students.uii.ac.id",
            faculty = "Fakultas Teknik Desain Inovasi",
            organizationName = "UKM Penalaran & Riset UII",
            position = "Sekretaris Umum",
            documentFileName = "Surat_Tugas_UKM_Riset_UII.pdf",
            documentSummary = "Surat Tugas Pembina UKM Penalaran & Riset UII periode ${DeventraDates.academicYear()}.",
            notes = "Diperlukan untuk publikasi Simposium Riset & Karya Ilmiah tingkat universitas.",
            status = OrganizerVerificationStatus.MENUNGGU,
            submittedAt = DeventraDates.shortDateTime(-5, 15, 40)
        ),
        OrganizerVerificationApplication(
            id = "ver-003",
            userId = "usr-mhs-02",
            applicantName = "Siti Nurhaliza",
            applicantNim = "21523042",
            applicantEmail = "21523042@students.uii.ac.id",
            faculty = "Fakultas Teknologi Industri",
            organizationName = "HMTI UII",
            position = "Ketua Divisi Akademik",
            documentFileName = "SK_HMTI_UII_${DeventraDates.currentYear()}.pdf",
            documentSummary = "SK Pengurus HMTI Universitas Islam Indonesia disahkan Dekan FTI.",
            notes = "Pengajuan verifikasi panitia kegiatan akademik FTI.",
            status = OrganizerVerificationStatus.TERVERIFIKASI,
            submittedAt = DeventraDates.shortDateTime(-8, 10),
            reviewedAt = DeventraDates.shortDateTime(-7, 11, 20),
            reviewedBy = "Admin Kemahasiswaan"
        )
    )

    private val initialCategories = listOf(
        EventCategoryConfig(
            id = "cat-1",
            name = "Seminar",
            description = "Forum ilmiah, simposium, dan kuliah umum",
            isActive = true,
            linkedCategory = EventCategory.SEMINAR
        ),
        EventCategoryConfig(
            id = "cat-2",
            name = "Workshop",
            description = "Sesi praktik langsung & pelatihan teknis",
            isActive = true,
            linkedCategory = EventCategory.WORKSHOP
        ),
        EventCategoryConfig(
            id = "cat-3",
            name = "Kompetisi",
            description = "Perlombaan akademik & inovasi mahasiswa",
            isActive = true,
            linkedCategory = EventCategory.KOMPETISI
        ),
        EventCategoryConfig(
            id = "cat-4",
            name = "Talkshow",
            description = "Diskusi interaktif dan berbagi pengalaman",
            isActive = true,
            linkedCategory = EventCategory.TALKSHOW
        ),
        EventCategoryConfig(
            id = "cat-5",
            name = "Festival",
            description = "Pekan kreatif, bazar, dan perayaan kampus",
            isActive = true,
            linkedCategory = EventCategory.FESTIVAL
        ),
        EventCategoryConfig(
            id = "cat-6",
            name = "Seni & Budaya",
            description = "Pameran karya seni dan pertunjukan budaya mahasiswa",
            isActive = true,
            linkedCategory = EventCategory.SENI_BUDAYA
        ),
        EventCategoryConfig(
            id = "cat-7",
            name = "Pengabdian Masyarakat",
            description = "Aksi sosial & KKN tematik mahasiswa UII",
            isActive = false,
            linkedCategory = null
        )
    )

    private val initialAuditLogs = listOf(
        AdminAuditLog(
            id = "aud-1",
            actionType = AdminAuditActionType.MODERASI_ACARA,
            title = "Acara \"Simposium Ekonomi Syariah Mahasiswa\" ditolak",
            details = "Catatan: Lampirkan surat rekomendasi resmi dari Fakultas Bisnis dan Ekonomika UII.",
            targetId = "evt-admin-rejected-01",
            adminId = "usr-admin-01",
            adminName = "Admin Kemahasiswaan",
            adminEmail = "admin@uii.ac.id",
            timestamp = DeventraDates.shortDateTime(-6, 14, 20)
        ),
        AdminAuditLog(
            id = "aud-2",
            actionType = AdminAuditActionType.VERIFIKASI_PANITIA,
            title = "Verifikasi panitia Siti Nurhaliza (HMTI UII) disetujui",
            details = "Akun memperoleh hak akses Mode Panitia Terverifikasi.",
            targetId = "ver-003",
            adminId = "usr-admin-01",
            adminName = "Admin Kemahasiswaan",
            adminEmail = "admin@uii.ac.id",
            timestamp = DeventraDates.shortDateTime(-7, 11, 20)
        ),
        AdminAuditLog(
            id = "aud-3",
            actionType = AdminAuditActionType.MANAJEMEN_PENGGUNA,
            title = "Status akun Zahra Amalia diubah ke Nonaktif",
            details = "Penangguhan sementara menunggu pemutakhiran data mahasiswa.",
            targetId = "usr-mhs-06",
            adminId = "usr-admin-01",
            adminName = "Admin Kemahasiswaan",
            adminEmail = "admin@uii.ac.id",
            timestamp = DeventraDates.shortDateTime(-8, 16, 5)
        )
    )

    private val _verificationApplications = MutableStateFlow(initialApplications)
    override val verificationApplications: StateFlow<List<OrganizerVerificationApplication>> =
        _verificationApplications.asStateFlow()

    private val _categories = MutableStateFlow(initialCategories)
    override val categories: StateFlow<List<EventCategoryConfig>> = _categories.asStateFlow()

    private val _auditLogs = MutableStateFlow(initialAuditLogs)
    override val auditLogs: StateFlow<List<AdminAuditLog>> = _auditLogs.asStateFlow()

    override fun approveOrganizerVerification(
        applicationId: String,
        admin: UserAccount?
    ): Result<OrganizerVerificationApplication> {
        val authorizedAdmin = requireAdmin(admin).getOrElse { return Result.failure(it) }
        val existing = _verificationApplications.value.firstOrNull { it.id == applicationId }
            ?: return Result.failure(IllegalArgumentException("Permohonan verifikasi tidak ditemukan."))

        val now = formatCurrentTimestamp()
        val updatedApp = existing.copy(
            status = OrganizerVerificationStatus.TERVERIFIKASI,
            reviewedAt = now,
            reviewedBy = authorizedAdmin.name,
            rejectionReason = null
        )

        _verificationApplications.update { list ->
            list.map { if (it.id == applicationId) updatedApp else it }
        }

        LocalSessionRepository.adminUpdateUserAccount(existing.userId) { user ->
            user.copy(
                organizerStatus = OrganizerVerificationStatus.TERVERIFIKASI,
                role = if (user.role == UserRole.ADMIN) UserRole.ADMIN else UserRole.PANITIA,
                organizationName = existing.organizationName
            )
        }

        LocalSessionRepository.addNotification(
            NotificationItem(
                id = DeventraIds.next("notif-adm-"),
                recipientId = existing.userId,
                audienceRole = UserRole.PANITIA,
                title = "Verifikasi Panitia Disetujui",
                message = "Permohonan panitia ${existing.organizationName} untuk ${existing.applicantName} telah disetujui Administrator.",
                timeAgo = DeventraDates.nowShortDateTime(),
                category = "Verifikasi Panitia",
                isRead = false
            )
        )

        appendAuditLog(
            actionType = AdminAuditActionType.VERIFIKASI_PANITIA,
            title = "Verifikasi panitia ${existing.applicantName} (${existing.organizationName}) disetujui",
            details = "Izin Mode Panitia diaktifkan dan disinkronkan ke akun pengguna.",
            targetId = existing.id,
            admin = authorizedAdmin,
            timestamp = now
        )
        return Result.success(updatedApp)
    }

    override fun rejectOrganizerVerification(
        applicationId: String,
        reason: String,
        admin: UserAccount?
    ): Result<OrganizerVerificationApplication> {
        val authorizedAdmin = requireAdmin(admin).getOrElse { return Result.failure(it) }
        val cleanedReason = reason.trim()
        if (cleanedReason.length < 5) {
            return Result.failure(IllegalArgumentException("Alasan penolakan minimal 5 karakter wajib diisi."))
        }
        val existing = _verificationApplications.value.firstOrNull { it.id == applicationId }
            ?: return Result.failure(IllegalArgumentException("Permohonan verifikasi tidak ditemukan."))

        val now = formatCurrentTimestamp()
        val updatedApp = existing.copy(
            status = OrganizerVerificationStatus.DITOLAK,
            reviewedAt = now,
            reviewedBy = authorizedAdmin.name,
            rejectionReason = cleanedReason
        )

        _verificationApplications.update { list ->
            list.map { if (it.id == applicationId) updatedApp else it }
        }

        LocalSessionRepository.adminUpdateUserAccount(existing.userId) { user ->
            user.copy(
                organizerStatus = OrganizerVerificationStatus.DITOLAK,
                role = if (user.role == UserRole.ADMIN) UserRole.ADMIN else UserRole.PESERTA
            )
        }

        LocalSessionRepository.addNotification(
            NotificationItem(
                id = DeventraIds.next("notif-adm-"),
                recipientId = existing.userId,
                audienceRole = UserRole.PESERTA,
                title = "Verifikasi Panitia Perlu Perbaikan",
                message = "Pengajuan ${existing.organizationName} ditolak: $cleanedReason",
                timeAgo = DeventraDates.nowShortDateTime(),
                category = "Verifikasi Panitia",
                isRead = false
            )
        )

        appendAuditLog(
            actionType = AdminAuditActionType.VERIFIKASI_PANITIA,
            title = "Verifikasi panitia ${existing.applicantName} (${existing.organizationName}) ditolak",
            details = "Alasan: $cleanedReason",
            targetId = existing.id,
            admin = authorizedAdmin,
            timestamp = now
        )
        return Result.success(updatedApp)
    }

    override fun approveEvent(
        eventId: String,
        notes: String,
        admin: UserAccount?
    ): Result<EventItem> {
        val authorizedAdmin = requireAdmin(admin).getOrElse { return Result.failure(it) }
        val now = formatCurrentTimestamp()
        val updated = LocalOrganizerEventRepository.applyAdminModerationValidated(
            eventId = eventId,
            approve = true,
            reason = notes.trim(),
            adminName = authorizedAdmin.name,
            moderatedAt = now
        ).getOrElse { return Result.failure(it) }

        LocalSessionRepository.addNotification(
            NotificationItem(
                id = DeventraIds.next("notif-adm-"),
                recipientId = updated.organizerId,
                audienceRole = UserRole.PANITIA,
                title = "Acara Disetujui & Dipublikasikan",
                message = "${updated.title} oleh ${updated.organizer} kini tersedia di katalog Peserta.",
                timeAgo = DeventraDates.nowShortDateTime(),
                category = "Moderasi Acara",
                isRead = false
            )
        )
        notifyParticipantsOfNewEvent(updated)

        appendAuditLog(
            actionType = AdminAuditActionType.MODERASI_ACARA,
            title = "Acara \"${updated.title}\" disetujui & dipublikasikan",
            details = notes.trim().ifBlank { "Memenuhi standar kurasi dan kelayakan kegiatan kampus UII." },
            targetId = updated.id,
            admin = authorizedAdmin,
            timestamp = now
        )
        return Result.success(updated)
    }

    /**
     * Mengabarkan acara yang baru dipublikasikan ke seluruh akun aktif non-admin (kecuali panitia
     * pengelolanya). Penerima yang mematikan "Acara Kampus Terbaru" dilewati oleh [LocalSessionRepository.addNotification].
     */
    private fun notifyParticipantsOfNewEvent(event: EventItem) {
        LocalSessionRepository.allUsers.value
            .filter {
                it.role != UserRole.ADMIN &&
                    it.id != event.organizerId &&
                    it.accountStatus == UserAccountStatus.AKTIF
            }
            .forEach { user ->
                LocalSessionRepository.addNotification(
                    NotificationItem(
                        id = DeventraIds.next("notif-new-event-"),
                        recipientId = user.id,
                        audienceRole = UserRole.PESERTA,
                        title = "Acara Baru: ${event.title}",
                        message = "${event.organizer} membuka pendaftaran ${event.title} • ${event.dateTime} di ${event.location}.",
                        timeAgo = DeventraDates.nowShortDateTime(),
                        category = NotificationCategories.ACARA_BARU,
                        isRead = false
                    )
                )
            }
    }

    override fun rejectEvent(
        eventId: String,
        reason: String,
        admin: UserAccount?
    ): Result<EventItem> {
        val authorizedAdmin = requireAdmin(admin).getOrElse { return Result.failure(it) }
        val cleanedReason = reason.trim()
        if (cleanedReason.length < 5) {
            return Result.failure(IllegalArgumentException("Alasan penolakan acara minimal 5 karakter wajib diisi."))
        }
        val now = formatCurrentTimestamp()
        val updated = LocalOrganizerEventRepository.applyAdminModerationValidated(
            eventId = eventId,
            approve = false,
            reason = cleanedReason,
            adminName = authorizedAdmin.name,
            moderatedAt = now
        ).getOrElse { return Result.failure(it) }

        LocalSessionRepository.addNotification(
            NotificationItem(
                id = DeventraIds.next("notif-adm-"),
                recipientId = updated.organizerId,
                audienceRole = UserRole.PANITIA,
                title = "Pengajuan Acara Ditolak",
                message = "${updated.title} perlu revisi: $cleanedReason",
                timeAgo = DeventraDates.nowShortDateTime(),
                category = "Moderasi Acara",
                isRead = false
            )
        )

        appendAuditLog(
            actionType = AdminAuditActionType.MODERASI_ACARA,
            title = "Acara \"${updated.title}\" ditolak Admin",
            details = "Alasan: $cleanedReason",
            targetId = updated.id,
            admin = authorizedAdmin,
            timestamp = now
        )
        return Result.success(updated)
    }

    override fun updateUserAccountStatus(
        targetUserId: String,
        newStatus: UserAccountStatus,
        admin: UserAccount?
    ): Result<UserAccount> {
        val authorizedAdmin = requireAdmin(admin).getOrElse { return Result.failure(it) }
        if (targetUserId == authorizedAdmin.id && newStatus == UserAccountStatus.NONAKTIF) {
            return Result.failure(IllegalStateException("Administrator tidak dapat menonaktifkan akunnya sendiri."))
        }
        val existing = LocalSessionRepository.findUserById(targetUserId)
            ?: return Result.failure(IllegalArgumentException("Pengguna tidak ditemukan."))
        if (existing.role == UserRole.ADMIN && newStatus == UserAccountStatus.NONAKTIF) {
            return Result.failure(IllegalStateException("Akun Administrator utama tidak dapat dinonaktifkan."))
        }

        val updated = LocalSessionRepository.adminUpdateUserAccount(targetUserId) {
            it.copy(accountStatus = newStatus)
        } ?: return Result.failure(IllegalArgumentException("Gagal memperbarui akun."))

        appendAuditLog(
            actionType = AdminAuditActionType.MANAJEMEN_PENGGUNA,
            title = "Status akun ${updated.name} diubah ke ${newStatus.label}",
            details = "Email: ${updated.email} • NIM: ${updated.nim}",
            targetId = updated.id,
            admin = authorizedAdmin,
            timestamp = formatCurrentTimestamp()
        )
        return Result.success(updated)
    }

    override fun updateUserOrganizerAccess(
        targetUserId: String,
        grantOrganizer: Boolean,
        admin: UserAccount?
    ): Result<UserAccount> {
        val authorizedAdmin = requireAdmin(admin).getOrElse { return Result.failure(it) }
        val existing = LocalSessionRepository.findUserById(targetUserId)
            ?: return Result.failure(IllegalArgumentException("Pengguna tidak ditemukan."))
        if (existing.role == UserRole.ADMIN) {
            return Result.failure(IllegalStateException("Hak akses akun Administrator tidak dapat diubah melalui pengelolaan pengguna."))
        }

        val updated = LocalSessionRepository.adminUpdateUserAccount(targetUserId) { user ->
            if (grantOrganizer) {
                user.copy(
                    role = UserRole.PANITIA,
                    organizerStatus = OrganizerVerificationStatus.TERVERIFIKASI,
                    organizationName = user.organizationName ?: "Panitia Kegiatan UII"
                )
            } else {
                user.copy(
                    role = UserRole.PESERTA,
                    organizerStatus = OrganizerVerificationStatus.BELUM_MENGAJUKAN
                )
            }
        } ?: return Result.failure(IllegalArgumentException("Gagal memperbarui hak akses."))

        appendAuditLog(
            actionType = AdminAuditActionType.MANAJEMEN_PENGGUNA,
            title = if (grantOrganizer) {
                "Izin Panitia Terverifikasi diberikan kepada ${updated.name}"
            } else {
                "Izin Panitia ${updated.name} dicabut kembali ke Peserta"
            },
            details = "Peran saat ini: ${updated.role.name} • Status: ${updated.organizerStatus.name}",
            targetId = updated.id,
            admin = authorizedAdmin,
            timestamp = formatCurrentTimestamp()
        )
        return Result.success(updated)
    }

    override fun addCategory(
        name: String,
        description: String,
        admin: UserAccount?
    ): Result<EventCategoryConfig> {
        val authorizedAdmin = requireAdmin(admin).getOrElse { return Result.failure(it) }
        val cleanedName = name.trim()
        val cleanedDesc = description.trim()
        if (cleanedName.length < 3) {
            return Result.failure(IllegalArgumentException("Nama kategori minimal 3 karakter."))
        }
        if (cleanedDesc.isBlank()) {
            return Result.failure(IllegalArgumentException("Deskripsi kategori wajib diisi."))
        }
        if (_categories.value.any { it.name.equals(cleanedName, ignoreCase = true) }) {
            return Result.failure(IllegalArgumentException("Kategori \"$cleanedName\" sudah terdaftar."))
        }

        val newCategory = EventCategoryConfig(
            id = DeventraIds.next("cat-"),
            name = cleanedName,
            description = cleanedDesc,
            isActive = true,
            linkedCategory = EventCategory.entries.firstOrNull {
                it.label.equals(cleanedName, ignoreCase = true)
            }
        )
        _categories.update { listOf(newCategory) + it }

        appendAuditLog(
            actionType = AdminAuditActionType.MANAJEMEN_KATEGORI,
            title = "Kategori baru \"$cleanedName\" ditambahkan",
            details = cleanedDesc,
            targetId = newCategory.id,
            admin = authorizedAdmin,
            timestamp = formatCurrentTimestamp()
        )
        return Result.success(newCategory)
    }

    override fun editCategory(
        categoryId: String,
        name: String,
        description: String,
        admin: UserAccount?
    ): Result<EventCategoryConfig> {
        val authorizedAdmin = requireAdmin(admin).getOrElse { return Result.failure(it) }
        val cleanedName = name.trim()
        val cleanedDesc = description.trim()
        if (cleanedName.length < 3 || cleanedDesc.isBlank()) {
            return Result.failure(IllegalArgumentException("Lengkapi nama (min. 3 karakter) dan deskripsi kategori."))
        }
        if (_categories.value.any { it.id != categoryId && it.name.equals(cleanedName, ignoreCase = true) }) {
            return Result.failure(IllegalArgumentException("Nama kategori \"$cleanedName\" sudah digunakan."))
        }

        val existing = _categories.value.firstOrNull { it.id == categoryId }
            ?: return Result.failure(IllegalArgumentException("Kategori tidak ditemukan."))
        val updated = existing.copy(name = cleanedName, description = cleanedDesc)
        _categories.update { list -> list.map { if (it.id == categoryId) updated else it } }

        appendAuditLog(
            actionType = AdminAuditActionType.MANAJEMEN_KATEGORI,
            title = "Kategori \"${existing.name}\" diperbarui menjadi \"$cleanedName\"",
            details = cleanedDesc,
            targetId = updated.id,
            admin = authorizedAdmin,
            timestamp = formatCurrentTimestamp()
        )
        return Result.success(updated)
    }

    override fun setCategoryActive(
        categoryId: String,
        isActive: Boolean,
        admin: UserAccount?
    ): Result<EventCategoryConfig> {
        val authorizedAdmin = requireAdmin(admin).getOrElse { return Result.failure(it) }
        val existing = _categories.value.firstOrNull { it.id == categoryId }
            ?: return Result.failure(IllegalArgumentException("Kategori tidak ditemukan."))
        val updated = existing.copy(isActive = isActive)
        _categories.update { list -> list.map { if (it.id == categoryId) updated else it } }

        appendAuditLog(
            actionType = AdminAuditActionType.MANAJEMEN_KATEGORI,
            title = if (isActive) {
                "Kategori \"${updated.name}\" diaktifkan kembali"
            } else {
                "Kategori \"${updated.name}\" dinonaktifkan"
            },
            details = updated.description,
            targetId = updated.id,
            admin = authorizedAdmin,
            timestamp = formatCurrentTimestamp()
        )
        return Result.success(updated)
    }

    override fun syncSubmittedVerificationApplication(
        user: UserAccount,
        request: OrganizerVerificationRequest
    ) {
        val app = OrganizerVerificationApplication(
            id = DeventraIds.next("ver-"),
            userId = user.id,
            applicantName = user.name,
            applicantNim = user.nim,
            applicantEmail = user.email,
            faculty = request.facultyUnit.ifBlank { user.faculty },
            organizationName = request.organizationName,
            position = request.position,
            documentFileName = request.documentFileName,
            documentSummary = "Dokumen pendukung verifikasi panitia diajukan oleh ${user.name} (${request.position}).",
            notes = request.notes.ifBlank { "Pengajuan verifikasi izin Mode Panitia UII." },
            status = OrganizerVerificationStatus.MENUNGGU,
            submittedAt = request.submittedAt
        )
        _verificationApplications.update { list ->
            val filtered = list.filterNot {
                it.userId == user.id && it.status == OrganizerVerificationStatus.MENUNGGU
            }
            listOf(app) + filtered
        }

        LocalSessionRepository.allUsers.value
            .filter { it.role == UserRole.ADMIN }
            .forEach { admin ->
                LocalSessionRepository.addNotification(
                    NotificationItem(
                        id = DeventraIds.next("notif-adm-"),
                        recipientId = admin.id,
                        audienceRole = UserRole.ADMIN,
                        title = "Pengajuan Verifikasi Panitia Baru",
                        message = "${app.applicantName} mengajukan verifikasi panitia untuk ${app.organizationName}.",
                        timeAgo = DeventraDates.nowShortDateTime(),
                        category = "Verifikasi Panitia",
                        isRead = false
                    )
                )
            }
    }

    internal fun replaceVerificationApplications(applications: List<OrganizerVerificationApplication>) {
        _verificationApplications.value = applications
    }

    internal fun replaceCategories(categories: List<EventCategoryConfig>) {
        _categories.value = categories
    }

    internal fun replaceAuditLogs(logs: List<AdminAuditLog>) {
        _auditLogs.value = logs
    }

    override fun resetToSeed() {
        _verificationApplications.value = initialApplications
        _categories.value = initialCategories
        _auditLogs.value = initialAuditLogs
    }

    private fun requireAdmin(admin: UserAccount?): Result<UserAccount> {
        if (admin == null || !RoleAccessManager.canAccessAdmin(admin)) {
            return Result.failure(
                SecurityException("Akses ditolak: tindakan ini hanya diizinkan bagi akun Administrator Deventra.")
            )
        }
        return Result.success(admin)
    }

    /** Dicatat otomatis oleh sistem (bukan tindakan Admin) agar Admin tahu peran pengguna berubah. */
    internal fun recordOrganizerTermEnded(user: UserAccount, lastEvent: EventItem) {
        val log = AdminAuditLog(
            id = DeventraIds.next("aud-"),
            actionType = AdminAuditActionType.MANAJEMEN_PENGGUNA,
            title = "Masa kepanitiaan ${user.name} berakhir, kembali menjadi Peserta",
            details = "Acara terakhir \"${lastEvent.title}\" ditandai selesai oleh panitia; tidak ada acara aktif lain.",
            targetId = user.id,
            adminId = "system",
            adminName = "Sistem Deventra",
            adminEmail = "-",
            timestamp = formatCurrentTimestamp()
        )
        _auditLogs.update { list -> listOf(log) + list }
    }

    /** Dicatat ketika Admin mengelola instansi resmi, surat kuasa, atau masa jabatan admin instansi. */
    internal fun recordOrganizationAuditLog(
        title: String,
        details: String,
        targetId: String,
        admin: UserAccount,
        timestamp: String = formatCurrentTimestamp()
    ) {
        appendAuditLog(
            actionType = AdminAuditActionType.KELOLA_INSTANSI,
            title = title,
            details = details,
            targetId = targetId,
            admin = admin,
            timestamp = timestamp
        )
    }

    private fun appendAuditLog(
        actionType: AdminAuditActionType,
        title: String,
        details: String,
        targetId: String,
        admin: UserAccount,
        timestamp: String
    ) {
        val log = AdminAuditLog(
            id = DeventraIds.next("aud-"),
            actionType = actionType,
            title = title,
            details = details,
            targetId = targetId,
            adminId = admin.id,
            adminName = admin.name,
            adminEmail = admin.email,
            timestamp = timestamp
        )
        _auditLogs.update { list -> listOf(log) + list }
    }

    private fun formatCurrentTimestamp(): String = DeventraDates.nowShortDateTime()
}
