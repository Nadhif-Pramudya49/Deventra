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
        LocalSessionRepository.resetToSeed()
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

        viewModel.onLoginEmailChange("21523001@students.uii.ac.id")
        viewModel.onLoginPasswordChange("deventra123")
        var pesertaRole: UserRole? = null
        viewModel.submitLogin { _, role -> pesertaRole = role }
        assertEquals(UserRole.PESERTA, pesertaRole)

        viewModel.onLoginEmailChange("admin@uii.ac.id")
        viewModel.onLoginPasswordChange("admin123")
        var adminRole: UserRole? = null
        viewModel.submitLogin { _, role -> adminRole = role }
        assertEquals(UserRole.ADMIN, adminRole)
    }

    @Test
    fun leavingEmailFieldWithNonUiiEmail_showsGuidanceImmediately() {
        val viewModel = AuthViewModel()
        viewModel.onLoginEmailChange("budi@gmail.com")
        viewModel.onLoginEmailFocusLost()

        assertEquals(
            "Gunakan email resmi @students.uii.ac.id atau @uii.ac.id.",
            viewModel.loginState.value.emailError
        )
        assertEquals(false, viewModel.loginState.value.isEmailValid)
    }

    @Test
    fun leavingEmptyEmailField_doesNotNagBeforeTyping() {
        val viewModel = AuthViewModel()
        viewModel.onLoginEmailFocusLost()

        assertNull(viewModel.loginState.value.emailError)
    }

    @Test
    fun uiiEmail_isMarkedValidWhileTyping() {
        val viewModel = AuthViewModel()
        viewModel.onLoginEmailChange("21523001@students.uii.ac.id")

        assertEquals(true, viewModel.loginState.value.isEmailValid)
        viewModel.onLoginEmailFocusLost()
        assertNull(viewModel.loginState.value.emailError)
    }

    @Test
    fun registerWithMismatchedPassword_blocksSubmissionAndValidInputRegistersUser() {
        val viewModel = AuthViewModel()
        viewModel.onRegisterNameChange("Budi Santoso")
        viewModel.onRegisterNimChange("22523015")
        viewModel.onRegisterFacultyChange("Fakultas Hukum")
        viewModel.onRegisterStudyProgramChange("Hukum")
        viewModel.onRegisterPhoneChange("0856-1234-5678")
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
            // Profil hanya berisi yang diisi saat daftar, bukan nilai contoh.
            assertEquals("Fakultas Hukum", account.faculty)
            assertEquals("Hukum", account.studyProgram)
            assertEquals("0856-1234-5678", account.phoneNumber)
            assertEquals("", account.bio)
        }
        assertEquals(true, registered)
    }

    @Test
    fun register_requiresFacultyStudyProgramAndPhone() {
        val viewModel = AuthViewModel()
        viewModel.onRegisterNameChange("Budi Santoso")
        viewModel.onRegisterNimChange("22523016")
        viewModel.onRegisterEmailChange("22523016@students.uii.ac.id")
        viewModel.onRegisterPasswordChange("rahasia123")
        viewModel.onRegisterConfirmPasswordChange("rahasia123")

        var registered = false
        viewModel.submitRegister { _, _ -> registered = true }
        assertEquals(false, registered)
        assertNotNull(viewModel.registerState.value.facultyError)
        assertNotNull(viewModel.registerState.value.phoneError)

        viewModel.onRegisterFacultyChange("Fakultas Teknologi Industri")
        viewModel.onRegisterPhoneChange("12345")
        viewModel.submitRegister { _, _ -> registered = true }
        assertEquals(false, registered)
        assertNotNull(viewModel.registerState.value.studyProgramError)
        assertNotNull(viewModel.registerState.value.phoneError)

        viewModel.onRegisterStudyProgramChange("Informatika")
        viewModel.onRegisterPhoneChange("+62 812 3456 7890")
        viewModel.submitRegister { _, _ -> registered = true }
        assertEquals(true, registered)
    }

    @Test
    fun register_emailMustBeNimAtStudentsDomain() {
        val viewModel = AuthViewModel()
        viewModel.onRegisterNimChange("22523017")
        // Terisi otomatis dari NIM.
        assertEquals("22523017@students.uii.ac.id", viewModel.registerState.value.email)

        viewModel.onRegisterNameChange("Budi Santoso")
        viewModel.onRegisterFacultyChange("Fakultas Teknik Desain Inovasi")
        viewModel.onRegisterStudyProgramChange("Arsitektur")
        viewModel.onRegisterPhoneChange("081234567890")
        viewModel.onRegisterPasswordChange("rahasia123")
        viewModel.onRegisterConfirmPasswordChange("rahasia123")
        viewModel.onRegisterEmailChange("budi@students.uii.ac.id")

        var registered = false
        viewModel.submitRegister { _, _ -> registered = true }
        assertEquals(false, registered)
        assertEquals(
            "Email harus sesuai NIM: 22523017@students.uii.ac.id",
            viewModel.registerState.value.emailError
        )

        viewModel.onRegisterEmailChange("22523017@students.uii.ac.id")
        viewModel.submitRegister { account, _ ->
            registered = true
            assertEquals("22523017@students.uii.ac.id", account.email)
        }
        assertEquals(true, registered)
    }

    @Test
    fun register_changingFacultyClearsStudyProgram() {
        val viewModel = AuthViewModel()
        viewModel.onRegisterFacultyChange("Fakultas Teknologi Industri")
        viewModel.onRegisterStudyProgramChange("Informatika")

        viewModel.onRegisterFacultyChange("Fakultas Hukum")

        assertEquals("", viewModel.registerState.value.studyProgram)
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

    @Test
    fun login_requiresMinimum8CharPassword_matchingRegister() {
        val viewModel = AuthViewModel()
        viewModel.onLoginEmailChange("21523001@students.uii.ac.id")
        viewModel.onLoginPasswordChange("1234567")

        var authenticated = false
        viewModel.submitLogin { _, _ -> authenticated = true }

        assertEquals(false, authenticated)
        assertEquals("Kata sandi minimal 8 karakter.", viewModel.loginState.value.passwordError)
    }

    @Test
    fun login_typing8DigitNimAutoAppendsUiiStudentDomain() {
        val viewModel = AuthViewModel()
        viewModel.onLoginEmailChange("2152300")
        assertEquals("2152300", viewModel.loginState.value.email)

        viewModel.onLoginEmailChange("21523001")
        assertEquals("21523001@students.uii.ac.id", viewModel.loginState.value.email)
        assertEquals(true, viewModel.loginState.value.isEmailValid)

        // Backspacing must not re-append the suffix immediately.
        viewModel.onLoginEmailChange("21523001")
        assertEquals("21523001", viewModel.loginState.value.email)
    }
}
