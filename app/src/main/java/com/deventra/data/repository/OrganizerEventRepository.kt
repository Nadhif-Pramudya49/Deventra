package com.deventra.data.repository

import com.deventra.core.auth.RoleAccessManager
import com.deventra.core.time.DeventraDates
import com.deventra.core.time.EventDeadlineValidator
import com.deventra.data.model.AttendanceRecord
import com.deventra.data.model.CertificateItem
import com.deventra.data.model.CheckInResultType
import com.deventra.data.model.CheckInValidationResult
import com.deventra.data.model.DemoEventRepository
import com.deventra.data.model.DemoTicketCodes
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.EventAttendanceSummary
import com.deventra.data.model.EventDateFilter
import com.deventra.data.model.EventItem
import com.deventra.data.model.EventPublishStatus
import com.deventra.data.model.FacultyAttendanceBreakdown
import com.deventra.data.model.NotificationItem
import com.deventra.data.model.OrganizerActivityItem
import com.deventra.data.model.OrganizerEventFormInput
import com.deventra.data.model.OrganizerVerificationStatus
import com.deventra.data.model.TicketStatus
import com.deventra.data.model.UserAccount
import com.deventra.data.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Abstraksi repository manajemen acara & presensi Panitia agar siap disambungkan ke backend.
 */
interface OrganizerEventRepository {
    val managedEvents: StateFlow<List<EventItem>>
    val attendanceRecords: StateFlow<List<AttendanceRecord>>
    val recentActivities: StateFlow<List<OrganizerActivityItem>>
    val lastCheckInResult: StateFlow<CheckInValidationResult?>

    fun canManageEvent(eventId: String, organizer: UserAccount?): Boolean
    fun getEventsForOrganizer(organizerId: String): List<EventItem>
    fun getEventById(eventId: String): EventItem?
    fun createEvent(organizer: UserAccount, form: OrganizerEventFormInput): Result<EventItem>
    fun updateEvent(organizer: UserAccount, eventId: String, form: OrganizerEventFormInput): Result<EventItem>
    fun getAttendeesForEvent(eventId: String): List<DigitalTicket>
    fun validateAndCheckIn(
        eventId: String,
        rawQrOrCode: String,
        organizer: UserAccount
    ): CheckInValidationResult

    fun getAttendanceSummary(eventId: String): EventAttendanceSummary?
    fun getIssuedCertificatesForEvent(eventId: String): List<CertificateItem>
    fun issueCertificateForTicket(
        eventId: String,
        ticketId: String,
        requireCheckIn: Boolean,
        organizer: UserAccount
    ): Result<CertificateItem>

    fun issueAllEligibleCertificates(
        eventId: String,
        requireCheckIn: Boolean,
        organizer: UserAccount
    ): Result<List<CertificateItem>>

    /**
     * Tandai acara yang sudah dipublikasikan sebagai Selesai, mulai hari acara. Bila itu acara aktif
     * terakhir panitia, masa kepanitiaannya berakhir dan akunnya kembali menjadi Peserta.
     */
    fun markEventCompleted(
        organizer: UserAccount?,
        eventId: String,
        nowMillis: Long = System.currentTimeMillis()
    ): Result<EventCompletionOutcome>

    /** True bila menandai [eventId] selesai akan mengakhiri masa kepanitiaan (untuk dialog konfirmasi). */
    fun endsOrganizerTerm(organizer: UserAccount?, eventId: String): Boolean

    fun resetToSeed()
}

data class EventCompletionOutcome(val event: EventItem, val organizerTermEnded: Boolean)

/**
 * Implementasi lokal terintegrasi dengan [ParticipantEventRepository] untuk alur Panitia UII.
 */
object LocalOrganizerEventRepository : OrganizerEventRepository {


    private val initialActivities = listOf(
        OrganizerActivityItem(
            id = "org-act-1",
            organizerId = "usr-panitia-01",
            title = "Peserta baru mendaftar pada Seminar Nasional Teknologi dan Inovasi",
            timeAgo = "15 menit yang lalu",
            isCertificateEvent = false
        ),
        OrganizerActivityItem(
            id = "org-act-2",
            organizerId = "usr-panitia-01",
            title = "Sertifikat Seminar Nasional Inovasi AI siap dikelola & diterbitkan",
            timeAgo = "2 jam yang lalu",
            isCertificateEvent = true
        )
    )

