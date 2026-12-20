package com.deventra.feature.participant.profile

import androidx.lifecycle.ViewModel
import com.deventra.R
import com.deventra.core.auth.NoSessionAccount
import com.deventra.core.auth.RoleAccessManager
import com.deventra.core.time.DeventraDates
import com.deventra.data.model.OrganizationAdminStatus
import com.deventra.data.model.OrganizerVerificationRequest
import com.deventra.data.model.OrganizerVerificationStatus
import com.deventra.data.model.UiiFaculties
import com.deventra.data.model.UserAccount
import com.deventra.data.model.phoneNumberError
import com.deventra.data.model.unreadCountFor
import com.deventra.data.remote.DeventraBackend
import com.deventra.data.repository.LocalOrganizationRepository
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
import kotlinx.coroutines.launch

data class ProfilUiState(
    val user: UserAccount = NoSessionAccount,
    val unreadNotificationCount: Int = 0,
    val canSwitchToOrganizerMode: Boolean = false,
    val requiresOrganizerVerification: Boolean = true,
    val hasPendingOrganizerVerification: Boolean = false,
    val latestVerificationRequest: OrganizerVerificationRequest? = null
)

data class EditProfilUiState(
    val userId: String = "",
    val fullName: String = "",
    val faculty: String = "",
    val studyProgram: String = "",
    val phoneNumber: String = "",
    val bio: String = "",
    val nim: String = "",
    val email: String = "",
    val avatarUrl: String? = null,
    val localAvatarRes: Int = R.drawable.avatar_ahmad_fauzan,
    val avatarChanged: Boolean = false,
    val avatarError: String? = null,
    val nameError: String? = null,
    val facultyError: String? = null,
    val studyProgramError: String? = null,
    val phoneError: String? = null,
    val isSaved: Boolean = false
) {
    /** Daftar fakultas UII; fakultas lama di luar daftar (mis. unit Admin) tetap bisa dipertahankan. */
    val facultyOptions: List<String>
        get() = if (faculty.isBlank() || faculty in UiiFaculties.faculties) {
            UiiFaculties.faculties
        } else {
            listOf(faculty) + UiiFaculties.faculties
        }

    val studyProgramOptions: List<String>
        get() = UiiFaculties.programsOf(faculty)
}

data class OrganizerVerificationUiState(
    val organizationName: String = "",
    val position: String = "",
    val facultyUnit: String = "",
    val selectedDocument: String = "SK_Kepanitiaan_UII_${DeventraDates.currentYear()}.pdf",
    val notes: String = "",
    val organizationError: String? = null,
    val positionError: String? = null,
    val facultyUnitError: String? = null,
    val status: OrganizerVerificationStatus = OrganizerVerificationStatus.BELUM_MENGAJUKAN,
    val isSubmitted: Boolean = false
)

