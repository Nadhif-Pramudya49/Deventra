package com.deventra.core.notification

import com.deventra.core.time.EventDeadlineValidator
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.TicketStatus

/** Pengingat dikirim 1 jam sebelum acara dimulai. */
const val REMINDER_LEAD_MILLIS: Long = 60 * 60 * 1000L

/** Rencana satu pengingat: tiket mana, kapan, dan isi notifikasinya. */
data class ReminderPlan(
    val ticketId: String,
    val eventTitle: String,
    val eventDateTime: String,
    val eventLocation: String,
    /** Waktu pengingat seharusnya muncul (bisa sudah lewat bila acara mulai < 1 jam lagi). */
    val triggerAtMillis: Long,
    /** Jeda dari sekarang sampai pengingat muncul; 0 berarti segera. */
    val delayMillis: Long
)

/** Nama unik pekerjaan WorkManager untuk satu tiket, agar bisa diganti atau dibatalkan. */
fun reminderWorkName(ticketId: String): String = "event-reminder-$ticketId"

/**
 * Logika murni (tanpa Android) yang menentukan pengingat apa saja yang perlu dijadwalkan.
 * Dipisah dari WorkManager supaya bisa diuji dengan unit test biasa.
 *
 * Tiket mendapat pengingat bila: milik [ownerId], berstatus AKTIF, acaranya belum selesai
 * dan belum dimulai, jadwalnya terbaca, dan belum pernah diingatkan ([alreadyReminded]).
 */
fun planEventReminders(
    ownerId: String,
    tickets: List<DigitalTicket>,
    nowMillis: Long,
    enabled: Boolean,
    alreadyReminded: Set<String> = emptySet(),
    startMillisOf: (String) -> Long? = EventDeadlineValidator::eventStartMillis
): List<ReminderPlan> {
    if (!enabled) return emptyList()
    return tickets
        .filter { ticket ->
            ticket.participantId == ownerId &&
                ticket.status == TicketStatus.AKTIF &&
                !ticket.isEventCompleted &&
                ticket.id !in alreadyReminded
        }
        .mapNotNull { ticket ->
            val startMillis = startMillisOf(ticket.eventDateTime) ?: return@mapNotNull null
            if (nowMillis >= startMillis) return@mapNotNull null
            val triggerAt = startMillis - REMINDER_LEAD_MILLIS
            ReminderPlan(
                ticketId = ticket.id,
                eventTitle = ticket.eventTitle,
                eventDateTime = ticket.eventDateTime,
                eventLocation = ticket.eventLocation,
                triggerAtMillis = triggerAt,
                delayMillis = (triggerAt - nowMillis).coerceAtLeast(0L)
            )
        }
}
