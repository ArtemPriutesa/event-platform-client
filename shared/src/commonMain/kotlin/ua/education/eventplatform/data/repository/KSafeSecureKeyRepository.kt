package ua.education.eventplatform.data.repository

import ua.education.eventplatform.data.local.security.SecureKeyStorage
import ua.education.eventplatform.domain.model.AuthTokens
import ua.education.eventplatform.domain.repository.SecureKeyRepository

class KSafeSecureKeyRepository(
    private val keyStorage: SecureKeyStorage
) : SecureKeyRepository {

    override fun saveKey(key: String, value: String) {
        keyStorage.saveKey(key, value)
    }

    override fun getKey(key: String): String? {
        return keyStorage.getKey(key)
    }

    override fun removeKey(key: String) {
        keyStorage.removeKey(key)
    }

    override fun clearAll() {
        keyStorage.clearAll()
    }

    override fun saveAuthTokens(tokens: AuthTokens) {
        keyStorage.saveAuthTokens(tokens)
    }

    override fun getAuthTokens(): AuthTokens? {
        return keyStorage.getAuthTokens()
    }

    override fun clearAuthTokens() {
        keyStorage.clearAuthTokens()
    }

    override fun hasValidAuthToken(): Boolean {
        return keyStorage.hasValidAuthToken()
    }
}