class ProfilViewModel : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val _profilState = MutableStateFlow(ProfilUiState())
    val profilState: StateFlow<ProfilUiState> = _profilState.asStateFlow()

    private val _editState = MutableStateFlow(EditProfilUiState())
    val editState: StateFlow<EditProfilUiState> = _editState.asStateFlow()

    private val _verificationState = MutableStateFlow(OrganizerVerificationUiState())
    val verificationState: StateFlow<OrganizerVerificationUiState> = _verificationState.asStateFlow()

    init {
        combine(
            LocalSessionRepository.currentUser,
            LocalSessionRepository.notifications,
            LocalSessionRepository.verificationRequests,
            LocalOrganizationRepository.tenures,
            LocalOrganizationRepository.requests
        ) { currentUser, notifications, requests, tenures, officialRequests ->
            val user = currentUser ?: NoSessionAccount
            val canSwitch = RoleAccessManager.canSwitchToOrganizerMode(user)
            val isPending = !canSwitch && (
                user.organizerStatus == OrganizerVerificationStatus.MENUNGGU ||
                    officialRequests.any {
                        it.applicantUserId == user.id && it.status == OrganizerVerificationStatus.MENUNGGU
                    } ||
                    tenures.any {
                        it.userId == user.id && it.status == OrganizationAdminStatus.MENUNGGU_VERIFIKASI
                    }
                )
            _profilState.value = ProfilUiState(
                user = user,
                unreadNotificationCount = notifications.unreadCountFor(currentUser?.id),
                canSwitchToOrganizerMode = canSwitch,
                requiresOrganizerVerification = RoleAccessManager.requiresOrganizerVerification(user),
                hasPendingOrganizerVerification = isPending,
                latestVerificationRequest = currentUser?.let { requests[it.id] }
            )
            _verificationState.update { it.copy(status = user.organizerStatus) }
        }.launchIn(vmScope)

        LocalSessionRepository.accountChanges
            .onEach {
                _editState.value = EditProfilUiState()
                _verificationState.value = OrganizerVerificationUiState(
                    status = _profilState.value.user.organizerStatus
                )
            }
            .launchIn(vmScope)
    }

    override fun onCleared() {
        vmScope.cancel()
    }

    fun prepareEditProfile() {
        val user = _profilState.value.user
        _editState.value = EditProfilUiState(
            userId = user.id,
            fullName = user.name,
            faculty = user.faculty.takeUnless { it == "-" }.orEmpty(),
            studyProgram = user.studyProgram,
            phoneNumber = user.phoneNumber,
            bio = user.bio,
            nim = user.nim,
            email = user.email,
            avatarUrl = user.avatarUrl,
            localAvatarRes = if (user.localAvatarRes != 0) user.localAvatarRes else R.drawable.avatar_ahmad_fauzan,
            avatarChanged = false,
            avatarError = null,
            isSaved = false
        )
    }

    fun onEditAvatarSelected(avatarUri: String) {
        _editState.update {
            it.copy(
                avatarUrl = avatarUri,
                avatarChanged = true,
                avatarError = null,
                isSaved = false
            )
        }
    }

    fun onResetAvatar() {
        _editState.update {
            it.copy(
                avatarUrl = null,
                localAvatarRes = R.drawable.avatar_ahmad_fauzan,
                avatarChanged = true,
                avatarError = null,
                isSaved = false
            )
        }
    }

    fun onEditAvatarError(message: String) {
        _editState.update { it.copy(avatarError = message, isSaved = false) }
    }

    fun onEditNameChange(value: String) {
        _editState.update { it.copy(fullName = value, nameError = null, isSaved = false) }
    }

    /** Ganti fakultas mengosongkan prodi, karena daftar prodinya ikut berganti. */
    fun onEditFacultyChange(value: String) {
        _editState.update {
            if (it.faculty == value) return@update it
            it.copy(
                faculty = value,
                studyProgram = "",
                facultyError = null,
                studyProgramError = null,
                isSaved = false
            )
        }
    }

    fun onEditStudyProgramChange(value: String) {
        _editState.update { it.copy(studyProgram = value, studyProgramError = null, isSaved = false) }
    }

    fun onEditPhoneChange(value: String) {
        _editState.update { it.copy(phoneNumber = value, phoneError = null, isSaved = false) }
    }

    fun onEditBioChange(value: String) {
        _editState.update { it.copy(bio = value, isSaved = false) }
    }

    fun saveProfile() {
        val current = _editState.value
        val name = current.fullName.trim()
        val faculty = current.faculty.trim()
        val studyProgram = current.studyProgram.trim()
        val phone = current.phoneNumber.trim()

        val nameError = if (name.length < 3) "Nama lengkap minimal 3 karakter." else null
        val facultyError = if (faculty.isBlank()) "Pilih fakultas." else null
        // Prodi wajib untuk fakultas UII; unit di luar daftar (mis. Direktorat untuk Admin) tidak punya prodi.
        val studyProgramError = if (
            faculty in UiiFaculties.faculties && !UiiFaculties.isValidPair(faculty, studyProgram)
        ) {
            "Pilih program studi."
        } else {
            null
        }
        val phoneError = phoneNumberError(phone)

        if (listOf(nameError, facultyError, studyProgramError, phoneError).any { it != null }) {
            _editState.update {
                it.copy(
                    nameError = nameError,
                    facultyError = facultyError,
                    studyProgramError = studyProgramError,
                    phoneError = phoneError,
                    isSaved = false
                )
            }
            return
        }

        LocalSessionRepository.updateProfile(
            name = name,
            faculty = faculty,
            studyProgram = if (faculty in UiiFaculties.faculties) studyProgram else "",
            phoneNumber = phone,
            bio = current.bio.trim(),
            avatarUrl = current.avatarUrl,
            updateAvatar = current.avatarChanged
        )
        _editState.update { it.copy(isSaved = true, avatarChanged = false, avatarError = null) }
    }

    fun prepareVerificationForm() {
        val user = _profilState.value.user
        val existingReq = _profilState.value.latestVerificationRequest
        _verificationState.value = OrganizerVerificationUiState(
            organizationName = existingReq?.organizationName ?: user.organizationName.orEmpty(),
            position = existingReq?.position.orEmpty(),
            facultyUnit = existingReq?.facultyUnit ?: user.faculty,
            selectedDocument = existingReq?.documentFileName ?: "SK_Kepanitiaan_UII_${DeventraDates.currentYear()}.pdf",
            notes = existingReq?.notes.orEmpty(),
            status = user.organizerStatus,
            isSubmitted = false
        )
    }

    fun onVerificationOrgChange(value: String) {
        _verificationState.update { it.copy(organizationName = value, organizationError = null, isSubmitted = false) }
    }

    fun onVerificationPositionChange(value: String) {
        _verificationState.update { it.copy(position = value, positionError = null, isSubmitted = false) }
    }

    fun onVerificationFacultyChange(value: String) {
        _verificationState.update { it.copy(facultyUnit = value, facultyUnitError = null, isSubmitted = false) }
    }

    fun onVerificationDocumentSelected(fileName: String) {
        _verificationState.update { it.copy(selectedDocument = fileName, isSubmitted = false) }
    }

    fun onVerificationNotesChange(value: String) {
        _verificationState.update { it.copy(notes = value, isSubmitted = false) }
    }

    fun submitVerification() {
        val current = _verificationState.value
        val orgError = if (current.organizationName.trim().length < 3) {
            "Nama organisasi / UKM wajib diisi."
        } else null
        val posError = if (current.position.trim().length < 2) {
            "Jabatan kepanitiaan wajib diisi."
        } else null
        val facError = if (current.facultyUnit.trim().isBlank()) {
            "Fakultas / unit pembina wajib diisi."
        } else null

        if (orgError != null || posError != null || facError != null) {
            _verificationState.update {
                it.copy(
                    organizationError = orgError,
                    positionError = posError,
                    facultyUnitError = facError,
                    isSubmitted = false
                )
            }
            return
        }

        LocalSessionRepository.submitOrganizerVerification(
            organizationName = current.organizationName,
            position = current.position,
            facultyUnit = current.facultyUnit,
            documentFileName = current.selectedDocument,
            notes = current.notes
        )
        _verificationState.update {
            it.copy(
                status = OrganizerVerificationStatus.MENUNGGU,
                isSubmitted = true
            )
        }
    }

    fun logout() {
        val online = DeventraBackend.onlineSession
        if (DeventraBackend.isOnline && online != null) {
            // Di scope aplikasi: pengiriman data terakhir tetap selesai walau layar sudah berganti.
            DeventraBackend.appScope.launch { online.logout() }
            return
        }
        LocalSessionRepository.logout()
    }
}
