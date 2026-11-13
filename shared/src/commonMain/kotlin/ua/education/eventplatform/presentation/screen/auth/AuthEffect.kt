package ua.education.eventplatform.presentation.screen.auth

sealed interface AuthEffect {
    data object NavigateToMain : AuthEffect
}
