package com.deventra.core.notification

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.WorkManager
import com.deventra.core.di.DeventraServiceLocator
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.UserAccount
import com.deventra.data.remote.DeventraBackend
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Menyerahkan pengingat acara ke WorkManager (M23) dan menjaganya tetap sesuai data.
 *
 * Setiap kali tiket, akun, atau preferensi notifikasi berubah:
 * - tiket AKTIF yang acaranya belum mulai → pengingat dijadwalkan 1 jam sebelum acara;
 * - tiket dibatalkan, sudah check-in, atau acara selesai → pengingatnya dibatalkan;
 * - "Pengingat jadwal" dimatikan di Pengaturan Notifikasi → semua pengingat dibatalkan;
 * - logout atau ganti akun → pengingat akun sebelumnya dibatalkan.
 */
object EventReminderScheduler {

    private var job: Job? = null
    private var lastOwnerId: String? = null
    /** Pengingat yang sudah diserahkan ke WorkManager di proses ini: ID tiket → waktu muncul. */
    private val scheduled = mutableMapOf<String, Long>()

    /** Dipanggil sekali dari `MainActivity.onCreate`. */
    fun start(context: Context, scope: CoroutineScope = DeventraBackend.appScope) {
        if (job != null) return
        val appContext = context.applicationContext
        val workManager = WorkManager.getInstance(appContext)
        val session = DeventraServiceLocator.sessionRepository
        val participant = DeventraServiceLocator.participantRepository
        job = scope.launch {
            combine(session.currentUser, participant.tickets, session.notificationPrefs) { user, tickets, prefs ->
                Triple(user, tickets, prefs.scheduleReminders)
            }.collect { (user, tickets, enabled) ->
                reconcile(appContext, workManager, user, tickets, enabled)
            }
        }
    }

    private suspend fun reconcile(
        context: Context,
        workManager: WorkManager,
        user: UserAccount?,
        tickets: List<DigitalTicket>,
        enabled: Boolean
    ) {
        if (user == null) {
            // Logout di proses ini. Saat aplikasi baru dibuka (belum ada akun), pengingat lama dibiarkan.
            if (lastOwnerId != null) cancelAll(workManager)
            lastOwnerId = null
            return
        }
        if (user.id != lastOwnerId) {
            cancelAll(workManager)
            lastOwnerId = user.id
        }

        val plans = planEventReminders(
            ownerId = user.id,
            tickets = tickets,
            nowMillis = System.currentTimeMillis(),
            enabled = enabled,
            alreadyReminded = ReminderLog.remindedTicketIds(context)
        )
        val planned = plans.associateBy { it.ticketId }

        (scheduled.keys - planned.keys).toList().forEach { ticketId ->
            workManager.cancelUniqueWork(reminderWorkName(ticketId))
            scheduled.remove(ticketId)
        }
        plans.forEach { plan ->
            if (scheduled[plan.ticketId] == plan.triggerAtMillis) return@forEach
            workManager.enqueueUniqueWork(
                reminderWorkName(plan.ticketId),
                ExistingWorkPolicy.REPLACE,
                EventReminderWorker.request(plan)
            )
            scheduled[plan.ticketId] = plan.triggerAtMillis
        }
    }

    private fun cancelAll(workManager: WorkManager) {
        workManager.cancelAllWorkByTag(EventReminderWorker.TAG)
        scheduled.clear()
    }
}
