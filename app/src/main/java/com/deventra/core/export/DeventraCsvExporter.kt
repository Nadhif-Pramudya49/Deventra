package com.deventra.core.export

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import com.deventra.data.model.AdminAuditLog
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.EventAttendanceSummary
import com.deventra.data.model.TicketStatus
import java.io.File
import java.io.FileOutputStream

data class SavedCsvFile(
    val uri: Uri,
    val fileName: String,
    val displayPath: String,
    val byteSize: Long,
    val rowCount: Int
)

/**
 * Menghasilkan dan menyimpan file CSV UTF-8 nyata ke penyimpanan perangkat
 * ([MediaStore.Downloads] pada Android 10+ atau [FileProvider] untuk API 24-28).
 */
object DeventraCsvExporter {

    fun buildAttendeesCsv(
        eventTitle: String,
        attendees: List<DigitalTicket>
    ): String {
        val sb = StringBuilder()
        sb.appendLine(csvRow("Acara", "Kode Tiket", "Nama Peserta", "NIM", "Email UII", "Fakultas", "Status Presensi", "Waktu Check-in", "Waktu Daftar"))
        attendees.forEach { t ->
            sb.appendLine(
                csvRow(
                    eventTitle,
                    t.ticketCode,
                    t.participantName,
                    t.participantNim,
                    t.participantEmail,
                    t.participantFaculty,
                    t.status.label,
                    t.checkedInAt ?: "-",
                    t.registeredAt
                )
            )
        }
        return sb.toString()
    }

    fun buildAttendanceReportCsv(summary: EventAttendanceSummary): String {
        val sb = StringBuilder()
        sb.appendLine(csvRow("Judul Acara", "Penyelenggara", "Jadwal", "Lokasi", "Total Terdaftar", "Hadir", "Belum Hadir", "Persentase Kehadiran"))
        sb.appendLine(
            csvRow(
                summary.event.title,
                summary.event.organizer,
                summary.event.dateTime,
                summary.event.location,
                summary.totalRegistered.toString(),
                summary.totalCheckedIn.toString(),
                summary.totalNotCheckedIn.toString(),
                String.format(java.util.Locale.US, "%.1f%%", summary.attendancePercentage)
            )
        )
        sb.appendLine()
        sb.appendLine(csvRow("Kode Tiket", "Nama Peserta", "NIM", "Fakultas", "Status", "Waktu Check-in"))
        summary.attendees.forEach { t ->
            sb.appendLine(
                csvRow(
                    t.ticketCode,
                    t.participantName,
                    t.participantNim,
                    t.participantFaculty,
                    if (t.status == TicketStatus.SUDAH_CHECK_IN) "Hadir" else "Belum Hadir",
                    t.checkedInAt ?: "-"
                )
            )
        }
        return sb.toString()
    }

    fun buildAdminAuditCsv(logs: List<AdminAuditLog>): String {
        val sb = StringBuilder()
        sb.appendLine(csvRow("ID Audit", "Jenis Aksi", "Judul", "Detail", "ID Target", "Admin", "Email Admin", "Waktu"))
        logs.forEach { log ->
            sb.appendLine(
                csvRow(
                    log.id,
                    log.actionType.label,
                    log.title,
                    log.details,
                    log.targetId,
                    log.adminName,
                    log.adminEmail,
                    log.timestamp
                )
            )
        }
        return sb.toString()
    }

    fun sanitizeFileName(prefix: String, rawName: String): String {
        val slug = rawName
            .replace(Regex("[^A-Za-z0-9]+"), "_")
            .trim('_')
            .take(36)
            .ifBlank { "Deventra" }
        return "${prefix}_${slug}.csv"
    }

    fun saveCsvFile(
        context: Context,
        fileName: String,
        csvContent: String,
        rowCount: Int
    ): Result<SavedCsvFile> = runCatching {
        val bytes = ("\uFEFF" + csvContent).toByteArray(Charsets.UTF_8)
        val saved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveWithMediaStore(context, fileName, bytes)
        } else {
            saveWithAppFiles(context, fileName, bytes)
        }
        SavedCsvFile(
            uri = saved.first,
            fileName = fileName,
            displayPath = saved.second,
            byteSize = bytes.size.toLong(),
            rowCount = rowCount
        )
    }

    internal fun csvRow(vararg fields: String): String {
        return fields.joinToString(",") { escapeCsvField(it) }
    }

    /** Karakter awal yang membuat spreadsheet menafsirkan isian sebagai formula (CSV injection). */
    private val FORMULA_TRIGGERS = charArrayOf('=', '+', '-', '@', '\t')

    internal fun escapeCsvField(value: String): String {
        val singleLine = value.replace("\r\n", " ").replace('\n', ' ').replace('\r', ' ')
        // "-" tunggal (placeholder) aman; selain itu netralkan dengan apostrof di depan.
        val sanitized = if (singleLine.length > 1 && singleLine[0] in FORMULA_TRIGGERS) {
            "'$singleLine"
        } else {
            singleLine
        }
        val needsQuotes = sanitized.contains(',') || sanitized.contains('"') || sanitized.startsWith(' ') || sanitized.endsWith(' ')
        return if (needsQuotes) {
            "\"${sanitized.replace("\"", "\"\"")}\""
        } else {
            sanitized
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveWithMediaStore(
        context: Context,
        fileName: String,
        bytes: ByteArray
    ): Pair<Uri, String> {
        val resolver = context.contentResolver
        val relativeDir = "${Environment.DIRECTORY_DOWNLOADS}/Deventra"
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, "text/csv")
            put(MediaStore.MediaColumns.RELATIVE_PATH, relativeDir)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: throw IllegalStateException("Gagal membuat entri file CSV di MediaStore Downloads.")

        try {
            resolver.openOutputStream(uri)?.use { out ->
                out.write(bytes)
                out.flush()
            } ?: throw IllegalStateException("Gagal menulis isi CSV ke penyimpanan.")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val completeValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.IS_PENDING, 0)
                }
                resolver.update(uri, completeValues, null, null)
            }
            return uri to "Downloads/Deventra/$fileName"
        } catch (t: Throwable) {
            runCatching { resolver.delete(uri, null, null) }
            throw t
        }
    }

    private fun saveWithAppFiles(
        context: Context,
        fileName: String,
        bytes: ByteArray
    ): Pair<Uri, String> {
        val baseDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: File(context.filesDir, "exports")
        val targetDir = File(baseDir, "Deventra").apply { mkdirs() }
        val outFile = File(targetDir, fileName)
        FileOutputStream(outFile).use { out ->
            out.write(bytes)
            out.flush()
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )
        return uri to "Documents/Deventra/$fileName"
    }
}
