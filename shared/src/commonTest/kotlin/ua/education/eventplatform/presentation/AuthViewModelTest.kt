package ua.education.eventplatform.presentation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.domain.model.AuthSession
import ua.education.eventplatform.domain.model.AuthTokens
import ua.education.eventplatform.domain.usecase.auth.LoginUseCase
import ua.education.eventplatform.domain.usecase.auth.LogoutUseCase
import ua.education.eventplatform.domain.usecase.auth.RegisterUseCase
import ua.education.eventplatform.presentation.screen.auth.AuthEffect
import ua.education.eventplatform.presentation.screen.auth.AuthFieldError
import ua.education.eventplatform.presentation.screen.auth.AuthIntent
import ua.education.eventplatform.presentation.screen.auth.AuthViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(repo: FakeAuthRepository): AuthViewModel = AuthViewModel(
        loginUseCase = LoginUseCase(repo),
        registerUseCase = RegisterUseCase(repo),
        logoutUseCase = LogoutUseCase(repo)
    )

    @Test
    fun submitEmptyLoginSetsFieldErrorsWithoutCallingRepository() = runTest(testDispatcher) {
        val repo = FakeAuthRepository()
        val viewModel = createViewModel(repo)

        viewModel.onIntent(AuthIntent.Submit)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(AuthFieldError.REQUIRED, state.emailError)
        assertEquals(AuthFieldError.REQUIRED, state.passwordError)
        assertNull(state.nameError)
        assertTrue(repo.loginCalls.isEmpty())
    }

    @Test
    fun loginSuccessTrimsEmailAndEmitsNavigateToMain() = runTest(testDispatcher) {
        val repo = FakeAuthRepository().apply {
            loginHandler = { _, _ ->
                Result.Success(AuthSession(AuthTokens("jwt-access", "jwt-refresh")))
            }
        }
        val viewModel = createViewModel(repo)

        viewModel.onIntent(AuthIntent.EmailChanged("  user@example.com  "))
        viewModel.onIntent(AuthIntent.PasswordChanged("Secret123"))
        viewModel.onIntent(AuthIntent.Submit)
        advanceUntilIdle()

        assertEquals(listOf("user@example.com" to "Secret123"), repo.loginCalls)
        assertFalse(viewModel.state.value.isLoading)
        assertNull(viewModel.state.value.authError)
        assertEquals(AuthEffect.NavigateToMain, viewModel.effects.first())
    }

    @Test
    fun loginFailureStoresAuthErrorAndEmitsShowErrorEffect() = runTest(testDispatcher) {
        val repo = FakeAuthRepository().apply {
            loginHandler = { _, _ -> Result.Failure("Невірний пароль") }
        }
        val viewModel = createViewModel(repo)

        viewModel.onIntent(AuthIntent.EmailChanged("user@example.com"))
        viewModel.onIntent(AuthIntent.PasswordChanged("wrongpass"))
        viewModel.onIntent(AuthIntent.Submit)
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isLoading)
        assertEquals("Невірний пароль", viewModel.state.value.authError)
        assertEquals(AuthEffect.ShowError("Невірний пароль"), viewModel.effects.first())
    }

    @Test
    fun registrationValidatesNameEmailAndStrongPassword() = runTest(testDispatcher) {
        val repo = FakeAuthRepository()
        val viewModel = createViewModel(repo)

        viewModel.onIntent(AuthIntent.SelectRegister)
        viewModel.onIntent(AuthIntent.NameChanged(""))
        viewModel.onIntent(AuthIntent.EmailChanged("invalid-email"))
        viewModel.onIntent(AuthIntent.PasswordChanged("weak"))
        viewModel.onIntent(AuthIntent.Submit)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertTrue(state.isRegistering)
        assertEquals(AuthFieldError.REQUIRED, state.nameError)
        assertEquals(AuthFieldError.INVALID_EMAIL, state.emailError)
        assertEquals(AuthFieldError.PASSWORD_TOO_SHORT, state.passwordError)
        assertTrue(repo.registerCalls.isEmpty())
    }

    @Test
    fun registrationSuccessSwitchesBackToLoginWithMessage() = runTest(testDispatcher) {
        val repo = FakeAuthRepository().apply {
            registerHandler = { _, _, _ -> Result.Success("Акаунт створено") }
        }
        val viewModel = createViewModel(repo)

        viewModel.onIntent(AuthIntent.SelectRegister)
        viewModel.onIntent(AuthIntent.NameChanged("  Олена  "))
        viewModel.onIntent(AuthIntent.EmailChanged(" olena@example.com "))
        viewModel.onIntent(AuthIntent.PasswordChanged("StrongPass1"))
        viewModel.onIntent(AuthIntent.Submit)
        advanceUntilIdle()

        assertEquals(listOf(Triple("Олена", "olena@example.com", "StrongPass1")), repo.registerCalls)
        assertFalse(viewModel.state.value.isRegistering)
        assertEquals("Акаунт створено", viewModel.state.value.authMessage)
        assertNull(viewModel.state.value.authError)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun togglePasswordVisibilityAndModeSwitchResetErrors() {
        val repo = FakeAuthRepository()
        val viewModel = createViewModel(repo)

        assertFalse(viewModel.state.value.isPasswordVisible)
        viewModel.onIntent(AuthIntent.TogglePasswordVisibility)
        assertTrue(viewModel.state.value.isPasswordVisible)

        viewModel.onIntent(AuthIntent.Submit)
        assertEquals(AuthFieldError.REQUIRED, viewModel.state.value.emailError)

        viewModel.onIntent(AuthIntent.SelectRegister)
        assertTrue(viewModel.state.value.isRegistering)
        assertNull(viewModel.state.value.emailError)
        assertNull(viewModel.state.value.passwordError)
    }

    @Test
    fun logoutCallsUseCaseAndEmitsNavigateToAuth() = runTest(testDispatcher) {
        val repo = FakeAuthRepository()
        val viewModel = createViewModel(repo)

        viewModel.onIntent(AuthIntent.Logout)
        advanceUntilIdle()

        assertEquals(1, repo.logoutCalls)
        assertFalse(viewModel.state.value.isLoading)
        assertEquals(AuthEffect.NavigateToAuth, viewModel.effects.first())
    }
}