    private val initialAttendanceRecords = listOf(
        AttendanceRecord(
            id = "att-seed-101",
            ticketId = "tkt-org-101",
            ticketCode = DemoTicketCodes.code(88422),
            eventId = "evt-featured-01",
            eventTitle = "Seminar Nasional Teknologi dan Inovasi",
            participantId = "usr-mhs-02",
            participantName = "Siti Nurhaliza",
            participantNim = "21523042",
            participantFaculty = "Fakultas Teknologi Industri",
            checkInTime = "08:15 WIB",
            scannedByOrganizerId = "usr-panitia-01"
        ),
        AttendanceRecord(
            id = "att-seed-103",
            ticketId = "tkt-org-103",
            ticketCode = DemoTicketCodes.code(88424),
            eventId = "evt-featured-01",
            eventTitle = "Seminar Nasional Teknologi dan Inovasi",
            participantId = "usr-mhs-04",
            participantName = "Aulia Rahmawati",
            participantNim = "21523089",
            participantFaculty = "Fakultas Teknologi Industri",
            checkInTime = "08:20 WIB",
            scannedByOrganizerId = "usr-panitia-01"
        )
    )

    private val _managedEvents = MutableStateFlow(DemoEventRepository.allOrganizerSeedEvents)
    override val managedEvents: StateFlow<List<EventItem>> = _managedEvents.asStateFlow()

    private val _attendanceRecords = MutableStateFlow(initialAttendanceRecords)
    override val attendanceRecords: StateFlow<List<AttendanceRecord>> = _attendanceRecords.asStateFlow()

    private val _recentActivities = MutableStateFlow(initialActivities)
    override val recentActivities: StateFlow<List<OrganizerActivityItem>> = _recentActivities.asStateFlow()

    private val _lastCheckInResult = MutableStateFlow<CheckInValidationResult?>(null)
    override val lastCheckInResult: StateFlow<CheckInValidationResult?> = _lastCheckInResult.asStateFlow()

    override fun canManageEvent(eventId: String, organizer: UserAccount?): Boolean {
        if (!RoleAccessManager.canSwitchToOrganizerMode(organizer)) return false
        val target = getEventById(eventId) ?: return false
        val uid = organizer?.id ?: return false
        if (target.organizerId == uid) return true
        return target.organizationId.isNotBlank() &&
            LocalOrganizationRepository.isActiveAdminOfOrganization(target.organizationId, uid)
    }

    override fun getEventsForOrganizer(organizerId: String): List<EventItem> {
        val catalogById = ParticipantEventRepository.events.value.associateBy { it.id }
        val synced = _managedEvents.value.map { base ->
            if (base.publishStatus == EventPublishStatus.DIPUBLIKASIKAN) {
                val live = catalogById[base.id]
                if (live != null) {
                    base.copy(
                        registeredCount = live.registeredCount,
                        statusLabel = live.statusLabel
                    )
                } else {
                    base
                }
            } else {
                base
            }
        }
        val activeOrgIds = LocalOrganizationRepository.getActiveOrganizationsForUser(organizerId)
            .map { it.id }
            .toSet()
        return synced.filter { event ->
            event.organizerId == organizerId ||
                (event.organizationId.isNotBlank() && event.organizationId in activeOrgIds)
        }
    }

    override fun getEventById(eventId: String): EventItem? {
        val managed = _managedEvents.value.firstOrNull { it.id == eventId }
        if (managed != null) {
            return if (managed.publishStatus == EventPublishStatus.DIPUBLIKASIKAN) {
                val live = ParticipantEventRepository.events.value.firstOrNull { it.id == eventId }
                if (live != null) {
                    managed.copy(
                        registeredCount = live.registeredCount,
                        statusLabel = live.statusLabel
                    )
                } else {
                    managed
                }
            } else {
                managed
            }
        }
        return ParticipantEventRepository.events.value.firstOrNull { it.id == eventId }
    }

