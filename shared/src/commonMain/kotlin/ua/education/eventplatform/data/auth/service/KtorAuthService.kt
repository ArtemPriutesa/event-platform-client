package ua.education.eventplatform.data.auth.service

import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import ua.education.eventplatform.data.auth.model.AuthResponseDto
import ua.education.eventplatform.data.auth.model.LoginRequestDto
import ua.education.eventplatform.data.auth.model.RegisterRequestDto
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.data.utils.safeRequest

class KtorAuthService(
    private val httpClient: HttpClient
) : AuthService {

    override suspend fun login(request: LoginRequestDto): Result<AuthResponseDto> {
        return httpClient.safeRequest {
            post("api/v1/auth/login") {
                setBody(request)
            }
        }
    }

    override suspend fun register(request: RegisterRequestDto): Result<AuthResponseDto> {
        return httpClient.safeRequest {
            post("api/v1/auth/register") {
                setBody(request)
            }
        }
    }

    override suspend fun logout(): Result<Unit> {
        return httpClient.safeRequest {
            post("api/v1/auth/logout")
        }
    }
}
