package ua.education.eventplatform.data.repository

import ua.education.eventplatform.data.local.security.SecureKeyStorage
import ua.education.eventplatform.data.mapper.toDomain
import ua.education.eventplatform.data.remote.datasource.AuthRemoteDataSource
import ua.education.eventplatform.data.remote.model.LoginRequestDto
import ua.education.eventplatform.data.remote.model.RegisterRequestDto
import ua.education.eventplatform.domain.model.AuthSession
import ua.education.eventplatform.domain.model.AuthTokens
import ua.education.eventplatform.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val authRemoteDataSource: AuthRemoteDataSource,
    private val secureKeyStorage: SecureKeyStorage
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<AuthSession> {
        return runCatching {
            val response = authRemoteDataSource.login(LoginRequestDto(email, password))
            val session = response.toDomain()
            secureKeyStorage.saveAuthTokens(session.tokens)
            session
        }
    }

    override suspend fun register(name: String, email: String, password: String): Result<AuthSession> {
        return runCatching {
            val response = authRemoteDataSource.register(RegisterRequestDto(name, email, password))
            val session = response.toDomain()
            secureKeyStorage.saveAuthTokens(session.tokens)
            session
        }
    }

    override suspend fun logout(): Result<Unit> {
        return runCatching {
            authRemoteDataSource.logout()
            secureKeyStorage.clearAuthTokens()
        }
    }

    override fun isUserAuthenticated(): Boolean {
        return secureKeyStorage.hasValidAuthToken()
    }

    override fun getSavedTokens(): AuthTokens? {
        return secureKeyStorage.getAuthTokens()
    }
}
