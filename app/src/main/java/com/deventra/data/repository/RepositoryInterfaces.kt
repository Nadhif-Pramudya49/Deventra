package com.deventra.data.repository

import com.deventra.core.auth.AuthSessionToken
import com.deventra.data.model.ActivityHistoryItem
import com.deventra.data.model.CertificateItem
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.EventItem
import com.deventra.data.model.NotificationItem
import com.deventra.data.model.NotificationPreferences
import com.deventra.data.model.OrganizerVerificationRequest
import com.deventra.data.model.PrivacyPreferences
import com.deventra.data.model.UserAccount
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Abstraksi repository autentikasi, sesi, token, profil, dan preferensi pengguna
 * untuk memudahkan transisi dari simulasi lokal ke API autentikasi produksi.
 */
interface SessionRepository {
    val currentUser: StateFlow<UserAccount?>
    val currentToken: StateFlow<AuthSessionToken?>
    val accountChanges: Flow<String?>
    val allUsers: StateFlow<List<UserAccount>>
    val notifications: StateFlow<List<NotificationItem>>
    val notificationPrefs: StateFlow<NotificationPreferences>
    val privacyPrefs: StateFlow<PrivacyPreferences>
    val verificationRequests: StateFlow<Map<String, OrganizerVerificationRequest>>

    fun login(email: String, password: String): AuthResult
    fun register(
        name: String,
        nim: String,
        email: String,
        password: String,
        faculty: String,
        studyProgram: String,
        phoneNumber: String
    ): AuthResult
    fun requestPasswordReset(email: String): Boolean
    fun updateProfile(
        name: String,
        faculty: String,
        studyProgram: String,
        phoneNumber: String,
        bio: String,
        avatarUrl: String? = null,
        updateAvatar: Boolean = false
    ): UserAccount?
    fun changePassword(oldPassword: String, newPassword: String): AuthResult
    fun submitOrganizerVerification(
        organizationName: String,
        position: String,
        facultyUnit: String,
        documentFileName: String,
        notes: String
    ): UserAccount?

    fun findUserById(userId: String): UserAccount?
    fun markNotificationRead(id: String)
    fun markAllNotificationsRead()
    fun updateNotificationPrefs(prefs: NotificationPreferences)
    fun updatePrivacyPrefs(prefs: PrivacyPreferences)
    fun logout()
}

/**
 * Abstraksi repository katalog acara, pendaftaran peserta, tiket QR, riwayat aktivitas,
 * dan sertifikat untuk memudahkan integrasi REST/GraphQL backend Deventra.
 */
interface ParticipantRepository {
    val events: StateFlow<List<EventItem>>
    val tickets: StateFlow<List<DigitalTicket>>
    val activityHistory: StateFlow<List<ActivityHistoryItem>>
    val certificates: StateFlow<List<CertificateItem>>

    fun getEventById(eventId: String): EventItem?
    fun getTicketById(ticketId: String): DigitalTicket?
    fun findOwnedTicket(ticketId: String, participantId: String?): DigitalTicket?
    fun findTicketByQrPayload(qrPayload: String): DigitalTicket?
    fun findTicketByQrOrCode(rawInput: String): DigitalTicket?
    fun getTicketsForEvent(eventId: String): List<DigitalTicket>
    fun getCertificatesOwnedBy(participantId: String?): List<CertificateItem>
    fun findOwnedCertificate(certificateId: String, participantId: String?): CertificateItem?
    fun findActiveTicketForEvent(eventId: String, participantId: String): DigitalTicket?

    fun registerForEvent(
        eventId: String,
        user: UserAccount,
        nowMillis: Long = System.currentTimeMillis()
    ): RegistrationResult

    fun cancelTicket(ticketId: String, participantId: String?): Boolean

    fun updateCertificateSavedFile(
        certificateId: String,
        participantId: String?,
        savedUri: String,
        displayPath: String
    ): CertificateItem?
}
