package com.deventra.core.di

import com.deventra.core.auth.SessionTokenStore
import com.deventra.core.config.AppEnvironmentConfig
import com.deventra.data.local.preferences.InMemoryUiPreferences
import com.deventra.data.local.preferences.UiPreferencesStore
import com.deventra.data.repository.AdminRepository
import com.deventra.data.repository.LocalAdminRepository
import com.deventra.data.repository.LocalOrganizerEventRepository
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.data.repository.OrganizerEventRepository
import com.deventra.data.repository.ParticipantEventRepository
import com.deventra.data.repository.ParticipantRepository
import com.deventra.data.repository.SessionRepository

/**
 * Service Locator ringan untuk memisahkan ketergantungan ViewModel dari implementasi
 * repository lokal, sehingga implementasi HTTP/Retrofit/Room dapat disuntikkan saat integrasi backend
 * maupun di-mock saat unit testing.
 */
object DeventraServiceLocator {

    @Volatile
    var tokenStore: SessionTokenStore = LocalSessionRepository.tokenStore
        private set

    @Volatile
    var sessionRepository: SessionRepository = LocalSessionRepository
        private set

    @Volatile
    var participantRepository: ParticipantRepository = ParticipantEventRepository
        private set

    @Volatile
    var organizerRepository: OrganizerEventRepository = LocalOrganizerEventRepository
        private set

    @Volatile
    var adminRepository: AdminRepository = LocalAdminRepository
        private set

    /** Preferensi tampilan; versi DataStore dipasang di MainActivity lewat [installUiPreferences]. */
    @Volatile
    var uiPreferences: UiPreferencesStore = InMemoryUiPreferences()
        private set

    val environmentConfig: AppEnvironmentConfig = AppEnvironmentConfig

    fun installUiPreferences(store: UiPreferencesStore) {
        uiPreferences = store
    }

    fun overrideRepositoriesForTest(
        sessionRepository: SessionRepository = this.sessionRepository,
        participantRepository: ParticipantRepository = this.participantRepository,
        organizerRepository: OrganizerEventRepository = this.organizerRepository,
        adminRepository: AdminRepository = this.adminRepository,
        tokenStore: SessionTokenStore = this.tokenStore
    ) {
        this.sessionRepository = sessionRepository
        this.participantRepository = participantRepository
        this.organizerRepository = organizerRepository
        this.adminRepository = adminRepository
        this.tokenStore = tokenStore
    }

    fun resetToDefaults() {
        tokenStore = LocalSessionRepository.tokenStore
        sessionRepository = LocalSessionRepository
        participantRepository = ParticipantEventRepository
        organizerRepository = LocalOrganizerEventRepository
        adminRepository = LocalAdminRepository
        uiPreferences = InMemoryUiPreferences()
        AppEnvironmentConfig.resetToDefault()
    }
}
