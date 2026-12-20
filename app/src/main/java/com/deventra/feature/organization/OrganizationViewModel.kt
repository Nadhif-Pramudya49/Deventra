package com.deventra.feature.organization

import androidx.lifecycle.ViewModel
import com.deventra.data.model.OfficialAccountRequest
import com.deventra.data.model.OfficialAccountRequestInput
import com.deventra.data.model.OfficialOrganization
import com.deventra.data.model.OfficialRequestType
import com.deventra.data.model.OrganizationAdminStatus
import com.deventra.data.model.OrganizationAdminTenure
import com.deventra.data.model.OrganizationUnitType
import com.deventra.data.model.OrganizerVerificationStatus
import com.deventra.data.model.UserAccount
import com.deventra.data.repository.LocalOrganizationRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.OrganizationRepository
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

enum class OfficialRequestFilter(val label: String) {
    SEMUA("Semua"),
    MENUNGGU("Menunggu"),
    TERVERIFIKASI("Terverifikasi"),
    DITOLAK("Ditolak")
}

data class OrganizationDirectoryUiState(
    val organizations: List<OfficialOrganization> = emptyList(),
    val tenuresByOrg: Map<String, List<OrganizationAdminTenure>> = emptyMap(),
    val requests: List<OfficialAccountRequest> = emptyList(),
    val pendingRequestCount: Int = 0,
    val searchQuery: String = "",
    val requestFilter: OfficialRequestFilter = OfficialRequestFilter.SEMUA,
    val feedbackMessage: String? = null
) {
    val filteredOrganizations: List<OfficialOrganization>
        get() {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) return organizations
            return organizations.filter { org ->
                val orgTenures = tenuresByOrg[org.id].orEmpty()
                org.name.lowercase().contains(q) ||
                    org.primaryLocation.lowercase().contains(q) ||
                    org.unitType.label.lowercase().contains(q) ||
                    orgTenures.any { it.adminName.lowercase().contains(q) }
            }
        }

    val filteredRequests: List<OfficialAccountRequest>
        get() = requests.filter { req ->
            when (requestFilter) {
                OfficialRequestFilter.SEMUA -> true
                OfficialRequestFilter.MENUNGGU -> req.status == OrganizerVerificationStatus.MENUNGGU
                OfficialRequestFilter.TERVERIFIKASI -> req.status == OrganizerVerificationStatus.TERVERIFIKASI
                OfficialRequestFilter.DITOLAK -> req.status == OrganizerVerificationStatus.DITOLAK
            }
        }
}

