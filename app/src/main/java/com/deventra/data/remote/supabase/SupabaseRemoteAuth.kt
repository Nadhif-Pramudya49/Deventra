package com.deventra.data.remote.supabase

import com.deventra.data.remote.RemoteAuth
import com.deventra.data.remote.RemoteAuthResult
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.exceptions.RestException

/**
 * Supabase Auth (email + sandi). Penolakan server (sandi salah, email sudah terdaftar) menjadi
 * [RemoteAuthResult.Failure]; galat jaringan dilempar dan ditangani OnlineSession.
 * Sesi disimpan otomatis oleh supabase-kt di perangkat.
 */
class SupabaseRemoteAuth(private val client: SupabaseClient) : RemoteAuth {

    override suspend fun signIn(email: String, password: String): RemoteAuthResult = rejectedAsFailure {
        client.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
        RemoteAuthResult.Success(email)
    }

    override suspend fun signUp(email: String, password: String): RemoteAuthResult = rejectedAsFailure {
        client.auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
        // "Confirm email" dimatikan di proyek demo, jadi pendaftaran langsung menghasilkan sesi.
        if (client.auth.currentSessionOrNull() == null) {
            RemoteAuthResult.Failure("Pendaftaran butuh konfirmasi email: matikan \"Confirm email\" di Supabase.")
        } else {
            RemoteAuthResult.Success(email)
        }
    }

    override suspend fun signOut() {
        client.auth.signOut()
    }

    override suspend fun updatePassword(newPassword: String): RemoteAuthResult = rejectedAsFailure {
        val user = client.auth.updateUser { password = newPassword }
        RemoteAuthResult.Success(user.email.orEmpty())
    }

    override suspend fun sendPasswordReset(email: String): Boolean = try {
        client.auth.resetPasswordForEmail(email)
        true
    } catch (rejected: RestException) {
        false
    }

    override suspend fun restoredSessionEmail(): String? {
        client.auth.awaitInitialization()
        return client.auth.currentSessionOrNull()?.user?.email
    }

    override fun hasActiveSession(): Boolean = client.auth.currentSessionOrNull() != null

    private inline fun rejectedAsFailure(block: () -> RemoteAuthResult): RemoteAuthResult = try {
        block()
    } catch (rejected: RestException) {
        // Kode + uraian (mis. "weak_password Password should be…") agar pesan bisa dipetakan.
        RemoteAuthResult.Failure(listOfNotNull(rejected.error, rejected.description).joinToString(" "))
    }
}
