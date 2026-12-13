package com.deventra.feature.organizer.events

import androidx.annotation.DrawableRes
import androidx.lifecycle.ViewModel
import com.deventra.R
import com.deventra.core.auth.NoSessionAccount
import com.deventra.data.model.EventCategory
import com.deventra.data.model.OrganizerEventFormInput
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.OrganizerEventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PosterPresetOption(
    val label: String,
    @param:DrawableRes val drawableRes: Int
)

data class BuatAcaraUiState(
    val editingEventId: String? = null,
    val title: String = "",
    val category: EventCategory = EventCategory.SEMINAR,
    val description: String = "",
    val dateText: String = "25 Mei 2025",
    val startTime: String = "08:30 WIB",
    val endTime: String = "12:00 WIB",
    val location: String = "",
    val quotaText: String = "200",
    val registrationDeadline: String = "22 Mei 2025",
    val additionalNotes: String = "",
    @param:DrawableRes val selectedPosterRes: Int = R.drawable.poster_seminar_nasional,
    val titleError: String? = null,
    val locationError: String? = null,
    val quotaError: String? = null,
    val submissionError: String? = null,
    val savedSuccessMessage: String? = null,
    val savedEventId: String? = null
) {
    val isEditMode: Boolean get() = !editingEventId.isNullOrBlank()
}

class BuatAcaraViewModel(
    private val repository: OrganizerEventRepository = LocalOrganizerEventRepository
) : ViewModel() {

    val posterPresets = listOf(
        PosterPresetOption("Poster Seminar UII", R.drawable.poster_seminar_nasional),
        PosterPresetOption("Workshop Lab FTI", R.drawable.event_workshop_ai),
        PosterPresetOption("Kompetisi Mahasiswa", R.drawable.event_kompetisi_pemrograman),
        PosterPresetOption("Talkshow Karier", R.drawable.event_talkshow_karier),
        PosterPresetOption("Auditorium Kahar Muzakir", R.drawable.event_auditorium_uii)
    )

    val selectableCategories = listOf(
        EventCategory.SEMINAR,
        EventCategory.WORKSHOP,
        EventCategory.KOMPETISI,
        EventCategory.TALKSHOW,
        EventCategory.FESTIVAL
    )

    private val _uiState = MutableStateFlow(BuatAcaraUiState())
    val uiState: StateFlow<BuatAcaraUiState> = _uiState.asStateFlow()

    fun loadForCreate() {
        _uiState.value = BuatAcaraUiState()
    }

    fun loadForEdit(eventId: String) {
        val event = repository.getEventById(eventId) ?: run {
            loadForCreate()
            return
        }
        val parts = event.dateTime.split("•")
        val datePart = parts.getOrNull(0)?.trim().orEmpty().ifBlank { "25 Mei 2025" }
        val timePart = parts.getOrNull(1)?.trim().orEmpty()
        val timeRange = timePart.split("-")
        val start = timeRange.getOrNull(0)?.trim().orEmpty().ifBlank { "08:30 WIB" }
        val end = timeRange.getOrNull(1)?.trim().orEmpty().ifBlank { "12:00 WIB" }
        val deadlinePart = event.registrationDeadline.substringBefore("•").trim().ifBlank { "22 Mei 2025" }

        _uiState.value = BuatAcaraUiState(
            editingEventId = event.id,
            title = event.title,
            category = if (event.category in selectableCategories) event.category else EventCategory.SEMINAR,
            description = event.description,
            dateText = datePart,
            startTime = start,
            endTime = end,
            location = event.location,
            quotaText = event.totalQuota.toString(),
            registrationDeadline = deadlinePart,
            additionalNotes = event.additionalNotes,
            selectedPosterRes = event.localImageRes
        )
    }

    fun onTitleChange(v: String) = _uiState.update { it.copy(title = v, titleError = null, submissionError = null) }
    fun onCategoryChange(c: EventCategory) = _uiState.update { it.copy(category = c) }
    fun onDescriptionChange(v: String) = _uiState.update { it.copy(description = v) }
    fun onDateChange(v: String) = _uiState.update { it.copy(dateText = v) }
    fun onStartTimeChange(v: String) = _uiState.update { it.copy(startTime = v) }
    fun onEndTimeChange(v: String) = _uiState.update { it.copy(endTime = v) }
    fun onLocationChange(v: String) = _uiState.update { it.copy(location = v, locationError = null, submissionError = null) }
    fun onQuotaChange(v: String) = _uiState.update {
        it.copy(quotaText = v.filter { ch -> ch.isDigit() }, quotaError = null, submissionError = null)
    }
    fun onDeadlineChange(v: String) = _uiState.update { it.copy(registrationDeadline = v) }
    fun onNotesChange(v: String) = _uiState.update { it.copy(additionalNotes = v) }
    fun onPosterSelected(@DrawableRes resId: Int) = _uiState.update { it.copy(selectedPosterRes = resId) }

    fun submit(publishDirectly: Boolean, onSuccess: (String) -> Unit) {
        val current = _uiState.value
        var hasError = false
        var titleErr: String? = null
        var locErr: String? = null
        var quotaErr: String? = null

        if (current.title.trim().length < 4) {
            titleErr = "Nama acara minimal 4 karakter."
            hasError = true
        }
        if (current.location.trim().length < 3) {
            locErr = "Lokasi acara wajib diisi."
            hasError = true
        }
        val quota = current.quotaText.toIntOrNull()
        if (quota == null || quota <= 0) {
            quotaErr = "Kuota peserta harus lebih dari 0."
            hasError = true
        }

        if (hasError) {
            _uiState.update {
                it.copy(titleError = titleErr, locationError = locErr, quotaError = quotaErr)
            }
            return
        }

        val organizer = LocalSessionRepository.currentUser.value ?: NoSessionAccount
        val form = OrganizerEventFormInput(
            eventId = current.editingEventId,
            title = current.title,
            category = current.category,
            description = current.description.ifBlank {
                "Kegiatan mahasiswa UII yang diselenggarakan oleh ${organizer.organizationName ?: organizer.name}."
            },
            dateText = current.dateText.ifBlank { "25 Mei 2025" },
            startTime = current.startTime.ifBlank { "08:30 WIB" },
            endTime = current.endTime.ifBlank { "12:00 WIB" },
            location = current.location,
            totalQuota = quota ?: 100,
            registrationDeadline = current.registrationDeadline.ifBlank { "22 Mei 2025" },
            additionalNotes = current.additionalNotes,
            localImageRes = current.selectedPosterRes,
            publishDirectly = publishDirectly
        )

        val result = if (current.isEditMode) {
            repository.updateEvent(organizer, current.editingEventId!!, form)
        } else {
            repository.createEvent(organizer, form)
        }

        result.onSuccess { savedEvent ->
            _uiState.update {
                it.copy(
                    submissionError = null,
                    savedEventId = savedEvent.id,
                    savedSuccessMessage = if (publishDirectly) {
                        "Acara \"${savedEvent.title}\" berhasil dipublikasikan."
                    } else {
                        "Draf \"${savedEvent.title}\" berhasil disimpan."
                    }
                )
            }
            onSuccess(savedEvent.id)
        }.onFailure { err ->
            _uiState.update {
                it.copy(submissionError = err.message ?: "Gagal menyimpan acara.")
            }
        }
    }
}
