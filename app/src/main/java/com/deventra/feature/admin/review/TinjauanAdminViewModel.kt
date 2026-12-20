package com.deventra.feature.admin.review

import androidx.lifecycle.ViewModel
import com.deventra.data.model.EventItem
import com.deventra.data.model.EventPublishStatus
import com.deventra.data.model.OrganizerVerificationApplication
import com.deventra.data.model.OrganizerVerificationStatus
import com.deventra.data.remote.EventsMerge
import com.deventra.data.repository.AdminRepository
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.OrganizerEventRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class VerificationQueueFilter(val label: String) {
    SEMUA("Semua"),
    MENUNGGU("Menunggu"),
    TERVERIFIKASI("Terverifikasi"),
    DITOLAK("Ditolak")
}

enum class ModerationEventFilter(val label: String) {
    MENUNGGU_TINJAUAN("Menunggu Tinjauan"),
    DISETUJUI("Disetujui"),
    DITOLAK("Ditolak"),
    SEMUA("Semua")
}

data class VerifikasiPanitiaUiState(
    val searchQuery: String = "",
    val selectedFilter: VerificationQueueFilter = VerificationQueueFilter.SEMUA,
    val applications: List<OrganizerVerificationApplication> = emptyList(),
    val pendingCount: Int = 0,
    val feedbackMessage: String? = null
)

data class DetailVerifikasiPanitiaUiState(
    val application: OrganizerVerificationApplication? = null,
    val rejectionReason: String = "",
    val reasonError: String? = null,
    val feedbackMessage: String? = null
)

data class ModerasiAcaraUiState(
    val searchQuery: String = "",
    val selectedFilter: ModerationEventFilter = ModerationEventFilter.MENUNGGU_TINJAUAN,
    val events: List<EventItem> = emptyList(),
    val pendingCount: Int = 0,
    val feedbackMessage: String? = null
)

data class DetailReviewAcaraUiState(
    val event: EventItem? = null,
    val organizerVerified: Boolean = true,
    val moderationNotesInput: String = "",
    val notesError: String? = null,
    val feedbackMessage: String? = null
)

