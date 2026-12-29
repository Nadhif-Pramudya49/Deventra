package com.deventra.feature.participant.explore

import androidx.lifecycle.ViewModel
import com.deventra.core.di.DeventraServiceLocator
import com.deventra.core.time.EventDeadlineValidator
import com.deventra.data.model.DemoEventRepository
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.EventBenefit
import com.deventra.data.model.EventCategory
import com.deventra.data.model.EventDateFilter
import com.deventra.data.model.EventItem
import com.deventra.data.model.TicketStatus
import com.deventra.data.model.unreadCountFor
import com.deventra.data.local.preferences.ExploreLayout
import com.deventra.data.local.preferences.UiPreferencesStore
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JelajahiUiState(
    val searchQuery: String = "",
    val selectedCategory: EventCategory = EventCategory.SEMUA,
    val selectedDateFilter: EventDateFilter = EventDateFilter.SEMUA,
    val selectedLocation: String = "Semua Lokasi",
    val selectedBenefit: EventBenefit? = null,
    val categories: List<EventCategory> = DemoEventRepository.exploreCategories,
    val locationOptions: List<String> = DemoEventRepository.exploreLocationFilters,
    val events: List<EventItem> = DemoEventRepository.allActiveEvents,
    val totalActiveCount: Int = DemoEventRepository.allActiveEvents.size,
    val registeredEventIds: Set<String> = emptySet(),
    val unreadNotificationCount: Int = 0,
    val shouldFocusSearch: Boolean = false,
    /** Daftar (1 kolom) atau Grid (2 kolom); diingat di DataStore. */
    val layout: ExploreLayout = ExploreLayout.LIST
)

class JelajahiViewModel(
    private val uiPreferences: UiPreferencesStore = DeventraServiceLocator.uiPreferences
) : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val _uiState = MutableStateFlow(JelajahiUiState())
    val uiState: StateFlow<JelajahiUiState> = _uiState.asStateFlow()

    private var latestEvents: List<EventItem> = DemoEventRepository.allActiveEvents

    init {
        combine(
            ParticipantEventRepository.events,
            ParticipantEventRepository.tickets,
            LocalSessionRepository.currentUser,
            LocalSessionRepository.notifications
        ) { events, tickets, user, notifications ->
            latestEvents = events
            val registeredIds = tickets
                .filter { user != null && it.participantId == user.id && it.status != TicketStatus.DIBATALKAN }
                .map { it.eventId }
                .toSet()
            val unreadCount = notifications.unreadCountFor(user?.id)
            _uiState.update { state ->
                applyFilter(
                    state.copy(
                        totalActiveCount = events.size,
                        registeredEventIds = registeredIds,
                        unreadNotificationCount = unreadCount
                    ),
                    events
                )
            }
        }.launchIn(vmScope)

        LocalSessionRepository.accountChanges
            .onEach { resetFilters() }
            .launchIn(vmScope)

        uiPreferences.exploreLayout
            .onEach { layout -> _uiState.update { it.copy(layout = layout) } }
            .launchIn(vmScope)
    }

    override fun onCleared() {
        vmScope.cancel()
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            applyFilter(state.copy(searchQuery = query), latestEvents)
        }
    }

    fun onCategorySelected(category: EventCategory) {
        _uiState.update { state ->
            applyFilter(state.copy(selectedCategory = category), latestEvents)
        }
    }

    fun onDateFilterSelected(dateLabel: String) {
        val filter = EventDateFilter.entries.firstOrNull { it.label == dateLabel }
            ?: EventDateFilter.SEMUA
        _uiState.update { state ->
            applyFilter(state.copy(selectedDateFilter = filter), latestEvents)
        }
    }

    fun onLocationSelected(location: String) {
        _uiState.update { state ->
            applyFilter(state.copy(selectedLocation = location), latestEvents)
        }
    }

    fun onBenefitSelected(benefit: EventBenefit?) {
        _uiState.update { state ->
            val next = if (benefit != null && state.selectedBenefit == benefit) null else benefit
            applyFilter(state.copy(selectedBenefit = next), latestEvents)
        }
    }

    /** Ganti tampilan Daftar/Grid; langsung tampil, lalu disimpan agar tetap dipakai saat aplikasi dibuka lagi. */
    fun onLayoutChange(layout: ExploreLayout) {
        if (_uiState.value.layout == layout) return
        _uiState.update { it.copy(layout = layout) }
        vmScope.launch { uiPreferences.setExploreLayout(layout) }
    }

    fun requestSearchFocus() {
        _uiState.update { it.copy(shouldFocusSearch = true) }
    }

    fun consumeSearchFocus() {
        _uiState.update { it.copy(shouldFocusSearch = false) }
    }

    fun resetFilters() {
        _uiState.update { state ->
            applyFilter(
                state.copy(
                    searchQuery = "",
                    selectedCategory = EventCategory.SEMUA,
                    selectedDateFilter = EventDateFilter.SEMUA,
                    selectedLocation = "Semua Lokasi",
                    selectedBenefit = null,
                    shouldFocusSearch = false
                ),
                latestEvents
            )
        }
    }

    private fun applyFilter(state: JelajahiUiState, source: List<EventItem>): JelajahiUiState {
        val query = state.searchQuery.trim().lowercase()
        val filtered = source.filter { event ->
            val matchesQuery = query.isEmpty() ||
                event.title.lowercase().contains(query) ||
                event.organizer.lowercase().contains(query) ||
                event.location.lowercase().contains(query) ||
                event.category.label.lowercase().contains(query)

            val matchesCategory = state.selectedCategory == EventCategory.SEMUA ||
                event.category == state.selectedCategory

            val matchesDate = EventDeadlineValidator.matchesDateFilter(event, state.selectedDateFilter)

            val matchesLocation = state.selectedLocation == "Semua Lokasi" ||
                event.locationArea.equals(state.selectedLocation, ignoreCase = true) ||
                event.location.contains(state.selectedLocation, ignoreCase = true)

            val matchesBenefit = state.selectedBenefit == null ||
                event.benefits.contains(state.selectedBenefit)

            matchesQuery && matchesCategory && matchesDate && matchesLocation && matchesBenefit
        }
        return state.copy(events = filtered)
    }
}
