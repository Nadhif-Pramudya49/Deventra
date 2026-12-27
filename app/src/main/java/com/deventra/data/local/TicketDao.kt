package com.deventra.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) tabel `cached_tickets`: semua cara membaca dan mengubah tiket tersimpan.
 * Room membuat isi fungsi-fungsi ini otomatis saat build (lewat KSP).
 *
 * Fungsi baca mengembalikan [Flow], sehingga layar ikut berubah setiap kali isi tabel berubah.
 * Fungsi tulis bertanda `suspend` agar dijalankan di coroutine, tidak di thread tampilan.
 */
@Dao
abstract class TicketDao {

    /** Read: semua tiket tersimpan, paling baru di atas. */
    @Query("SELECT * FROM cached_tickets ORDER BY sortOrder ASC")
    abstract fun observeAll(): Flow<List<TicketEntity>>

    /** Read: satu tiket berdasarkan ID (null bila tidak ada). */
    @Query("SELECT * FROM cached_tickets WHERE id = :ticketId LIMIT 1")
    abstract suspend fun findById(ticketId: String): TicketEntity?

    /** Create + Update: tambah baris baru atau timpa baris dengan ID yang sama. */
    @Upsert
    abstract suspend fun upsertAll(tickets: List<TicketEntity>)

    /** Delete: hapus tiket milik akun lain (cache hanya untuk akun terakhir yang login). */
    @Query("DELETE FROM cached_tickets WHERE participantId != :ownerId")
    abstract suspend fun deleteOtherOwners(ownerId: String)

    /** Delete: hapus tiket pemilik ini yang sudah tidak ada di daftar terbaru. */
    @Query("DELETE FROM cached_tickets WHERE participantId = :ownerId AND id NOT IN (:keepIds)")
    abstract suspend fun deleteMissing(ownerId: String, keepIds: List<String>)

    /** Delete: kosongkan seluruh tabel. */
    @Query("DELETE FROM cached_tickets")
    abstract suspend fun clear()

    /**
     * Menyamakan isi cache dengan daftar tiket terbaru milik [ownerId].
     * `@Transaction` membuat ketiga langkah berhasil bersama atau batal bersama,
     * sehingga tabel tidak pernah setengah diperbarui.
     */
    @Transaction
    open suspend fun replaceForOwner(ownerId: String, tickets: List<TicketEntity>) {
        deleteOtherOwners(ownerId)
        deleteMissing(ownerId, tickets.map { it.id })
        upsertAll(tickets)
    }
}
