package com.deventra.data.remote

import com.deventra.data.model.ActivityHistoryItem
import com.deventra.data.model.AdminAuditLog
import com.deventra.data.model.AttendanceRecord
import com.deventra.data.model.CertificateItem
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.EventCategoryConfig
import com.deventra.data.model.EventItem
import com.deventra.data.model.NotificationItem
import com.deventra.data.model.NotificationPreferences
import com.deventra.data.model.OfficialAccountRequest
import com.deventra.data.model.OfficialOrganization
import com.deventra.data.model.OrganizationAdminTenure
import com.deventra.data.model.OrganizerActivityItem
import com.deventra.data.model.OrganizerVerificationApplication
import com.deventra.data.model.OrganizerVerificationRequest
import com.deventra.data.model.PrivacyPreferences
import com.deventra.data.model.UserAccount
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizationRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Satu tabel Supabase beserta sumber datanya di aplikasi. [changes] berbunyi setiap kali datanya
 * berubah; [current] membaca isi terkini; [replace] mengganti isi aplikasi dengan data server.
 */
class SyncTable<T>(
    val name: String,
    val keyColumn: String,
    /** Kolom tabel di server beserta tipe PostgreSQL-nya (dicek terhadap supabase/schema.sql). */
    val columns: List<Pair<String, String>>,
    val changes: Flow<Unit>,
    private val current: () -> List<T>,
    private val keyOf: (T) -> String,
    private val toRow: (T) -> JsonObject,
    private val fromRow: (JsonObject) -> T,
    private val replace: (List<T>) -> Unit,
    /** Kolom yang nilainya dihitung server (trigger); aplikasi hanya mengirimnya untuk baris baru. */
    val serverManagedColumns: Set<String> = emptySet()
) {
    /** Isi terkini sebagai baris server, dikunci dengan nilai [keyColumn]. */
    fun currentRows(): Map<String, JsonObject> =
        current().associate { keyOf(it) to toRow(it) }

    /**
     * Baris yang tidak bisa dibaca (mis. diedit manual di dashboard Supabase dengan nilai tak dikenal)
     * dilewati, agar satu baris rusak tidak menggagalkan seluruh pemuatan dan login.
     */
    fun replaceFromRows(rows: List<JsonObject>) = replace(rows.mapNotNull(::decodeOrNull))

    private fun decodeOrNull(row: JsonObject): T? = try {
        fromRow(row)
    } catch (unreadable: SerializationException) {
        null
    } catch (unreadable: IllegalArgumentException) {
        null
    }

    fun keyOfRow(row: JsonObject): String = row.getValue(keyColumn).jsonPrimitive.content
}

object SyncTables {

    private fun StateFlow<*>.asChanges(): Flow<Unit> = map { }

    private fun <T> idTable(
        name: String,
        serializer: KSerializer<T>,
        source: StateFlow<List<T>>,
        id: (T) -> String,
        replace: (List<T>) -> Unit
    ) = SyncTable(
        name = name,
        keyColumn = "id",
        columns = RemoteRows.columnsOf(serializer.descriptor),
        changes = source.asChanges(),
        current = { source.value },
        keyOf = id,
        toRow = { RemoteRows.encode(serializer, it) },
        fromRow = { RemoteRows.decode(serializer, it) },
        replace = replace
    )

    private fun <T> perUserTable(
        name: String,
        serializer: KSerializer<T>,
        source: StateFlow<Map<String, T>>,
        replace: (Map<String, T>) -> Unit
    ) = SyncTable(
        name = name,
        keyColumn = "user_id",
        columns = listOf("user_id" to "text") + RemoteRows.columnsOf(serializer.descriptor),
        changes = source.asChanges(),
        current = { source.value.toList() },
        keyOf = { it.first },
        toRow = { (userId, value) -> RemoteRows.encodeKeyed("user_id", userId, serializer, value) },
        fromRow = { RemoteRows.decodeKeyed("user_id", serializer, it) },
        replace = { replace(it.toMap()) }
    )

