package com.deventra.core.pdf

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Folder fallback penyimpanan PDF (API 24-28) harus berada di bawah root yang terdaftar pada
 * res/xml/file_paths.xml, jika tidak FileProvider.getUriForFile akan melempar IllegalArgumentException.
 */
class CertificatePdfStorageTest {

    private val filesDir = File("/data/user/0/com.deventra/files")
    private val externalDocs = File("/storage/emulated/0/Android/data/com.deventra/files/Documents")

    @Test
    fun `memakai Documents eksternal bila tersedia`() {
        val target = CertificatePdfManager.resolveLegacyTarget(externalDocs, filesDir)
        assertEquals(File(externalDocs, "Deventra"), target.dir)
        assertEquals("Documents/Deventra", target.displayDir)
    }

    @Test
    fun `fallback internal berada di folder certificates yang terdaftar di FileProvider`() {
        val target = CertificatePdfManager.resolveLegacyTarget(null, filesDir)
        assertEquals(File(filesDir, "certificates"), target.dir)
        assertTrue(target.displayDir.contains("certificates"))
    }

    @Test
    fun `file_paths xml mendeklarasikan root untuk kedua lokasi`() {
        val xml = File("src/main/res/xml/file_paths.xml").readText()
        assertTrue(Regex("""<external-files-path[^>]*path="Documents/"""").containsMatchIn(xml))
        assertTrue(Regex("""<files-path[^>]*path="certificates/"""").containsMatchIn(xml))
    }
}
