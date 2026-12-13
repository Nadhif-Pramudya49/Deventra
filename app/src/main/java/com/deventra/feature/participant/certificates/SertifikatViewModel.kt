package com.deventra.feature.participant.certificates

import android.net.Uri
import androidx.lifecycle.ViewModel
import com.deventra.data.model.CertificateItem
import com.deventra.data.model.ownedBy
import com.deventra.data.repository.LocalSessionRepository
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

data class SertifikatUiState(
    val certificates: List<CertificateItem> = emptyList(),
    val previewCertificate: CertificateItem? = null,
    val downloadFeedback: String? = null,
    val lastSavedCertificateId: String? = null,
    val isExportingPdf: Boolean = false,
    val openedPdfUri: Uri? = null,
    val openedPdfTitle: String? = null
)

class SertifikatViewModel : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val _uiState = MutableStateFlow(SertifikatUiState())
    val uiState: StateFlow<SertifikatUiState> = _uiState.asStateFlow()

    init {
        combine(
            ParticipantEventRepository.certificates,
            LocalSessionRepository.currentUser
        ) { all, user ->
            val owned = all.ownedBy(user?.id)
            _uiState.update { state ->
                state.copy(
                    certificates = owned,
                    previewCertificate = state.previewCertificate?.let { current ->
                        owned.firstOrNull { it.id == current.id }
                    }
                )
            }
        }.launchIn(vmScope)

        LocalSessionRepository.accountChanges
            .onEach { _uiState.update { SertifikatUiState(certificates = it.certificates) } }
            .launchIn(vmScope)
    }

    private fun activeUserId(): String? = LocalSessionRepository.currentUser.value?.id

    override fun onCleared() {
        vmScope.cancel()
        super.onCleared()
    }

    fun openPreview(certificateId: String) {
        val match = ParticipantEventRepository.findOwnedCertificate(certificateId, activeUserId())
        if (match != null) {
            _uiState.update { it.copy(previewCertificate = match) }
        }
    }

    fun closePreview() {
        _uiState.update { it.copy(previewCertificate = null) }
    }

    /**
     * Memulai ekspor PDF. Dokumen hanya boleh dibuat dari sertifikat yang dikembalikan fungsi ini;
     * null berarti sertifikat bukan milik akun aktif.
     */
    fun startPdfExport(certificateId: String): CertificateItem? {
        val owned = ParticipantEventRepository.findOwnedCertificate(certificateId, activeUserId())
        if (owned == null) {
            _uiState.update { it.copy(downloadFeedback = FOREIGN_CERTIFICATE_MESSAGE) }
            return null
        }
        _uiState.update { it.copy(isExportingPdf = true) }
        return owned
    }

    fun onPdfSaved(
        certificateId: String,
        savedUri: String,
        displayPath: String,
        byteSize: Long
    ) {
        ParticipantEventRepository.updateCertificateSavedFile(
            certificateId = certificateId,
            participantId = activeUserId(),
            savedUri = savedUri,
            displayPath = displayPath
        ) ?: return
        val sizeKb = ((byteSize + 1023) / 1024).coerceAtLeast(1)
        _uiState.update {
            it.copy(
                isExportingPdf = false,
                lastSavedCertificateId = certificateId,
                downloadFeedback = "PDF tersimpan di $displayPath ($sizeKb KB)"
            )
        }
    }

    fun onPdfError(errorMessage: String) {
        _uiState.update {
            it.copy(
                isExportingPdf = false,
                downloadFeedback = errorMessage
            )
        }
    }

    fun openSavedPdfViewer(uri: Uri, title: String) {
        if (_uiState.value.certificates.none { it.savedUri == uri.toString() }) return
        _uiState.update {
            it.copy(
                openedPdfUri = uri,
                openedPdfTitle = title
            )
        }
    }

    fun closeSavedPdfViewer() {
        _uiState.update {
            it.copy(
                openedPdfUri = null,
                openedPdfTitle = null
            )
        }
    }

    fun downloadCertificatePdf(certificateId: String) {
        val updated = ParticipantEventRepository.markCertificateDownloaded(certificateId, activeUserId())
        if (updated != null) {
            _uiState.update {
                it.copy(
                    downloadFeedback = "Sertifikat berhasil diunduh: ${updated.pdfFileName}"
                )
            }
        }
    }

    fun clearDownloadFeedback() {
        _uiState.update { it.copy(downloadFeedback = null) }
    }

    private companion object {
        const val FOREIGN_CERTIFICATE_MESSAGE = "Sertifikat ini bukan milik akun Anda."
    }
}
