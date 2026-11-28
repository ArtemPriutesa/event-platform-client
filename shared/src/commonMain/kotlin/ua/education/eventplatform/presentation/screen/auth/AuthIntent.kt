package ua.education.eventplatform.presentation.screen.auth

sealed interface AuthIntent {
    data object SelectLogin : AuthIntent
    data object SelectRegister : AuthIntent
    data class NameChanged(val value: String) : AuthIntent
    data class EmailChanged(val value: String) : AuthIntent
    data class PasswordChanged(val value: String) : AuthIntent
    data object TogglePasswordVisibility : AuthIntent
    data object Submit : AuthIntent
    data object Logout : AuthIntent
}
