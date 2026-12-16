package com.deventra.feature.organizer.events

import androidx.lifecycle.ViewModel
import com.deventra.core.time.EventDeadlineValidator
import com.deventra.data.model.DemoEventRepository
import com.deventra.data.model.EventItem
import com.deventra.data.model.EventPublishStatus
import com.deventra.data.model.TicketStatus
import com.deventra.data.repository.EventCompletionOutcome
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
import kotlin.math.roundToInt

data class DetailPengelolaanUiState(
    val event: EventItem = DemoEventRepository.featuredEvent,
    val registeredCount: Int = 0,
    val checkedInCount: Int = 0,
    val remainingQuota: Int = 0,
    val fillPercent: Int = 0,
    val isAuthorizedToManage: Boolean = true,
    /** Acara dipublikasikan dan dikelola akun ini: kartu "Selesaikan Acara" ditampilkan. */
    val canMarkCompleted: Boolean = false,
    /** Hari acara sudah tiba: tombol "Tandai Selesai" aktif. */
    val isCompletionOpen: Boolean = false,
    /** Tanggal acara, untuk keterangan "bisa ditandai selesai mulai …". */
    val completionOpensOn: String = "",
    /** Acara aktif terakhir panitia: menandainya selesai mengembalikan akun menjadi Peserta. */
    val completionEndsOrganizerTerm: Boolean = false
)

class DetailPengelolaanAcaraViewModel(
    private val repository: OrganizerEventRepository = LocalOrganizerEventRepository,
    private val nowMillis: () -> Long = System::currentTimeMillis
) : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val activeEventId = MutableStateFlow(DemoEventRepository.featuredEvent.id)
    private val _uiState = MutableStateFlow(DetailPengelolaanUiState())
    val uiState: StateFlow<DetailPengelolaanUiState> = _uiState.asStateFlow()

    init {
        combine(
            activeEventId,
            LocalSessionRepository.currentUser,
            repository.managedEvents,
            ParticipantEventRepository.events,
            ParticipantEventRepository.tickets
        ) { eventId, user, _, _, _ ->
            val event = repository.getEventById(eventId) ?: DemoEventRepository.featuredEvent
            val attendees = repository.getAttendeesForEvent(event.id)
            val checkedIn = attendees.count { it.status == TicketStatus.SUDAH_CHECK_IN }
            val registered = maxOf(event.registeredCount, attendees.size)
            val remaining = (event.totalQuota - registered).coerceAtLeast(0)
            val pct = if (event.totalQuota > 0) {
                ((registered.toFloat() / event.totalQuota.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
            } else {
                0
            }

            val authorized = repository.canManageEvent(event.id, user)
            val opensAt = EventDeadlineValidator.eventDayStartMillis(event.dateTime)
            _uiState.update {
                DetailPengelolaanUiState(
                    event = event.copy(registeredCount = registered),
                    registeredCount = registered,
                    checkedInCount = checkedIn,
                    remainingQuota = remaining,
                    fillPercent = pct,
                    isAuthorizedToManage = authorized,
                    canMarkCompleted = authorized && event.publishStatus == EventPublishStatus.DIPUBLIKASIKAN,
                    isCompletionOpen = opensAt == null || nowMillis() >= opensAt,
                    completionOpensOn = event.dateTime.substringBefore("•").trim(),
                    completionEndsOrganizerTerm = repository.endsOrganizerTerm(user, event.id)
                )
            }
        }.launchIn(vmScope)
    }

    override fun onCleared() {
        vmScope.cancel()
        super.onCleared()
    }

    fun loadEvent(eventId: String) {
        activeEventId.value = eventId
    }

    fun markEventCompleted(onResult: (Result<EventCompletionOutcome>) -> Unit) {
        onResult(
            repository.markEventCompleted(
                organizer = LocalSessionRepository.currentUser.value,
                eventId = activeEventId.value,
                nowMillis = nowMillis()
            )
        )
    }
}
