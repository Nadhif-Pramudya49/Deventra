package com.deventra.feature.participant.home

import androidx.annotation.DrawableRes
import androidx.lifecycle.ViewModel
import com.deventra.R
import com.deventra.core.auth.NoSessionAccount
import com.deventra.core.di.DeventraServiceLocator
import com.deventra.core.state.UiLoadState
import com.deventra.data.model.DemoEventRepository
import com.deventra.data.model.EventCategory
import com.deventra.data.model.EventItem
import com.deventra.data.model.unreadCountFor
import com.deventra.data.repository.SessionRepository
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

data class BerandaUiState(
    val userName: String = NoSessionAccount.name,
    val userAvatarUrl: String? = null,
    @param:DrawableRes val userLocalAvatarRes: Int = R.drawable.avatar_ahmad_fauzan,
    val searchQuery: String = "",
    val selectedCategory: EventCategory = EventCategory.SEMUA,
    val categories: List<EventCategory> = DemoEventRepository.berandaCategories,
    val featuredEvent: EventItem? = DemoEventRepository.featuredEvent,
    val featuredBannerEvents: List<EventItem> =
        listOf(DemoEventRepository.featuredEvent) + DemoEventRepository.upcomingEvents.take(2),
    val upcomingEvents: List<EventItem> = DemoEventRepository.upcomingEvents,
    val popularEvents: List<EventItem> = DemoEventRepository.popularEvents,
    val recommendedEvents: List<EventItem> = DemoEventRepository.recommendedEvents,
    val unreadNotificationCount: Int = 0,
    val loadState: UiLoadState<Unit> = UiLoadState.Success(Unit)
) {
    val hasAnyVisibleEvents: Boolean
        get() = featuredEvent != null ||
            upcomingEvents.isNotEmpty() ||
            popularEvents.isNotEmpty() ||
            recommendedEvents.isNotEmpty()
}

class BerandaViewModel(
    private val sessionRepository: SessionRepository = DeventraServiceLocator.sessionRepository
) : ViewModel() {

    private val allFeatured = DemoEventRepository.featuredEvent
    private val allUpcoming = DemoEventRepository.upcomingEvents
    private val allPopular = DemoEventRepository.popularEvents
    private val allRecommended = DemoEventRepository.recommendedEvents
    private val defaultBannerEvents = listOf(allFeatured) + allUpcoming.take(2)

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val _uiState = MutableStateFlow(BerandaUiState())
    val uiState: StateFlow<BerandaUiState> = _uiState.asStateFlow()

    init {
        combine(
            sessionRepository.currentUser,
            sessionRepository.notifications
        ) { user, notifications ->
            val resolvedName = user?.name ?: NoSessionAccount.name
            val unreadCount = notifications.unreadCountFor(user?.id)
            _uiState.update { state ->
                state.copy(
                    userName = resolvedName,
                    userAvatarUrl = user?.avatarUrl,
                    userLocalAvatarRes = user?.localAvatarRes ?: R.drawable.avatar_ahmad_fauzan,
                    unreadNotificationCount = unreadCount,
                    loadState = UiLoadState.Success(Unit)
                )
            }
        }.launchIn(vmScope)

        sessionRepository.accountChanges
            .onEach { resetFilters() }
            .launchIn(vmScope)
    }

    override fun onCleared() {
        vmScope.cancel()
        super.onCleared()
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            applyFilter(state.copy(searchQuery = query))
        }
    }

    fun onCategorySelected(category: EventCategory) {
        _uiState.update { state ->
            applyFilter(state.copy(selectedCategory = category))
        }
    }

    fun resetFilters() {
        _uiState.update { state ->
            applyFilter(
                state.copy(
                    searchQuery = "",
                    selectedCategory = EventCategory.SEMUA
                )
            )
        }
    }

    private fun applyFilter(state: BerandaUiState): BerandaUiState {
        val query = state.searchQuery.trim().lowercase()
        val category = state.selectedCategory

        fun matches(event: EventItem): Boolean {
            val matchesCategory = category == EventCategory.SEMUA || event.category == category
            val matchesQuery = query.isEmpty() ||
                event.title.lowercase().contains(query) ||
                event.location.lowercase().contains(query) ||
                event.organizer.lowercase().contains(query)
            return matchesCategory && matchesQuery
        }

        return state.copy(
            featuredEvent = allFeatured.takeIf(::matches),
            featuredBannerEvents = defaultBannerEvents,
            upcomingEvents = allUpcoming.filter(::matches),
            popularEvents = allPopular.filter(::matches),
            recommendedEvents = allRecommended.filter(::matches)
        )
    }
}
