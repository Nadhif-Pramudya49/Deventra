package com.deventra.core.privacy

import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.PrivacyPreferences

/**
 * Menerapkan preferensi "Tampilkan Nama di Daftar Peserta" pada data yang dilihat panitia di
 * Daftar Peserta, Laporan Kehadiran, dan ekspor CSV. Kode tiket tidak disamarkan sehingga
 * presensi dan verifikasi tiket di lokasi tetap berjalan.
 */
object ParticipantPrivacy {

    /** Samarkan identitas tiket yang pemiliknya mematikan [PrivacyPreferences.showInAttendeeList]. */
    fun applyTo(
        tickets: List<DigitalTicket>,
        prefsByUser: Map<String, PrivacyPreferences>
    ): List<DigitalTicket> = tickets.map { ticket ->
        val prefs = prefsByUser[ticket.participantId] ?: PrivacyPreferences()
        if (prefs.showInAttendeeList) ticket else mask(ticket)
    }

    fun mask(ticket: DigitalTicket): DigitalTicket = ticket.copy(
        participantName = maskName(ticket.participantName),
        participantNim = maskNim(ticket.participantNim),
        participantEmail = maskEmail(ticket.participantEmail)
    )

    /** "Ahmad Fauzan" menjadi "A**** F*****". */
    fun maskName(name: String): String =
        name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.joinToString(" ") { word ->
            word.first() + "*".repeat((word.length - 1).coerceAtLeast(1))
        }.ifBlank { "Peserta" }

    /** "23523011" menjadi "235***11". */
    fun maskNim(nim: String): String {
        val clean = nim.trim()
        if (clean.length <= 5) return "*".repeat(clean.length.coerceAtLeast(3))
        return clean.take(3) + "*".repeat(clean.length - 5) + clean.takeLast(2)
    }

    /** "ahmad@students.uii.ac.id" menjadi "a***@students.uii.ac.id". */
    fun maskEmail(email: String): String {
        val at = email.indexOf('@')
        if (at <= 0) return "***"
        return email.first() + "***" + email.substring(at)
    }
}
