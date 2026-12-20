package com.deventra.core.pdf

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import androidx.core.graphics.createBitmap
import com.deventra.core.components.DeventraQrMatrixGenerator
import com.deventra.data.model.CertificateItem
import com.deventra.data.repository.ParticipantEventRepository
import java.io.File
import java.io.FileOutputStream

data class SavedCertificatePdf(
    val uri: Uri,
    val fileName: String,
    val displayPath: String,
    val byteSize: Long,
    val pageCount: Int
)

/**
 * Mengelola pembuatan dokumen PDF sertifikat yang valid menggunakan [PdfDocument],
 * menyimpannya melalui mekanisme penyimpanan Android resmi ([MediaStore.Downloads] untuk API 29+
 * atau [FileProvider] untuk API 24-28), serta memverifikasi & merender kembali menggunakan [PdfRenderer].
 */
object CertificatePdfManager {

    private const val PAGE_WIDTH = 842
    private const val PAGE_HEIGHT = 595
    private const val COLOR_DEEP_NAVY = 0xFF17365D.toInt()
    private const val COLOR_MUTED_GOLD = 0xFFBA9A64.toInt()
    private const val COLOR_TEXT_DARK = 0xFF191C1E.toInt()
    private const val COLOR_TEXT_MUTED = 0xFF43474E.toInt()
    private const val COLOR_BG_SOFT = 0xFFF8F9FB.toInt()

