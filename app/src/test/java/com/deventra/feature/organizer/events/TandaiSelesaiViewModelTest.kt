package com.deventra.feature.organizer.events

import com.deventra.data.model.EventPublishStatus
import com.deventra.data.model.UserRole
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TandaiSelesaiViewModelTest {

    @Before
    fun reset() {
        LocalSessionRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalOrganizerEventRepository.resetToSeed()
        LocalAdminRepository.resetToSeed()
        LocalSessionRepository.login("panitia.fti@students.uii.ac.id", "panitia123")
    }

    private fun publishedEventOfPanitia() = LocalOrganizerEventRepository
        .getEventsForOrganizer("usr-panitia-01")
        .first { it.publishStatus == EventPublishStatus.DIPUBLIKASIKAN }

    @Test
    fun `acara yang belum tiba menampilkan tanggal mulai bisa ditandai selesai`() {
        val event = publishedEventOfPanitia()
        val vm = DetailPengelolaanAcaraViewModel(nowMillis = { 0L })
        vm.loadEvent(event.id)

        val state = vm.uiState.value
        assertTrue(state.canMarkCompleted)
        assertFalse(state.isCompletionOpen)
        assertEquals(event.dateTime.substringBefore("•").trim(), state.completionOpensOn)
        assertFalse("panitia demo masih punya acara lain", state.completionEndsOrganizerTerm)
    }

    @Test
    fun `menandai selesai mengubah status dan menyembunyikan tombol`() {
        val event = publishedEventOfPanitia()
        val vm = DetailPengelolaanAcaraViewModel(nowMillis = { Long.MAX_VALUE / 2 })
        vm.loadEvent(event.id)
        assertTrue(vm.uiState.value.isCompletionOpen)

        var outcome: Result<*>? = null
        vm.markEventCompleted { outcome = it }

        assertNotNull(outcome)
        assertTrue(outcome!!.isSuccess)
        assertEquals(EventPublishStatus.SELESAI, vm.uiState.value.event.publishStatus)
        assertFalse(vm.uiState.value.canMarkCompleted)
        assertEquals(UserRole.PANITIA, LocalSessionRepository.currentUser.value?.role)
    }
}
