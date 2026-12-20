package com.deventra.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.navigation.NavBackStackEntry
import com.deventra.core.navigation.ScanRevealTransition.isOpeningScanner
import com.deventra.core.navigation.ScanRevealTransition.isReturningFromScanner

/**
 * Transisi halaman Deventra, dikembangkan dari sistem gerak Material 3 dengan kurva "emphasized":
 * - **Push berlapis** (halaman bertingkat, mis. Beranda → Detail Acara → Konfirmasi): halaman baru meluncur
 *   dari 30% lebar layar sambil membesar dari 96%, sementara halaman lama bergeser pelan 12% ke belakang,
 *   mengecil ke 94%, dan memudar sehingga terasa ada kedalaman (parallax). Saat kembali, arahnya dibalik.
 * - **Tab bilah bawah**: halaman bergeser 24% mengikuti arah tab yang diketuk sambil berganti pudar,
 *   sementara bilahnya tetap diam dan indikator emasnya meluncur (lihat [DeventraPersistentTabBar]).
 *   Saat berganti peran: fade through terangkat (halaman baru naik 3% dan membesar dari 94%).
 * - **Zoom through** (Splash/Login ↔ aplikasi): halaman lama membesar dan memudar seolah dilewati,
 *   halaman baru mendarat dari 108% ke ukuran normal.
 * - **Circle reveal**: tombol Scan di tengah bilah bawah, lihat [ScanRevealTransition].
 *
 * Kenapa tidak memakai transisi bawaan NavHost: jam animasi NavHost mulai berjalan saat navigasi,
 * sedangkan halaman baru yang berat (daftar acara, gambar) bisa butuh ratusan milidetik untuk frame
 * pertamanya, sehingga animasi sudah "selesai" sebelum sempat terlihat. Di sini NavHost hanya mencatat
 * jenis gerakan dan menahan halaman lama; animasinya dijalankan [DeventraPage] setelah frame pertama
 * halaman tergambar, sehingga selalu terlihat utuh di perangkat apa pun.
 */
object DeventraNavTransitions {

    internal enum class Kind { NONE, PUSH, TAB, ZOOM }

    /** Gerakan navigasi. [pop] = kembali; [direction] = arah tab (1 kanan, -1 kiri, 0 beda peran). */
    internal data class PageMotion(val kind: Kind, val pop: Boolean = false, val direction: Int = 0)

    private val NoMotion = PageMotion(Kind.NONE)

    /** Gerakan navigasi terakhir; dibaca sekali oleh halaman saat mulai masuk atau keluar. */
    @Volatile
    private var lastMotion: PageMotion = NoMotion

    internal fun currentMotion(): PageMotion = lastMotion

    /** Halaman pintu masuk aplikasi: berpindah dari/ke sini memakai zoom through. */
    private val entryRoutes = setOf(DeventraRoute.Splash.route, DeventraRoute.Login.route)

    private val NavBackStackEntry.route: String? get() = destination.route
    private val NavBackStackEntry.isTopLevel: Boolean get() = DeventraTabRoutes.isTab(route)

    private fun AnimatedContentTransitionScope<NavBackStackEntry>.kind(): Kind {
        val from = initialState
        val to = targetState
        return when {
            from.route == DeventraRoute.Splash.route || to.route == DeventraRoute.Splash.route -> Kind.ZOOM
            (from.route in entryRoutes && to.isTopLevel) || (from.isTopLevel && to.route in entryRoutes) -> Kind.ZOOM
            from.isTopLevel && to.isTopLevel -> Kind.TAB
            else -> Kind.PUSH
        }
    }

    private fun AnimatedContentTransitionScope<NavBackStackEntry>.tabDirection(): Int {
        val from = DeventraTabRoutes.slotFor(initialState.route) ?: return 0
        val to = DeventraTabRoutes.slotFor(targetState.route) ?: return 0
        if (from.role != to.role) return 0
        return Integer.signum(to.index - from.index)
    }

