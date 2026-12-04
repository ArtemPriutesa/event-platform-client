package ua.education.eventplatform.domain.repository

import kotlinx.coroutines.flow.StateFlow
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.domain.model.AuthSession
import ua.education.eventplatform.domain.model.AuthTokens
import ua.education.eventplatform.domain.model.UserAccessProfile

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<AuthSession>
    suspend fun register(name: String, email: String, password: String): Result<String>
    suspend fun logout(): Result<Unit>
    fun isUserAuthenticated(): Boolean
    fun getSavedTokens(): AuthTokens?
    fun observeAccessProfile(): StateFlow<UserAccessProfile>
    fun currentAccessProfile(): UserAccessProfile
}
