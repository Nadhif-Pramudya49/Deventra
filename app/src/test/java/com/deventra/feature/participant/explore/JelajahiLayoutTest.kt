package com.deventra.feature.participant.explore

import com.deventra.data.local.preferences.ExploreLayout
import com.deventra.data.local.preferences.InMemoryUiPreferences
import com.deventra.data.model.EventCategory
import com.deventra.data.repository.LocalSessionRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

class JelajahiLayoutTest {

    @After
    fun tearDown() {
        LocalSessionRepository.logout()
    }

    @Test
    fun tampilanAwalMengikutiPreferensiTersimpan() {
        val vm = JelajahiViewModel(InMemoryUiPreferences(initial = ExploreLayout.GRID))
        assertEquals(ExploreLayout.GRID, vm.uiState.value.layout)
    }

    @Test
    fun gantiTampilanMemperbaruiStateDanMenyimpanPreferensi() {
        val prefs = InMemoryUiPreferences()
        val vm = JelajahiViewModel(prefs)
        assertEquals(ExploreLayout.LIST, vm.uiState.value.layout)

        vm.onLayoutChange(ExploreLayout.GRID)

        assertEquals(ExploreLayout.GRID, vm.uiState.value.layout)
        assertEquals(ExploreLayout.GRID, prefs.exploreLayout.value)
    }

    @Test
    fun aturUlangFilterTidakMengubahTampilan() {
        val vm = JelajahiViewModel(InMemoryUiPreferences())
        vm.onLayoutChange(ExploreLayout.GRID)
        vm.onCategorySelected(EventCategory.SEMINAR)

        vm.resetFilters()

        assertEquals(EventCategory.SEMUA, vm.uiState.value.selectedCategory)
        assertEquals(ExploreLayout.GRID, vm.uiState.value.layout)
    }
}
