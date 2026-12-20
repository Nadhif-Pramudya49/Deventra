package com.deventra.feature.organizer.events

import androidx.annotation.DrawableRes
import androidx.lifecycle.ViewModel
import com.deventra.R
import com.deventra.core.auth.NoSessionAccount
import com.deventra.core.time.EventDeadlineValidator
import com.deventra.data.model.EventBenefit
import com.deventra.data.model.EventCategory
import com.deventra.data.model.OrganizerEventFormInput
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
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

data class PosterPresetOption(
    val label: String,
    @param:DrawableRes val drawableRes: Int
)

private val defaultEventMillis: Long
    get() = EventDeadlineValidator.futureDateMillis(14)

private val defaultDeadlineMillis: Long
    get() = EventDeadlineValidator.futureDateMillis(12)

data class BuatAcaraUiState(
    val editingEventId: String? = null,
    val title: String = "",
    val category: EventCategory = EventCategory.SEMINAR,
    val selectableCategories: List<EventCategory> = listOf(
        EventCategory.SEMINAR,
        EventCategory.WORKSHOP,
        EventCategory.KOMPETISI,
        EventCategory.TALKSHOW,
        EventCategory.FESTIVAL
    ),
    val description: String = "",
    val dateText: String = EventDeadlineValidator.formatDateDisplay(defaultEventMillis),
    val eventDateMillis: Long = defaultEventMillis,
    val startTime: String = "08:30 WIB",
    val endTime: String = "12:00 WIB",
    val location: String = "",
    val quotaText: String = "200",
    val registrationDeadline: String = EventDeadlineValidator.formatDateDisplay(defaultDeadlineMillis),
    val deadlineDateMillis: Long? = defaultDeadlineMillis,
    val additionalNotes: String = "",
    val selectedBenefits: Set<EventBenefit> = setOf(EventBenefit.SKP_SERTIFIKAT),
    @param:DrawableRes val selectedPosterRes: Int = R.drawable.uii_auditorium_kahar_muzakkir,
    /** Poster acara yang sedang diedit, agar tetap bisa dipilih walau bukan poster bawaan. */
    @param:DrawableRes val currentPosterRes: Int? = null,
    val titleError: String? = null,
    val locationError: String? = null,
    val quotaError: String? = null,
    val deadlineError: String? = null,
    val submissionError: String? = null,
    val savedSuccessMessage: String? = null,
    val savedEventId: String? = null
) {
    val isEditMode: Boolean get() = !editingEventId.isNullOrBlank()
}