    override fun createEvent(
        organizer: UserAccount,
        form: OrganizerEventFormInput
    ): Result<EventItem> {
        if (!RoleAccessManager.canSwitchToOrganizerMode(organizer)) {
            return Result.failure(IllegalStateException("Akun belum memiliki izin Panitia terverifikasi."))
        }
        if (form.title.isBlank() || form.location.isBlank() || form.totalQuota <= 0) {
            return Result.failure(IllegalArgumentException("Lengkapi nama acara, lokasi, dan kuota yang valid."))
        }

        val publishStatus = if (form.publishDirectly) {
            EventPublishStatus.MENUNGGU_TINJAUAN
        } else {
            EventPublishStatus.DRAF
        }
        val statusLabel = if (publishStatus == EventPublishStatus.MENUNGGU_TINJAUAN) {
            "Menunggu Tinjauan"
        } else {
            "Draf"
        }

        val schedule = "${form.dateText.trim()} • ${form.startTime.trim()} - ${form.endTime.trim()}"
        val newEvent = EventItem(
            id = DeventraIds.next("evt-org-"),
            title = form.title.trim(),
            category = form.category,
            dateTime = schedule,
            location = form.location.trim(),
            organizer = organizer.organizationName?.ifBlank { organizer.name } ?: organizer.name,
            statusLabel = statusLabel,
            isFeatured = false,
            posterUrl = null,
            localImageRes = form.localImageRes,
            description = form.description.trim(),
            registrationDeadline = "${form.registrationDeadline.trim()} • 23:59 WIB",
            totalQuota = form.totalQuota,
            registeredCount = 0,
            locationArea = form.location.trim(),
            isCompleted = false,
            organizerId = organizer.id,
            publishStatus = publishStatus,
            additionalNotes = form.additionalNotes.trim(),
            registrationDeadlineEpochMillis = form.registrationDeadlineEpochMillis,
            skpPoints = if (com.deventra.data.model.EventBenefit.SKP_SERTIFIKAT in form.benefits) "2 SKP" else "Non-SKP",
            benefits = form.benefits,
            organizationId = LocalOrganizationRepository
                .getActiveOrganizationsForUser(organizer.id)
                .firstOrNull()
                ?.id
                .orEmpty()
        )

        _managedEvents.update { current -> listOf(newEvent) + current }
        if (publishStatus == EventPublishStatus.MENUNGGU_TINJAUAN) {
            notifyAdminsOfEventSubmission(newEvent)
        }
        appendActivity(
            organizer.id,
            if (publishStatus == EventPublishStatus.MENUNGGU_TINJAUAN) {
                "Pengajuan acara \"${newEvent.title}\" dikirim untuk tinjauan Admin"
            } else {
                "Draf acara \"${newEvent.title}\" disimpan"
            }
        )
        return Result.success(newEvent)
    }

    override fun updateEvent(
        organizer: UserAccount,
        eventId: String,
        form: OrganizerEventFormInput
    ): Result<EventItem> {
        if (!canManageEvent(eventId, organizer)) {
            return Result.failure(IllegalStateException("Anda tidak berwenang mengelola acara ini."))
        }
        val existing = getEventById(eventId)
            ?: return Result.failure(IllegalArgumentException("Acara tidak ditemukan."))
        if (form.title.isBlank() || form.location.isBlank() || form.totalQuota < existing.registeredCount) {
            return Result.failure(
                IllegalArgumentException("Kuota tidak boleh kurang dari jumlah peserta terdaftar (${existing.registeredCount}).")
            )
        }

        val nextStatus = when {
            existing.isCompleted -> EventPublishStatus.SELESAI
            !form.publishDirectly -> EventPublishStatus.DRAF
            existing.publishStatus == EventPublishStatus.DIPUBLIKASIKAN -> EventPublishStatus.DIPUBLIKASIKAN
            else -> EventPublishStatus.MENUNGGU_TINJAUAN
        }
        val nextLabel = when (nextStatus) {
            EventPublishStatus.SELESAI -> "Selesai"
            EventPublishStatus.DRAF -> "Draf"
            EventPublishStatus.MENUNGGU_TINJAUAN -> "Menunggu Tinjauan"
            EventPublishStatus.DITOLAK -> "Ditolak"
            EventPublishStatus.DIPUBLIKASIKAN -> if (existing.registeredCount >= form.totalQuota) {
                "Kuota Penuh"
            } else {
                existing.statusLabel.takeIf { it == "Unggulan" } ?: "Tersedia"
            }
        }

        val updated = existing.copy(
            title = form.title.trim(),
            category = form.category,
            description = form.description.trim(),
            dateTime = "${form.dateText.trim()} • ${form.startTime.trim()} - ${form.endTime.trim()}",
            // Penanda "hari ini" data demo tidak berlaku lagi begitu tanggalnya diganti.
            dateBucket = if (form.dateText.trim() == existing.dateTime.substringBefore("•").trim()) {
                existing.dateBucket
            } else {
                EventDateFilter.BULAN_INI
            },
            location = form.location.trim(),
            locationArea = form.location.trim(),
            totalQuota = form.totalQuota,
            registrationDeadline = "${form.registrationDeadline.trim()} • 23:59 WIB",
            additionalNotes = form.additionalNotes.trim(),
            localImageRes = form.localImageRes,
            publishStatus = nextStatus,
            statusLabel = nextLabel,
            registrationDeadlineEpochMillis = form.registrationDeadlineEpochMillis,
            skpPoints = if (com.deventra.data.model.EventBenefit.SKP_SERTIFIKAT in form.benefits) {
                existing.skpPoints.takeIf { it != "Non-SKP" } ?: "2 SKP"
            } else {
                "Non-SKP"
            },
            benefits = form.benefits
        )

        _managedEvents.update { list -> list.map { if (it.id == eventId) updated else it } }
        if (nextStatus == EventPublishStatus.DIPUBLIKASIKAN) {
            ParticipantEventRepository.syncEventToParticipantCatalog(updated)
        } else {
            ParticipantEventRepository.removeEventFromParticipantCatalog(eventId)
        }
        if (nextStatus == EventPublishStatus.MENUNGGU_TINJAUAN &&
            existing.publishStatus != EventPublishStatus.MENUNGGU_TINJAUAN
        ) {
            notifyAdminsOfEventSubmission(updated)
        }
        appendActivity(
            organizer.id,
            if (nextStatus == EventPublishStatus.MENUNGGU_TINJAUAN) {
                "Acara \"${updated.title}\" diajukan kembali untuk tinjauan Admin"
            } else {
                "Detail acara \"${updated.title}\" diperbarui"
            }
        )
        return Result.success(updated)
    }

