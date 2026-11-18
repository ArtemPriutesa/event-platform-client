package ua.education.eventplatform.data.auth.service

import ua.education.eventplatform.data.auth.model.AuthResponseDto
import ua.education.eventplatform.data.auth.model.LoginRequestDto
import ua.education.eventplatform.data.auth.model.RegisterRequestDto
import ua.education.eventplatform.data.utils.Result

interface AuthService {
    suspend fun login(request: LoginRequestDto): Result<AuthResponseDto>
    suspend fun register(request: RegisterRequestDto): Result<AuthResponseDto>
    suspend fun logout(): Result<Unit>
}
