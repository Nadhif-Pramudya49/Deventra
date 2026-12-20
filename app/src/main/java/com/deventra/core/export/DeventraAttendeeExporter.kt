package com.deventra.core.export

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import com.deventra.core.qr.EventRegistrationQrCodec
import com.deventra.core.time.DeventraDates
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.EventItem
import com.deventra.data.model.TicketStatus
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class SavedAttendeeExport(
    val uri: Uri,
    val fileName: String,
    val displayPath: String,
    val byteSize: Long,
    val rowCount: Int,
    val mimeType: String,
    val isPdf: Boolean
)

/**
 * Mengekspor daftar peserta acara Panitia ke dua format resmi ber-template Deventra UII:
 * - **Excel (`.xlsx`)**: OOXML Zip valid dengan kop Navy, ringkasan presensi, dan tabel terformat.
 * - **PDF (`.pdf`)**: Dokumen laporan A4 Portrait multi-halaman dengan kop institusional & KPI.
 */
object DeventraAttendeeExporter {

    const val MIME_XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    const val MIME_PDF = "application/pdf"

    private const val COLOR_DEEP_NAVY = 0xFF0B2752.toInt()
    private const val COLOR_MUTED_GOLD = 0xFFE3BE76.toInt()
    private const val COLOR_GOLD_CREAM = 0xFFF6E3B4.toInt()
    private const val COLOR_TEXT_DARK = 0xFF17212F.toInt()
    private const val COLOR_TEXT_MUTED = 0xFF5A6577.toInt()
    private const val COLOR_BORDER = 0xFFD8DEE6.toInt()
    private const val COLOR_ZEBRA = 0xFFF4F6FA.toInt()
    private const val COLOR_SUCCESS = 0xFF1E6F4A.toInt()
    private const val COLOR_WARNING = 0xFF9A6700.toInt()

    fun sanitizeFileName(rawTitle: String, extension: String): String {
        val slug = rawTitle
            .replace(Regex("[^A-Za-z0-9]+"), "_")
            .trim('_')
            .take(32)
            .ifBlank { "Acara_UII" }
        return "Peserta_${slug}.${extension}"
    }

