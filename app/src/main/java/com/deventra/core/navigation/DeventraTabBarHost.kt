package com.deventra.core.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.deventra.core.components.AdminNavTab
import com.deventra.core.components.DeventraAdminBottomBar
import com.deventra.core.components.DeventraGlassState
import com.deventra.core.components.DeventraOrganizerBottomBar
import com.deventra.core.components.DeventraParticipantBottomBar
import com.deventra.core.components.LocalTabBarHosted
import com.deventra.core.components.OrganizerNavTab
import com.deventra.core.components.ParticipantNavTab

/** Peran pemilik bilah navigasi bawah. */
internal enum class TabBarRole { PESERTA, PANITIA, ADMIN }

/** Posisi sebuah halaman tab: milik peran apa dan urutan ke berapa (0 = paling kiri). */
internal data class TabSlot(val role: TabBarRole, val index: Int)

/** Halaman tab setiap peran, sesuai urutan pada bilah navigasi bawah. */
internal object DeventraTabRoutes {
    private val slots: Map<String, TabSlot> = buildMap {
        listOf(
            DeventraRoute.Beranda.route,
            DeventraRoute.Jelajahi.route,
            DeventraRoute.Tiket.route,
            DeventraRoute.Profil.route
        ).forEachIndexed { i, route -> put(route, TabSlot(TabBarRole.PESERTA, i)) }
        listOf(
            DeventraRoute.RingkasanPanitia.route,
            DeventraRoute.AcaraSaya.route,
            DeventraRoute.DaftarPeserta.route,
            DeventraRoute.ProfilPanitia.route
        ).forEachIndexed { i, route -> put(route, TabSlot(TabBarRole.PANITIA, i)) }
        listOf(
            DeventraRoute.RingkasanAdmin.route,
            DeventraRoute.VerifikasiPanitia.route,
            DeventraRoute.ManajemenPengguna.route,
            DeventraRoute.ProfilAdmin.route
        ).forEachIndexed { i, route -> put(route, TabSlot(TabBarRole.ADMIN, i)) }
    }

    fun slotFor(route: String?): TabSlot? = route?.let(slots::get)

    fun isTab(route: String?): Boolean = slotFor(route) != null
}

/**
 * Isi halaman tab. Bilah navigasi di dalam halaman diganti ruang kosong setinggi bilah, karena yang
 * tampil adalah satu bilah tetap milik [DeventraPersistentTabBar]. Dengan begitu bilah tidak ikut
 * bergeser saat halaman berganti, dan indikator emasnya meluncur dari tab lama ke tab baru.
 */
@Composable
internal fun HostedTabPage(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalTabBarHosted provides true, content = content)
}

/**
 * Satu bilah navigasi bawah untuk semua halaman tab, digambar di atas NavHost. Muncul meluncur dari
 * bawah saat masuk ke halaman tab, dan turun saat membuka halaman bertingkat (detail, pemindai, dll.).
 */
@Composable
internal fun BoxScope.DeventraPersistentTabBar(
    currentRoute: String?,
    glassState: DeventraGlassState,
    onParticipantTabSelected: (ParticipantNavTab) -> Unit,
    onOrganizerTabSelected: (OrganizerNavTab) -> Unit,
    onAdminTabSelected: (AdminNavTab) -> Unit,
    onParticipantScanClick: () -> Unit,
    onOrganizerScanClick: () -> Unit
) {
    val slot = DeventraTabRoutes.slotFor(currentRoute)
    // Posisi terakhir tetap dipakai selama bilah turun keluar layar.
    val lastSlot = remember { arrayOfNulls<TabSlot>(1) }
    if (slot != null) lastSlot[0] = slot

    AnimatedVisibility(
        visible = slot != null,
        modifier = Modifier.align(Alignment.BottomCenter),
        enter = slideInVertically(tween(420, easing = EmphasizedDecelerate)) { it } +
            fadeIn(tween(240, delayMillis = 60)),
        exit = slideOutVertically(tween(280, easing = EmphasizedAccelerate)) { it } +
            fadeOut(tween(200, delayMillis = 60))
    ) {
        val shown = slot ?: lastSlot[0] ?: return@AnimatedVisibility
        when (shown.role) {
            TabBarRole.PESERTA -> DeventraParticipantBottomBar(
                selectedTab = ParticipantNavTab.entries[shown.index],
                onTabSelected = onParticipantTabSelected,
                glassState = glassState,
                onScanClick = onParticipantScanClick
            )
            TabBarRole.PANITIA -> DeventraOrganizerBottomBar(
                selectedTab = OrganizerNavTab.entries[shown.index],
                onTabSelected = onOrganizerTabSelected,
                glassState = glassState,
                onScanClick = onOrganizerScanClick
            )
            TabBarRole.ADMIN -> DeventraAdminBottomBar(
                selectedTab = AdminNavTab.entries[shown.index],
                onTabSelected = onAdminTabSelected,
                glassState = glassState
            )
        }
    }
}
