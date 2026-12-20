package com.deventra.feature.auth

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deventra.R
import com.deventra.core.components.DeventraStatusBarIconEffect
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val SPLASH_TITLE = "DEVENTRA"

/** Titik mulut toa pada kanvas logo 512×512 (badan dan garis suara berbagi kanvas yang sama). */
private val MouthOrigin = TransformOrigin(pivotFractionX = 0.70f, pivotFractionY = 0.43f)

/** Titik tumpu badan toa (pegangan) agar sentakan terasa seperti toa yang ditiup suara. */
private val HandleOrigin = TransformOrigin(pivotFractionX = 0.30f, pivotFractionY = 0.58f)

/** Sudut (derajat, 0 = kanan) dan jangkauan kilatan streak dari mulut toa. */
private val StreakAngles = listOf(-58f, -36f, -16f, 4f, 22f, 40f, 60f)
private val StreakReach = listOf(0.62f, 0.78f, 0.70f, 0.86f, 0.72f, 0.80f, 0.60f)

private val RayLayers = listOf(
    R.drawable.splash_ray_top,
    R.drawable.splash_ray_mid,
    R.drawable.splash_ray_bottom
)

/**
 * Splash Screen Navy & Gold dengan transisi "toa bersuara": toa muncul memantul, lalu berteriak dua kali
 * (badan tersentak, tiga garis suara memancar bergantian, gelombang suara melingkar menyebar, cahaya emas
 * berdenyut), judul DEVENTRA muncul per huruf, bar equalizer bergerak selama persiapan, dan seluruh konten
 * memudar sambil membesar sebelum berpindah halaman.
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    autoNavigateDelayMillis: Long = 2100L,
    prepare: suspend () -> Unit = {}
) {
    DeventraStatusBarIconEffect(
        lightIcons = true,
        lightNavigationIcons = true
    )

    val logoScale = remember { Animatable(0.3f) }
    val logoAlpha = remember { Animatable(0f) }
    val logoRotation = remember { Animatable(-18f) }
    val kick = remember { Animatable(0f) }
    val glow = remember { Animatable(0f) }
    val rays = remember { List(RayLayers.size) { Animatable(0f) } }
    val waves = remember { List(6) { Animatable(0f) } }
    val streaks = remember { List(2) { Animatable(0f) } }
    val titleShine = remember { Animatable(0f) }
    val titleReveal = remember { Animatable(0f) }
    val taglineAlpha = remember { Animatable(0f) }
    val footerAlpha = remember { Animatable(0f) }
    val exit = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        coroutineScope {
            // Persiapan (cek server, pulihkan sesi) berjalan bersamaan dengan animasi splash.
            val preparing = async { prepare() }
            val choreography = launch {
                playSplashChoreography(
                    logoScale, logoAlpha, logoRotation, kick, glow, rays, waves, streaks,
                    titleReveal, titleShine, taglineAlpha, footerAlpha
                )
            }
            delay(autoNavigateDelayMillis)
            preparing.await()
            choreography.join()
            exit.animateTo(1f, tween(durationMillis = 280, easing = FastOutLinearInEasing))
        }
        onFinished()
    }

    val spacing = DeventraThemeTokens.spacing
    val density = LocalDensity.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(DeventraColors.NavyDeep, DeventraColors.NavyDark)
                )
            )
    ) {
        Image(
            painter = painterResource(id = R.drawable.uii_auditorium_kahar_muzakkir),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .alpha(0.12f)
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            DeventraColors.NavyDeep.copy(alpha = 0.88f),
                            DeventraColors.NavyDark.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = 1f - exit.value
                    val grow = 1f + 0.06f * exit.value
                    scaleX = grow
                    scaleY = grow
                }
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = spacing.margin),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(184.dp)
                        .drawBehind {
                            // Cahaya emas lembut di belakang toa yang berdenyut setiap teriakan.
                            val intensity = glow.value
                            if (intensity > 0f) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            DeventraColors.GoldMuted.copy(alpha = 0.42f * intensity),
                                            Color.Transparent
                                        ),
                                        center = center,
                                        radius = size.minDimension * (0.55f + 0.18f * intensity)
                                    ),
                                    radius = size.minDimension * (0.55f + 0.18f * intensity)
                                )
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    MegaphoneLogo(
                        logoScale = logoScale.value,
                        logoAlpha = logoAlpha.value,
                        logoRotation = logoRotation.value,
                        kick = kick.value,
                        rays = rays.map { it.value },
                        waves = waves.map { it.value },
                        streaks = streaks.map { it.value },
                        recoilPx = with(density) { 7.dp.toPx() },
                        modifier = Modifier.size(168.dp)
                    )
                }

                Spacer(modifier = Modifier.height(spacing.spaceSm))

                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        .drawWithContent {
                            drawContent()
                            // Kilau cahaya diagonal yang menyapu judul sekali setelah semua huruf muncul.
                            val shine = titleShine.value
                            if (shine > 0f && shine < 1f) {
                                val band = size.width * 0.35f
                                val x = -band + (size.width + band * 2f) * shine
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            DeventraColors.GoldCream.copy(alpha = 0.95f),
                                            Color.Transparent
                                        ),
                                        start = Offset(x - band, 0f),
                                        end = Offset(x, size.height)
                                    ),
                                    blendMode = BlendMode.SrcAtop
                                )
                            }
                        }
                ) {
                    SPLASH_TITLE.forEachIndexed { index, char ->
                        val local = (titleReveal.value - index).coerceIn(0f, 1f)
                        Text(
                            text = char.toString(),
                            style = DeventraThemeTokens.typography.display.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            modifier = Modifier
                                .padding(horizontal = 2.dp)
                                .graphicsLayer {
                                    alpha = local
                                    translationY = (1f - local) * 14.dp.toPx()
                                    val pop = 0.8f + 0.2f * local
                                    scaleX = pop
                                    scaleY = pop
                                }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(spacing.spaceMd))

                Text(
                    text = "Discover. Participate. Organize.",
                    style = DeventraThemeTokens.typography.bodyMd.copy(
                        fontWeight = FontWeight.Medium,
                        letterSpacing = (0.3f + 1.2f * (1f - taglineAlpha.value)).sp
                    ),
                    color = DeventraColors.GoldCream,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer {
                        alpha = taglineAlpha.value
                        translationY = (1f - taglineAlpha.value) * 8.dp.toPx()
                    }
                )
            }

            Column(
                modifier = Modifier
                    .padding(bottom = spacing.spaceXl)
                    .graphicsLayer { alpha = footerAlpha.value },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
            ) {
                SoundLevelBars()

                Text(
                    text = "Universitas Islam Indonesia",
                    style = DeventraThemeTokens.typography.caption,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}

/**
 * Urutan animasi splash: toa masuk → dua teriakan → judul per huruf → tagline & footer.
 * Seluruhnya selesai sekitar 1,7 detik, di bawah jeda navigasi bawaan.
 */
