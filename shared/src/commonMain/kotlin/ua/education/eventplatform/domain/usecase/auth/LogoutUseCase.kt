package ua.education.eventplatform.domain.usecase.auth

import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.domain.repository.AuthRepository

class LogoutUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return authRepository.logout()
    }
}
