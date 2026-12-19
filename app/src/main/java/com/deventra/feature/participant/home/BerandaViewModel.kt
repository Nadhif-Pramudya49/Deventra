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
import com.deventra.data.repository.ParticipantEventRepository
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
    /** Pintasan kategori (sama dengan filter Jelajahi): mengetuknya membuka Jelajahi dengan kategori tersebut. */
    val categories: List<EventCategory> = DemoEventRepository.exploreCategories,
    val featuredEvent: EventItem? = DemoEventRepository.featuredEvent,
    val featuredBannerEvents: List<EventItem> =
        listOf(DemoEventRepository.featuredEvent) + DemoEventRepository.upcomingEvents.take(2),
    val upcomingEvents: List<EventItem> = DemoEventRepository.upcomingEvents,
    val popularEvents: List<EventItem> = DemoEventRepository.popularEvents,
    /** Kosong bila pengguna mematikan "Rekomendasi Acara Personal" di Pengaturan Privasi. */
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

/**
 * Beranda hanya menyajikan sorotan acara. Pencarian dan filter dipusatkan di Jelajahi agar tidak
 * ada dua tempat pencarian dengan hasil berbeda.
 */
class BerandaViewModel(
    private val sessionRepository: SessionRepository = DeventraServiceLocator.sessionRepository
) : ViewModel() {

    // Isi bagian mengikuti katalog terkini: perubahan panitia dan moderasi admin langsung terlihat.
    private var catalog: List<EventItem> = ParticipantEventRepository.events.value
    private var showRecommendations: Boolean = sessionRepository.privacyPrefs.value.personalizedRecommendations
    private val seedIds = DemoEventRepository.allActiveEvents.map { it.id }.toSet()

    private fun live(seed: List<EventItem>): List<EventItem> =
        seed.mapNotNull { item -> catalog.firstOrNull { it.id == item.id } }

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

        ParticipantEventRepository.events
            .onEach { events ->
                catalog = events
                _uiState.update(::applyCatalog)
            }
            .launchIn(vmScope)

        sessionRepository.privacyPrefs
            .onEach { prefs ->
                showRecommendations = prefs.personalizedRecommendations
                _uiState.update(::applyCatalog)
            }
            .launchIn(vmScope)
    }

    override fun onCleared() {
        vmScope.cancel()
        super.onCleared()
    }

    private fun applyCatalog(state: BerandaUiState): BerandaUiState {
        val featured = live(listOf(DemoEventRepository.featuredEvent))
        val upcoming = live(DemoEventRepository.upcomingEvents)
        // Acara baru dari panitia yang sudah disetujui admin.
        val newlyPublished = catalog.filterNot { it.id in seedIds }
        return state.copy(
            featuredEvent = featured.firstOrNull(),
            featuredBannerEvents = featured + upcoming.take(2),
            upcomingEvents = upcoming + newlyPublished,
            popularEvents = live(DemoEventRepository.popularEvents),
            recommendedEvents = if (showRecommendations) live(DemoEventRepository.recommendedEvents) else emptyList()
        )
    }
}