    private fun AnimatedContentTransitionScope<NavBackStackEntry>.record(pop: Boolean) {
        lastMotion = if (initialState.id == targetState.id) {
            // Halaman pertama saat aplikasi dibuka: tampil apa adanya.
            NoMotion
        } else if (isOpeningScanner() || isReturningFromScanner()) {
            // Halaman asal diam di bawah lingkaran; animasinya milik ScannerReveal.
            NoMotion
        } else {
            PageMotion(kind = kind(), pop = pop, direction = tabDirection())
        }
    }

    /**
     * Halaman lama ditahan tetap ada (animasinya dijalankan [DeventraPage]) sampai halaman baru selesai
     * masuk, lalu dilepas tanpa terlihat. Jeda dibuat longgar untuk perangkat yang lambat menyusun
     * halaman baru.
     */
    private const val HOLD_MILLIS = 560
    private val hold: ExitTransition = fadeOut(tween(durationMillis = 1, delayMillis = HOLD_MILLIS))

    val enter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        record(pop = false)
        EnterTransition.None
    }

    val exit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        record(pop = false)
        hold
    }

    val popEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        record(pop = true)
        EnterTransition.None
    }

    val popExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        record(pop = true)
        hold
    }

    internal fun durationOf(kind: Kind): Int = when (kind) {
        Kind.PUSH -> 380
        Kind.TAB -> 300
        Kind.ZOOM -> 440
        Kind.NONE -> 0
    }
}

/**
 * Membungkus isi setiap halaman NavHost dan menjalankan animasi masuk/keluarnya sesuai gerakan
 * navigasi terakhir (lihat [DeventraNavTransitions]). Animasi masuk dimulai setelah frame pertama
 * halaman tergambar; animasi keluar halaman lama dimulai bersamaan.
 */
@Composable
fun AnimatedVisibilityScope.DeventraPage(content: @Composable () -> Unit) {
    val exiting = transition.targetState == EnterExitState.PostExit
    var enterGeneration by remember { mutableIntStateOf(0) }
    var wasExiting by remember { mutableStateOf(exiting) }
    if (wasExiting && !exiting) {
        enterGeneration++
    }
    wasExiting = exiting

    val enterMotion = remember(enterGeneration) { DeventraNavTransitions.currentMotion() }
    val enterProgress = remember(enterGeneration) {
        Animatable(if (enterMotion.kind == DeventraNavTransitions.Kind.NONE) 1f else 0f)
    }
    LaunchedEffect(enterGeneration) {
        if (enterProgress.value < 1f) {
            withFrameNanos { }
            enterProgress.animateTo(
                1f,
                tween(DeventraNavTransitions.durationOf(enterMotion.kind), easing = LinearEasing)
            )
        }
    }

    val exitMotion = remember(exiting) {
        if (exiting) DeventraNavTransitions.currentMotion() else null
    }
    val exitProgress = remember { Animatable(0f) }
    LaunchedEffect(exitMotion) {
        if (exitMotion == null) {
            exitProgress.snapTo(0f)
        } else if (exitMotion.kind != DeventraNavTransitions.Kind.NONE) {
            withFrameNanos { }
            exitProgress.animateTo(
                1f,
                tween(DeventraNavTransitions.durationOf(exitMotion.kind), easing = LinearEasing)
            )
        }
    }

    Box(
        modifier = Modifier.graphicsLayer {
            val outgoing = exitMotion
            if (outgoing != null && outgoing.kind != DeventraNavTransitions.Kind.NONE) {
                applyExit(outgoing, exitProgress.value, size.width)
            } else {
                applyEnter(enterMotion, enterProgress.value, size.width, size.height)
            }
        }
    ) {
        content()
    }
}

