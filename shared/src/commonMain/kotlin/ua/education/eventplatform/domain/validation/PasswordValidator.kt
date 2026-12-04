package ua.education.eventplatform.domain.validation

enum class PasswordValidationError {
    REQUIRED,
    TOO_SHORT,
    MISSING_UPPERCASE,
    MISSING_LOWERCASE,
    MISSING_DIGIT
}

object PasswordValidator {
    const val MIN_LENGTH = 8

    fun validateForRegistration(password: String): PasswordValidationError? = when {
        password.isBlank() -> PasswordValidationError.REQUIRED
        password.length < MIN_LENGTH -> PasswordValidationError.TOO_SHORT
        password.none { it in 'A'..'Z' } -> PasswordValidationError.MISSING_UPPERCASE
        password.none { it in 'a'..'z' } -> PasswordValidationError.MISSING_LOWERCASE
        password.none { it in '0'..'9' } -> PasswordValidationError.MISSING_DIGIT
        else -> null
    }

    fun validateForLogin(password: String): PasswordValidationError? =
        if (password.isBlank()) PasswordValidationError.REQUIRED else null
}
