package ua.education.eventplatform.domain.usecase

import ua.education.eventplatform.domain.repository.OnboardingRepository

class IsOnboardingCompletedUseCase(
    private val repository: OnboardingRepository,
) {
    operator fun invoke(): Boolean = repository.isCompleted()
}