class BuatAcaraViewModel(
    private val repository: OrganizerEventRepository = LocalOrganizerEventRepository,
    private val adminRepository: AdminRepository = LocalAdminRepository
) : ViewModel() {

    private val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    val posterPresets = listOf(
        PosterPresetOption("Auditorium Kahar Muzakkir", R.drawable.uii_auditorium_kahar_muzakkir),
        PosterPresetOption("Gedung FTI (K.H. Mas Mansur)", R.drawable.uii_fti_depan),
        PosterPresetOption("GOR Ki Bagoes Hadikoesoemo", R.drawable.uii_gor_acara),
        PosterPresetOption("Masjid Ulil Albab UII", R.drawable.uii_ulil_albab_depan),
        PosterPresetOption("Perpustakaan Moh. Hatta", R.drawable.uii_perpustakaan),
        PosterPresetOption("Gedung Fakultas Hukum UII", R.drawable.uii_fh_depan),
        PosterPresetOption("Gedung FBE UII", R.drawable.uii_feb_depan),
        PosterPresetOption("Gedung Kedokteran (FK) UII", R.drawable.uii_fk_depan)
    )

    private val _uiState = MutableStateFlow(BuatAcaraUiState())
    val uiState: StateFlow<BuatAcaraUiState> = _uiState.asStateFlow()

    val selectableCategories: List<EventCategory>
        get() = _uiState.value.selectableCategories

    init {
        adminRepository.categories
            .onEach { configs ->
                val activeCategories = configs
                    .filter { it.isActive }
                    .mapNotNull { it.linkedCategory }
                    .filter { it != EventCategory.SEMUA }
                    .distinct()
                    .ifEmpty { listOf(EventCategory.SEMINAR) }

                _uiState.update { state ->
                    val resolvedCategory = if (state.category in activeCategories) {
                        state.category
                    } else {
                        activeCategories.first()
                    }
                    state.copy(
                        selectableCategories = activeCategories,
                        category = resolvedCategory
                    )
                }
            }
            .launchIn(vmScope)
    }

    override fun onCleared() {
        vmScope.cancel()
    }

    fun loadForCreate() {
        val currentCategories = _uiState.value.selectableCategories
        val evMillis = EventDeadlineValidator.futureDateMillis(14)
        val dlMillis = EventDeadlineValidator.futureDateMillis(12)
        _uiState.value = BuatAcaraUiState(
            selectableCategories = currentCategories,
            category = currentCategories.firstOrNull() ?: EventCategory.SEMINAR,
            dateText = EventDeadlineValidator.formatDateDisplay(evMillis),
            eventDateMillis = evMillis,
            registrationDeadline = EventDeadlineValidator.formatDateDisplay(dlMillis),
            deadlineDateMillis = dlMillis
        )
    }

    fun loadForEdit(eventId: String) {
        val event = repository.getEventById(eventId) ?: run {
            loadForCreate()
            return
        }
        val currentCategories = _uiState.value.selectableCategories
        val parts = event.dateTime.split("•")
        val datePart = parts.getOrNull(0)?.trim().orEmpty()
            .ifBlank { EventDeadlineValidator.formatDateDisplay(defaultEventMillis) }
        val timePart = parts.getOrNull(1)?.trim().orEmpty()
        val timeRange = timePart.split("-")
        val start = timeRange.getOrNull(0)?.trim().orEmpty().ifBlank { "08:30 WIB" }
        val end = timeRange.getOrNull(1)?.trim().orEmpty().ifBlank { "12:00 WIB" }
        val deadlinePart = event.registrationDeadline.substringBefore("•").trim()
            .ifBlank { EventDeadlineValidator.formatDateDisplay(defaultDeadlineMillis) }

        _uiState.value = BuatAcaraUiState(
            editingEventId = event.id,
            title = event.title,
            category = if (event.category in currentCategories) {
                event.category
            } else {
                currentCategories.firstOrNull() ?: EventCategory.SEMINAR
            },
            selectableCategories = currentCategories,
            description = event.description,
            dateText = datePart,
            // Akhir hari acara yang sebenarnya, agar validasi batas pendaftaran tidak salah menolak.
            eventDateMillis = EventDeadlineValidator.eventDayStartMillis(event.dateTime)
                ?.let { it + 24L * 60L * 60L * 1000L - 1L }
                ?: event.registrationDeadlineEpochMillis?.let { it + 2L * 24L * 60L * 60L * 1000L }
                ?: defaultEventMillis,
            startTime = start,
            endTime = end,
            location = event.location,
            quotaText = event.totalQuota.toString(),
            registrationDeadline = deadlinePart,
            deadlineDateMillis = event.registrationDeadlineEpochMillis,
            additionalNotes = event.additionalNotes,
            selectedBenefits = event.benefits.toSet(),
            selectedPosterRes = event.localImageRes,
            currentPosterRes = event.localImageRes
        )
    }

    fun onTitleChange(v: String) = _uiState.update { it.copy(title = v, titleError = null, submissionError = null) }
    fun onCategoryChange(c: EventCategory) = _uiState.update { it.copy(category = c) }
    fun onDescriptionChange(v: String) = _uiState.update { it.copy(description = v) }
    fun onDateChange(v: String) = _uiState.update { it.copy(dateText = v, deadlineError = null) }
    fun onStartTimeChange(v: String) = _uiState.update { it.copy(startTime = v) }
    fun onEndTimeChange(v: String) = _uiState.update { it.copy(endTime = v) }
    fun onLocationChange(v: String) = _uiState.update { it.copy(location = v, locationError = null, submissionError = null) }
    fun onQuotaChange(v: String) = _uiState.update {
        it.copy(quotaText = v.filter { ch -> ch.isDigit() }, quotaError = null, submissionError = null)
    }
    fun onDeadlineChange(v: String) = _uiState.update {
        it.copy(registrationDeadline = v, deadlineError = null)
    }
    fun onNotesChange(v: String) = _uiState.update { it.copy(additionalNotes = v) }
    fun onToggleBenefit(benefit: EventBenefit) = _uiState.update { state ->
        val next = if (benefit in state.selectedBenefits) {
            state.selectedBenefits - benefit
        } else {
            state.selectedBenefits + benefit
        }
        state.copy(selectedBenefits = next)
    }
    fun onPosterSelected(@DrawableRes resId: Int) = _uiState.update { it.copy(selectedPosterRes = resId) }

    fun onEventDatePicked(utcPickerMillis: Long) {
        val localEndOfDay = EventDeadlineValidator.endOfDayMillis(utcPickerMillis)
        _uiState.update {
            it.copy(
                dateText = EventDeadlineValidator.formatDateDisplay(localEndOfDay),
                eventDateMillis = localEndOfDay,
                deadlineError = null
            )
        }
    }

    fun onDeadlineDatePicked(utcPickerMillis: Long) {
        val localEndOfDay = EventDeadlineValidator.endOfDayMillis(utcPickerMillis)
        _uiState.update {
            it.copy(
                registrationDeadline = EventDeadlineValidator.formatDateDisplay(localEndOfDay),
                deadlineDateMillis = localEndOfDay,
                deadlineError = null
            )
        }
    }

    fun onStartTimePicked(hour: Int, minute: Int) {
        _uiState.update { it.copy(startTime = EventDeadlineValidator.formatTimeWib(hour, minute)) }
    }

    fun onEndTimePicked(hour: Int, minute: Int) {
        _uiState.update { it.copy(endTime = EventDeadlineValidator.formatTimeWib(hour, minute)) }
    }

    fun setEventAndDeadlineEpochMillis(eventMillis: Long, deadlineMillis: Long) {
        _uiState.update {
            it.copy(
                dateText = EventDeadlineValidator.formatDateDisplay(eventMillis),
                eventDateMillis = eventMillis,
                registrationDeadline = EventDeadlineValidator.formatDateDisplay(deadlineMillis),
                deadlineDateMillis = deadlineMillis,
                deadlineError = null
            )
        }
    }

    fun submit(publishDirectly: Boolean, onSuccess: (String) -> Unit) {
        val current = _uiState.value
        var hasError = false
        var titleErr: String? = null
        var locErr: String? = null
        var quotaErr: String? = null
        var deadlineErr: String? = null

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
        val dlMillis = current.deadlineDateMillis
        if (dlMillis != null && !EventDeadlineValidator.isDeadlineValidForEventDate(current.eventDateMillis, dlMillis)) {
            deadlineErr = "Batas pendaftaran tidak boleh melewati tanggal mulai acara."
            hasError = true
        }

        if (hasError) {
            _uiState.update {
                it.copy(
                    titleError = titleErr,
                    locationError = locErr,
                    quotaError = quotaErr,
                    deadlineError = deadlineErr
                )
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
            dateText = current.dateText.ifBlank { EventDeadlineValidator.formatDateDisplay(defaultEventMillis) },
            startTime = current.startTime.ifBlank { "08:30 WIB" },
            endTime = current.endTime.ifBlank { "12:00 WIB" },
            location = current.location,
            totalQuota = quota ?: 100,
            registrationDeadline = current.registrationDeadline.ifBlank {
                EventDeadlineValidator.formatDateDisplay(defaultDeadlineMillis)
            },
            additionalNotes = current.additionalNotes,
            localImageRes = current.selectedPosterRes,
            publishDirectly = publishDirectly,
            registrationDeadlineEpochMillis = current.deadlineDateMillis,
            benefits = current.selectedBenefits.toList()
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
                        "Pengajuan acara \"${savedEvent.title}\" dikirim untuk tinjauan Admin."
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
