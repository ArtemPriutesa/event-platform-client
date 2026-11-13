package ua.education.eventplatform.domain.usecase.security

import ua.education.eventplatform.domain.repository.SecureKeyRepository

class GetSecureKeyUseCase(
    private val repository: SecureKeyRepository
) {
    operator fun invoke(key: String): String? = repository.getKey(key)
}