private suspend fun playSplashChoreography(
    logoScale: Animatable<Float, *>,
    logoAlpha: Animatable<Float, *>,
    logoRotation: Animatable<Float, *>,
    kick: Animatable<Float, *>,
    glow: Animatable<Float, *>,
    rays: List<Animatable<Float, *>>,
    waves: List<Animatable<Float, *>>,
    streaks: List<Animatable<Float, *>>,
    titleReveal: Animatable<Float, *>,
    titleShine: Animatable<Float, *>,
    taglineAlpha: Animatable<Float, *>,
    footerAlpha: Animatable<Float, *>
) = coroutineScope {
    // 1. Toa masuk memantul sambil berputar ke posisi.
    launch { logoAlpha.animateTo(1f, tween(durationMillis = 220)) }
    launch { logoRotation.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = 260f)) }
    launch { logoScale.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 340f)) }
    launch {
        delay(200)
        footerAlpha.animateTo(1f, tween(durationMillis = 500))
    }
    delay(430)

    // 2. Dua teriakan: "TOA! TOA!"
    shout(beat = 0, kick = kick, glow = glow, rays = rays, waves = waves, streak = streaks[0])
    launch {
        delay(160)
        titleReveal.animateTo(
            SPLASH_TITLE.length.toFloat(),
            tween(durationMillis = SPLASH_TITLE.length * 60, easing = LinearEasing)
        )
        launch { titleShine.animateTo(1f, tween(durationMillis = 650, easing = FastOutSlowInEasing)) }
        taglineAlpha.animateTo(1f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
    }
    delay(400)
    shout(beat = 1, kick = kick, glow = glow, rays = rays, waves = waves, streak = streaks[1])
}

/** Satu teriakan toa: sentakan badan, garis suara, gelombang suara, kilatan cahaya (streak), dan denyut cahaya. */
private fun CoroutineScope.shout(
    beat: Int,
    kick: Animatable<Float, *>,
    glow: Animatable<Float, *>,
    rays: List<Animatable<Float, *>>,
    waves: List<Animatable<Float, *>>,
    streak: Animatable<Float, *>
) {
    launch {
        streak.snapTo(0f)
        streak.animateTo(1f, tween(durationMillis = 520, easing = LinearOutSlowInEasing))
    }
    launch {
        kick.animateTo(1f, tween(durationMillis = 80, easing = FastOutSlowInEasing))
        kick.animateTo(0f, spring(dampingRatio = 0.32f, stiffness = 520f))
    }
    launch {
        glow.animateTo(1f, tween(durationMillis = 120))
        glow.animateTo(0.35f, tween(durationMillis = 700, easing = LinearOutSlowInEasing))
    }
    // Garis suara: tengah lebih dulu, lalu atas dan bawah, memantul keluar dari mulut toa.
    listOf(1, 0, 2).forEachIndexed { order, rayIndex ->
        launch {
            delay(order * 45L)
            rays[rayIndex].snapTo(0f)
            rays[rayIndex].animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 480f))
        }
    }
    val firstWave = (beat * 3) % waves.size
    repeat(3) { offset ->
        launch {
            delay(offset * 110L)
            val wave = waves[(firstWave + offset) % waves.size]
            wave.snapTo(0f)
            wave.animateTo(1f, tween(durationMillis = 950, easing = LinearOutSlowInEasing))
        }
    }
}

