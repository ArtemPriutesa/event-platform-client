package ua.education.eventplatform.data.users

import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import kotlinx.serialization.Serializable
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.data.utils.map
import ua.education.eventplatform.data.utils.safeRequest
import ua.education.eventplatform.domain.model.PlatformUser
import ua.education.eventplatform.domain.repository.UsersRepository

@Serializable
data class PlatformUserDto(
    val id: String,
    val userName: String = "",
    val email: String = "",
    val emailConfirmed: Boolean = false,
    val phoneNumber: String? = null,
    val createdAt: String = "",
    val roles: List<String> = emptyList()
)

@Serializable
data class AssignRoleRequestDto(
    val role: String
)

@Serializable
data class UserRolesResponseDto(
    val id: String,
    val roles: List<String> = emptyList()
)

interface UsersService {
    suspend fun getUsers(): Result<List<PlatformUserDto>>
    suspend fun assignRole(userId: String, role: String): Result<UserRolesResponseDto>
    suspend fun removeRole(userId: String, role: String): Result<UserRolesResponseDto>
    suspend fun deleteUser(userId: String): Result<Unit>
}

class KtorUsersService(
    private val httpClient: HttpClient
) : UsersService {

    override suspend fun getUsers(): Result<List<PlatformUserDto>> {
        return httpClient.safeRequest {
            get("users")
        }
    }

    override suspend fun assignRole(userId: String, role: String): Result<UserRolesResponseDto> {
        return httpClient.safeRequest {
            post("users/$userId/roles") {
                setBody(AssignRoleRequestDto(role))
            }
        }
    }

    override suspend fun removeRole(userId: String, role: String): Result<UserRolesResponseDto> {
        return httpClient.safeRequest {
            delete("users/$userId/roles/$role")
        }
    }

    override suspend fun deleteUser(userId: String): Result<Unit> {
        return httpClient.safeRequest {
            delete("users/$userId")
        }
    }
}

class UsersRepositoryImpl(
    private val service: UsersService
) : UsersRepository {

    override suspend fun getUsers(): Result<List<PlatformUser>> {
        return service.getUsers().map { list ->
            list.map { dto ->
                PlatformUser(
                    id = dto.id,
                    userName = dto.userName,
                    email = dto.email,
                    emailConfirmed = dto.emailConfirmed,
                    phoneNumber = dto.phoneNumber,
                    createdAt = dto.createdAt,
                    roles = dto.roles
                )
            }
        }
    }

    override suspend fun assignRole(userId: String, role: String): Result<List<String>> {
        return service.assignRole(userId, role).map { it.roles }
    }

    override suspend fun removeRole(userId: String, role: String): Result<List<String>> {
        return service.removeRole(userId, role).map { it.roles }
    }

    override suspend fun deleteUser(userId: String): Result<Unit> {
        return service.deleteUser(userId)
    }
}
