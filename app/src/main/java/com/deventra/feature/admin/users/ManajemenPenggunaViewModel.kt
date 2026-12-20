package com.deventra.feature.admin.users

import androidx.lifecycle.ViewModel
import com.deventra.data.model.OrganizerVerificationStatus
import com.deventra.data.model.UserAccount
import com.deventra.data.model.UserAccountStatus
import com.deventra.data.model.UserRole
import com.deventra.data.repository.AdminRepository
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalSessionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

enum class UserRoleFilter(val label: String) {
    SEMUA("Semua Peran"),
    PESERTA("Peserta"),
    PANITIA_TERVERIFIKASI("Panitia Terverifikasi")
}

enum class UserStatusFilter(val label: String) {
    SEMUA("Semua Status"),
    AKTIF("Aktif"),
    NONAKTIF("Nonaktif")
}

data class ManajemenPenggunaUiState(
    val searchQuery: String = "",
    val roleFilter: UserRoleFilter = UserRoleFilter.SEMUA,
    val statusFilter: UserStatusFilter = UserStatusFilter.SEMUA,
    val users: List<UserAccount> = emptyList(),
    val totalCount: Int = 0,
    val organizerCount: Int = 0,
    val inactiveCount: Int = 0,
    val selectedUserForDetail: UserAccount? = null,
    val feedbackMessage: String? = null
)

class ManajemenPenggunaViewModel(
    private val adminRepository: AdminRepository = LocalAdminRepository
) : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    private val searchQuery = MutableStateFlow("")
    private val roleFilter = MutableStateFlow(UserRoleFilter.SEMUA)
    private val statusFilter = MutableStateFlow(UserStatusFilter.SEMUA)
    private val selectedUserId = MutableStateFlow<String?>(null)
    private val feedbackMessage = MutableStateFlow<String?>(null)

    private val _uiState = MutableStateFlow(ManajemenPenggunaUiState())
    val uiState: StateFlow<ManajemenPenggunaUiState> = _uiState.asStateFlow()

    init {
        vmScope.launch {
            combine(
                LocalSessionRepository.allUsers,
                searchQuery,
                roleFilter,
                statusFilter,
                selectedUserId,
                feedbackMessage
            ) { values ->
                @Suppress("UNCHECKED_CAST")
                val users = values[0] as List<UserAccount>
                val query = values[1] as String
                val roleF = values[2] as UserRoleFilter
                val statusF = values[3] as UserStatusFilter
                val selectedId = values[4] as String?
                val feedback = values[5] as String?

                val manageableUsers = users.filter { it.role != UserRole.ADMIN }
                val q = query.trim().lowercase()
                val filtered = manageableUsers.filter { user ->
                    val matchRole = when (roleF) {
                        UserRoleFilter.SEMUA -> true
                        UserRoleFilter.PESERTA -> user.role == UserRole.PESERTA
                        UserRoleFilter.PANITIA_TERVERIFIKASI ->
                            user.role == UserRole.PANITIA ||
                                user.organizerStatus == OrganizerVerificationStatus.TERVERIFIKASI
                    }
                    val matchStatus = when (statusF) {
                        UserStatusFilter.SEMUA -> true
                        UserStatusFilter.AKTIF -> user.accountStatus == UserAccountStatus.AKTIF
                        UserStatusFilter.NONAKTIF -> user.accountStatus == UserAccountStatus.NONAKTIF
                    }
                    val matchQuery = q.isEmpty() ||
                        user.name.lowercase().contains(q) ||
                        user.email.lowercase().contains(q) ||
                        user.nim.lowercase().contains(q)
                    matchRole && matchStatus && matchQuery
                }

                ManajemenPenggunaUiState(
                    searchQuery = query,
                    roleFilter = roleF,
                    statusFilter = statusF,
                    users = filtered,
                    totalCount = manageableUsers.size,
                    organizerCount = manageableUsers.count {
                        it.role == UserRole.PANITIA ||
                            it.organizerStatus == OrganizerVerificationStatus.TERVERIFIKASI
                    },
                    inactiveCount = manageableUsers.count { it.accountStatus == UserAccountStatus.NONAKTIF },
                    selectedUserForDetail = selectedId?.let { id -> manageableUsers.firstOrNull { it.id == id } },
                    feedbackMessage = feedback
                )
            }.collect { _uiState.value = it }
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onRoleFilterSelected(filter: UserRoleFilter) {
        roleFilter.value = filter
    }

    fun onStatusFilterSelected(filter: UserStatusFilter) {
        statusFilter.value = filter
    }

    fun openUserDetail(userId: String) {
        selectedUserId.value = userId
    }

    fun closeUserDetail() {
        selectedUserId.value = null
    }

    fun toggleUserStatus(user: UserAccount) {
        val admin = LocalSessionRepository.currentUser.value
        val nextStatus = if (user.accountStatus == UserAccountStatus.AKTIF) {
            UserAccountStatus.NONAKTIF
        } else {
            UserAccountStatus.AKTIF
        }
        adminRepository.updateUserAccountStatus(user.id, nextStatus, admin)
            .onSuccess { updated ->
                feedbackMessage.value = "Status ${updated.name} diperbarui menjadi ${updated.accountStatus.label}."
            }
            .onFailure { err ->
                feedbackMessage.value = err.message
            }
    }

    fun toggleOrganizerAccess(user: UserAccount) {
        val admin = LocalSessionRepository.currentUser.value
        val currentlyOrganizer = user.role == UserRole.PANITIA ||
            user.organizerStatus == OrganizerVerificationStatus.TERVERIFIKASI
        adminRepository.updateUserOrganizerAccess(user.id, !currentlyOrganizer, admin)
            .onSuccess { updated ->
                feedbackMessage.value = if (!currentlyOrganizer) {
                    "${updated.name} kini memiliki izin Panitia Terverifikasi."
                } else {
                    "Izin Panitia ${updated.name} dicabut kembali ke Peserta."
                }
            }
            .onFailure { err ->
                feedbackMessage.value = err.message
            }
    }

    fun clearFeedback() {
        feedbackMessage.value = null
    }

    override fun onCleared() {
        vmScope.cancel()
    }
}