/**
 * Toa berlapis: gelombang suara (di belakang), badan toa, dan tiga garis suara yang dianimasikan terpisah.
 * Semua lapisan memakai kanvas 512×512 yang sama sehingga posisinya selalu pas dengan logo asli.
 */
@Composable
private fun MegaphoneLogo(
    logoScale: Float,
    logoAlpha: Float,
    logoRotation: Float,
    kick: Float,
    rays: List<Float>,
    waves: List<Float>,
    streaks: List<Float>,
    recoilPx: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.graphicsLayer {
            transformOrigin = HandleOrigin
            val scale = logoScale * (1f + 0.07f * kick)
            scaleX = scale
            scaleY = scale
            rotationZ = logoRotation - 5f * kick
            translationX = -recoilPx * kick
            alpha = logoAlpha.coerceIn(0f, 1f)
        }
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val mouth = Offset(size.width * MouthOrigin.pivotFractionX, size.height * MouthOrigin.pivotFractionY)
            waves.forEach { progress ->
                if (progress <= 0f || progress >= 1f) return@forEach
                val radius = size.minDimension * (0.12f + 0.62f * progress)
                drawArc(
                    color = DeventraColors.GoldMuted.copy(alpha = 0.85f * (1f - progress)),
                    startAngle = -42f,
                    sweepAngle = 84f,
                    useCenter = false,
                    topLeft = Offset(mouth.x - radius, mouth.y - radius),
                    size = Size(radius * 2f, radius * 2f),
                    style = Stroke(
                        width = (5f - 3.5f * progress).dp.toPx(),
                        cap = StrokeCap.Round
                    )
                )
            }
            // Streak: kilatan garis cahaya yang melesat keluar dari mulut toa lalu menghilang.
            streaks.forEachIndexed { beat, progress ->
                if (progress <= 0f || progress >= 1f) return@forEachIndexed
                StreakAngles.forEachIndexed { i, angleDeg ->
                    val angle = Math.toRadians((angleDeg + beat * 7f).toDouble())
                    val dir = Offset(cos(angle).toFloat(), sin(angle).toFloat())
                    val reach = size.minDimension * StreakReach[i % StreakReach.size]
                    val head = size.minDimension * 0.16f + reach * progress
                    val tail = head - size.minDimension * 0.22f * (1f - progress * 0.6f)
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.95f * (1f - progress)), DeventraColors.GoldMuted.copy(alpha = 1f - progress)),
                            start = mouth + dir * tail.coerceAtLeast(0f),
                            end = mouth + dir * head
                        ),
                        start = mouth + dir * tail.coerceAtLeast(0f),
                        end = mouth + dir * head,
                        strokeWidth = (3.2f - 2f * progress).dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        Image(
            painter = painterResource(id = R.drawable.splash_megaphone_body),
            contentDescription = "Logo Deventra",
            modifier = Modifier.matchParentSize()
        )

        RayLayers.forEachIndexed { index, layer ->
            val progress = rays[index]
            Image(
                painter = painterResource(id = layer),
                contentDescription = null,
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        transformOrigin = MouthOrigin
                        val scale = 0.45f + 0.55f * progress
                        scaleX = scale
                        scaleY = scale
                        alpha = progress.coerceIn(0f, 1f)
                    }
            )
        }
    }
}

/** Bar equalizer kecil sebagai indikator persiapan, seperti level suara toa yang sedang menyala. */
@Composable
private fun SoundLevelBars() {
    val transition = rememberInfiniteTransition(label = "splash_sound_level")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(animation = tween(durationMillis = 900, easing = LinearEasing)),
        label = "phase"
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(20.dp)
    ) {
        repeat(5) { index ->
            val level = 0.5f + 0.5f * sin(phase + index * 0.9f)
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height((6f + 14f * level).dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (index % 2 == 0) DeventraColors.GoldMuted else Color.White.copy(alpha = 0.85f))
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun SplashScreenPreview() {
    DeventraTheme {
        SplashScreen(onFinished = {})
    }
}
