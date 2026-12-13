package com.deventra.core.components

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.deventra.core.pdf.CertificatePdfManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Dialog penampil dokumen PDF sertifikat tersimpan berbasis [android.graphics.pdf.PdfRenderer].
 * Digunakan bersama oleh Sertifikat Saya (Peserta) dan Kelola Sertifikat (Panitia).
 */
@Composable
fun SavedCertificatePdfDialog(
    pdfUri: Uri,
    title: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val spacing = DeventraThemeTokens.spacing
    var renderedBitmap by remember(pdfUri) { mutableStateOf<Bitmap?>(null) }
    var loadError by remember(pdfUri) { mutableStateOf<String?>(null) }
    var externalHint by remember(pdfUri) { mutableStateOf<String?>(null) }

    LaunchedEffect(pdfUri) {
        val rendered = withContext(Dispatchers.IO) {
            CertificatePdfManager.renderPdfPageBitmap(context, pdfUri, pageIndex = 0)
        }
        rendered.onSuccess { bmp ->
            renderedBitmap = bmp
            loadError = null
        }.onFailure { err ->
            loadError = err.message ?: "Gagal membuka file PDF tersimpan."
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.margin)
                .clip(DeventraShapes.Large)
                .background(DeventraColors.SurfaceContainerLowest)
                .border(
                    width = DeventraThemeTokens.dimensions.borderWidth,
                    color = DeventraColors.OutlineVariant,
                    shape = DeventraShapes.Large
                )
                .padding(spacing.spaceMd),
            verticalArrangement = Arrangement.spacedBy(spacing.spaceMd)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Dokumen PDF Tersimpan",
                    style = DeventraThemeTokens.typography.h3,
                    color = DeventraColors.DeepNavy
                )
                Text(
                    text = title,
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.OnSurfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(842f / 595f)
                    .clip(DeventraShapes.Card)
                    .background(DeventraColors.SurfaceContainerLow)
                    .border(
                        width = DeventraThemeTokens.dimensions.borderWidth,
                        color = DeventraColors.OutlineVariant,
                        shape = DeventraShapes.Card
                    ),
                contentAlignment = Alignment.Center
            ) {
                val bmp = renderedBitmap
                val err = loadError
                when {
                    bmp != null -> {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Halaman PDF $title",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    err != null -> {
                        Text(
                            text = err,
                            style = DeventraThemeTokens.typography.bodyMd,
                            color = DeventraColors.Error,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(spacing.spaceMd)
                        )
                    }

                    else -> {
                        CircularProgressIndicator(color = DeventraColors.DeepNavy)
                    }
                }
            }

            if (!externalHint.isNullOrBlank()) {
                Text(
                    text = externalHint.orEmpty(),
                    style = DeventraThemeTokens.typography.caption,
                    color = DeventraColors.OnSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.spaceSm)
            ) {
                DeventraSecondaryButton(
                    text = "Aplikasi Lain",
                    leadingIcon = Icons.AutoMirrored.Outlined.OpenInNew,
                    onClick = {
                        val opened = CertificatePdfManager.tryOpenExternalPdfViewer(context, pdfUri)
                        if (!opened) {
                            externalHint = "Tidak ada aplikasi PDF eksternal di perangkat; dokumen tetap dapat dibaca di sini."
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                DeventraPrimaryButton(
                    text = "Tutup Dokumen",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
