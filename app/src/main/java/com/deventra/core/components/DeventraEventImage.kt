package com.deventra.core.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.deventra.core.designsystem.DeventraColors

/**
 * Komponen pemuat gambar acara hibrida:
 * - Memuat gambar dari URL menggunakan Coil dengan cache memori & disk lokal.
 * - Menggunakan gambar drawable lokal hasil ekspor Stitch sebagai placeholder, fallback luring, dan Compose Preview.
 * - Mendukung [onIntrinsicAspectRatio] opsional agar kartu poster dapat menyesuaikan rasio asli tanpa memotong gambar.
 */
@Composable
fun DeventraEventImage(
    posterUrl: String?,
    @DrawableRes localImageRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    onIntrinsicAspectRatio: ((Float) -> Unit)? = null,
    backgroundColor: Color = DeventraColors.SurfaceContainer
) {
    if (LocalInspectionMode.current || posterUrl.isNullOrBlank()) {
        val painter = painterResource(id = localImageRes)
        if (onIntrinsicAspectRatio != null) {
            LaunchedEffect(localImageRes, painter.intrinsicSize) {
                val size = painter.intrinsicSize
                if (size.width > 0f && size.height > 0f && size.width.isFinite() && size.height.isFinite()) {
                    onIntrinsicAspectRatio(size.width / size.height)
                }
            }
        }
        Image(
            painter = painter,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier.background(backgroundColor)
        )
    } else {
        val context = LocalContext.current
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(posterUrl)
                .diskCachePolicy(CachePolicy.ENABLED)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .crossfade(true)
                .build(),
            contentDescription = contentDescription,
            placeholder = painterResource(id = localImageRes),
            error = painterResource(id = localImageRes),
            fallback = painterResource(id = localImageRes),
            contentScale = contentScale,
            onSuccess = if (onIntrinsicAspectRatio != null) {
                { state ->
                    val size = state.painter.intrinsicSize
                    if (size.width > 0f && size.height > 0f && size.width.isFinite() && size.height.isFinite()) {
                        onIntrinsicAspectRatio(size.width / size.height)
                    }
                }
            } else {
                null
            },
            modifier = modifier.background(backgroundColor)
        )
    }
}