    /** Satu tabel `events` untuk acara kelola panitia dan katalog peserta (lihat [EventsMerge]). */
    private fun eventsTable() = SyncTable(
        name = "events",
        keyColumn = "id",
        columns = RemoteRows.columnsOf(EventItem.serializer().descriptor),
        changes = merge(
            LocalOrganizerEventRepository.managedEvents.asChanges(),
            ParticipantEventRepository.events.asChanges()
        ),
        current = {
            EventsMerge.merged(
                LocalOrganizerEventRepository.managedEvents.value,
                ParticipantEventRepository.events.value
            )
        },
        keyOf = EventItem::id,
        toRow = { RemoteRows.encode(EventItem.serializer(), it) },
        fromRow = { RemoteRows.decode(EventItem.serializer(), it) },
        replace = { all ->
            val (managed, catalog) = EventsMerge.split(all)
            LocalOrganizerEventRepository.replaceManagedEvents(managed)
            ParticipantEventRepository.replaceEvents(catalog)
        },
        // Dihitung trigger tickets_registered_count, agar pendaftaran dari beberapa HP tidak saling menimpa.
        serverManagedColumns = setOf("registered_count")
    )

    /** Urutan tetap: akun dan acara lebih dulu, data turunan sesudahnya. */
    fun all(): List<SyncTable<*>> = listOf(
        idTable("profiles", UserAccount.serializer(), LocalSessionRepository.allUsers, UserAccount::id,
            LocalSessionRepository::replaceUsers),
        idTable("event_categories", EventCategoryConfig.serializer(), LocalAdminRepository.categories,
            EventCategoryConfig::id, LocalAdminRepository::replaceCategories),
        eventsTable(),
        idTable("tickets", DigitalTicket.serializer(), ParticipantEventRepository.tickets, DigitalTicket::id,
            ParticipantEventRepository::replaceTickets),
        idTable("attendance_records", AttendanceRecord.serializer(),
            LocalOrganizerEventRepository.attendanceRecords, AttendanceRecord::id,
            LocalOrganizerEventRepository::replaceAttendanceRecords),
        idTable("certificates", CertificateItem.serializer(), ParticipantEventRepository.certificates,
            CertificateItem::id, ParticipantEventRepository::replaceCertificates),
        idTable("activity_history", ActivityHistoryItem.serializer(), ParticipantEventRepository.activityHistory,
            ActivityHistoryItem::id, ParticipantEventRepository::replaceActivityHistory),
        idTable("organizer_activities", OrganizerActivityItem.serializer(),
            LocalOrganizerEventRepository.recentActivities, OrganizerActivityItem::id,
            LocalOrganizerEventRepository::replaceRecentActivities),
        idTable("notifications", NotificationItem.serializer(), LocalSessionRepository.notifications,
            NotificationItem::id, LocalSessionRepository::replaceNotifications),
        perUserTable("notification_prefs", NotificationPreferences.serializer(),
            LocalSessionRepository.notificationPrefsByUserState, LocalSessionRepository::replaceNotificationPrefs),
        perUserTable("privacy_prefs", PrivacyPreferences.serializer(),
            LocalSessionRepository.privacyPrefsByUserState, LocalSessionRepository::replacePrivacyPrefs),
        perUserTable("verification_requests", OrganizerVerificationRequest.serializer(),
            LocalSessionRepository.verificationRequests, LocalSessionRepository::replaceVerificationRequests),
        idTable("verification_applications", OrganizerVerificationApplication.serializer(),
            LocalAdminRepository.verificationApplications, OrganizerVerificationApplication::id,
            LocalAdminRepository::replaceVerificationApplications),
        idTable("admin_audit_logs", AdminAuditLog.serializer(), LocalAdminRepository.auditLogs,
            AdminAuditLog::id, LocalAdminRepository::replaceAuditLogs),
        idTable("official_organizations", OfficialOrganization.serializer(),
            LocalOrganizationRepository.organizations, OfficialOrganization::id,
            LocalOrganizationRepository::replaceOrganizations),
        idTable("organization_admin_tenures", OrganizationAdminTenure.serializer(),
            LocalOrganizationRepository.tenures, OrganizationAdminTenure::id,
            LocalOrganizationRepository::replaceTenures),
        idTable("official_account_requests", OfficialAccountRequest.serializer(),
            LocalOrganizationRepository.requests, OfficialAccountRequest::id,
            LocalOrganizationRepository::replaceRequests)
    )
}
