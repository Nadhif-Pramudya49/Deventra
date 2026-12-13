package com.deventra.feature.organizer.events

import androidx.lifecycle.ViewModel
import com.deventra.data.model.EventItem
import com.deventra.data.model.EventPublishStatus
import com.deventra.data.model.UserAccount
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.OrganizerEventRepository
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

enum class OrganizerEventFilter(val label: String) {
    SEMUA("Semua"),
    DRAF("Draf"),
    MENUNGGU_TINJAUAN("Menunggu Tinjauan"),
    DIPUBLIKASIKAN("Dipublikasikan"),
    SELESAI("Selesai")
}

data class AcaraSayaUiState(
    val searchQuery: String = "",
    val selectedFilter: OrganizerEventFilter = OrganizerEventFilter.SEMUA,
    val events: List<EventItem> = emptyList(),
    val totalOwnedCount: Int = 0
)

class AcaraSayaViewModel(
    private val repository: OrganizerEventRepository = LocalOrganizerEventRepository
) : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val _uiState = MutableStateFlow(AcaraSayaUiState())
    val uiState: StateFlow<AcaraSayaUiState> = _uiState.asStateFlow()

    private var cachedOwnedEvents: List<EventItem> = emptyList()

    init {
        combine(
            LocalSessionRepository.currentUser,
            repository.managedEvents,
            ParticipantEventRepository.events
        ) { user, _, _ ->
            cachedOwnedEvents = user?.let { repository.getEventsForOrganizer(it.id) }.orEmpty()
            _uiState.update { state ->
                applyFilter(
                    state.copy(totalOwnedCount = cachedOwnedEvents.size),
                    cachedOwnedEvents
                )
            }
        }.launchIn(vmScope)

        LocalSessionRepository.accountChanges
            .onEach { resetFilters() }
            .launchIn(vmScope)
    }

    override fun onCleared() {
        vmScope.cancel()
        super.onCleared()
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            applyFilter(state.copy(searchQuery = query), cachedOwnedEvents)
        }
    }

    fun onFilterSelected(filter: OrganizerEventFilter) {
        _uiState.update { state ->
            applyFilter(state.copy(selectedFilter = filter), cachedOwnedEvents)
        }
    }

    fun resetFilters() {
        _uiState.update { state ->
            applyFilter(
                state.copy(searchQuery = "", selectedFilter = OrganizerEventFilter.SEMUA),
                cachedOwnedEvents
            )
        }
    }

    private fun applyFilter(state: AcaraSayaUiState, source: List<EventItem>): AcaraSayaUiState {
        val query = state.searchQuery.trim().lowercase()
        val filtered = source.filter { event ->
            val matchesQuery = query.isEmpty() ||
                event.title.lowercase().contains(query) ||
                event.location.lowercase().contains(query) ||
                event.category.label.lowercase().contains(query)

            val matchesFilter = when (state.selectedFilter) {
                OrganizerEventFilter.SEMUA -> true
                OrganizerEventFilter.DRAF -> event.publishStatus == EventPublishStatus.DRAF
                OrganizerEventFilter.MENUNGGU_TINJAUAN -> event.publishStatus == EventPublishStatus.MENUNGGU_TINJAUAN
                OrganizerEventFilter.DIPUBLIKASIKAN -> event.publishStatus == EventPublishStatus.DIPUBLIKASIKAN
                OrganizerEventFilter.SELESAI -> event.publishStatus == EventPublishStatus.SELESAI || event.isCompleted
            }
            matchesQuery && matchesFilter
        }
        return state.copy(events = filtered)
    }
}
