package com.deventra.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens

enum class ParticipantNavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    BERANDA("Beranda", Icons.Filled.Home, Icons.Outlined.Home),
    JELAJAHI("Jelajahi", Icons.Filled.Explore, Icons.Outlined.Explore),
    TIKET("Tiket", Icons.Filled.ConfirmationNumber, Icons.Outlined.ConfirmationNumber),
    PROFIL("Profil", Icons.Filled.Person, Icons.Outlined.Person)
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
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DeventraColors.SurfaceContainerLowest,
        shadowElevation = DeventraThemeTokens.elevation.bottomBar
    ) {
        Column {
            HorizontalDivider(
                thickness = DeventraThemeTokens.dimensions.borderWidth,
                color = DeventraColors.SurfaceContainerHigh
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = DeventraThemeTokens.spacing.margin, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ParticipantNavTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val containerColor = if (isSelected) DeventraColors.PrimaryFixed else Color.Transparent
                    val contentColor = if (isSelected) DeventraColors.Primary else DeventraColors.OnSurfaceVariant

                    Column(
                        modifier = Modifier
                            .clip(DeventraShapes.Card)
                            .background(containerColor)
                            .clickable { onTabSelected(tab) }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                            tint = contentColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = DeventraThemeTokens.typography.caption.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = contentColor
                        )
                    }
                }
            }
        }
    }
}

enum class OrganizerNavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    RINGKASAN("Ringkasan", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    ACARA_SAYA("Acara Saya", Icons.Filled.EventNote, Icons.Outlined.EventNote),
    PESERTA("Peserta", Icons.Filled.Groups, Icons.Outlined.Groups),
    PROFIL("Profil", Icons.Filled.Person, Icons.Outlined.Person)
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
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DeventraColors.SurfaceContainerLowest,
        shadowElevation = DeventraThemeTokens.elevation.bottomBar
    ) {
        Column {
            HorizontalDivider(
                thickness = DeventraThemeTokens.dimensions.borderWidth,
                color = DeventraColors.SurfaceContainerHigh
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = DeventraThemeTokens.spacing.margin, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OrganizerNavTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val containerColor = if (isSelected) DeventraColors.PrimaryFixed else Color.Transparent
                    val contentColor = if (isSelected) DeventraColors.Primary else DeventraColors.OnSurfaceVariant

                    Column(
                        modifier = Modifier
                            .clip(DeventraShapes.Card)
                            .background(containerColor)
                            .clickable { onTabSelected(tab) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                            tint = contentColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = DeventraThemeTokens.typography.caption.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = contentColor
                        )
                    }
                }
            }
        }
    }
}

enum class AdminNavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    RINGKASAN("Ringkasan", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    TINJAUAN("Tinjauan", Icons.Filled.FactCheck, Icons.Outlined.FactCheck),
    PENGGUNA("Pengguna", Icons.Filled.Group, Icons.Outlined.Group),
    PROFIL("Profil", Icons.Filled.Person, Icons.Outlined.Person)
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
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DeventraColors.SurfaceContainerLowest,
        shadowElevation = DeventraThemeTokens.elevation.bottomBar
    ) {
        Column {
            HorizontalDivider(
                thickness = DeventraThemeTokens.dimensions.borderWidth,
                color = DeventraColors.SurfaceContainerHigh
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = DeventraThemeTokens.spacing.margin, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AdminNavTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val containerColor = if (isSelected) DeventraColors.PrimaryFixed else Color.Transparent
                    val contentColor = if (isSelected) DeventraColors.Primary else DeventraColors.OnSurfaceVariant

                    Column(
                        modifier = Modifier
                            .clip(DeventraShapes.Card)
                            .background(containerColor)
                            .clickable { onTabSelected(tab) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                            tint = contentColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = DeventraThemeTokens.typography.caption.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = contentColor
                        )
                    }
                }
            }
        }
    }
}
