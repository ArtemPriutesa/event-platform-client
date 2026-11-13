package ua.education.eventplatform.domain.repository

import ua.education.eventplatform.domain.model.AuthTokens

interface SecureKeyRepository {
    fun saveKey(key: String, value: String)
    fun getKey(key: String): String?
    fun removeKey(key: String)
    fun clearAll()

    fun saveAuthTokens(tokens: AuthTokens)
    fun getAuthTokens(): AuthTokens?
    fun clearAuthTokens()
    fun hasValidAuthToken(): Boolean
}
