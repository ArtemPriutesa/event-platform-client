package ua.education.eventplatform.domain.usecase.security

import ua.education.eventplatform.domain.repository.SecureKeyRepository

class RemoveSecureKeyUseCase(
    private val repository: SecureKeyRepository
) {
    operator fun invoke(key: String) {
        repository.removeKey(key)
    }
}