    fun applyAdminModerationValidated(
        eventId: String,
        approve: Boolean,
        reason: String?,
        adminName: String,
        moderatedAt: String
    ): Result<EventItem> {
        val existing = getEventById(eventId)
            ?: return Result.failure(IllegalArgumentException("Acara tidak ditemukan."))

        if (approve) {
            when (existing.publishStatus) {
                EventPublishStatus.DRAF -> return Result.failure(
                    IllegalStateException("Acara berstatus Draf belum diajukan panitia dan tidak dapat disetujui.")
                )
                EventPublishStatus.SELESAI -> return Result.failure(
                    IllegalStateException("Acara yang sudah selesai tidak dapat dimoderasi.")
                )
                EventPublishStatus.DIPUBLIKASIKAN -> return Result.failure(
                    IllegalStateException("Acara ini sudah berstatus Dipublikasikan.")
                )
                EventPublishStatus.MENUNGGU_TINJAUAN,
                EventPublishStatus.DITOLAK -> Unit
            }
        } else {
            when (existing.publishStatus) {
                EventPublishStatus.DRAF -> return Result.failure(
                    IllegalStateException("Acara berstatus Draf belum diajukan untuk moderasi.")
                )
                EventPublishStatus.SELESAI -> return Result.failure(
                    IllegalStateException("Acara yang sudah selesai tidak dapat ditolak.")
                )
                EventPublishStatus.DITOLAK -> return Result.failure(
                    IllegalStateException("Acara ini sudah berstatus Ditolak.")
                )
                EventPublishStatus.MENUNGGU_TINJAUAN,
                EventPublishStatus.DIPUBLIKASIKAN -> Unit
            }
        }

        val wasPublished = existing.publishStatus == EventPublishStatus.DIPUBLIKASIKAN
        val cleanedReason = reason.orEmpty().trim()
        val updated = if (approve) {
            existing.copy(
                publishStatus = EventPublishStatus.DIPUBLIKASIKAN,
                statusLabel = if (existing.isQuotaFull) "Kuota Penuh" else "Tersedia",
                moderationNotes = cleanedReason,
                moderatedBy = adminName,
                moderatedAt = moderatedAt
            )
        } else {
            existing.copy(
                publishStatus = EventPublishStatus.DITOLAK,
                statusLabel = "Ditolak",
                moderationNotes = cleanedReason,
                moderatedBy = adminName,
                moderatedAt = moderatedAt
            )
        }

        _managedEvents.update { list ->
            val exists = list.any { it.id == eventId }
            if (exists) {
                list.map { if (it.id == eventId) updated else it }
            } else {
                listOf(updated) + list
            }
        }

        if (approve) {
            ParticipantEventRepository.syncEventToParticipantCatalog(updated)
            appendActivity(updated.organizerId, "Acara \"${updated.title}\" disetujui dan dipublikasikan oleh Admin")
        } else {
            ParticipantEventRepository.removeEventFromParticipantCatalog(eventId)
            appendActivity(updated.organizerId, "Pengajuan acara \"${updated.title}\" ditolak Admin: ${updated.moderationNotes}")
            if (wasPublished) {
                notifyAffectedParticipantsOfTakedown(updated, cleanedReason)
            }
        }
        return Result.success(updated)
    }

