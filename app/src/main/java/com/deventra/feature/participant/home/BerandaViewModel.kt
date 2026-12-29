package com.deventra.feature.participant.home

import androidx.annotation.DrawableRes
import androidx.lifecycle.ViewModel
import com.deventra.R
import com.deventra.core.auth.NoSessionAccount
import com.deventra.core.auth.RoleAccessManager
import com.deventra.core.di.DeventraServiceLocator
import com.deventra.core.state.UiLoadState
import com.deventra.data.model.DemoEventRepository
import com.deventra.data.model.DemoUpcomingEvents
import com.deventra.data.model.EventCategory
import com.deventra.data.model.EventItem
import com.deventra.data.model.OrganizationAdminStatus
import com.deventra.data.model.OrganizerVerificationStatus
import com.deventra.data.model.unreadCountFor
import com.deventra.data.repository.LocalOrganizationRepository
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

enum class BerandaOrganizerPillState {
    HIDDEN,
    PENDING_VERIFICATION,
    VERIFIED
}

data class BerandaUiState(
    val userName: String = NoSessionAccount.name,
    val userAvatarUrl: String? = null,
    @param:DrawableRes val userLocalAvatarRes: Int = R.drawable.avatar_ahmad_fauzan,
    /**
     * Filter "Acara Mendatang": "Semua" ditambah kategori yang memang punya acara mendatang, agar tidak
     * ada pilihan yang hasilnya kosong.
     */
    val categories: List<EventCategory> = upcomingCategoriesOf(berandaUpcomingSeed),
    val selectedCategory: EventCategory = EventCategory.SEMUA,
    val featuredEvent: EventItem? = DemoEventRepository.featuredEvent,
    val featuredBannerEvents: List<EventItem> =
        listOf(DemoEventRepository.featuredEvent) + DemoEventRepository.upcomingEvents.take(2),
    val upcomingEvents: List<EventItem> = berandaUpcomingSeed,
    val popularEvents: List<EventItem> = DemoEventRepository.popularEvents,
    /** Kosong bila pengguna mematikan "Rekomendasi Acara Personal" di Pengaturan Privasi. */
    val recommendedEvents: List<EventItem> = DemoEventRepository.recommendedEvents,
    val unreadNotificationCount: Int = 0,
    val organizerPillState: BerandaOrganizerPillState = BerandaOrganizerPillState.HIDDEN,
    val loadState: UiLoadState<Unit> = UiLoadState.Success(Unit)
) {
    /** Acara mendatang sesuai kategori terpilih. */
    val filteredUpcomingEvents: List<EventItem>
        get() = if (selectedCategory == EventCategory.SEMUA) {
            upcomingEvents
        } else {
            upcomingEvents.filter { it.category == selectedCategory }
        }

    val hasAnyVisibleEvents: Boolean
        get() = featuredEvent != null ||
            upcomingEvents.isNotEmpty() ||
            popularEvents.isNotEmpty() ||
            recommendedEvents.isNotEmpty()
}

/** Isi awal "Acara Mendatang": acara sorotan hari ini, lalu 50 acara demo mulai besok (urut tanggal). */
internal val berandaUpcomingSeed: List<EventItem>
    get() = DemoEventRepository.upcomingEvents + DemoUpcomingEvents.events

/** "Semua" ditambah kategori yang muncul di [events], mengikuti urutan filter Jelajahi. */
internal fun upcomingCategoriesOf(events: List<EventItem>): List<EventCategory> {
    val present = events.map { it.category }.toSet()
    return DemoEventRepository.exploreCategories.filter { it == EventCategory.SEMUA || it in present }
}

/**
 * Beranda hanya menyajikan sorotan acara. Chip kategori menyaring "Acara Mendatang" langsung di
 * tempat; pencarian dan filter lengkap (tanggal, lokasi) tetap di Jelajahi.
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
            sessionRepository.notifications,
            LocalOrganizationRepository.tenures,
            LocalOrganizationRepository.requests
        ) { user, notifications, tenures, requests ->
            val resolvedName = user?.name ?: NoSessionAccount.name
            val unreadCount = notifications.unreadCountFor(user?.id)
            val pillState = when {
                user == null -> BerandaOrganizerPillState.HIDDEN
                RoleAccessManager.canSwitchToOrganizerMode(user) -> BerandaOrganizerPillState.VERIFIED
                user.organizerStatus == OrganizerVerificationStatus.MENUNGGU ||
                    requests.any {
                        it.applicantUserId == user.id && it.status == OrganizerVerificationStatus.MENUNGGU
                    } ||
                    tenures.any {
                        it.userId == user.id && it.status == OrganizationAdminStatus.MENUNGGU_VERIFIKASI
                    } -> BerandaOrganizerPillState.PENDING_VERIFICATION
                else -> BerandaOrganizerPillState.HIDDEN
            }
            _uiState.update { state ->
                state.copy(
                    userName = resolvedName,
                    userAvatarUrl = user?.avatarUrl,
                    userLocalAvatarRes = user?.localAvatarRes ?: R.drawable.avatar_ahmad_fauzan,
                    unreadNotificationCount = unreadCount,
                    organizerPillState = pillState,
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

    /** Menyaring "Acara Mendatang" tanpa berpindah halaman. */
    fun onCategorySelected(category: EventCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    override fun onCleared() {
        vmScope.cancel()
    }

    private fun applyCatalog(state: BerandaUiState): BerandaUiState {
        val featured = live(listOf(DemoEventRepository.featuredEvent))
        val upcoming = live(berandaUpcomingSeed)
        // Acara baru dari panitia yang sudah disetujui admin.
        val newlyPublished = catalog.filterNot { it.id in seedIds }
        val allUpcoming = upcoming + newlyPublished
        val categories = upcomingCategoriesOf(allUpcoming)
        return state.copy(
            featuredEvent = featured.firstOrNull(),
            featuredBannerEvents = featured + upcoming.take(2),
            upcomingEvents = allUpcoming,
            categories = categories,
            // Kategori terpilih hilang (mis. acaranya dihapus panitia): kembali ke Semua.
            selectedCategory = state.selectedCategory.takeIf { it in categories } ?: EventCategory.SEMUA,
            popularEvents = live(DemoEventRepository.popularEvents),
            recommendedEvents = if (showRecommendations) live(DemoEventRepository.recommendedEvents) else emptyList()
        )
    }
}
