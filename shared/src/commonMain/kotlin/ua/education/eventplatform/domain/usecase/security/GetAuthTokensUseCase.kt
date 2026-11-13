package ua.education.eventplatform.domain.usecase.security

import ua.education.eventplatform.domain.model.AuthTokens
import ua.education.eventplatform.domain.repository.SecureKeyRepository

class GetAuthTokensUseCase(
    private val repository: SecureKeyRepository
) {
    operator fun invoke(): AuthTokens? = repository.getAuthTokens()
}
