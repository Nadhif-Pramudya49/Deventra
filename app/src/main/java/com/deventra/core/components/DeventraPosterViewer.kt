package com.deventra.core.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import kotlin.math.roundToInt

/**
 * Kartu poster adaptif tanpa memotong gambar (`ContentScale.Fit`) di atas latar poster
 * buram + lapisan Deep Navy agar poster landscape, kotak (1:1), maupun portrait tampil utuh dan rapi.
 */
@Composable
fun DeventraAdaptivePosterCard(
    posterUrl: String?,
    @DrawableRes localImageRes: Int,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var detectedRatio by remember(posterUrl, localImageRes) { mutableFloatStateOf(16f / 9f) }

    val containerModifier = if (detectedRatio >= 1.25f) {
        Modifier
            .fillMaxWidth()
            .aspectRatio(detectedRatio.coerceIn(1.1f, 2.0f))
            .heightIn(min = 190.dp, max = 360.dp)
    } else {
        Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .heightIn(min = 190.dp, max = 360.dp)
    }

    Box(
        modifier = modifier
            .then(containerModifier)
            .clip(DeventraShapes.Card)
            .background(DeventraColors.NavyDark)
            .border(
                width = DeventraThemeTokens.dimensions.borderWidth,
                color = DeventraColors.OutlineVariant,
                shape = DeventraShapes.Card
            )
            .clickable(
                role = Role.Button,
                onClickLabel = "Perbesar poster acara",
                onClick = onClick
            )
    ) {
        // Latar editorial buram dari gambar yang sama + scrim Deep Navy
        DeventraEventImage(
            posterUrl = posterUrl,
            localImageRes = localImageRes,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .blur(22.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DeventraColors.NavyDark.copy(alpha = 0.65f))
        )

        // Poster utama 100% utuh tanpa terpotong
        DeventraEventImage(
            posterUrl = posterUrl,
            localImageRes = localImageRes,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            backgroundColor = Color.Transparent,
            onIntrinsicAspectRatio = { ratio ->
                if (ratio > 0f && ratio.isFinite()) {
                    detectedRatio = ratio
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Badge "Perbesar" di pojok kanan bawah
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp)
                .clip(CircleShape)
                .background(DeventraColors.NavyDeep.copy(alpha = 0.86f))
                .border(1.dp, DeventraColors.GoldMuted.copy(alpha = 0.45f), CircleShape)
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ZoomIn,
                contentDescription = null,
                tint = DeventraColors.GoldCream,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "Perbesar",
                style = DeventraThemeTokens.typography.caption.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

/**
 * Dialog fullscreen untuk meninjau poster acara secara utuh dengan dukungan pinch-to-zoom,
 * geser (pan), double-tap zoom, serta tombol kontrol zoom yang aksesibel.
 */
@Composable
fun DeventraFullscreenPosterDialog(
    title: String,
    posterUrl: String?,
    @DrawableRes localImageRes: Int,
    onDismiss: () -> Unit,
    subtitle: String? = null
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    fun clampZoom(targetScale: Float, targetOffset: Offset, maxW: Float, maxH: Float): Pair<Float, Offset> {
        val nextScale = targetScale.coerceIn(1f, 4f)
        if (nextScale <= 1.01f) return 1f to Offset.Zero
        val boundX = (maxW * (nextScale - 1f)) / 2f
        val boundY = (maxH * (nextScale - 1f)) / 2f
        return nextScale to Offset(
            x = targetOffset.x.coerceIn(-boundX, boundX),
            y = targetOffset.y.coerceIn(-boundY, boundY)
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF061224))
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = title,
                        style = DeventraThemeTokens.typography.h3.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle ?: "Cubit atau ketuk 2x untuk memperbesar",
                        style = DeventraThemeTokens.typography.caption,
                        color = DeventraColors.GoldCream.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup poster",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Zoomable image area
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (scale > 1.2f) {
                                    scale = 1f
                                    offset = Offset.Zero
                                } else {
                                    scale = 2.5f
                                    offset = Offset.Zero
                                }
                            }
                        )
                    }
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val nextScale = (scale * zoom).coerceIn(1f, 4f)
                            val (clampedScale, clampedOffset) = clampZoom(
                                targetScale = nextScale,
                                targetOffset = if (nextScale > 1f) offset + pan else Offset.Zero,
                                maxW = size.width.toFloat(),
                                maxH = size.height.toFloat()
                            )
                            scale = clampedScale
                            offset = clampedOffset
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                DeventraEventImage(
                    posterUrl = posterUrl,
                    localImageRes = localImageRes,
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    backgroundColor = Color.Transparent,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offset.x
                            translationY = offset.y
                        }
                )
            }

            // Bottom zoom controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = {
                            val next = (scale - 0.5f).coerceAtLeast(1f)
                            scale = next
                            if (next <= 1.01f) offset = Offset.Zero
                        },
                        enabled = scale > 1.01f,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Perkecil",
                            tint = if (scale > 1.01f) Color.White else Color.White.copy(alpha = 0.35f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = "${(scale * 100f).roundToInt()}%",
                        style = DeventraThemeTokens.typography.labelMd.copy(fontWeight = FontWeight.Bold),
                        color = DeventraColors.GoldCream,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    IconButton(
                        onClick = { scale = (scale + 0.5f).coerceAtMost(4f) },
                        enabled = scale < 3.99f,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Perbesar",
                            tint = if (scale < 3.99f) Color.White else Color.White.copy(alpha = 0.35f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (scale > 1.01f) DeventraColors.GoldMuted else Color.White.copy(alpha = 0.14f)
                            )
                            .clickable(enabled = scale > 1.01f) {
                                scale = 1f
                                offset = Offset.Zero
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Reset",
                            style = DeventraThemeTokens.typography.caption.copy(fontWeight = FontWeight.Bold),
                            color = if (scale > 1.01f) DeventraColors.NavyDeep else Color.White.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Kontainer gambar zoomable (pinch-to-zoom, pan, double-tap) yang dapat dipakai ulang
 * di dialog lightbox galeri foto gedung.
 */
@Composable
fun DeventraZoomableBox(
    resetKey: Any?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(resetKey) {
        scale = 1f
        offset = Offset.Zero
    }

    Box(
        modifier = modifier
            .clipToBounds()
            .pointerInput(resetKey) {
                detectTapGestures(
                    onDoubleTap = {
                        if (scale > 1.2f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            scale = 2.5f
                            offset = Offset.Zero
                        }
                    }
                )
            }
            .pointerInput(resetKey) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val nextScale = (scale * zoom).coerceIn(1f, 4f)
                    if (nextScale <= 1.01f) {
                        scale = 1f
                        offset = Offset.Zero
                    } else {
                        val boundX = (size.width * (nextScale - 1f)) / 2f
                        val boundY = (size.height * (nextScale - 1f)) / 2f
                        val nextOffset = offset + pan
                        scale = nextScale
                        offset = Offset(
                            x = nextOffset.x.coerceIn(-boundX, boundX),
                            y = nextOffset.y.coerceIn(-boundY, boundY)
                        )
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                },
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}
