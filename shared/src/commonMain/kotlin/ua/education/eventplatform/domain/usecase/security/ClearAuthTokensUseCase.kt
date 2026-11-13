package ua.education.eventplatform.domain.usecase.security

import ua.education.eventplatform.domain.repository.SecureKeyRepository

class ClearAuthTokensUseCase(
    private val repository: SecureKeyRepository
) {
    operator fun invoke() {
        repository.clearAuthTokens()
    }
}
