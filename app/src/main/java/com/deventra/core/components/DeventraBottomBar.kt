package com.deventra.core.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraThemeTokens

/**
 * Item generik bilah navigasi bawah yang dipakai bersama oleh seluruh peran
 * (Peserta, Panitia, Administrator).
 */
private data class DeventraBottomNavEntry(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

/**
 * Komponen reusable tunggal bilah navigasi bawah Deep Navy (#0B2752) dengan sudut atas
 * membulat 22dp, item aktif berbentuk kotak membulat Muted Gold (#E3BE76) berikon/teks Deep Navy,
 * item nonaktif putih, ikon 24dp (terisi saat aktif, garis saat nonaktif).
 *
 * Sesuai standar edge-to-edge Android, latar navy diteruskan sampai tepi bawah layar di belakang
 * system navigation bar (gesture handle / tombol 3), dan ikon sistem dibuat terang selama bar tampil.
 */
@Composable
private fun DeventraNavyBottomBar(
    entries: List<DeventraBottomNavEntry>,
    selectedIndex: Int,
    onEntrySelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val barNavy = DeventraColors.NavyDeep
    val activeGoldPill = DeventraColors.GoldMuted

    SystemBarIconEffect(lightStatusIcons = null, lightNavigationIcons = true)

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = barNavy,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 10.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            entries.forEachIndexed { index, entry ->
                val isSelected = index == selectedIndex
                // Transparan memakai warna emas beralfa 0 agar animasi tidak melewati warna gelap.
                val containerColor by animateColorAsState(
                    targetValue = if (isSelected) activeGoldPill else activeGoldPill.copy(alpha = 0f),
                    label = "bottomNavContainer"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) barNavy else Color.White,
                    label = "bottomNavContent"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 3.dp)
                        .heightIn(min = 50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(containerColor)
                        .selectable(
                            selected = isSelected,
                            role = Role.Tab,
                            onClick = { onEntrySelected(index) }
                        )
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Label teks di bawah sudah dibacakan TalkBack; ikon cukup dekoratif.
                    Icon(
                        imageVector = if (isSelected) entry.selectedIcon else entry.unselectedIcon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = entry.label,
                        style = DeventraThemeTokens.typography.caption.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

enum class ParticipantNavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    BERANDA("Beranda", Icons.Rounded.Home, Icons.Outlined.Home),
    JELAJAHI("Jelajahi", Icons.Rounded.Explore, Icons.Outlined.Explore),
    TIKET("Tiket", Icons.Rounded.ConfirmationNumber, Icons.Outlined.ConfirmationNumber),
    PROFIL("Profil", Icons.Rounded.Person, Icons.Outlined.Person)
}

/**
 * Bilah navigasi bawah untuk peran Peserta dengan 4 tab tetap:
 * Beranda, Jelajahi, Tiket, dan Profil.
 */
@Composable
fun DeventraParticipantBottomBar(
    selectedTab: ParticipantNavTab,
    onTabSelected: (ParticipantNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = ParticipantNavTab.entries
    DeventraNavyBottomBar(
        entries = tabs.map { DeventraBottomNavEntry(it.label, it.selectedIcon, it.unselectedIcon) },
        selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0),
        onEntrySelected = { index -> onTabSelected(tabs[index]) },
        modifier = modifier
    )
}

enum class OrganizerNavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    RINGKASAN("Ringkasan", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    ACARA_SAYA("Acara Saya", Icons.AutoMirrored.Rounded.EventNote, Icons.AutoMirrored.Outlined.EventNote),
    PESERTA("Peserta", Icons.Rounded.Groups, Icons.Outlined.Groups),
    PROFIL("Profil", Icons.Rounded.Person, Icons.Outlined.Person)
}

/**
 * Bilah navigasi bawah khusus peran Panitia: Ringkasan, Acara Saya, Peserta, dan Profil.
 */
@Composable
fun DeventraOrganizerBottomBar(
    selectedTab: OrganizerNavTab,
    onTabSelected: (OrganizerNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = OrganizerNavTab.entries
    DeventraNavyBottomBar(
        entries = tabs.map { DeventraBottomNavEntry(it.label, it.selectedIcon, it.unselectedIcon) },
        selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0),
        onEntrySelected = { index -> onTabSelected(tabs[index]) },
        modifier = modifier
    )
}

enum class AdminNavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    RINGKASAN("Ringkasan", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    TINJAUAN("Tinjauan", Icons.AutoMirrored.Rounded.FactCheck, Icons.AutoMirrored.Outlined.FactCheck),
    PENGGUNA("Pengguna", Icons.Rounded.Group, Icons.Outlined.Group),
    PROFIL("Profil", Icons.Rounded.Person, Icons.Outlined.Person)
}

/**
 * Bilah navigasi bawah khusus peran Administrator: Ringkasan, Tinjauan, Pengguna, dan Profil.
 */
@Composable
fun DeventraAdminBottomBar(
    selectedTab: AdminNavTab,
    onTabSelected: (AdminNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = AdminNavTab.entries
    DeventraNavyBottomBar(
        entries = tabs.map { DeventraBottomNavEntry(it.label, it.selectedIcon, it.unselectedIcon) },
        selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0),
        onEntrySelected = { index -> onTabSelected(tabs[index]) },
        modifier = modifier
    )
}
