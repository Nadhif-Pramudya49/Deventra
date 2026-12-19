package com.deventra.feature.participant.home

import com.deventra.data.model.EventCategory
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BerandaViewModelTest {

    @Before
    fun setup() {
        LocalSessionRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalSessionRepository.login("21523001@students.uii.ac.id", "deventra123")
    }

    @After
    fun tearDown() = LocalSessionRepository.resetToSeed()

    @Test
    fun initialState_loadsAllBerandaSections() {
        val viewModel = BerandaViewModel()
        val state = viewModel.uiState.value

        assertEquals("Ahmad Fauzan", state.userName)
        assertEquals(EventCategory.SEMUA, state.selectedCategory)
        assertNotNull(state.featuredEvent)
        assertEquals(5, state.upcomingEvents.size)
        assertTrue(state.upcomingEvents.any { it.title == "Ngaji bareng Gus Baha" })
        assertEquals(1, state.popularEvents.size)
        assertEquals(1, state.recommendedEvents.size)
        assertTrue(state.hasAnyVisibleEvents)
    }

    @Test
    fun selectingWorkshopCategory_filtersEventsCorrectly() {
        val viewModel = BerandaViewModel()
        viewModel.onCategorySelected(EventCategory.WORKSHOP)

        val state = viewModel.uiState.value
        assertEquals(EventCategory.WORKSHOP, state.selectedCategory)
        assertNull(state.featuredEvent)
        assertEquals(listOf("evt-upcoming-04"), state.upcomingEvents.map { it.id })
        assertEquals(1, state.popularEvents.size)
        assertEquals(1, state.recommendedEvents.size)
    }

    @Test
    fun searchingUnknownQuery_returnsEmptyStateAndResetRestoresAll() {
        val viewModel = BerandaViewModel()
        viewModel.onSearchQueryChange("kegiatan-tidak-ada-xyz")

        val emptyState = viewModel.uiState.value
        assertFalse(emptyState.hasAnyVisibleEvents)

        viewModel.resetFilters()
        val resetState = viewModel.uiState.value
        assertEquals("", resetState.searchQuery)
        assertEquals(EventCategory.SEMUA, resetState.selectedCategory)
        assertTrue(resetState.hasAnyVisibleEvents)
    }

    @Test
    fun selectingWorkshopOrEmptyCategory_keepsHeroBannerVisible() {
        val viewModel = BerandaViewModel()

        viewModel.onCategorySelected(EventCategory.WORKSHOP)
        assertEquals(3, viewModel.uiState.value.featuredBannerEvents.size)

        viewModel.onCategorySelected(EventCategory.SENI_BUDAYA)
        assertEquals(3, viewModel.uiState.value.featuredBannerEvents.size)
        assertFalse(viewModel.uiState.value.hasAnyVisibleEvents)
    }
}
