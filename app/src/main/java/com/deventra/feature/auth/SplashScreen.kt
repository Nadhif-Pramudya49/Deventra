package com.deventra.feature.auth

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay

/**
 * Layar Splash Screen Institutional Premium Navy & Gold dengan logo resmi Deventra.
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    autoNavigateDelayMillis: Long = 1400L,
    prepare: suspend () -> Unit = {}
) {
    DeventraStatusBarIconEffect(
        lightIcons = true,
        lightNavigationIcons = true
    )

    LaunchedEffect(Unit) {
        // Persiapan (cek server, pulihkan sesi) berjalan bersamaan dengan animasi splash.
        coroutineScope {
            val preparing = async { prepare() }
            delay(autoNavigateDelayMillis)
            preparing.await()
        }
        onFinished()
    }

    val spacing = DeventraThemeTokens.spacing
    val transition = rememberInfiniteTransition(label = "splash_dots")
    val dot1Alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot1"
    )
    val dot2Alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot2"
    )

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
            painter = painterResource(id = R.drawable.bg_campus_uii_header),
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
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = spacing.margin),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = "Logo Deventra",
                    modifier = Modifier.size(144.dp)
                )

                Spacer(modifier = Modifier.height(spacing.spaceMd))

                Text(
                    text = "DEVENTRA",
                    style = DeventraThemeTokens.typography.display.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.9.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(spacing.spaceSm))

                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(DeventraColors.GoldMuted)
                )

                Spacer(modifier = Modifier.height(spacing.spaceSm))

                Text(
                    text = "Discover. Participate. Organize.",
                    style = DeventraThemeTokens.typography.bodyMd.copy(
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.3.sp
                    ),
                    color = DeventraColors.GoldCream,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                modifier = Modifier.padding(bottom = spacing.spaceXl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SplashDot(color = DeventraColors.GoldMuted, alpha = dot1Alpha)
                    SplashDot(color = Color.White, alpha = dot2Alpha)
                    SplashDot(color = DeventraColors.GoldMuted, alpha = dot1Alpha)
                }

                Text(
                    text = "Universitas Islam Indonesia",
                    style = DeventraThemeTokens.typography.caption,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun SplashDot(color: Color, alpha: Float) {
    Box(
        modifier = Modifier
            .size(6.dp)
            .alpha(alpha)
            .clip(CircleShape)
            .background(color)
    )
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun SplashScreenPreview() {
    DeventraTheme {
        SplashScreen(onFinished = {})
    }
}
