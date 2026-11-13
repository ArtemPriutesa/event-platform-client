package ua.education.eventplatform.domain.usecase.security

import ua.education.eventplatform.domain.model.AuthTokens
import ua.education.eventplatform.domain.repository.SecureKeyRepository

class SaveAuthTokensUseCase(
    private val repository: SecureKeyRepository
) {
    operator fun invoke(tokens: AuthTokens) {
        repository.saveAuthTokens(tokens)
    }
}
