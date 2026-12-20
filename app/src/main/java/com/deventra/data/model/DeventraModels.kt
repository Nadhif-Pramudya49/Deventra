package com.deventra.data.model

import androidx.annotation.DrawableRes
import com.deventra.core.time.DeventraDates
import kotlinx.serialization.Serializable

enum class UserRole {
    PESERTA,
    PANITIA,
    ADMIN
}

enum class OrganizerVerificationStatus {
    BELUM_MENGAJUKAN,
    MENUNGGU,
    TERVERIFIKASI,
    DITOLAK
}

enum class UserAccountStatus(val label: String) {
    AKTIF("Aktif"),
    NONAKTIF("Nonaktif")
}

@Serializable
data class UserAccount(
    val id: String,
    val name: String,
    val nim: String,
    val email: String,
    val faculty: String,
    val role: UserRole,
    val organizerStatus: OrganizerVerificationStatus,
    val organizationName: String? = null,
    // Kosong sampai diisi pemilik akun: tidak ada nilai contoh yang tiba-tiba muncul di profil.
    val phoneNumber: String = "",
    val bio: String = "",
    val studyProgram: String = "",
    val avatarUrl: String? = null,
    @Serializable(with = AvatarImageSerializer::class)
    @param:DrawableRes val localAvatarRes: Int = 0,
    val accountStatus: UserAccountStatus = UserAccountStatus.AKTIF
)

enum class EventCategory(val label: String) {
    SEMUA("Semua"),
    SEMINAR("Seminar"),
    WORKSHOP("Workshop"),
    KOMPETISI("Kompetisi"),
    SENI_BUDAYA("Seni & Budaya"),
    TALKSHOW("Talkshow"),
    FESTIVAL("Festival")
}

enum class EventDateFilter(val label: String) {
    SEMUA("Semua Tanggal"),
    HARI_INI("Hari Ini"),
    MINGGU_INI("Minggu Ini"),
    BULAN_INI("Bulan Ini")
}

enum class EventBenefit(val label: String) {
    SKP_SERTIFIKAT("SKP & Sertifikat"),
    KONSUMSI("Makanan / Snack"),
    HADIAH("Hadiah / Doorprize"),
    MERCHANDISE("Merchandise"),
    RELASI_MENTORING("Mentoring & Relasi"),
    MATERI_MODUL("Materi & Modul")
}

enum class EventPublishStatus(val label: String) {
    DRAF("Draf"),
    MENUNGGU_TINJAUAN("Menunggu Tinjauan"),
    DIPUBLIKASIKAN("Dipublikasikan"),
    DITOLAK("Ditolak"),
    SELESAI("Selesai")
}

@Serializable
data class EventItem(
    val id: String,
    val title: String,
    val category: EventCategory,
    val dateTime: String,
    val location: String,
    val organizer: String,
    val statusLabel: String,
    val isFeatured: Boolean,
    val posterUrl: String?,
    @Serializable(with = EventImageSerializer::class)
    @param:DrawableRes val localImageRes: Int,
    val description: String = "",
    val registrationDeadline: String = "",
    val totalQuota: Int = 200,
    val registeredCount: Int = 120,
    val priceLabel: String = "Gratis",
    val dateBucket: EventDateFilter = EventDateFilter.BULAN_INI,
    val locationArea: String = "Kampus Terpadu UII",
    val isCompleted: Boolean = false,
    val isOrganizerVerified: Boolean = true,
    val skpPoints: String = "2 SKP",
    val organizerId: String,
    val publishStatus: EventPublishStatus = if (isCompleted) {
        EventPublishStatus.SELESAI
    } else {
        EventPublishStatus.DIPUBLIKASIKAN
    },
    val additionalNotes: String = "",
    val moderationNotes: String = "",
    val submittedAt: String = DeventraDates.nowShortDateTime(),
    val moderatedBy: String? = null,
    val moderatedAt: String? = null,
    val registrationDeadlineEpochMillis: Long? = null,
    val organizationId: String = "",
    val benefits: List<EventBenefit> = emptyList()
) {
    val remainingQuota: Int
        get() = (totalQuota - registeredCount).coerceAtLeast(0)

    val isQuotaFull: Boolean
        get() = remainingQuota <= 0
}

enum class TicketStatus(val label: String) {
    AKTIF("Aktif"),
    SUDAH_CHECK_IN("Sudah Check-in"),
    DIBATALKAN("Dibatalkan")
}

