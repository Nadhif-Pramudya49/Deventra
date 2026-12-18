package com.deventra.feature.participant.profile

import com.deventra.R
import com.deventra.core.media.ProfilePhotoStorage
import com.deventra.data.model.OrganizerVerificationStatus
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.feature.shared.NotificationFilter
import com.deventra.feature.shared.NotifikasiViewModel
import com.deventra.feature.shared.SettingsViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ProfilAndSharedViewModelTest {

    @Before
    fun setup() {
        LocalSessionRepository.resetToSeed()
        LocalSessionRepository.login("21523001@students.uii.ac.id", "deventra123")
    }

    @Test
    fun editProfile_updatesCurrentUserInRepository() {
        val profilVm = ProfilViewModel()
        profilVm.prepareEditProfile()
        profilVm.onEditNameChange("Ahmad Fauzan, S.Kom.")
        profilVm.onEditPhoneChange("081299998888")
        profilVm.saveProfile()

        assertTrue(profilVm.editState.value.isSaved)
        assertEquals("Ahmad Fauzan, S.Kom.", LocalSessionRepository.currentUser.value?.name)
    }

    @Test
    fun editProfile_updatesAvatarUrlAndSupportsResetToDefault() {
        val profilVm = ProfilViewModel()
        profilVm.prepareEditProfile()

        val customUri = "file:///data/user/0/com.deventra/files/avatars/avatar_test.jpg"
        profilVm.onEditAvatarSelected(customUri)
        assertEquals(customUri, profilVm.editState.value.avatarUrl)
        assertTrue(profilVm.editState.value.avatarChanged)

        profilVm.saveProfile()
        assertTrue(profilVm.editState.value.isSaved)
        assertFalse(profilVm.editState.value.avatarChanged)
        assertEquals(customUri, LocalSessionRepository.currentUser.value?.avatarUrl)

        profilVm.onResetAvatar()
        profilVm.saveProfile()
        assertTrue(profilVm.editState.value.isSaved)
        assertNull(LocalSessionRepository.currentUser.value?.avatarUrl)
        assertEquals(R.drawable.avatar_ahmad_fauzan, LocalSessionRepository.currentUser.value?.localAvatarRes)
    }

    @Test
    fun profilePhotoStorage_sanitizesUserIdSafely() {
        val sanitized = ProfilePhotoStorage.sanitizeUserId("usr/a b@uii:1")
        assertFalse(sanitized.contains("/"))
        assertFalse(sanitized.contains(" "))
        assertTrue(sanitized.matches(Regex("^[A-Za-z0-9_-]+$")))
        assertEquals("user", ProfilePhotoStorage.sanitizeUserId(""))
    }

    @Test
    fun editProfile_changesFacultyAndStudyProgramTogether() {
        val profilVm = ProfilViewModel()
        profilVm.prepareEditProfile()
        assertEquals("Informatika", profilVm.editState.value.studyProgram)

        profilVm.onEditFacultyChange("Fakultas Teknik Desain Inovasi")
        profilVm.saveProfile()
        assertFalse(profilVm.editState.value.isSaved)
        assertNotNull(profilVm.editState.value.studyProgramError)

        profilVm.onEditStudyProgramChange("Arsitektur")
        profilVm.saveProfile()
        assertTrue(profilVm.editState.value.isSaved)
        val user = LocalSessionRepository.currentUser.value!!
        assertEquals("Fakultas Teknik Desain Inovasi", user.faculty)
        assertEquals("Arsitektur", user.studyProgram)
    }

    @Test
    fun submitOrganizerVerification_changesStatusToMenunggu() {
        val profilVm = ProfilViewModel()
        profilVm.prepareVerificationForm()
        profilVm.onVerificationOrgChange("HMIF UII")
        profilVm.onVerificationPositionChange("Ketua Panitia")
        profilVm.onVerificationFacultyChange("Fakultas Teknologi Industri")
        profilVm.submitVerification()

        assertTrue(profilVm.verificationState.value.isSubmitted)
        assertEquals(
            OrganizerVerificationStatus.MENUNGGU,
            LocalSessionRepository.currentUser.value?.organizerStatus
        )
    }

    @Test
    fun notificationCenter_markSingleAndMarkAllUpdatesUnreadCount() {
        val notifVm = NotifikasiViewModel()
        val initialUnread = notifVm.uiState.value.unreadCount
        assertTrue(initialUnread > 0)

        notifVm.selectFilter(NotificationFilter.BELUM_DIBACA)
        val firstUnreadId = notifVm.uiState.value.notifications.first().id
        notifVm.markRead(firstUnreadId)
        assertEquals(initialUnread - 1, notifVm.uiState.value.unreadCount)

        notifVm.markAllRead()
        assertEquals(0, notifVm.uiState.value.unreadCount)
    }

    @Test
    fun settingsAndHelp_validateAndSaveChanges() {
        val settingsVm = SettingsViewModel()
        settingsVm.updateNotifPrefs { it.copy(campusAnnouncements = true) }
        settingsVm.saveNotifPrefs()
        assertTrue(settingsVm.notifSettingsState.value.isSaved)
        assertTrue(LocalSessionRepository.notificationPrefs.value.campusAnnouncements)

        settingsVm.updatePrivacyPrefs { it.copy(showInAttendeeList = false) }
        assertFalse(LocalSessionRepository.privacyPrefs.value.showInAttendeeList)

        settingsVm.onHelpSubjectChange("Kendala Tiket")
        settingsVm.onHelpMessageChange("Kode QR belum tampil pada menu tiket.")
        settingsVm.submitHelpRequest()
        assertTrue(settingsVm.helpState.value.isSubmitted)
    }
}
