package com.deventra.core.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.automirrored.rounded.FactCheck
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
 * item nonaktif putih, ikon Rounded 24dp, serta area system navigation bar Android tetap putih.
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = barNavy,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            shadowElevation = 10.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                entries.forEachIndexed { index, entry ->
                    val isSelected = index == selectedIndex
                    val containerColor = if (isSelected) activeGoldPill else Color.Transparent
                    val contentColor = if (isSelected) barNavy else Color.White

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
                        Icon(
                            imageVector = if (isSelected) entry.selectedIcon else entry.unselectedIcon,
                            contentDescription = entry.label,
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
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        )
    }
}

enum class ParticipantNavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    BERANDA("Beranda", Icons.Rounded.Home, Icons.Rounded.Home),
    JELAJAHI("Jelajahi", Icons.Rounded.Explore, Icons.Rounded.Explore),
    TIKET("Tiket", Icons.Rounded.ConfirmationNumber, Icons.Rounded.ConfirmationNumber),
    PROFIL("Profil", Icons.Rounded.Person, Icons.Rounded.Person)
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
    RINGKASAN("Ringkasan", Icons.Rounded.Dashboard, Icons.Rounded.Dashboard),
    ACARA_SAYA("Acara Saya", Icons.AutoMirrored.Rounded.EventNote, Icons.AutoMirrored.Rounded.EventNote),
    PESERTA("Peserta", Icons.Rounded.Groups, Icons.Rounded.Groups),
    PROFIL("Profil", Icons.Rounded.Person, Icons.Rounded.Person)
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
    RINGKASAN("Ringkasan", Icons.Rounded.Dashboard, Icons.Rounded.Dashboard),
    TINJAUAN("Tinjauan", Icons.AutoMirrored.Rounded.FactCheck, Icons.AutoMirrored.Rounded.FactCheck),
    PENGGUNA("Pengguna", Icons.Rounded.Group, Icons.Rounded.Group),
    PROFIL("Profil", Icons.Rounded.Person, Icons.Rounded.Person)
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