    fun applyAdminModeration(
        eventId: String,
        approve: Boolean,
        reason: String?,
        adminName: String,
        moderatedAt: String
    ): EventItem? {
        return applyAdminModerationValidated(
            eventId = eventId,
            approve = approve,
            reason = reason,
            adminName = adminName,
            moderatedAt = moderatedAt
        ).getOrNull()
    }

    private fun notifyAdminsOfEventSubmission(event: EventItem) {
        val admins = LocalSessionRepository.allUsers.value.filter { it.role == UserRole.ADMIN }
        admins.forEach { admin ->
            LocalSessionRepository.addNotification(
                NotificationItem(
                    id = DeventraIds.next("notif-org-sub-"),
                    recipientId = admin.id,
                    audienceRole = UserRole.ADMIN,
                    title = "Pengajuan Acara Menunggu Tinjauan",
                    message = "${event.organizer} mengajukan acara \"${event.title}\" untuk moderasi publikasi.",
                    timeAgo = DeventraDates.nowShortDateTime(),
                    category = "Moderasi Acara",
                    isRead = false
                )
            )
        }
    }

    private fun notifyAffectedParticipantsOfTakedown(event: EventItem, reason: String) {
        val affectedParticipantIds = ParticipantEventRepository.getTicketsForEvent(event.id)
            .filter { it.status != TicketStatus.DIBATALKAN }
            .map { it.participantId }
            .distinct()
        affectedParticipantIds.forEach { participantId ->
            LocalSessionRepository.addNotification(
                NotificationItem(
                    id = DeventraIds.next("notif-takedown-"),
                    recipientId = participantId,
                    audienceRole = UserRole.PESERTA,
                    title = "Pemberitahuan Penarikan Acara",
                    message = "Acara \"${event.title}\" ditarik dari publikasi oleh Administrator: $reason",
                    timeAgo = DeventraDates.nowShortDateTime(),
                    category = "Moderasi Acara",
                    isRead = false
                )
            )
        }
    }

    override fun getAttendeesForEvent(eventId: String): List<DigitalTicket> {
        return ParticipantEventRepository.getTicketsForEvent(eventId)
            .filter { it.status != TicketStatus.DIBATALKAN }
    }

