package com.deventra.feature.organizer.checkin

import androidx.lifecycle.ViewModel
import com.deventra.core.auth.NoSessionAccount
import com.deventra.data.model.CheckInValidationResult
import com.deventra.data.model.DemoEventRepository
import com.deventra.data.model.EventItem
import com.deventra.data.model.TicketStatus
import com.deventra.data.remote.DeventraBackend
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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CheckInUiState(
    val activeEvent: EventItem = DemoEventRepository.featuredEvent,
    val checkedInCount: Int = 0,
    val registeredCount: Int = 0,
    val isTorchEnabled: Boolean = false,
    val lastResult: CheckInValidationResult? = null
)

class CheckInViewModel(
    private val repository: OrganizerEventRepository = LocalOrganizerEventRepository,
    private val isOnline: () -> Boolean = { DeventraBackend.isOnline },
    private val refreshFromServer: suspend () -> Boolean = { DeventraBackend.refreshNow() },
    /** Scope pemuatan ulang; bawaan: scope aplikasi (main thread), agar data diubah dari satu thread. */
    private val refreshScope: CoroutineScope? = null
) : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val targetEventId = MutableStateFlow(DemoEventRepository.featuredEvent.id)
    private val _uiState = MutableStateFlow(CheckInUiState())
    val uiState: StateFlow<CheckInUiState> = _uiState.asStateFlow()

    init {
        combine(
            targetEventId,
            repository.managedEvents,
            ParticipantEventRepository.tickets,
            repository.lastCheckInResult,
            LocalSessionRepository.currentUser
        ) { eventId, _, _, lastValidation, user ->
            val event = repository.getEventById(eventId) ?: DemoEventRepository.featuredEvent
            val attendees = repository.getAttendeesForEvent(event.id)
            _uiState.update { state ->
                state.copy(
                    activeEvent = event,
                    checkedInCount = attendees.count { it.status == TicketStatus.SUDAH_CHECK_IN },
                    registeredCount = attendees.size,
                    lastResult = lastValidation?.takeIf { it.scannedByOrganizerId == user?.id }
                )
            }
        }.launchIn(vmScope)
    }

    override fun onCleared() {
        vmScope.cancel()
        super.onCleared()
    }

    fun loadEvent(eventId: String) {
        targetEventId.value = eventId
    }

    fun toggleTorch() {
        _uiState.update { it.copy(isTorchEnabled = !it.isTorchEnabled) }
    }

    fun processScannedPayload(
        rawQrOrCode: String,
        onResultReady: (CheckInValidationResult) -> Unit
    ) {
        // Tiket bisa baru saja didaftarkan dari HP lain: cek ke server dulu sebelum menolaknya.
        if (isOnline() && ParticipantEventRepository.findTicketByQrOrCode(rawQrOrCode) == null) {
            (refreshScope ?: DeventraBackend.appScope).launch {
                refreshFromServer()
                validate(rawQrOrCode, onResultReady)
            }
            return
        }
        validate(rawQrOrCode, onResultReady)
    }

    private fun validate(rawQrOrCode: String, onResultReady: (CheckInValidationResult) -> Unit) {
        val organizer = LocalSessionRepository.currentUser.value ?: NoSessionAccount
        val result = repository.validateAndCheckIn(
            eventId = _uiState.value.activeEvent.id,
            rawQrOrCode = rawQrOrCode,
            organizer = organizer
        )
        _uiState.update { it.copy(lastResult = result) }
        onResultReady(result)
    }
}
