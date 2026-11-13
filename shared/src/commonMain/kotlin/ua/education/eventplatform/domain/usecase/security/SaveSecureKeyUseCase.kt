package ua.education.eventplatform.domain.usecase.security

import ua.education.eventplatform.domain.repository.SecureKeyRepository

class SaveSecureKeyUseCase(
    private val repository: SecureKeyRepository
) {
    operator fun invoke(key: String, value: String) {
        repository.saveKey(key, value)
    }
}
