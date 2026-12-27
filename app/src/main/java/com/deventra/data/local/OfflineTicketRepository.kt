package com.deventra.data.local

import android.content.Context
import com.deventra.core.di.DeventraServiceLocator
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.UserAccount
import com.deventra.data.remote.DeventraBackend
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Repository tiket offline (M20 Room + M21 offline-first).
 *
 * - **Menulis**: setiap kali daftar tiket atau akun yang login berubah, tiket milik akun itu
 *   disalin ke tabel Room `cached_tickets`.
 * - **Membaca**: [tickets] mengalirkan isi tabel itu, dan tetap berisi walau aplikasi baru dibuka
 *   tanpa internet (data di memori sudah hilang, data di disk tetap ada).
 *
 * Sumber data utama tetap repository di memori + Supabase; Room hanya salinan untuk dibaca offline.
 */
object OfflineTicketRepository {

    private var dao: TicketDao? = null
    private var mirrorJob: Job? = null

    /** Tiket tersimpan di HP ini (paling baru di atas). Kosong bila belum pernah disiapkan. */
    val tickets: Flow<List<DigitalTicket>>
        get() = dao?.observeAll()?.map { rows -> rows.map(TicketEntity::toModel) } ?: emptyFlow()

    /** Dipanggil sekali dari `MainActivity.onCreate`. */
    fun start(context: Context, scope: CoroutineScope = DeventraBackend.appScope) {
        if (mirrorJob != null) return
        val ticketDao = DeventraDatabase.get(context).ticketDao()
        dao = ticketDao
        val session = DeventraServiceLocator.sessionRepository
        val participant = DeventraServiceLocator.participantRepository
        mirrorJob = scope.launch {
            combine(session.currentUser, participant.tickets, ::ticketsToCache)
                .filterNotNull()
                .distinctUntilChanged()
                .collect { snapshot -> write(ticketDao, snapshot) }
        }
    }

    private suspend fun write(ticketDao: TicketDao, snapshot: CacheSnapshot) {
        if (snapshot.tickets.isEmpty()) {
            // Daftar kosong bisa berarti data server belum selesai dimuat: jangan hapus tiket pemilik
            // ini, cukup buang tiket akun lain.
            ticketDao.deleteOtherOwners(snapshot.ownerId)
        } else {
            ticketDao.replaceForOwner(
                snapshot.ownerId,
                snapshot.tickets.mapIndexed { index, ticket -> ticket.toEntity(sortOrder = index) }
            )
        }
    }
}

/** Isi yang akan disalin ke Room: pemilik cache dan tiket-tiketnya. */
data class CacheSnapshot(val ownerId: String, val tickets: List<DigitalTicket>)

/**
 * Menentukan tiket yang disimpan untuk akun [user]: hanya tiket miliknya sendiri, urutan tetap.
 * Null bila belum ada akun yang login (cache lama dibiarkan agar tetap bisa dibuka offline).
 */
fun ticketsToCache(user: UserAccount?, allTickets: List<DigitalTicket>): CacheSnapshot? {
    if (user == null) return null
    return CacheSnapshot(user.id, allTickets.filter { it.participantId == user.id })
}
