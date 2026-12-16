package com.deventra.feature.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deventra.R
import com.deventra.core.components.DeventraBrandHeaderLogo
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
    val headerShape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(headerShape)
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
                .alpha(0.14f)
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            DeventraColors.NavyDeep.copy(alpha = 0.92f),
                            DeventraColors.NavyDark.copy(alpha = 0.72f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = spacing.margin, vertical = spacing.spaceLg),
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
                Box(
                    modifier = Modifier
                        .width(36.dp)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(DeventraColors.GoldMuted)
                )
                Spacer(modifier = Modifier.height(2.dp))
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
    }
}
