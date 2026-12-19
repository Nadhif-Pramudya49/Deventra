package com.deventra.feature.organizer.report

import android.content.Context
import androidx.lifecycle.ViewModel
import com.deventra.core.export.DeventraCsvExporter
import com.deventra.core.privacy.ParticipantPrivacy
import com.deventra.data.model.DemoEventRepository
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.EventAttendanceSummary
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

enum class ReportAttendanceFilter(val label: String) {
    SEMUA("Semua"),
    HADIR("Hadir"),
    BELUM_HADIR("Belum Hadir")
}

data class LaporanKehadiranUiState(
    val summary: EventAttendanceSummary? = null,
    val selectedFilter: ReportAttendanceFilter = ReportAttendanceFilter.SEMUA,
    val filteredParticipants: List<DigitalTicket> = emptyList(),
    val exportMessage: String? = null
)

class LaporanKehadiranViewModel(
    private val repository: OrganizerEventRepository = LocalOrganizerEventRepository
) : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val activeEventId = MutableStateFlow(DemoEventRepository.featuredEvent.id)
    private val _uiState = MutableStateFlow(LaporanKehadiranUiState())
    val uiState: StateFlow<LaporanKehadiranUiState> = _uiState.asStateFlow()

    init {
        combine(
            activeEventId,
            repository.managedEvents,
            ParticipantEventRepository.tickets,
            combine(repository.attendanceRecords, LocalSessionRepository.privacyPrefsByUserState) { _, prefs -> prefs },
            LocalSessionRepository.currentUser
        ) { eventId, _, _, privacyPrefs, user ->
            val summary = if (repository.canManageEvent(eventId, user)) {
                repository.getAttendanceSummary(eventId)?.let { raw ->
                    raw.copy(attendees = ParticipantPrivacy.applyTo(raw.attendees, privacyPrefs))
                }
            } else {
                null
            }
            _uiState.update { state ->
                applyFilter(state.copy(summary = summary))
            }
        }.launchIn(vmScope)

        LocalSessionRepository.accountChanges
            .onEach {
                _uiState.update {
                    applyFilter(it.copy(selectedFilter = ReportAttendanceFilter.SEMUA, exportMessage = null))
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

    fun onFilterSelected(filter: ReportAttendanceFilter) {
        _uiState.update { state ->
            applyFilter(state.copy(selectedFilter = filter))
        }
    }

    fun exportReport(context: Context) {
        val summary = _uiState.value.summary ?: return
        val fileName = DeventraCsvExporter.sanitizeFileName("Laporan_Kehadiran", summary.event.title)
        val csv = DeventraCsvExporter.buildAttendanceReportCsv(summary)
        DeventraCsvExporter.saveCsvFile(
            context = context,
            fileName = fileName,
            csvContent = csv,
            rowCount = summary.attendees.size
        ).onSuccess { saved ->
            val sizeKb = ((saved.byteSize + 1023) / 1024).coerceAtLeast(1)
            _uiState.update {
                it.copy(
                    exportMessage = "Laporan CSV tersimpan di ${saved.displayPath} ($sizeKb KB)"
                )
            }
        }.onFailure { err ->
            _uiState.update {
                it.copy(exportMessage = "Gagal mengekspor laporan: ${err.message ?: "kesalahan penyimpanan"}")
            }
        }
    }

    fun exportReport() {
        val summary = _uiState.value.summary ?: return
        _uiState.update {
            it.copy(
                exportMessage = "Laporan \"${summary.event.title}\" (${summary.totalCheckedIn}/${summary.totalRegistered} hadir) siap diekspor."
            )
        }
    }

    fun clearExportMessage() {
        _uiState.update { it.copy(exportMessage = null) }
    }

    private fun applyFilter(state: LaporanKehadiranUiState): LaporanKehadiranUiState {
        val all = state.summary?.attendees.orEmpty()
        val filtered = when (state.selectedFilter) {
            ReportAttendanceFilter.SEMUA -> all
            ReportAttendanceFilter.HADIR -> all.filter { it.status == TicketStatus.SUDAH_CHECK_IN }
            ReportAttendanceFilter.BELUM_HADIR -> all.filter { it.status == TicketStatus.AKTIF }
        }
        return state.copy(filteredParticipants = filtered)
    }
}
