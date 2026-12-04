package ua.education.eventplatform.data.auth

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ua.education.eventplatform.data.local.security.SecureKeyStorage
import ua.education.eventplatform.domain.model.UserAccessProfile

class UserSessionManager(
    private val secureKeyStorage: SecureKeyStorage
) {
    private val _accessProfile = MutableStateFlow(loadFromStorage())
    val accessProfile: StateFlow<UserAccessProfile> = _accessProfile.asStateFlow()

    fun updateFromAccessToken(accessToken: String?) {
        _accessProfile.value = JwtAccessProfileParser.parse(accessToken)
    }

    fun refreshFromStorage() {
        _accessProfile.value = loadFromStorage()
    }

    fun clear() {
        _accessProfile.value = UserAccessProfile.Anonymous
    }

    private fun loadFromStorage(): UserAccessProfile {
        val accessToken = secureKeyStorage.getAuthTokens()?.accessToken
        return JwtAccessProfileParser.parse(accessToken)
    }
}
