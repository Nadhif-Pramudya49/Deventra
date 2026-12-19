package com.deventra.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.navigation.NavBackStackEntry
import com.deventra.core.navigation.ScanRevealTransition.isOpeningScanner
import com.deventra.core.navigation.ScanRevealTransition.isReturningFromScanner

/**
 * Transisi halaman Deventra, dikembangkan dari sistem gerak Material 3 dengan kurva "emphasized":
 * - **Push berlapis** (halaman bertingkat, mis. Beranda → Detail Acara → Konfirmasi): halaman baru meluncur
 *   dari 30% lebar layar sambil membesar dari 96%, sementara halaman lama bergeser pelan 12% ke belakang,
 *   mengecil ke 94%, dan memudar sehingga terasa ada kedalaman (parallax). Saat kembali, arahnya dibalik.
 * - **Fade through terangkat** (antar-tab bilah bawah dan pergantian peran): halaman lama memudar cepat,
 *   halaman baru naik 3% sambil membesar dari 94% dan memudar masuk.
 * - **Zoom through** (Splash/Login ↔ aplikasi): halaman lama membesar dan memudar seolah dilewati,
 *   halaman baru mendarat dari 108% ke ukuran normal.
 * - **Circle reveal**: tombol Scan di tengah bilah bawah, lihat [ScanRevealTransition].
 */
object DeventraNavTransitions {

    private const val PUSH_DURATION = 460
    private const val TAB_DURATION = 360
    private const val ZOOM_DURATION = 520
    private const val QUICK_FADE = 110

    /** Halaman tingkat atas: tab bilah bawah setiap peran. */
    private val topLevelRoutes = setOf(
        DeventraRoute.Beranda.route,
        DeventraRoute.Jelajahi.route,
        DeventraRoute.Tiket.route,
        DeventraRoute.Profil.route,
        DeventraRoute.RingkasanPanitia.route,
        DeventraRoute.AcaraSaya.route,
        DeventraRoute.DaftarPeserta.route,
        DeventraRoute.ProfilPanitia.route,
        DeventraRoute.RingkasanAdmin.route,
        DeventraRoute.VerifikasiPanitia.route,
        DeventraRoute.ManajemenPengguna.route,
        DeventraRoute.ProfilAdmin.route
    )

    /** Halaman pintu masuk aplikasi: berpindah dari/ke sini memakai zoom through. */
    private val entryRoutes = setOf(DeventraRoute.Splash.route, DeventraRoute.Login.route)

    private enum class Motion { PUSH, TAB, ZOOM }

    private val NavBackStackEntry.route: String? get() = destination.route
    private val NavBackStackEntry.isTopLevel: Boolean get() = route in topLevelRoutes

    private fun AnimatedContentTransitionScope<NavBackStackEntry>.motion(): Motion {
        val from = initialState
        val to = targetState
        return when {
            from.route == DeventraRoute.Splash.route || to.route == DeventraRoute.Splash.route -> Motion.ZOOM
            (from.route in entryRoutes && to.isTopLevel) || (from.isTopLevel && to.route in entryRoutes) -> Motion.ZOOM
            from.isTopLevel && to.isTopLevel -> Motion.TAB
            else -> Motion.PUSH
        }
    }

    // Push berlapis
    private fun pushEnter(forward: Boolean): EnterTransition =
        slideInHorizontally(tween(PUSH_DURATION, easing = EmphasizedDecelerate)) { width ->
            if (forward) (width * 0.30f).toInt() else -(width * 0.12f).toInt()
        } + fadeIn(tween(PUSH_DURATION / 2, delayMillis = 40, easing = LinearOutSlowInEasing)) +
            scaleIn(
                initialScale = if (forward) 0.96f else 0.94f,
                animationSpec = tween(PUSH_DURATION, easing = EmphasizedDecelerate)
            )

    private fun pushExit(forward: Boolean): ExitTransition =
        slideOutHorizontally(tween(PUSH_DURATION, easing = EmphasizedDecelerate)) { width ->
            if (forward) -(width * 0.12f).toInt() else (width * 0.30f).toInt()
        } + fadeOut(tween(PUSH_DURATION / 2, delayMillis = if (forward) 60 else 0, easing = FastOutLinearInEasing)) +
            scaleOut(
                targetScale = if (forward) 0.94f else 0.96f,
                animationSpec = tween(PUSH_DURATION, easing = EmphasizedDecelerate)
            )

    // Fade through terangkat
    private val tabEnter: EnterTransition =
        fadeIn(tween(TAB_DURATION - QUICK_FADE, delayMillis = QUICK_FADE, easing = LinearOutSlowInEasing)) +
            scaleIn(
                initialScale = 0.94f,
                animationSpec = tween(TAB_DURATION - QUICK_FADE, delayMillis = QUICK_FADE, easing = EmphasizedDecelerate)
            ) +
            slideInVertically(
                tween(TAB_DURATION - QUICK_FADE, delayMillis = QUICK_FADE, easing = EmphasizedDecelerate)
            ) { height -> (height * 0.03f).toInt() }

    private val tabExit: ExitTransition =
        fadeOut(tween(QUICK_FADE, easing = FastOutLinearInEasing)) +
            scaleOut(targetScale = 0.98f, animationSpec = tween(QUICK_FADE, easing = FastOutLinearInEasing))

    // Zoom through
    private val zoomEnter: EnterTransition =
        fadeIn(tween(ZOOM_DURATION - 160, delayMillis = 120, easing = LinearOutSlowInEasing)) +
            scaleIn(initialScale = 1.08f, animationSpec = tween(ZOOM_DURATION, easing = EmphasizedDecelerate))

    private val zoomExit: ExitTransition =
        fadeOut(tween(220, easing = FastOutLinearInEasing)) +
            scaleOut(targetScale = 1.06f, animationSpec = tween(ZOOM_DURATION, easing = EmphasizedAccelerate))

    val enter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        if (isOpeningScanner()) {
            EnterTransition.None
        } else {
            when (motion()) {
                Motion.ZOOM -> zoomEnter
                Motion.TAB -> tabEnter
                Motion.PUSH -> pushEnter(forward = true)
            }
        }
    }

    val exit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        if (isOpeningScanner()) {
            ScanRevealTransition.keepAlive
        } else {
            when (motion()) {
                Motion.ZOOM -> zoomExit
                Motion.TAB -> tabExit
                Motion.PUSH -> pushExit(forward = true)
            }
        }
    }

    val popEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        if (isReturningFromScanner()) {
            EnterTransition.None
        } else {
            when (motion()) {
                Motion.ZOOM -> zoomEnter
                Motion.TAB -> tabEnter
                Motion.PUSH -> pushEnter(forward = false)
            }
        }
    }

    val popExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        if (isReturningFromScanner()) {
            ScanRevealTransition.keepAlive
        } else {
            when (motion()) {
                Motion.ZOOM -> zoomExit
                Motion.TAB -> tabExit
                Motion.PUSH -> pushExit(forward = false)
            }
        }
    }
}
