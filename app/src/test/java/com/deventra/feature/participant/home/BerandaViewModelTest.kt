package com.deventra.feature.participant.home

import com.deventra.data.model.DemoEventRepository
import com.deventra.data.model.EventCategory
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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
        assertNotNull(state.featuredEvent)
        assertEquals(3, state.featuredBannerEvents.size)
        assertEquals(55, state.upcomingEvents.size)
        assertTrue(state.upcomingEvents.any { it.title == "Ngaji bareng Gus Baha" })
        assertEquals(1, state.popularEvents.size)
        assertEquals(1, state.recommendedEvents.size)
        assertTrue(state.hasAnyVisibleEvents)
    }

    @Test
    fun categoryFilter_offersOnlyCategoriesWithUpcomingEvents() {
        val state = BerandaViewModel().uiState.value
        assertEquals(EventCategory.SEMUA, state.categories.first())
        assertEquals(EventCategory.SEMUA, state.selectedCategory)
        // Setiap pilihan selain "Semua" menghasilkan minimal satu acara, dan urutannya sama dengan Jelajahi.
        state.categories.drop(1).forEach { category ->
            assertTrue(category.name, state.upcomingEvents.any { it.category == category })
        }
        assertEquals(DemoEventRepository.exploreCategories.filter { it in state.categories }, state.categories)
    }

    @Test
    fun selectingCategory_filtersUpcomingEventsInPlace() {
        val viewModel = BerandaViewModel()
        val category = viewModel.uiState.value.categories[1]

        viewModel.onCategorySelected(category)
        val state = viewModel.uiState.value
        assertEquals(category, state.selectedCategory)
        assertTrue(state.filteredUpcomingEvents.isNotEmpty())
        assertTrue(state.filteredUpcomingEvents.all { it.category == category })
        // Bagian lain tidak ikut tersaring.
        assertEquals(55, state.upcomingEvents.size)

        viewModel.onCategorySelected(EventCategory.SEMUA)
        assertEquals(55, viewModel.uiState.value.filteredUpcomingEvents.size)
    }

    @Test
    fun disablingPersonalizedRecommendations_hidesAndRestoresRecommendedSection() {
        val viewModel = BerandaViewModel()
        assertEquals(1, viewModel.uiState.value.recommendedEvents.size)

        LocalSessionRepository.updatePrivacyPrefs(
            LocalSessionRepository.privacyPrefs.value.copy(personalizedRecommendations = false)
        )
        assertTrue(viewModel.uiState.value.recommendedEvents.isEmpty())
        assertEquals(55, viewModel.uiState.value.upcomingEvents.size)

        LocalSessionRepository.updatePrivacyPrefs(
            LocalSessionRepository.privacyPrefs.value.copy(personalizedRecommendations = true)
        )
        assertEquals(1, viewModel.uiState.value.recommendedEvents.size)
    }
}
