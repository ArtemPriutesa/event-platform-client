package ua.education.eventplatform.domain.usecase.auth

import ua.education.eventplatform.domain.repository.AuthRepository

class IsUserAuthenticatedUseCase(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Boolean {
        return authRepository.isUserAuthenticated()
    }
}
