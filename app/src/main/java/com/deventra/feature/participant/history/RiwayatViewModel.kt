package com.deventra.feature.participant.history

import androidx.lifecycle.ViewModel
import com.deventra.data.model.ActivityHistoryItem
import com.deventra.data.model.AttendanceStatus
import com.deventra.data.model.TicketStatus
import com.deventra.data.model.ownedBy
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

enum class HistoryFilter(val label: String) {
    SEMUA("Semua"),
    HADIR("Hadir"),
    TIDAK_HADIR("Tidak Hadir")
}

data class RiwayatUiState(
    val selectedFilter: HistoryFilter = HistoryFilter.SEMUA,
    val totalActivities: Int = 0,
    val certificatesEarned: Int = 0,
    val upcomingTicketCount: Int = 0,
    val groupedHistory: Map<String, List<ActivityHistoryItem>> = emptyMap()
)

class RiwayatViewModel : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val _uiState = MutableStateFlow(RiwayatUiState())
    val uiState: StateFlow<RiwayatUiState> = _uiState.asStateFlow()

    private var allHistory: List<ActivityHistoryItem> = emptyList()

    init {
        combine(
            ParticipantEventRepository.activityHistory,
            ParticipantEventRepository.certificates,
            ParticipantEventRepository.tickets,
            LocalSessionRepository.currentUser
        ) { history, certificates, tickets, user ->
            val participantId = user?.id.orEmpty()
            allHistory = if (participantId.isBlank()) {
                emptyList()
            } else {
                history.filter { it.participantId == participantId }
            }
            val upcomingCount = tickets.count {
                it.participantId == participantId &&
                    !it.isEventCompleted &&
                    it.status != TicketStatus.DIBATALKAN
            }
            _uiState.update { state ->
                applyFilter(
                    state.copy(
                        totalActivities = allHistory
                            .filter { it.attendanceStatus != null }
                            .distinctBy { it.eventId }
                            .size,
                        certificatesEarned = certificates.ownedBy(participantId).size,
                        upcomingTicketCount = upcomingCount
                    )
                )
            }
        }.launchIn(vmScope)

        LocalSessionRepository.accountChanges
            .onEach { selectFilter(HistoryFilter.SEMUA) }
            .launchIn(vmScope)
    }

    override fun onCleared() {
        vmScope.cancel()
        super.onCleared()
    }

    fun selectFilter(filter: HistoryFilter) {
        _uiState.update { state ->
            applyFilter(state.copy(selectedFilter = filter))
        }
    }

    private fun applyFilter(state: RiwayatUiState): RiwayatUiState {
        val filtered = when (state.selectedFilter) {
            HistoryFilter.SEMUA -> allHistory
            HistoryFilter.HADIR -> allHistory.filter { it.attendanceStatus == AttendanceStatus.HADIR }
            HistoryFilter.TIDAK_HADIR -> allHistory.filter { it.attendanceStatus == AttendanceStatus.TIDAK_HADIR }
        }
        return state.copy(groupedHistory = filtered.groupBy { it.monthGroup })
    }
}
