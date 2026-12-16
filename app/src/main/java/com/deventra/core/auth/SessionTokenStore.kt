package com.deventra.core.auth

import com.deventra.data.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * Representasi token sesi autentikasi (access + refresh) yang disiapkan untuk
 * integrasi JWT / OAuth2 backend Deventra.
 */
data class AuthSessionToken(
    val userId: String,
    val role: UserRole,
    val accessToken: String,
    val refreshToken: String,
    val issuedAtEpochMillis: Long,
    val expiresAtEpochMillis: Long
) {
    fun isExpired(nowMillis: Long = System.currentTimeMillis()): Boolean =
        nowMillis >= expiresAtEpochMillis
}

/** Abstraksi penyimpanan token sesi sehingga dapat diganti ke EncryptedSharedPreferences / DataStore. */
interface SessionTokenStore {
    val currentToken: StateFlow<AuthSessionToken?>
    fun saveToken(token: AuthSessionToken)
    fun issueLocalToken(
        userId: String,
        role: UserRole,
        nowMillis: Long = System.currentTimeMillis()
    ): AuthSessionToken
    fun clear()
}

/** Implementasi in-memory untuk lingkungan simulasi lokal & unit test JVM. */
class InMemorySessionTokenStore : SessionTokenStore {
    private val _currentToken = MutableStateFlow<AuthSessionToken?>(null)
    override val currentToken: StateFlow<AuthSessionToken?> = _currentToken.asStateFlow()

    override fun saveToken(token: AuthSessionToken) {
        _currentToken.value = token
    }

    override fun issueLocalToken(
        userId: String,
        role: UserRole,
        nowMillis: Long
    ): AuthSessionToken {
        val token = AuthSessionToken(
            userId = userId,
            role = role,
            accessToken = "dvtr-local-${UUID.randomUUID()}",
            refreshToken = "dvtr-refresh-${UUID.randomUUID()}",
            issuedAtEpochMillis = nowMillis,
            expiresAtEpochMillis = nowMillis + DEFAULT_SESSION_TTL_MILLIS
        )
        _currentToken.value = token
        return token
    }

    override fun clear() {
        _currentToken.value = null
    }

    private companion object {
        const val DEFAULT_SESSION_TTL_MILLIS = 12L * 60L * 60L * 1000L
    }
}
