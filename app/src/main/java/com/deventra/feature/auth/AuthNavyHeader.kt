package com.deventra.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.deventra.core.components.DeventraBrandHeaderLogo
import com.deventra.core.components.DeventraCampusBackdrop
import com.deventra.core.components.DeventraHeaderSheetEdge
import com.deventra.core.components.DeventraHeaderSheetLip
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraThemeTokens

/**
 * Header Deep Navy bersama untuk seluruh layar autentikasi (Login, Register, Lupa Kata Sandi).
 */
@Composable
internal fun AuthNavyBrandHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    showBackButton: Boolean = false,
    onBackClick: (() -> Unit)? = null
) {
    val spacing = DeventraThemeTokens.spacing
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(DeventraColors.NavyDeep, DeventraColors.NavyDark)
                )
            )
    ) {
        DeventraCampusBackdrop(
            modifier = Modifier.matchParentSize(),
            scrimTop = 0.66f,
            scrimBottom = 0.9f,
            verticalBias = -0.2f
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(
                    start = spacing.margin,
                    end = spacing.margin,
                    top = spacing.spaceLg,
                    bottom = spacing.spaceLg + DeventraHeaderSheetLip
                ),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showBackButton && onBackClick != null) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }

                DeventraBrandHeaderLogo(
                    subtitle = "Universitas Islam Indonesia",
                    logoSize = if (showBackButton) 30.dp else 34.dp,
                    onDarkSurface = true
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = title,
                    style = DeventraThemeTokens.typography.h1.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = subtitle,
                    style = DeventraThemeTokens.typography.bodyMd,
                    color = Color.White.copy(alpha = 0.84f)
                )
            }
        }

        DeventraHeaderSheetEdge(modifier = Modifier.align(Alignment.BottomCenter))
    }
}

/** Tinggi bar logo yang diam di atas halaman Masuk (di bawah status bar). */
internal val AuthStickyBarHeight: Dp = 72.dp

/**
 * Latar foto header halaman Masuk. Diam di tempat (tidak ikut digulir); judul dan isi halaman
 * bergulir di atasnya. Bar logo memakai latar yang sama persis sehingga keduanya tampak menyatu.
 */
@Composable
internal fun AuthStickyHeaderBackdrop(height: Dp, modifier: Modifier = Modifier) {
    DeventraCampusBackdrop(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        scrimTop = 0.66f,
        scrimBottom = 0.9f,
        verticalBias = -0.2f
    )
}

/**
 * Logo dan nama Deventra yang tetap di atas saat halaman Masuk digulir. Latarnya potongan
 * dari [AuthStickyHeaderBackdrop] di posisi yang sama, jadi tidak ada sambungan yang terlihat.
 */
@Composable
internal fun AuthStickyBrandBar(headerHeight: Dp, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clipToBounds()
        ) {
            AuthStickyHeaderBackdrop(
                height = headerHeight,
                modifier = Modifier.wrapContentHeight(Alignment.Top, unbounded = true)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(AuthStickyBarHeight)
                .padding(horizontal = DeventraThemeTokens.spacing.margin),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DeventraBrandHeaderLogo(
                subtitle = "Universitas Islam Indonesia",
                logoSize = 34.dp,
                onDarkSurface = true
            )
        }
    }
}

/** Judul halaman Masuk yang bergulir ke balik [AuthStickyBrandBar], diakhiri lengkungan putih. */
@Composable
internal fun AuthStickyHeaderTitle(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val spacing = DeventraThemeTokens.spacing
    Box(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(
                    start = spacing.margin,
                    end = spacing.margin,
                    top = AuthStickyBarHeight + spacing.spaceSm,
                    bottom = spacing.spaceLg + DeventraHeaderSheetLip
                ),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = DeventraThemeTokens.typography.h1.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = subtitle,
                style = DeventraThemeTokens.typography.bodyMd,
                color = Color.White.copy(alpha = 0.84f)
            )
        }
        DeventraHeaderSheetEdge(modifier = Modifier.align(Alignment.BottomCenter))
    }
}
