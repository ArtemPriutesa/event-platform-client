package ua.education.eventplatform.presentation.screen.onboarding

sealed interface OnboardingEffect {
    data object NavigateToAuth : OnboardingEffect
}
