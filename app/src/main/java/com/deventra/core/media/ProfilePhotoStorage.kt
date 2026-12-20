package com.deventra.core.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.core.graphics.scale
import java.io.File
import java.io.FileOutputStream

/**
 * Menyimpan foto profil yang dipilih dari galeri atau kamera ke penyimpanan internal aplikasi
 * sebagai JPEG persegi 512×512 px agar aman dimuat ulang oleh Coil di seluruh layar.
 */
object ProfilePhotoStorage {

    private const val AVATAR_DIR = "avatars"
    private const val TARGET_SIZE_PX = 512

    fun saveFromUri(context: Context, userId: String, uri: Uri): Result<String> = runCatching {
        val resolver = context.contentResolver
        val decoded: Bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(resolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val width = info.size.width
                val height = info.size.height
                val minDim = minOf(width, height)
                if (minDim > TARGET_SIZE_PX * 2) {
                    val scale = (TARGET_SIZE_PX * 2f) / minDim.toFloat()
                    decoder.setTargetSize(
                        (width * scale).toInt().coerceAtLeast(1),
                        (height * scale).toInt().coerceAtLeast(1)
                    )
                }
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            val openedForBounds = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
                true
            } ?: false
            check(openedForBounds) { "File gambar tidak dapat dibaca." }
            check(bounds.outWidth > 0 && bounds.outHeight > 0) { "Format gambar tidak didukung." }

            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, TARGET_SIZE_PX)
            }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: error("Format gambar tidak didukung.")
        }

        try {
            saveBitmap(context, userId, decoded).getOrThrow()
        } finally {
            decoded.recycle()
        }
    }

    fun saveBitmap(context: Context, userId: String, source: Bitmap): Result<String> = runCatching {
        val squareSide = minOf(source.width, source.height).coerceAtLeast(1)
        val offsetX = (source.width - squareSide) / 2
        val offsetY = (source.height - squareSide) / 2
        val cropped = Bitmap.createBitmap(source, offsetX, offsetY, squareSide, squareSide)
        val scaled = if (cropped.width != TARGET_SIZE_PX || cropped.height != TARGET_SIZE_PX) {
            cropped.scale(TARGET_SIZE_PX, TARGET_SIZE_PX)
        } else {
            cropped
        }

        val dir = File(context.filesDir, AVATAR_DIR).apply { mkdirs() }
        val safeId = sanitizeUserId(userId)
        val prefix = "avatar_${safeId}_"
        dir.listFiles { file -> file.isFile && file.name.startsWith(prefix) }?.forEach { oldFile ->
            runCatching { oldFile.delete() }
        }

        val outFile = File(dir, "${prefix}${System.currentTimeMillis()}.jpg")
        try {
            FileOutputStream(outFile).use { fos ->
                check(scaled.compress(Bitmap.CompressFormat.JPEG, 90, fos)) {
                    "Gagal mengompresi foto profil."
                }
            }
        } finally {
            if (scaled !== cropped) scaled.recycle()
            if (cropped !== source) cropped.recycle()
        }

        outFile.toURI().toString()
    }

    internal fun sanitizeUserId(userId: String): String =
        userId.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "user" }

    private fun calculateInSampleSize(width: Int, height: Int, targetPx: Int): Int {
        if (width <= 0 || height <= 0) return 1
        var inSampleSize = 1
        val minDim = minOf(width, height)
        while (minDim / (inSampleSize * 2) >= targetPx) {
            inSampleSize *= 2
        }
        return inSampleSize
    }
}
