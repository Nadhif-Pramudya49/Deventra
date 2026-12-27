package com.deventra.core.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.deventra.MainActivity
import com.deventra.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Notifikasi sistem Deventra (M23): muncul di status bar HP, juga saat aplikasi ditutup.
 *
 * Berbeda dengan Pusat Notifikasi di dalam aplikasi, notifikasi ini butuh:
 * - channel notifikasi (Android 8+), supaya pengguna bisa mengatur jenisnya di Pengaturan HP;
 * - izin `POST_NOTIFICATIONS` (Android 13+), yang diminta saat pendaftaran acara berhasil.
 */
object DeventraNotifications {

    const val CHANNEL_EVENT_REMINDER = "event_reminder"
    const val EXTRA_TICKET_ID = "com.deventra.extra.TICKET_ID"

    /** ID tiket dari notifikasi yang diketuk; NavHost membuka Detail Tiket lalu mengosongkannya. */
    private val _pendingTicketId = MutableStateFlow<String?>(null)
    val pendingTicketId: StateFlow<String?> = _pendingTicketId.asStateFlow()

    /** Membuat channel "Pengingat acara" (aman dipanggil berulang kali). */
    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_EVENT_REMINDER,
            "Pengingat acara",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Pengingat 1 jam sebelum acara yang Anda daftarkan dimulai."
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    /** True bila Android 13+ dan izin notifikasi belum diberikan (perlu ditanyakan ke pengguna). */
    fun needsPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED

    /** Notifikasi hanya boleh dikirim bila izin ada dan pengguna tidak mematikannya di Pengaturan HP. */
    fun canPost(context: Context): Boolean =
        !needsPermission(context) && NotificationManagerCompat.from(context).areNotificationsEnabled()

    /**
     * Menampilkan pengingat acara. Mengetuknya membuka aplikasi langsung ke Detail Tiket.
     * Mengembalikan false bila notifikasi tidak boleh ditampilkan (izin ditolak).
     */
    @SuppressLint("MissingPermission") // izin sudah diperiksa lewat canPost()
    fun showEventReminder(
        context: Context,
        ticketId: String,
        eventTitle: String,
        eventDateTime: String,
        eventLocation: String
    ): Boolean {
        if (!canPost(context)) return false
        createChannels(context)
        val openTicket = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_TICKET_ID, ticketId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            ticketId.hashCode(),
            openTicket,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_EVENT_REMINDER)
            .setSmallIcon(R.drawable.ic_deventra_monochrome)
            .setContentTitle("Acara Anda segera dimulai")
            .setContentText(eventTitle)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$eventTitle\n$eventDateTime\n$eventLocation"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(ticketId.hashCode(), notification)
        return true
    }

    /** Dipanggil MainActivity saat dibuka dari notifikasi. */
    fun handleIntent(intent: Intent?) {
        val ticketId = intent?.getStringExtra(EXTRA_TICKET_ID) ?: return
        intent.removeExtra(EXTRA_TICKET_ID)
        _pendingTicketId.value = ticketId
    }

    fun consumePendingTicket() {
        _pendingTicketId.value = null
    }
}
