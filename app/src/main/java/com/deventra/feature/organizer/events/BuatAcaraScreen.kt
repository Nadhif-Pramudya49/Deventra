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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraEventImage
import com.deventra.core.components.DeventraFilterChipDropdown
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraSecondaryButton
import com.deventra.core.components.DeventraTextField
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.EventCategory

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
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing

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
                            text = if (uiState.isEditMode) "Simpan & Tayangkan" else "Publikasikan",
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
            // Banner Info Publikasi
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(DeventraShapes.Card)
                    .background(DeventraColors.InfoContainer)
                    .border(
                        width = DeventraThemeTokens.dimensions.borderWidth,
                        color = DeventraColors.Info.copy(alpha = 0.35f),
                        shape = DeventraShapes.Card
                    )
                    .padding(spacing.spaceMd),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = DeventraColors.Info,
                    modifier = Modifier.size(20.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Info Publikasi Panitia Terverifikasi",
                        style = DeventraThemeTokens.typography.labelMd,
                        color = DeventraColors.DeepNavy
                    )
                    Text(
                        text = "Acara yang dipublikasikan langsung tampil di katalog Jelajahi Peserta UII setelah validasi data.",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant
                    )
                }
            }

            if (!uiState.submissionError.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(DeventraShapes.Card)
                        .background(DeventraColors.ErrorContainer)
                        .padding(spacing.spaceMd),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = DeventraColors.OnErrorContainer
                    )
                    Text(
                        text = uiState.submissionError,
                        style = DeventraThemeTokens.typography.labelMd,
                        color = DeventraColors.OnErrorContainer
                    )
                }
            }

            // Form Utama dalam Kartu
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Poster Acara (16:9)",
                    style = DeventraThemeTokens.typography.labelMd,
                    color = DeventraColors.OnSurface
                )

                DeventraEventImage(
                    posterUrl = null,
                    localImageRes = uiState.selectedPosterRes,
                    contentDescription = "Poster Acara",
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(DeventraShapes.Card)
                        .border(
                            width = DeventraThemeTokens.dimensions.borderWidth,
                            color = DeventraColors.OutlineVariant,
                            shape = DeventraShapes.Card
                        )
                )

                LazyRow(
                    contentPadding = PaddingValues(vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(posterPresets, key = { it.drawableRes }) { preset ->
                        val selected = preset.drawableRes == uiState.selectedPosterRes
                        Text(
                            text = preset.label,
                            style = DeventraThemeTokens.typography.caption.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) DeventraColors.OnPrimary else DeventraColors.OnSurfaceVariant,
                            modifier = Modifier
                                .clip(DeventraShapes.Pill)
                                .background(if (selected) DeventraColors.DeepNavy else DeventraColors.SurfaceContainerLow)
                                .clickable { onPosterSelected(preset.drawableRes) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                DeventraTextField(
                    value = uiState.title,
                    onValueChange = onTitleChange,
                    label = "Nama Acara",
                    placeholder = "Contoh: Seminar Nasional Teknologi dan Inovasi",
                    errorMessage = uiState.titleError
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Kategori Acara",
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

                DeventraTextField(
                    value = uiState.description,
                    onValueChange = onDescriptionChange,
                    label = "Deskripsi Acara",
                    placeholder = "Tuliskan deskripsi lengkap, tujuan, dan manfaat acara..."
                )

                DeventraTextField(
                    value = uiState.dateText,
                    onValueChange = onDateChange,
                    label = "Tanggal Mulai",
                    placeholder = "25 Mei 2025",
                    leadingIcon = Icons.Outlined.CalendarToday
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)
                ) {
                    DeventraTextField(
                        value = uiState.startTime,
                        onValueChange = onStartTimeChange,
                        label = "Waktu Mulai",
                        placeholder = "08:30 WIB",
                        leadingIcon = Icons.Outlined.Schedule,
                        modifier = Modifier.weight(1f)
                    )
                    DeventraTextField(
                        value = uiState.endTime,
                        onValueChange = onEndTimeChange,
                        label = "Waktu Selesai",
                        placeholder = "12:00 WIB",
                        leadingIcon = Icons.Outlined.Schedule,
                        modifier = Modifier.weight(1f)
                    )
                }

                DeventraTextField(
                    value = uiState.location,
                    onValueChange = onLocationChange,
                    label = "Lokasi Acara",
                    placeholder = "Contoh: Auditorium Kahar Muzakir UII",
                    leadingIcon = Icons.Outlined.LocationOn,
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
                    DeventraTextField(
                        value = uiState.registrationDeadline,
                        onValueChange = onDeadlineChange,
                        label = "Batas Pendaftaran",
                        placeholder = "22 Mei 2025",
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

            Spacer(modifier = Modifier.height(spacing.spaceSm))
        }
    }
}
