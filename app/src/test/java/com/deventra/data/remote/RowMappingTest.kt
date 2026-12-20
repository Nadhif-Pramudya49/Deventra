package com.deventra.data.remote

import com.deventra.R
import com.deventra.core.auth.DemoAccounts
import com.deventra.data.model.AdminAuditLog
import com.deventra.data.model.AttendanceRecord
import com.deventra.data.model.CertificateItem
import com.deventra.data.model.DemoEventRepository
import com.deventra.data.model.DigitalTicket
import com.deventra.data.model.EventCategoryConfig
import com.deventra.data.model.EventItem
import com.deventra.data.model.NotificationItem
import com.deventra.data.model.NotificationPreferences
import com.deventra.data.model.OrganizerActivityItem
import com.deventra.data.model.OrganizerVerificationApplication
import com.deventra.data.model.OrganizerVerificationRequest
import com.deventra.data.model.UserAccount
import com.deventra.data.model.ActivityHistoryItem
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class RowMappingTest {

    @Before
    fun reset() {
        LocalSessionRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalOrganizerEventRepository.resetToSeed()
        LocalAdminRepository.resetToSeed()
    }

    private fun <T> assertRoundTrip(serializer: KSerializer<T>, items: List<T>) {
        check(items.isNotEmpty()) { "seed kosong untuk ${serializer.descriptor.serialName}" }
        items.forEach { item ->
            assertEquals(item, RemoteRows.decode(serializer, RemoteRows.encode(serializer, item)))
        }
    }

    @Test
    fun `seluruh data seed bolak-balik tanpa berubah`() {
        assertRoundTrip(UserAccount.serializer(), LocalSessionRepository.allUsers.value)
        assertRoundTrip(EventItem.serializer(), DemoEventRepository.allOrganizerSeedEvents)
        assertRoundTrip(DigitalTicket.serializer(), ParticipantEventRepository.tickets.value)
        assertRoundTrip(ActivityHistoryItem.serializer(), ParticipantEventRepository.activityHistory.value)
        assertRoundTrip(CertificateItem.serializer(), ParticipantEventRepository.certificates.value)
        assertRoundTrip(AttendanceRecord.serializer(), LocalOrganizerEventRepository.attendanceRecords.value)
        assertRoundTrip(OrganizerActivityItem.serializer(), LocalOrganizerEventRepository.recentActivities.value)
        assertRoundTrip(NotificationItem.serializer(), LocalSessionRepository.notifications.value)
        assertRoundTrip(
            OrganizerVerificationApplication.serializer(),
            LocalAdminRepository.verificationApplications.value
        )
        assertRoundTrip(EventCategoryConfig.serializer(), LocalAdminRepository.categories.value)
        assertRoundTrip(AdminAuditLog.serializer(), LocalAdminRepository.auditLogs.value)
    }

    @Test
    fun `kolom memakai snake_case dan gambar disimpan sebagai nama drawable`() {
        val popular = DemoEventRepository.findById("evt-popular-01")!!
        val row = RemoteRows.encode(EventItem.serializer(), popular)

        assertEquals(JsonPrimitive(popular.registeredCount), row["registered_count"])
        assertEquals("uii_fti_depan", row["local_image_res"]!!.jsonPrimitive.content)
        assertEquals("DIPUBLIKASIKAN", row["publish_status"]!!.jsonPrimitive.content)
    }

    @Test
    fun `nama drawable tak dikenal memakai gambar cadangan`() {
        val row = RemoteRows.encode(EventItem.serializer(), DemoEventRepository.featuredEvent).toMutableMap()
        row["local_image_res"] = JsonPrimitive("gambar_yang_sudah_dihapus")
        val decoded = RemoteRows.decode(EventItem.serializer(), kotlinx.serialization.json.JsonObject(row))
        assertEquals(R.drawable.uii_ulil_albab_depan, decoded.localImageRes)

        // Nama lama foto yang dulu tersimpan ganda tetap terbaca sebagai foto yang sama.
        row["local_image_res"] = JsonPrimitive("event_workshop_ai")
        assertEquals(R.drawable.uii_fti_depan, RemoteRows.decode(EventItem.serializer(), kotlinx.serialization.json.JsonObject(row)).localImageRes)

        val noAvatar = DemoAccounts.admin.copy(localAvatarRes = 0)
        assertEquals(noAvatar, RemoteRows.decode(UserAccount.serializer(), RemoteRows.encode(UserAccount.serializer(), noAvatar)))
    }

    @Test
    fun `baris berkunci menyimpan id pemilik bersama datanya`() {
        val prefs = NotificationPreferences(newEvents = false, campusAnnouncements = true)
        val row = RemoteRows.encodeKeyed("user_id", "usr-peserta-01", NotificationPreferences.serializer(), prefs)

        assertEquals("usr-peserta-01", row["user_id"]!!.jsonPrimitive.content)
        assertEquals("usr-peserta-01" to prefs, RemoteRows.decodeKeyed("user_id", NotificationPreferences.serializer(), row))

        val request = OrganizerVerificationRequest("HMIF", "Ketua", "FTI", "SK.pdf", "-", "16 Des 2026")
        val requestRow = RemoteRows.encodeKeyed("user_id", "usr-mhs-03", OrganizerVerificationRequest.serializer(), request)
        assertEquals("usr-mhs-03" to request, RemoteRows.decodeKeyed("user_id", OrganizerVerificationRequest.serializer(), requestRow))
    }

    @Test
    fun `kolom tambahan dari server diabaikan`() {
        val row = RemoteRows.encode(AttendanceRecord.serializer(), LocalOrganizerEventRepository.attendanceRecords.value.first())
        val withServerColumns = kotlinx.serialization.json.JsonObject(row + ("updated_at" to JsonPrimitive("2026-12-16T03:00:00Z")))
        assertEquals(
            LocalOrganizerEventRepository.attendanceRecords.value.first(),
            RemoteRows.decode(AttendanceRecord.serializer(), withServerColumns)
        )
    }
}
