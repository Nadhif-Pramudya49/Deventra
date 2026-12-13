package com.deventra.core.qr

import android.os.SystemClock
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import java.util.EnumMap

/**
 * Decoder frame kamera YUV berbasis ZXing [MultiFormatReader] untuk QR Code standar.
 */
object QrCameraFrameDecoder {

    private val decodeHints: Map<DecodeHintType, Any> = EnumMap<DecodeHintType, Any>(DecodeHintType::class.java).apply {
        put(DecodeHintType.POSSIBLE_FORMATS, listOf(BarcodeFormat.QR_CODE))
        put(DecodeHintType.CHARACTER_SET, "UTF-8")
        put(DecodeHintType.TRY_HARDER, true)
    }

    /**
     * Mendekode payload QR Code dari buffer luminansi (Y plane) dengan ukuran [width] x [height].
     */
    fun decodeYuvLuminance(
        yBytes: ByteArray,
        width: Int,
        height: Int
    ): String? {
        if (width <= 0 || height <= 0 || yBytes.size < width * height) return null
        val source = PlanarYUVLuminanceSource(
            yBytes,
            width,
            height,
            0,
            0,
            width,
            height,
            false
        )
        val bitmap = BinaryBitmap(HybridBinarizer(source))
        val reader = MultiFormatReader().apply { setHints(decodeHints) }
        return runCatching {
            reader.decodeWithState(bitmap).text
        }.getOrNull()
    }
}

/**
 * Analyzer CameraX untuk membaca QR Code secara real-time dengan debounce agar tidak memicu ganda beruntun.
 */
class CameraXQrAnalyzer(
    private val onQrDetected: (String) -> Unit
) : ImageAnalysis.Analyzer {

    private var lastDispatchedValue: String? = null
    private var lastDispatchedAtMs: Long = 0L

    override fun analyze(image: ImageProxy) {
        try {
            val plane = image.planes.firstOrNull() ?: return
            val buffer = plane.buffer
            val rowStride = plane.rowStride
            val width = image.width
            val height = image.height

            val yBytes = ByteArray(width * height)
            if (rowStride == width) {
                buffer.get(yBytes, 0, yBytes.size)
            } else {
                val rowBuffer = ByteArray(rowStride)
                for (row in 0 until height) {
                    val remaining = buffer.remaining()
                    if (remaining <= 0) break
                    val toRead = minOf(rowStride, remaining)
                    buffer.get(rowBuffer, 0, toRead)
                    System.arraycopy(rowBuffer, 0, yBytes, row * width, minOf(width, toRead))
                }
            }

            val decoded = QrCameraFrameDecoder.decodeYuvLuminance(yBytes, width, height)
            if (!decoded.isNullOrBlank()) {
                val now = SystemClock.elapsedRealtime()
                if (decoded != lastDispatchedValue || (now - lastDispatchedAtMs) > 1_800L) {
                    lastDispatchedValue = decoded
                    lastDispatchedAtMs = now
                    onQrDetected(decoded)
                }
            }
        } finally {
            image.close()
        }
    }
}