data class OfficialRequestFormUiState(
    val requestType: OfficialRequestType = OfficialRequestType.BUAT_AKUN_OFFICIAL,
    val targetOrganizationId: String? = null,
    val organizationName: String = "",
    val unitType: OrganizationUnitType = OrganizationUnitType.FAKULTAS,
    val primaryLocation: String = "",
    val facultyParent: String = "",
    val organizationDescription: String = "",
    val roleTitle: String = "Admin Utama",
    val replacesTenureId: String? = null,
    val mandateLetterNumber: String = "",
    val mandateDocumentName: String = "",
    val mandateDocumentUri: String? = null,
    val notes: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class OrganizationViewModel(
    private val organizationRepository: OrganizationRepository = LocalOrganizationRepository
) : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val searchQuery = MutableStateFlow("")
    private val requestFilter = MutableStateFlow(OfficialRequestFilter.SEMUA)
    private val feedbackMessage = MutableStateFlow<String?>(null)

    private val _directoryState = MutableStateFlow(OrganizationDirectoryUiState())
    val directoryState: StateFlow<OrganizationDirectoryUiState> = _directoryState.asStateFlow()

    private val _formState = MutableStateFlow(OfficialRequestFormUiState())
    val formState: StateFlow<OfficialRequestFormUiState> = _formState.asStateFlow()

    init {
        vmScope.launch {
            combine(
                organizationRepository.organizations,
                organizationRepository.tenures,
                organizationRepository.requests,
                searchQuery,
                requestFilter,
                feedbackMessage
            ) { values ->
                @Suppress("UNCHECKED_CAST")
                val orgs = values[0] as List<OfficialOrganization>
                @Suppress("UNCHECKED_CAST")
                val tenures = values[1] as List<OrganizationAdminTenure>
                @Suppress("UNCHECKED_CAST")
                val reqs = values[2] as List<OfficialAccountRequest>
                val query = values[3] as String
                val filter = values[4] as OfficialRequestFilter
                val feedback = values[5] as String?

                OrganizationDirectoryUiState(
                    organizations = orgs,
                    tenuresByOrg = tenures.groupBy { it.organizationId },
                    requests = reqs,
                    pendingRequestCount = reqs.count { it.status == OrganizerVerificationStatus.MENUNGGU },
                    searchQuery = query,
                    requestFilter = filter,
                    feedbackMessage = feedback
                )
            }.collect { _directoryState.value = it }
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onRequestFilterSelected(filter: OfficialRequestFilter) {
        requestFilter.value = filter
    }

    fun prefillForOrganization(organizationId: String?) {
        val org = organizationId?.let(organizationRepository::findOrganizationById)
        if (org != null) {
            val activeCount = organizationRepository.getTenuresForOrganization(org.id)
                .count { it.status == OrganizationAdminStatus.AKTIF }
            val defaultType = if (activeCount >= org.maxActiveAdmins) {
                OfficialRequestType.GANTI_ADMIN
            } else {
                OfficialRequestType.TAMBAH_ADMIN
            }
            _formState.update {
                it.copy(
                    requestType = defaultType,
                    targetOrganizationId = org.id,
                    organizationName = org.name,
                    unitType = org.unitType,
                    primaryLocation = org.primaryLocation,
                    facultyParent = org.facultyParent,
                    roleTitle = "Admin ${activeCount + 1}",
                    replacesTenureId = null,
                    errorMessage = null,
                    successMessage = null
                )
            }
        } else {
            _formState.update {
                it.copy(
                    requestType = OfficialRequestType.BUAT_AKUN_OFFICIAL,
                    targetOrganizationId = null,
                    replacesTenureId = null,
                    errorMessage = null,
                    successMessage = null
                )
            }
        }
    }

    fun onRequestTypeSelected(type: OfficialRequestType) {
        _formState.update {
            it.copy(
                requestType = type,
                roleTitle = when (type) {
                    OfficialRequestType.BUAT_AKUN_OFFICIAL -> "Admin Utama"
                    OfficialRequestType.TAMBAH_ADMIN -> "Admin 2"
                    OfficialRequestType.GANTI_ADMIN -> "Admin Pengganti"
                },
                replacesTenureId = if (type == OfficialRequestType.GANTI_ADMIN) it.replacesTenureId else null,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun onTargetOrganizationSelected(organizationId: String) {
        val org = organizationRepository.findOrganizationById(organizationId) ?: return
        _formState.update {
            it.copy(
                targetOrganizationId = org.id,
                organizationName = org.name,
                unitType = org.unitType,
                primaryLocation = org.primaryLocation,
                facultyParent = org.facultyParent,
                replacesTenureId = null,
                errorMessage = null
            )
        }
    }

    fun onOrganizationNameChange(value: String) {
        _formState.update { it.copy(organizationName = value, errorMessage = null) }
    }

    fun onUnitTypeSelected(unitType: OrganizationUnitType) {
        _formState.update { it.copy(unitType = unitType) }
    }

    fun onPrimaryLocationChange(value: String) {
        _formState.update { it.copy(primaryLocation = value) }
    }

    fun onFacultyParentChange(value: String) {
        _formState.update { it.copy(facultyParent = value) }
    }

    fun onDescriptionChange(value: String) {
        _formState.update { it.copy(organizationDescription = value) }
    }

    fun onRoleTitleChange(value: String) {
        _formState.update { it.copy(roleTitle = value) }
    }

    fun onReplacedTenureSelected(tenureId: String) {
        _formState.update { it.copy(replacesTenureId = tenureId, errorMessage = null) }
    }

    fun onMandateLetterNumberChange(value: String) {
        _formState.update { it.copy(mandateLetterNumber = value, errorMessage = null) }
    }

    fun onMandateDocumentSelected(name: String, uri: String? = null) {
        _formState.update {
            it.copy(
                mandateDocumentName = name,
                mandateDocumentUri = uri,
                errorMessage = null
            )
        }
    }

    fun onNotesChange(value: String) {
        _formState.update { it.copy(notes = value) }
    }

    fun submitRequest(applicant: UserAccount?) {
        val user = applicant ?: LocalSessionRepository.currentUser.value
        if (user == null) {
            _formState.update { it.copy(errorMessage = "Silakan masuk terlebih dahulu.") }
            return
        }
        val current = _formState.value
        val result = organizationRepository.submitOfficialAccountRequest(
            applicant = user,
            input = OfficialAccountRequestInput(
                requestType = current.requestType,
                targetOrganizationId = current.targetOrganizationId,
                organizationName = current.organizationName,
                unitType = current.unitType,
                primaryLocation = current.primaryLocation,
                facultyParent = current.facultyParent,
                organizationDescription = current.organizationDescription,
                roleTitle = current.roleTitle,
                replacesTenureId = current.replacesTenureId,
                mandateLetterNumber = current.mandateLetterNumber,
                mandateDocumentName = current.mandateDocumentName,
                mandateDocumentUri = current.mandateDocumentUri,
                notes = current.notes
            )
        )
        result.fold(
            onSuccess = { created ->
                _formState.value = OfficialRequestFormUiState(
                    requestType = current.requestType,
                    successMessage = "Permohonan ${created.requestType.label} untuk ${created.organizationName} berhasil dikirim ke Admin Kampus."
                )
            },
            onFailure = { error ->
                _formState.update { it.copy(errorMessage = error.message ?: "Gagal mengirim permohonan.") }
            }
        )
    }

    fun approveRequest(requestId: String) {
        val admin = LocalSessionRepository.currentUser.value
        val result = organizationRepository.approveOfficialAccountRequest(requestId, admin)
        feedbackMessage.value = result.fold(
            onSuccess = { "${it.requestType.label} untuk ${it.organizationName} disetujui." },
            onFailure = { it.message ?: "Gagal menyetujui permohonan." }
        )
    }

    fun rejectRequest(requestId: String, reason: String) {
        val admin = LocalSessionRepository.currentUser.value
        val result = organizationRepository.rejectOfficialAccountRequest(requestId, reason, admin)
        feedbackMessage.value = result.fold(
            onSuccess = { "Permohonan ${it.organizationName} ditolak." },
            onFailure = { it.message ?: "Gagal menolak permohonan." }
        )
    }

    fun endTenure(tenureId: String, reason: String) {
        val admin = LocalSessionRepository.currentUser.value
        val result = organizationRepository.endAdminTenure(tenureId, reason, admin)
        feedbackMessage.value = result.fold(
            onSuccess = { "Masa jabatan ${it.adminName} resmi diakhiri." },
            onFailure = { it.message ?: "Gagal mengakhiri masa jabatan." }
        )
    }

    fun clearFeedback() {
        feedbackMessage.value = null
    }

    fun clearFormMessages() {
        _formState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    override fun onCleared() {
        vmScope.cancel()
        super.onCleared()
    }
}
