package com.deventra.data.remote

import com.deventra.data.model.EventItem
import com.deventra.data.repository.ParticipantEventRepository

/**
 * Di aplikasi, satu acara tersimpan di dua tempat: daftar kelola panitia (semua status) dan katalog
 * peserta (hanya yang dipublikasikan, dengan jumlah pendaftar terbaru). Di server keduanya menjadi
 * satu tabel `events`.
 */
object EventsMerge {

    /** Gabungkan menjadi satu baris per acara; jumlah pendaftar & label status diambil dari katalog. */
    fun merged(managed: List<EventItem>, catalog: List<EventItem>): List<EventItem> {
        val catalogById = catalog.associateBy { it.id }
        val managedIds = managed.mapTo(HashSet()) { it.id }
        val fromManaged = managed.map { event ->
            catalogById[event.id]?.let { live ->
                event.copy(registeredCount = live.registeredCount, statusLabel = live.statusLabel)
            } ?: event
        }
        return fromManaged + catalog.filterNot { it.id in managedIds }
    }

    /** Pecah kembali: semua acara untuk panitia, dan yang lolos aturan katalog untuk peserta. */
    fun split(all: List<EventItem>): Pair<List<EventItem>, List<EventItem>> =
        all to all.filter { ParticipantEventRepository.isInParticipantCatalog(it) }
}
