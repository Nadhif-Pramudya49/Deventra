package com.deventra.feature.organizer.dashboard

import androidx.lifecycle.ViewModel
import com.deventra.core.auth.NoSessionAccount
import com.deventra.data.model.EventItem
import com.deventra.data.model.EventPublishStatus
import com.deventra.data.model.OrganizerActivityItem
import com.deventra.data.model.TicketStatus
import com.deventra.data.model.UserAccount
import com.deventra.data.model.unreadCountFor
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

data class RingkasanPanitiaUiState(
    val organizer: UserAccount = NoSessionAccount,
    val totalEventsCreated: Int = 0,
    val totalRegisteredParticipants: Int = 0,
    val totalAttendanceCount: Int = 0,
    val attendancePercentage: Int = 0,
    val upcomingManagedEvents: List<EventItem> = emptyList(),
    val recentActivities: List<OrganizerActivityItem> = emptyList(),
    val unreadNotificationCount: Int = 0
)

class RingkasanPanitiaViewModel(
    private val repository: OrganizerEventRepository = LocalOrganizerEventRepository
) : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val _uiState = MutableStateFlow(RingkasanPanitiaUiState())
    val uiState: StateFlow<RingkasanPanitiaUiState> = _uiState.asStateFlow()

    init {
        combine(
            LocalSessionRepository.currentUser,
            LocalSessionRepository.notifications,
            repository.managedEvents,
            ParticipantEventRepository.events,
            ParticipantEventRepository.tickets,
            repository.recentActivities
        ) { values ->
            val user = (values[0] as? UserAccount) ?: NoSessionAccount
            @Suppress("UNCHECKED_CAST")
            val notifications = values[1] as List<com.deventra.data.model.NotificationItem>
            @Suppress("UNCHECKED_CAST")
            val tickets = values[4] as List<com.deventra.data.model.DigitalTicket>
            @Suppress("UNCHECKED_CAST")
            val activities = values[5] as List<OrganizerActivityItem>

            val ownedEvents = repository.getEventsForOrganizer(user.id)
            val ownedIds = ownedEvents.map { it.id }.toSet()
            val ownedTickets = tickets.filter { it.eventId in ownedIds && it.status != TicketStatus.DIBATALKAN }
            val checkedInTickets = ownedTickets.count { it.status == TicketStatus.SUDAH_CHECK_IN }

            // Total terdaftar mencakup kuota agregat + tiket aktif agar mencerminkan skala real-time
            val totalRegistered = ownedEvents.sumOf { maxOf(it.registeredCount, ownedTickets.count { t -> t.eventId == it.id }) }
            val checkedInRatio = if (ownedTickets.isNotEmpty()) {
                ((checkedInTickets.toFloat() / ownedTickets.size.toFloat()) * 100f).roundToInt()
            } else {
                0
            }
            val totalAttendance = checkedInTickets.coerceAtLeast(0)

            val upcoming = ownedEvents
                .filter { !it.isCompleted && it.publishStatus == EventPublishStatus.DIPUBLIKASIKAN }
                .take(4)

            _uiState.update {
                RingkasanPanitiaUiState(
                    organizer = user,
                    totalEventsCreated = ownedEvents.size,
                    totalRegisteredParticipants = totalRegistered,
                    totalAttendanceCount = totalAttendance,
                    attendancePercentage = checkedInRatio,
                    upcomingManagedEvents = upcoming,
                    recentActivities = activities
                        .filter { item -> item.organizerId == user.id }
                        .take(5),
                    unreadNotificationCount = notifications.unreadCountFor(user.id)
                )
            }
        }.launchIn(vmScope)
    }

    override fun onCleared() {
        vmScope.cancel()
        super.onCleared()
    }
}
