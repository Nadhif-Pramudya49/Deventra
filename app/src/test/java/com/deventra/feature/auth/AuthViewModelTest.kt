package com.deventra.feature.auth

import com.deventra.data.model.UserRole
import com.deventra.data.repository.LocalSessionRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class AuthViewModelTest {

    @Before
    fun setup() {
        LocalSessionRepository.resetForTest()
    }

    @Test
    fun loginWithInvalidEmailDomain_setsEmailValidationError() {
        val viewModel = AuthViewModel()
        viewModel.onLoginEmailChange("user@gmail.com")
        viewModel.onLoginPasswordChange("deventra123")

        var authenticated = false
        viewModel.submitLogin { _, _ -> authenticated = true }

        assertEquals(false, authenticated)
        assertNotNull(viewModel.loginState.value.emailError)
    }

    @Test
    fun loginWithPesertaAndAdminDemoAccounts_routesToCorrectRbacLandingRole() {
        val viewModel = AuthViewModel()

        viewModel.fillDemoAccount(UserRole.PESERTA)
        var pesertaRole: UserRole? = null
        viewModel.submitLogin { _, role -> pesertaRole = role }
        assertEquals(UserRole.PESERTA, pesertaRole)

        viewModel.fillDemoAccount(UserRole.ADMIN)
        var adminRole: UserRole? = null
        viewModel.submitLogin { _, role -> adminRole = role }
        assertEquals(UserRole.ADMIN, adminRole)
    }

    @Test
    fun registerWithMismatchedPassword_blocksSubmissionAndValidInputRegistersUser() {
        val viewModel = AuthViewModel()
        viewModel.onRegisterNameChange("Budi Santoso")
        viewModel.onRegisterNimChange("22523015")
        viewModel.onRegisterEmailChange("22523015@students.uii.ac.id")
        viewModel.onRegisterPasswordChange("rahasia123")
        viewModel.onRegisterConfirmPasswordChange("beda12345")

        var registered = false
        viewModel.submitRegister { _, _ -> registered = true }
        assertEquals(false, registered)
        assertNotNull(viewModel.registerState.value.confirmPasswordError)

        viewModel.onRegisterConfirmPasswordChange("rahasia123")
        viewModel.submitRegister { account, role ->
            registered = true
            assertEquals("Budi Santoso", account.name)
            assertEquals(UserRole.PESERTA, role)
        }
        assertEquals(true, registered)
    }

    @Test
    fun forgotPassword_validatesUiiEmailAndSetsConfirmationBanner() {
        val viewModel = AuthViewModel()
        viewModel.onForgotEmailChange("invalid")
        viewModel.submitForgotPassword()
        assertNotNull(viewModel.forgotPasswordState.value.emailError)
        assertNull(viewModel.forgotPasswordState.value.submittedEmail)

        viewModel.onForgotEmailChange("21523001@students.uii.ac.id")
        viewModel.submitForgotPassword()
        assertNull(viewModel.forgotPasswordState.value.emailError)
        assertEquals("21523001@students.uii.ac.id", viewModel.forgotPasswordState.value.submittedEmail)
    }
}
