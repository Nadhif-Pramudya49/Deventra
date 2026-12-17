package com.deventra.core.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deventra.R
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraThemeTokens

/**
 * Logo resmi Deventra (ikon megafon/terompet emas-putih dengan lambang UII)
 * dari aset resmi `LogoDeventra`. Parameter [onDarkSurface] dipertahankan untuk kompatibilitas pemanggil.
 */
@Composable
fun DeventraCrestLogo(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    @Suppress("UNUSED_PARAMETER") onDarkSurface: Boolean = false
) {
    Image(
        painter = painterResource(id = R.drawable.ic_deventra_logo_trumpet),
        contentDescription = "Logo Deventra",
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

@Composable
fun DeventraBrandTitle(
    modifier: Modifier = Modifier,
    logoSize: Dp = 28.dp
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        DeventraCrestLogo(size = logoSize)
        Spacer(modifier = Modifier.width(DeventraThemeTokens.spacing.spaceSm))
        Text(
            text = "Deventra",
            style = DeventraThemeTokens.typography.h2.copy(fontWeight = FontWeight.Bold),
            color = DeventraColors.Primary
        )
    }
}

/**
 * Brand header dengan logo terompet resmi, judul Deventra, dan subjudul institusi UII.
 */
@Composable
fun DeventraBrandHeaderLogo(
    modifier: Modifier = Modifier,
    subtitle: String = "Universitas Islam Indonesia",
    logoSize: Dp = 32.dp,
    onDarkSurface: Boolean = false
) {
    val titleColor = if (onDarkSurface) Color.White else DeventraColors.DeepNavy
    val subtitleColor = if (onDarkSurface) {
        Color.White.copy(alpha = 0.82f)
    } else {
        DeventraColors.OnSurfaceVariant
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        DeventraCrestLogo(size = logoSize, onDarkSurface = onDarkSurface)
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f, fill = false)) {
            Text(
                text = "Deventra",
                style = DeventraThemeTokens.typography.h2.copy(
                    fontSize = 19.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = DeventraThemeTokens.typography.caption.copy(
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = subtitleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
