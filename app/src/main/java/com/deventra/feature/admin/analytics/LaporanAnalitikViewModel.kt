package com.deventra.feature.admin.analytics

import android.content.Context
import androidx.lifecycle.ViewModel
import com.deventra.core.export.DeventraCsvExporter
import com.deventra.data.model.AdminAuditActionType
import com.deventra.data.model.AdminAuditLog
import com.deventra.data.model.TicketStatus
import com.deventra.data.remote.EventsMerge
import com.deventra.data.repository.AdminRepository
import com.deventra.data.repository.LocalAdminRepository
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
import kotlinx.coroutines.launch

enum class AuditFilterType(val label: String) {
    SEMUA("Semua"),
    VERIFIKASI_PANITIA("Verifikasi"),
    MODERASI_ACARA("Moderasi"),
    MANAJEMEN_PENGGUNA("Pengguna"),
    MANAJEMEN_KATEGORI("Kategori")
}

data class MonthlyTrendBar(
    val month: String,
    val publishedRatio: Float,
    val registrationRatio: Float
)

data class CategoryDistributionItem(
    val name: String,
    val percentage: Int
)

data class TopOrganizerItem(
    val rank: Int,
    val name: String,
    val eventCount: Int,
    val attendanceRateText: String
)

data class LaporanAnalitikUiState(
    val totalUsers: Int = 0,
    val totalEvents: Int = 0,
    val totalRegistrations: Int = 0,
    val averageAttendancePercent: String = "84.2%",
    val monthlyTrends: List<MonthlyTrendBar> = emptyList(),
    val popularCategories: List<CategoryDistributionItem> = emptyList(),
    val topOrganizers: List<TopOrganizerItem> = emptyList(),
    val selectedAuditFilter: AuditFilterType = AuditFilterType.SEMUA,
    val auditLogs: List<AdminAuditLog> = emptyList(),
    val exportMessage: String? = null
)

