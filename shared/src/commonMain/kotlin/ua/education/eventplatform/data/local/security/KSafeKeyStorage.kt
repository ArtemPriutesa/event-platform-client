package ua.education.eventplatform.data.local.security

import eu.anifantakis.lib.ksafe.KSafe
import ua.education.eventplatform.domain.model.AuthTokens

class KSafeKeyStorage(
    private val ksafe: KSafe
) : SecureKeyStorage {

    override fun saveKey(key: String, value: String) {
        ksafe.putDirect(key, value)
    }

    override fun getKey(key: String): String? {
        val value = ksafe.getDirect(key, DEFAULT_EMPTY)
        return value.ifBlank { null }
    }

    override fun removeKey(key: String) {
        ksafe.deleteDirect(key)
    }

    override fun clearAll() {
        clearAuthTokens()
    }

    override fun saveAuthTokens(tokens: AuthTokens) {
        ksafe.putDirect(KEY_ACCESS_TOKEN, tokens.accessToken)
        ksafe.putDirect(KEY_REFRESH_TOKEN, tokens.refreshToken.orEmpty())
    }

    override fun getAuthTokens(): AuthTokens? {
        val access = ksafe.getDirect(KEY_ACCESS_TOKEN, DEFAULT_EMPTY)
        val refresh = ksafe.getDirect(KEY_REFRESH_TOKEN, DEFAULT_EMPTY)
        return if (access.isNotBlank()) {
            AuthTokens(
                accessToken = access,
                refreshToken = refresh.ifBlank { null }
            )
        } else {
            null
        }
    }

    override fun clearAuthTokens() {
        ksafe.deleteDirect(KEY_ACCESS_TOKEN)
        ksafe.deleteDirect(KEY_REFRESH_TOKEN)
    }

    override fun hasValidAuthToken(): Boolean {
        return ksafe.getDirect(KEY_ACCESS_TOKEN, DEFAULT_EMPTY).isNotBlank()
    }

    private companion object {
        const val DEFAULT_EMPTY = ""
        const val KEY_ACCESS_TOKEN = "auth_access_token"
        const val KEY_REFRESH_TOKEN = "auth_refresh_token"
    }
}
