package com.deventra.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deventra.core.auth.DemoLoginAccount
import com.deventra.core.auth.RoleAccessManager
import com.deventra.data.model.UiiFaculties
import com.deventra.data.model.UserAccount
import com.deventra.data.model.phoneNumberError
import com.deventra.data.model.UserRole
import com.deventra.data.repository.AuthResult
import com.deventra.data.remote.DeventraBackend
import com.deventra.data.repository.LocalSessionRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val rememberMe: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false
) {
    /** Format email sudah benar; dipakai untuk menampilkan tanda centang saat mengetik. */
    val isEmailValid: Boolean
        get() = uiiEmailError(email.trim()) == null
}

data class RegisterUiState(
    val fullName: String = "",
    val nim: String = "",
    val faculty: String = "",
    val studyProgram: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val nameError: String? = null,
    val nimError: String? = null,
    val facultyError: String? = null,
    val studyProgramError: String? = null,
    val phoneError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false
)

data class ForgotPasswordUiState(
    val email: String = "",
    val emailError: String? = null,
    val submittedEmail: String? = null
)

class AuthViewModel : ViewModel() {

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(RegisterUiState())
    val registerState: StateFlow<RegisterUiState> = _registerState.asStateFlow()

    private val _forgotPasswordState = MutableStateFlow(ForgotPasswordUiState())
    val forgotPasswordState: StateFlow<ForgotPasswordUiState> = _forgotPasswordState.asStateFlow()

    fun onLoginEmailChange(value: String) {
        _loginState.update { current ->
            val trimmed = value.trim()
            val isTypingForward = value.length > current.email.length
            val normalized = if (
                isTypingForward &&
                trimmed.length == 8 &&
                trimmed.all { it.isDigit() }
            ) {
                studentEmailFor(trimmed)
            } else {
                value
            }
            current.copy(email = normalized, emailError = null, generalError = null)
        }
    }

    fun onLoginPasswordChange(value: String) {
        _loginState.update { it.copy(password = value, passwordError = null, generalError = null) }
    }

    fun onRememberMeChange(checked: Boolean) {
        _loginState.update { it.copy(rememberMe = checked) }
    }

    /** Periksa email ketika pengguna selesai mengisi kolom, tanpa mengganggu saat masih mengetik. */
    fun onLoginEmailFocusLost() {
        val raw = _loginState.value.email.trim()
        if (raw.isEmpty()) return
        val email = normalizeLoginNimInput(raw)
        _loginState.update { it.copy(email = email, emailError = uiiEmailError(email)) }
    }

    /** Tombol akun demo: isi email & sandi akun itu lalu langsung masuk. */
    fun loginWithDemoAccount(account: DemoLoginAccount, onAuthenticated: (UserAccount, UserRole) -> Unit) {
        if (_loginState.value.isLoading) return
        _loginState.update {
            it.copy(
                email = account.email,
                password = account.password,
                emailError = null,
                passwordError = null,
                generalError = null
            )
        }
        submitLogin(onAuthenticated)
    }

    fun submitLogin(onAuthenticated: (UserAccount, UserRole) -> Unit) {
        val current = _loginState.value
        val email = normalizeLoginNimInput(current.email.trim())
        val password = current.password

        if (email != current.email) {
            _loginState.update { it.copy(email = email) }
        }

        val emailError = validateUiiEmail(email)
        val passwordError = when {
            password.isBlank() -> "Kata sandi wajib diisi."
            password.length < 8 -> "Kata sandi minimal 8 karakter."
            else -> null
        }

        if (emailError != null || passwordError != null) {
            _loginState.update {
                it.copy(emailError = emailError, passwordError = passwordError, generalError = null)
            }
            return
        }

        val online = DeventraBackend.onlineSession
        if (DeventraBackend.isOnline && online != null) {
            if (current.isLoading) return
            _loginState.update { it.copy(isLoading = true, generalError = null) }
            viewModelScope.launch {
                val result = online.login(email, password, remember = current.rememberMe)
                _loginState.update { it.copy(isLoading = false) }
                handleLoginResult(result, current, email, onAuthenticated)
            }
            return
        }

        handleLoginResult(LocalSessionRepository.login(email, password), current, email, onAuthenticated)
    }