class TinjauanAdminViewModel(
    private val adminRepository: AdminRepository = LocalAdminRepository,
    private val organizerRepository: OrganizerEventRepository = LocalOrganizerEventRepository
) : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    private val verificationSearch = MutableStateFlow("")
    private val verificationFilter = MutableStateFlow(VerificationQueueFilter.SEMUA)
    private val verificationFeedback = MutableStateFlow<String?>(null)
    private val selectedApplicationId = MutableStateFlow<String?>(null)

    private val moderationSearch = MutableStateFlow("")
    private val moderationFilter = MutableStateFlow(ModerationEventFilter.MENUNGGU_TINJAUAN)
    private val moderationFeedback = MutableStateFlow<String?>(null)
    private val selectedEventId = MutableStateFlow<String?>(null)

    private val _selectedReviewTab = MutableStateFlow(0)
    val selectedReviewTab: StateFlow<Int> = _selectedReviewTab.asStateFlow()

    private val _verifikasiState = MutableStateFlow(VerifikasiPanitiaUiState())
    val verifikasiState: StateFlow<VerifikasiPanitiaUiState> = _verifikasiState.asStateFlow()

    private val _detailVerifikasiState = MutableStateFlow(DetailVerifikasiPanitiaUiState())
    val detailVerifikasiState: StateFlow<DetailVerifikasiPanitiaUiState> =
        _detailVerifikasiState.asStateFlow()

    private val _moderasiState = MutableStateFlow(ModerasiAcaraUiState())
    val moderasiState: StateFlow<ModerasiAcaraUiState> = _moderasiState.asStateFlow()

    private val _detailReviewState = MutableStateFlow(DetailReviewAcaraUiState())
    val detailReviewState: StateFlow<DetailReviewAcaraUiState> = _detailReviewState.asStateFlow()

    init {
        vmScope.launch {
            combine(
                adminRepository.verificationApplications,
                verificationSearch,
                verificationFilter,
                verificationFeedback
            ) { apps, query, filter, feedback ->
                val q = query.trim().lowercase()
                val filtered = apps.filter { app ->
                    val matchFilter = when (filter) {
                        VerificationQueueFilter.SEMUA -> true
                        VerificationQueueFilter.MENUNGGU -> app.status == OrganizerVerificationStatus.MENUNGGU
                        VerificationQueueFilter.TERVERIFIKASI -> app.status == OrganizerVerificationStatus.TERVERIFIKASI
                        VerificationQueueFilter.DITOLAK -> app.status == OrganizerVerificationStatus.DITOLAK
                    }
                    val matchQuery = q.isEmpty() ||
                        app.applicantName.lowercase().contains(q) ||
                        app.organizationName.lowercase().contains(q) ||
                        app.applicantNim.lowercase().contains(q)
                    matchFilter && matchQuery
                }
                VerifikasiPanitiaUiState(
                    searchQuery = query,
                    selectedFilter = filter,
                    applications = filtered,
                    pendingCount = apps.count { it.status == OrganizerVerificationStatus.MENUNGGU },
                    feedbackMessage = feedback
                )
            }.collect { _verifikasiState.value = it }
        }

        vmScope.launch {
            combine(
                adminRepository.verificationApplications,
                selectedApplicationId
            ) { apps, targetId ->
                apps.firstOrNull { it.id == targetId }
            }.collect { matched ->
                _detailVerifikasiState.update { state ->
                    state.copy(application = matched)
                }
            }
        }

        vmScope.launch {
            combine(
                EventsMerge.liveEvents(organizerRepository),
                moderationSearch,
                moderationFilter,
                moderationFeedback
            ) { events, query, filter, feedback ->
                val q = query.trim().lowercase()
                val filtered = events.filter { event ->
                    val matchFilter = when (filter) {
                        ModerationEventFilter.MENUNGGU_TINJAUAN ->
                            event.publishStatus == EventPublishStatus.MENUNGGU_TINJAUAN
                        ModerationEventFilter.DISETUJUI ->
                            event.publishStatus == EventPublishStatus.DIPUBLIKASIKAN
                        ModerationEventFilter.DITOLAK ->
                            event.publishStatus == EventPublishStatus.DITOLAK
                        ModerationEventFilter.SEMUA ->
                            event.publishStatus != EventPublishStatus.DRAF
                    }
                    val matchQuery = q.isEmpty() ||
                        event.title.lowercase().contains(q) ||
                        event.organizer.lowercase().contains(q) ||
                        event.location.lowercase().contains(q)
                    matchFilter && matchQuery
                }
                ModerasiAcaraUiState(
                    searchQuery = query,
                    selectedFilter = filter,
                    events = filtered,
                    pendingCount = events.count { it.publishStatus == EventPublishStatus.MENUNGGU_TINJAUAN },
                    feedbackMessage = feedback
                )
            }.collect { _moderasiState.value = it }
        }

        vmScope.launch {
            combine(
                EventsMerge.liveEvents(organizerRepository),
                selectedEventId
            ) { events, targetId ->
                events.firstOrNull { it.id == targetId }
            }.collect { matched ->
                val verified = matched?.let { event ->
                    val owner = LocalSessionRepository.findUserById(event.organizerId)
                    owner?.organizerStatus == OrganizerVerificationStatus.TERVERIFIKASI ||
                        event.isOrganizerVerified
                } ?: false
                _detailReviewState.update { state ->
                    state.copy(
                        event = matched,
                        organizerVerified = verified
                    )
                }
            }
        }
    }

    fun onSelectReviewTab(index: Int) {
        _selectedReviewTab.value = index.coerceIn(0, 1)
    }

    fun onVerificationSearchChange(query: String) {
        verificationSearch.value = query
    }

    fun onVerificationFilterSelected(filter: VerificationQueueFilter) {
        verificationFilter.value = filter
    }

    fun clearVerificationFeedback() {
        verificationFeedback.value = null
    }

    fun loadApplication(applicationId: String) {
        selectedApplicationId.value = applicationId
        val app = adminRepository.verificationApplications.value.firstOrNull { it.id == applicationId }
        _detailVerifikasiState.value = DetailVerifikasiPanitiaUiState(
            application = app,
            rejectionReason = app?.rejectionReason.orEmpty(),
            reasonError = null,
            feedbackMessage = null
        )
    }

    fun onRejectionReasonChange(value: String) {
        _detailVerifikasiState.update { it.copy(rejectionReason = value, reasonError = null) }
    }

    fun approveApplication(applicationId: String, onSuccess: () -> Unit = {}) {
        val admin = LocalSessionRepository.currentUser.value
        val result = adminRepository.approveOrganizerVerification(applicationId, admin)
        result.onSuccess { updated ->
            verificationFeedback.value = "Verifikasi ${updated.applicantName} berhasil disetujui."
            _detailVerifikasiState.update {
                it.copy(
                    application = updated,
                    reasonError = null,
                    feedbackMessage = "Akun ${updated.applicantName} kini terverifikasi sebagai Panitia."
                )
            }
            onSuccess()
        }.onFailure { err ->
            _detailVerifikasiState.update { it.copy(reasonError = err.message) }
        }
    }

    fun rejectApplication(applicationId: String, onSuccess: () -> Unit = {}) {
        val reason = _detailVerifikasiState.value.rejectionReason
        val admin = LocalSessionRepository.currentUser.value
        val result = adminRepository.rejectOrganizerVerification(applicationId, reason, admin)
        result.onSuccess { updated ->
            verificationFeedback.value = "Verifikasi ${updated.applicantName} ditolak."
            _detailVerifikasiState.update {
                it.copy(
                    application = updated,
                    reasonError = null,
                    feedbackMessage = "Pengajuan ditolak dengan alasan tercatat pada log audit."
                )
            }
            onSuccess()
        }.onFailure { err ->
            _detailVerifikasiState.update { it.copy(reasonError = err.message) }
        }
    }

    fun onModerationSearchChange(query: String) {
        moderationSearch.value = query
    }

    fun onModerationFilterSelected(filter: ModerationEventFilter) {
        moderationFilter.value = filter
    }

    fun clearModerationFeedback() {
        moderationFeedback.value = null
    }

    fun loadEventForReview(eventId: String) {
        selectedEventId.value = eventId
        val event = organizerRepository.getEventById(eventId)
        val owner = event?.let { LocalSessionRepository.findUserById(it.organizerId) }
        val verified = owner?.organizerStatus == OrganizerVerificationStatus.TERVERIFIKASI ||
            (event?.isOrganizerVerified == true)
        _detailReviewState.value = DetailReviewAcaraUiState(
            event = event,
            organizerVerified = verified,
            moderationNotesInput = event?.moderationNotes.orEmpty(),
            notesError = null,
            feedbackMessage = null
        )
    }

    fun onModerationNotesChange(value: String) {
        _detailReviewState.update { it.copy(moderationNotesInput = value, notesError = null) }
    }

    fun approveEvent(eventId: String, fromListQuickAction: Boolean = false) {
        val admin = LocalSessionRepository.currentUser.value
        val notes = if (fromListQuickAction) "" else _detailReviewState.value.moderationNotesInput
        val result = adminRepository.approveEvent(eventId, notes, admin)
        result.onSuccess { updated ->
            moderationFeedback.value = "Acara \"${updated.title}\" disetujui & dipublikasikan ke Peserta."
            _detailReviewState.update {
                it.copy(
                    event = updated,
                    notesError = null,
                    feedbackMessage = "Acara dipublikasikan dan kini dapat dilihat oleh Peserta."
                )
            }
        }.onFailure { err ->
            moderationFeedback.value = err.message
            _detailReviewState.update { it.copy(notesError = err.message) }
        }
    }

    fun rejectEvent(eventId: String) {
        val admin = LocalSessionRepository.currentUser.value
        val reason = _detailReviewState.value.moderationNotesInput
        val result = adminRepository.rejectEvent(eventId, reason, admin)
        result.onSuccess { updated ->
            moderationFeedback.value = "Pengajuan \"${updated.title}\" ditolak."
            _detailReviewState.update {
                it.copy(
                    event = updated,
                    notesError = null,
                    feedbackMessage = "Acara ditolak dan alasan telah dikirim ke Panitia."
                )
            }
        }.onFailure { err ->
            _detailReviewState.update { it.copy(notesError = err.message) }
        }
    }

    fun clearDetailFeedback() {
        _detailVerifikasiState.update { it.copy(feedbackMessage = null) }
        _detailReviewState.update { it.copy(feedbackMessage = null) }
    }

    override fun onCleared() {
        vmScope.cancel()
    }
}
