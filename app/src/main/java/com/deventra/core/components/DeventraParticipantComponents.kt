package com.deventra.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens

/**
 * Top app bar putih dengan tombol kembali sesuai referensi Stitch
 * (Konfirmasi Pendaftaran, Detail Tiket Digital, Riwayat Aktivitas, Sertifikat Saya).
 */
@Composable
fun DeventraWhiteBackTopBar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onShareClick: (() -> Unit)? = null,
    trailingIcon: ImageVector? = null,
    onTrailingClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DeventraColors.SurfaceContainerLowest
    ) {
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(DeventraThemeTokens.dimensions.brandTopBarHeight)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Kembali",
                            tint = DeventraColors.DeepNavy
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = title,
                        style = DeventraThemeTokens.typography.h3,
                        color = DeventraColors.DeepNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                when {
                    onShareClick != null -> {
                        IconButton(onClick = onShareClick) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Bagikan",
                                tint = DeventraColors.DeepNavy
                            )
                        }
                    }

                    trailingIcon != null && onTrailingClick != null -> {
                        IconButton(onClick = onTrailingClick) {
                            Icon(
                                imageVector = trailingIcon,
                                contentDescription = null,
                                tint = DeventraColors.MutedGold
                            )
                        }
                    }

                    trailingIcon != null -> {
                        Box(modifier = Modifier.padding(end = 12.dp)) {
                            Icon(
                                imageVector = trailingIcon,
                                contentDescription = null,
                                tint = DeventraColors.MutedGold
                            )
                        }
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.align(Alignment.BottomCenter),
                thickness = DeventraThemeTokens.dimensions.borderWidth,
                color = DeventraColors.OutlineVariant
            )
        }
    }
}

/**
 * Segmented control dua atau lebih tab untuk layar Tiket Saya (Mendatang / Selesai).
 */
@Composable
fun DeventraSegmentedTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(DeventraShapes.Card)
            .background(DeventraColors.SurfaceContainerLow)
            .border(
                width = DeventraThemeTokens.dimensions.borderWidth,
                color = DeventraColors.OutlineVariant.copy(alpha = 0.7f),
                shape = DeventraShapes.Card
            )
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        tabs.forEachIndexed { index, title ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(DeventraShapes.Medium)
                    .background(
                        if (selected) DeventraColors.NavyDeep else Color.Transparent
                    )
                    .clickable { onTabSelected(index) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    style = DeventraThemeTokens.typography.labelLg.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) Color.White else DeventraColors.OnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Bar progres keterisian kuota peserta untuk Detail Acara dan Jelajahi Acara.
 */
@Composable
fun DeventraQuotaProgressBar(
    registeredCount: Int,
    totalQuota: Int,
    modifier: Modifier = Modifier
) {
    val safeTotal = totalQuota.coerceAtLeast(1)
    val progress = (registeredCount.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
    val isFull = registeredCount >= safeTotal

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(DeventraShapes.Pill)
            .background(DeventraColors.SurfaceContainerHigh)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
                .height(8.dp)
                .clip(DeventraShapes.Pill)
                .background(if (isFull) DeventraColors.Error else DeventraColors.DeepNavy)
        )
    }
}

/**
 * Chip filter dengan menu dropdown untuk filter Tanggal dan Lokasi pada Jelajahi Acara.
 */
@Composable
fun DeventraFilterChipDropdown(
    selectedValue: String,
    options: List<String>,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    isActiveFilter: Boolean = false,
    leadingIcon: ImageVector? = null
) {
    var expanded by remember { mutableStateOf(false) }
    val bgColor = if (isActiveFilter) Color(0xFFE7EEF6) else DeventraColors.SurfaceContainerLowest
    val borderColor = if (isActiveFilter) Color(0xFF0B2752) else Color(0xFFE2E8F0)
    val textColor = if (isActiveFilter) Color(0xFF0B2752) else DeventraColors.OnSurface

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(DeventraShapes.Pill)
                .background(bgColor)
                .border(
                    width = DeventraThemeTokens.dimensions.borderWidth,
                    color = borderColor,
                    shape = DeventraShapes.Pill
                )
                .clickable { expanded = true }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = if (isActiveFilter) Color(0xFF0B2752) else DeventraColors.OnSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = selectedValue,
                    style = DeventraThemeTokens.typography.labelMd,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                contentDescription = null,
                tint = DeventraColors.OnSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(DeventraColors.SurfaceContainerLowest)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            style = DeventraThemeTokens.typography.bodyMd,
                            color = if (option == selectedValue) {
                                DeventraColors.DeepNavy
                            } else {
                                DeventraColors.OnSurface
                            },
                            fontWeight = if (option == selectedValue) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelected(option)
                    }
                )
            }
        }
    }
}
