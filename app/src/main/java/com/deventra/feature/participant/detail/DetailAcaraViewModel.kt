package com.deventra.feature.participant.detail

import androidx.lifecycle.ViewModel
import com.deventra.core.auth.NoSessionAccount
import com.deventra.data.model.DemoEventRepository
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.EventItem
import com.deventra.data.model.TicketStatus
import com.deventra.data.model.UserAccount
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import com.deventra.data.repository.RegistrationResult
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

data class DetailAcaraUiState(
    val event: EventItem = DemoEventRepository.featuredEvent,
    val participant: UserAccount = NoSessionAccount,
    val existingTicket: DigitalTicket? = null,
    val registrationError: String? = null,
    val confirmedTicket: DigitalTicket? = null
)

class DetailAcaraViewModel : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val selectedEventId = MutableStateFlow(DemoEventRepository.featuredEvent.id)

    private val _uiState = MutableStateFlow(DetailAcaraUiState())
    val uiState: StateFlow<DetailAcaraUiState> = _uiState.asStateFlow()

    init {
        combine(
            selectedEventId,
            ParticipantEventRepository.events,
            ParticipantEventRepository.tickets,
            LocalSessionRepository.currentUser
        ) { eventId, _, tickets, user ->
            val participant = user ?: NoSessionAccount
            val event = ParticipantEventRepository.getEventById(eventId)
                ?: DemoEventRepository.featuredEvent
            val activeTicket = tickets.firstOrNull { ticket ->
                ticket.eventId == event.id &&
                    ticket.participantId == participant.id &&
                    ticket.status != TicketStatus.DIBATALKAN
            }
            _uiState.update { state ->
                state.copy(
                    event = event,
                    participant = participant,
                    existingTicket = activeTicket
                )
            }
        }.launchIn(vmScope)

        LocalSessionRepository.accountChanges
            .onEach { clearRegistrationFeedback() }
            .launchIn(vmScope)
    }

    override fun onCleared() {
        vmScope.cancel()
        super.onCleared()
    }

    fun loadEvent(eventId: String) {
        selectedEventId.value = eventId
        _uiState.update { it.copy(registrationError = null, confirmedTicket = null) }
    }

    fun clearRegistrationFeedback() {
        _uiState.update { it.copy(registrationError = null, confirmedTicket = null) }
    }

    fun submitRegistration() {
        val currentState = _uiState.value
        val result = ParticipantEventRepository.registerForEvent(
            eventId = currentState.event.id,
            user = currentState.participant
        )
        when (result) {
            is RegistrationResult.Success -> {
                _uiState.update {
                    it.copy(
                        confirmedTicket = result.ticket,
                        existingTicket = result.ticket,
                        registrationError = null
                    )
                }
            }

            is RegistrationResult.AlreadyRegistered -> {
                _uiState.update {
                    it.copy(
                        existingTicket = result.existingTicket,
                        registrationError = result.message,
                        confirmedTicket = null
                    )
                }
            }

            is RegistrationResult.QuotaFull -> {
                _uiState.update {
                    it.copy(
                        registrationError = result.message,
                        confirmedTicket = null
                    )
                }
            }

            is RegistrationResult.Error -> {
                _uiState.update {
                    it.copy(
                        registrationError = result.message,
                        confirmedTicket = null
                    )
                }
            }
        }
    }
}
