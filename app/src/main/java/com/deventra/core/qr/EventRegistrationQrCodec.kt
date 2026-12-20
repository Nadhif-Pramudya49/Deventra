package com.deventra.core.qr

import com.deventra.data.model.EventItem
import java.security.MessageDigest

sealed interface EventQrScanResolution {
    data class Found(val event: EventItem) : EventQrScanResolution
    data class WrongQrType(val message: String) : EventQrScanResolution
    data class NotFound(val message: String) : EventQrScanResolution
}

/**
 * Codec payload QR Code registrasi acara Deventra dengan format standar `DEVENTRA|EVENT|<eventId>`.
 * Mendukung pemindaian QR, kode singkat 6 karakter (mis. `POD-SJE`), maupun ID acara penuh.
 */
object EventRegistrationQrCodec {

    const val PREFIX = "DEVENTRA|EVENT|"
    const val SHORT_CODE_LENGTH = 6
    private const val SHORT_CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private val MANUAL_ID_REGEX = Regex("^[A-Za-z0-9_-]{3,64}$")
    private val SHORT_CODE_REGEX = Regex("^[A-Z0-9]{$SHORT_CODE_LENGTH}$")

    fun encodeEventId(eventId: String): String = "$PREFIX${eventId.trim()}"

    /** Menghasilkan kode singkat 6 karakter kapital yang deterministik per ID acara. */
    fun shortCodeFor(eventId: String): String =
        deriveShortCode("deventra-event:${eventId.trim().lowercase()}")

    /** Menghasilkan kode singkat 6 karakter kapital yang deterministik per kode tiket peserta. */
    fun shortTicketCodeFor(ticketCode: String): String =
        deriveShortCode("deventra-ticket:${ticketCode.trim().removePrefix("#").uppercase()}")

    /** Format tampilan kode tiket 6 karakter sebagai `XXX-XXX`. */
    fun formattedTicketCode(ticketCode: String): String =
        formatShortCode(shortTicketCodeFor(ticketCode))

    private fun deriveShortCode(seed: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(seed.toByteArray(Charsets.UTF_8))
        return buildString(SHORT_CODE_LENGTH) {
            for (i in 0 until SHORT_CODE_LENGTH) {
                val index = (digest[i].toInt() and 0xFF) % SHORT_CODE_ALPHABET.length
                append(SHORT_CODE_ALPHABET[index])
            }
        }
    }

    /** Format tampilan kode 6 karakter sebagai `XXX-XXX`. */
    fun formatShortCode(code: String): String {
        val cleaned = normalizeShortCode(code)
        return if (cleaned.length == SHORT_CODE_LENGTH) {
            "${cleaned.substring(0, 3)}-${cleaned.substring(3, SHORT_CODE_LENGTH)}"
        } else {
            cleaned
        }
    }

    /** Menghapus spasi dan tanda hubung lalu mengubah ke huruf kapital. */
    fun normalizeShortCode(raw: String): String =
        raw.filter { it.isLetterOrDigit() }.uppercase()

    fun isShortCode(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return false
        val upper = trimmed.uppercase()
        if (upper.startsWith("DEVENTRA|")) return false
        if (!trimmed.all { it.isLetterOrDigit() || it == '-' || it == ' ' }) return false
        return SHORT_CODE_REGEX.matches(normalizeShortCode(trimmed))
    }

    fun findEventByShortCode(rawCode: String, events: Collection<EventItem>): EventItem? {
        val target = normalizeShortCode(rawCode)
        if (!SHORT_CODE_REGEX.matches(target)) return null
        return events.firstOrNull { shortCodeFor(it.id) == target }
    }

    fun extractEventId(rawPayload: String): String? {
        val trimmed = rawPayload.trim()
        if (trimmed.isBlank()) return null
        val upper = trimmed.uppercase()
        if (upper.startsWith(PREFIX)) {
            val remainder = trimmed.substring(PREFIX.length)
            val id = remainder.split('|').firstOrNull()?.trim().orEmpty()
            return id.ifBlank { null }
        }
        if (upper.startsWith("DEVENTRA|TICKET|") || upper.startsWith("DEVENTRA|CERT|")) {
            return null
        }
        if (isShortCode(trimmed)) return normalizeShortCode(trimmed)
        return if (MANUAL_ID_REGEX.matches(trimmed)) trimmed else null
    }

    fun resolveEvent(
        rawPayload: String,
        lookupByShortCode: (String) -> EventItem? = { null },
        lookupEvent: (String) -> EventItem?
    ): EventQrScanResolution {
        val trimmed = rawPayload.trim()
        if (trimmed.isBlank()) {
            return EventQrScanResolution.NotFound("Kode acara tidak boleh kosong.")
        }
        val upper = trimmed.uppercase()
        if (upper.startsWith("DEVENTRA|TICKET|")) {
            return EventQrScanResolution.WrongQrType("Ini adalah QR tiket peserta, bukan QR registrasi acara.")
        }
        if (upper.startsWith("DEVENTRA|CERT|")) {
            return EventQrScanResolution.WrongQrType("Ini adalah QR verifikasi sertifikat, bukan QR registrasi acara.")
        }
        val eventId = extractEventId(trimmed)
            ?: return EventQrScanResolution.NotFound("Format QR tidak dikenali sebagai acara Deventra.")
        val event = lookupEvent(eventId)
            ?: (if (isShortCode(trimmed)) lookupByShortCode(normalizeShortCode(trimmed)) else null)
            ?: return EventQrScanResolution.NotFound(
                "Acara dengan kode \"${if (isShortCode(trimmed)) formatShortCode(trimmed) else eventId}\" tidak ditemukan atau belum dipublikasikan."
            )
        return EventQrScanResolution.Found(event)
    }
}