    private fun handleLoginResult(
        result: AuthResult,
        current: LoginUiState,
        email: String,
        onAuthenticated: (UserAccount, UserRole) -> Unit
    ) {
        when (result) {
            is AuthResult.Success -> {
                val landingRole = RoleAccessManager.defaultLandingRole(result.account)
                // Kredensial tidak boleh tertinggal pada form untuk pengguna perangkat berikutnya.
                _loginState.value = LoginUiState(
                    email = if (current.rememberMe) email else "",
                    rememberMe = current.rememberMe
                )
                onAuthenticated(result.account, landingRole)
            }
            is AuthResult.Error -> {
                _loginState.update { it.copy(generalError = result.message) }
            }
        }
    }

    fun onRegisterNameChange(value: String) {
        _registerState.update { it.copy(fullName = value, nameError = null, generalError = null) }
    }

    /**
     * Email mahasiswa selalu NIM@students.uii.ac.id, jadi email ikut terisi dari NIM selama belum
     * diubah sendiri oleh pengguna.
     */
    fun onRegisterNimChange(value: String) {
        _registerState.update {
            val emailFollowsNim = it.email.isBlank() || it.email.equals(studentEmailFor(it.nim.trim()), ignoreCase = true)
            it.copy(
                nim = value,
                email = if (emailFollowsNim) studentEmailFor(value.trim()) else it.email,
                nimError = null,
                emailError = if (emailFollowsNim) null else it.emailError,
                generalError = null
            )
        }
    }

    /** Ganti fakultas mengosongkan prodi, karena daftar prodinya ikut berganti. */
    fun onRegisterFacultyChange(value: String) {
        _registerState.update {
            if (it.faculty == value) return@update it
            it.copy(
                faculty = value,
                studyProgram = "",
                facultyError = null,
                studyProgramError = null,
                generalError = null
            )
        }
    }

    fun onRegisterStudyProgramChange(value: String) {
        _registerState.update { it.copy(studyProgram = value, studyProgramError = null, generalError = null) }
    }

    fun onRegisterPhoneChange(value: String) {
        _registerState.update { it.copy(phoneNumber = value, phoneError = null, generalError = null) }
    }

    fun onRegisterEmailChange(value: String) {
        _registerState.update { it.copy(email = value, emailError = null, generalError = null) }
    }

    fun onRegisterPasswordChange(value: String) {
        _registerState.update { it.copy(password = value, passwordError = null, generalError = null) }
    }

    fun onRegisterConfirmPasswordChange(value: String) {
        _registerState.update {
            it.copy(confirmPassword = value, confirmPasswordError = null, generalError = null)
        }
    }

    fun submitRegister(onRegistered: (UserAccount, UserRole) -> Unit) {
        val current = _registerState.value
        val name = current.fullName.trim()
        val nim = current.nim.trim()
        val faculty = current.faculty
        val studyProgram = current.studyProgram
        val phone = current.phoneNumber.trim()
        val email = current.email.trim()
        val password = current.password
        val confirm = current.confirmPassword

        val nameError = when {
            name.isBlank() -> "Nama lengkap wajib diisi."
            name.length < 3 -> "Nama lengkap minimal 3 karakter."
            else -> null
        }
        val nimError = when {
            nim.isBlank() -> "NIM wajib diisi."
            !nim.all { it.isDigit() } || nim.length !in 8..12 -> "NIM harus terdiri dari 8–12 digit angka."
            else -> null
        }
        val facultyError = if (faculty !in UiiFaculties.faculties) "Pilih fakultas." else null
        val studyProgramError = when {
            facultyError != null -> null
            !UiiFaculties.isValidPair(faculty, studyProgram) -> "Pilih program studi."
            else -> null
        }
        val phoneError = phoneNumberError(phone)
        val emailError = registerEmailError(email, nim)
        val passwordError = when {
            password.isBlank() -> "Kata sandi wajib diisi."
            password.length < 8 -> "Kata sandi minimal 8 karakter."
            else -> null
        }
        val confirmError = when {
            confirm.isBlank() -> "Konfirmasi kata sandi wajib diisi."
            confirm != password -> "Konfirmasi kata sandi tidak cocok."
            else -> null
        }

        val errors = listOf(
            nameError, nimError, facultyError, studyProgramError, phoneError, emailError, passwordError, confirmError
        )
        if (errors.any { it != null }) {
            _registerState.update {
                it.copy(
                    nameError = nameError,
                    nimError = nimError,
                    facultyError = facultyError,
                    studyProgramError = studyProgramError,
                    phoneError = phoneError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmError,
                    generalError = null
                )
            }
            return
        }

        val online = DeventraBackend.onlineSession
        if (DeventraBackend.isOnline && online != null) {
            if (current.isLoading) return
            _registerState.update { it.copy(isLoading = true, generalError = null) }
            viewModelScope.launch {
                val result = online.register(name, nim, email, password, faculty, studyProgram, phone)
                _registerState.update { it.copy(isLoading = false) }
                handleRegisterResult(result, onRegistered)
            }
            return
        }

        handleRegisterResult(
            LocalSessionRepository.register(name, nim, email, password, faculty, studyProgram, phone),
            onRegistered
        )
    }

