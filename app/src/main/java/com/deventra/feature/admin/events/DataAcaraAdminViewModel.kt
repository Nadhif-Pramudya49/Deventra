package com.deventra.feature.admin.events

import androidx.lifecycle.ViewModel
import com.deventra.data.model.EventCategory
import com.deventra.data.model.EventItem
import com.deventra.data.model.EventPublishStatus
import com.deventra.data.remote.EventsMerge
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.OrganizerEventRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

enum class DataAcaraStatusFilter(val label: String) {
    SEMUA("Semua Status"),
    DIPUBLIKASIKAN("Dipublikasikan"),
    MENUNGGU_TINJAUAN("Menunggu Tinjauan"),
    DITOLAK("Ditolak"),
    DRAF("Draf"),
    SELESAI("Selesai")
}

data class DataAcaraAdminUiState(
    val searchQuery: String = "",
    val selectedCategory: EventCategory = EventCategory.SEMUA,
    val selectedStatus: DataAcaraStatusFilter = DataAcaraStatusFilter.SEMUA,
    val events: List<EventItem> = emptyList(),
    val totalEvents: Int = 0,
    val publishedEvents: Int = 0,
    val pendingReviewEvents: Int = 0,
    val totalRegistrations: Int = 0
)

class DataAcaraAdminViewModel(
    private val organizerRepository: OrganizerEventRepository = LocalOrganizerEventRepository
) : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow(EventCategory.SEMUA)
    private val selectedStatus = MutableStateFlow(DataAcaraStatusFilter.SEMUA)

    private val _uiState = MutableStateFlow(DataAcaraAdminUiState())
    val uiState: StateFlow<DataAcaraAdminUiState> = _uiState.asStateFlow()

    init {
        vmScope.launch {
            combine(
                EventsMerge.liveEvents(organizerRepository),
                searchQuery,
                selectedCategory,
                selectedStatus
            ) { events, query, category, statusFilter ->
                val q = query.trim().lowercase()
                val filtered = events.filter { event ->
                    val matchCategory = category == EventCategory.SEMUA || event.category == category
                    val matchStatus = when (statusFilter) {
                        DataAcaraStatusFilter.SEMUA -> true
                        DataAcaraStatusFilter.DIPUBLIKASIKAN ->
                            event.publishStatus == EventPublishStatus.DIPUBLIKASIKAN
                        DataAcaraStatusFilter.MENUNGGU_TINJAUAN ->
                            event.publishStatus == EventPublishStatus.MENUNGGU_TINJAUAN
                        DataAcaraStatusFilter.DITOLAK ->
                            event.publishStatus == EventPublishStatus.DITOLAK
                        DataAcaraStatusFilter.DRAF ->
                            event.publishStatus == EventPublishStatus.DRAF
                        DataAcaraStatusFilter.SELESAI ->
                            event.publishStatus == EventPublishStatus.SELESAI || event.isCompleted
                    }
                    val matchQuery = q.isEmpty() ||
                        event.title.lowercase().contains(q) ||
                        event.organizer.lowercase().contains(q) ||
                        event.location.lowercase().contains(q)
                    matchCategory && matchStatus && matchQuery
                }

                DataAcaraAdminUiState(
                    searchQuery = query,
                    selectedCategory = category,
                    selectedStatus = statusFilter,
                    events = filtered,
                    totalEvents = events.size,
                    publishedEvents = events.count { it.publishStatus == EventPublishStatus.DIPUBLIKASIKAN },
                    pendingReviewEvents = events.count { it.publishStatus == EventPublishStatus.MENUNGGU_TINJAUAN },
                    totalRegistrations = events.sumOf { it.registeredCount }
                )
            }.collect { _uiState.value = it }
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onCategorySelected(category: EventCategory) {
        selectedCategory.value = category
    }

    fun onStatusSelected(status: DataAcaraStatusFilter) {
        selectedStatus.value = status
    }

    fun resetFilters() {
        searchQuery.value = ""
        selectedCategory.value = EventCategory.SEMUA
        selectedStatus.value = DataAcaraStatusFilter.SEMUA
    }

    override fun onCleared() {
        vmScope.cancel()
        super.onCleared()
    }
}
