package ua.education.eventplatform.data.auth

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
import ua.education.eventplatform.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val authService: AuthService,
    private val secureKeyStorage: SecureKeyStorage
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<AuthSession> {
        return authService.login(LoginRequestDto(email, password))
            .map { it.toDomain() }
            .onSuccess { session -> secureKeyStorage.saveAuthTokens(session.tokens) }
    }

    override suspend fun register(name: String, email: String, password: String): Result<AuthSession> {
        return authService.register(RegisterRequestDto(name, email, password))
            .map { it.toDomain() }
            .onSuccess { session -> secureKeyStorage.saveAuthTokens(session.tokens) }
    }

    override suspend fun logout(): Result<Unit> {
        return authService.logout()
            .onSuccess { secureKeyStorage.clearAuthTokens() }
    }

    override fun isUserAuthenticated(): Boolean {
        return secureKeyStorage.hasValidAuthToken()
    }

    override fun getSavedTokens(): AuthTokens? {
        return secureKeyStorage.getAuthTokens()
    }
}