/** Nilai 0..1 untuk potongan waktu [startMs, startMs + durationMs] dari animasi sepanjang [totalMs]. */
private fun phase(progress: Float, totalMs: Int, startMs: Int, durationMs: Int, easing: Easing): Float {
    val t = ((progress * totalMs - startMs) / durationMs).coerceIn(0f, 1f)
    return easing.transform(t)
}

private fun lerp(start: Float, end: Float, fraction: Float) = start + (end - start) * fraction

private fun GraphicsLayerScope.applyEnter(
    motion: DeventraNavTransitions.PageMotion,
    progress: Float,
    width: Float,
    height: Float
) {
    if (progress >= 1f) return
    val total = DeventraNavTransitions.durationOf(motion.kind)
    when (motion.kind) {
        DeventraNavTransitions.Kind.NONE -> Unit
        DeventraNavTransitions.Kind.PUSH -> {
            val move = phase(progress, total, 0, total, EmphasizedDecelerate)
            val startOffset = if (motion.pop) -0.12f else 0.30f
            translationX = width * startOffset * (1f - move)
            val scale = lerp(if (motion.pop) 0.94f else 0.96f, 1f, move)
            scaleX = scale
            scaleY = scale
            alpha = phase(progress, total, 0, 180, LinearOutSlowInEasing)
        }
        DeventraNavTransitions.Kind.TAB -> if (motion.direction == 0) {
            val rise = phase(progress, total, 0, total, EmphasizedDecelerate)
            val scale = lerp(0.96f, 1f, rise)
            scaleX = scale
            scaleY = scale
            translationY = height * 0.025f * (1f - rise)
            alpha = phase(progress, total, 0, 210, LinearOutSlowInEasing)
        } else {
            val move = phase(progress, total, 0, total, EmphasizedDecelerate)
            translationX = width * 0.14f * motion.direction * (1f - move)
            alpha = phase(progress, total, 0, 200, LinearOutSlowInEasing)
        }
        DeventraNavTransitions.Kind.ZOOM -> {
            val land = phase(progress, total, 0, total, EmphasizedDecelerate)
            val scale = lerp(1.08f, 1f, land)
            scaleX = scale
            scaleY = scale
            alpha = phase(progress, total, 40, 240, LinearOutSlowInEasing)
        }
    }
}

private fun GraphicsLayerScope.applyExit(
    motion: DeventraNavTransitions.PageMotion,
    progress: Float,
    width: Float
) {
    val total = DeventraNavTransitions.durationOf(motion.kind)
    when (motion.kind) {
        DeventraNavTransitions.Kind.NONE -> Unit
        DeventraNavTransitions.Kind.PUSH -> {
            val move = phase(progress, total, 0, total, EmphasizedDecelerate)
            val endOffset = if (motion.pop) 0.30f else -0.12f
            translationX = width * endOffset * move
            val scale = lerp(1f, if (motion.pop) 0.96f else 0.94f, move)
            scaleX = scale
            scaleY = scale
            alpha = 1f - phase(progress, total, if (motion.pop) 40 else 80, 200, FastOutLinearInEasing)
        }
        DeventraNavTransitions.Kind.TAB -> if (motion.direction == 0) {
            val fade = phase(progress, total, 50, 170, FastOutLinearInEasing)
            val scale = lerp(1f, 0.98f, fade)
            scaleX = scale
            scaleY = scale
            alpha = 1f - fade
        } else {
            val move = phase(progress, total, 0, total, EmphasizedDecelerate)
            translationX = -width * 0.10f * motion.direction * move
            alpha = 1f - phase(progress, total, 60, 180, FastOutLinearInEasing)
        }
        DeventraNavTransitions.Kind.ZOOM -> {
            val grow = phase(progress, total, 0, total, EmphasizedAccelerate)
            val scale = lerp(1f, 1.06f, grow)
            scaleX = scale
            scaleY = scale
            alpha = 1f - phase(progress, total, 0, 240, FastOutLinearInEasing)
        }
    }
}
