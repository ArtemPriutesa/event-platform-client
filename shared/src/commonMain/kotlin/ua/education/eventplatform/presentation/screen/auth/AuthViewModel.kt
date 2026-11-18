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
import ua.education.eventplatform.domain.usecase.auth.RegisterUseCase

class AuthViewModel(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state = _state.asStateFlow()

    private val _effects = Channel<AuthEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onIntent(intent: AuthIntent) {
        when (intent) {
            AuthIntent.SelectLogin -> _state.value = _state.value.copy(isRegistering = false, authError = null)
            AuthIntent.SelectRegister -> _state.value = _state.value.copy(isRegistering = true, authError = null)
            is AuthIntent.NameChanged -> _state.value = _state.value.copy(name = intent.value, nameError = null)
            is AuthIntent.EmailChanged -> _state.value = _state.value.copy(email = intent.value, emailError = null)
            is AuthIntent.PasswordChanged -> _state.value = _state.value.copy(password = intent.value, passwordError = null)
            AuthIntent.TogglePasswordVisibility -> _state.value = _state.value.copy(isPasswordVisible = !_state.value.isPasswordVisible)
            AuthIntent.Submit -> submit()
        }
    }

    private fun submit() {
        val current = _state.value
        val nameError = if (current.isRegistering && current.name.isBlank()) AuthFieldError.REQUIRED else null
        val normalizedEmail = current.email.trim()
        val emailError = when {
            normalizedEmail.isBlank() -> AuthFieldError.REQUIRED
            !EMAIL_REGEX.matches(normalizedEmail) -> AuthFieldError.INVALID_EMAIL
            else -> null
        }
        val passwordError = when {
            current.password.isBlank() -> AuthFieldError.REQUIRED
            current.password.length < MIN_PASSWORD_LENGTH -> AuthFieldError.PASSWORD_TOO_SHORT
            else -> null
        }

        _state.value = current.copy(
            email = normalizedEmail,
            nameError = nameError,
            emailError = emailError,
            passwordError = passwordError,
            authError = null
        )

        if (nameError != null || emailError != null || passwordError != null) return

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            val result = if (_state.value.isRegistering) {
                registerUseCase(_state.value.name, _state.value.email, _state.value.password)
            } else {
                loginUseCase(_state.value.email, _state.value.password)
            }

            result
                .onSuccess { _effects.trySend(AuthEffect.NavigateToMain) }
                .onFailure { error ->
                    _state.value = _state.value.copy(authError = error)
                    _effects.trySend(AuthEffect.ShowError(error))
                }

            _state.value = _state.value.copy(isLoading = false)
        }
    }

    private companion object {
        const val MIN_PASSWORD_LENGTH = 8
        val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
    }
}
