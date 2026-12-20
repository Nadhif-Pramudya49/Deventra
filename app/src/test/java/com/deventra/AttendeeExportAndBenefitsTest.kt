package com.deventra

import com.deventra.core.export.DeventraAttendeeExporter
import com.deventra.core.qr.EventRegistrationQrCodec
import com.deventra.data.model.DemoEventRepository
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.EventBenefit
import com.deventra.data.model.EventCategory
import com.deventra.data.model.TicketStatus
import com.deventra.data.repository.ParticipantEventRepository
import com.deventra.feature.participant.explore.JelajahiViewModel
import java.io.ByteArrayInputStream
import java.util.zip.ZipInputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AttendeeExportAndBenefitsTest {

    @Test
    fun benefitFilter_returnsOnlyEventsContainingSelectedBenefit() {
        val vm = JelajahiViewModel()
        vm.onBenefitSelected(EventBenefit.HADIAH)
        val hadiahEvents = vm.uiState.value.events
        assertTrue(hadiahEvents.isNotEmpty())
        assertTrue(hadiahEvents.all { EventBenefit.HADIAH in it.benefits })

        // Mengetuk benefit yang sama menonaktifkan filter
        vm.onBenefitSelected(EventBenefit.HADIAH)
        assertEquals(null, vm.uiState.value.selectedBenefit)
    }

    @Test
    fun findTicketByQrOrCode_resolvesSixCharShortTicketCode() {
        val sampleTicket = ParticipantEventRepository.tickets.value.first()
        val shortCode = EventRegistrationQrCodec.formattedTicketCode(sampleTicket.ticketCode)

        val found = ParticipantEventRepository.findTicketByQrOrCode(shortCode.lowercase())
        assertNotNull(found)
        assertEquals(sampleTicket.id, found?.id)
    }

    @Test
    fun buildAttendeesXlsxBytes_producesValidOoxmlZipWithEscapedContent() {
        val event = DemoEventRepository.featuredEvent
        val tickets = listOf(
            DigitalTicket(
                id = "tkt-xlsx-1",
                ticketCode = "DEV-2026-99001",
                eventId = event.id,
                eventTitle = event.title,
                eventCategory = EventCategory.SEMINAR,
                eventDateTime = event.dateTime,
                eventLocation = event.location,
                organizer = event.organizer,
                participantId = "usr-1",
                participantName = "Budi & Ani <UII>",
                participantNim = "21523099",
                participantEmail = "21523099@students.uii.ac.id",
                participantFaculty = "FTI",
                registeredAt = "20 Des 2026",
                status = TicketStatus.SUDAH_CHECK_IN,
                checkedInAt = "08:45 WIB",
                qrPayload = "DEVENTRA|TICKET|tkt-xlsx-1"
            )
        )

        val bytes = DeventraAttendeeExporter.buildAttendeesXlsxBytes(event, tickets, "20 Des 2026")
        assertTrue(bytes.size > 500)

        val entries = mutableMapOf<String, String>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                entries[entry.name] = zis.readBytes().toString(Charsets.UTF_8)
                entry = zis.nextEntry
            }
        }

        val required = listOf(
            "[Content_Types].xml",
            "_rels/.rels",
            "xl/workbook.xml",
            "xl/_rels/workbook.xml.rels",
            "xl/styles.xml",
            "xl/worksheets/sheet1.xml"
        )
        required.forEach { assertTrue("Missing entry $it", entries.containsKey(it)) }

        val sheet = entries.getValue("xl/worksheets/sheet1.xml")
        assertTrue(sheet.contains("Budi &amp; Ani &lt;UII&gt;"))
        assertTrue(sheet.contains(EventRegistrationQrCodec.formattedTicketCode("DEV-2026-99001")))
    }
}
