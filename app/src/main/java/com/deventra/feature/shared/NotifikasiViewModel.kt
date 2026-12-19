package com.deventra.feature.shared

import androidx.lifecycle.ViewModel
import com.deventra.data.model.NotificationItem
import com.deventra.data.model.forRecipient
import com.deventra.data.repository.LocalSessionRepository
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

enum class NotificationFilter(val label: String) {
    SEMUA("Semua"),
    BELUM_DIBACA("Belum Dibaca"),
    ACARA("Acara & Tiket"),
    SERTIFIKAT("Sertifikat"),
    SISTEM("Verifikasi & Sistem")
}

data class PusatNotifikasiUiState(
    val selectedFilter: NotificationFilter = NotificationFilter.SEMUA,
    val notifications: List<NotificationItem> = emptyList(),
    val unreadCount: Int = 0,
    val totalCount: Int = 0
)

class NotifikasiViewModel : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val selectedFilter = MutableStateFlow(NotificationFilter.SEMUA)

    private val _uiState = MutableStateFlow(PusatNotifikasiUiState())
    val uiState: StateFlow<PusatNotifikasiUiState> = _uiState.asStateFlow()

    init {
        combine(
            LocalSessionRepository.notifications,
            LocalSessionRepository.currentUser,
            selectedFilter
        ) { stored, user, filter ->
            val all = stored.forRecipient(user?.id)
            val filtered = when (filter) {
                NotificationFilter.SEMUA -> all
                NotificationFilter.BELUM_DIBACA -> all.filter { !it.isRead }
                NotificationFilter.ACARA -> all.filter {
                    it.category.contains("Acara", ignoreCase = true) ||
                            it.category.contains("Jadwal", ignoreCase = true) ||
                            it.category.contains("Tiket", ignoreCase = true) ||
                            it.category.contains("Pendaftaran", ignoreCase = true)
                }
                NotificationFilter.SERTIFIKAT -> all.filter {
                    it.category.contains("Sertifikat", ignoreCase = true)
                }
                NotificationFilter.SISTEM -> all.filter {
                    it.category.contains("Verifikasi", ignoreCase = true) ||
                            it.category.contains("Sistem", ignoreCase = true) ||
                            it.category.contains("Pengumuman", ignoreCase = true) ||
                            it.category.contains("Admin", ignoreCase = true)
                }
            }
            _uiState.update {
                PusatNotifikasiUiState(
                    selectedFilter = filter,
                    notifications = filtered,
                    unreadCount = all.count { !it.isRead },
                    totalCount = all.size
                )
            }
        }.launchIn(vmScope)

        LocalSessionRepository.accountChanges
            .onEach { selectedFilter.value = NotificationFilter.SEMUA }
            .launchIn(vmScope)
    }

    override fun onCleared() {
        vmScope.cancel()
        super.onCleared()
    }

    fun selectFilter(filter: NotificationFilter) {
        selectedFilter.value = filter
    }

    fun markRead(id: String) {
        LocalSessionRepository.markNotificationRead(id)
    }

    fun markAllRead() {
        LocalSessionRepository.markAllNotificationsRead()
    }
}