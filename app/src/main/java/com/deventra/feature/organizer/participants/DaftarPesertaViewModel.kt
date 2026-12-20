package com.deventra.feature.organizer.participants

import android.content.Context
import androidx.lifecycle.ViewModel
import com.deventra.core.export.DeventraAttendeeExporter
import com.deventra.core.export.DeventraCsvExporter
import com.deventra.core.export.SavedAttendeeExport
import com.deventra.core.privacy.ParticipantPrivacy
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

enum class AttendeeFilter(val label: String) {
    SEMUA("Semua"),
    SUDAH_CHECK_IN("Sudah Check-in"),
    BELUM_CHECK_IN("Belum Check-in")
}

data class DaftarPesertaUiState(
    val activeEvent: EventItem = DemoEventRepository.featuredEvent,
    val organizerEvents: List<EventItem> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: AttendeeFilter = AttendeeFilter.SEMUA,
    val totalRegistered: Int = 0,
    val checkedInCount: Int = 0,
    val notCheckedInCount: Int = 0,
    val filteredAttendees: List<DigitalTicket> = emptyList(),
    val exportFeedback: String? = null,
    val lastExportedFile: SavedAttendeeExport? = null
)

class DaftarPesertaViewModel(
    private val repository: OrganizerEventRepository = LocalOrganizerEventRepository
) : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val selectedEventId = MutableStateFlow(DemoEventRepository.featuredEvent.id)
    private val _uiState = MutableStateFlow(DaftarPesertaUiState())
    val uiState: StateFlow<DaftarPesertaUiState> = _uiState.asStateFlow()

    private var currentEventTickets: List<DigitalTicket> = emptyList()

    init {
        combine(
            selectedEventId,
            LocalSessionRepository.currentUser,
            repository.managedEvents,
            combine(ParticipantEventRepository.tickets, LocalSessionRepository.privacyPrefsByUserState) { _, prefs -> prefs }
        ) { requestedId, user, _, privacyPrefs ->
            val owned = user?.let { repository.getEventsForOrganizer(it.id) }.orEmpty()
            val ownedEvent = owned.firstOrNull { it.id == requestedId } ?: owned.firstOrNull()
            val resolvedEvent = ownedEvent ?: DemoEventRepository.featuredEvent
            // Data peserta hanya dibaca untuk acara yang benar-benar dimiliki akun aktif.
            // Peserta yang mematikan "Tampilkan Nama di Daftar Peserta" tampil dengan identitas tersamar.
            currentEventTickets = ParticipantPrivacy.applyTo(
                ownedEvent?.let { repository.getAttendeesForEvent(it.id) }.orEmpty(),
                privacyPrefs
            )

            _uiState.update { state ->
                applyFilter(
                    state.copy(
                        activeEvent = resolvedEvent,
                        organizerEvents = owned,
                        totalRegistered = currentEventTickets.size,
                        checkedInCount = currentEventTickets.count { it.status == TicketStatus.SUDAH_CHECK_IN },
                        notCheckedInCount = currentEventTickets.count { it.status == TicketStatus.AKTIF }
                    ),
                    currentEventTickets
                )
            }
        }.launchIn(vmScope)

        LocalSessionRepository.accountChanges
            .onEach {
                _uiState.update { state ->
                    applyFilter(
                        state.copy(
                            searchQuery = "",
                            selectedFilter = AttendeeFilter.SEMUA,
                            exportFeedback = null
                        ),
                        currentEventTickets
                    )
                }
            }
            .launchIn(vmScope)
    }

    override fun onCleared() {
        vmScope.cancel()
    }

    fun selectEvent(eventId: String) {
        if (eventId.isNotBlank()) {
            selectedEventId.value = eventId
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            applyFilter(state.copy(searchQuery = query), currentEventTickets)
        }
    }

    fun onFilterSelected(filter: AttendeeFilter) {
        _uiState.update { state ->
            applyFilter(state.copy(selectedFilter = filter), currentEventTickets)
        }
    }

    fun exportAttendeesExcel(context: Context) {
        val current = _uiState.value
        DeventraAttendeeExporter.exportExcelXlsx(
            context = context,
            event = current.activeEvent,
            attendees = current.filteredAttendees
        ).onSuccess { saved ->
            val sizeKb = ((saved.byteSize + 1023) / 1024).coerceAtLeast(1)
            _uiState.update {
                it.copy(
                    lastExportedFile = saved,
                    exportFeedback = "Excel (.xlsx) ${saved.rowCount} peserta tersimpan di ${saved.displayPath} ($sizeKb KB)"
                )
            }
        }.onFailure { err ->
            _uiState.update {
                it.copy(exportFeedback = "Gagal mengekspor Excel: ${err.message ?: "kesalahan penyimpanan"}")
            }
        }
    }

    fun exportAttendeesPdf(context: Context) {
        val current = _uiState.value
        DeventraAttendeeExporter.exportPdfReport(
            context = context,
            event = current.activeEvent,
            attendees = current.filteredAttendees
        ).onSuccess { saved ->
            val sizeKb = ((saved.byteSize + 1023) / 1024).coerceAtLeast(1)
            _uiState.update {
                it.copy(
                    lastExportedFile = saved,
                    exportFeedback = "PDF ${saved.rowCount} peserta tersimpan di ${saved.displayPath} ($sizeKb KB)"
                )
            }
        }.onFailure { err ->
            _uiState.update {
                it.copy(exportFeedback = "Gagal mengekspor PDF: ${err.message ?: "kesalahan penyimpanan"}")
            }
        }
    }

    fun exportAttendeesCsv(context: Context) {
        val current = _uiState.value
        val fileName = DeventraCsvExporter.sanitizeFileName("Peserta", current.activeEvent.title)
        val csv = DeventraCsvExporter.buildAttendeesCsv(
            eventTitle = current.activeEvent.title,
            attendees = current.filteredAttendees
        )
        DeventraCsvExporter.saveCsvFile(
            context = context,
            fileName = fileName,
            csvContent = csv,
            rowCount = current.filteredAttendees.size
        ).onSuccess { saved ->
            val sizeKb = ((saved.byteSize + 1023) / 1024).coerceAtLeast(1)
            _uiState.update {
                it.copy(
                    exportFeedback = "CSV (${saved.rowCount} peserta) tersimpan di ${saved.displayPath} ($sizeKb KB)"
                )
            }
        }.onFailure { err ->
            _uiState.update {
                it.copy(exportFeedback = "Gagal mengekspor CSV: ${err.message ?: "kesalahan penyimpanan"}")
            }
        }
    }

    fun notifyExportCsv() {
        val current = _uiState.value
        _uiState.update {
            it.copy(
                exportFeedback = "Daftar ${current.totalRegistered} peserta \"${current.activeEvent.title}\" siap diekspor."
            )
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(exportFeedback = null) }
    }

    private fun applyFilter(
        state: DaftarPesertaUiState,
        source: List<DigitalTicket>
    ): DaftarPesertaUiState {
        val q = state.searchQuery.trim().lowercase()
        val filtered = source.filter { ticket ->
            val matchesQuery = q.isEmpty() ||
                ticket.participantName.lowercase().contains(q) ||
                ticket.participantNim.lowercase().contains(q) ||
                ticket.ticketCode.lowercase().contains(q) ||
                ticket.participantFaculty.lowercase().contains(q)

            val matchesStatus = when (state.selectedFilter) {
                AttendeeFilter.SEMUA -> true
                AttendeeFilter.SUDAH_CHECK_IN -> ticket.status == TicketStatus.SUDAH_CHECK_IN
                AttendeeFilter.BELUM_CHECK_IN -> ticket.status == TicketStatus.AKTIF
            }
            matchesQuery && matchesStatus
        }
        return state.copy(filteredAttendees = filtered)
    }
}
