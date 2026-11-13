package ua.education.eventplatform.data.remote.datasource

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import ua.education.eventplatform.data.remote.model.AuthResponseDto
import ua.education.eventplatform.data.remote.model.LoginRequestDto
import ua.education.eventplatform.data.remote.model.RegisterRequestDto

class KtorAuthRemoteDataSource(
    private val httpClient: HttpClient
) : AuthRemoteDataSource {

    override suspend fun login(request: LoginRequestDto): AuthResponseDto {
        return httpClient.post("api/v1/auth/login") {
            setBody(request)
        }.body()
    }

    override suspend fun register(request: RegisterRequestDto): AuthResponseDto {
        return httpClient.post("api/v1/auth/register") {
            setBody(request)
        }.body()
    }

    override suspend fun logout() {
        httpClient.post("api/v1/auth/logout")
    }
}
