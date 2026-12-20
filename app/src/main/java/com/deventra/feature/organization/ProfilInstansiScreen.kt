package com.deventra.feature.organization

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraGoldAccentSectionHeader
import com.deventra.core.components.DeventraGoldHighlightBadge
import com.deventra.core.components.DeventraNavyTopBar
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.components.StandardEventCard
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.EventItem
import com.deventra.data.model.OfficialOrganization
import com.deventra.data.model.OrganizationAdminTenure

/**
 * Profil publik Instansi Resmi UII (Fakultas / Prodi / Unit) yang menampilkan deskripsi,
 * struktur admin & riwayat masa jabatan transparan, serta daftar acara yang dikelola.
 */
@Composable
fun ProfilInstansiScreen(
    organization: OfficialOrganization?,
    tenures: List<OrganizationAdminTenure>,
    events: List<EventItem>,
    onEventClick: (EventItem) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    DeventraStatusBarIconEffect(
        lightIcons = true,
        lightNavigationIcons = false
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeventraColors.Background,
        topBar = {
            DeventraNavyTopBar(
                title = "Profil Instansi Resmi",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        if (organization == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(spacing.margin),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Profil instansi tidak ditemukan.",
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = DeventraColors.OnSurfaceVariant
                )
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(spacing.margin),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            item(key = "hero") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(DeventraShapes.Card)
                        .background(
                            Brush.verticalGradient(listOf(DeventraColors.NavyDeep, DeventraColors.NavyDark))
                        )
                        .padding(spacing.spaceMd),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(DeventraShapes.Control)
                                .background(DeventraColors.GoldCream),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalance,
                                contentDescription = null,
                                tint = DeventraColors.NavyDeep,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            DeventraGoldHighlightBadge(
                                text = if (organization.isVerified) "Akun Official Terverifikasi" else organization.unitType.label,
                                leadingIcon = if (organization.isVerified) Icons.Rounded.Verified else null
                            )
                            Text(
                                text = organization.name,
                                style = DeventraThemeTokens.typography.h2.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = DeventraColors.GoldMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${organization.unitType.label} • ${organization.primaryLocation}",
                            style = DeventraThemeTokens.typography.caption,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }

                    if (organization.description.isNotBlank()) {
                        Text(
                            text = organization.description,
                            style = DeventraThemeTokens.typography.bodyMd,
                            color = Color.White.copy(alpha = 0.86f)
                        )
                    }

                    Text(
                        text = "Terdaftar sejak ${organization.createdAt}",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.GoldCream.copy(alpha = 0.85f)
                    )
                }
            }

            item(key = "admin_history") {
                DeventraGoldAccentSectionHeader(title = "Admin & Riwayat Masa Jabatan")
            }

            item(key = "admin_history_card") {
                OrganizationAdminHistoryCard(
                    organization = organization,
                    tenures = tenures
                )
            }

            item(key = "org_events_header") {
                DeventraGoldAccentSectionHeader(
                    title = "Acara dari Instansi Ini",
                    badgeText = "${events.size} Acara",
                    badgeIcon = Icons.Rounded.EventAvailable
                )
            }

            if (events.isEmpty()) {
                item(key = "empty_events") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(DeventraShapes.Card)
                            .background(DeventraColors.SurfaceContainerLowest)
                            .border(1.dp, DeventraColors.OutlineVariant, DeventraShapes.Card)
                            .padding(spacing.spaceMd)
                    ) {
                        Text(
                            text = "Belum ada acara yang dipublikasikan oleh instansi ini.",
                            style = DeventraThemeTokens.typography.bodyMd,
                            color = DeventraColors.OnSurfaceVariant
                        )
                    }
                }
            } else {
                items(items = events, key = { it.id }) { event ->
                    StandardEventCard(
                        event = event,
                        onClick = { onEventClick(event) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
