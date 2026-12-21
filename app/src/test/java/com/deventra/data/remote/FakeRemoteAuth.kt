package com.deventra.data.remote

/** Supabase Auth tiruan: akun email → sandi, satu sesi aktif, dan log urutan panggilan. */
class FakeRemoteAuth(
    accounts: Map<String, String> = emptyMap(),
    val log: MutableList<String> = mutableListOf()
) : RemoteAuth {
    val accounts = accounts.toMutableMap()
    var sessionEmail: String? = null
    var persistedSession: String? = null
    /** Bila diisi, signUp ditolak dengan pesan ini (mis. sandi lemah, rate limit). */
    var signUpRejection: String? = null

    override suspend fun signIn(email: String, password: String): RemoteAuthResult {
        log += "signIn:$email"
        if (accounts[email.lowercase()] != password) return RemoteAuthResult.Failure("Invalid login credentials")
        sessionEmail = email.lowercase()
        persistedSession = sessionEmail
        return RemoteAuthResult.Success(email.lowercase())
    }

    override suspend fun signUp(email: String, password: String): RemoteAuthResult {
        log += "signUp:$email"
        signUpRejection?.let { return RemoteAuthResult.Failure(it) }
        if (accounts.containsKey(email.lowercase())) return RemoteAuthResult.Failure("User already registered")
        accounts[email.lowercase()] = password
        sessionEmail = email.lowercase()
        persistedSession = sessionEmail
        return RemoteAuthResult.Success(email.lowercase())
    }

    override suspend fun signOut() {
        log += "signOut"
        sessionEmail = null
        persistedSession = null
    }

    override suspend fun updatePassword(newPassword: String): RemoteAuthResult {
        log += "updatePassword"
        val email = sessionEmail ?: return RemoteAuthResult.Failure("Not signed in")
        accounts[email] = newPassword
        return RemoteAuthResult.Success(email)
    }

    override suspend fun sendPasswordReset(email: String): Boolean {
        log += "reset:$email"
        return true
    }

    override suspend fun restoredSessionEmail(): String? = persistedSession.also { sessionEmail = it }

    override fun hasActiveSession(): Boolean = sessionEmail != null
}
