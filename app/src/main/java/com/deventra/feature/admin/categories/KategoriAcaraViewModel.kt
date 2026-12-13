package com.deventra.feature.admin.categories

import androidx.lifecycle.ViewModel
import com.deventra.data.model.EventCategoryConfig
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

data class CategoryWithCount(
    val config: EventCategoryConfig,
    val eventCount: Int
)

data class KategoriAcaraUiState(
    val categories: List<CategoryWithCount> = emptyList(),
    val totalCount: Int = 0,
    val activeCount: Int = 0,
    val isDialogVisible: Boolean = false,
    val editingCategoryId: String? = null,
    val nameInput: String = "",
    val descriptionInput: String = "",
    val dialogError: String? = null,
    val feedbackMessage: String? = null
)

class KategoriAcaraViewModel(
    private val adminRepository: AdminRepository = LocalAdminRepository,
    private val organizerRepository: OrganizerEventRepository = LocalOrganizerEventRepository
) : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    private val _uiState = MutableStateFlow(KategoriAcaraUiState())
    val uiState: StateFlow<KategoriAcaraUiState> = _uiState.asStateFlow()

    init {
        vmScope.launch {
            combine(
                adminRepository.categories,
                organizerRepository.managedEvents
            ) { cats, events ->
                cats.map { cfg ->
                    val count = events.count { evt ->
                        cfg.linkedCategory == evt.category ||
                            evt.category.label.equals(cfg.name, ignoreCase = true)
                    }
                    CategoryWithCount(config = cfg, eventCount = count)
                }
            }.collect { items ->
                _uiState.update { state ->
                    state.copy(
                        categories = items,
                        totalCount = items.size,
                        activeCount = items.count { it.config.isActive }
                    )
                }
            }
        }
    }

    fun openAddDialog() {
        _uiState.update {
            it.copy(
                isDialogVisible = true,
                editingCategoryId = null,
                nameInput = "",
                descriptionInput = "",
                dialogError = null
            )
        }
    }

    fun openEditDialog(category: EventCategoryConfig) {
        _uiState.update {
            it.copy(
                isDialogVisible = true,
                editingCategoryId = category.id,
                nameInput = category.name,
                descriptionInput = category.description,
                dialogError = null
            )
        }
    }

    fun closeDialog() {
        _uiState.update { it.copy(isDialogVisible = false, dialogError = null) }
    }

    fun onNameInputChange(value: String) {
        _uiState.update { it.copy(nameInput = value, dialogError = null) }
    }

    fun onDescriptionInputChange(value: String) {
        _uiState.update { it.copy(descriptionInput = value, dialogError = null) }
    }

    fun saveCategoryDialog() {
        val state = _uiState.value
        val admin = LocalSessionRepository.currentUser.value
        val result = if (state.editingCategoryId == null) {
            adminRepository.addCategory(state.nameInput, state.descriptionInput, admin)
        } else {
            adminRepository.editCategory(
                categoryId = state.editingCategoryId,
                name = state.nameInput,
                description = state.descriptionInput,
                admin = admin
            )
        }
        result.onSuccess { saved ->
            _uiState.update {
                it.copy(
                    isDialogVisible = false,
                    dialogError = null,
                    feedbackMessage = if (state.editingCategoryId == null) {
                        "Kategori \"${saved.name}\" berhasil ditambahkan."
                    } else {
                        "Kategori \"${saved.name}\" berhasil diperbarui."
                    }
                )
            }
        }.onFailure { err ->
            _uiState.update { it.copy(dialogError = err.message) }
        }
    }

    fun toggleCategoryActive(category: EventCategoryConfig, active: Boolean) {
        val admin = LocalSessionRepository.currentUser.value
        adminRepository.setCategoryActive(category.id, active, admin)
            .onSuccess { updated ->
                _uiState.update {
                    it.copy(
                        feedbackMessage = if (updated.isActive) {
                            "Kategori \"${updated.name}\" diaktifkan."
                        } else {
                            "Kategori \"${updated.name}\" dinonaktifkan."
                        }
                    )
                }
            }
            .onFailure { err ->
                _uiState.update { it.copy(feedbackMessage = err.message) }
            }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    override fun onCleared() {
        vmScope.cancel()
        super.onCleared()
    }
}
