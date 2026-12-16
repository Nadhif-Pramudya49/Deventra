package com.deventra.feature.participant.detail

import androidx.lifecycle.ViewModel
import com.deventra.core.auth.NoSessionAccount
import com.deventra.core.di.DeventraServiceLocator
import com.deventra.core.state.AsyncActionState
import com.deventra.core.state.UiLoadState
import com.deventra.data.model.DemoEventRepository
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.EventItem
import com.deventra.data.model.TicketStatus
import com.deventra.data.model.UserAccount
import com.deventra.data.repository.ParticipantRepository
import com.deventra.data.repository.RegistrationResult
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

data class DetailAcaraUiState(
    val event: EventItem = DemoEventRepository.featuredEvent,
    val participant: UserAccount = NoSessionAccount,
    val existingTicket: DigitalTicket? = null,
    val registrationError: String? = null,
    val confirmedTicket: DigitalTicket? = null,
    val loadState: UiLoadState<EventItem> = UiLoadState.Success(DemoEventRepository.featuredEvent),
    val actionState: AsyncActionState = AsyncActionState()
)

class DetailAcaraViewModel(
    private val participantRepository: ParticipantRepository = DeventraServiceLocator.participantRepository,
    private val sessionRepository: SessionRepository = DeventraServiceLocator.sessionRepository
) : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val selectedEventId = MutableStateFlow(DemoEventRepository.featuredEvent.id)

    private val _uiState = MutableStateFlow(DetailAcaraUiState())
    val uiState: StateFlow<DetailAcaraUiState> = _uiState.asStateFlow()

    init {
        combine(
            selectedEventId,
            participantRepository.events,
            participantRepository.tickets,
            sessionRepository.currentUser
        ) { eventId, _, tickets, user ->
            val participant = user ?: NoSessionAccount
            val event = participantRepository.getEventById(eventId)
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
                    existingTicket = activeTicket,
                    loadState = UiLoadState.Success(event)
                )
            }
        }.launchIn(vmScope)

        sessionRepository.accountChanges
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
        _uiState.update {
            it.copy(
                registrationError = null,
                confirmedTicket = null,
                actionState = AsyncActionState()
            )
        }
    }

    fun submitRegistration() {
        val currentState = _uiState.value
        _uiState.update { it.copy(actionState = AsyncActionState(isSubmitting = true)) }
        val result = participantRepository.registerForEvent(
            eventId = currentState.event.id,
            user = currentState.participant
        )
        when (result) {
            is RegistrationResult.Success -> {
                _uiState.update {
                    it.copy(
                        confirmedTicket = result.ticket,
                        existingTicket = result.ticket,
                        registrationError = null,
                        actionState = AsyncActionState(successMessage = "Tiket digital diterbitkan.")
                    )
                }
            }

            is RegistrationResult.AlreadyRegistered -> {
                _uiState.update {
                    it.copy(
                        existingTicket = result.existingTicket,
                        registrationError = result.message,
                        confirmedTicket = null,
                        actionState = AsyncActionState(errorMessage = result.message)
                    )
                }
            }

            is RegistrationResult.QuotaFull -> {
                _uiState.update {
                    it.copy(
                        registrationError = result.message,
                        confirmedTicket = null,
                        actionState = AsyncActionState(errorMessage = result.message)
                    )
                }
            }

            is RegistrationResult.Error -> {
                _uiState.update {
                    it.copy(
                        registrationError = result.message,
                        confirmedTicket = null,
                        actionState = AsyncActionState(errorMessage = result.message)
                    )
                }
            }
        }
    }
}
