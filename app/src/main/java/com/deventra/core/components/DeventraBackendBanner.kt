package com.deventra.core.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.data.remote.BackendMode
import com.deventra.data.remote.DeventraBackend
import com.deventra.data.remote.SyncStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/**
 * Status penyimpanan saat online (Menyimpan… / Tersimpan / Offline — akan dikirim ulang), melayang
 * sebentar di bawah status bar. Tidak tampil di mode lokal.
 */
@Composable
fun DeventraSyncStatusOverlay(modifier: Modifier = Modifier) {
    val mode by DeventraBackend.mode.collectAsState()
    if (mode != BackendMode.ONLINE) return
    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 6.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        DeventraSyncStatusPill()
    }
}

/**
 * Pemberitahuan mode lokal di layar Login (bagian dari tata letak, tidak menutupi konten):
 * - server tak terjangkau: "Mode lokal — data tidak tersimpan online" + "Coba lagi";
 * - Supabase belum dikonfigurasi (anggota tim tanpa kunci): pemberitahuan tanpa tombol.
 */
@Composable
fun DeventraBackendBanner(onWentOnline: () -> Unit, modifier: Modifier = Modifier) {
    val mode by DeventraBackend.mode.collectAsState()
    if (mode == BackendMode.ONLINE) return
    Box(modifier = modifier.fillMaxWidth().padding(bottom = 12.dp), contentAlignment = Alignment.Center) {
        if (DeventraBackend.config.isConfigured) {
            LocalModePill(onWentOnline)
        } else {
            BannerPill(
                icon = { Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = DeventraColors.GoldMuted, modifier = Modifier.size(16.dp)) },
                text = "Supabase belum dikonfigurasi — mode lokal"
            )
        }
    }
}

@Composable
private fun LocalModePill(onWentOnline: () -> Unit) {
    val scope = rememberCoroutineScope()
    var retrying by remember { mutableStateOf(false) }
    BannerPill(
        icon = { Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = DeventraColors.GoldMuted, modifier = Modifier.size(16.dp)) },
        text = "Mode lokal — data tidak tersimpan online",
        action = {
            if (retrying) {
                CircularProgressIndicator(
                    color = DeventraColors.GoldMuted,
                    strokeWidth = 2.dp,
                    modifier = Modifier.padding(horizontal = 12.dp).size(16.dp)
                )
            } else {
                TextButton(
                    onClick = {
                        retrying = true
                        scope.launch {
                            val mode = DeventraBackend.initialize()
                            retrying = false
                            if (mode == BackendMode.ONLINE) onWentOnline()
                        }
                    }
                ) {
                    Text("Coba lagi", color = DeventraColors.GoldMuted, style = DeventraThemeTokens.typography.labelMd)
                }
            }
        }
    )
}

@Composable
fun DeventraSyncStatusPill(modifier: Modifier = Modifier) {
    val engine = DeventraBackend.engine
    val statusFlow = remember(engine) { engine?.status ?: MutableStateFlow(SyncStatus.IDLE) }
    val status by statusFlow.collectAsState()
    AnimatedVisibility(
        visible = status != SyncStatus.IDLE,
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut() + slideOutVertically { -it },
        modifier = modifier
    ) {
        when (status) {
            SyncStatus.SAVING -> BannerPill(
                icon = { Icon(Icons.Rounded.CloudSync, contentDescription = null, tint = DeventraColors.GoldMuted, modifier = Modifier.size(16.dp)) },
                text = "Menyimpan…"
            )
            SyncStatus.FAILED -> BannerPill(
                icon = { Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = DeventraColors.GoldMuted, modifier = Modifier.size(16.dp)) },
                text = "Gagal disimpan — server menolak perubahan"
            )
            SyncStatus.OFFLINE -> BannerPill(
                icon = { Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = DeventraColors.GoldMuted, modifier = Modifier.size(16.dp)) },
                text = "Offline — akan dikirim ulang"
            )
            else -> BannerPill(
                icon = { Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = DeventraColors.GoldMuted, modifier = Modifier.size(16.dp)) },
                text = "Tersimpan"
            )
        }
    }
}

@Composable
private fun BannerPill(
    icon: @Composable () -> Unit,
    text: String,
    action: (@Composable () -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = DeventraColors.NavyDark.copy(alpha = 0.92f),
        shadowElevation = 4.dp,
        modifier = Modifier
            .widthIn(max = 360.dp)
            .padding(horizontal = 16.dp)
            .semantics { liveRegion = LiveRegionMode.Polite }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(start = 14.dp, end = if (action == null) 14.dp else 2.dp, top = 6.dp, bottom = 6.dp)
        ) {
            icon()
            Text(text = text, color = Color.White, style = DeventraThemeTokens.typography.caption)
            action?.invoke()
        }
    }
}
