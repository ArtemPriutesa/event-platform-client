package ua.education.eventplatform.data.auth

import kotlinx.coroutines.flow.StateFlow
import ua.education.eventplatform.data.local.security.SecureKeyStorage
import ua.education.eventplatform.data.utils.toDomain
import ua.education.eventplatform.data.auth.model.LoginRequestDto
import ua.education.eventplatform.data.auth.model.RegisterRequestDto
import ua.education.eventplatform.data.auth.service.AuthService
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.data.utils.map
import ua.education.eventplatform.data.utils.onSuccess
import ua.education.eventplatform.domain.model.AuthSession
import ua.education.eventplatform.domain.model.AuthTokens
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val authService: AuthService,
    private val secureKeyStorage: SecureKeyStorage,
    private val userSessionManager: UserSessionManager
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<AuthSession> {
        return authService.login(LoginRequestDto(email, password))
            .map { it.toDomain() }
            .onSuccess { session ->
                secureKeyStorage.saveAuthTokens(session.tokens)
                authService.clearCachedTokens()
                userSessionManager.updateFromAccessToken(session.tokens.accessToken)
            }
    }

    override suspend fun register(name: String, email: String, password: String): Result<String> {
        // Backend Identity API validates UserName. To avoid 400 Bad Request with Cyrillic or spaces,
        // we use the email address as the UserName.
        return authService.register(RegisterRequestDto(userName = email, email = email, password = password))
            .map { it.message }
    }

    override suspend fun logout(): Result<Unit> {
        val result = authService.logout()
        secureKeyStorage.clearAuthTokens()
        authService.clearCachedTokens()
        userSessionManager.clear()
        return result
    }

    override fun isUserAuthenticated(): Boolean {
        val authenticated = secureKeyStorage.hasValidAuthToken()
        if (authenticated && !userSessionManager.accessProfile.value.isAuthenticated) {
            userSessionManager.refreshFromStorage()
        }
        return authenticated
    }

    override fun getSavedTokens(): AuthTokens? {
        return secureKeyStorage.getAuthTokens()
    }

    override fun observeAccessProfile(): StateFlow<UserAccessProfile> {
        return userSessionManager.accessProfile
    }

    override fun currentAccessProfile(): UserAccessProfile {
        return userSessionManager.accessProfile.value
    }
}
