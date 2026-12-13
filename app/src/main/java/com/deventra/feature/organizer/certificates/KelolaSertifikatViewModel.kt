package com.deventra.feature.organizer.certificates

import android.net.Uri
import androidx.lifecycle.ViewModel
import com.deventra.core.auth.NoSessionAccount
import com.deventra.data.model.CertificateItem
import com.deventra.data.model.DemoEventRepository
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.EventItem
import com.deventra.data.model.TicketStatus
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
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

data class EligibleParticipantCertRow(
    val ticket: DigitalTicket,
    val isEligible: Boolean,
    val issuedCertificate: CertificateItem?
)

data class KelolaSertifikatUiState(
    val event: EventItem = DemoEventRepository.featuredEvent,
    val requireCheckIn: Boolean = true,
    val eligibleCount: Int = 0,
    val rows: List<EligibleParticipantCertRow> = emptyList(),
    val showTemplatePreview: Boolean = false,
    val isExportingPdf: Boolean = false,
    val openedPdfUri: Uri? = null,
    val openedPdfTitle: String? = null,
    val lastSavedCertId: String? = null,
    val feedbackMessage: String? = null
)

class KelolaSertifikatViewModel(
    private val repository: OrganizerEventRepository = LocalOrganizerEventRepository
) : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val activeEventId = MutableStateFlow(DemoEventRepository.featuredEvent.id)
    private val requireCheckInFlow = MutableStateFlow(true)
    private val _uiState = MutableStateFlow(KelolaSertifikatUiState())
    val uiState: StateFlow<KelolaSertifikatUiState> = _uiState.asStateFlow()

    init {
        combine(
            activeEventId,
            requireCheckInFlow,
            combine(repository.managedEvents, LocalSessionRepository.currentUser) { _, user -> user },
            ParticipantEventRepository.tickets,
            ParticipantEventRepository.certificates
        ) { eventId, requireCheckIn, user, _, allCertificates ->
            val event = repository.getEventById(eventId) ?: DemoEventRepository.featuredEvent
            val attendees = if (repository.canManageEvent(event.id, user)) {
                repository.getAttendeesForEvent(event.id)
            } else {
                emptyList()
            }
            val eventCerts = allCertificates.filter { it.eventId == event.id }

            val rows = attendees.map { ticket ->
                val eligible = !requireCheckIn || ticket.status == TicketStatus.SUDAH_CHECK_IN
                val issued = eventCerts.firstOrNull { it.participantId == ticket.participantId }
                EligibleParticipantCertRow(
                    ticket = ticket,
                    isEligible = eligible,
                    issuedCertificate = issued
                )
            }

            _uiState.update { state ->
                state.copy(
                    event = event,
                    requireCheckIn = requireCheckIn,
                    eligibleCount = rows.count { it.isEligible },
                    rows = rows
                )
            }
        }.launchIn(vmScope)

        LocalSessionRepository.accountChanges
            .onEach {
                _uiState.update {
                    it.copy(
                        showTemplatePreview = false,
                        isExportingPdf = false,
                        openedPdfUri = null,
                        openedPdfTitle = null,
                        lastSavedCertId = null,
                        feedbackMessage = null
                    )
                }
            }
            .launchIn(vmScope)
    }

    override fun onCleared() {
        vmScope.cancel()
        super.onCleared()
    }

    fun loadEvent(eventId: String) {
        activeEventId.value = eventId
    }

    fun setRequireCheckIn(required: Boolean) {
        requireCheckInFlow.value = required
    }

    fun openTemplatePreview() {
        _uiState.update { it.copy(showTemplatePreview = true) }
    }

    fun closeTemplatePreview() {
        _uiState.update { it.copy(showTemplatePreview = false) }
    }

    fun issueForTicket(ticketId: String) {
        val current = _uiState.value
        val organizer = LocalSessionRepository.currentUser.value ?: NoSessionAccount
        repository.issueCertificateForTicket(
            eventId = current.event.id,
            ticketId = ticketId,
            requireCheckIn = current.requireCheckIn,
            organizer = organizer
        ).onSuccess { cert ->
            _uiState.update {
                it.copy(
                    feedbackMessage = "Sertifikat ${cert.certificateNumber} diterbitkan untuk ${cert.recipientName}."
                )
            }
        }.onFailure { err ->
            _uiState.update {
                it.copy(feedbackMessage = err.message ?: "Gagal menerbitkan sertifikat.")
            }
        }
    }

    fun issueAllEligible() {
        val current = _uiState.value
        val organizer = LocalSessionRepository.currentUser.value ?: NoSessionAccount
        repository.issueAllEligibleCertificates(
            eventId = current.event.id,
            requireCheckIn = current.requireCheckIn,
            organizer = organizer
        ).onSuccess { list ->
            _uiState.update {
                it.copy(
                    feedbackMessage = "${list.size} sertifikat peserta memenuhi syarat siap digunakan & dibuat PDF."
                )
            }
        }.onFailure { err ->
            _uiState.update {
                it.copy(feedbackMessage = err.message ?: "Tidak ada peserta yang memenuhi syarat.")
            }
        }
    }

    fun startPdfExport() {
        _uiState.update { it.copy(isExportingPdf = true) }
    }

    fun onPdfSaved(
        certificateId: String,
        savedUri: String,
        displayPath: String,
        byteSize: Long
    ) {
        val saved = ParticipantEventRepository.updateManagedCertificateSavedFile(
            certificateId = certificateId,
            organizer = LocalSessionRepository.currentUser.value,
            savedUri = savedUri,
            displayPath = displayPath
        )
        if (saved == null) {
            onPdfError("Anda tidak berwenang mengelola sertifikat ini.")
            return
        }
        val sizeKb = ((byteSize + 1023) / 1024).coerceAtLeast(1)
        _uiState.update {
            it.copy(
                isExportingPdf = false,
                lastSavedCertId = certificateId,
                feedbackMessage = "PDF sertifikat tersimpan di $displayPath ($sizeKb KB)"
            )
        }
    }

    fun onPdfError(errorMessage: String) {
        _uiState.update {
            it.copy(isExportingPdf = false, feedbackMessage = errorMessage)
        }
    }

    fun openSavedPdfViewer(uri: Uri, title: String) {
        _uiState.update { it.copy(openedPdfUri = uri, openedPdfTitle = title) }
    }

    fun closeSavedPdfViewer() {
        _uiState.update { it.copy(openedPdfUri = null, openedPdfTitle = null) }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}
