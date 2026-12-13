package com.deventra.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deventra.R
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraThemeTokens

/**
 * Top bar putih khas layar Peserta (Beranda, Jelajahi, Tiket, Profil).
 */
@Composable
fun DeventraBrandTopBar(
    hasUnreadNotifications: Boolean,
    onNotificationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DeventraColors.SurfaceContainerLowest,
        shadowElevation = DeventraThemeTokens.elevation.topBar
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(DeventraThemeTokens.dimensions.brandTopBarHeight)
                .padding(horizontal = DeventraThemeTokens.spacing.margin)
        ) {
            DeventraBrandTitle(
                modifier = Modifier.align(Alignment.CenterStart),
                logoSize = 28.dp
            )

            IconButton(
                onClick = onNotificationClick,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 8.dp)
            ) {
                Box {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifikasi",
                        tint = DeventraColors.OnSurfaceVariant
                    )
                    if (hasUnreadNotifications) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-1).dp, y = 1.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(DeventraColors.Error)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Top app bar Deep Navy (#17365D) sesuai DESIGN.md untuk halaman Detail Acara, Panitia, dan Admin.
 */
@Composable
fun DeventraNavyTopBar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onShareClick: (() -> Unit)? = null,
    trailingIcon: ImageVector? = null,
    trailingContentDescription: String? = null,
    onTrailingClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DeventraColors.DeepNavy
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(DeventraThemeTokens.dimensions.navyTopBarHeight)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Kembali",
                        tint = DeventraColors.OnPrimary
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = title,
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.OnPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            when {
                trailingIcon != null && onTrailingClick != null -> {
                    IconButton(onClick = onTrailingClick) {
                        Icon(
                            imageVector = trailingIcon,
                            contentDescription = trailingContentDescription,
                            tint = DeventraColors.OnPrimary
                        )
                    }
                }

                onShareClick != null -> {
                    IconButton(onClick = onShareClick) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Bagikan",
                            tint = DeventraColors.OnPrimary
                        )
                    }
                }
            }
        }
    }
}

/**
 * Top bar Deep Navy berlogo untuk Dashboard Panitia sesuai docs/stitch-reference/dashboard_panitia.
 */
@Composable
fun DeventraOrganizerBrandTopBar(
    avatarUrl: String?,
    hasUnreadNotifications: Boolean,
    onNotificationClick: () -> Unit,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DeventraColors.DeepNavy,
        shadowElevation = DeventraThemeTokens.elevation.topBar
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(DeventraThemeTokens.dimensions.navyTopBarHeight)
                .padding(horizontal = DeventraThemeTokens.spacing.margin),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DeventraCrestLogo(size = 28.dp)
                Text(
                    text = "Deventra",
                    style = DeventraThemeTokens.typography.h2.copy(fontWeight = FontWeight.Bold),
                    color = DeventraColors.OnPrimary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(onClick = onNotificationClick) {
                    Box {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notifikasi",
                            tint = DeventraColors.OnPrimary
                        )
                        if (hasUnreadNotifications) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-1).dp, y = 1.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(DeventraColors.MutedGoldAccent)
                            )
                        }
                    }
                }

                DeventraEventImage(
                    posterUrl = avatarUrl,
                    localImageRes = R.drawable.avatar_ahmad_fauzan,
                    contentDescription = "Profil Panitia",
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, DeventraColors.MutedGoldAccent, CircleShape)
                        .clickable(onClick = onAvatarClick)
                )
            }
        }
    }
}
