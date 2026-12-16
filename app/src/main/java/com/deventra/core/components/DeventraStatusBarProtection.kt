package com.deventra.core.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import com.deventra.core.designsystem.DeventraColors

/**
 * Pelindung status bar (pola "system bar protection" edge-to-edge Android): strip setinggi
 * status bar yang tetap di atas layar agar konten yang digulir tidak bertabrakan dengan jam/ikon sistem.
 *
 * Dipakai pada layar yang header navy-nya ikut tergulir (tanpa top bar tetap). [visible] dibaca
 * lewat derivedStateOf sehingga posisi gulir tidak memicu recomposition tiap frame; tampilkan begitu
 * konten mulai digulir agar saat diam header asli tetap terlihat utuh.
 * Letakkan sebagai anak terakhir di dalam Box agar digambar di atas konten.
 */
@Composable
fun DeventraStatusBarProtection(
    visible: () -> Boolean,
    modifier: Modifier = Modifier,
    color: Color = DeventraColors.NavyDeep
) {
    val currentVisible by rememberUpdatedState(visible)
    val isVisible by remember { derivedStateOf { currentVisible() } }
    val protectionAlpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        label = "statusBarProtectionAlpha"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars)
            .graphicsLayer { alpha = protectionAlpha }
            .background(color)
    )
}
