package com.deventra.data.repository

import com.deventra.core.time.DeventraDates
import com.deventra.core.time.EventDeadlineValidator
import com.deventra.data.model.ActivityHistoryItem
import com.deventra.data.model.ActivityHistoryType
import com.deventra.data.model.AttendanceStatus
import com.deventra.data.model.CertificateItem
import com.deventra.data.model.DemoEventRepository
import com.deventra.data.model.DemoTicketCodes
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.EventCategory
import com.deventra.data.model.EventItem
import com.deventra.data.model.NotificationCategories
import com.deventra.data.model.NotificationItem
import com.deventra.data.model.TicketStatus
import com.deventra.data.model.UserAccount
import com.deventra.data.model.UserRole
import com.deventra.data.model.ownedBy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.security.MessageDigest

sealed interface RegistrationResult {
    data class Success(val ticket: DigitalTicket) : RegistrationResult
    data class AlreadyRegistered(
        val existingTicket: DigitalTicket,
        val message: String
    ) : RegistrationResult

    data class QuotaFull(val message: String) : RegistrationResult
    data class Error(val message: String) : RegistrationResult
}

/**
 * Repository lokal terintegrasi untuk katalog acara, proses pendaftaran bervalidasi kuota,
 * tiket digital dengan token verifikasi QR opak (tanpa data pribadi/PII), riwayat aktivitas, serta sertifikat peserta.
 */
object ParticipantEventRepository : ParticipantRepository {

    private const val DEMO_PESERTA_ID = "usr-peserta-01"
    private const val QR_TOKEN_SALT = "dvtr-uii-2025-opaque-token"

