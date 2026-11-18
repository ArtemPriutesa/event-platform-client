package ua.education.eventplatform.domain.repository

import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.domain.model.AuthSession
import ua.education.eventplatform.domain.model.AuthTokens

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<AuthSession>
    suspend fun register(name: String, email: String, password: String): Result<AuthSession>
    suspend fun logout(): Result<Unit>
    fun isUserAuthenticated(): Boolean
    fun getSavedTokens(): AuthTokens?
}
