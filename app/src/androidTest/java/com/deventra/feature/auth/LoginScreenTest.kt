package com.deventra.feature.auth

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.deventra.core.designsystem.DeventraTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Compose UI test layar Login (M24): cari elemen → lakukan aksi → periksa hasil di layar.
 * Layar dihubungkan ke AuthViewModel asli, persis seperti di DeventraNavHost.
 * Kedua skenario berhenti di validasi, jadi tidak ada permintaan ke server.
 */
@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var viewModel: AuthViewModel

    @Before
    fun setUp() {
        viewModel = AuthViewModel()
        composeRule.setContent {
            DeventraTheme {
                val state by viewModel.loginState.collectAsState()
                LoginScreen(
                    uiState = state,
                    onEmailChange = viewModel::onLoginEmailChange,
                    onPasswordChange = viewModel::onLoginPasswordChange,
                    onRememberMeChange = viewModel::onRememberMeChange,
                    onLoginClick = { viewModel.submitLogin { _, _ -> } },
                    onForgotPasswordClick = {},
                    onRegisterClick = {}
                )
            }
        }
    }

    @Test
    fun mengetikNimMelengkapiEmailUiiOtomatis() {
        // Label "Email UII" adalah teks terpisah; kolom isiannya dikenali lewat contentDescription.
        composeRule.onNodeWithContentDescription("Email UII").performTextInput("21523001")

        composeRule.onNodeWithText("21523001@students.uii.ac.id").assertIsDisplayed()
        assertEquals("21523001@students.uii.ac.id", viewModel.loginState.value.email)
    }

    @Test
    fun masukDenganIsianKosongMenampilkanPesanKesalahan() {
        composeRule.onNodeWithText("Masuk").performScrollTo().performClick()

        composeRule.onNodeWithText("Email UII wajib diisi.").assertExists()
        composeRule.onNodeWithText("Kata sandi wajib diisi.").assertExists()
    }
}