    override fun validateAndCheckIn(
        eventId: String,
        rawQrOrCode: String,
        organizer: UserAccount
    ): CheckInValidationResult {
        val cleaned = rawQrOrCode.trim()
        if (!canManageEvent(eventId, organizer)) {
            return CheckInValidationResult(
                type = CheckInResultType.TIDAK_VALID,
                title = "Akses Ditolak",
                message = "Anda tidak memiliki izin mengelola presensi untuk acara ini.",
                scannedInput = cleaned,
                scannedByOrganizerId = organizer.id
            ).also { _lastCheckInResult.value = it }
        }

        val event = getEventById(eventId)
        val ticket = ParticipantEventRepository.findTicketByQrOrCode(cleaned)

        val result = when {
            ticket == null -> {
                CheckInValidationResult(
                    type = CheckInResultType.TIDAK_VALID,
                    title = "Tiket Tidak Valid",
                    message = "Kode QR atau ID tiket tidak dikenali oleh sistem Deventra.",
                    scannedInput = cleaned
                )
            }

            ticket.eventId != eventId -> {
                CheckInValidationResult(
                    type = CheckInResultType.ACARA_TIDAK_COCOK,
                    title = "Tiket Tidak Terdaftar di Acara Ini",
                    message = "Tiket #${ticket.ticketCode} terdaftar untuk \"${ticket.eventTitle}\", bukan untuk \"${event?.title.orEmpty()}\".",
                    ticket = ticket,
                    scannedInput = cleaned
                )
            }

            event?.isCompleted == true -> {
                CheckInValidationResult(
                    type = CheckInResultType.TIDAK_VALID,
                    title = "Presensi Sudah Ditutup",
                    message = "Acara \"${event.title}\" sudah ditandai selesai, sehingga presensi tidak lagi diterima.",
                    ticket = ticket,
                    scannedInput = cleaned
                )
            }

            event != null && EventDeadlineValidator.eventDayStartMillis(event.dateTime)?.let {
                System.currentTimeMillis() < it
            } == true -> {
                CheckInValidationResult(
                    type = CheckInResultType.TIDAK_VALID,
                    title = "Presensi Belum Dibuka",
                    message = "Presensi acara \"${event.title}\" baru dibuka pada ${event.dateTime.substringBefore("•").trim()}.",
                    ticket = ticket,
                    scannedInput = cleaned
                )
            }

            ticket.status == TicketStatus.DIBATALKAN -> {
                CheckInValidationResult(
                    type = CheckInResultType.TIKET_DIBATALKAN,
                    title = "Tiket Dibatalkan",
                    message = "Tiket #${ticket.ticketCode} atas nama ${ticket.participantName} sudah dibatalkan.",
                    ticket = ticket,
                    scannedInput = cleaned
                )
            }

            ticket.status == TicketStatus.SUDAH_CHECK_IN -> {
                val previousTime = ticket.checkedInAt
                    ?: _attendanceRecords.value.firstOrNull { it.ticketId == ticket.id }?.checkInTime
                    ?: "sebelumnya"
                CheckInValidationResult(
                    type = CheckInResultType.SUDAH_CHECK_IN,
                    title = "Tiket Sudah Digunakan",
                    message = "Peserta ${ticket.participantName} telah melakukan check-in pada $previousTime.",
                    ticket = ticket,
                    checkInTime = previousTime,
                    scannedInput = cleaned
                )
            }

            else -> {
                val nowTime = DeventraDates.nowTime()
                val checkedTicket = ParticipantEventRepository.markTicketCheckedIn(ticket.id, nowTime)
                    ?: ticket.copy(status = TicketStatus.SUDAH_CHECK_IN, checkedInAt = nowTime)

                val record = AttendanceRecord(
                    id = DeventraIds.next("att-"),
                    ticketId = checkedTicket.id,
                    ticketCode = checkedTicket.ticketCode,
                    eventId = checkedTicket.eventId,
                    eventTitle = checkedTicket.eventTitle,
                    participantId = checkedTicket.participantId,
                    participantName = checkedTicket.participantName,
                    participantNim = checkedTicket.participantNim,
                    participantFaculty = checkedTicket.participantFaculty,
                    checkInTime = nowTime,
                    scannedByOrganizerId = organizer.id
                )
                _attendanceRecords.update { current -> listOf(record) + current }
                appendActivity(organizer.id, "${checkedTicket.participantName} berhasil check-in pada ${checkedTicket.eventTitle}")

                CheckInValidationResult(
                    type = CheckInResultType.BERHASIL,
                    title = "Check-in Berhasil!",
                    message = "Tiket valid dan kehadiran peserta telah dicatat ke sistem.",
                    ticket = checkedTicket,
                    checkInTime = nowTime,
                    scannedInput = cleaned
                )
            }
        }.copy(scannedByOrganizerId = organizer.id)

        _lastCheckInResult.value = result
        return result
    }

    override fun getAttendanceSummary(eventId: String): EventAttendanceSummary? {
        val event = getEventById(eventId) ?: return null
        val attendees = getAttendeesForEvent(eventId)
        val totalRegistered = attendees.size
        val totalCheckedIn = attendees.count { it.status == TicketStatus.SUDAH_CHECK_IN }
        val totalNotCheckedIn = (totalRegistered - totalCheckedIn).coerceAtLeast(0)
        val percentage = if (totalRegistered > 0) {
            (totalCheckedIn.toFloat() / totalRegistered.toFloat()) * 100f
        } else {
            0f
        }
        val facultyBreakdown = attendees
            .filter { it.status == TicketStatus.SUDAH_CHECK_IN }
            .groupBy { it.participantFaculty }
            .map { (faculty, list) -> FacultyAttendanceBreakdown(faculty, list.size) }
            .sortedByDescending { it.checkedInCount }

        return EventAttendanceSummary(
            event = event,
            totalRegistered = totalRegistered,
            totalCheckedIn = totalCheckedIn,
            totalNotCheckedIn = totalNotCheckedIn,
            attendancePercentage = percentage,
            facultyBreakdown = facultyBreakdown,
            attendees = attendees
        )
    }

    override fun getIssuedCertificatesForEvent(eventId: String): List<CertificateItem> {
        return ParticipantEventRepository.certificates.value.filter { it.eventId == eventId }
    }

