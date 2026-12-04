package ua.education.eventplatform.domain.repository

import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.domain.model.PlatformUser

interface UsersRepository {
    suspend fun getUsers(): Result<List<PlatformUser>>
    suspend fun assignRole(userId: String, role: String): Result<List<String>>
    suspend fun removeRole(userId: String, role: String): Result<List<String>>
    suspend fun deleteUser(userId: String): Result<Unit>
}
