package com.deventra.feature.participant.tickets

import androidx.lifecycle.ViewModel
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.unreadCountFor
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

data class TiketUiState(
    val selectedTab: Int = 0,
    val upcomingTickets: List<DigitalTicket> = emptyList(),
    val completedTickets: List<DigitalTicket> = emptyList(),
    val unreadNotificationCount: Int = 0,
    val feedbackMessage: String? = null
)

class TiketViewModel : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val _uiState = MutableStateFlow(TiketUiState())
    val uiState: StateFlow<TiketUiState> = _uiState.asStateFlow()

    init {
        combine(
            ParticipantEventRepository.tickets,
            LocalSessionRepository.currentUser,
            LocalSessionRepository.notifications
        ) { allTickets, user, notifications ->
            val userTickets = if (user == null) {
                emptyList()
            } else {
                allTickets.filter { it.participantId == user.id }
            }
            val unreadCount = notifications.unreadCountFor(user?.id)
            _uiState.update { state ->
                state.copy(
                    upcomingTickets = userTickets.filter { !it.isEventCompleted },
                    completedTickets = userTickets.filter { it.isEventCompleted },
                    unreadNotificationCount = unreadCount
                )
            }
        }.launchIn(vmScope)

        LocalSessionRepository.accountChanges
            .onEach { _uiState.update { it.copy(selectedTab = 0, feedbackMessage = null) } }
            .launchIn(vmScope)
    }

    override fun onCleared() {
        vmScope.cancel()
        super.onCleared()
    }

    private fun activeUserId(): String? = LocalSessionRepository.currentUser.value?.id

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index.coerceIn(0, 1)) }
    }

    fun findTicket(ticketId: String): DigitalTicket? {
        return ParticipantEventRepository.findOwnedTicket(ticketId, activeUserId())
    }

    fun cancelTicket(ticketId: String) {
        val cancelled = ParticipantEventRepository.cancelTicket(ticketId, activeUserId())
        _uiState.update {
            it.copy(
                feedbackMessage = if (cancelled) {
                    "Pendaftaran berhasil dibatalkan dan kuota dikembalikan."
                } else {
                    "Tiket ini tidak dapat dibatalkan."
                }
            )
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}