    override fun issueCertificateForTicket(
        eventId: String,
        ticketId: String,
        requireCheckIn: Boolean,
        organizer: UserAccount
    ): Result<CertificateItem> {
        if (!canManageEvent(eventId, organizer)) {
            return Result.failure(IllegalStateException("Anda tidak berwenang menerbitkan sertifikat acara ini."))
        }
        val event = getEventById(eventId)
            ?: return Result.failure(IllegalArgumentException("Acara tidak ditemukan."))
        val ticket = ParticipantEventRepository.getTicketById(ticketId)
            ?: return Result.failure(IllegalArgumentException("Data tiket peserta tidak ditemukan."))
        if (ticket.eventId != eventId || ticket.status == TicketStatus.DIBATALKAN) {
            return Result.failure(IllegalArgumentException("Peserta tidak terdaftar secara aktif pada acara ini."))
        }
        if (requireCheckIn && ticket.status != TicketStatus.SUDAH_CHECK_IN) {
            return Result.failure(
                IllegalStateException("${ticket.participantName} belum melakukan presensi check-in.")
            )
        }

        if (LocalSessionRepository.findUserById(ticket.participantId) == null) {
            return Result.failure(
                IllegalStateException("Akun pemilik tiket #${ticket.ticketCode} tidak ditemukan. Sertifikat tidak diterbitkan.")
            )
        }

        val existing = ParticipantEventRepository.findCertificateForParticipant(
            eventId = eventId,
            participantId = ticket.participantId
        )
        if (existing != null) {
            return Result.success(existing)
        }

        val certificateId = DeventraIds.next("cert-org-")
        val takenSerials = ParticipantEventRepository.certificates.value.mapNotNull { cert ->
            Regex("NO\\.\\s*(\\d+)/").find(cert.certificateNumber)?.groupValues?.get(1)?.toIntOrNull()
        }.toSet()
        val serial = DeventraIds.freeNumber(1000, 10000, takenSerials)
        val certNumber = "NO. %04d/CERT-DEV/UII/%s/%d".format(serial, DeventraDates.romanMonth(0), DeventraDates.currentYear())
        val safeTitleSlug = event.title
            .replace(Regex("[^A-Za-z0-9]+"), "_")
            .trim('_')
            .take(28)
        val pdfName = "Sertifikat_${safeTitleSlug}_${ticket.participantNim}_$serial.pdf"
        val todayFormatted = DeventraDates.date(0)

        val newCert = CertificateItem(
            id = certificateId,
            participantId = ticket.participantId,
            ticketId = ticket.id,
            certificateNumber = certNumber,
            eventId = event.id,
            eventTitle = event.title,
            recipientName = ticket.participantName,
            recipientNim = ticket.participantNim,
            organizer = event.organizer,
            facultySkpLabel = "FTI UII • ${event.skpPoints}",
            issueDate = todayFormatted,
            pdfFileName = pdfName
        )

        ParticipantEventRepository.addIssuedCertificate(newCert)
        appendActivity(
            organizer.id,
            "Sertifikat diterbitkan untuk ${ticket.participantName} (${certNumber})",
            isCertificateEvent = true
        )
        return Result.success(newCert)
    }

    override fun issueAllEligibleCertificates(
        eventId: String,
        requireCheckIn: Boolean,
        organizer: UserAccount
    ): Result<List<CertificateItem>> {
        if (!canManageEvent(eventId, organizer)) {
            return Result.failure(IllegalStateException("Anda tidak berwenang menerbitkan sertifikat acara ini."))
        }
        val eligibleTickets = getAttendeesForEvent(eventId).filter { ticket ->
            !requireCheckIn || ticket.status == TicketStatus.SUDAH_CHECK_IN
        }
        if (eligibleTickets.isEmpty()) {
            return Result.failure(IllegalStateException("Belum ada peserta yang memenuhi syarat penerbitan."))
        }
        val issued = mutableListOf<CertificateItem>()
        eligibleTickets.forEach { ticket ->
            issueCertificateForTicket(eventId, ticket.id, requireCheckIn, organizer)
                .onSuccess { issued.add(it) }
        }
        return Result.success(issued)
    }

