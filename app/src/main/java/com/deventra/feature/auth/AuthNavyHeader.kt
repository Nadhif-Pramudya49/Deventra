package com.deventra.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deventra.core.components.DeventraBrandHeaderLogo
import com.deventra.core.components.DeventraCampusBackdrop
import com.deventra.core.components.DeventraStatusBarProtection
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraThemeTokens

internal object AuthHeroTokens {
    val IconColor = Color(0xFF17365D)
    val InputContainerColor = Color(0xFFF3F5F8)
    val InputBorderColor = Color(0xFFD5DCE6)
    val OutlineButtonBorder = Color(0xFFC8D3E1)
    val CardBorderColor = Color(0xFFE2E8F0)
    val TextPrimary = Color(0xFF17212F)
    val TextSecondary = Color(0xFF475569)
}

/**
 * Tata letak hero + latar belakang gradasi Deep Navy ke slate-biru lembut + pita sudut diagonal
 * untuk seluruh layar autentikasi (Login, Register, Lupa Kata Sandi, Panduan Login).
 */
@Composable
internal fun AuthHeroBackdropLayout(
    titleLeading: String,
    titleHighlight: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    showBackButton: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    trailingHeroAction: (@Composable () -> Unit)? = null,
    scrollState: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit
) {
    val spacing = DeventraThemeTokens.spacing

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to DeventraColors.NavyDark,
                        0.28f to DeventraColors.NavyDeep,
                        0.44f to Color(0xFF3E5B85),
                        0.60f to Color(0xFFD3DFED),
                        0.82f to Color(0xFFE9EFF7),
                        1.0f to Color(0xFFF4F7FB)
                    )
                )
            )
    ) {
        // Foto gerbang Boulevard UII di bagian atas dengan transisi halus ke gradasi navy
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
        ) {
            DeventraCampusBackdrop(
                modifier = Modifier.fillMaxSize(),
                scrimTop = 0.48f,
                scrimBottom = 0.90f,
                verticalBias = -0.18f,
                textSideScrim = 0.56f
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                DeventraColors.NavyDeep.copy(alpha = 0.88f)
                            )
                        )
                    )
            )
        }

        // Aksen pita diagonal Deep Navy (kiri bawah) & Muted Gold (kanan bawah)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val navyCorner = Path().apply {
                moveTo(0f, h - 78.dp.toPx())
                lineTo(w * 0.34f, h)
                lineTo(0f, h)
                close()
            }
            drawPath(navyCorner, color = DeventraColors.NavyDeep)

            val goldCorner = Path().apply {
                moveTo(w, h - 90.dp.toPx())
                lineTo(w, h - 54.dp.toPx())
                lineTo(w * 0.66f, h)
                lineTo(w * 0.56f, h)
                close()
            }
            drawPath(goldCorner, color = DeventraColors.GoldMuted.copy(alpha = 0.9f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(bottom = 28.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Brand header row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.margin),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showBackButton && onBackClick != null) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = AuthOutlineIcons.ArrowLeft,
                            contentDescription = "Kembali",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }

                DeventraBrandHeaderLogo(
                    subtitle = "Universitas Islam Indonesia",
                    logoSize = 36.dp,
                    onDarkSurface = true
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Title + subtitle + optional trailing hero icon button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.margin),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                                append(titleLeading)
                            }
                            withStyle(SpanStyle(color = DeventraColors.GoldMuted, fontWeight = FontWeight.Bold)) {
                                append(titleHighlight)
                            }
                        },
                        style = DeventraThemeTokens.typography.display.copy(
                            fontSize = 27.sp,
                            lineHeight = 33.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = subtitle,
                        style = DeventraThemeTokens.typography.bodyMd.copy(lineHeight = 20.sp),
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(DeventraColors.GoldMuted)
                        )
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.30f))
                        )
                    }
                }

                if (trailingHeroAction != null) {
                    trailingHeroAction()
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.margin),
                content = content
            )
        }

        DeventraStatusBarProtection(visible = { scrollState.value > 0 })
    }
}

/**
 * Kartu putih mengambang dengan sudut 26dp dan bayangan halus di atas latar hero autentikasi.
 */
@Composable
internal fun AuthFloatingCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = Color.White,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, AuthHeroTokens.CardBorderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Tombol aksi utama berbentuk pill penuh Deep Navy dengan ikon panah outline opsional.
 */
@Composable
internal fun AuthPillPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    trailingIcon: ImageVector? = AuthOutlineIcons.ArrowRight
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = DeventraColors.NavyDeep,
            contentColor = Color.White,
            disabledContainerColor = DeventraColors.SurfaceContainerHigh,
            disabledContentColor = DeventraColors.OnSurfaceVariant
        ),
        contentPadding = PaddingValues(horizontal = 20.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = DeventraColors.OnSurfaceVariant,
                strokeWidth = 2.dp,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = DeventraThemeTokens.typography.labelLg.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        )
        if (!isLoading && trailingIcon != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
