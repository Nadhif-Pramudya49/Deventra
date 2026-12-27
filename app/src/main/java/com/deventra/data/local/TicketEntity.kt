package com.deventra.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.EventCategory
import com.deventra.data.model.TicketStatus

/**
 * Satu baris tabel `cached_tickets` di database lokal Room (M20).
 *
 * Isinya salinan tiket digital milik akun yang terakhir login di HP ini, supaya tiket dan QR-nya
 * tetap bisa dibuka setelah aplikasi ditutup dan saat tidak ada internet (offline).
 * Enum disimpan sebagai teks (`name`) karena SQLite hanya mengenal tipe dasar.
 */
@Entity(
    tableName = "cached_tickets",
    indices = [Index("participantId")]
)
data class TicketEntity(
    @PrimaryKey val id: String,
    val ticketCode: String,
    val eventId: String,
    val eventTitle: String,
    val eventCategory: String,
    val eventDateTime: String,
    val eventLocation: String,
    val organizer: String,
    val participantId: String,
    val participantName: String,
    val participantNim: String,
    val participantEmail: String,
    val status: String,
    val qrPayload: String,
    val registeredAt: String,
    val isEventCompleted: Boolean,
    val participantFaculty: String,
    val checkedInAt: String?,
    /** Urutan tampil (0 = paling baru), mengikuti urutan daftar tiket di repository. */
    val sortOrder: Int
)

fun DigitalTicket.toEntity(sortOrder: Int): TicketEntity = TicketEntity(
    id = id,
    ticketCode = ticketCode,
    eventId = eventId,
    eventTitle = eventTitle,
    eventCategory = eventCategory.name,
    eventDateTime = eventDateTime,
    eventLocation = eventLocation,
    organizer = organizer,
    participantId = participantId,
    participantName = participantName,
    participantNim = participantNim,
    participantEmail = participantEmail,
    status = status.name,
    qrPayload = qrPayload,
    registeredAt = registeredAt,
    isEventCompleted = isEventCompleted,
    participantFaculty = participantFaculty,
    checkedInAt = checkedInAt,
    sortOrder = sortOrder
)

fun TicketEntity.toModel(): DigitalTicket = DigitalTicket(
    id = id,
    ticketCode = ticketCode,
    eventId = eventId,
    eventTitle = eventTitle,
    // Nilai yang tidak dikenal (misalnya dari versi aplikasi lain) tidak boleh membuat crash.
    eventCategory = EventCategory.entries.firstOrNull { it.name == eventCategory } ?: EventCategory.SEMUA,
    eventDateTime = eventDateTime,
    eventLocation = eventLocation,
    organizer = organizer,
    participantId = participantId,
    participantName = participantName,
    participantNim = participantNim,
    participantEmail = participantEmail,
    status = TicketStatus.entries.firstOrNull { it.name == status } ?: TicketStatus.AKTIF,
    qrPayload = qrPayload,
    registeredAt = registeredAt,
    isEventCompleted = isEventCompleted,
    participantFaculty = participantFaculty,
    checkedInAt = checkedInAt
)