    override fun markEventCompleted(
        organizer: UserAccount?,
        eventId: String,
        nowMillis: Long
    ): Result<EventCompletionOutcome> {
        if (organizer == null || !canManageEvent(eventId, organizer)) {
            return Result.failure(IllegalStateException("Anda tidak berwenang mengelola acara ini."))
        }
        val event = getEventById(eventId)
            ?: return Result.failure(IllegalArgumentException("Acara tidak ditemukan."))
        when (event.publishStatus) {
            EventPublishStatus.DIPUBLIKASIKAN -> Unit
            EventPublishStatus.SELESAI -> return Result.failure(IllegalStateException("Acara ini sudah ditandai selesai."))
            else -> return Result.failure(
                IllegalStateException("Hanya acara yang sudah dipublikasikan yang dapat ditandai selesai.")
            )
        }
        val opensAt = EventDeadlineValidator.eventDayStartMillis(event.dateTime)
        if (opensAt != null && nowMillis < opensAt) {
            return Result.failure(
                IllegalStateException("Acara baru dapat ditandai selesai mulai ${event.dateTime.substringBefore("•").trim()}.")
            )
        }

        val termEnds = endsOrganizerTerm(organizer, eventId)
        val completed = event.copy(
            isCompleted = true,
            publishStatus = EventPublishStatus.SELESAI,
            statusLabel = "Selesai"
        )
        _managedEvents.update { list -> list.map { if (it.id == eventId) completed else it } }
        // Seperti acara selesai lainnya: tidak lagi tampil di katalog dan tidak menerima pendaftaran.
        ParticipantEventRepository.removeEventFromParticipantCatalog(eventId)
        appendActivity(organizer.id, "Acara \"${completed.title}\" ditandai selesai")
        if (termEnds) endOrganizerTerm(organizer.id, completed)
        return Result.success(EventCompletionOutcome(completed, termEnds))
    }

    override fun endsOrganizerTerm(organizer: UserAccount?, eventId: String): Boolean {
        val stored = organizer?.let { LocalSessionRepository.findUserById(it.id) } ?: return false
        if (stored.role != UserRole.PANITIA) return false
        return getEventsForOrganizer(stored.id).none { it.id != eventId && it.publishStatus in ACTIVE_STATUSES }
    }

    /** Akun kembali menjadi Peserta biasa; bisa mengajukan verifikasi panitia lagi kapan saja. */
    private fun endOrganizerTerm(organizerId: String, lastEvent: EventItem) {
        val updated = LocalSessionRepository.adminUpdateUserAccount(organizerId) { user ->
            user.copy(role = UserRole.PESERTA, organizerStatus = OrganizerVerificationStatus.BELUM_MENGAJUKAN)
        } ?: return
        LocalSessionRepository.addNotification(
            NotificationItem(
                id = DeventraIds.next("notif-term-"),
                recipientId = organizerId,
                audienceRole = UserRole.PESERTA,
                title = "Masa Kepanitiaan Berakhir",
                message = "Acara \"${lastEvent.title}\" telah selesai dan tidak ada acara lain yang Anda kelola. " +
                    "Akun Anda kembali menjadi Peserta. Ajukan verifikasi panitia lagi bila ingin mengelola acara baru.",
                timeAgo = DeventraDates.nowShortDateTime(),
                category = "Verifikasi Panitia",
                isRead = false
            )
        )
        LocalAdminRepository.recordOrganizerTermEnded(updated, lastEvent)
    }

    /** Acara yang masih dikelola panitia; acara Ditolak atau Selesai tidak dihitung. */
    private val ACTIVE_STATUSES = setOf(
        EventPublishStatus.DRAF,
        EventPublishStatus.MENUNGGU_TINJAUAN,
        EventPublishStatus.DIPUBLIKASIKAN
    )

    internal fun replaceManagedEvents(events: List<EventItem>) {
        _managedEvents.value = events
    }

    internal fun replaceAttendanceRecords(records: List<AttendanceRecord>) {
        _attendanceRecords.value = records
    }

    internal fun replaceRecentActivities(activities: List<OrganizerActivityItem>) {
        _recentActivities.value = activities
    }

    override fun resetToSeed() {
        _managedEvents.value = DemoEventRepository.allOrganizerSeedEvents
        _attendanceRecords.value = initialAttendanceRecords
        _recentActivities.value = initialActivities
        _lastCheckInResult.value = null
    }

    private fun appendActivity(organizerId: String, title: String, isCertificateEvent: Boolean = false) {
        _recentActivities.update { list ->
            listOf(
                OrganizerActivityItem(
                    id = DeventraIds.next("org-act-"),
                    organizerId = organizerId,
                    title = title,
                    timeAgo = DeventraDates.nowShortDateTime(),
                    isCertificateEvent = isCertificateEvent
                )
            ) + list
        }
    }
}
