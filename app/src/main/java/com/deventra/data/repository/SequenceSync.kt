package com.deventra.data.repository

import java.util.concurrent.atomic.AtomicInteger

/**
 * Data yang dimuat dari server bisa berisi ID buatan sesi sebelumnya (mis. "tkt-251").
 * Penghitung lokal dilompatkan melewati angka terbesar agar ID baru tidak menimpa data orang lain.
 */
internal fun AtomicInteger.advancePast(ids: Iterable<String>, prefix: String) {
    val pattern = Regex("^" + Regex.escape(prefix) + """(\d+)$""")
    val highest = ids.mapNotNull { pattern.find(it)?.groupValues?.get(1)?.toIntOrNull() }.maxOrNull() ?: return
    updateAndGet { current -> maxOf(current, highest) }
}