    /**
     * Menghasilkan token verifikasi QR opak tanpa menyertakan nama, NIM, email, atau data pribadi lain.
     * Pemetaan identitas hanya dilakukan oleh sistem melalui lookup [findTicketByQrPayload].
     */
    fun generateOpaqueQrPayload(
        ticketId: String,
        eventId: String,
        sequence: Int
    ): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$QR_TOKEN_SALT|ticket|$ticketId|$eventId|$sequence".toByteArray(Charsets.UTF_8))
        val hexToken = digest.take(12).joinToString("") { "%02x".format(it) }
        return "dvtr://v1/t/$hexToken"
    }

    fun generateOpaqueCertificatePayload(
        certificateId: String,
        certificateNumber: String
    ): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$QR_TOKEN_SALT|cert|$certificateId|$certificateNumber".toByteArray(Charsets.UTF_8))
        val hexToken = digest.take(12).joinToString("") { "%02x".format(it) }
        return "dvtr://v1/c/$hexToken"
    }

    private fun seedEventDate(eventId: String): String =
        requireNotNull(DemoEventRepository.findById(eventId)) { "Acara seed $eventId tidak ada" }.dateTime

    private fun seedCertificateNumber(serial: Int, issuedDayOffset: Int): String =
        "NO. %04d/CERT-DEV/UII/%s/%d".format(
            serial,
            DeventraDates.romanMonth(issuedDayOffset),
            DeventraDates.yearOf(issuedDayOffset)
        )

    private val initialTickets = listOf(
        DigitalTicket(
            id = "tkt-001",
            ticketCode = DemoTicketCodes.code(88421),
            eventId = "evt-featured-01",
            eventTitle = "Seminar Nasional Teknologi dan Inovasi",
            eventCategory = EventCategory.SEMINAR,
            eventDateTime = seedEventDate("evt-featured-01"),
            eventLocation = "Auditorium Kahar Muzakir UII",
            organizer = "Panitia Mahasiswa FTI UII",
            participantId = DEMO_PESERTA_ID,
            participantName = "Ahmad Fauzan",
            participantNim = "21523001",
            participantEmail = "21523001@students.uii.ac.id",
            status = TicketStatus.AKTIF,
            qrPayload = generateOpaqueQrPayload("tkt-001", "evt-featured-01", 1),
            registeredAt = DeventraDates.dateTime(-4, 10, 15),
            isEventCompleted = false
        ),
        DigitalTicket(
            id = "tkt-002",
            ticketCode = DemoTicketCodes.code(88435),
            eventId = "evt-upcoming-01",
            eventTitle = "Kuliah Umum YBW UII Leadership Academy",
            eventCategory = EventCategory.SEMINAR,
            eventDateTime = seedEventDate("evt-upcoming-01"),
            eventLocation = "Gedung Kuliah Umum Prof. Sardjito",
            organizer = "Yayasan Badan Wakaf (YBW) UII",
            participantId = DEMO_PESERTA_ID,
            participantName = "Ahmad Fauzan",
            participantNim = "21523001",
            participantEmail = "21523001@students.uii.ac.id",
            status = TicketStatus.AKTIF,
            qrPayload = generateOpaqueQrPayload("tkt-002", "evt-upcoming-01", 2),
            registeredAt = DeventraDates.dateTime(-2, 14, 20),
            isEventCompleted = false
        ),
        DigitalTicket(
            id = "tkt-003",
            ticketCode = DemoTicketCodes.code(77882),
            eventId = "evt-past-01",
            eventTitle = "Seminar Nasional Inovasi AI",
            eventCategory = EventCategory.SEMINAR,
            eventDateTime = seedEventDate("evt-past-01"),
            eventLocation = "Auditorium Kahar Muzakir UII",
            organizer = "Fakultas Teknologi Industri UII",
            participantId = DEMO_PESERTA_ID,
            participantName = "Ahmad Fauzan",
            participantNim = "21523001",
            participantEmail = "21523001@students.uii.ac.id",
            status = TicketStatus.SUDAH_CHECK_IN,
            qrPayload = generateOpaqueQrPayload("tkt-003", "evt-past-01", 3),
            registeredAt = DeventraDates.dateTime(-12, 9),
            isEventCompleted = true
        ),
        DigitalTicket(
            id = "tkt-004",
            ticketCode = DemoTicketCodes.code(76419),
            eventId = "evt-past-02",
            eventTitle = "Workshop UI/UX Design Dasar",
            eventCategory = EventCategory.WORKSHOP,
            eventDateTime = seedEventDate("evt-past-02"),
            eventLocation = "Gedung K.H. Mas Mansyur (FTI UII)",
            organizer = "HMTI Universitas Islam Indonesia",
            participantId = DEMO_PESERTA_ID,
            participantName = "Ahmad Fauzan",
            participantNim = "21523001",
            participantEmail = "21523001@students.uii.ac.id",
            status = TicketStatus.SUDAH_CHECK_IN,
            qrPayload = generateOpaqueQrPayload("tkt-004", "evt-past-02", 4),
            registeredAt = DeventraDates.dateTime(-21, 16, 40),
            isEventCompleted = true
        ),
        DigitalTicket(
            id = "tkt-005",
            ticketCode = DemoTicketCodes.code(61904),
            eventId = "evt-past-03",
            eventTitle = "Kuliah Umum YBW UII Leadership Academy (Sesi Perdana)",
            eventCategory = EventCategory.SEMINAR,
            eventDateTime = seedEventDate("evt-past-03"),
            eventLocation = "Student Center UII",
            organizer = "Yayasan Badan Wakaf (YBW) UII",
            participantId = DEMO_PESERTA_ID,
            participantName = "Ahmad Fauzan",
            participantNim = "21523001",
            participantEmail = "21523001@students.uii.ac.id",
            status = TicketStatus.DIBATALKAN,
            qrPayload = generateOpaqueQrPayload("tkt-005", "evt-past-03", 5),
            registeredAt = DeventraDates.dateTime(-55, 11, 5),
            isEventCompleted = true
        ),
        // Peserta tambahan untuk mendukung fitur Panitia pada Seminar Nasional Teknologi dan Inovasi (evt-featured-01)
        DigitalTicket(
            id = "tkt-org-101",
            ticketCode = DemoTicketCodes.code(88422),
            eventId = "evt-featured-01",
            eventTitle = "Seminar Nasional Teknologi dan Inovasi",
            eventCategory = EventCategory.SEMINAR,
            eventDateTime = seedEventDate("evt-featured-01"),
            eventLocation = "Auditorium Kahar Muzakir UII",
            organizer = "Panitia Mahasiswa FTI UII",
            participantId = "usr-mhs-02",
            participantName = "Siti Nurhaliza",
            participantNim = "21523042",
            participantEmail = "21523042@students.uii.ac.id",
            status = TicketStatus.SUDAH_CHECK_IN,
            qrPayload = generateOpaqueQrPayload("tkt-org-101", "evt-featured-01", 101),
            registeredAt = DeventraDates.dateTime(-4, 11),
            isEventCompleted = false,
            participantFaculty = "Fakultas Teknologi Industri",
            checkedInAt = "08:15 WIB"
        ),
        DigitalTicket(
            id = "tkt-org-102",
            ticketCode = DemoTicketCodes.code(88423),
            eventId = "evt-featured-01",
            eventTitle = "Seminar Nasional Teknologi dan Inovasi",
            eventCategory = EventCategory.SEMINAR,
            eventDateTime = seedEventDate("evt-featured-01"),
            eventLocation = "Auditorium Kahar Muzakir UII",
            organizer = "Panitia Mahasiswa FTI UII",
            participantId = "usr-mhs-03",
            participantName = "Muhammad Rizky",
            participantNim = "22523018",
            participantEmail = "22523018@students.uii.ac.id",
            status = TicketStatus.AKTIF,
            qrPayload = generateOpaqueQrPayload("tkt-org-102", "evt-featured-01", 102),
            registeredAt = DeventraDates.dateTime(-3, 9, 30),
            isEventCompleted = false,
            participantFaculty = "Fakultas Teknik Desain Inovasi"
        ),
        DigitalTicket(
            id = "tkt-org-103",
            ticketCode = DemoTicketCodes.code(88424),
            eventId = "evt-featured-01",
            eventTitle = "Seminar Nasional Teknologi dan Inovasi",
            eventCategory = EventCategory.SEMINAR,
            eventDateTime = seedEventDate("evt-featured-01"),
            eventLocation = "Auditorium Kahar Muzakir UII",
            organizer = "Panitia Mahasiswa FTI UII",
            participantId = "usr-mhs-04",
            participantName = "Aulia Rahmawati",
            participantNim = "21523089",
            participantEmail = "21523089@students.uii.ac.id",
            status = TicketStatus.SUDAH_CHECK_IN,
            qrPayload = generateOpaqueQrPayload("tkt-org-103", "evt-featured-01", 103),
            registeredAt = DeventraDates.dateTime(-3, 14, 15),
            isEventCompleted = false,
            participantFaculty = "Fakultas Teknologi Industri",
            checkedInAt = "08:20 WIB"
        ),
        DigitalTicket(
            id = "tkt-org-104",
            ticketCode = DemoTicketCodes.code(88425),
            eventId = "evt-featured-01",
            eventTitle = "Seminar Nasional Teknologi dan Inovasi",
            eventCategory = EventCategory.SEMINAR,
            eventDateTime = seedEventDate("evt-featured-01"),
            eventLocation = "Auditorium Kahar Muzakir UII",
            organizer = "Panitia Mahasiswa FTI UII",
            participantId = "usr-mhs-05",
            participantName = "Dimas Pratama",
            participantNim = "23523011",
            participantEmail = "23523011@students.uii.ac.id",
            status = TicketStatus.AKTIF,
            qrPayload = generateOpaqueQrPayload("tkt-org-104", "evt-featured-01", 104),
            registeredAt = DeventraDates.dateTime(-2, 16, 5),
            isEventCompleted = false,
            participantFaculty = "Fakultas Bisnis dan Ekonomika"
        )
    )

    private val initialCertificates = listOf(
        CertificateItem(
            id = "cert-001",
            participantId = DEMO_PESERTA_ID,
            ticketId = "tkt-003",
            certificateNumber = seedCertificateNumber(421, -6),
            eventId = "evt-past-01",
            eventTitle = "Seminar Nasional Inovasi AI",
            recipientName = "Ahmad Fauzan",
            recipientNim = "21523001",
            organizer = "Fakultas Teknologi Industri UII",
            facultySkpLabel = "FTI UII • 2 SKP",
            issueDate = DeventraDates.date(-6),
            pdfFileName = "Sertifikat_Seminar_Inovasi_AI_UII.pdf"
        ),
        CertificateItem(
            id = "cert-002",
            participantId = DEMO_PESERTA_ID,
            ticketId = "tkt-004",
            certificateNumber = seedCertificateNumber(388, -17),
            eventId = "evt-past-02",
            eventTitle = "Workshop UI/UX Design Dasar",
            recipientName = "Ahmad Fauzan",
            recipientNim = "21523001",
            organizer = "HMTI Universitas Islam Indonesia",
            facultySkpLabel = "FTI UII • 2 SKP",
            issueDate = DeventraDates.date(-17),
            pdfFileName = "Sertifikat_Workshop_UIUX_UII.pdf"
        ),
        // Seed lama tanpa tiket sumber. Pemiliknya ditetapkan eksplisit; ticketId sengaja null.
        CertificateItem(
            id = "cert-003",
            participantId = DEMO_PESERTA_ID,
            ticketId = null,
            certificateNumber = seedCertificateNumber(295, -38),
            eventId = "evt-explore-02",
            eventTitle = "Talkshow Karier Digital",
            recipientName = "Ahmad Fauzan",
            recipientNim = "21523001",
            organizer = "Direktorat Pembinaan Kemahasiswaan UII",
            facultySkpLabel = "DPKA UII • 1 SKP",
            issueDate = DeventraDates.date(-38),
            pdfFileName = "Sertifikat_Talkshow_Karier_UII.pdf"
        )
    )

    /**
     * Riwayat awal diturunkan dari tiket dan sertifikat seed, sehingga pemilik dan isinya selalu
     * mengikuti data sumber. Urutan: aktivitas terbaru lebih dahulu.
     */
    private val initialHistory: List<ActivityHistoryItem> = run {
        fun ticket(id: String) = initialTickets.first { it.id == id }
        fun issued(id: String) = initialCertificates.first { it.id == id }.let {
            certificateActivity(it, DemoEventRepository.findById(it.eventId))
        }
        fun registered(id: String) = ticket(id).let { registrationActivity(it, it.registeredAt) }
        fun attended(id: String, certificateId: String? = null) = ticket(id).let {
            checkInActivity(it, listOfNotNull(dateOf(it.eventDateTime), it.checkedInAt).joinToString(" • "))
                .copy(certificateId = certificateId)
        }

        listOf(
            issued("cert-001"),
            attended("tkt-003", certificateId = "cert-001"),
            registered("tkt-003"),
            issued("cert-002"),
            attended("tkt-org-103"),
            attended("tkt-org-101"),
            attended("tkt-004", certificateId = "cert-002"),
            registered("tkt-org-104"),
            registered("tkt-002"),
            registered("tkt-org-103"),
            registered("tkt-org-102"),
            registered("tkt-org-101"),
            registered("tkt-001"),
            registered("tkt-004"),
            issued("cert-003"),
            // Tiket dibatalkan dan acaranya telah selesai: hasil akhirnya tidak hadir.
            cancellationActivity(ticket("tkt-005"), recordedAt = "")
                .copy(attendanceStatus = AttendanceStatus.TIDAK_HADIR),
            registered("tkt-005")
        )
    }

    private val _events = MutableStateFlow(DemoEventRepository.allActiveEvents)
    override val events: StateFlow<List<EventItem>> = _events.asStateFlow()

    private val _tickets = MutableStateFlow(initialTickets)
    override val tickets: StateFlow<List<DigitalTicket>> = _tickets.asStateFlow()

    private val _activityHistory = MutableStateFlow(initialHistory)
    override val activityHistory: StateFlow<List<ActivityHistoryItem>> = _activityHistory.asStateFlow()

    private val _certificates = MutableStateFlow(initialCertificates)
    override val certificates: StateFlow<List<CertificateItem>> = _certificates.asStateFlow()

    override fun getEventById(eventId: String): EventItem? {
        return _events.value.firstOrNull { it.id == eventId }
            ?: DemoEventRepository.completedPastEvents.firstOrNull { it.id == eventId }
    }

    override fun getTicketById(ticketId: String): DigitalTicket? {
        return _tickets.value.firstOrNull { it.id == ticketId }
    }

    override fun findOwnedTicket(ticketId: String, participantId: String?): DigitalTicket? {
        if (participantId.isNullOrBlank()) return null
        return getTicketById(ticketId)?.takeIf { it.participantId == participantId }
    }

    override fun findTicketByQrPayload(qrPayload: String): DigitalTicket? {
        val normalized = qrPayload.trim()
        return _tickets.value.firstOrNull { it.qrPayload == normalized }
    }

    override fun findTicketByQrOrCode(rawInput: String): DigitalTicket? {
        val normalized = rawInput.trim().removePrefix("#")
        if (normalized.isBlank()) return null
        val shortTarget = if (com.deventra.core.qr.EventRegistrationQrCodec.isShortCode(normalized)) {
            com.deventra.core.qr.EventRegistrationQrCodec.normalizeShortCode(normalized)
        } else {
            null
        }
        return _tickets.value.firstOrNull {
            it.qrPayload == normalized ||
                it.ticketCode.equals(normalized, ignoreCase = true) ||
                (shortTarget != null &&
                    com.deventra.core.qr.EventRegistrationQrCodec.shortTicketCodeFor(it.ticketCode) == shortTarget)
        }
    }

    override fun getTicketsForEvent(eventId: String): List<DigitalTicket> {
        return _tickets.value.filter { it.eventId == eventId }
    }

    /** Daftar sertifikat milik satu akun. Akun tanpa identitas tidak memiliki sertifikat. */
    override fun getCertificatesOwnedBy(participantId: String?): List<CertificateItem> =
        _certificates.value.ownedBy(participantId)

    override fun findOwnedCertificate(certificateId: String, participantId: String?): CertificateItem? =
        getCertificatesOwnedBy(participantId).firstOrNull { it.id == certificateId }

    private fun dateOf(dateTime: String): String = dateTime.substringBefore(" •").trim()

    /** "12 Oktober 2024 • 10:15 WIB" menjadi "Oktober 2024". */
    private fun monthOf(dateTime: String): String = dateOf(dateTime).substringAfter(' ')

    private fun nowTimestamp(): String = DeventraDates.nowDateTime()

    private fun ticketActivity(
        ticket: DigitalTicket,
        type: ActivityHistoryType,
        recordedAt: String,
        attendanceStatus: AttendanceStatus? = null
    ) = ActivityHistoryItem(
        // ID deterministik per tiket dan jenis: satu tindakan tidak mungkin tercatat dua kali.
        id = "hist-${ticket.id}-${type.name}",
        participantId = ticket.participantId,
        type = type,
        eventId = ticket.eventId,
        eventTitle = ticket.eventTitle,
        eventDate = dateOf(ticket.eventDateTime),
        monthGroup = monthOf(recordedAt.ifBlank { ticket.eventDateTime }),
        location = ticket.eventLocation,
        organizer = ticket.organizer,
        attendanceStatus = attendanceStatus,
        ticketId = ticket.id,
        recordedAt = recordedAt
    )

    private fun registrationActivity(ticket: DigitalTicket, recordedAt: String) =
        ticketActivity(ticket, ActivityHistoryType.PENDAFTARAN, recordedAt)

    private fun cancellationActivity(ticket: DigitalTicket, recordedAt: String) =
        ticketActivity(ticket, ActivityHistoryType.PEMBATALAN, recordedAt)

    private fun checkInActivity(ticket: DigitalTicket, recordedAt: String) =
        ticketActivity(ticket, ActivityHistoryType.CHECK_IN, recordedAt, AttendanceStatus.HADIR)

    private fun certificateActivity(certificate: CertificateItem, event: EventItem?) =
        ActivityHistoryItem(
            id = "hist-${certificate.id}-${ActivityHistoryType.SERTIFIKAT.name}",
            participantId = certificate.participantId,
            type = ActivityHistoryType.SERTIFIKAT,
            eventId = certificate.eventId,
            eventTitle = certificate.eventTitle,
            eventDate = event?.dateTime?.let(::dateOf).orEmpty(),
            monthGroup = monthOf(certificate.issueDate),
            location = event?.location.orEmpty(),
            organizer = certificate.organizer,
            ticketId = certificate.ticketId,
            certificateId = certificate.id,
            recordedAt = certificate.issueDate
        )

    private fun recordActivity(item: ActivityHistoryItem) {
        _activityHistory.update { list ->
            if (list.any { it.id == item.id }) list else listOf(item) + list
        }
    }

    fun markTicketCheckedIn(ticketId: String, checkedInAt: String): DigitalTicket? {
        var updatedTicket: DigitalTicket? = null
        _tickets.update { list ->
            list.map { ticket ->
                if (ticket.id == ticketId && ticket.status == TicketStatus.AKTIF) {
                    ticket.copy(
                        status = TicketStatus.SUDAH_CHECK_IN,
                        checkedInAt = checkedInAt
                    ).also { updatedTicket = it }
                } else {
                    ticket
                }
            }
        }
        updatedTicket?.let { recordActivity(checkInActivity(it, nowTimestamp())) }
        return updatedTicket
    }

    /** Aturan tunggal acara mana yang tampil di katalog peserta. */
    fun isInParticipantCatalog(event: EventItem): Boolean =
        event.publishStatus == com.deventra.data.model.EventPublishStatus.DIPUBLIKASIKAN

    fun syncEventToParticipantCatalog(event: EventItem) {
        if (isInParticipantCatalog(event)) {
            _events.update { list ->
                val exists = list.any { it.id == event.id }
                if (exists) {
                    list.map { if (it.id == event.id) event else it }
                } else {
                    listOf(event) + list
                }
            }
        }
    }

    fun removeEventFromParticipantCatalog(eventId: String) {
        _events.update { list -> list.filterNot { it.id == eventId } }
    }

    /** Satu akun hanya memiliki satu sertifikat per acara; akun ditentukan oleh participantId. */
    fun findCertificateForParticipant(eventId: String, participantId: String): CertificateItem? =
        getCertificatesOwnedBy(participantId).firstOrNull { it.eventId == eventId }

    /**
     * Menyimpan sertifikat yang baru diterbitkan, lalu mencatatnya pada riwayat dan notifikasi pemilik.
     * Bila pemilik sudah memiliki sertifikat acara yang sama, sertifikat lama dikembalikan apa adanya.
     */
    fun addIssuedCertificate(certificate: CertificateItem): CertificateItem {
        require(certificate.participantId.isNotBlank()) { "Sertifikat wajib memiliki pemilik." }
        findCertificateForParticipant(certificate.eventId, certificate.participantId)?.let { return it }

        _certificates.update { list -> listOf(certificate) + list }
        _activityHistory.update { list ->
            list.map {
                if (it.type == ActivityHistoryType.CHECK_IN &&
                    it.participantId == certificate.participantId &&
                    it.ticketId == certificate.ticketId
                ) {
                    it.copy(certificateId = certificate.id)
                } else {
                    it
                }
            }
        }
        recordActivity(
            certificateActivity(certificate, LocalOrganizerEventRepository.getEventById(certificate.eventId))
        )
        LocalSessionRepository.addNotification(
            NotificationItem(
                id = "notif-${certificate.id}",
                recipientId = certificate.participantId,
                title = "E-Sertifikat Tersedia",
                message = "Sertifikat keikutsertaan Anda pada ${certificate.eventTitle} sudah dapat diunduh melalui menu Sertifikat Saya.",
                timeAgo = DeventraDates.nowShortDateTime(),
                category = NotificationCategories.SERTIFIKAT,
                audienceRole = UserRole.PESERTA
            )
        )
        return certificate
    }

    override fun findActiveTicketForEvent(eventId: String, participantId: String): DigitalTicket? {
        return _tickets.value.firstOrNull { ticket ->
            ticket.eventId == eventId &&
                ticket.participantId == participantId &&
                ticket.status != TicketStatus.DIBATALKAN
        }
    }

    override fun registerForEvent(
        eventId: String,
        user: UserAccount,
        nowMillis: Long
    ): RegistrationResult {
        if (LocalSessionRepository.findUserById(user.id) == null) {
            return RegistrationResult.Error("Akun tidak dikenali. Silakan masuk kembali untuk mendaftar.")
        }
        val event = getEventById(eventId)
            ?: return RegistrationResult.Error("Data acara tidak ditemukan.")

        if (event.isCompleted) {
            return RegistrationResult.Error("Pendaftaran telah ditutup karena acara sudah selesai.")
        }

        if (event.publishStatus != com.deventra.data.model.EventPublishStatus.DIPUBLIKASIKAN) {
            return RegistrationResult.Error("Acara ini belum dipublikasikan dan belum menerima pendaftaran.")
        }

        if (EventDeadlineValidator.isRegistrationDeadlinePassed(event, nowMillis)) {
            return RegistrationResult.Error(
                "Batas waktu pendaftaran acara ini telah berakhir (${event.registrationDeadline})."
            )
        }

        val existing = findActiveTicketForEvent(eventId, user.id)
        if (existing != null) {
            return RegistrationResult.AlreadyRegistered(
                existingTicket = existing,
                message = "Anda sudah terdaftar pada acara ini. Silakan gunakan tiket digital yang sudah diterbitkan."
            )
        }

        if (event.isQuotaFull) {
            return RegistrationResult.QuotaFull(
                message = "Mohon maaf, kuota peserta untuk acara ini sudah penuh."
            )
        }

        // ID & kode tiket acak: HP lain yang mendaftar bersamaan tidak boleh menghasilkan yang sama.
        val ticketId = DeventraIds.next("tkt-")
        val takenCodes = _tickets.value.mapNotNull { it.ticketCode.substringAfterLast('-').toIntOrNull() }.toSet()
        val codeNumber = DeventraIds.freeNumber(10000, 100000, takenCodes)
        val ticketCode = DemoTicketCodes.code(codeNumber)
        val qrPayload = generateOpaqueQrPayload(
            ticketId = ticketId,
            eventId = event.id,
            sequence = codeNumber
        )

        val newTicket = DigitalTicket(
            id = ticketId,
            ticketCode = ticketCode,
            eventId = event.id,
            eventTitle = event.title,
            eventCategory = event.category,
            eventDateTime = event.dateTime,
            eventLocation = event.location,
            organizer = event.organizer,
            participantId = user.id,
            participantName = user.name,
            participantNim = user.nim,
            participantEmail = user.email,
            status = TicketStatus.AKTIF,
            qrPayload = qrPayload,
            registeredAt = DeventraDates.nowShortDateTime(),
            isEventCompleted = false
        )

        _events.update { list ->
            list.map { item ->
                if (item.id == event.id) {
                    val updatedRegistered = item.registeredCount + 1
                    val updatedStatus = if (updatedRegistered >= item.totalQuota) "Kuota Penuh" else item.statusLabel
                    item.copy(
                        registeredCount = updatedRegistered,
                        statusLabel = updatedStatus
                    )
                } else {
                    item
                }
            }
        }

        _tickets.update { current -> listOf(newTicket) + current }
        recordActivity(registrationActivity(newTicket, nowTimestamp()))

        LocalSessionRepository.addNotification(
            NotificationItem(
                id = "notif-$ticketId",
                recipientId = newTicket.participantId,
                title = "Pendaftaran Acara Berhasil",
                message = "Tiket #$ticketCode untuk ${event.title} telah diterbitkan dan siap digunakan saat presensi.",
                timeAgo = DeventraDates.nowShortDateTime(),
                category = NotificationCategories.PENDAFTARAN,
                isRead = false,
                audienceRole = UserRole.PESERTA
            )
        )

        return RegistrationResult.Success(newTicket)
    }

    /** Pembatalan hanya sah bila tiket dimiliki oleh [participantId]. */
    override fun cancelTicket(ticketId: String, participantId: String?): Boolean {
        val target = findOwnedTicket(ticketId, participantId) ?: return false
        if (target.status != TicketStatus.AKTIF || target.isEventCompleted) return false
        val eventStart = getEventById(target.eventId)?.let {
            EventDeadlineValidator.eventStartMillis(it.dateTime)
        }
        if (eventStart != null && System.currentTimeMillis() >= eventStart) return false

        _tickets.update { list ->
            list.map { ticket ->
                if (ticket.id == ticketId) {
                    ticket.copy(status = TicketStatus.DIBATALKAN)
                } else {
                    ticket
                }
            }
        }

        _events.update { list ->
            list.map { event ->
                if (event.id == target.eventId) {
                    val updatedRegistered = (event.registeredCount - 1).coerceAtLeast(0)
                    val updatedStatus = if (event.statusLabel == "Kuota Penuh" && updatedRegistered < event.totalQuota) {
                        "Tersedia"
                    } else {
                        event.statusLabel
                    }
                    event.copy(
                        registeredCount = updatedRegistered,
                        statusLabel = updatedStatus
                    )
                } else {
                    event
                }
            }
        }
        recordActivity(cancellationActivity(target, nowTimestamp()))
        return true
    }

    /** Mencatat file PDF yang disimpan oleh pemilik sertifikat. Akun lain ditolak. */
    override fun updateCertificateSavedFile(
        certificateId: String,
        participantId: String?,
        savedUri: String,
        displayPath: String
    ): CertificateItem? {
        val owned = findOwnedCertificate(certificateId, participantId) ?: return null
        return replaceCertificate(owned.withSavedFile(savedUri, displayPath))
    }

    /** Mencatat file PDF yang disimpan Panitia. Hanya untuk acara yang dikelola [organizer]. */
    fun updateManagedCertificateSavedFile(
        certificateId: String,
        organizer: UserAccount?,
        savedUri: String,
        displayPath: String
    ): CertificateItem? {
        val target = _certificates.value.firstOrNull { it.id == certificateId } ?: return null
        if (!LocalOrganizerEventRepository.canManageEvent(target.eventId, organizer)) return null
        return replaceCertificate(target.withSavedFile(savedUri, displayPath))
    }

    fun markCertificateDownloaded(certificateId: String, participantId: String?): CertificateItem? {
        val owned = findOwnedCertificate(certificateId, participantId) ?: return null
        return replaceCertificate(owned.copy(isDownloaded = true))
    }

    private fun CertificateItem.withSavedFile(savedUri: String, displayPath: String) =
        copy(isDownloaded = true, savedUri = savedUri, savedDisplayPath = displayPath)

    private fun replaceCertificate(updated: CertificateItem): CertificateItem {
        _certificates.update { list -> list.map { if (it.id == updated.id) updated else it } }
        return updated
    }

    internal fun replaceEvents(events: List<EventItem>) {
        _events.value = events
    }

    internal fun replaceTickets(tickets: List<DigitalTicket>) {
        _tickets.value = tickets
    }

    internal fun replaceActivityHistory(history: List<ActivityHistoryItem>) {
        _activityHistory.value = history
    }

    internal fun replaceCertificates(certificates: List<CertificateItem>) {
        _certificates.value = certificates
    }

    fun resetToSeed() {
        _events.value = DemoEventRepository.allActiveEvents
        _tickets.value = initialTickets
        _activityHistory.value = initialHistory
        _certificates.value = initialCertificates
    }
}
