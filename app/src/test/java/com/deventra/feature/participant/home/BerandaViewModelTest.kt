package com.deventra.feature.participant.home

import com.deventra.data.model.DemoEventRepository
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
        assertEquals(5, state.upcomingEvents.size)
        assertTrue(state.upcomingEvents.any { it.title == "Ngaji bareng Gus Baha" })
        assertEquals(1, state.popularEvents.size)
        assertEquals(1, state.recommendedEvents.size)
        assertTrue(state.hasAnyVisibleEvents)
    }

    @Test
    fun categoryShortcuts_matchJelajahiFilters() {
        // Pintasan kategori membuka Jelajahi; setiap kategori harus tersedia sebagai filter di sana.
        assertEquals(DemoEventRepository.exploreCategories, BerandaViewModel().uiState.value.categories)
    }

    @Test
    fun disablingPersonalizedRecommendations_hidesAndRestoresRecommendedSection() {
        val viewModel = BerandaViewModel()
        assertEquals(1, viewModel.uiState.value.recommendedEvents.size)

        LocalSessionRepository.updatePrivacyPrefs(
            LocalSessionRepository.privacyPrefs.value.copy(personalizedRecommendations = false)
        )
        assertTrue(viewModel.uiState.value.recommendedEvents.isEmpty())
        assertEquals(5, viewModel.uiState.value.upcomingEvents.size)

        LocalSessionRepository.updatePrivacyPrefs(
            LocalSessionRepository.privacyPrefs.value.copy(personalizedRecommendations = true)
        )
        assertEquals(1, viewModel.uiState.value.recommendedEvents.size)
    }
}
