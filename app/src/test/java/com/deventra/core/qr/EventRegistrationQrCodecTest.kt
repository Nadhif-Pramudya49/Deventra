package com.deventra.core.qr

import com.deventra.core.components.DeventraQrMatrixGenerator
import com.deventra.data.model.DemoEventRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EventRegistrationQrCodecTest {

    @Test
    fun encodeAndDecodeMatrix_roundTripsEventRegistrationQr() {
        val targetId = DemoEventRepository.featuredEvent.id
        val payload = EventRegistrationQrCodec.encodeEventId(targetId)
        val matrix = DeventraQrMatrixGenerator.generate(payload)
        val decoded = DeventraQrMatrixGenerator.decodeFromMatrix(matrix)

        assertEquals(payload, decoded)
        assertEquals(targetId, EventRegistrationQrCodec.extractEventId(decoded.orEmpty()))
    }

    @Test
    fun resolveEvent_validEncodedAndManualCode_returnsFound() {
        val target = DemoEventRepository.featuredEvent
        val fromQr = EventRegistrationQrCodec.resolveEvent(
            EventRegistrationQrCodec.encodeEventId(target.id)
        ) { id -> if (id == target.id) target else null }
        val fromManual = EventRegistrationQrCodec.resolveEvent(
            "  ${target.id}  "
        ) { id -> if (id == target.id) target else null }

        assertTrue(fromQr is EventQrScanResolution.Found)
        assertEquals(target.id, (fromQr as EventQrScanResolution.Found).event.id)
        assertTrue(fromManual is EventQrScanResolution.Found)
        assertEquals(target.id, (fromManual as EventQrScanResolution.Found).event.id)
    }

    @Test
    fun resolveEvent_ticketAndCertificateQr_returnsWrongQrType() {
        val ticketResult = EventRegistrationQrCodec.resolveEvent(
            "DEVENTRA|TICKET|tkt-001|usr-001"
        ) { null }
        val certResult = EventRegistrationQrCodec.resolveEvent(
            "DEVENTRA|CERT|CERT-2026-001"
        ) { null }

        assertTrue(ticketResult is EventQrScanResolution.WrongQrType)
        assertTrue(certResult is EventQrScanResolution.WrongQrType)
        assertNull(EventRegistrationQrCodec.extractEventId("DEVENTRA|TICKET|tkt-001"))
    }

    @Test
    fun resolveEvent_unknownOrBlankPayload_returnsNotFound() {
        val blank = EventRegistrationQrCodec.resolveEvent("   ") { null }
        val unknown = EventRegistrationQrCodec.resolveEvent("evt-tidak-ada") { null }
        val invalidChars = EventRegistrationQrCodec.resolveEvent("https://example.com/foo?bar=1") { null }

        assertTrue(blank is EventQrScanResolution.NotFound)
        assertTrue(unknown is EventQrScanResolution.NotFound)
        assertTrue(invalidChars is EventQrScanResolution.NotFound)
    }

    @Test
    fun shortCode_isDeterministicSixCharsAndUniqueAcrossDemoEvents() {
        val events = DemoEventRepository.allEvents
        val codes = events.map { EventRegistrationQrCodec.shortCodeFor(it.id) }

        assertTrue(codes.all { it.length == EventRegistrationQrCodec.SHORT_CODE_LENGTH })
        assertTrue(codes.all { code -> code.all { it in 'A'..'Z' || it in '2'..'9' } })
        assertEquals(codes.size, codes.toSet().size)

        val sample = events.first()
        val first = EventRegistrationQrCodec.shortCodeFor(sample.id)
        val second = EventRegistrationQrCodec.shortCodeFor(sample.id)
        assertEquals(first, second)

        val formatted = EventRegistrationQrCodec.formatShortCode(first)
        assertEquals(7, formatted.length)
        assertEquals('-', formatted[3])
    }

    @Test
    fun resolveEvent_shortCodeWithOrWithoutDashAndCaseInsensitive_returnsFound() {
        val events = DemoEventRepository.allEvents
        val target = events.first()
        val code = EventRegistrationQrCodec.shortCodeFor(target.id)
        val withDash = EventRegistrationQrCodec.formatShortCode(code)
        val lowerWithSpace = "${code.substring(0, 3).lowercase()} ${code.substring(3).lowercase()}"

        listOf(code, withDash, lowerWithSpace).forEach { input ->
            val result = EventRegistrationQrCodec.resolveEvent(
                rawPayload = input,
                lookupEvent = { null },
                lookupByShortCode = { EventRegistrationQrCodec.findEventByShortCode(it, events) }
            )
            assertTrue("Expected Found for input '$input'", result is EventQrScanResolution.Found)
            assertEquals(target.id, (result as EventQrScanResolution.Found).event.id)
        }
    }

    @Test
    fun shortTicketCode_isDeterministicSixCharsAndFormattedWithDash() {
        val raw = "DEV-2026-82145"
        val first = EventRegistrationQrCodec.shortTicketCodeFor(raw)
        val second = EventRegistrationQrCodec.shortTicketCodeFor("#dev-2026-82145")

        assertEquals(first, second)
        assertEquals(EventRegistrationQrCodec.SHORT_CODE_LENGTH, first.length)
        assertEquals(7, EventRegistrationQrCodec.formattedTicketCode(raw).length)
        assertEquals('-', EventRegistrationQrCodec.formattedTicketCode(raw)[3])
    }
}
