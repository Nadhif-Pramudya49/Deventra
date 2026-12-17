package com.deventra.data.model

/** Fakultas UII beserta program studi sarjananya, untuk pilihan di form Daftar dan Edit Profil. */
object UiiFaculties {

    val programsByFaculty: Map<String, List<String>> = linkedMapOf(
        "Fakultas Bisnis dan Ekonomika" to listOf(
            "Manajemen",
            "Akuntansi",
            "Ilmu Ekonomi"
        ),
        "Fakultas Hukum" to listOf(
            "Hukum"
        ),
        "Fakultas Ilmu Agama Islam" to listOf(
            "Ahwal Al-Syakhshiyah",
            "Ekonomi Islam",
            "Pendidikan Agama Islam"
        ),
        "Fakultas Kedokteran" to listOf(
            "Kedokteran"
        ),
        "Fakultas Matematika dan Ilmu Pengetahuan Alam" to listOf(
            "Farmasi",
            "Kimia",
            "Statistika",
            "Pendidikan Kimia"
        ),
        // FPSB dimekarkan menjadi FP dan FISB (2025).
        "Fakultas Psikologi" to listOf(
            "Psikologi"
        ),
        "Fakultas Ilmu Sosial Budaya" to listOf(
            "Ilmu Komunikasi",
            "Hubungan Internasional",
            "Pendidikan Bahasa Inggris"
        ),
        // Dahulu Fakultas Teknik Sipil dan Perencanaan (FTSP).
        "Fakultas Teknik Desain Inovasi" to listOf(
            "Teknik Sipil",
            "Arsitektur",
            "Teknik Lingkungan"
        ),
        "Fakultas Teknologi Industri" to listOf(
            "Informatika",
            "Teknik Industri",
            "Teknik Kimia",
            "Teknik Mesin",
            "Teknik Elektro",
            "Rekayasa Tekstil"
        )
    )

    val faculties: List<String> = programsByFaculty.keys.toList()

    fun programsOf(faculty: String): List<String> = programsByFaculty[faculty].orEmpty()

    fun isValidPair(faculty: String, studyProgram: String): Boolean = studyProgram in programsOf(faculty)
}

/**
 * Nomor HP Indonesia: 08xx atau +62 8xx, 10–13 digit (spasi dan tanda hubung boleh).
 * Null bila valid, selain itu pesan galat untuk ditampilkan.
 */
fun phoneNumberError(raw: String): String? {
    val phone = raw.trim()
    if (phone.isBlank()) return "Nomor HP wajib diisi."
    val compact = phone.replace(" ", "").replace("-", "")
    val local = when {
        compact.startsWith("+62") -> "0" + compact.removePrefix("+62")
        compact.startsWith("62") -> "0" + compact.removePrefix("62")
        else -> compact
    }
    return if (local.all { it.isDigit() } && local.startsWith("08") && local.length in 10..13) {
        null
    } else {
        "Nomor HP harus diawali 08 atau +62 dan berisi 10–13 digit."
    }
}
