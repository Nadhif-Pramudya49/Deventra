package com.deventra.core.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraThemeTokens
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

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
 * Komponen reusable tunggal bilah navigasi bawah bergaya liquid glass: pil melayang berkaca navy
 * buram (konten layar terlihat samar di belakangnya), tepi berkilau tipis, dan indikator Muted Gold
 * yang mengalir di antara tab (tepi depan bergerak lebih cepat daripada tepi belakang sehingga
 * indikator meregang seperti cairan). Ikon 24dp terisi saat aktif, garis saat nonaktif.
 *
 * Bilah mengapung di atas system navigation bar; agar efek kaca terlihat, layar harus menandai
 * daftar kontennya dengan [deventraGlassSource] dan memberi ruang bawah lewat [plusBottom].
 * Tanpa [glassState] (atau di bawah Android 12) bilah memakai kaca navy pekat tanpa blur.
 */
@Composable
private fun DeventraNavyBottomBar(
    entries: List<DeventraBottomNavEntry>,
    selectedIndex: Int,
    onEntrySelected: (Int) -> Unit,
    glassState: DeventraGlassState?,
    modifier: Modifier = Modifier
) {
    val barNavy = DeventraColors.NavyDeep
    val activeGold = DeventraColors.GoldMuted
    val pillShape = RoundedCornerShape(30.dp)
    val blurActive = glassState != null && isGlassBlurSupported
    val tint = barNavy.copy(alpha = glassTintAlpha(blurActive))

    val glassModifier = if (glassState != null) {
        Modifier.hazeEffect(
            state = glassState.haze,
            style = HazeStyle(
                backgroundColor = DeventraColors.Background,
                tints = listOf(HazeTint(tint)),
                blurRadius = 22.dp,
                noiseFactor = 0.06f,
                fallbackTint = HazeTint(barNavy.copy(alpha = glassTintAlpha(blurSupported = false)))
            )
        )
    } else {
        Modifier.background(tint)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 10.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 18.dp, shape = pillShape, ambientColor = barNavy, spotColor = barNavy)
                .clip(pillShape)
                .then(glassModifier)
                // Kilau kaca: pantulan cahaya lembut di separuh atas.
                .background(
                    Brush.verticalGradient(
                        0f to Color.White.copy(alpha = 0.16f),
                        0.5f to Color.White.copy(alpha = 0.02f),
                        1f to Color.Transparent
                    )
                )
                // Tepi kaca: lebih terang di atas, memudar ke bawah.
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.42f), Color.White.copy(alpha = 0.06f))
                    ),
                    shape = pillShape
                )
                .padding(6.dp)
        ) {
            val itemWidth = maxWidth / entries.size.coerceAtLeast(1)
            val target = itemWidth * selectedIndex
            // Dua tepi dengan pegas berbeda menghasilkan regangan "cair" saat berpindah tab.
            val fastEdge by animateDpAsState(
                targetValue = target,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 520f),
                label = "glassIndicatorFast"
            )
            val slowEdge by animateDpAsState(
                targetValue = target,
                animationSpec = spring(dampingRatio = 0.86f, stiffness = 190f),
                label = "glassIndicatorSlow"
            )
            val indicatorStart = minOf(fastEdge, slowEdge)
            val indicatorWidth = (maxOf(fastEdge, slowEdge) - indicatorStart) + itemWidth

            Box(
                modifier = Modifier
                    .offset(x = indicatorStart)
                    .width(indicatorWidth)
                    .height(54.dp)
                    .shadow(elevation = 6.dp, shape = RoundedCornerShape(24.dp), spotColor = activeGold)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFFF1D79F), activeGold)
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(24.dp)
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .selectableGroup(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                entries.forEachIndexed { index, entry ->
                    val isSelected = index == selectedIndex
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) barNavy else Color.White.copy(alpha = 0.92f),
                        label = "bottomNavContent"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(24.dp))
                            .selectable(
                                selected = isSelected,
                                role = Role.Tab,
                                onClick = { onEntrySelected(index) }
                            )
                            .padding(horizontal = 4.dp),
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
                        Spacer(modifier = Modifier.height(2.dp))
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
    modifier: Modifier = Modifier,
    glassState: DeventraGlassState? = null
) {
    val tabs = ParticipantNavTab.entries
    DeventraNavyBottomBar(
        entries = tabs.map { DeventraBottomNavEntry(it.label, it.selectedIcon, it.unselectedIcon) },
        selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0),
        onEntrySelected = { index -> onTabSelected(tabs[index]) },
        glassState = glassState,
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
    modifier: Modifier = Modifier,
    glassState: DeventraGlassState? = null
) {
    val tabs = OrganizerNavTab.entries
    DeventraNavyBottomBar(
        entries = tabs.map { DeventraBottomNavEntry(it.label, it.selectedIcon, it.unselectedIcon) },
        selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0),
        onEntrySelected = { index -> onTabSelected(tabs[index]) },
        glassState = glassState,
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
    modifier: Modifier = Modifier,
    glassState: DeventraGlassState? = null
) {
    val tabs = AdminNavTab.entries
    DeventraNavyBottomBar(
        entries = tabs.map { DeventraBottomNavEntry(it.label, it.selectedIcon, it.unselectedIcon) },
        selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0),
        onEntrySelected = { index -> onTabSelected(tabs[index]) },
        glassState = glassState,
        modifier = modifier
    )
}