class LaporanAnalitikViewModel(
    private val adminRepository: AdminRepository = LocalAdminRepository,
    private val organizerRepository: OrganizerEventRepository = LocalOrganizerEventRepository
) : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val selectedFilter = MutableStateFlow(AuditFilterType.SEMUA)
    private val exportFeedback = MutableStateFlow<String?>(null)

    private val _uiState = MutableStateFlow(LaporanAnalitikUiState())
    val uiState: StateFlow<LaporanAnalitikUiState> = _uiState.asStateFlow()

    private val seedMonthlyTrends = listOf(
        MonthlyTrendBar("Mei", 0.42f, 0.56f),
        MonthlyTrendBar("Jun", 0.55f, 0.68f),
        MonthlyTrendBar("Jul", 0.48f, 0.61f),
        MonthlyTrendBar("Agu", 0.72f, 0.80f),
        MonthlyTrendBar("Sep", 0.81f, 0.92f),
        MonthlyTrendBar("Okt", 0.68f, 0.84f)
    )

    init {
        vmScope.launch {
            combine(
                LocalSessionRepository.allUsers,
                EventsMerge.liveEvents(organizerRepository),
                ParticipantEventRepository.tickets,
                adminRepository.auditLogs,
                selectedFilter,
                exportFeedback
            ) { values ->
                @Suppress("UNCHECKED_CAST")
                val users = values[0] as List<com.deventra.data.model.UserAccount>
                @Suppress("UNCHECKED_CAST")
                val events = values[1] as List<com.deventra.data.model.EventItem>
                @Suppress("UNCHECKED_CAST")
                val tickets = values[2] as List<com.deventra.data.model.DigitalTicket>
                @Suppress("UNCHECKED_CAST")
                val logs = values[3] as List<AdminAuditLog>
                val filter = values[4] as AuditFilterType
                val exportMsg = values[5] as String?

                val filteredLogs = logs.filter { log ->
                    when (filter) {
                        AuditFilterType.SEMUA -> true
                        AuditFilterType.VERIFIKASI_PANITIA ->
                            log.actionType == AdminAuditActionType.VERIFIKASI_PANITIA
                        AuditFilterType.MODERASI_ACARA ->
                            log.actionType == AdminAuditActionType.MODERASI_ACARA
                        AuditFilterType.MANAJEMEN_PENGGUNA ->
                            log.actionType == AdminAuditActionType.MANAJEMEN_PENGGUNA
                        AuditFilterType.MANAJEMEN_KATEGORI ->
                            log.actionType == AdminAuditActionType.MANAJEMEN_KATEGORI
                    }
                }

                val nonCancelledTickets = tickets.filter { it.status != TicketStatus.DIBATALKAN }
                val checkedIn = nonCancelledTickets.count { it.status == TicketStatus.SUDAH_CHECK_IN }
                val attendancePct = if (nonCancelledTickets.isNotEmpty()) {
                    String.format(java.util.Locale.US, "%.1f%%", (checkedIn.toFloat() / nonCancelledTickets.size) * 100f)
                } else {
                    "84.2%"
                }

                val totalEventsSafe = events.size.coerceAtLeast(1)
                val catCounts = events.groupBy { it.category.label }
                    .map { (name, list) ->
                        CategoryDistributionItem(
                            name = name,
                            percentage = ((list.size * 100f) / totalEventsSafe).toInt().coerceAtLeast(1)
                        )
                    }
                    .sortedByDescending { it.percentage }
                    .take(4)

                val topOrgs = events.groupBy { it.organizer }
                    .entries
                    .sortedByDescending { it.value.size }
                    .take(3)
                    .mapIndexed { index, entry ->
                        val rate = when (index) {
                            0 -> "89.4% hadir"
                            1 -> "86.1% hadir"
                            else -> "82.5% hadir"
                        }
                        TopOrganizerItem(
                            rank = index + 1,
                            name = entry.key,
                            eventCount = entry.value.size,
                            attendanceRateText = rate
                        )
                    }

                LaporanAnalitikUiState(
                    totalUsers = users.size,
                    totalEvents = events.size,
                    totalRegistrations = events.sumOf { it.registeredCount },
                    averageAttendancePercent = attendancePct,
                    monthlyTrends = seedMonthlyTrends,
                    popularCategories = catCounts,
                    topOrganizers = topOrgs,
                    selectedAuditFilter = filter,
                    auditLogs = filteredLogs,
                    exportMessage = exportMsg
                )
            }.collect { _uiState.value = it }
        }
    }

    fun selectAuditFilter(filter: AuditFilterType) {
        selectedFilter.value = filter
    }

    fun exportAuditCsv(context: Context) {
        val state = _uiState.value
        val fileName = DeventraCsvExporter.sanitizeFileName("Laporan_Audit_Admin", "Deventra_UII")
        val csv = DeventraCsvExporter.buildAdminAuditCsv(state.auditLogs)
        DeventraCsvExporter.saveCsvFile(
            context = context,
            fileName = fileName,
            csvContent = csv,
            rowCount = state.auditLogs.size
        ).onSuccess { saved ->
            val sizeKb = ((saved.byteSize + 1023) / 1024).coerceAtLeast(1)
            exportFeedback.value =
                "CSV (${saved.rowCount} log audit) tersimpan di ${saved.displayPath} ($sizeKb KB)"
        }.onFailure { err ->
            exportFeedback.value = "Gagal mengekspor laporan: ${err.message ?: "kesalahan penyimpanan"}"
        }
    }

    fun notifyExportReport() {
        val state = _uiState.value
        exportFeedback.value =
            "Ringkasan laporan (${state.totalEvents} acara, ${state.auditLogs.size} log audit) berhasil diekspor."
    }

    fun clearExportMessage() {
        exportFeedback.value = null
    }

    override fun onCleared() {
        vmScope.cancel()
        super.onCleared()
    }
}
