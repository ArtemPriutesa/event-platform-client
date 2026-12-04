package ua.education.eventplatform.presentation.screen.auth

enum class AuthFieldError {
    REQUIRED,
    INVALID_EMAIL,
    PASSWORD_TOO_SHORT,
    PASSWORD_MISSING_UPPERCASE,
    PASSWORD_MISSING_LOWERCASE,
    PASSWORD_MISSING_DIGIT
}

data class AuthState(
    val isRegistering: Boolean = false,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val authError: String? = null,
    val authMessage: String? = null,
    val nameError: AuthFieldError? = null,
    val emailError: AuthFieldError? = null,
    val passwordError: AuthFieldError? = null
)