@Serializable
data class DigitalTicket(
    val id: String,
    val ticketCode: String,
    val eventId: String,
    val eventTitle: String,
    val eventCategory: EventCategory,
    val eventDateTime: String,
    val eventLocation: String,
    val organizer: String,
    val participantId: String,
    val participantName: String,
    val participantNim: String,
    val participantEmail: String,
    val status: TicketStatus,
    val qrPayload: String,
    val registeredAt: String,
    val isEventCompleted: Boolean = false,
    val participantFaculty: String = "Fakultas Teknologi Industri",
    val checkedInAt: String? = null
)

enum class AttendanceStatus(val label: String) {
    HADIR("Hadir"),
    TIDAK_HADIR("Tidak Hadir")
}

enum class ActivityHistoryType(val label: String) {
    PENDAFTARAN("Terdaftar"),
    PEMBATALAN("Dibatalkan"),
    CHECK_IN("Hadir"),
    SERTIFIKAT("Sertifikat Terbit")
}

/**
 * Satu aktivitas nyata milik satu akun. [participantId] adalah ID akun internal, bukan NIM.
 * [attendanceStatus] hanya terisi bila hasil kehadiran sudah diketahui.
 */
@Serializable
data class ActivityHistoryItem(
    val id: String,
    val participantId: String,
    val type: ActivityHistoryType,
    val eventId: String,
    val eventTitle: String,
    val eventDate: String,
    val monthGroup: String,
    val location: String,
    val organizer: String,
    val attendanceStatus: AttendanceStatus? = null,
    val ticketId: String? = null,
    val certificateId: String? = null,
    val recordedAt: String = ""
)

/**
 * [participantId] (ID akun internal) adalah satu-satunya penentu kepemilikan sertifikat.
 * [recipientNim] hanya data cetak pada dokumen karena NIM tidak dijamin unik antarakun.
 */
@Serializable
data class CertificateItem(
    val id: String,
    val participantId: String,
    val ticketId: String?,
    val certificateNumber: String,
    val eventId: String,
    val eventTitle: String,
    val recipientName: String,
    val recipientNim: String,
    val organizer: String,
    val facultySkpLabel: String,
    val issueDate: String,
    val pdfFileName: String,
    val isDownloaded: Boolean = false,
    val savedUri: String? = null,
    val savedDisplayPath: String? = null
)

fun List<CertificateItem>.ownedBy(participantId: String?): List<CertificateItem> =
    if (participantId.isNullOrBlank()) emptyList() else filter { it.participantId == participantId }

/**
 * [recipientId] (ID akun internal) menentukan penerima. [audienceRole] hanya konteks peran
 * dan tidak boleh dipakai sebagai identitas penerima.
 */
@Serializable
data class NotificationItem(
    val id: String,
    val recipientId: String,
    val title: String,
    val message: String,
    val timeAgo: String,
    val category: String,
    val isRead: Boolean = false,
    val audienceRole: UserRole? = null
)

/**
 * Kategori notifikasi yang dapat diatur penerima lewat Pengaturan Notifikasi. Kategori lain
 * (moderasi, verifikasi panitia, penarikan acara, bantuan) selalu dikirim karena bersifat wajib.
 */
object NotificationCategories {
    const val PENDAFTARAN = "Pendaftaran"
    const val SERTIFIKAT = "Sertifikat"
    const val ACARA_BARU = "Acara Baru"
    const val BANTUAN = "Bantuan"
}

/** `true` bila preferensi penerima mengizinkan notifikasi berkategori [category]. */
fun NotificationPreferences.allows(category: String): Boolean = when (category) {
    NotificationCategories.PENDAFTARAN -> registrationStatus
    NotificationCategories.SERTIFIKAT -> certificateIssued
    NotificationCategories.ACARA_BARU -> newEvents
    else -> true
}

fun List<NotificationItem>.forRecipient(userId: String?): List<NotificationItem> =
    if (userId.isNullOrBlank()) emptyList() else filter { it.recipientId == userId }

fun List<NotificationItem>.unreadCountFor(userId: String?): Int =
    forRecipient(userId).count { !it.isRead }

/**
 * Preferensi notifikasi per akun, diterapkan oleh [NotificationPreferences.allows].
 * [scheduleReminders] dan [campusAnnouncements] tidak lagi ditampilkan (belum ada fitur pengingat
 * maupun pengumuman); kolomnya dipertahankan agar data sinkronisasi lama tetap terbaca.
 */