    fun generateTemplatePreviewPdf(
        context: Context,
        sampleCertificate: CertificateItem
    ): Result<SavedCertificatePdf> = runCatching {
        val pdfDocument = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            drawCertificatePage(page.canvas, sampleCertificate)
            pdfDocument.finishPage(page)

            val previewDir = File(context.filesDir, "certificates").apply { mkdirs() }
            val previewFile = File(previewDir, "pratinjau_template_sertifikat.pdf")
            FileOutputStream(previewFile).use { out ->
                pdfDocument.writeTo(out)
                out.flush()
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                previewFile
            )
            verifySavedPdf(
                context = context,
                uri = uri,
                displayPath = "Pratinjau Template Sertifikat",
                fileName = previewFile.name
            )
        } finally {
            pdfDocument.close()
        }
    }

    fun generateAndSavePdf(
        context: Context,
        certificate: CertificateItem
    ): Result<SavedCertificatePdf> = runCatching {
        val pdfDocument = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            drawCertificatePage(page.canvas, certificate)
            pdfDocument.finishPage(page)

            val saved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveWithMediaStore(context, certificate.pdfFileName, pdfDocument)
            } else {
                saveWithAppDocuments(context, certificate.pdfFileName, pdfDocument)
            }

            verifySavedPdf(context, saved.first, saved.second, certificate.pdfFileName)
        } finally {
            pdfDocument.close()
        }
    }

    fun renderPdfPageBitmap(
        context: Context,
        uri: Uri,
        pageIndex: Int = 0
    ): Result<Bitmap> = runCatching {
        val pfd = context.contentResolver.openFileDescriptor(uri, "r")
            ?: throw IllegalStateException("File PDF tidak dapat dibuka dari penyimpanan.")
        pfd.use { descriptor ->
            PdfRenderer(descriptor).use { renderer ->
                require(renderer.pageCount > 0) { "Dokumen PDF tidak memiliki halaman." }
                val safeIndex = pageIndex.coerceIn(0, renderer.pageCount - 1)
                renderer.openPage(safeIndex).use { pdfPage ->
                    val targetWidth = (pdfPage.width * 2).coerceAtLeast(800)
                    val targetHeight = (pdfPage.height * 2).coerceAtLeast(560)
                    val bitmap = createBitmap(
                        targetWidth,
                        targetHeight,
                        Bitmap.Config.ARGB_8888
                    )
                    bitmap.eraseColor(Color.WHITE)
                    pdfPage.render(
                        bitmap,
                        null,
                        null,
                        PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
                    )
                    bitmap
                }
            }
        }
    }

    fun tryOpenExternalPdfViewer(context: Context, uri: Uri): Boolean {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val canResolve = intent.resolveActivity(context.packageManager) != null
        if (!canResolve) return false
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private fun drawCertificatePage(canvas: Canvas, certificate: CertificateItem) {
        canvas.drawColor(Color.WHITE)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BG_SOFT
            style = Paint.Style.FILL
        }
        canvas.drawRect(24f, 24f, PAGE_WIDTH - 24f, PAGE_HEIGHT - 24f, bgPaint)

        // Bingkai luar Deep Navy & bingkai dalam Muted Gold
        val navyBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_DEEP_NAVY
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        canvas.drawRect(28f, 28f, PAGE_WIDTH - 28f, PAGE_HEIGHT - 28f, navyBorder)

        val goldBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED_GOLD
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRect(38f, 38f, PAGE_WIDTH - 38f, PAGE_HEIGHT - 38f, goldBorder)

        val centerX = PAGE_WIDTH / 2f

        val uniPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_DEEP_NAVY
            textAlign = Paint.Align.CENTER
            textSize = 18f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        canvas.drawText("UNIVERSITAS ISLAM INDONESIA", centerX, 92f, uniPaint)

        val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED_GOLD
            textAlign = Paint.Align.CENTER
            textSize = 26f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("E-SERTIFIKAT KEIKUTSERTAAN", centerX, 132f, headingPaint)

        val numberPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT_MUTED
            textAlign = Paint.Align.CENTER
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText(certificate.certificateNumber, centerX, 158f, numberPaint)

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED_GOLD
            strokeWidth = 1.5f
        }
        canvas.drawLine(160f, 178f, PAGE_WIDTH - 160f, 178f, linePaint)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT_MUTED
            textAlign = Paint.Align.CENTER
            textSize = 14f
        }
        canvas.drawText("Diberikan kepada:", centerX, 214f, labelPaint)

        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_DEEP_NAVY
            textAlign = Paint.Align.CENTER
            textSize = 32f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(certificate.recipientName, centerX, 256f, namePaint)

        val nimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT_MUTED
            textAlign = Paint.Align.CENTER
            textSize = 15f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("NIM ${certificate.recipientNim}", centerX, 282f, nimPaint)

        canvas.drawText("Atas partisipasinya sebagai Peserta pada kegiatan:", centerX, 326f, labelPaint)

        val eventPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT_DARK
            textAlign = Paint.Align.CENTER
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val wrappedTitle = wrapLines(certificate.eventTitle, eventPaint, PAGE_WIDTH - 160f)
        var titleY = 362f
        wrappedTitle.forEach { line ->
            canvas.drawText(line, centerX, titleY, eventPaint)
            titleY += 28f
        }

        canvas.drawText(
            "${certificate.organizer}  •  ${certificate.facultySkpLabel}",
            centerX,
            titleY + 10f,
            labelPaint
        )

        // Kiri bawah: tanggal & penanda tangan resmi UII
        val footerLeftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_DEEP_NAVY
            textAlign = Paint.Align.LEFT
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("Yogyakarta, ${certificate.issueDate}", 76f, 478f, footerLeftPaint)
        canvas.drawLine(76f, 514f, 320f, 514f, linePaint)
        canvas.drawText("Deventra • Kemahasiswaan Universitas Islam Indonesia", 76f, 534f, Paint(labelPaint).apply {
            textAlign = Paint.Align.LEFT
            textSize = 12f
        })

        // Kanan bawah: QR Code verifikasi sertifikat (token opak tanpa PII)
        val certPayload = ParticipantEventRepository.generateOpaqueCertificatePayload(
            certificateId = certificate.id,
            certificateNumber = certificate.certificateNumber
        )
        val qrBitmap = DeventraQrMatrixGenerator.createQrBitmap(certPayload, sizePx = 112)
        val qrDest = Rect(PAGE_WIDTH - 170, 422, PAGE_WIDTH - 74, 518)
        canvas.drawBitmap(qrBitmap, null, qrDest, null)
        canvas.drawText(
            "Verifikasi Sertifikat",
            PAGE_WIDTH - 122f,
            534f,
            Paint(labelPaint).apply {
                textAlign = Paint.Align.CENTER
                textSize = 11f
            }
        )
    }

    private fun wrapLines(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.trim().split(Regex("\\s+"))
        if (words.isEmpty()) return emptyList()
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth) {
                current = StringBuilder(candidate)
            } else {
                if (current.isNotEmpty()) lines.add(current.toString())
                current = StringBuilder(word)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveWithMediaStore(
        context: Context,
        fileName: String,
        pdfDocument: PdfDocument
    ): Pair<Uri, String> {
        val resolver = context.contentResolver
        val relativeDir = "${Environment.DIRECTORY_DOWNLOADS}/Deventra"
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
            put(MediaStore.MediaColumns.RELATIVE_PATH, relativeDir)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: throw IllegalStateException("Gagal membuat entri file PDF di MediaStore Downloads.")

        try {
            resolver.openOutputStream(uri)?.use { out ->
                pdfDocument.writeTo(out)
                out.flush()
            } ?: throw IllegalStateException("Gagal menulis isi PDF ke penyimpanan.")

            val completeValues = ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }
            resolver.update(uri, completeValues, null, null)
            return uri to "Downloads/Deventra/$fileName"
        } catch (t: Throwable) {
            runCatching { resolver.delete(uri, null, null) }
            throw t
        }
    }

    private fun saveWithAppDocuments(
        context: Context,
        fileName: String,
        pdfDocument: PdfDocument
    ): Pair<Uri, String> {
        val target = resolveLegacyTarget(
            externalDocumentsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
            filesDir = context.filesDir
        )
        val targetDir = target.dir.apply { mkdirs() }
        val outFile = File(targetDir, fileName)
        FileOutputStream(outFile).use { out ->
            pdfDocument.writeTo(out)
            out.flush()
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )
        return uri to "${target.displayDir}/$fileName"
    }

    internal data class LegacyTarget(val dir: File, val displayDir: String)

    /**
     * Menentukan folder simpan PDF untuk API 24-28. Kedua lokasi harus berada di bawah root
     * yang dideklarasikan di res/xml/file_paths.xml agar [FileProvider.getUriForFile] tidak gagal.
     */
    internal fun resolveLegacyTarget(externalDocumentsDir: File?, filesDir: File): LegacyTarget =
        if (externalDocumentsDir != null) {
            LegacyTarget(File(externalDocumentsDir, "Deventra"), "Documents/Deventra")
        } else {
            LegacyTarget(File(filesDir, "certificates"), "Penyimpanan internal aplikasi/certificates")
        }

    private fun verifySavedPdf(
        context: Context,
        uri: Uri,
        displayPath: String,
        fileName: String
    ): SavedCertificatePdf {
        val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
            input.readBytes()
        } ?: throw IllegalStateException("File PDF tersimpan tidak dapat dibaca kembali.")

        require(bytes.size > 100) { "Ukuran file PDF tersimpan tidak valid (${bytes.size} byte)." }
        val header = bytes.copyOfRange(0, 5).toString(Charsets.US_ASCII)
        require(header == "%PDF-") { "Header PDF tidak valid: $header" }

        val pfd = context.contentResolver.openFileDescriptor(uri, "r")
            ?: throw IllegalStateException("File descriptor PDF tidak tersedia untuk validasi.")
        val pageCount = pfd.use { descriptor ->
            PdfRenderer(descriptor).use { renderer -> renderer.pageCount }
        }
        require(pageCount >= 1) { "PDF tidak memiliki halaman valid." }

        return SavedCertificatePdf(
            uri = uri,
            fileName = fileName,
            displayPath = displayPath,
            byteSize = bytes.size.toLong(),
            pageCount = pageCount
        )
    }
}
