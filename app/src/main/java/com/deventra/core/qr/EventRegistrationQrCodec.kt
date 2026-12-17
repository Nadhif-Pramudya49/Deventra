package com.deventra.core.qr

import com.deventra.data.model.EventItem

sealed interface EventQrScanResolution {
    data class Found(val event: EventItem) : EventQrScanResolution
    data class WrongQrType(val message: String) : EventQrScanResolution
    data class NotFound(val message: String) : EventQrScanResolution
}

/**
 * Codec payload QR Code registrasi acara Deventra dengan format standar `DEVENTRA|EVENT|<eventId>`.
 * Mendukung pemindaian QR maupun input kode acara manual.
 */
object EventRegistrationQrCodec {

    const val PREFIX = "DEVENTRA|EVENT|"
    private val MANUAL_ID_REGEX = Regex("^[A-Za-z0-9_-]{3,64}$")

    fun encodeEventId(eventId: String): String = "$PREFIX${eventId.trim()}"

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
        return if (MANUAL_ID_REGEX.matches(trimmed)) trimmed else null
    }

    fun resolveEvent(
        rawPayload: String,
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
            ?: return EventQrScanResolution.NotFound(
                "Acara dengan kode \"$eventId\" tidak ditemukan atau belum dipublikasikan."
            )
        return EventQrScanResolution.Found(event)
    }
}
