package com.deventra.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import com.deventra.core.designsystem.DeventraColors
import kotlin.math.hypot
import kotlin.math.max

/**
 * Transisi "circle reveal" untuk tombol Scan di tengah bilah bawah: halaman pemindai terbuka sebagai
 * lingkaran yang membesar dari tombol (dengan cincin emas di tepinya), dan saat kembali lingkaran
 * menyusut masuk lagi ke tombol. Navigasi ke pemindai dari tempat lain (misalnya detail acara panitia)
 * memakai transisi biasa dari [DeventraNavTransitions].
 */
object ScanRevealTransition {

    /** Rute pemindai yang mendukung circle reveal. */
    val scannerRoutes = setOf(DeventraRoute.PemindaiRegistrasi.route, DeventraRoute.PemindaiQr.route)

    internal data class ActiveReveal(val originInRoot: Offset, val originRoute: String?)

    /** Pusat tombol Scan dalam koordinat root, diperbarui oleh bilah bawah setiap kali posisinya berubah. */
    private var scanButtonCenter: Offset? = null

    private var active by mutableStateOf<ActiveReveal?>(null)

    internal fun updateScanButtonCenter(center: Offset) {
        scanButtonCenter = center
    }

    /** Panggil tepat sebelum navigasi ke pemindai dari tombol Scan. */
    fun begin(originRoute: String?) {
        val origin = scanButtonCenter ?: return
        active = ActiveReveal(origin, originRoute)
    }

    internal fun currentReveal(): ActiveReveal? = active

    internal fun endIfCurrent(reveal: ActiveReveal?) {
        if (reveal != null && active == reveal) active = null
    }

    private fun NavBackStackEntry.isScanner() = destination.route in scannerRoutes

    /**
     * Halaman di bawah lingkaran ditahan tetap tampil selama animasi lingkaran (yang baru dimulai setelah
     * frame pertama tergambar) berjalan, lalu dilepas tanpa terlihat.
     */
    private const val KEEP_ALIVE_MILLIS = 1100
    internal val keepAlive = fadeOut(animationSpec = tween(durationMillis = 1, delayMillis = KEEP_ALIVE_MILLIS))

    internal fun AnimatedContentTransitionScope<NavBackStackEntry>.isOpeningScanner() =
        active != null && targetState.isScanner()

    internal fun AnimatedContentTransitionScope<NavBackStackEntry>.isReturningFromScanner() =
        active != null && initialState.isScanner() && targetState.destination.route == active?.originRoute
}

/**
 * Membungkus isi halaman pemindai. Lingkaran hanya menyusut kembali ke tombol bila pengguna kembali ke
 * halaman asal, bukan saat lanjut ke detail acara. Rute teratas dibaca langsung dari [navController]
 * ketika halaman mulai keluar, karena nilai yang ditangkap lambda grafik navigasi bisa sudah usang.
 */
@Composable
fun AnimatedVisibilityScope.ScannerReveal(
    navController: NavController,
    content: @Composable () -> Unit
) {
    val reveal = remember { ScanRevealTransition.currentReveal() }
    DisposableEffect(Unit) { onDispose { ScanRevealTransition.endIfCurrent(reveal) } }

    if (reveal == null) {
        content()
        return
    }

    val progress = remember { Animatable(0f) }
    val exiting = transition.targetState == EnterExitState.PostExit
    val shrinkBack = exiting && navController.currentBackStackEntry?.destination?.route == reveal.originRoute

    // Mulai setelah frame pertama halaman tergambar: komposisi awal kamera bisa berat, dan tanpa ini
    // lingkaran akan melompat langsung ke ukuran penuh.
    LaunchedEffect(Unit) {
        awaitRenderedFrames()
        progress.animateTo(1f, tween(durationMillis = 560, easing = EmphasizedDecelerate))
    }
    LaunchedEffect(shrinkBack) {
        if (shrinkBack) {
            awaitRenderedFrames()
            progress.animateTo(0f, tween(durationMillis = 440, easing = EmphasizedAccelerate))
        }
    }

    var selfOffset by remember { mutableStateOf(Offset.Zero) }
    Box(
        modifier = Modifier
            .onGloballyPositioned { selfOffset = it.positionInRoot() }
            .circleReveal(progress = { progress.value }, origin = { reveal.originInRoot - selfOffset })
    ) {
        content()
    }
}

/** Menunggu dua frame agar frame berat pertama sudah selesai digambar sebelum animasi dimulai. */
private suspend fun awaitRenderedFrames() {
    withFrameNanos { }
    withFrameNanos { }
}

/** Kurva "emphasized" Material 3 untuk gerak masuk dan keluar. */
internal val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
internal val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

/**
 * Memotong konten menjadi lingkaran berpusat di [origin] dengan jari-jari sebanding [progress] (0 = titik,
 * 1 = menutupi seluruh layar), ditambah cincin emas tipis di tepi lingkaran selama animasi berjalan.
 */
private fun Modifier.circleReveal(progress: () -> Float, origin: () -> Offset): Modifier = drawWithContent {
    val progress = progress()
    val origin = origin()
    if (progress >= 1f) {
        drawContent()
        return@drawWithContent
    }
    if (progress <= 0f) return@drawWithContent

    val maxRadius = max(
        max(hypot(origin.x, origin.y), hypot(size.width - origin.x, origin.y)),
        max(hypot(origin.x, size.height - origin.y), hypot(size.width - origin.x, size.height - origin.y))
    )
    // Mulai sedikit lebih besar dari tombol (29dp) agar lingkaran tampak keluar dari tombol Scan.
    val startRadius = 29.dp.toPx()
    val radius = startRadius + (maxRadius - startRadius) * progress
    val circle = Path().apply {
        addOval(Rect(center = origin, radius = radius))
    }
    clipPath(circle, clipOp = ClipOp.Intersect) {
        this@drawWithContent.drawContent()
    }
    val ringAlpha = (1f - progress).coerceIn(0f, 1f)
    drawCircle(
        color = DeventraColors.GoldMuted.copy(alpha = 0.9f * ringAlpha),
        radius = radius,
        center = origin,
        style = Stroke(width = (2f + 6f * ringAlpha).dp.toPx())
    )
}

/** Dipasang pada tombol Scan agar titik awal lingkaran selalu tepat di tengah tombol. */
fun Modifier.scanRevealOrigin(): Modifier = onGloballyPositioned { coordinates ->
    ScanRevealTransition.updateScanButtonCenter(coordinates.boundsInRoot().center)
}
