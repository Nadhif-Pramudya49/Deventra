package com.deventra.core.config

import com.deventra.BuildConfig

/**
 * Konfigurasi lingkungan aplikasi yang memisahkan mode demo akademik lokal
 * dari konfigurasi produksi saat terhubung ke backend Deventra.
 */
data class EnvironmentSettings(
    val isDemoModeEnabled: Boolean,
    val allowDemoQuickLogin: Boolean,
    val apiBaseUrl: String
)

object AppEnvironmentConfig {
    private val defaultSettings = EnvironmentSettings(
        isDemoModeEnabled = BuildConfig.DEBUG,
        allowDemoQuickLogin = BuildConfig.DEBUG,
        apiBaseUrl = if (BuildConfig.DEBUG) {
            "https://staging-api.deventra.uii.ac.id/v1/"
        } else {
            "https://api.deventra.uii.ac.id/v1/"
        }
    )

    @Volatile
    var current: EnvironmentSettings = defaultSettings
        private set

    val isDemoModeEnabled: Boolean
        get() = current.isDemoModeEnabled

    val allowDemoQuickLogin: Boolean
        get() = current.allowDemoQuickLogin

    fun setForTest(settings: EnvironmentSettings) {
        current = settings
    }

    fun resetToDefault() {
        current = defaultSettings
    }
}
