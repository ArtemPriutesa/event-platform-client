package ua.education.eventplatform.domain.usecase.auth

import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.domain.model.AuthSession
import ua.education.eventplatform.domain.repository.AuthRepository

class RegisterUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(name: String, email: String, password: String): Result<AuthSession> {
        return authRepository.register(name.trim(), email.trim(), password)
    }
}
