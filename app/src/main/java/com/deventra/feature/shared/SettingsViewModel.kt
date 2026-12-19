package com.deventra.feature.shared

import androidx.lifecycle.ViewModel
import com.deventra.data.model.FaqItem
import com.deventra.data.model.NotificationPreferences
import com.deventra.data.model.PrivacyPreferences
import com.deventra.data.remote.DeventraBackend
import com.deventra.data.repository.AuthResult
import com.deventra.data.repository.LocalSessionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PengaturanNotifikasiUiState(
    val prefs: NotificationPreferences = NotificationPreferences(),
    val isSaved: Boolean = false
)

data class PengaturanPrivasiUiState(
    val prefs: PrivacyPreferences = PrivacyPreferences(),
    val oldPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val oldPasswordError: String? = null,
    val newPasswordError: String? = null,
    val confirmPasswordError: String? = null,
    val passwordMessage: String? = null,
    val isPasswordSuccess: Boolean = false,
    val isPrivacySaved: Boolean = false
)

data class BantuanDukunganUiState(
    val faqs: List<FaqItem> = LocalSessionRepository.faqItems,
    val expandedFaqId: String? = "faq-1",
    val subject: String = "",
    val message: String = "",
    val subjectError: String? = null,
    val messageError: String? = null,
    val isSubmitted: Boolean = false
)

class SettingsViewModel : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    private val _notifSettingsState = MutableStateFlow(PengaturanNotifikasiUiState())
    val notifSettingsState: StateFlow<PengaturanNotifikasiUiState> =
        _notifSettingsState.asStateFlow()

    private val _privacyState = MutableStateFlow(PengaturanPrivasiUiState())
    val privacyState: StateFlow<PengaturanPrivasiUiState> = _privacyState.asStateFlow()

    private val _helpState = MutableStateFlow(BantuanDukunganUiState())
    val helpState: StateFlow<BantuanDukunganUiState> = _helpState.asStateFlow()

    init {
        LocalSessionRepository.notificationPrefs
            .onEach { prefs ->
                _notifSettingsState.update { it.copy(prefs = prefs) }
            }
            .launchIn(vmScope)

        LocalSessionRepository.privacyPrefs
            .onEach { prefs ->
                _privacyState.update { it.copy(prefs = prefs) }
            }
            .launchIn(vmScope)

        LocalSessionRepository.accountChanges
            .onEach {
                _notifSettingsState.update { it.copy(isSaved = false) }
                _privacyState.update { PengaturanPrivasiUiState(prefs = it.prefs) }
                _helpState.value = BantuanDukunganUiState()
            }
            .launchIn(vmScope)
    }

    override fun onCleared() {
        vmScope.cancel()
        super.onCleared()
    }

    fun updateNotifPrefs(transform: (NotificationPreferences) -> NotificationPreferences) {
        val updated = transform(_notifSettingsState.value.prefs)
        LocalSessionRepository.updateNotificationPrefs(updated)
        _notifSettingsState.update { it.copy(prefs = updated, isSaved = false) }
    }

    fun saveNotifPrefs() {
        LocalSessionRepository.updateNotificationPrefs(_notifSettingsState.value.prefs)
        _notifSettingsState.update { it.copy(isSaved = true) }
    }

    fun updatePrivacyPrefs(transform: (PrivacyPreferences) -> PrivacyPreferences) {
        val updated = transform(_privacyState.value.prefs)
        LocalSessionRepository.updatePrivacyPrefs(updated)
        _privacyState.update { it.copy(prefs = updated, isPrivacySaved = true) }
    }

    fun onOldPasswordChange(value: String) {
        _privacyState.update {
            it.copy(oldPassword = value, oldPasswordError = null, passwordMessage = null)
        }
    }

    fun onNewPasswordChange(value: String) {
        _privacyState.update {
            it.copy(newPassword = value, newPasswordError = null, passwordMessage = null)
        }
    }

    fun onConfirmPasswordChange(value: String) {
        _privacyState.update {
            it.copy(confirmPassword = value, confirmPasswordError = null, passwordMessage = null)
        }
    }

    fun submitChangePassword() {
        val current = _privacyState.value
        val oldErr = if (current.oldPassword.isBlank()) "Kata sandi saat ini wajib diisi." else null
        val newErr = if (current.newPassword.length < 8) "Kata sandi baru minimal 8 karakter." else null
        val confirmErr = if (current.confirmPassword != current.newPassword) {
            "Konfirmasi kata sandi tidak cocok."
        } else null

        if (oldErr != null || newErr != null || confirmErr != null) {
            _privacyState.update {
                it.copy(
                    oldPasswordError = oldErr,
                    newPasswordError = newErr,
                    confirmPasswordError = confirmErr,
                    passwordMessage = null,
                    isPasswordSuccess = false
                )
            }
            return
        }

        val online = DeventraBackend.onlineSession
        val email = LocalSessionRepository.currentUser.value?.email
        if (DeventraBackend.isOnline && online != null && email != null) {
            vmScope.launch {
                applyPasswordResult(online.changePassword(email, current.oldPassword, current.newPassword))
            }
            return
        }
        applyPasswordResult(LocalSessionRepository.changePassword(current.oldPassword, current.newPassword))
    }

    private fun applyPasswordResult(result: AuthResult) {
        when (result) {
            is AuthResult.Success -> {
                _privacyState.update {
                    it.copy(
                        oldPassword = "",
                        newPassword = "",
                        confirmPassword = "",
                        passwordMessage = "Kata sandi akun berhasil diperbarui.",
                        isPasswordSuccess = true
                    )
                }
            }
            is AuthResult.Error -> {
                _privacyState.update {
                    it.copy(
                        oldPasswordError = result.message,
                        passwordMessage = null,
                        isPasswordSuccess = false
                    )
                }
            }
        }
    }

    fun toggleFaq(faqId: String) {
        _helpState.update {
            it.copy(expandedFaqId = if (it.expandedFaqId == faqId) null else faqId)
        }
    }

    fun onHelpSubjectChange(value: String) {
        _helpState.update { it.copy(subject = value, subjectError = null, isSubmitted = false) }
    }

    fun onHelpMessageChange(value: String) {
        _helpState.update { it.copy(message = value, messageError = null, isSubmitted = false) }
    }

    fun submitHelpRequest() {
        val current = _helpState.value
        val subjectErr = if (current.subject.trim().length < 4) {
            "Subjek pertanyaan minimal 4 karakter."
        } else null
        val msgErr = if (current.message.trim().length < 10) {
            "Tuliskan detail kendala minimal 10 karakter."
        } else null

        if (subjectErr != null || msgErr != null) {
            _helpState.update {
                it.copy(subjectError = subjectErr, messageError = msgErr, isSubmitted = false)
            }
            return
        }

        val delivered = LocalSessionRepository.submitHelpRequest(current.subject, current.message)
        if (!delivered) {
            _helpState.update {
                it.copy(
                    subjectError = null,
                    messageError = "Pesan belum terkirim: tidak ada Administrator yang dapat menerima. Hubungi deventra@uii.ac.id.",
                    isSubmitted = false
                )
            }
            return
        }

        _helpState.update {
            it.copy(
                subject = "",
                message = "",
                subjectError = null,
                messageError = null,
                isSubmitted = true
            )
        }
    }
}
