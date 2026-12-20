package com.deventra.feature.organizer.events

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraEventImage
import com.deventra.core.components.DeventraFilterChipDropdown
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraGoldHighlightBadge
import com.deventra.core.components.DeventraMultilineTextField
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraSecondaryButton
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.DeventraTextField
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.EventBenefit
import com.deventra.data.model.EventCategory

private enum class ActiveDatePickerTarget {
    EVENT_DATE,
    DEADLINE_DATE
}

private enum class ActiveTimePickerTarget {
    START_TIME,
    END_TIME
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuatAcaraScreen(
    uiState: BuatAcaraUiState,
    posterPresets: List<PosterPresetOption>,
    selectableCategories: List<EventCategory>,
    onTitleChange: (String) -> Unit,
    onCategoryChange: (EventCategory) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onDateChange: (String) -> Unit,
    onStartTimeChange: (String) -> Unit,
    onEndTimeChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onQuotaChange: (String) -> Unit,
    onDeadlineChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onPosterSelected: (Int) -> Unit,
    onSaveDraftClick: () -> Unit,
    onPublishClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onEventDatePicked: ((Long) -> Unit)? = null,
    onDeadlineDatePicked: ((Long) -> Unit)? = null,
    onStartTimePicked: ((Int, Int) -> Unit)? = null,
    onEndTimePicked: ((Int, Int) -> Unit)? = null,
    onToggleBenefit: (EventBenefit) -> Unit = {}
) {
    val spacing = DeventraThemeTokens.spacing
    var activeDatePicker by remember { mutableStateOf<ActiveDatePickerTarget?>(null) }
    var activeTimePicker by remember { mutableStateOf<ActiveTimePickerTarget?>(null) }

    DeventraStatusBarIconEffect(lightIcons = true)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraNavyTopBar(
                title = if (uiState.isEditMode) "Edit Acara" else "Buat Acara",
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            Surface(
                color = DeventraColors.SurfaceContainerLowest,
                shadowElevation = DeventraThemeTokens.elevation.bottomBar
            ) {
                Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                    HorizontalDivider(color = DeventraColors.OutlineVariant)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.margin, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                    ) {
                        DeventraSecondaryButton(
                            text = "Simpan Draf",
                            onClick = onSaveDraftClick,
                            modifier = Modifier.weight(1f)
                        )
                        DeventraPrimaryButton(
                            text = if (uiState.isEditMode) "Simpan Perubahan" else "Ajukan Publikasi",
                            onClick = onPublishClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(spacing.margin),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(DeventraShapes.Card)
                    .background(
                        Brush.horizontalGradient(
                            listOf(DeventraColors.NavyDeep, DeventraColors.NavyDark)
                        )
                    )
                    .padding(spacing.spaceMd),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = DeventraColors.GoldMuted,
                    modifier = Modifier.size(20.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Alur Moderasi Publikasi Deventra",
                        style = DeventraThemeTokens.typography.labelMd,
                        color = Color.White
                    )
                    Text(
                        text = "Acara baru atau revisi yang diajukan masuk ke antrean Tinjauan Admin terlebih dahulu sebelum tampil ke Peserta UII.",
                        style = DeventraThemeTokens.typography.caption,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            if (!uiState.submissionError.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(DeventraShapes.Card)
                        .background(DeventraColors.ErrorContainer)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = DeventraColors.Error,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = uiState.submissionError,
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnErrorContainer
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(spacing.spaceSm)) {
                DeventraGoldAccentSectionHeader(title = "Banner Poster Acara")
                val currentPoster = uiState.currentPosterRes
                    ?.takeIf { res -> posterPresets.none { it.drawableRes == res } }
                    ?.let { PosterPresetOption("Poster saat ini", it) }
                LazyRow(
                    contentPadding = PaddingValues(end = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(listOfNotNull(currentPoster) + posterPresets) { preset ->
                        val isSelected = uiState.selectedPosterRes == preset.drawableRes
                        Column(
                            modifier = Modifier
                                .width(156.dp)
                                .clip(DeventraShapes.Card)
                                .background(DeventraColors.SurfaceContainerLowest)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) DeventraColors.NavyDeep else DeventraColors.OutlineVariant,
                                    shape = DeventraShapes.Card
                                )
                                .clickable { onPosterSelected(preset.drawableRes) }
                                .padding(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                DeventraEventImage(
                                    posterUrl = null,
                                    localImageRes = preset.drawableRes,
                                    contentDescription = preset.label,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f)
                                        .clip(DeventraShapes.Medium)
                                )
                                if (isSelected) {
                                    DeventraGoldHighlightBadge(
                                        text = "Dipilih",
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                    )
                                }
                            }
                            Text(
                                text = preset.label,
                                style = DeventraThemeTokens.typography.caption.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) DeventraColors.NavyDeep else DeventraColors.OnSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            DeventraGoldAccentSectionHeader(title = "Informasi & Jadwal Acara")

            Column(verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)) {
                DeventraTextField(
                    value = uiState.title,
                    onValueChange = onTitleChange,
                    label = "Nama Acara",
                    placeholder = "Contoh: Seminar Nasional AI UII",
                    errorMessage = uiState.titleError
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Kategori Acara (Aktif dari Admin)",
                        style = DeventraThemeTokens.typography.labelMd,
                        color = DeventraColors.OnSurface
                    )
                    DeventraFilterChipDropdown(
                        selectedValue = uiState.category.label,
                        options = selectableCategories.map { it.label },
                        onSelected = { label ->
                            selectableCategories.firstOrNull { it.label == label }?.let(onCategoryChange)
                        },
                        isActiveFilter = true
                    )
                }

                DeventraMultilineTextField(
                    value = uiState.description,
                    onValueChange = onDescriptionChange,
                    label = "Deskripsi Acara",
                    placeholder = "Tuliskan deskripsi lengkap, tujuan, pembicara, dan manfaat acara...",
                    minLines = 3
                )

                PickerTriggerField(
                    label = "Tanggal Mulai",
                    value = uiState.dateText,
                    icon = Icons.Rounded.CalendarToday,
                    onClick = { activeDatePicker = ActiveDatePickerTarget.EVENT_DATE }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                ) {
                    PickerTriggerField(
                        label = "Waktu Mulai",
                        value = uiState.startTime,
                        icon = Icons.Rounded.Schedule,
                        onClick = { activeTimePicker = ActiveTimePickerTarget.START_TIME },
                        modifier = Modifier.weight(1f)
                    )
                    PickerTriggerField(
                        label = "Waktu Selesai",
                        value = uiState.endTime,
                        icon = Icons.Rounded.Schedule,
                        onClick = { activeTimePicker = ActiveTimePickerTarget.END_TIME },
                        modifier = Modifier.weight(1f)
                    )
                }

                DeventraTextField(
                    value = uiState.location,
                    onValueChange = onLocationChange,
                    label = "Lokasi Acara",
                    placeholder = "Contoh: Auditorium Kahar Muzakir UII",
                    leadingIcon = Icons.Rounded.LocationOn,
                    errorMessage = uiState.locationError
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                ) {
                    DeventraTextField(
                        value = uiState.quotaText,
                        onValueChange = onQuotaChange,
                        label = "Kuota Peserta",
                        placeholder = "200",
                        keyboardType = KeyboardType.Number,
                        errorMessage = uiState.quotaError,
                        modifier = Modifier.weight(1f)
                    )
                    PickerTriggerField(
                        label = "Batas Pendaftaran",
                        value = uiState.registrationDeadline,
                        icon = Icons.Rounded.CalendarToday,
                        errorMessage = uiState.deadlineError,
                        onClick = { activeDatePicker = ActiveDatePickerTarget.DEADLINE_DATE },
                        modifier = Modifier.weight(1f)
                    )
                }

                DeventraTextField(
                    value = uiState.additionalNotes,
                    onValueChange = onNotesChange,
                    label = "Informasi Tambahan (Opsional)",
                    placeholder = "Catatan khusus untuk peserta...",
                    imeAction = ImeAction.Done
                )
            }

            // Checklist Benefit & Fasilitas Peserta
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(DeventraShapes.Card)
                    .background(DeventraColors.SurfaceContainerLowest)
                    .border(
                        width = DeventraThemeTokens.dimensions.borderWidth,
                        color = DeventraColors.OutlineVariant,
                        shape = DeventraShapes.Card
                    )
                    .padding(spacing.spaceMd),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DeventraGoldAccentSectionHeader(
                    title = "Benefit & Fasilitas Peserta",
                    badgeText = "${uiState.selectedBenefits.size} dipilih"
                )
                Text(
                    text = "Pilih fasilitas yang didapat peserta agar mudah ditemukan saat memfilter acara.",
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.OnSurfaceVariant
                )
                EventBenefit.entries.forEach { benefit ->
                    val checked = benefit in uiState.selectedBenefits
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(DeventraShapes.Small)
                            .background(
                                if (checked) DeventraColors.PrimaryFixed.copy(alpha = 0.45f)
                                else Color.Transparent
                            )
                            .clickable(role = Role.Checkbox) { onToggleBenefit(benefit) }
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { onToggleBenefit(benefit) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = DeventraColors.NavyDeep,
                                checkmarkColor = Color.White
                            )
                        )
                        Text(
                            text = benefit.label,
                            style = DeventraThemeTokens.typography.bodyMd.copy(
                                fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = DeventraColors.NavyDeep
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.spaceSm))
        }
    }

    activeDatePicker?.let { target ->
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = when (target) {
                ActiveDatePickerTarget.EVENT_DATE -> uiState.eventDateMillis
                ActiveDatePickerTarget.DEADLINE_DATE -> uiState.deadlineDateMillis ?: uiState.eventDateMillis
            }
        )
        DatePickerDialog(
            onDismissRequest = { activeDatePicker = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            when (target) {
                                ActiveDatePickerTarget.EVENT_DATE -> {
                                    if (onEventDatePicked != null) {
                                        onEventDatePicked(millis)
                                    } else {
                                        onDateChange(
                                            com.deventra.core.time.EventDeadlineValidator.formatDateDisplay(millis)
                                        )
                                    }
                                }
                                ActiveDatePickerTarget.DEADLINE_DATE -> {
                                    if (onDeadlineDatePicked != null) {
                                        onDeadlineDatePicked(millis)
                                    } else {
                                        onDeadlineChange(
                                            com.deventra.core.time.EventDeadlineValidator.formatDateDisplay(millis)
                                        )
                                    }
                                }
                            }
                        }
                        activeDatePicker = null
                    }
                ) {
                    Text("Pilih", color = DeventraColors.DeepNavy)
                }
            },
            dismissButton = {
                TextButton(onClick = { activeDatePicker = null }) {
                    Text("Batal", color = DeventraColors.OnSurfaceVariant)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    activeTimePicker?.let { target ->
        val timeState = rememberTimePickerState(
            initialHour = if (target == ActiveTimePickerTarget.START_TIME) 8 else 12,
            initialMinute = if (target == ActiveTimePickerTarget.START_TIME) 30 else 0,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { activeTimePicker = null },
            containerColor = DeventraColors.SurfaceContainerLowest,
            title = {
                Text(
                    text = if (target == ActiveTimePickerTarget.START_TIME) {
                        "Pilih Waktu Mulai"
                    } else {
                        "Pilih Waktu Selesai"
                    },
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.DeepNavy
                )
            },
            text = { TimePicker(state = timeState) },
            dismissButton = {
                TextButton(onClick = { activeTimePicker = null }) {
                    Text("Batal", color = DeventraColors.OnSurfaceVariant)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val formatted = com.deventra.core.time.EventDeadlineValidator.formatTimeWib(
                            timeState.hour,
                            timeState.minute
                        )
                        when (target) {
                            ActiveTimePickerTarget.START_TIME -> {
                                onStartTimePicked?.invoke(timeState.hour, timeState.minute)
                                    ?: onStartTimeChange(formatted)
                            }
                            ActiveTimePickerTarget.END_TIME -> {
                                onEndTimePicked?.invoke(timeState.hour, timeState.minute)
                                    ?: onEndTimeChange(formatted)
                            }
                        }
                        activeTimePicker = null
                    }
                ) {
                    Text("Pilih", color = DeventraColors.DeepNavy)
                }
            }
        )
    }
}

@Composable
private fun PickerTriggerField(
    label: String,
    value: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(DeventraThemeTokens.spacing.spaceXs)
    ) {
        Text(
            text = label,
            style = DeventraThemeTokens.typography.labelMd,
            color = DeventraColors.OnSurface
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = DeventraThemeTokens.dimensions.inputHeight)
                .clip(DeventraShapes.Control)
                .background(DeventraColors.SurfaceContainerLowest)
                .border(
                    width = DeventraThemeTokens.dimensions.borderWidth,
                    color = if (!errorMessage.isNullOrBlank()) DeventraColors.Error else DeventraColors.OutlineVariant,
                    shape = DeventraShapes.Control
                )
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = DeventraColors.NavyDeep,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = value,
                style = DeventraThemeTokens.typography.bodyMd,
                color = DeventraColors.OnSurface,
                maxLines = 1
            )
        }
        if (!errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.Error
            )
        }
    }
}
