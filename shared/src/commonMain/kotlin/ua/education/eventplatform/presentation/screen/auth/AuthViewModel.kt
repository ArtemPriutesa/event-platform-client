package ua.education.eventplatform.presentation.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import ua.education.eventplatform.data.utils.onFailure
import ua.education.eventplatform.data.utils.onSuccess
import ua.education.eventplatform.domain.usecase.auth.LoginUseCase
import ua.education.eventplatform.domain.usecase.auth.LogoutUseCase
import ua.education.eventplatform.domain.usecase.auth.RegisterUseCase
import ua.education.eventplatform.domain.validation.PasswordValidationError
import ua.education.eventplatform.domain.validation.PasswordValidator

class AuthViewModel(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state = _state.asStateFlow()

    private val _effects = Channel<AuthEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onIntent(intent: AuthIntent) {
        when (intent) {
            AuthIntent.SelectLogin -> _state.value = _state.value.copy(
                isRegistering = false,
                nameError = null,
                emailError = null,
                passwordError = null,
                authError = null,
                authMessage = null
            )
            AuthIntent.SelectRegister -> _state.value = _state.value.copy(
                isRegistering = true,
                nameError = null,
                emailError = null,
                passwordError = null,
                authError = null,
                authMessage = null
            )
            is AuthIntent.NameChanged -> _state.value = _state.value.copy(name = intent.value, nameError = null, authMessage = null)
            is AuthIntent.EmailChanged -> _state.value = _state.value.copy(email = intent.value, emailError = null, authMessage = null)
            is AuthIntent.PasswordChanged -> _state.value = _state.value.copy(password = intent.value, passwordError = null, authMessage = null)
            AuthIntent.TogglePasswordVisibility -> _state.value = _state.value.copy(isPasswordVisible = !_state.value.isPasswordVisible)
            AuthIntent.Submit -> submit()
            AuthIntent.Logout -> logout()
        }
    }

    private fun submit() {
        val current = _state.value
        if (current.isLoading) return
        val nameError = if (current.isRegistering && current.name.isBlank()) AuthFieldError.REQUIRED else null
        val normalizedEmail = current.email.trim()
        val emailError = when {
            normalizedEmail.isBlank() -> AuthFieldError.REQUIRED
            current.isRegistering && !EMAIL_REGEX.matches(normalizedEmail) -> AuthFieldError.INVALID_EMAIL
            else -> null
        }
        val passwordError = if (current.isRegistering) {
            PasswordValidator.validateForRegistration(current.password)?.toAuthFieldError()
        } else {
            PasswordValidator.validateForLogin(current.password)?.toAuthFieldError()
        }

        _state.value = current.copy(
            email = normalizedEmail,
            nameError = nameError,
            emailError = emailError,
            passwordError = passwordError,
            authError = null,
            authMessage = null
        )

        if (nameError != null || emailError != null || passwordError != null) return

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                if (current.isRegistering) {
                    registerUseCase(current.name.trim(), normalizedEmail, current.password)
                        .onSuccess { message ->
                            _state.value = _state.value.copy(
                                isRegistering = false,
                                authMessage = message,
                                authError = null
                            )
                        }
                        .onFailure { error ->
                            _state.value = _state.value.copy(authError = error)
                            _effects.trySend(AuthEffect.ShowError(error))
                        }
                } else {
                    loginUseCase(normalizedEmail, current.password)
                        .onSuccess { _effects.trySend(AuthEffect.NavigateToMain) }
                        .onFailure { error ->
                            _state.value = _state.value.copy(authError = error)
                            _effects.trySend(AuthEffect.ShowError(error))
                        }
                }
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    private fun logout() {
        if (_state.value.isLoading) return
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, authError = null)
            try {
                logoutUseCase()
            } finally {
                _state.value = _state.value.copy(isLoading = false)
                _effects.trySend(AuthEffect.NavigateToAuth)
            }
        }
    }

    private fun PasswordValidationError.toAuthFieldError(): AuthFieldError = when (this) {
        PasswordValidationError.REQUIRED -> AuthFieldError.REQUIRED
        PasswordValidationError.TOO_SHORT -> AuthFieldError.PASSWORD_TOO_SHORT
        PasswordValidationError.MISSING_UPPERCASE -> AuthFieldError.PASSWORD_MISSING_UPPERCASE
        PasswordValidationError.MISSING_LOWERCASE -> AuthFieldError.PASSWORD_MISSING_LOWERCASE
        PasswordValidationError.MISSING_DIGIT -> AuthFieldError.PASSWORD_MISSING_DIGIT
    }

    private companion object {
        val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
    }
}