    /** Membangun byte `.xlsx` valid (dapat diuji di JVM unit test tanpa Android Context). */
    fun buildAttendeesXlsxBytes(
        event: EventItem,
        attendees: List<DigitalTicket>,
        printedAt: String = DeventraDates.nowShortDateTime()
    ): ByteArray {
        val checkedIn = attendees.count { it.status == TicketStatus.SUDAH_CHECK_IN }
        val notCheckedIn = attendees.count { it.status == TicketStatus.AKTIF }
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            writeZipText(zip, "[Content_Types].xml", contentTypesXml())
            writeZipText(zip, "_rels/.rels", rootRelsXml())
            writeZipText(zip, "xl/workbook.xml", workbookXml())
            writeZipText(zip, "xl/_rels/workbook.xml.rels", workbookRelsXml())
            writeZipText(zip, "xl/styles.xml", stylesXml())
            writeZipText(
                zip,
                "xl/worksheets/sheet1.xml",
                sheetXml(
                    event = event,
                    attendees = attendees,
                    checkedIn = checkedIn,
                    notCheckedIn = notCheckedIn,
                    printedAt = printedAt
                )
            )
        }
        return out.toByteArray()
    }

    fun exportExcelXlsx(
        context: Context,
        event: EventItem,
        attendees: List<DigitalTicket>
    ): Result<SavedAttendeeExport> = runCatching {
        val fileName = sanitizeFileName(event.title, "xlsx")
        val bytes = buildAttendeesXlsxBytes(event, attendees)
        saveBytes(
            context = context,
            fileName = fileName,
            mimeType = MIME_XLSX,
            bytes = bytes,
            rowCount = attendees.size,
            isPdf = false
        )
    }

    fun exportPdfReport(
        context: Context,
        event: EventItem,
        attendees: List<DigitalTicket>
    ): Result<SavedAttendeeExport> = runCatching {
        val fileName = sanitizeFileName(event.title, "pdf")
        val bytes = buildAttendeesPdfBytes(event, attendees)
        saveBytes(
            context = context,
            fileName = fileName,
            mimeType = MIME_PDF,
            bytes = bytes,
            rowCount = attendees.size,
            isPdf = true
        )
    }

    fun tryOpenExportedFile(context: Context, uri: Uri, mimeType: String): Boolean {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private fun buildAttendeesPdfBytes(
        event: EventItem,
        attendees: List<DigitalTicket>
    ): ByteArray {
        val pageWidth = 595
        val pageHeight = 842
        val margin = 32f
        val contentWidth = pageWidth - margin * 2
        val checkedIn = attendees.count { it.status == TicketStatus.SUDAH_CHECK_IN }
        val notCheckedIn = attendees.count { it.status == TicketStatus.AKTIF }
        val printedAt = DeventraDates.nowShortDateTime()

        val pdf = PdfDocument()
        try {
            val rowHeight = 28f
            val firstPageRowsTop = 266f
            val nextPageRowsTop = 104f
            val bottomLimit = pageHeight - 48f

            val rowsPerFirstPage = ((bottomLimit - firstPageRowsTop) / rowHeight).toInt().coerceAtLeast(1)
            val rowsPerNextPage = ((bottomLimit - nextPageRowsTop) / rowHeight).toInt().coerceAtLeast(1)

            val chunks = if (attendees.isEmpty()) {
                listOf(emptyList())
            } else {
                val result = mutableListOf<List<DigitalTicket>>()
                var cursor = 0
                val firstTake = attendees.subList(cursor, minOf(cursor + rowsPerFirstPage, attendees.size))
                result.add(firstTake)
                cursor += firstTake.size
                while (cursor < attendees.size) {
                    val take = attendees.subList(cursor, minOf(cursor + rowsPerNextPage, attendees.size))
                    result.add(take)
                    cursor += take.size
                }
                result
            }

            var globalIndex = 0
            chunks.forEachIndexed { pageIdx, rows ->
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageIdx + 1).create()
                val page = pdf.startPage(pageInfo)
                val canvas = page.canvas
                canvas.drawColor(Color.WHITE)

                val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
                val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = COLOR_BORDER
                    strokeWidth = 0.8f
                }

                // Header Kop Navy + Aksen Emas
                val headerHeight = if (pageIdx == 0) 76f else 54f
                fill.color = COLOR_DEEP_NAVY
                canvas.drawRect(0f, 0f, pageWidth.toFloat(), headerHeight, fill)
                fill.color = COLOR_MUTED_GOLD
                canvas.drawRect(0f, headerHeight - 4f, pageWidth.toFloat(), headerHeight, fill)

                val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    textSize = if (pageIdx == 0) 15f else 12f
                }
                val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = COLOR_GOLD_CREAM
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                    textSize = 9.5f
                }
                canvas.drawText("DEVENTRA • UNIVERSITAS ISLAM INDONESIA", margin, if (pageIdx == 0) 30f else 24f, titlePaint)
                canvas.drawText(
                    if (pageIdx == 0) "Laporan Resmi Daftar Peserta & Presensi Acara" else "Lanjutan Daftar Peserta — ${event.title.take(54)}",
                    margin,
                    if (pageIdx == 0) 50f else 40f,
                    subtitlePaint
                )

                val tableHeaderY: Float
                if (pageIdx == 0) {
                    // Kotak metadata acara
                    val metaTop = 94f
                    val metaBottom = 166f
                    fill.color = COLOR_ZEBRA
                    canvas.drawRoundRect(margin, metaTop, pageWidth - margin, metaBottom, 8f, 8f, fill)
                    canvas.drawRoundRect(margin, metaTop, pageWidth - margin, metaBottom, 8f, 8f, stroke)

                    val eventTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = COLOR_DEEP_NAVY
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        textSize = 12.5f
                    }
                    val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = COLOR_TEXT_MUTED
                        textSize = 9.5f
                    }
                    canvas.drawText(truncate(event.title, 66), margin + 12f, metaTop + 22f, eventTitlePaint)
                    canvas.drawText("Penyelenggara : ${truncate(event.organizer, 62)}", margin + 12f, metaTop + 40f, metaPaint)
                    canvas.drawText("Jadwal / Lokasi : ${truncate("${event.dateTime} • ${event.location}", 68)}", margin + 12f, metaTop + 56f, metaPaint)

                    // 3 Kartu KPI Ringkas
                    val kpiTop = 180f
                    val kpiHeight = 46f
                    val gap = 10f
                    val cardW = (contentWidth - gap * 2) / 3f
                    drawKpiBox(canvas, margin, kpiTop, cardW, kpiHeight, "TOTAL TERDAFTAR", attendees.size.toString(), COLOR_DEEP_NAVY)
                    drawKpiBox(canvas, margin + cardW + gap, kpiTop, cardW, kpiHeight, "SUDAH CHECK-IN", checkedIn.toString(), COLOR_SUCCESS)
                    drawKpiBox(canvas, margin + (cardW + gap) * 2, kpiTop, cardW, kpiHeight, "BELUM CHECK-IN", notCheckedIn.toString(), COLOR_WARNING)

                    tableHeaderY = 242f
                } else {
                    tableHeaderY = 76f
                }

                // Header Tabel Deep Navy
                val colNo = margin
                val colCode = margin + 28f
                val colName = margin + 94f
                val colFaculty = margin + 264f
                val colStatus = margin + 392f
                val colTime = margin + 468f

                fill.color = COLOR_DEEP_NAVY
                canvas.drawRect(margin, tableHeaderY, pageWidth - margin, tableHeaderY + 24f, fill)
                val thPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    textSize = 8.5f
                }
                val thY = tableHeaderY + 15.5f
                canvas.drawText("No", colNo + 6f, thY, thPaint)
                canvas.drawText("Code", colCode + 4f, thY, thPaint)
                canvas.drawText("Nama Peserta / NIM", colName + 4f, thY, thPaint)
                canvas.drawText("Fakultas", colFaculty + 4f, thY, thPaint)
                canvas.drawText("Status", colStatus + 4f, thY, thPaint)
                canvas.drawText("Check-in", colTime + 2f, thY, thPaint)

                val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = COLOR_TEXT_DARK
                    textSize = 8.5f
                }
                val bodyBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = COLOR_DEEP_NAVY
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    textSize = 8.5f
                }
                val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = COLOR_TEXT_MUTED
                    textSize = 7.5f
                }

                var y = tableHeaderY + 24f
                if (rows.isEmpty()) {
                    canvas.drawRect(margin, y, pageWidth - margin, y + 32f, stroke)
                    canvas.drawText("Belum ada peserta yang sesuai dengan filter saat ini.", margin + 12f, y + 20f, subPaint)
                } else {
                    rows.forEachIndexed { rowIdx, ticket ->
                        globalIndex++
                        if (rowIdx % 2 == 1) {
                            fill.color = COLOR_ZEBRA
                            canvas.drawRect(margin, y, pageWidth - margin, y + rowHeight, fill)
                        }
                        canvas.drawRect(margin, y, pageWidth - margin, y + rowHeight, stroke)

                        val shortCode = EventRegistrationQrCodec.formattedTicketCode(ticket.ticketCode)
                        val statusPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                            textSize = 7.8f
                            color = if (ticket.status == TicketStatus.SUDAH_CHECK_IN) COLOR_SUCCESS else COLOR_WARNING
                        }
                        canvas.drawText(globalIndex.toString(), colNo + 6f, y + 17f, bodyPaint)
                        canvas.drawText(shortCode, colCode + 4f, y + 17f, bodyBold)
                        canvas.drawText(truncate(ticket.participantName, 26), colName + 4f, y + 12f, bodyBold)
                        canvas.drawText("NIM ${ticket.participantNim}", colName + 4f, y + 22.5f, subPaint)
                        canvas.drawText(truncate(ticket.participantFaculty, 24), colFaculty + 4f, y + 17f, bodyPaint)
                        canvas.drawText(
                            if (ticket.status == TicketStatus.SUDAH_CHECK_IN) "Hadir" else "Belum",
                            colStatus + 4f,
                            y + 17f,
                            statusPaint
                        )
                        canvas.drawText(truncate(ticket.checkedInAt ?: "-", 14), colTime + 2f, y + 17f, subPaint)
                        y += rowHeight
                    }
                }

                // Footer
                val footerLineY = pageHeight - 36f
                canvas.drawLine(margin, footerLineY, pageWidth - margin, footerLineY, stroke)
                val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = COLOR_TEXT_MUTED
                    textSize = 8f
                }
                canvas.drawText("Dicetak melalui Deventra UII • $printedAt", margin, pageHeight - 20f, footerPaint)
                val pageText = "Halaman ${pageIdx + 1} dari ${chunks.size}"
                val pageTextW = footerPaint.measureText(pageText)
                canvas.drawText(pageText, pageWidth - margin - pageTextW, pageHeight - 20f, footerPaint)

                pdf.finishPage(page)
            }

            val baos = ByteArrayOutputStream()
            pdf.writeTo(baos)
            return baos.toByteArray()
        } finally {
            pdf.close()
        }
    }

    private fun drawKpiBox(
        canvas: android.graphics.Canvas,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        label: String,
        value: String,
        accentColor: Int
    ) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; style = Paint.Style.FILL }
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_BORDER; style = Paint.Style.STROKE; strokeWidth = 1f }
        canvas.drawRoundRect(left, top, left + width, top + height, 6f, 6f, fill)
        canvas.drawRoundRect(left, top, left + width, top + height, 6f, 6f, border)
        fill.color = accentColor
        canvas.drawRoundRect(left, top, left + 4f, top + height, 2f, 2f, fill)

        val lbl = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT_MUTED
            textSize = 7.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 15f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(label, left + 12f, top + 16f, lbl)
        canvas.drawText(value, left + 12f, top + 36f, valPaint)
    }

    private fun saveBytes(
        context: Context,
        fileName: String,
        mimeType: String,
        bytes: ByteArray,
        rowCount: Int,
        isPdf: Boolean
    ): SavedAttendeeExport {
        val (uri, displayPath) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveWithMediaStore(context, fileName, mimeType, bytes)
        } else {
            saveWithInternalExports(context, fileName, bytes)
        }
        return SavedAttendeeExport(
            uri = uri,
            fileName = fileName,
            displayPath = displayPath,
            byteSize = bytes.size.toLong(),
            rowCount = rowCount,
            mimeType = mimeType,
            isPdf = isPdf
        )
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveWithMediaStore(
        context: Context,
        fileName: String,
        mimeType: String,
        bytes: ByteArray
    ): Pair<Uri, String> {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/Deventra")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: throw IllegalStateException("Gagal membuat file di Downloads/Deventra.")
        try {
            resolver.openOutputStream(uri)?.use { out ->
                out.write(bytes)
                out.flush()
            } ?: throw IllegalStateException("Gagal menulis isi file ke penyimpanan.")
            resolver.update(
                uri,
                ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) },
                null,
                null
            )
            return uri to "Downloads/Deventra/$fileName"
        } catch (t: Throwable) {
            runCatching { resolver.delete(uri, null, null) }
            throw t
        }
    }

    private fun saveWithInternalExports(
        context: Context,
        fileName: String,
        bytes: ByteArray
    ): Pair<Uri, String> {
        val dir = File(context.filesDir, "exports").apply { mkdirs() }
        val file = File(dir, fileName)
        FileOutputStream(file).use { out ->
            out.write(bytes)
            out.flush()
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return uri to "Penyimpanan aplikasi/exports/$fileName"
    }

    private fun truncate(text: String, maxLen: Int): String =
        if (text.length <= maxLen) text else text.take(maxLen - 1) + "…"

    private fun writeZipText(zip: ZipOutputStream, entryPath: String, content: String) {
        zip.putNextEntry(ZipEntry(entryPath))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    private fun escapeXml(value: String): String = buildString(value.length) {
        value.forEach { ch ->
            when (ch) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '"' -> append("&quot;")
                '\'' -> append("&apos;")
                else -> if (ch.code >= 0x20 || ch == '\n' || ch == '\r' || ch == '\t') append(ch)
            }
        }
    }

    private fun cellStr(ref: String, value: String, styleId: Int): String =
        """<c r="$ref" t="inlineStr" s="$styleId"><is><t xml:space="preserve">${escapeXml(value)}</t></is></c>"""

    private fun cellNum(ref: String, value: Int, styleId: Int): String =
        """<c r="$ref" s="$styleId"><v>$value</v></c>"""

    private fun sheetXml(
        event: EventItem,
        attendees: List<DigitalTicket>,
        checkedIn: Int,
        notCheckedIn: Int,
        printedAt: String
    ): String {
        val sb = StringBuilder()
        sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        sb.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""")
        sb.append(
            """<cols>""" +
                """<col min="1" max="1" width="6" customWidth="1"/>""" +
                """<col min="2" max="2" width="14" customWidth="1"/>""" +
                """<col min="3" max="3" width="26" customWidth="1"/>""" +
                """<col min="4" max="4" width="15" customWidth="1"/>""" +
                """<col min="5" max="5" width="30" customWidth="1"/>""" +
                """<col min="6" max="6" width="28" customWidth="1"/>""" +
                """<col min="7" max="7" width="18" customWidth="1"/>""" +
                """<col min="8" max="8" width="20" customWidth="1"/>""" +
                """<col min="9" max="9" width="20" customWidth="1"/>""" +
                """</cols>"""
        )
        sb.append("<sheetData>")

        // Baris 1: Kop Utama Navy
        sb.append("""<row r="1" ht="28" customHeight="1">""")
        sb.append(cellStr("A1", "DEVENTRA • UNIVERSITAS ISLAM INDONESIA — DAFTAR PESERTA ACARA", 1))
        for (col in listOf("B", "C", "D", "E", "F", "G", "H", "I")) {
            sb.append(cellStr("${col}1", "", 1))
        }
        sb.append("</row>")

        // Baris 2-4: Metadata Acara & Ringkasan
        sb.append("""<row r="2">""")
        sb.append(cellStr("A2", "Acara", 2))
        sb.append(cellStr("B2", event.title, 0))
        sb.append(cellStr("F2", "Total Peserta", 2))
        sb.append(cellNum("G2", attendees.size, 0))
        sb.append("</row>")

        sb.append("""<row r="3">""")
        sb.append(cellStr("A3", "Penyelenggara", 2))
        sb.append(cellStr("B3", event.organizer, 0))
        sb.append(cellStr("F3", "Sudah Check-in", 2))
        sb.append(cellNum("G3", checkedIn, 0))
        sb.append("</row>")

        sb.append("""<row r="4">""")
        sb.append(cellStr("A4", "Jadwal / Lokasi", 2))
        sb.append(cellStr("B4", "${event.dateTime} • ${event.location}", 0))
        sb.append(cellStr("F4", "Belum Check-in", 2))
        sb.append(cellNum("G4", notCheckedIn, 0))
        sb.append("</row>")

        sb.append("""<row r="5">""")
        sb.append(cellStr("A5", "Dicetak Pada", 2))
        sb.append(cellStr("B5", printedAt, 0))
        sb.append("</row>")

        // Baris 7: Header Tabel Navy
        val headers = listOf(
            "No", "Code Tiket", "Nama Peserta", "NIM",
            "Email UII", "Fakultas", "Status Presensi", "Waktu Check-in", "Waktu Daftar"
        )
        val colLetters = listOf("A", "B", "C", "D", "E", "F", "G", "H", "I")
        sb.append("""<row r="7" ht="22" customHeight="1">""")
        headers.forEachIndexed { idx, label ->
            sb.append(cellStr("${colLetters[idx]}7", label, 1))
        }
        sb.append("</row>")

        // Baris 8+: Data Peserta
        attendees.forEachIndexed { idx, ticket ->
            val r = 8 + idx
            val style = if (idx % 2 == 1) 4 else 3
            val shortCode = EventRegistrationQrCodec.formattedTicketCode(ticket.ticketCode)
            sb.append("""<row r="$r">""")
            sb.append(cellNum("A$r", idx + 1, style))
            sb.append(cellStr("B$r", shortCode, style))
            sb.append(cellStr("C$r", ticket.participantName, style))
            sb.append(cellStr("D$r", ticket.participantNim, style))
            sb.append(cellStr("E$r", ticket.participantEmail, style))
            sb.append(cellStr("F$r", ticket.participantFaculty, style))
            sb.append(cellStr("G$r", ticket.status.label, style))
            sb.append(cellStr("H$r", ticket.checkedInAt ?: "-", style))
            sb.append(cellStr("I$r", ticket.registeredAt, style))
            sb.append("</row>")
        }

        sb.append("</sheetData>")
        sb.append("""<mergeCells count="1"><mergeCell ref="A1:I1"/></mergeCells>""")
        sb.append("</worksheet>")
        return sb.toString()
    }

    private fun contentTypesXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
</Types>"""

    private fun rootRelsXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""

    private fun workbookXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="Daftar Peserta" sheetId="1" r:id="rId1"/>
  </sheets>
</workbook>"""

    private fun workbookRelsXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""

    /** Style 0=default, 1=Deep Navy header, 2=bold label, 3=data bordered, 4=zebra bordered. */
    private fun stylesXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="3">
    <font><sz val="10"/><color rgb="FF17212F"/><name val="Calibri"/></font>
    <font><b/><sz val="10"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font>
    <font><b/><sz val="10"/><color rgb="FF0B2752"/><name val="Calibri"/></font>
  </fonts>
  <fills count="4">
    <fill><patternFill patternType="none"/></fill>
    <fill><patternFill patternType="gray125"/></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FF0B2752"/></patternFill></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFF4F6FA"/></patternFill></fill>
  </fills>
  <borders count="2">
    <border><left/><right/><top/><bottom/><diagonal/></border>
    <border>
      <left style="thin"><color rgb="FFD8DEE6"/></left>
      <right style="thin"><color rgb="FFD8DEE6"/></right>
      <top style="thin"><color rgb="FFD8DEE6"/></top>
      <bottom style="thin"><color rgb="FFD8DEE6"/></bottom>
      <diagonal/>
    </border>
  </borders>
  <cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
  <cellXfs count="5">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
    <xf numFmtId="0" fontId="1" fillId="2" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment vertical="center"/></xf>
    <xf numFmtId="0" fontId="2" fillId="0" borderId="0" xfId="0" applyFont="1"/>
    <xf numFmtId="0" fontId="0" fillId="0" borderId="1" xfId="0" applyBorder="1" applyAlignment="1"><alignment vertical="center"/></xf>
    <xf numFmtId="0" fontId="0" fillId="3" borderId="1" xfId="0" applyFill="1" applyBorder="1" applyAlignment="1"><alignment vertical="center"/></xf>
  </cellXfs>
</styleSheet>"""
}