@Serializable
data class NotificationPreferences(
    val newEvents: Boolean = true,
    val scheduleReminders: Boolean = true,
    val registrationStatus: Boolean = true,
    val certificateIssued: Boolean = true,
    val campusAnnouncements: Boolean = false
)

/**
 * Preferensi privasi per akun. [showInAttendeeList] menyamarkan identitas di daftar peserta panitia;
 * [personalizedRecommendations] mengatur bagian "Rekomendasi Untukmu" di Beranda.
 * [shareHistoryWithOrganizers] tidak lagi ditampilkan (panitia memang tidak punya akses riwayat);
 * kolomnya dipertahankan agar data sinkronisasi lama tetap terbaca.
 */
@Serializable
data class PrivacyPreferences(
    val showInAttendeeList: Boolean = true,
    val shareHistoryWithOrganizers: Boolean = false,
    val personalizedRecommendations: Boolean = true
)

@Serializable
data class OrganizerVerificationRequest(
    val organizationName: String,
    val position: String,
    val facultyUnit: String,
    val documentFileName: String,
    val notes: String,
    val submittedAt: String
)

data class FaqItem(
    val id: String,
    val question: String,
    val answer: String
)

@Serializable
data class AttendanceRecord(
    val id: String,
    val ticketId: String,
    val ticketCode: String,
    val eventId: String,
    val eventTitle: String,
    val participantId: String,
    val participantName: String,
    val participantNim: String,
    val participantFaculty: String,
    val checkInTime: String,
    val scannedByOrganizerId: String
)

enum class CheckInResultType {
    BERHASIL,
    TIDAK_VALID,
    ACARA_TIDAK_COCOK,
    TIKET_DIBATALKAN,
    SUDAH_CHECK_IN
}

data class CheckInValidationResult(
    val type: CheckInResultType,
    val title: String,
    val message: String,
    val ticket: DigitalTicket? = null,
    val checkInTime: String? = null,
    val scannedInput: String = "",
    val scannedByOrganizerId: String = ""
)

@Serializable
data class OrganizerActivityItem(
    val id: String,
    val organizerId: String,
    val title: String,
    val timeAgo: String,
    val isCertificateEvent: Boolean = false
)

data class FacultyAttendanceBreakdown(
    val label: String,
    val checkedInCount: Int
)

data class EventAttendanceSummary(
    val event: EventItem,
    val totalRegistered: Int,
    val totalCheckedIn: Int,
    val totalNotCheckedIn: Int,
    val attendancePercentage: Float,
    val facultyBreakdown: List<FacultyAttendanceBreakdown>,
    val attendees: List<DigitalTicket>
)

data class OrganizerEventFormInput(
    val eventId: String? = null,
    val title: String,
    val category: EventCategory,
    val description: String,
    val dateText: String,
    val startTime: String,
    val endTime: String,
    val location: String,
    val totalQuota: Int,
    val registrationDeadline: String,
    val additionalNotes: String,
    @param:DrawableRes val localImageRes: Int,
    val publishDirectly: Boolean,
    val registrationDeadlineEpochMillis: Long? = null,
    val benefits: List<EventBenefit> = emptyList()
)

@Serializable
data class OrganizerVerificationApplication(
    val id: String,
    val userId: String,
    val applicantName: String,
    val applicantNim: String,
    val applicantEmail: String,
    val faculty: String,
    val organizationName: String,
    val position: String,
    val documentFileName: String,
    val documentSummary: String,
    val notes: String,
    val status: OrganizerVerificationStatus,
    val submittedAt: String,
    val reviewedAt: String? = null,
    val reviewedBy: String? = null,
    val rejectionReason: String? = null
)

@Serializable
data class EventCategoryConfig(
    val id: String,
    val name: String,
    val description: String,
    val isActive: Boolean,
    val linkedCategory: EventCategory? = null
)

enum class AdminAuditActionType(val label: String) {
    VERIFIKASI_PANITIA("Verifikasi Panitia"),
    MODERASI_ACARA("Moderasi Acara"),
    MANAJEMEN_PENGGUNA("Pengguna"),
    MANAJEMEN_KATEGORI("Kategori"),
    KELOLA_INSTANSI("Instansi Official")
}

@Serializable
data class AdminAuditLog(
    val id: String,
    val actionType: AdminAuditActionType,
    val title: String,
    val details: String,
    val targetId: String,
    val adminId: String,
    val adminName: String,
    val adminEmail: String,
    val timestamp: String
)