    private fun handleRegisterResult(result: AuthResult, onRegistered: (UserAccount, UserRole) -> Unit) {
        when (result) {
            is AuthResult.Success -> {
                _registerState.value = RegisterUiState()
                onRegistered(result.account, RoleAccessManager.defaultLandingRole(result.account))
            }
            is AuthResult.Error -> {
                _registerState.update { it.copy(generalError = result.message) }
            }
        }
    }

    fun onForgotEmailChange(value: String) {
        _forgotPasswordState.update { it.copy(email = value, emailError = null) }
    }

    fun submitForgotPassword() {
        val email = _forgotPasswordState.value.email.trim()
        val emailError = validateUiiEmail(email)
        if (emailError != null) {
            _forgotPasswordState.update { it.copy(emailError = emailError, submittedEmail = null) }
            return
        }
        val online = DeventraBackend.onlineSession
        if (DeventraBackend.isOnline && online != null) {
            viewModelScope.launch {
                // Pesan yang sama apa pun hasilnya, agar tidak membocorkan email mana yang terdaftar.
                online.requestPasswordReset(email)
                _forgotPasswordState.update { it.copy(emailError = null, submittedEmail = email) }
            }
            return
        }
        if (LocalSessionRepository.requestPasswordReset(email)) {
            _forgotPasswordState.update { it.copy(emailError = null, submittedEmail = email) }
        }
    }

    fun resetForgotPasswordFeedback() {
        _forgotPasswordState.value = ForgotPasswordUiState()
    }

    private fun validateUiiEmail(email: String): String? = uiiEmailError(email)
}

/** Email mahasiswa UII untuk [nim]; kosong bila NIM belum diisi. */
internal fun studentEmailFor(nim: String): String = if (nim.isBlank()) "" else "$nim@students.uii.ac.id"

/** Jika pengguna mengetik NIM (8–12 digit angka) di kolom Login, otomatis lengkapi @students.uii.ac.id. */
internal fun normalizeLoginNimInput(raw: String): String =
    if (raw.length in 8..12 && raw.all { it.isDigit() }) studentEmailFor(raw) else raw

/** Akun baru adalah akun mahasiswa: emailnya harus tepat NIM@students.uii.ac.id. */
internal fun registerEmailError(email: String, nim: String): String? {
    if (email.isBlank()) return "Email UII wajib diisi."
    val validNim = nim.isNotBlank() && nim.all { it.isDigit() } && nim.length in 8..12
    if (!validNim) return uiiEmailError(email)
    val expected = studentEmailFor(nim)
    return if (email.equals(expected, ignoreCase = true)) null else "Email harus sesuai NIM: $expected"
}

internal fun uiiEmailError(email: String): String? {
    if (email.isBlank()) return "Email UII wajib diisi."
    val normalized = email.lowercase()
    val isValidFormat = normalized.contains("@") &&
        (normalized.endsWith("@students.uii.ac.id") || normalized.endsWith("@uii.ac.id"))
    if (!isValidFormat) {
        return "Gunakan email resmi @students.uii.ac.id atau @uii.ac.id."
    }
    return null
}
