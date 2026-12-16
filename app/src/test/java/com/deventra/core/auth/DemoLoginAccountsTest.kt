package com.deventra.core.auth

import com.deventra.data.model.UserRole
import com.deventra.data.repository.AuthResult
import com.deventra.data.repository.LocalSessionRepository
import com.deventra.feature.auth.AuthViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

class DemoLoginAccountsTest {

    @Before
    fun reset() = LocalSessionRepository.resetToSeed()

    @Test
    fun `tombol akun demo sama persis dengan tabel akun demo di README`() {
        val readme = listOf(File("../README.md"), File("README.md")).first { it.exists() }.readText()
        DemoLoginAccounts.all.forEach { account ->
            assertTrue(
                "${account.email} / ${account.password} tidak sesuai README",
                readme.contains("| `${account.email}` | `${account.password}` |")
            )
        }
        assertEquals(listOf(UserRole.PESERTA, UserRole.PANITIA, UserRole.ADMIN), DemoLoginAccounts.all.map { it.role })
    }

    @Test
    fun `setiap akun demo bisa masuk`() {
        DemoLoginAccounts.all.forEach { account ->
            assertTrue(account.email, LocalSessionRepository.login(account.email, account.password) is AuthResult.Success)
            LocalSessionRepository.logout()
        }
    }

    @Test
    fun `menekan tombol akun demo langsung masuk ke peran itu`() {
        val viewModel = AuthViewModel()
        var landing: UserRole? = null

        viewModel.loginWithDemoAccount(DemoLoginAccounts.admin) { _, role -> landing = role }

        assertEquals(UserRole.ADMIN, landing)
        assertEquals("usr-admin-01", LocalSessionRepository.currentUser.value?.id)
        // Sandi tidak tertinggal di form.
        assertEquals("", viewModel.loginState.value.password)
    }
}
