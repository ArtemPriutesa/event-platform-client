package ua.education.eventplatform.data.remote.datasource

import ua.education.eventplatform.data.remote.model.AuthResponseDto
import ua.education.eventplatform.data.remote.model.LoginRequestDto
import ua.education.eventplatform.data.remote.model.RegisterRequestDto

interface AuthRemoteDataSource {
    suspend fun login(request: LoginRequestDto): AuthResponseDto
    suspend fun register(request: RegisterRequestDto): AuthResponseDto
    suspend fun logout()
}
