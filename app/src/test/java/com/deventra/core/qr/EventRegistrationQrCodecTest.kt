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
}
