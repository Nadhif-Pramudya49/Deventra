package com.deventra.feature.participant.tickets

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.EventCategory
import com.deventra.data.model.TicketStatus
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Compose UI test layar Tiket Tersimpan (offline) dengan data contoh. */
@RunWith(AndroidJUnit4::class)
class TiketOfflineScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun ticket(status: TicketStatus) = DigitalTicket(
        id = "tkt-1",
        ticketCode = "000123",
        eventId = "evt-1",
        eventTitle = "Seminar Nasional AI Kampus",
        eventCategory = EventCategory.SEMINAR,
        eventDateTime = "4 Januari 2027 • 08:30 WIB",
        eventLocation = "Auditorium",
        organizer = "HMIF UII",
        participantId = "usr-1",
        participantName = "Peserta Demo",
        participantNim = "21523001",
        participantEmail = "21523001@students.uii.ac.id",
        status = status,
        qrPayload = "dvtr://v1/t/demo",
        registeredAt = "27 Desember 2026"
    )

    private fun show(state: TiketOfflineUiState) {
        composeRule.setContent { DeventraTheme { TiketOfflineScreen(uiState = state, onBackClick = {}) } }
    }

    @Test
    fun tiketAktifMenampilkanDataDanQr() {
        show(TiketOfflineUiState(tickets = listOf(ticket(TicketStatus.AKTIF)), isLoading = false))

        composeRule.onNodeWithText("Seminar Nasional AI Kampus").assertIsDisplayed()
        composeRule.onNodeWithText("Kode tiket #000123").assertIsDisplayed()
        composeRule.onNodeWithText("Tunjukkan QR ini ke panitia saat check-in").assertExists()
    }

    @Test
    fun tiketDibatalkanTidakMenampilkanQr() {
        show(TiketOfflineUiState(tickets = listOf(ticket(TicketStatus.DIBATALKAN)), isLoading = false))

        composeRule.onNodeWithText("Dibatalkan").assertIsDisplayed()
        composeRule.onNodeWithText("Tunjukkan QR ini ke panitia saat check-in").assertDoesNotExist()
    }

    @Test
    fun tanpaTiketMenampilkanPesanKosong() {
        show(TiketOfflineUiState(tickets = emptyList(), isLoading = false))

        composeRule.onNodeWithText("Belum ada tiket tersimpan").assertIsDisplayed()
    }
}
