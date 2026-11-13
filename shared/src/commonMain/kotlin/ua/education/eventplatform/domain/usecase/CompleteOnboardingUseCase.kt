package ua.education.eventplatform.domain.usecase

import ua.education.eventplatform.domain.repository.OnboardingRepository

class CompleteOnboardingUseCase(
    private val repository: OnboardingRepository,
) {
    operator fun invoke() = repository.setCompleted()
}
