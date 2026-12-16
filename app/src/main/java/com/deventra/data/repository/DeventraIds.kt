package com.deventra.data.repository

import java.util.UUID
import kotlin.random.Random

/**
 * Pembuat ID untuk data baru. ID harus unik walau dibuat di beberapa HP sekaligus (semuanya
 * menyimpan ke server yang sama), jadi tidak memakai nomor urut lokal yang bisa kembar.
 */
internal object DeventraIds {

    /** Mis. `next("tkt-")` → `tkt-3f9a1c2e7b`. */
    fun next(prefix: String): String =
        prefix + UUID.randomUUID().toString().replace("-", "").take(10)

    /** Angka acak [from, until) yang belum dipakai di [taken] (mis. nomor kode tiket). */
    fun freeNumber(from: Int, until: Int, taken: Set<Int>): Int {
        while (true) {
            val candidate = Random.nextInt(from, until)
            if (candidate !in taken) return candidate
        }
    }
}
