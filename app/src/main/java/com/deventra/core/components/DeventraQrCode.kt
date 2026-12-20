package com.deventra.core.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.deventra.core.designsystem.DeventraColors
import com.deventra.core.designsystem.DeventraShapes
import com.deventra.core.designsystem.DeventraThemeTokens
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.EncodeHintType
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlin.math.ceil

/**
 * Generator matriks QR Code standar ISO/IEC 18004 menggunakan ZXing ([QRCodeWriter]).
 * Menghasilkan QR Code valid dengan Reed-Solomon error correction yang dapat dipindai kamera sungguhan.
 */
object DeventraQrMatrixGenerator {

    private const val QUIET_ZONE_MODULES = 4
    private const val ARGB_BLACK = 0xFF000000.toInt()
    private const val ARGB_WHITE = 0xFFFFFFFF.toInt()

    fun generate(payload: String): Array<BooleanArray> {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.MARGIN to QUIET_ZONE_MODULES
        )
        val bitMatrix = QRCodeWriter().encode(
            payload,
            BarcodeFormat.QR_CODE,
            0,
            0,
            hints
        )
        return Array(bitMatrix.height) { row ->
            BooleanArray(bitMatrix.width) { col ->
                bitMatrix.get(col, row)
            }
        }
    }

    /**
     * Mendekode kembali matriks QR menggunakan ZXing [QRCodeReader] untuk verifikasi integritas.
     */
    fun decodeFromMatrix(matrix: Array<BooleanArray>, scale: Int = 8): String? {
        if (matrix.isEmpty()) return null
        val rows = matrix.size
        val cols = matrix[0].size
        val width = cols * scale
        val height = rows * scale
        val pixels = IntArray(width * height)
        for (r in 0 until height) {
            val srcRow = r / scale
            for (c in 0 until width) {
                val srcCol = c / scale
                pixels[r * width + c] = if (matrix[srcRow][srcCol]) {
                    ARGB_BLACK
                } else {
                    ARGB_WHITE
                }
            }
        }
        val source = RGBLuminanceSource(width, height, pixels)
        val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
        val hints = mapOf(DecodeHintType.CHARACTER_SET to "UTF-8")
        return runCatching {
            QRCodeReader().decode(binaryBitmap, hints).text
        }.getOrNull()
    }

    /**
     * Membuat [Bitmap] QR Code kontras tinggi untuk dicetak di dokumen PDF sertifikat.
     */
    fun createQrBitmap(payload: String, sizePx: Int = 240): Bitmap {
        val matrix = generate(payload)
        val rows = matrix.size
        val cols = matrix[0].size
        val cellPx = (sizePx / rows.coerceAtLeast(1)).coerceAtLeast(2)
        val bmpWidth = cols * cellPx
        val bmpHeight = rows * cellPx
        val pixels = IntArray(bmpWidth * bmpHeight)
        for (y in 0 until bmpHeight) {
            val srcRow = y / cellPx
            for (x in 0 until bmpWidth) {
                val srcCol = x / cellPx
                pixels[y * bmpWidth + x] = if (matrix[srcRow][srcCol]) {
                    ARGB_BLACK
                } else {
                    ARGB_WHITE
                }
            }
        }
        return Bitmap.createBitmap(pixels, bmpWidth, bmpHeight, Bitmap.Config.ARGB_8888)
    }
}

/**
 * Komponen visual QR Code standar ZXing berlatar putih kontras tinggi agar mudah dipindai kamera.
 */
@Composable
fun DeventraQrCodeView(
    payload: String,
    modifier: Modifier = Modifier,
    size: Dp = 204.dp,
    moduleColor: Color = Color.Black
) {
    val matrix = remember(payload) { DeventraQrMatrixGenerator.generate(payload) }

    Box(
        modifier = modifier
            .size(size)
            .background(Color.White, DeventraShapes.Card)
            .border(
                width = DeventraThemeTokens.dimensions.borderWidth,
                color = DeventraColors.OutlineVariant,
                shape = DeventraShapes.Card
            )
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val rows = matrix.size
            val cols = if (rows > 0) matrix[0].size else 0
            if (rows == 0 || cols == 0) return@Canvas

            val boardPx = this.size.minDimension
            val cellSize = boardPx / cols.toFloat()
            val overlapPx = ceil(cellSize)

            for (row in 0 until rows) {
                for (col in 0 until cols) {
                    if (matrix[row][col]) {
                        val left = col * cellSize
                        val top = row * cellSize
                        drawRect(
                            color = moduleColor,
                            topLeft = Offset(left, top),
                            size = Size(overlapPx, overlapPx)
                        )
                    }
                }
            }
        }
    }
}
