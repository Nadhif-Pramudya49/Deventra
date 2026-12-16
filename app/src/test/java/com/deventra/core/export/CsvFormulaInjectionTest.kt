package com.deventra.core.export

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Isian CSV yang diawali karakter formula (=, +, -, @, tab) harus dinetralkan dengan awalan
 * apostrof agar tidak dieksekusi sebagai formula saat dibuka di Excel / Google Sheets.
 */
class CsvFormulaInjectionTest {

    @Test
    fun `isian berawalan karakter formula dinetralkan dengan apostrof`() {
        assertEquals("'=1+1", DeventraCsvExporter.escapeCsvField("=1+1"))
        assertEquals("'+62812", DeventraCsvExporter.escapeCsvField("+62812"))
        assertEquals("'-2+3", DeventraCsvExporter.escapeCsvField("-2+3"))
        assertEquals("'@SUM(A1:A2)", DeventraCsvExporter.escapeCsvField("@SUM(A1:A2)"))
        assertEquals("'\tcmd", DeventraCsvExporter.escapeCsvField("\tcmd"))
    }

    @Test
    fun `formula berkoma tetap dinetralkan sekaligus dikutip`() {
        assertEquals(
            "\"'=HYPERLINK(\"\"http://x\"\",\"\"klik\"\")\"",
            DeventraCsvExporter.escapeCsvField("=HYPERLINK(\"http://x\",\"klik\")")
        )
    }

    @Test
    fun `nilai wajar tidak diubah`() {
        assertEquals("-", DeventraCsvExporter.escapeCsvField("-"))
        assertEquals("Budi Santoso", DeventraCsvExporter.escapeCsvField("Budi Santoso"))
        assertEquals("100.0%", DeventraCsvExporter.escapeCsvField("100.0%"))
        assertEquals("budi@students.uii.ac.id", DeventraCsvExporter.escapeCsvField("budi@students.uii.ac.id"))
        assertEquals("\"a, b\"", DeventraCsvExporter.escapeCsvField("a, b"))
    }

    @Test
    fun `nama peserta berbahaya dinetralkan di ekspor daftar peserta`() {
        val row = DeventraCsvExporter.csvRow("DEV-1", "=cmd|' /C calc'!A0", "-")
        assertEquals("DEV-1,'=cmd|' /C calc'!A0,-", row)
        assertTrue(row.split(",")[1].startsWith("'"))
    }
}
