package ua.education.eventplatform.presentation.screen.auth

sealed interface AuthEffect {
    data object NavigateToMain : AuthEffect
    data object NavigateToAuth : AuthEffect
    data class ShowError(val message: String) : AuthEffect
}
