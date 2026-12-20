package com.deventra

import com.deventra.core.auth.DemoAccounts
import com.deventra.core.auth.RoleAccessManager
import com.deventra.data.model.AdminAuditActionType
import com.deventra.data.model.EventPublishStatus
import com.deventra.data.model.OrganizerVerificationStatus
import com.deventra.data.model.UserAccountStatus
import com.deventra.data.model.UserRole
import com.deventra.data.repository.AuthResult
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.ParticipantEventRepository
import com.deventra.feature.admin.categories.KategoriAcaraViewModel
import com.deventra.feature.admin.users.ManajemenPenggunaViewModel
import com.deventra.feature.admin.users.UserRoleFilter
import com.deventra.feature.admin.users.UserStatusFilter
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AdminStage5Test {

    @Before
    fun setup() {
        LocalSessionRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalOrganizerEventRepository.resetToSeed()
        LocalAdminRepository.resetToSeed()
        LocalSessionRepository.login(DemoAccounts.admin.email, "admin123")
    }

    @After
    fun tearDown() {
        LocalAdminRepository.resetToSeed()
        LocalOrganizerEventRepository.resetToSeed()
        ParticipantEventRepository.resetToSeed()
        LocalSessionRepository.resetToSeed()
    }

    @Test
    fun nonAdminUsersAreBlockedFromAllAdminActions() {
        listOf(DemoAccounts.peserta, DemoAccounts.panitiaTerverifikasi, null).forEach { caller ->
            assertFalse(RoleAccessManager.canAccessAdmin(caller))
            assertTrue(LocalAdminRepository.approveOrganizerVerification("ver-001", caller).isFailure)
            assertTrue(
                LocalAdminRepository.rejectOrganizerVerification("ver-001", "Alasan uji coba", caller).isFailure
            )
            assertTrue(LocalAdminRepository.approveEvent("evt-org-review-01", "", caller).isFailure)
            assertTrue(LocalAdminRepository.rejectEvent("evt-org-review-01", "Alasan uji coba", caller).isFailure)
            assertTrue(
                LocalAdminRepository.updateUserAccountStatus("usr-mhs-05", UserAccountStatus.NONAKTIF, caller).isFailure
            )
            assertTrue(LocalAdminRepository.updateUserOrganizerAccess("usr-mhs-05", true, caller).isFailure)
            assertTrue(LocalAdminRepository.addCategory("Kuliah Tamu", "Deskripsi", caller).isFailure)
        }
    }

    @Test
    fun approveOrganizerVerificationSyncsToSessionAndLogsAudit() {
        val admin = LocalSessionRepository.currentUser.value!!
        val beforeTarget = LocalSessionRepository.findUserById("usr-mhs-03")
        assertNotNull(beforeTarget)
        assertFalse(RoleAccessManager.canSwitchToOrganizerMode(beforeTarget))

        val result = LocalAdminRepository.approveOrganizerVerification("ver-001", admin)
        assertTrue(result.isSuccess)
        assertEquals(OrganizerVerificationStatus.TERVERIFIKASI, result.getOrNull()?.status)

        val updatedUser = LocalSessionRepository.findUserById("usr-mhs-03")
        assertEquals(OrganizerVerificationStatus.TERVERIFIKASI, updatedUser?.organizerStatus)
        assertEquals(UserRole.PANITIA, updatedUser?.role)
        assertTrue(RoleAccessManager.canSwitchToOrganizerMode(updatedUser))

        val latestAudit = LocalAdminRepository.auditLogs.value.firstOrNull()
        assertNotNull(latestAudit)
        assertEquals(AdminAuditActionType.VERIFIKASI_PANITIA, latestAudit?.actionType)
        assertEquals(admin.id, latestAudit?.adminId)
        assertEquals(admin.name, latestAudit?.adminName)
        assertTrue(latestAudit?.timestamp?.isNotBlank() == true)
    }

    @Test
    fun rejectOrganizerVerificationRequiresReasonAndUpdatesStatus() {
        val admin = LocalSessionRepository.currentUser.value!!
        assertTrue(LocalAdminRepository.rejectOrganizerVerification("ver-002", "   ", admin).isFailure)
        assertTrue(LocalAdminRepository.rejectOrganizerVerification("ver-002", "abc", admin).isFailure)

        val reason = "Surat tugas belum ditandatangani Pembina UKM."
        val result = LocalAdminRepository.rejectOrganizerVerification("ver-002", reason, admin)
        assertTrue(result.isSuccess)
        assertEquals(OrganizerVerificationStatus.DITOLAK, result.getOrNull()?.status)
        assertEquals(reason, result.getOrNull()?.rejectionReason)

        val updatedUser = LocalSessionRepository.findUserById("usr-mhs-04")
        assertEquals(OrganizerVerificationStatus.DITOLAK, updatedUser?.organizerStatus)
        assertFalse(RoleAccessManager.canSwitchToOrganizerMode(updatedUser))
    }

    @Test
    fun approvePendingEventSyncsToParticipantCatalogAndOrganizerView() {
        val admin = LocalSessionRepository.currentUser.value!!
        val targetId = "evt-org-review-01"
        assertNull(ParticipantEventRepository.events.value.firstOrNull { it.id == targetId })

        val result = LocalAdminRepository.approveEvent(
            eventId = targetId,
            notes = "Siap dipublikasikan ke mahasiswa UII.",
            admin = admin
        )
        assertTrue(result.isSuccess)
        assertEquals(EventPublishStatus.DIPUBLIKASIKAN, result.getOrNull()?.publishStatus)

        val inParticipant = ParticipantEventRepository.events.value.firstOrNull { it.id == targetId }
        assertNotNull(inParticipant)
        assertEquals(EventPublishStatus.DIPUBLIKASIKAN, inParticipant?.publishStatus)

        val inOrganizer = LocalOrganizerEventRepository
            .getEventsForOrganizer("usr-panitia-01")
            .firstOrNull { it.id == targetId }
        assertEquals(EventPublishStatus.DIPUBLIKASIKAN, inOrganizer?.publishStatus)

        val latestAudit = LocalAdminRepository.auditLogs.value.firstOrNull()
        assertEquals(AdminAuditActionType.MODERASI_ACARA, latestAudit?.actionType)
        assertTrue(latestAudit?.title?.contains("Simposium Keamanan Siber Kampus") == true)
    }

    @Test
    fun rejectPendingEventRequiresReasonAndSetsRejectedStatus() {
        val admin = LocalSessionRepository.currentUser.value!!
        val targetId = "evt-admin-review-02"
        assertTrue(LocalAdminRepository.rejectEvent(targetId, "", admin).isFailure)

        val reason = "Proposal teknis lomba dan susunan juri belum lengkap."
        val result = LocalAdminRepository.rejectEvent(targetId, reason, admin)
        assertTrue(result.isSuccess)
        assertEquals(EventPublishStatus.DITOLAK, result.getOrNull()?.publishStatus)
        assertEquals(reason, result.getOrNull()?.moderationNotes)

        assertNull(ParticipantEventRepository.events.value.firstOrNull { it.id == targetId })
        val inOrganizer = LocalOrganizerEventRepository.getEventById(targetId)
        assertEquals(EventPublishStatus.DITOLAK, inOrganizer?.publishStatus)
        assertEquals(reason, inOrganizer?.moderationNotes)
    }

    @Test
    fun submittedPesertaVerificationAppearsInAdminQueueAndSyncsBackOnApproval() {
        LocalSessionRepository.logout()
        LocalSessionRepository.login(DemoAccounts.peserta.email, "deventra123")
        val submittedUser = LocalSessionRepository.submitOrganizerVerification(
            organizationName = "Komunitas Android UII",
            position = "Ketua Umum",
            facultyUnit = "Fakultas Teknologi Industri",
            documentFileName = "SK_Android_UII.pdf",
            notes = "Pengelolaan workshop Compose mahasiswa."
        )
        assertNotNull(submittedUser)

        val queuedApp = LocalAdminRepository.verificationApplications.value.firstOrNull {
            it.userId == DemoAccounts.peserta.id
        }
        assertNotNull(queuedApp)
        assertEquals(OrganizerVerificationStatus.MENUNGGU, queuedApp?.status)

        LocalSessionRepository.login(DemoAccounts.admin.email, "admin123")
        val admin = LocalSessionRepository.currentUser.value!!
        val approveRes = LocalAdminRepository.approveOrganizerVerification(queuedApp!!.id, admin)
        assertTrue(approveRes.isSuccess)

        val refreshedPeserta = LocalSessionRepository.findUserById(DemoAccounts.peserta.id)
        assertEquals(OrganizerVerificationStatus.TERVERIFIKASI, refreshedPeserta?.organizerStatus)
        assertTrue(RoleAccessManager.canSwitchToOrganizerMode(refreshedPeserta))
    }

    @Test
    fun userManagementSearchFilterAndStatusSuspensionWorkCorrectly() {
        val admin = LocalSessionRepository.currentUser.value!!
        val viewModel = ManajemenPenggunaViewModel()

        viewModel.onSearchQueryChange("23523011")
        assertEquals(1, viewModel.uiState.value.users.size)
        assertEquals("Dimas Pratama", viewModel.uiState.value.users.first().name)

        viewModel.onSearchQueryChange("")
        assertTrue(viewModel.uiState.value.users.none { it.role == UserRole.ADMIN })

        viewModel.onRoleFilterSelected(UserRoleFilter.PANITIA_TERVERIFIKASI)
        assertTrue(viewModel.uiState.value.users.isNotEmpty())
        assertTrue(viewModel.uiState.value.users.none { it.role == UserRole.ADMIN })
        assertTrue(
            viewModel.uiState.value.users.all {
                it.role == UserRole.PANITIA || it.organizerStatus == OrganizerVerificationStatus.TERVERIFIKASI
            }
        )

        viewModel.onRoleFilterSelected(UserRoleFilter.SEMUA)
        viewModel.onStatusFilterSelected(UserStatusFilter.NONAKTIF)
        assertTrue(viewModel.uiState.value.users.any { it.id == "usr-mhs-06" })

        val dimas = LocalSessionRepository.findUserById("usr-mhs-05")!!
        viewModel.toggleUserStatus(dimas)
        assertEquals(UserAccountStatus.NONAKTIF, LocalSessionRepository.findUserById("usr-mhs-05")?.accountStatus)

        assertTrue(
            LocalSessionRepository.login("23523011@students.uii.ac.id", "deventra123") is AuthResult.Error
        )
        assertTrue(
            LocalAdminRepository.updateUserAccountStatus(admin.id, UserAccountStatus.NONAKTIF, admin).isFailure
        )
    }

    @Test
    fun categoryManagementAddEditDeactivateAndAuditLog() {
        val viewModel = KategoriAcaraViewModel()
        val initialCount = viewModel.uiState.value.totalCount

        viewModel.openAddDialog()
        viewModel.onNameInputChange("Seminar")
        viewModel.onDescriptionInputChange("Duplikat")
        viewModel.saveCategoryDialog()
        assertNotNull(viewModel.uiState.value.dialogError)

        viewModel.onNameInputChange("Kuliah Umum")
        viewModel.onDescriptionInputChange("Kuliah tamu tokoh nasional & alumni UII")
        viewModel.saveCategoryDialog()
        assertNull(viewModel.uiState.value.dialogError)
        assertEquals(initialCount + 1, viewModel.uiState.value.totalCount)

        val added = viewModel.uiState.value.categories.first { it.config.name == "Kuliah Umum" }.config
        viewModel.openEditDialog(added)
        viewModel.onNameInputChange("Kuliah Umum UII")
        viewModel.saveCategoryDialog()

        val edited = viewModel.uiState.value.categories.first { it.config.id == added.id }.config
        assertEquals("Kuliah Umum UII", edited.name)

        viewModel.toggleCategoryActive(edited, false)
        assertFalse(viewModel.uiState.value.categories.first { it.config.id == added.id }.config.isActive)

        val categoryAudits = LocalAdminRepository.auditLogs.value.filter {
            it.actionType == AdminAuditActionType.MANAJEMEN_KATEGORI
        }
        assertTrue(categoryAudits.size >= 3)
    }
}
