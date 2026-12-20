package com.deventra.feature.admin.dashboard

import androidx.lifecycle.ViewModel
import com.deventra.data.model.AdminAuditLog
import com.deventra.data.model.EventPublishStatus
import com.deventra.data.model.OrganizerVerificationStatus
import com.deventra.data.model.TicketStatus
import com.deventra.data.model.UserAccount
import com.deventra.data.model.UserRole
import com.deventra.data.model.unreadCountFor
import com.deventra.data.remote.EventsMerge
import com.deventra.data.repository.AdminRepository
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizationRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.OrganizationRepository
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
import kotlinx.coroutines.launch

data class RingkasanAdminUiState(
    val admin: UserAccount? = null,
    val totalUsers: Int = 0,
    val participantCount: Int = 0,
    val verifiedOrganizerCount: Int = 0,
    val publishedEventsCount: Int = 0,
    val pendingEventsCount: Int = 0,
    val pendingVerificationsCount: Int = 0,
    val totalEventsCount: Int = 0,
    val activeCategoriesCount: Int = 0,
    val totalRegistrations: Int = 0,
    val recentAuditLogs: List<AdminAuditLog> = emptyList(),
    val hasUnreadNotifications: Boolean = false,
    val officialOrganizationsCount: Int = 0,
    val pendingOfficialRequestsCount: Int = 0
)

class RingkasanAdminViewModel(
    private val adminRepository: AdminRepository = LocalAdminRepository,
    private val organizerRepository: OrganizerEventRepository = LocalOrganizerEventRepository,
    private val organizationRepository: OrganizationRepository = LocalOrganizationRepository
) : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val _uiState = MutableStateFlow(RingkasanAdminUiState())
    val uiState: StateFlow<RingkasanAdminUiState> = _uiState.asStateFlow()

    init {
        vmScope.launch {
            combine(
                LocalSessionRepository.currentUser,
                LocalSessionRepository.allUsers,
                EventsMerge.liveEvents(organizerRepository),
                adminRepository.verificationApplications,
                adminRepository.categories,
                adminRepository.auditLogs,
                ParticipantEventRepository.tickets,
                LocalSessionRepository.notifications,
                organizationRepository.organizations,
                organizationRepository.requests
            ) { values ->
                @Suppress("UNCHECKED_CAST")
                val admin = values[0] as UserAccount?
                @Suppress("UNCHECKED_CAST")
                val allUsers = values[1] as List<UserAccount>
                @Suppress("UNCHECKED_CAST")
                val allEvents = values[2] as List<com.deventra.data.model.EventItem>
                @Suppress("UNCHECKED_CAST")
                val verifications = values[3] as List<com.deventra.data.model.OrganizerVerificationApplication>
                @Suppress("UNCHECKED_CAST")
                val categories = values[4] as List<com.deventra.data.model.EventCategoryConfig>
                @Suppress("UNCHECKED_CAST")
                val audits = values[5] as List<AdminAuditLog>
                @Suppress("UNCHECKED_CAST")
                val tickets = values[6] as List<com.deventra.data.model.DigitalTicket>
                @Suppress("UNCHECKED_CAST")
                val notifications = values[7] as List<com.deventra.data.model.NotificationItem>
                @Suppress("UNCHECKED_CAST")
                val officialOrgs = values[8] as List<com.deventra.data.model.OfficialOrganization>
                @Suppress("UNCHECKED_CAST")
                val officialReqs = values[9] as List<com.deventra.data.model.OfficialAccountRequest>

                val publishedCount = allEvents.count {
                    it.publishStatus == EventPublishStatus.DIPUBLIKASIKAN
                }
                val pendingEvents = allEvents.count {
                    it.publishStatus == EventPublishStatus.MENUNGGU_TINJAUAN
                }
                val pendingVerifications = verifications.count {
                    it.status == OrganizerVerificationStatus.MENUNGGU
                }
                val nonAdminUsers = allUsers.filter { it.role != UserRole.ADMIN }
                val verifiedOrganizers = nonAdminUsers.count {
                    it.role == UserRole.PANITIA ||
                        it.organizerStatus == OrganizerVerificationStatus.TERVERIFIKASI
                }
                val participantOnlyCount = nonAdminUsers.count { it.role == UserRole.PESERTA }
                val activeTickets = tickets.count { it.status != TicketStatus.DIBATALKAN }
                val totalEventReg = allEvents.sumOf { it.registeredCount }

                RingkasanAdminUiState(
                    admin = admin,
                    totalUsers = nonAdminUsers.size,
                    participantCount = participantOnlyCount,
                    verifiedOrganizerCount = verifiedOrganizers,
                    publishedEventsCount = publishedCount,
                    pendingEventsCount = pendingEvents,
                    pendingVerificationsCount = pendingVerifications,
                    totalEventsCount = allEvents.size,
                    activeCategoriesCount = categories.count { it.isActive },
                    totalRegistrations = maxOf(activeTickets, totalEventReg),
                    recentAuditLogs = audits.take(4),
                    hasUnreadNotifications = notifications.unreadCountFor(admin?.id) > 0,
                    officialOrganizationsCount = officialOrgs.size,
                    pendingOfficialRequestsCount = officialReqs.count {
                        it.status == OrganizerVerificationStatus.MENUNGGU
                    }
                )
            }.collect { _uiState.value = it }
        }
    }

    override fun onCleared() {
        vmScope.cancel()
    }
}
