package com.deventra.feature.auth

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deventra.core.components.DeventraCrestLogo
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraTheme
import com.deventra.core.designsystem.DeventraThemeTokens
import kotlinx.coroutines.delay

/**
 * Layar Splash Screen sesuai docs/stitch-reference/splash_screen/.
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    autoNavigateDelayMillis: Long = 1400L
) {
    LaunchedEffect(Unit) {
        delay(autoNavigateDelayMillis)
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeventraColors.Background)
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
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(DeventraShapes.Card)
                    .background(DeventraColors.SurfaceContainerLowest)
                    .border(
                        width = DeventraThemeTokens.dimensions.borderWidth,
                        color = DeventraColors.OutlineVariant,
                        shape = DeventraShapes.Card
                    ),
                contentAlignment = Alignment.Center
            ) {
                DeventraCrestLogo(size = 56.dp)
            }

            Spacer(modifier = Modifier.height(spacing.spaceLg))

            Text(
                text = "DEVENTRA",
                style = DeventraThemeTokens.typography.display.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.9.sp
                ),
                color = DeventraColors.DeepNavy,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(spacing.spaceSm))

            Text(
                text = "Discover. Participate. Organize.",
                style = DeventraThemeTokens.typography.bodyMd.copy(
                    letterSpacing = 0.3.sp
                ),
                color = DeventraColors.OnSurfaceVariant,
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
                SplashDot(color = DeventraColors.DeepNavy, alpha = dot1Alpha)
                SplashDot(color = DeventraColors.MutedGold, alpha = dot2Alpha)
                SplashDot(color = DeventraColors.DeepNavy, alpha = dot1Alpha)
            }

            Text(
                text = "Universitas Islam Indonesia",
                style = DeventraThemeTokens.typography.caption,
                color = DeventraColors.OnSurfaceVariant
            )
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
