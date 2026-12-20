package com.deventra.feature.organization

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraSemanticBadge
import com.deventra.core.components.SemanticTone
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.model.OfficialOrganization
import com.deventra.data.model.OrganizationAdminStatus
import com.deventra.data.model.OrganizationAdminTenure

/**
 * Kartu transparan daftar Admin Aktif, Menunggu Verifikasi, dan Riwayat Masa Jabatan
 * untuk satu instansi resmi UII. Dipakai bersama di Profil Panitia, Profil Publik Instansi,
 * dan Direktori Instansi Admin.
 */
@Composable
fun OrganizationAdminHistoryCard(
    organization: OfficialOrganization,
    tenures: List<OrganizationAdminTenure>,
    modifier: Modifier = Modifier,
    onEndActiveTenureClick: ((OrganizationAdminTenure) -> Unit)? = null,
    onViewOrganizationClick: (() -> Unit)? = null
) {
    val active = tenures.filter { it.status == OrganizationAdminStatus.AKTIF }
    val pending = tenures.filter { it.status == OrganizationAdminStatus.MENUNGGU_VERIFIKASI }
    val history = tenures.filter {
        it.status == OrganizationAdminStatus.BERAKHIR || it.status == OrganizationAdminStatus.DITOLAK
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(DeventraShapes.Card)
            .background(DeventraColors.SurfaceContainerLowest)
            .border(1.dp, DeventraColors.OutlineVariant, DeventraShapes.Card)
            .padding(DeventraThemeTokens.spacing.spaceMd),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(DeventraShapes.Control)
                    .background(DeventraColors.NavyDeep),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccountBalance,
                    contentDescription = null,
                    tint = DeventraColors.GoldCream,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = organization.name,
                        style = DeventraThemeTokens.typography.labelLg.copy(fontWeight = FontWeight.Bold),
                        color = DeventraColors.NavyDeep,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (organization.isVerified) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = "Instansi Terverifikasi",
                            tint = DeventraColors.GoldMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = "${organization.unitType.label} • ${organization.primaryLocation}",
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.OnSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (onViewOrganizationClick != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kuota admin aktif: ${active.size}/${organization.maxActiveAdmins}",
                    style = DeventraThemeTokens.typography.caption.copy(fontWeight = FontWeight.SemiBold),
                    color = DeventraColors.OnSurfaceVariant
                )
                TextButton(onClick = onViewOrganizationClick) {
                    Text(
                        text = "Lihat Profil Publik",
                        style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
                        color = DeventraColors.NavyDeep
                    )
                }
            }
        }

        HorizontalDivider(color = DeventraColors.OutlineVariant.copy(alpha = 0.6f))

        // Admin Aktif
        TenureSectionTitle(title = "Admin Aktif (${active.size})")
        if (active.isEmpty()) {
            Text(
                text = "Belum ada admin aktif pada instansi ini.",
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )
        } else {
            active.forEach { tenure ->
                TenureRowItem(
                    tenure = tenure,
                    tone = SemanticTone.SUCCESS,
                    periodText = "Mulai: ${tenure.startedAt} • Aktif",
                    onEndClick = onEndActiveTenureClick?.let { handler -> { handler(tenure) } }
                )
            }
        }

        // Menunggu Verifikasi
        if (pending.isNotEmpty()) {
            HorizontalDivider(color = DeventraColors.OutlineVariant.copy(alpha = 0.5f))
            TenureSectionTitle(
                title = "Menunggu Verifikasi (${pending.size})",
                icon = Icons.Rounded.PendingActions
            )
            pending.forEach { tenure ->
                TenureRowItem(
                    tenure = tenure,
                    tone = SemanticTone.WARNING,
                    periodText = "Diajukan • Menunggu verifikasi Admin Kampus"
                )
            }
        }

        // Riwayat Sebelumnya
        if (history.isNotEmpty()) {
            HorizontalDivider(color = DeventraColors.OutlineVariant.copy(alpha = 0.5f))
            TenureSectionTitle(
                title = "Riwayat Masa Jabatan (${history.size})",
                icon = Icons.Rounded.History
            )
            history.forEach { tenure ->
                val period = if (!tenure.endedAt.isNullOrBlank()) {
                    "Mulai: ${tenure.startedAt} — Berakhir: ${tenure.endedAt}"
                } else {
                    "Mulai: ${tenure.startedAt}"
                }
                TenureRowItem(
                    tenure = tenure,
                    tone = if (tenure.status == OrganizationAdminStatus.DITOLAK) {
                        SemanticTone.ERROR
                    } else {
                        SemanticTone.INFO
                    },
                    periodText = period
                )
            }
        }
    }
}

@Composable
private fun TenureSectionTitle(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DeventraColors.NavyDeep,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = title,
            style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
            color = DeventraColors.NavyDeep
        )
    }
}

@Composable
private fun TenureRowItem(
    tenure: OrganizationAdminTenure,
    tone: SemanticTone,
    periodText: String,
    onEndClick: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DeventraShapes.Control)
            .background(DeventraColors.Background)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            when (tone) {
                                SemanticTone.SUCCESS -> DeventraColors.Success
                                SemanticTone.WARNING -> DeventraColors.Warning
                                SemanticTone.ERROR -> DeventraColors.Error
                                SemanticTone.INFO -> DeventraColors.OnSurfaceVariant
                            }
                        )
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tenure.adminName,
                        style = DeventraThemeTokens.typography.labelLg.copy(fontWeight = FontWeight.Bold),
                        color = DeventraColors.OnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${tenure.roleTitle} • ${tenure.adminEmail}",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.OnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            DeventraSemanticBadge(
                text = tenure.status.label,
                tone = tone
            )
        }

        Text(
            text = periodText,
            style = DeventraThemeTokens.typography.caption.copy(fontWeight = FontWeight.Medium),
            color = DeventraColors.NavyDeep
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Description,
                contentDescription = null,
                tint = DeventraColors.OnSurfaceVariant,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = "SK: ${tenure.mandateLetterNumber} (${tenure.mandateDocumentName})",
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (onEndClick != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onEndClick) {
                    Text(
                        text = "Akhiri Masa Jabatan",
                        style = DeventraThemeTokens.typography.caption.copy(fontWeight = FontWeight.Bold),
                        color = DeventraColors.Error
                    )
                }
            }
        }
    }
}
