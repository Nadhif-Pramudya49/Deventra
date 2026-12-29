package com.deventra

import com.deventra.core.auth.DemoAccounts
import com.deventra.core.time.EventDeadlineValidator
import com.deventra.data.model.EventDateFilter
import com.deventra.data.model.EventItem
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import com.deventra.data.repository.RegistrationResult
import com.deventra.feature.admin.events.DataAcaraAdminViewModel
import com.deventra.feature.organizer.events.AcaraSayaViewModel
import com.deventra.feature.organizer.events.BuatAcaraViewModel
import com.deventra.feature.participant.home.BerandaViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Calendar

/** Acara yang sama harus tampil sama bagi Peserta, Panitia, dan Admin. */
class CrossRoleEventSyncTest {

    private val uiiEventIds = listOf("evt-upcoming-03", "evt-upcoming-04", "evt-upcoming-05")

    @Before
    fun reset() {
        LocalSessionRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalOrganizerEventRepository.resetToSeed()
        LocalAdminRepository.resetToSeed()
    }

    @After
    fun tearDown() = reset()

    private fun loginPanitia() = LocalSessionRepository.login(DemoAccounts.panitiaTerverifikasi.email, "panitia123")

    private fun millis(year: Int, month: Int, day: Int) =
        Calendar.getInstance().apply { clear(); set(year, month, day, 10, 0) }.timeInMillis

    @Test
    fun `acara UII dan poster forum sama di ketiga role`() {
        loginPanitia()
        val panitia = AcaraSayaViewModel().uiState.value.events.associateBy { it.id }
        val admin = DataAcaraAdminViewModel().uiState.value.events.associateBy { it.id }
        val peserta = BerandaViewModel().uiState.value.upcomingEvents.associateBy { it.id }

        uiiEventIds.forEach { id ->
            assertEquals(peserta.getValue(id), panitia.getValue(id))
            assertEquals(peserta.getValue(id), admin.getValue(id))
        }
        assertEquals(R.drawable.poster_leadership_academy, peserta.getValue("evt-upcoming-01").localImageRes)
        assertEquals(R.drawable.poster_leadership_academy, admin.getValue("evt-upcoming-01").localImageRes)
        assertEquals(R.drawable.poster_leadership_academy, panitia.getValue("evt-past-03").localImageRes)
    }

    @Test
    fun `pendaftaran peserta menambah jumlah di panitia dan admin`() {
        val admin = DataAcaraAdminViewModel()
        val beranda = BerandaViewModel()
        val peserta = LocalSessionRepository.findUserById("usr-peserta-01")!!
        // Acara demo bertanggal relatif (hari ini, batas daftar 23:59) agar test tidak kedaluwarsa.
        val eventId = "evt-upcoming-02"
        fun List<EventItem>.count() = first { it.id == eventId }.registeredCount
        val before = admin.uiState.value.events.count()
        assertEquals(before, beranda.uiState.value.upcomingEvents.count())

        assertTrue(ParticipantEventRepository.registerForEvent(eventId, peserta) is RegistrationResult.Success)

        assertEquals(before + 1, beranda.uiState.value.upcomingEvents.count())
        assertEquals(before + 1, admin.uiState.value.events.count())
        assertEquals(before + 1, LocalOrganizerEventRepository.getEventsForOrganizer("usr-panitia-other").count())
    }

    @Test
    fun `perubahan panitia dan penarikan admin langsung terlihat di beranda`() {
        loginPanitia()
        val beranda = BerandaViewModel()
        val form = BuatAcaraViewModel()
        form.loadForEdit("evt-upcoming-05")
        assertEquals("15:00 WIB", form.uiState.value.endTime)
        // Batas pendaftaran H-1 harus diterima walau acaranya lebih dari dua minggu lagi.
        form.onDeadlineDatePicked(millis(2027, Calendar.JANUARY, 6))
        form.onTitleChange("Informatics Expo Vol. 2 (Revisi)")
        form.submit(publishDirectly = true) {}

        assertNull(form.uiState.value.deadlineError)
        fun expo() = beranda.uiState.value.upcomingEvents.firstOrNull { it.id == "evt-upcoming-05" }
        assertEquals("Informatics Expo Vol. 2 (Revisi)", expo()?.title)

        LocalSessionRepository.login(DemoAccounts.admin.email, "admin123")
        LocalAdminRepository.rejectEvent("evt-upcoming-05", "Jadwal bentrok.", LocalSessionRepository.currentUser.value)
            .getOrThrow()
        assertNull(expo())
    }

    @Test
    fun `acara yang baru disetujui admin muncul di beranda`() {
        val beranda = BerandaViewModel()
        LocalSessionRepository.login(DemoAccounts.admin.email, "admin123")
        LocalAdminRepository.approveEvent("evt-org-review-01", "Oke", LocalSessionRepository.currentUser.value).getOrThrow()
        assertTrue(beranda.uiState.value.upcomingEvents.any { it.id == "evt-org-review-01" })
    }

    @Test
    fun `filter tanggal mengikuti jadwal acara`() {
        val expo = ParticipantEventRepository.getEventById("evt-upcoming-05")!!
        fun matches(filter: EventDateFilter, now: Long) = EventDeadlineValidator.matchesDateFilter(expo, filter, now)

        val december = millis(2026, Calendar.DECEMBER, 19)
        assertFalse(matches(EventDateFilter.BULAN_INI, december))
        assertTrue(matches(EventDateFilter.SEMUA, december))
        val january = millis(2027, Calendar.JANUARY, 2)
        assertTrue(matches(EventDateFilter.BULAN_INI, january))
        assertTrue(matches(EventDateFilter.MINGGU_INI, january))
        assertFalse(matches(EventDateFilter.HARI_INI, january))
        assertTrue(matches(EventDateFilter.HARI_INI, millis(2027, Calendar.JANUARY, 7)))
    }
}
