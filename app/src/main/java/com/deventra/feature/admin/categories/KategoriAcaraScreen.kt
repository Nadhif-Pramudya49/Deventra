package com.deventra.feature.admin.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraGoldHighlightBadge
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraPrimaryButton
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.DeventraTextField
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.EventCategoryConfig

@Composable
fun KategoriAcaraScreen(
    uiState: KategoriAcaraUiState,
    onAddClick: () -> Unit,
    onEditClick: (EventCategoryConfig) -> Unit,
    onToggleActive: (EventCategoryConfig, Boolean) -> Unit,
    onNameInputChange: (String) -> Unit,
    onDescriptionInputChange: (String) -> Unit,
    onDismissDialog: () -> Unit,
    onSaveDialog: () -> Unit,
    onClearFeedback: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    val snackbarHostState = remember { SnackbarHostState() }

    DeventraStatusBarIconEffect(
        lightIcons = true,
        lightNavigationIcons = false
    )

    LaunchedEffect(uiState.feedbackMessage) {
        uiState.feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearFeedback()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            DeventraNavyTopBar(
                title = "Kategori Acara",
                onBackClick = onBackClick,
                trailingIcon = Icons.Rounded.Add,
                trailingContentDescription = "Tambah Kategori Baru",
                onTrailingClick = onAddClick
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(spacing.margin),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    DeventraGoldAccentSectionHeader(
                        title = "Daftar Kategori",
                        badgeText = "${uiState.activeCount}/${uiState.totalCount} Aktif"
                    )
                    Text(
                        text = "${uiState.totalCount} kategori terdaftar pada ekosistem Deventra UII",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant
                    )
                }
            }

            item {
                DeventraPrimaryButton(
                    text = "Tambah Kategori Baru",
                    leadingIcon = Icons.Rounded.Add,
                    onClick = onAddClick
                )
            }

            items(uiState.categories, key = { it.config.id }) { item ->
                CategoryManagementCard(
                    item = item,
                    onEditClick = { onEditClick(item.config) },
                    onToggleActive = { next -> onToggleActive(item.config, next) }
                )
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }

    if (uiState.isDialogVisible) {
        AlertDialog(
            onDismissRequest = onDismissDialog,
            containerColor = DeventraColors.SurfaceContainerLowest,
            title = {
                Text(
                    text = if (uiState.editingCategoryId == null) {
                        "Tambah Kategori Baru"
                    } else {
                        "Edit Kategori Acara"
                    },
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.DeepNavy
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    DeventraTextField(
                        value = uiState.nameInput,
                        onValueChange = onNameInputChange,
                        label = "Nama Kategori",
                        placeholder = "Contoh: Kuliah Umum",
                        leadingIcon = Icons.Rounded.Category
                    )
                    DeventraTextField(
                        value = uiState.descriptionInput,
                        onValueChange = onDescriptionInputChange,
                        label = "Deskripsi Singkat",
                        placeholder = "Deskripsi cakupan kegiatan...",
                        leadingIcon = Icons.Rounded.Description,
                        errorMessage = uiState.dialogError,
                        imeAction = ImeAction.Done
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDialog) {
                    Text("Batal", color = DeventraColors.OnSurfaceVariant)
                }
            },
            confirmButton = {
                Button(
                    onClick = onSaveDialog,
                    shape = DeventraShapes.Control,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeventraColors.NavyDeep,
                        contentColor = DeventraColors.OnPrimary
                    )
                ) {
                    Text("Simpan", style = DeventraThemeTokens.typography.labelMd)
                }
            }
        )
    }
}

@Composable
private fun CategoryManagementCard(
    item: CategoryWithCount,
    onEditClick: () -> Unit,
    onToggleActive: (Boolean) -> Unit
) {
    val cfg = item.config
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
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = cfg.name,
                        style = DeventraThemeTokens.typography.h3,
                        color = DeventraColors.NavyDeep
                    )
                    DeventraGoldHighlightBadge(text = "${item.eventCount} Acara")
                }
                Text(
                    text = cfg.description,
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.OnSurfaceVariant
                )
            }
            Switch(
                checked = cfg.isActive,
                onCheckedChange = onToggleActive,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = DeventraColors.OnPrimary,
                    checkedTrackColor = DeventraColors.NavyDeep
                )
            )
        }

        HorizontalDivider(color = DeventraColors.OutlineVariant.copy(alpha = 0.5f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (cfg.isActive) "Aktif" else "Nonaktif",
                style = DeventraThemeTokens.typography.caption.copy(fontWeight = FontWeight.SemiBold),
                color = if (cfg.isActive) DeventraColors.Success else DeventraColors.OnSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = onEditClick,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = DeventraColors.NavyDeep
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(
                        text = "Edit",
                        style = DeventraThemeTokens.typography.labelMd,
                        color = DeventraColors.NavyDeep
                    )
                }
                TextButton(
                    onClick = { onToggleActive(!cfg.isActive) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PowerSettingsNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (cfg.isActive) DeventraColors.Error else DeventraColors.Success
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(
                        text = if (cfg.isActive) "Nonaktifkan" else "Aktifkan",
                        style = DeventraThemeTokens.typography.labelMd,
                        color = if (cfg.isActive) DeventraColors.Error else DeventraColors.Success
                    )
                }
            }
        }
    }
}
