package com.deventra.core.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

/**
 * Worker WorkManager (M23) yang menampilkan pengingat acara.
 *
 * WorkManager menyimpan jadwal ini di database miliknya sendiri, sehingga pengingat tetap muncul
 * walau aplikasi sudah ditutup atau HP dinyalakan ulang. Semua data yang dibutuhkan dibawa lewat
 * `inputData`, karena saat Worker berjalan, data di memori aplikasi bisa saja sudah hilang.
 */
class EventReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val ticketId = inputData.getString(KEY_TICKET_ID) ?: return Result.failure()
        DeventraNotifications.showEventReminder(
            context = applicationContext,
            ticketId = ticketId,
            eventTitle = inputData.getString(KEY_TITLE).orEmpty(),
            eventDateTime = inputData.getString(KEY_DATE_TIME).orEmpty(),
            eventLocation = inputData.getString(KEY_LOCATION).orEmpty()
        )
        // Dicatat walau izin ditolak: waktunya sudah lewat, jangan dijadwalkan ulang.
        ReminderLog.markReminded(applicationContext, ticketId)
        return Result.success()
    }

    companion object {
        const val TAG = "event-reminder"
        private const val KEY_TICKET_ID = "ticket_id"
        private const val KEY_TITLE = "event_title"
        private const val KEY_DATE_TIME = "event_date_time"
        private const val KEY_LOCATION = "event_location"

        /** Membuat permintaan kerja sekali jalan yang menunggu [ReminderPlan.delayMillis] dulu. */
        fun request(plan: ReminderPlan): OneTimeWorkRequest =
            OneTimeWorkRequestBuilder<EventReminderWorker>()
                .setInitialDelay(plan.delayMillis, TimeUnit.MILLISECONDS)
                .setInputData(
                    workDataOf(
                        KEY_TICKET_ID to plan.ticketId,
                        KEY_TITLE to plan.eventTitle,
                        KEY_DATE_TIME to plan.eventDateTime,
                        KEY_LOCATION to plan.eventLocation
                    )
                )
                .addTag(TAG)
                .build()
    }
}
