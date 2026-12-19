package com.deventra.core.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.deventra.R
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraThemeTokens

/**
 * Mengatur warna ikon status bar (dan opsional navigation bar) sistem (ikon putih di atas latar Deep Navy
 * atau ikon gelap di atas latar terang) secara aman untuk edge-to-edge maupun Compose Preview.
 * Permintaan layar yang paling akhir masuk yang berlaku (lihat [SystemBarIconStack]).
 */
@Composable
fun DeventraStatusBarIconEffect(
    lightIcons: Boolean,
    lightNavigationIcons: Boolean? = null
) {
    SystemBarIconEffect(lightStatusIcons = lightIcons, lightNavigationIcons = lightNavigationIcons)
}

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Top bar Deep Navy resmi yang dapat digunakan ulang lintas peran (Peserta, Panitia, Admin),
 * menampilkan monogram Deventra putih-emas, judul "Deventra", subjudul "Universitas Islam Indonesia",
 * ikon notifikasi Rounded 24dp dengan indikator Muted Gold, serta avatar opsional di sebelah kanan.
 */
@Composable
fun DeventraRoleBrandTopBar(
    hasUnreadNotifications: Boolean,
    onNotificationClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String = "Universitas Islam Indonesia",
    avatarUrl: String? = null,
    avatarContentDescription: String? = null,
    onAvatarClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DeventraColors.NavyDeep,
        shadowElevation = DeventraThemeTokens.elevation.topBar
    ) {
        Box {
            // Papan gapura "UNIVERSITAS ISLAM INDONESIA" diposisikan di tengah baris konten (64dp).
            val gateTargetPx = with(LocalDensity.current) { 32.dp.roundToPx() }
            DeventraCampusBackdrop(
                modifier = Modifier.matchParentSize(),
                scrimTop = 0.40f,
                scrimBottom = 0.50f,
                textSideScrim = 0.62f,
                alignment = remember(gateTargetPx) { UiiGateSignAlignment(gateTargetPx) }
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(64.dp)
                    .padding(horizontal = DeventraThemeTokens.spacing.margin),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DeventraBrandHeaderLogo(
                    subtitle = subtitle,
                    logoSize = 30.dp,
                    onDarkSurface = true,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onNotificationClick,
                        modifier = if (onAvatarClick == null) Modifier.offset(x = 8.dp) else Modifier
                    ) {
                        Box {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = if (hasUnreadNotifications) {
                                    "Notifikasi, ada pesan belum dibaca"
                                } else {
                                    "Notifikasi"
                                },
                                tint = DeventraColors.GoldMuted,
                                modifier = Modifier.size(24.dp)
                            )
                            if (hasUnreadNotifications) {
                                // Titik merah dengan tepi navy agar tetap terlihat di atas lonceng emas.
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 1.dp, y = (-1).dp)
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(DeventraColors.NavyDeep)
                                        .padding(1.5.dp)
                                        .clip(CircleShape)
                                        .background(UnreadBadgeRed)
                                )
                            }
                        }
                    }

                    if (onAvatarClick != null) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onAvatarClick),
                            contentAlignment = Alignment.Center
                        ) {
                            DeventraEventImage(
                                posterUrl = avatarUrl,
                                localImageRes = R.drawable.avatar_ahmad_fauzan,
                                contentDescription = avatarContentDescription ?: "Profil Pengguna",
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, DeventraColors.GoldMuted, CircleShape)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Top bar Deep Navy resmi untuk halaman utama Peserta dengan logo monogram dan subjudul UII.
 */
@Composable
fun DeventraDarkBrandTopBar(
    hasUnreadNotifications: Boolean,
    onNotificationClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String = "Universitas Islam Indonesia"
) {
    DeventraRoleBrandTopBar(
        hasUnreadNotifications = hasUnreadNotifications,
        onNotificationClick = onNotificationClick,
        modifier = modifier,
        subtitle = subtitle
    )
}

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
                        contentDescription = if (hasUnreadNotifications) {
                            "Notifikasi, ada pesan belum dibaca"
                        } else {
                            "Notifikasi"
                        },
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
    onTrailingClick: (() -> Unit)? = null,
    showTrailingBadge: Boolean = false
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DeventraColors.NavyDeep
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
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = DeventraColors.OnPrimary,
                        modifier = Modifier.size(24.dp)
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
                        Box {
                            Icon(
                                imageVector = trailingIcon,
                                contentDescription = if (showTrailingBadge && trailingContentDescription == "Notifikasi") {
                                    "Notifikasi, ada pesan belum dibaca"
                                } else {
                                    trailingContentDescription
                                },
                                tint = DeventraColors.OnPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                            if (showTrailingBadge) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = (-1).dp, y = 1.dp)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(DeventraColors.GoldMuted)
                                )
                            }
                        }
                    }
                }

                onShareClick != null -> {
                    IconButton(onClick = onShareClick) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Bagikan",
                            tint = DeventraColors.OnPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Top bar Deep Navy berlogo untuk Dashboard dan Profil Panitia.
 */
@Composable
fun DeventraOrganizerBrandTopBar(
    avatarUrl: String?,
    hasUnreadNotifications: Boolean,
    onNotificationClick: () -> Unit,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    DeventraRoleBrandTopBar(
        hasUnreadNotifications = hasUnreadNotifications,
        onNotificationClick = onNotificationClick,
        modifier = modifier,
        subtitle = "Universitas Islam Indonesia",
        avatarUrl = avatarUrl,
        avatarContentDescription = "Profil Panitia",
        onAvatarClick = onAvatarClick
    )
}

/** Warna titik notifikasi belum dibaca di atas lonceng emas. */
internal val UnreadBadgeRed = Color(0xFFEF4444)
